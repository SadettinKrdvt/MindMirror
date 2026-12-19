
const $=s=>document.querySelector(s), main=$("main"), modal=$("dialog")
const esc=v=>String(v).replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;")
const colors=["#79ead4","#b2a0ff","#ffb490"], metrics=["Ruh hâli","Enerji","Odak"], keys=["m","e","f"]
const acts=["Yürüyüş","Müzik","Arkadaş","Okuma","Spor","Dinlenme"], moods=["","Zor","Durgun","Dengeli","İyi","Harika"]
function iso(n=0){let d=new Date();d.setDate(d.getDate()+n);return [d.getFullYear(),String(d.getMonth()+1).padStart(2,"0"),String(d.getDate()).padStart(2,"0")].join("-")}
const date=(v,fmt={day:"numeric",month:"long",year:"numeric"})=>new Date(v+"T12:00:00").toLocaleDateString("tr-TR",fmt)
const blank=()=>({name:"Gezgin",goal:"Kitap oku",social:3,order:3,explore:3,days:{},letters:[]})
function sample(){
 const d={...blank(),name:"Deniz",goal:"15 dakika çizim",social:4,order:5,explore:2,letters:[{opens:iso(),body:"İlk çizimini sakladın mı? Bugünküyle karşılaştır."}]}
 for(let i=0;i<21;i++)d.days[iso(i-20)]={m:[3,4,2,5,4,3,5][i%7],e:1+i*3%5,f:1+i*7%5,s:6+i%4,a:acts[i%6],note:["Kütüphanede projeme başladım.","Sahilde yürüyüş yaptım.","Sınav hazırlığı yorucuydu.","Arkadaşımla kahve içtim."][i%4],done:i%6!==0}
 return d
}
let own=blank(),demo=true,example=sample(),db=example,page="home",messages=[],span=7,frame,timeout
try{own=JSON.parse(localStorage.getItem("mirror.v1"))||own;demo=localStorage.getItem("mirror.mode")!=="personal"}catch{}
db=demo?example:own
const today=()=>db.days[iso()], days=()=>Object.keys(db.days).sort().filter(x=>x<=iso()).map(x=>({...db.days[x],date:x})), recent=n=>days().filter(d=>d.date>=iso(1-n))
const avg=a=>a.reduce((v,x)=>v+x,0)/a.length, fmt=n=>n.toLocaleString("tr-TR",{maximumFractionDigits:2})
const paths={
home:"M3 10 12 3l9 7v10H3z M9 20v-7h6v7",
chat:"M21 11a9 9 0 0 1-13 8l-5 2 1-6a9 9 0 1 1 17-4 M8 11h.2m3.8 0h.2m3.8 0h.2",
stats:"M5 20v-8m7 8V4m7 16V8", diary:"M12 6Q8 3 2 5v14q6-2 10 1 4-3 10-1V5q-6-2-10 1v14",
profile:"M5 21v-2a7 6 0 0 1 14 0v2M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0",
edit:"M4 16 17 3l4 4L8 20l-5 1zM14 6l4 4",arrow:"M5 12h14m-6-6 6 6-6 6",
mail:"M2 5h20v14H2zM2 6l10 8L22 6",lab:"M12 21V4m-7 2h14M5 6l-4 9q4 4 8 0L5 6m14 0-4 9q4 4 8 0L19 6M8 21h8",
sim:"M2 12h5l3-9 4 18 3-9h5",m:"M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M8 14q4 5 8 0M9 9h.1m6 0h.1",
e:"M14 2 4 14h7l-1 8 10-13h-7z",f:"M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0",
check:"M4 12l5 5L20 6",close:"M6 6l12 12M18 6 6 18",plus:"M4 12h16M12 4v16"}
const icon=id=>`<svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round"><path d="${paths[id]}"/></svg>`
const btn=(id,s,cls="",i="")=>`<button type="button" class="${cls}" data-do="${id}">${i?icon(i):""}${s}</button>`
const head=(s,t="",extra="")=>`<div class="between"><div><h1>${s}</h1>${t?`<p>${t}</p>`:""}</div>${extra}</div>`
function notify(s){clearTimeout(timeout);$("#toast").textContent=s;timeout=setTimeout(()=>$("#toast").textContent="",3300)}
function persist(){messages=[];if(!demo)try{localStorage.setItem("mirror.v1",JSON.stringify(db))}catch{notify("Kayıt yalnızca bu sekmede tutuluyor.")}}
function render(){
 cancelAnimationFrame(frame)
 $("header").innerHTML=`<div class="bar"><div class="brand"><svg viewBox="0 0 40 40" fill="none" stroke-width="3"><path stroke="#79ead4" d="M17 4C-2 5-2 35 17 36Z"/><path stroke="#b2a0ff" d="M23 4C42 5 42 35 23 36Z"/></svg>MindMirror</div>
 <nav>${["Ayna","İkizim","Günlük","Analiz","Profil"].map((n,i)=>{let id=["home","chat","diary","stats","profile"][i];return btn(id,n,page===id?"active":"",id)}).join("")}</nav>
 <div class="row">${btn("switch",demo?"Demodan çık":"Demoyu aç","badge")}<button class="avatar" data-do="profile" aria-label="Profilim">${esc(db.name[0].toLocaleUpperCase("tr"))}</button></div></div>`
 main.innerHTML=({home,chat,diary,stats,profile,lab,mail,sim})[page]()
 if($("canvas")) animate($("canvas"))
}
function chart(n){
 return `<div class="chart">${Array.from({length:n},(_,i)=>{
 const key=iso(i-n+1),d=db.days[key],label=date(key,{weekday:"short"}),tip=date(key)+" • "+(d?keys.map((k,j)=>metrics[j]+" "+d[k]).join(", "):"Kayıt yok")
 return `<div class="group" title="${tip}" aria-label="${tip}">${d?keys.map((k,j)=>`<i style="background:${colors[j]};height:${d[k]*18}%"></i>`).join(""):""}<span>${n===7?label:i%Math.ceil(n/8)===0?key.slice(-2):""}</span></div>`
 }).join("")}</div><div class="legend">${metrics.map((s,i)=>`<div><i style="background:${colors[i]}"></i>${s}</div>`).join("")}</div>`
}
function home(){
 const d=today(),count=recent(7).filter(x=>x.done).length
 let start=d?.done?0:1,run=0
 while(db.days[iso(-start-run)]?.done)run++
 return head("Merhaba, "+esc(db.name),date(iso(),{weekday:"long",day:"numeric",month:"long",year:"numeric"})+(demo?"  ·  21 günlük demo":""),btn("entry",d?"Bugünü düzenle":"Bugünü kaydet","primary",d?"edit":"plus"))+
 `<div class="dash"><section class="hero"><canvas></canvas><div class="between"><h2>Dijital ikizin</h2><span class="live">${d?"Bugün":"Yeni gün"}</span></div>
 <div class="center"><h2>${d?moods[d.m]:"Bugün nasılsın?"}</h2><p>${d?esc(d.a)+"  ·  "+d.s+" saat uyku":"Günün ilk kaydını ekle."}</p></div>
 <div class="metrics">${keys.map((k,i)=>`<div><small style="color:${colors[i]}">${icon(k)}${metrics[i]}</small><strong>${d?d[k]:"–"}<small style="display:inline"> / 5</small></strong></div>`).join("")}</div></section>
 <div class="stack"><section><div class="between"><h2>Son 7 gün</h2>${btn("stats","Tüm analizler "+icon("arrow"),"arrow")}</div>${chart(7)}</section>
 <section class="goal"><div><small style="color:var(--mint)">Günlük hedef  ·  ${run} günlük seri</small><h2>${esc(db.goal)}</h2>${btn(d?"habit":"entry",d?.done?"Tamamlandı · Geri al":d?"Hedefi tamamla":"Kayıt ekle","",d?.done?"check":"plus")}</div><div class="ring" style="--p:${count/7*100}%"><div><strong>${count}/7</strong><small>gün</small></div></div></section></div></div>
 <h2 class="heading">Kendini keşfet</h2><div class="tools">${[["lab","Karar laboratuvarı","İki seçeneği karşılaştır"],["sim","Odak simülatörü","Farklı bir günü dene"],["mail","Mektuplar","Gelecekteki kendine yaz"]].map(([id,title,text],i)=>`<button class="tile" data-do="${id}"><span class="icon" style="--c:${colors[[1,0,2][i]]}">${icon(id)}</span><span>${title}<small>${text}</small></span>${icon("arrow")}</button>`).join("")}</div>`
}
function animate(canvas){
 const ctx=canvas.getContext("2d"),m=today()?.m||3,e=today()?.e||3,reduced=matchMedia("(prefers-reduced-motion:reduce)").matches
 let last=-100
 function draw(time){
 if(!reduced)frame=requestAnimationFrame(draw)
 if(time-last<32)return
 last=time
 const w=canvas.clientWidth,h=canvas.clientHeight,z=Math.min(devicePixelRatio,2),r=Math.min(w*.235,h*.19),t=time*.00025*(e+1)
 canvas.width=w*z;canvas.height=h*z;ctx.scale(z,z);ctx.translate(w/2,h*(h<210?.5:.36))
 const hue=m<3?"#ffafaa":"#6dfbe2",g=ctx.createLinearGradient(-r,-r,r,r)
 g.addColorStop(0,hue);g.addColorStop(.55,"#96bcff");g.addColorStop(1,"#c58aff")
 const glow=ctx.createRadialGradient(0,0,0,0,0,r*1.66)
 glow.addColorStop(0,"#736cff88");glow.addColorStop(.68,"#406eff22");glow.addColorStop(1,"#00000000")
 ctx.fillStyle=glow;ctx.fillRect(-w/2,-h/2,w,h)
 ctx.fillStyle=g
 for(let j=1;j<100+db.social*10;j++){
 const a=j*2.4+t*.07,R=r*(1.03+.56*Math.sin(j*82)**2)
 ctx.globalAlpha=.5+.45*Math.sin(t+j);ctx.beginPath();ctx.arc(R*1.55*Math.cos(a),R*Math.sin(a)*.9,j%4*.39+.3,0,7);ctx.fill()
 }
 ctx.strokeStyle=g;ctx.lineWidth=.85
 for(let i=0;i<54;i++){
 ctx.globalAlpha=.22+.43*(1-i/54);ctx.beginPath()
 for(let j=0;j<=144;j++){
 const a=j*Math.PI/72,R=r*(.66+i*.0067+.112*Math.sin((2+db.explore)*a+t+i*.06)+.072*Math.cos(3*a-t+i*.09))
 ctx.lineTo(R*Math.cos(a)*1.07,R*Math.sin(a))
 }
 ctx.closePath();ctx.stroke()
 }
 ctx.globalAlpha=1;ctx.fillStyle="#0e1731";ctx.shadowColor="#76e2ff";ctx.shadowBlur=19
 ctx.beginPath();ctx.arc(0,0,r*.47,0,7);ctx.fill();ctx.shadowBlur=0
 ctx.fillStyle=hue;ctx.strokeStyle=hue
 for(let x of [-1,1]){ctx.beginPath();ctx.ellipse(x*r*.166,-r*.065,r*.038,r*(t%5<.11?.017:.085),0,0,7);ctx.fill()}
 ctx.beginPath();ctx.lineWidth=3;ctx.lineCap="round";ctx.moveTo(-.11*r,.14*r);ctx.quadraticCurveTo(0,r*(.14+(m-3)*.091),.11*r,.14*r);ctx.stroke()
 }
 draw(2000)
}


