#!/usr/bin/env python3
"""Runs the exact signing step of both release workflows with throwaway keys and a tiny APK.

No real key, secret, network or emulator. Needs ANDROID_HOME with platform 35 and build-tools 35.0.0.
"""
import base64
import json
import os
import re
import secrets
import subprocess
import tempfile
import textwrap
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SDK = Path(os.environ["ANDROID_HOME"])
TOOLS = SDK / "build-tools/35.0.0"
WORKFLOWS = ("release", "signed-preview")
STEP = "Sign and pin certificate"
APPROVAL = "Require owner approval before signing"
APK = "StreamCore-OfflineTravelCinema-v9.9.9.apk"
MANIFEST = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="nl.streamcore.offline"
 android:versionCode="1" android:versionName="9.9.9"><uses-sdk android:minSdkVersion="29" android:targetSdkVersion="35"/>
 <application android:label="fixture"/></manifest>"""


def text(name):
    return (ROOT / f".github/workflows/{name}.yml").read_text()


def script(name, step):
    lines = text(name).split("\n")
    at = lines.index(f"      - name: {step}")
    at = next(i for i in range(at, len(lines)) if lines[i].strip() == "run: |")
    body = []
    for line in lines[at + 1:]:
        if line.strip() and not line.startswith(" " * 10):
            break
        body.append(line)
    return textwrap.dedent("\n".join(body))


def keystore(folder, name):
    """A throwaway key that exists only inside the temporary folder of this test."""
    path, password = folder / f"{name}.p12", secrets.token_hex(16)
    env = {**os.environ, "FIXTURE_PASSWORD": password}
    common = ["-keystore", str(path), "-storetype", "PKCS12", "-alias", "offlinecinema-release", "-storepass:env", "FIXTURE_PASSWORD"]
    subprocess.run(["keytool", "-genkeypair", *common, "-keyalg", "RSA", "-keysize", "2048", "-validity", "2",
                    "-dname", "CN=Throwaway"], env=env, check=True, capture_output=True)
    listing = subprocess.run(["keytool", "-list", "-v", *common], env=env, check=True, capture_output=True, text=True).stdout
    cert = re.search(r"SHA256: ([0-9A-F:]{95})", listing).group(1).replace(":", "")
    return base64.b64encode(path.read_bytes()).decode(), password, cert


def static_checks():
    pins = set()
    for name in WORKFLOWS:
        source = text(name)
        jobs = re.split(r"(?m)^  (?=[a-z]+:$)", source[source.index("\njobs:"):])[1:]
        for job in jobs:
            uses_secrets = "secrets." in job
            assert uses_secrets == job.startswith("sign:"), "Only the sign job may read secrets"
            assert uses_secrets == ("environment: offlinecinema-signing" in job)
            assert not (uses_secrets and "actions/checkout" in job), "The sign job never checks out source"
            assert not (uses_secrets and "cache" in job)
            assert (APPROVAL in job) == job.startswith("build:"), "The check on approval comes before anything is built"
            assert not uses_secrets or "    needs: build\n" in job
        assert set(re.findall(r"secrets\.(\w+)", source)) == {"OFFLINECINEMA_SIGNING_KEYSTORE_B64", "OFFLINECINEMA_SIGNING_KEYSTORE_PASSWORD"}
        assert not re.search(r"(?m)^\s*set -\w*x", source), "No command tracing"
        assert "debug.keystore" not in source and "assembleDebug" not in source
        pins.update(re.findall(r"OFFLINECINEMA_RELEASE_CERT_SHA256: ([0-9a-f]{64})\n", source))
    assert len(pins) == 1, "Both workflows pin one and the same certificate"
    assert pins.pop() in (ROOT / "docs/release-process.md").read_text()
    print("PASS workflow structure")


def approval_checks():
    """Signing may only start when GitHub waits for a reviewer. A stand-in for gh gives the settings."""
    reviewer = {"type": "required_reviewers", "prevent_self_review": False, "reviewers": [{"type": "User", "reviewer": {"login": "owner"}}]}
    branches = {"type": "branch_policy"}
    cases = {
        "a required reviewer": (True, {"protection_rules": [branches, reviewer]}),
        "no protection": (False, {"protection_rules": []}),
        "only a branch rule": (False, {"protection_rules": [branches]}),
        "a reviewer rule without reviewers": (False, {"protection_rules": [{**reviewer, "reviewers": []}]}),
        "an unknown answer": (False, {}),
        "settings cannot be read": (False, None),
    }
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        gh = tmp / "gh"
        gh.write_text('#!/bin/bash\ntest -s "$ANSWER" || exit 1\ntest "$3" = --jq && jq -c "$4" "$ANSWER"\n')
        gh.chmod(0o755)
        for workflow in WORKFLOWS:
            for case, (allowed, answer) in cases.items():
                (tmp / "answer").write_text("" if answer is None else json.dumps(answer))
                env = {**os.environ, "PATH": f"{tmp}:{os.environ['PATH']}", "ANSWER": str(tmp / "answer"), "GITHUB_REPOSITORY": "owner/app"}
                p = subprocess.run(["bash", "-c", script(workflow, APPROVAL)], env=env, capture_output=True, text=True, timeout=30)
                assert (p.returncode == 0) == allowed, f"{workflow}: {case}: exit {p.returncode}\n{p.stdout}{p.stderr}"
                print("PASS", f"{workflow}: {case}")


def main():
    static_checks()
    approval_checks()
    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        (tmp / "AndroidManifest.xml").write_text(MANIFEST)
        unsigned = tmp / "unsigned.apk"
        subprocess.run([TOOLS / "aapt2", "link", "-o", unsigned, "-I", SDK / "platforms/android-35/android.jar",
                        "--manifest", tmp / "AndroidManifest.xml"], check=True)
        key, password, cert = keystore(tmp, "right")
        other_key, other_password, _ = keystore(tmp, "other")
        good = {"SIGNING_KEY_B64": key, "SIGNING_PASSWORD": password, "EXPECTED_CERT": cert, "PINNED_CERT": cert.lower()}
        cases = {
            "correct key signs": (None, {}),
            "fingerprint with colons": (None, {"EXPECTED_CERT": ":".join(cert[i:i + 2] for i in range(0, 64, 2)).upper()}),
            "APK signed by another certificate": ("does not match pinned", {"SIGNING_KEY_B64": other_key, "SIGNING_PASSWORD": other_password}),
            "environment fingerprint differs": ("differs from the reviewed", {"EXPECTED_CERT": "a" * 64}),
            "missing fingerprint": ("missing or invalid", {"EXPECTED_CERT": ""}),
            "missing keystore secret": ("secrets missing", {"SIGNING_KEY_B64": ""}),
            "missing password secret": ("secrets missing", {"SIGNING_PASSWORD": ""}),
            "keystore is not a keystore": ("", {"SIGNING_KEY_B64": base64.b64encode(b"not a keystore").decode()}),
            "keystore is not base64": ("", {"SIGNING_KEY_B64": "%%%"}),
            "wrong password": ("", {"SIGNING_PASSWORD": "wrong-password"}),
        }

        def run(job):
            number, workflow, case = job
            message, changed = cases[case]
            work, scratch = tmp / f"work{number}", tmp / f"scratch{number}"
            (work / "input").mkdir(parents=True)
            scratch.mkdir()
            (work / "input/app-release-unsigned.apk").write_bytes(unsigned.read_bytes())
            env = {**os.environ, **good, **changed, "TMPDIR": str(scratch), "GITHUB_REF_NAME": "release/v9.9.9", "GITHUB_SHA": "0" * 40}
            p = subprocess.run(["bash", "-c", script(workflow, STEP)], cwd=work, env=env, capture_output=True, text=True, timeout=120)
            log = p.stdout + p.stderr
            label = f"{workflow}: {case}"
            assert (p.returncode == 0) == (message is None), f"{label}: exit {p.returncode}\n{log[-1500:]}"
            assert message is None or message in log, f"{label}: unexpected reason\n{log[-1500:]}"
            assert not [f for f in scratch.iterdir() if not f.name.startswith("hsperf")], f"{label}: temporary key material left behind"
            assert not list(work.rglob("*.p12")), f"{label}: key material in workspace"
            for value in (env["SIGNING_KEY_B64"], env["SIGNING_PASSWORD"]):
                assert len(value) < 8 or value not in log, f"{label}: secret in log"
            finished = (work / "candidate/SHA256SUMS").exists()
            assert finished == (message is None), f"{label}: incomplete candidate looks finished"
            if message is None:
                subprocess.run([TOOLS / "apksigner", "verify", work / "candidate" / APK], check=True, capture_output=True)
                subprocess.run(["sha256sum", "-c", "SHA256SUMS"], cwd=work / "candidate", check=True, capture_output=True)
                assert (work / "candidate/certificate-sha256.txt").read_text().strip() == cert.lower()
            return label

        jobs = [(i, w, c) for i, (w, c) in enumerate((w, c) for w in WORKFLOWS for c in cases)]
        with ThreadPoolExecutor(4) as pool:
            for label in pool.map(run, jobs):
                print("PASS", label)


if __name__ == "__main__":
    main()
