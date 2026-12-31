// Draws the product panels of the README from real app screens: node tools/showcase.mjs <folder with fonts> <folder with screens> [panel…]
// The screens come from tools/render/own (this app) and from tools/render of the Metadata Companion repository (StreamCore). Needs Playwright with Chromium.
import {createRequire} from 'node:module'
import {execFileSync} from 'node:child_process'
import fs from 'node:fs'
import path from 'node:path'
const {chromium}=createRequire(import.meta.url)('playwright')
const [fonts,screens,...only]=process.argv.slice(2),out=path.resolve(import.meta.dirname,'../docs/images/showcase')
const data=(f,t)=>`data:${t};base64,${fs.readFileSync(f).toString('base64')}`
const font=(n,w)=>`@font-face{font-family:Showcase;font-weight:${w};src:url(${data(path.join(fonts,'@fontsource',n,'files',`${n}-latin-${w}-normal.woff2`),'font/woff2')})}`
const logo=data(path.resolve(import.meta.dirname,'../app/src/main/res/drawable-nodpi/offline_logo.webp'),'image/webp')
const panels={
 hero:{size:[1600,900],glow:['#0f7f94','#4b2fb0'],phones:['offline-film-ready','offline-library','own-shelf'],
  en:['Your films.<br>Ready before<br>you leave.','On the plane, in the car, on the campsite. No internet needed.',['Two taps','Sealed','No account']]},
 ready:{glow:['#0d7a55','#0f7f94'],phones:['offline-film-menu','offline-film-loading','offline-film-ready'],
  en:['Two taps.<br>Watch<br>anywhere.','In the three dots of every film, with the real size. One quiet line tells how far it is.']},
 library:{glow:['#4b2fb0','#0f7f94'],phones:['offline-episodes','offline-library','offline-sheet-series'],
  en:['Everything<br>that is ready,<br>together.','Films and series on your device, with what you saw and what comes next.']},
 trip:{glow:['#0f7f94','#0d7a55'],phones:['travel-plan','travel-check-ready','travel-kids'],
  en:['Packed.<br>Checked.<br>On your way.','Plan the trip, see that every title really plays, and hand over a simple screen.']},
 fill:{glow:['#4b2fb0','#0d7a55'],phones:['extras-fill','extras-sheet'],
  en:['The trip<br>packs itself.','A suggestion for the whole journey, and always the next three episodes ready.']},
 tv:{glow:['#23305e','#0f7f94'],phones:['tv-sheet','tv-remote'],
  en:['Film night.<br>Without<br>a hitch.','Ready during the day, on the TV in the evening. From your own device, over your own Wi-Fi.']},
 sealed:{glow:['#0d7a55','#23305e'],phones:['own-shelf','offline-settings'],
  en:['Sealed.<br>And without<br>internet access.','Every film has its own key. The add-on cannot go online and never sees a password.']},
 away:{glow:['#0f7f94','#4b2fb0'],phones:['away-sheet','away-ready'],
  en:['Chosen on<br>your phone.<br>Ready on<br>the tablet.','The tablet fetches the film itself, and your phone hears when it is ready.']},
 keep:{glow:['#8a5a1e','#23305e'],phones:['offline-menu','offline-settings'],
  en:['An ordinary<br>file? Your call.','Save locally puts a title that is ready in a place you choose. Your screen lock asks first.']},
 flow:{glow:['#4b2fb0','#0d7a55'],phones:['offline-film-ready-menu','own-shelf'],
  en:['StreamCore<br>decides.<br>This app keeps.','Every button is in StreamCore. This app holds the films, sealed, and knows no address.']},
 start:{glow:['#0d7a55','#0f7f94'],phones:['offline-film-menu','offline-library'],
  en:['Link once.<br>Then two taps<br>per film.','StreamCore finds the add-on by itself and asks you once.']},
}
const phone=(name,i,n,h)=>{const mid=(n-1)/2,side=n===3?Math.abs(i-mid):0,w=h*411/891
 return `<div class="phone" style="width:${w}px;height:${h}px;z-index:${10-side};transform:translateY(${n===2?(i?34:-34):side?46:0}px) scale(${side?.86:1});margin:0 ${n===3?-w*.045:16}px"><img src="${data(path.join(screens,name+'.png'),'image/png')}"></div>`}
const page=(p,lang)=>{const [W,H]=p.size??[1600,800],[title,text,chips]=p[lang],h=H*(p.size?.82:p.phones.length===3?.82:.84)
 return `<!doctype html><style>${font('inter',400)}${font('inter',800)}
*{box-sizing:border-box;margin:0}body{width:${W}px;height:${H}px;overflow:hidden;font-family:Showcase;color:#fff;background:radial-gradient(900px 700px at 78% 30%,${p.glow[0]}cc,transparent 70%),radial-gradient(800px 700px at 40% 110%,${p.glow[1]}aa,transparent 70%),#08080f}
main{display:flex;height:100%;align-items:center;padding-left:86px}section{width:${p.phones.length===3?520:640}px;flex:none;position:relative;z-index:20}
h1{font-weight:800;font-size:${p.phones.length===3?68:76}px;line-height:1.04;letter-spacing:-.035em}p{font-size:29px;line-height:1.42;color:#d5d6e6;margin-top:28px}
.chips{display:flex;gap:12px;margin-top:34px}.chips span{border:1.5px solid #ffffff44;background:#ffffff14;border-radius:99px;padding:11px 20px;font-size:21px;white-space:nowrap}
.logo{width:92px;border-radius:22px;margin-bottom:30px;display:block}.stage{flex:1;display:flex;justify-content:center;align-items:center}
.phone{flex:none;border-radius:44px;padding:9px;background:linear-gradient(145deg,#5b5c70,#17171f 40%,#2d2e3b);box-shadow:0 40px 90px #000c,0 0 0 1px #ffffff1c}.phone img{width:100%;height:100%;object-fit:cover;object-position:top;border-radius:36px;display:block}
</style><main><section>${p.size?`<img class="logo" src="${logo}">`:''}<h1>${title}</h1><p>${text}</p>${chips?`<div class="chips">${chips.map(c=>`<span>${c}</span>`).join('')}</div>`:''}</section><div class="stage">${p.phones.map((n,i)=>phone(n,i,p.phones.length,h)).join('')}</div></main>`}
const browser=await chromium.launch()
await Promise.all(Object.entries(panels).filter(([k])=>!only.length||only.includes(k)).flatMap(([k,p])=>['en'].map(async lang=>{
 const [width,height]=p.size??[1600,800],tab=await browser.newPage({viewport:{width,height}}),dir=out,png=path.join(dir,k+'.png')
 fs.mkdirSync(dir,{recursive:true});await tab.setContent(page(p,lang));await tab.evaluate(()=>document.fonts.ready);await tab.screenshot({path:png});await tab.close()
 execFileSync('python3',['-c','import sys;from PIL import Image;Image.open(sys.argv[1]).convert("RGB").save(sys.argv[1][:-3]+"webp",quality=86,method=6)',png]);fs.unlinkSync(png)
})))
await browser.close()