const scale=(name,label,val=3,min=1,max=5)=>`<label><output>${name==="m"?moods[val]:val}</output>${label}<input type="range" name="${name}" min="${min}" max="${max}" value="${val}"></label>`
const field=(name,label,value="",len=60)=>`<label>${label}<input required pattern=".*\\S.*" name="${name}" maxlength="${len}" value="${esc(value)}"></label>`
const activity=a=>`<label>Etkinlik<select name="a">${acts.map(x=>`<option ${a===x?"selected":""}>${x}</option>`).join("")}</select></label>`
const submit=s=>`<button class="primary">${s}</button>`
const narrow=(title,content)=>`<div class="narrow">${head(title,"",btn("home","Aynaya dön","plain"))}${content}</div>`
function popup(title,content){
 modal.innerHTML=`<div class="between" style="margin-bottom:16px"><h2>${title}</h2>${btn("close","Kapat","plain","close")}</div>${content}`
 modal.showModal();modal.scrollTop=0
}
function entry(day=iso()){
 const d=db.days[day]||{}
 popup(date(day),`<form class="form" id="entry" data-date="${day}">
 ${keys.map((k,i)=>scale(k,metrics[i],d[k])).join("")}${scale("s","Uyku (saat)",d.s??7,0,24)}${activity(d.a)}
 <label>Bugünden ne kalsın?<textarea name="note" maxlength="1000">${esc(d.note||"")}</textarea></label>
 <label><input type="checkbox" name="done" ${d.done?"checked":""}> Hedef tamamlandı · ${esc(db.goal)}</label>
 <div class="actions">${submit("Kaydet")}${db.days[day]?btn("delete","Kaydı sil","danger"):""}</div></form>`)
}
function journalList(q=""){
 return days().reverse().filter(d=>(d.note+" "+d.a).toLocaleLowerCase("tr").includes(q.toLocaleLowerCase("tr"))).map(d=>`<article><div class="between"><h3>${date(d.date)}</h3>${btn("entry:"+d.date,"Düzenle","plain","edit")}</div><div class="ask">${moods[d.m]} · ${d.a} · ${d.s} saat uyku</div><p class="message">${esc(d.note)}</p></article>`).join("")||"<p>Henüz eşleşen bir kayıt yok.</p>"
}
function diary(){return narrow("Günlüğüm",`<section><form id="pick" class="actions"><label>Tarih seç<input name="day" type="date" required max="${iso()}" value="${iso()}"></label>${submit("Kayıt aç")}</form><input type="search" id="search" aria-label="Günlükte ara" placeholder="Not veya etkinlik ara"></section><div class="stack" id="results">${journalList()}</div>`)}
function profile(){
 return narrow("İkizimin profili",`<section><form class="form" id="profile">
 ${field("name","Adın",db.name,26)}${field("goal","Günlük hedefin",db.goal,65)}
 <p>1 hiç uymuyor · 5 tam bana göre</p>
 ${scale("social","Birlikte vakit geçirmek beni besler",db.social)}${scale("order","Plan yapmayı severim",db.order)}${scale("explore","Yeni yollar denemeyi severim",db.explore)}
 ${submit("Profili kaydet")}</form><small>Hedefi değiştirmek geçmiş tamamlanma işaretlerini silmez.</small></section>
 <section><h2>${demo?"Örnek profil":"Tarayıcıdaki profilin"}</h2><p>${demo?"Demo değişiklikleri sayfa yenilendiğinde sıfırlanır.":"Kayıtlar bu tarayıcıda şifrelenmeden tutulur. Hassas bilgi girme. Site verilerini temizlemek kayıtlarını siler."} Android uygulamasıyla eşitleme yoktur.</p>${btn("switch",demo?"Kendi profilime geç":"Demoyu aç")} ${demo?"":btn("reset","Tüm kayıtlarımı sil","danger")}</section>`)
}
function stats(){
 const a=recent(span)
 return narrow("Zaman içindeki ben",`<div class="actions">${[7,14,30].map(n=>btn("span:"+n,n+" gün",n===span?"primary":"")).join("")}</div>
 <section><h2>${a.length} / ${span} gün kayıtlı</h2>${chart(span)}
 ${a.length?`<div class="metrics">${keys.map((k,i)=>`<div><small>${metrics[i]}</small><strong>${fmt(avg(a.map(d=>d[k])))}</strong></div>`).join("")}</div><p>Ortalama uyku süren ${fmt(avg(a.map(d=>d.s)))} saat.</p>`:"<p>Analiz için günlük kaydı ekle.</p>"}</section>
 <section><h2>Etkinliklere göre ruh hâlin</h2>${acts.map(x=>{const list=a.filter(d=>d.a===x);return list.length?`<p class="between">${x} · ${list.length} gün <b class="ask">${fmt(avg(list.map(d=>d.m)))} / 5</b></p>`:""}).join("")}<small>Boş günler ortalamaya katılmaz. Birlikte gözlenmeleri neden-sonuç ilişkisi göstermez.</small></section>`)
}
function lab(){
 return head("Karar laboratuvarı","İki seçeneği 1 ile 5 arasında puanla. Enerjin değiştiğinde hangisi öne çıkıyor?",btn("home","Aynaya dön","plain"))+`<form id="lab" class="stack"><div class="grid">${["A","B"].map((x,i)=>`<section class="form">${field(x,x+" seçeneği",i?"Mola":"Proje")}${scale(x+"j","Keyif",i?5:4)}${scale(x+"p","Hedefe katkı",i?2:5)}${scale(x+"c","Çaba",i?1:5)}</section>`).join("")}</div><section class="form">${scale("e","Şu anki enerji",today()?.e)}${submit("İki yolu karşılaştır")}</section></form>`
}
function compare(data){
 const evaluate=e=>{
 const j=db.explore+2,p=db.order+2,c=7-e
 const [a,b]=["A","B"].map(k=>Math.round(20*(j*data[k+"j"]+p*data[k+"p"]+c*(6-data[k+"c"]))/(j+p+c)))
 return `<article><small>Enerji ${e}/5</small><h2>${a===b?"Eşit uyum":esc(a>b?data.A:data.B)+" önde"}</h2><p class="message">${esc(data.A)} · ${a} / 100 <br>${esc(data.B)} · ${b} / 100</p></article>`
 }
 popup("Profilinle uyum",`<div class="stack">${evaluate(+data.e)}${evaluate(data.e<=3?5:1)}<p>Enerji azaldıkça düşük çaba önem kazanır. Keşif tercihin keyfi, düzen tercihin hedefe katkıyı ağırlıklandırır.</p></div>`)
}
function predict(list,q){
 const dist=d=>2*Math.abs(d.e-q.e)+Math.abs(d.s-q.s)+(q.a===d.a?0:3)
 const neighbors=list.slice().reverse().sort((x,y)=>dist(x)-dist(y)).slice(0,3)
 return {neighbors,value:avg(neighbors.map(d=>d.f))}
}
function sim(){
 const list=days().slice(-60),test=list.slice(5)
 const errors=test.map((d,i)=>{let prior=list.slice(0,i+5);return [Math.abs(d.f-predict(prior,d).value),Math.abs(d.f-avg(prior.map(t=>t.f)))]})
 return narrow("Odak simülatörü",list.length<5?`<section>En az 5 kayıt gerekiyor. ${5-list.length} gün kaldı.<p>${btn("switch","Demoyu aç")}</p></section>`:
 `<section><form id="sim" class="form"><p>En yakın üç gününün ortalama odağını hesapla.</p>${scale("s","Uyku (saat)",7,0,24)}${scale("e","Enerji")}${activity(acts[0])}${submit("Senaryoyu hesapla")}</form></section><section><h2>Modelin geçmiş performansı</h2>${list.length>=8?`<p>${test.length} gün üzerinden ortalama mutlak hata</p><p class="ask">Benzer günler · ${fmt(avg(errors.map(v=>v[0])))} puan</p><p class="pill">Basit ortalama · ${fmt(avg(errors.map(v=>v[1])))} puan</p><small>Düşük hata daha iyi. Her tahminde yalnızca o günden önceki kayıtlar kullanıldı.</small>`:"En az 8 gün gerekiyor."}</section>`)
}
function mail(){
 return narrow("Gelecekteki bana",`<section><form class="form" id="mail"><textarea name="body" required rows="4" maxlength="1500" placeholder="Bugünden bir mesaj bırak…" aria-label="Mektup"></textarea>${scale("delay","Kaç gün sonra açılsın?",7,1,365)}${submit("Mektubu mühürle")}</form><small>Açılış cihaz saatine bağlıdır. Tarihi geldiğinde bu sayfada okuyabilirsin.</small></section>`+db.letters.map((l,i)=>`<article><div class="between"><h3>${date(l.opens)}</h3>${btn("remove:"+i,"Sil","plain danger")}</div><p class="message">${l.opens<=iso()?esc(l.body):"Mühürlü · "+Math.round((Date.parse(l.opens)-Date.parse(iso()))/86400000)+" gün kaldı"}</p></article>`).join(""))
}


