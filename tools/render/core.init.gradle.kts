/** Adds the screens of this add-on's part in StreamCore to the render test of the Companion. See README.md. */
val shots = System.getProperty("render.offline") ?: error("Pass -Drender.offline=<checkout of this repository>")
gradle.beforeProject {
    if (path == ":app") apply(mapOf("from" to "$shots/tools/render/core.gradle"))
}