const terms=s=>(s.toLocaleLowerCase("tr").match(/[a-zçğıöşü]+/g)||[]).filter(w=>w.length>2).map(w=>w.slice(0,5))
const training=["enerjim düşük yorgunum uyku uykum dinlenmek bitkin hissediyorum yoruldum gücüm yok","arkadaşım arkadaşlarımla arkadaş yalnız sosyal insanlarla konuşmak buluşmak ailem","ders çalışmak sınav odaklanmak iş proje plan hedef hedefim odak nasıl çalışayım alışkanlık","geçmiş geçmişte daha önce ne zaman anılar anılarım hatırla hatırlıyor musun mutluydum günlerim nasıldı","beni tanıyor musun ben kimim kişiliğim özelliklerim anlat nasıl biriyim karakterim","bugün nasılım ne yapayım moralim ruh halim keyfim mutsuzum mutluyum iyi kötü üzgün hissediyorum"].map(terms)
const vocab=new Set(training.flat())
function answer(q){
 const words=terms(q),known=words.filter(w=>vocab.has(w))
 const scores=training.map(a=>known.reduce((v,w)=>v+Math.log((1+a.filter(x=>x===w).length)/(a.length+vocab.size)),0))
 const kind=known.length?scores.indexOf(Math.max(...scores)):-1
 const data=recent(30),energy=today()?.e
 let why="Son 30 gün · "+data.length+" kayıt",text
 if(kind===0){
 text=!energy?"Bugünkü enerjini kaydeder misin?":energy<=2?`«${db.goal}» için iki dakikalık bir başlangıç yeterli olabilir.`:`«${db.goal}» için 15 dakika ayırıp sonra tekrar değerlendirmek ister misin?`
 why="Bugünkü enerji · "+(energy||"—")+"/5"
 }else if(kind===1||kind===4){
 why=`Sosyallik ${db.social} · Düzen ${db.order} · Keşif ${db.explore}`
 text=kind===1?(db.social>=4?"Bir arkadaşını hedefine ortak etmeye ne dersin?":"Kendine vakit ayırıp sonra güvendiğin birine yazabilirsin."):`Tercihlerine göre ${db.social>3?"birlikte":"kendi hızında"} ilerlemeyi, ${db.order>3?"planlı çalışmayı":"esnek kalmayı"} ve ${db.explore>3?"yenilikleri":"tanıdık yolları"} seçiyorsun. Bu tarif sana uyuyor mu?`
 }else if(kind===2){
 why=`Son 7 gün · ${recent(7).filter(d=>d.done).length} hedef tamamlandı`
 text=`«${db.goal}» için `+(db.order>3?"ilk adımı yaz ve takviminde yer aç.":"iki küçük başlangıç düşün. En kolayını seç.")
 }else if(kind===5){
 const best=acts.map(a=>({a,m:data.filter(d=>d.a===a).map(d=>d.m)})).filter(x=>x.m.length>=2).sort((a,b)=>avg(b.m)-avg(a.m))[0]
 text=best?`Tekrarlanan etkinliklerde en yüksek ruh hâli ortalaman ${best.a} günlerinde (${fmt(avg(best.m))}/5). Bugün buna yer var mı?`:"Bugün nasıl hissettiğini günlüğüne yaz. İki kez kaydettiğin etkinlikleri karşılaştırabiliriz."
 }else{
 const match=data.reverse().map(d=>{let set=new Set(terms(d.note+" "+d.a));return {d,score:[...new Set(words)].filter(x=>set.has(x)).length/(new Set([...set,...words]).size||1)}}).sort((a,b)=>b.score-a.score)[0]
 const d=match?.score?match.d:kind===3?data.sort((a,b)=>b.m-a.m)[0]:null
 why=d?(match.score?"Ortak sözcükler":"En yüksek ruh hâli puanı")+" · "+date(d.date):"Eşleşme bulunamadı"
 text=d?`${d.a} · ${d.m}/5\n${d.note||"Bu gün için not yok."}`:"Bu konuda yeterli ipucum yok. Enerji, hedefin veya eski bir notun hakkında sorabilirsin."
 }
 return [q,db.name+", "+text,why]
}
function chat(){
 return narrow("İkizimle konuş",`<section class="hero mini"><canvas></canvas></section>
 <form id="chat" class="row"><input name="q" placeholder="Bir konu sor veya bir anını ara…" aria-label="Sorun" required maxlength="500" autocomplete="off">${submit("Sor")}</form><div class="actions">${["Ben kimim?","Enerjim","Hedefim","Kütüphane"].map((s,i)=>btn("ask:"+i,s)).join("")}</div>
 ${messages.map(([q,a,w])=>`<article><h3 class="ask">${esc(q)}</h3><div class="message">${esc(a)}</div><small>Dayanak · ${esc(w)}</small></article>`).join("")}
 ${messages.length?btn("clear","Sohbeti temizle","plain"):""}<p class="muted">Yerel konu sınıflandırıcısı günlük ve profil bilgilerini kullanarak hazır yanıtları kişiselleştirir. Sohbet geçicidir.</p>`)
}
function ask(s){if(s.trim()){messages.unshift(answer(s));messages.length=Math.min(12,messages.length);render()}}
document.addEventListener("input",ev=>{
 const el=ev.target
 if(el.type==="range")el.previousElementSibling.textContent=el.name==="m"?moods[el.value]:el.value
 if(el.id==="search")$("#results").innerHTML=journalList(el.value)
})
document.addEventListener("click",ev=>{
 const b=ev.target.closest("[data-do]");if(!b)return
 const [id,param]=b.dataset.do.split(":")
 if(id==="entry")return entry(param)
 if(id==="close")return modal.close()
 if(id==="ask")return ask(b.textContent)
 if(id==="delete"){
 if(!confirm("Bu günün kaydı silinsin mi?"))return
 delete db.days[$("#entry").dataset.date];modal.close();persist()
 }else if(id==="switch"){
 demo=!demo;example=sample();db=demo?example:own;messages=[];page="home"
 try{localStorage.setItem("mirror.mode",demo?"demo":"personal")}catch{}
 if(!demo)notify("Kayıtlar bu tarayıcıda şifrelenmeden tutulur.")
 }else if(id==="reset"){
 if(!confirm("Bu tarayıcıdaki kişisel profil, günlük ve mektuplar silinsin mi?"))return
 db=own=blank();persist();page="home"
 }else if(id==="habit"){today().done=!today().done;persist()}
 else if(id==="span")span=+param
 else if(id==="remove"){if(!confirm("Mektup silinsin mi?"))return;db.letters.splice(+param,1);persist()}
 else if(id==="clear")messages=[]
 else {page=id;scrollTo(0,0)}
 render()
})
document.addEventListener("submit",ev=>{
 ev.preventDefault()
 const f=ev.target,data=Object.fromEntries(new FormData(f))
 if(f.id==="chat")return ask(data.q)
 if(f.id==="pick")return entry(data.day)
 if(f.id==="lab")return compare(data)
 if(f.id==="sim"){
 const r=predict(days().slice(-60),data)
 return popup("Odak tahmini · "+fmt(r.value)+" / 5","<p>En benzer üç gün</p>"+r.neighbors.map(d=>`<p class="ask">${date(d.date)} · ${d.a} · ${d.f}/5</p>`).join("")+"<small>Geçmiş kayıtların ortalamasıdır. Geleceği garanti etmez.</small>")
 }
 if(f.id==="entry"){
 db.days[f.dataset.date]={m:+data.m,e:+data.e,f:+data.f,s:+data.s,a:data.a,note:data.note.trim(),done:!!data.done};modal.close()
 }else if(f.id==="profile"){
 Object.assign(db,{name:data.name.trim(),goal:data.goal.trim(),social:+data.social,order:+data.order,explore:+data.explore});page="home"
 }else if(f.id==="mail"){
 if(!data.body.trim())return notify("Mektup boş olamaz.")
 db.letters.unshift({opens:iso(+data.delay),body:data.body.trim()})
 }
 notify(demo?"Demo güncellendi":"Kaydedildi");persist();render();scrollTo(0,0)
})
render()

