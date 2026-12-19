package tr.mindmirror

import android.app.AlertDialog
import android.os.Bundle
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Page { HOME, CHAT, STATS, PROFILE, ENTRY, LAB, MAIL, DIARY, SIM }
class MainActivity:Studio() {
    private val vault by lazy { Vault(this) }
    private val today get()=LocalDate.now().toEpochDay()
    private var journal=Journal()
    private var demo=false
    private var page=Page.HOME
    private var span=7
    private var selected=today
    private val messages=mutableListOf<Pair<String,Reply>>()
    private val current get()=journal.days.find { it.date==today }
    private fun date(d:Long)=LocalDate.ofEpochDay(d).format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.forLanguageTag("tr")))
    private fun notice(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        load()
    }
    private fun load() {
        try {
            journal=vault.read()
            demo=false
            messages.clear()
            show(Page.HOME)
        } catch(e:Exception) {
            AlertDialog.Builder(this).setTitle("Yerel kayıt açılamadı")
                .setMessage("Verilerin üzerine yazılmadı. Ekran kilidini kontrol edip tekrar dene.")
                .setPositiveButton("Yeniden dene"){_,_->load()}
                .setNegativeButton("Kapat"){_,_->finish()}.setCancelable(false).show()
        }
    }
    private fun save(j:Journal,next:Page=Page.HOME) {
        try { if(!demo) vault.save(j) }
        catch(e:Exception) { notice("Kayıt başarısız. Cihaz kilidini ve boş alanı kontrol et."); return }
        journal=j
        messages.clear()
        show(next)
    }
    private fun confirm(text:String,yes:()->Unit) {
        AlertDialog.Builder(this).setTitle(text).setNegativeButton("Vazgeç",null)
            .setPositiveButton("Onayla"){_,_->yes()}.show()
    }
    @Deprecated("Framework navigation")
    override fun onBackPressed() { if(page==Page.HOME) finish() else show(Page.HOME) }

    private fun show(next:Page) {
        currentFocus?.let { getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(it.windowToken,0) }
        page=next
        val root=column().apply {
            setBackgroundColor(ink)
            setOnApplyWindowInsetsListener { v,w ->
                v.setPadding(w.systemWindowInsetLeft,w.systemWindowInsetTop,w.systemWindowInsetRight,w.systemWindowInsetBottom)
                w
            }
        }
        val body=column().apply {
            setPadding(dp(18),dp(12),dp(18),dp(26))
            line("MindMirror   /   "+if(demo) "DEMO" else date(today),15,lilac,true).apply {
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.orbit,0,0,0)
                compoundDrawablePadding=dp(10)
            }
            if(demo) action("Demodan çık") { load() }
            when(next) {
                Page.HOME -> home()
                Page.ENTRY -> entry()
                Page.CHAT -> chat()
                Page.STATS -> stats()
                Page.PROFILE -> profile()
                Page.MAIL -> mail()
                Page.LAB -> lab()
                Page.DIARY -> diary()
                Page.SIM -> simulate()
            }
        }
        val scroller=ScrollView(this)
        scroller.addView(body)
        root.addView(scroller,LinearLayout.LayoutParams(-1,0,1f))
        root.row {
            setPadding(dp(6),0,dp(6),dp(10))
            listOf("Ayna","İkizim","Analiz","Profil").forEachIndexed { i,s ->
                action(s,i==page.ordinal) { show(Page.entries[i]) }
            }
        }
        setContentView(root)
        root.requestApplyInsets()
    }
    private fun LinearLayout.orb(size:Int) {
        val d=current
        addView(Avatar(this@MainActivity,d?.mood ?: 3,d?.energy ?: 3,journal.profile).apply {
            contentDescription="Dijital ikiz • "+(d?.let { feelings[it.mood-1] } ?: "Bugün kayıt yok")
        },-1,dp(size))
    }
    private fun LinearLayout.home() {
        title("Merhaba, ${journal.profile.name}")
        orb(194)
        val d=current
        line(d?.let { "${feelings[it.mood-1]}   ·   Enerji ${it.energy}/5   ·   Odak ${it.focus}/5" }
            ?: "Bugün kendini nasıl hissediyorsun?",16,mint,true).gravity=Gravity.CENTER
        action(if(d==null) "Bugünü kaydet" else "Bugünü düzenle",true) { selected=today; show(Page.ENTRY) }
        if(!demo && journal.days.isEmpty()) action("21 günlük demoyu aç") { startDemo() }
        card {
            tag("GÜNLÜK HEDEF")
            line(journal.profile.goal,20,paper,true)
            line("${journal.streak(today)} günlük seri   •   ${journal.recent(today,7).count { it.habit }}/7 gün")
            if(d!=null) action(if(d.habit) "Tamamlandı  ✓   Geri al" else "Hedefi tamamladım") {
                save(journal.record(d.copy(habit=!d.habit)))
            }
        }
        row {
            action("Karar laboratuvarı") { show(Page.LAB) }
            action("Mektuplar · ${journal.letters.count { it.opens<=today }}") { show(Page.MAIL) }
        }
        action("Odak simülatörü") { show(Page.SIM) }
        action("Günlüğü aç  ·  ${journal.days.size} kayıt") { show(Page.DIARY) }
        if(journal.days.isEmpty()) action("İkizimi tanımla") { show(Page.PROFILE) }
    }
    private fun startDemo() {
        journal=Journal.sample(today)
        demo=true
        messages.clear()
        show(Page.HOME)
    }
    private fun LinearLayout.entry() {
        val old=journal.days.find { it.date==selected }
        title(date(selected))
        card {
            val mood=scale("Ruh hâli",old?.mood ?: 3,labels=feelings)
            val energy=scale("Enerji",old?.energy ?: 3)
            val focus=scale("Odak",old?.focus ?: 3)
            val sleep=scale("Uyku (saat)",old?.sleep ?: 7,0,24)
            val activity=scale("Etkinlik",activities.indexOf(old?.activity).coerceAtLeast(0)+1,1,activities.size,activities)
            val note=field("Bugünden ne kalsın?",old?.note.orEmpty(),1000,3)
            val habit=CheckBox(this@MainActivity).apply {
                text="Hedef tamamlandı • ${journal.profile.goal}"
                isChecked=old?.habit ?: false
                setTextColor(paper)
            }
            addView(habit)
            action("Kaydet",true) {
                save(journal.record(Day(selected,mood.progress,energy.progress,focus.progress,sleep.progress,
                    activities[activity.progress-1],note.text.toString().trim(),habit.isChecked)))
            }
            if(old!=null) action("Bu kaydı sil") {
                confirm("Bu gün silinsin mi?") { save(journal.copy(days=journal.days-old)) }
            }
        }
    }
    private fun LinearLayout.diary() {
        title("Günlüğüm")
        action("Başka bir gün seç",true) {
            val d=LocalDate.now()
            android.app.DatePickerDialog(this@MainActivity,{_,y,m,n->
                selected=LocalDate.of(y,m+1,n).toEpochDay()
                show(Page.ENTRY)
            },d.year,d.monthValue-1,d.dayOfMonth).apply {
                datePicker.maxDate=System.currentTimeMillis()
            }.show()
        }
        val search=field("Not veya etkinlik ara")
        val items=column()
        addView(items)
        fun refresh(q:String) {
            items.removeAllViews()
            val matches=journal.days.asReversed().filter { (it.note+" "+it.activity).contains(q,true) }
            if(matches.isEmpty()) items.line("Kayıt bulunamadı.")
            matches.take(50).forEach { d -> items.card {
                tag(date(d.date))
                line("${feelings[d.mood-1]}  ·  ${d.activity}",18,paper,true)
                if(d.note.isNotBlank()) line(d.note)
                action("Düzenle") { selected=d.date; show(Page.ENTRY) }
            } }
            if(matches.size>50) items.line("Son 50 eşleşme gösteriliyor. Eski kayıtlar için tarih seç.")
        }
        refresh("")
        search.addTextChangedListener(object:android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int) {}
            override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int) {}
            override fun afterTextChanged(s:android.text.Editable?) { refresh(s.toString()) }
        })
    }
    private fun LinearLayout.profile() {
        title("İkizimin profili")
        val p=journal.profile
        card {
            tag("BENİ TANI")
            val name=field("Bana nasıl seslenilsin?",p.name,26)
            val goal=field("Günlük hedefim",p.goal,65)
            line("1 hiç uymuyor   ·   5 tam bana göre")
            val a=scale("Birlikte vakit geçirmek beni besler",p.social)
            val b=scale("Önceden plan yapmayı severim",p.order)
            val c=scale("Yeni yollar denemeyi severim",p.explore)
            action("Profili kaydet",true) {
                val next=Profile(name.text.toString().trim(),goal.text.toString().trim(),a.progress,b.progress,c.progress)
                if(next.name.isBlank() || next.goal.isBlank()) notice("Ad ve hedef gir.")
                else save(journal.copy(profile=next))
            }
            line("Hedef değişirse geçmiş günlerdeki tamamlanma işaretleri korunur.",13)
        }
        card {
            tag("GİZLİLİK")
            line("Kayıtlar yalnızca cihazda şifreli tutulur. Sohbet belleği geçicidir. Uygulamayı kaldırınca kayıtların silinir. Bu araç tıbbi değerlendirme yapmaz.")
            if(!demo) {
                action("21 günlük demoyu aç") { startDemo() }
                action("Tüm verilerimi sil") {
                    confirm("Profil, günlük ve mektuplar kalıcı olarak silinsin mi?") {
                        try { vault.clear(); load() } catch(e:Exception) { notice("Silinemedi.") }
                    }
                }
            }
        }
    }
    private fun LinearLayout.chat() {
        title("İkizimle konuş")
        orb(120)
        fun ask(s:String) {
            if(s.isBlank()) { notice("Bir soru yaz."); return }
            messages.add(0,s to Twin.answer(s,journal,today))
            if(messages.size>12) messages.removeAt(12)
            show(Page.CHAT)
        }
        val query=field("Bir konu sor veya anı ara…")
        action("İkizime sor",true) { ask(query.text.toString()) }
        row {
            listOf("Ben kimim?","Enerjim","Hedefim").forEach { q -> action(q) { ask(q) } }
        }
        if(messages.isEmpty()) line("Küçük bir yerel model konuyu seçer. Yanıtlar profilinden ve son 30 günlük notlarından hazırlanır. Örneğin “Kütüphane” yazmayı dene.")
        messages.forEach { (q,r) -> card {
            line(q,15,lilac,true)
            line(r.text,17,paper)
            line("Dayanak  ·  ${r.evidence}",13,mint)
        } }
        if(messages.isNotEmpty()) action("Sohbeti temizle") { messages.clear();show(Page.CHAT) }
    }

    private fun LinearLayout.stats() {
        title("Zaman içindeki ben")
        row {
            listOf(7,14,30).forEach { n -> action("$n gün",span==n) { span=n; show(Page.STATS) } }
        }
        val days=journal.recent(today,span)
        if(days.isEmpty()) {
            line("Bu dönemde kayıt yok.")
            action("Bugünü kaydet") { selected=today;show(Page.ENTRY) }
            return
        }
        fun avg(values:List<Int>)=String.format(Locale.forLanguageTag("tr"),"%.1f",values.average())
        card {
            tag("${days.size} / $span GÜN KAYITLI")
            line("${date(today-span+1)} — ${date(today)}",14)
            addView(Trend(this@MainActivity,days,today,span),-1,dp(155))
            line("●  Ruh hâli    ${avg(days.map { it.mood })} / 5",16,mint)
            line("●  Enerji         ${avg(days.map { it.energy })} / 5",16,lilac)
            line("●  Odak          ${avg(days.map { it.focus })} / 5",16,coral)
            line("Uyku ortalaması ${avg(days.map { it.sleep })} saat. Boş günler ortalamaya katılmaz.")
        }
        card {
            tag("ETKİNLİK VE RUH HÂLİ")
            days.groupBy { it.activity }.entries.sortedByDescending { it.value.map { d->d.mood }.average() }
                .forEach { (a,list) -> line("$a   ·   ${avg(list.map { it.mood })}/5   ·   ${list.size} gün",16,paper) }
            line("Birlikte gözlenmeleri, birinin diğerine neden olduğunu göstermez.",13)
        }
        action("Günlüğü aç") { show(Page.DIARY) }
    }

    private fun LinearLayout.simulate() {
        title("Odak simülatörü")
        val data=journal.days.filter { it.date<=today }.takeLast(60)
        line("Uyku, enerji ve etkinliği değiştir. En yakın üç kaydındaki ortalama odağı gör.")
        if(data.size<5) {
            line("En az 5 gün gerekiyor. ${5-data.size} kayıt kaldı.")
            if(!demo) action("21 günlük demoyu aç") { startDemo() }
            return
        }
        fun fmt(n:Double)=String.format(Locale.forLanguageTag("tr"),"%.2f",n)
        card {
            val sleep=scale("Uyku (saat)",7,0,24)
            val energy=scale("Enerji",3)
            val activity=scale("Etkinlik",1,1,activities.size,activities)
            action("Senaryoyu hesapla",true) {
                val q=Scenario(sleep.progress,energy.progress,activities[activity.progress-1])
                val result=FocusModel.estimate(data,q)!!
                val details=result.neighbors.joinToString("\n") {
                    "${date(it.date)} • ${it.activity} • ${it.focus}/5"
                }
                AlertDialog.Builder(this@MainActivity).setTitle("Odak tahmini  ${fmt(result.focus)} / 5")
                    .setMessage("Benzer günler\n$details\n\nGeçmiş örneklerin ortalamasıdır. Geleceği garanti etmez.")
                    .setPositiveButton("Yeni senaryo",null).show()
            }
        }
        card {
            tag("MODEL KENDİNİ SINIYOR")
            val audit=FocusModel.audit(data)
            if(audit==null) line("8 kayıttan itibaren geçmiş tahminlerin hatası burada görünür.")
            else {
                line("${audit.count} gün üzerinden ortalama mutlak hata")
                line("Benzer günler    ${fmt(audit.error)} puan",17,mint,true)
                line("Basit ortalama    ${fmt(audit.baseline)} puan",17,lilac,true)
                line("Düşük hata daha iyi. Her gün için sadece önceki günler kullanıldı. Son 60 kaydın ilk 5 günü başlangıç örneğidir.")
            }
        }
    }

    private fun LinearLayout.lab() {
        title("Karar laboratuvarı")
        line("İki seçenek için keyif, hedefine katkı ve gereken çabayı puanla. 1 düşük, 5 yüksek.")
        val inputs=mutableListOf<()->Pair<String,Choice>>()
        for(s in listOf("A","B")) card {
            tag("SEÇENEK $s")
            val name=field("Örn. "+if(s=="A") "Proje çalışması" else "Sahilde yürüyüş","",60)
            val joy=scale("Keyif",3)
            val progress=scale("Hedefe katkı",3)
            val effort=scale("Çaba",3)
            inputs.add { name.text.toString().ifBlank { s } to Choice(joy.progress,progress.progress,effort.progress) }
        }
        val energy=scale("Şu anki enerji",current?.energy ?: 3)
        action("İki yolu karşılaştır",true) {
            val (a,b)=inputs.map { it() }
            val p=journal.profile
            fun result(e:Int):String {
                val x=a.second.score(p,e)
                val y=b.second.score(p,e)
                return "Enerji $e/5\n${a.first}  $x   •   ${b.first}  $y\n"+when {
                    x==y -> "Eşit uyum"
                    x>y -> "${a.first} önde"
                    else -> "${b.first} önde"
                }
            }
            val e=energy.progress
            AlertDialog.Builder(this@MainActivity).setTitle("Profilinle uyum / 100")
                .setMessage(result(e)+"\n\nEnerjin değişseydi…\n"+result(if(e<=3) 5 else 1)+
                    "\n\nKeyfi keşif tercihin, hedefe katkıyı düzen tercihin ağırlıklandırır. Enerji düştükçe az çaba avantaj sağlar. Karar sana ait.")
                .setPositiveButton("Düzenle",null).show()
        }
    }

    private fun LinearLayout.mail() {
        title("Gelecekteki bana")
        card {
            val text=field("Bugünden bir mesaj bırak","",1500,4)
            val delay=scale("Kaç gün sonra açılsın?",7,1,365)
            line("Açılış cihaz tarihine bağlıdır. Uygulamayı o gün veya sonrasında açarak okuyabilirsin.",13)
            action("Mektubu mühürle",true) {
                val value=text.text.toString().trim()
                if(value.isBlank()) notice("Mektup boş olamaz.")
                else save(journal.copy(letters=journal.letters+Letter(today+delay.progress,value)),Page.MAIL)
            }
        }
        journal.letters.sortedBy { it.opens }.forEach { l -> card {
            tag(date(l.opens))
            if(l.opens<=today) line(l.body,17,paper)
            else line("Mühürlü  •  ${l.opens-today} gün kaldı",17,lilac,true)
            action("Mektubu sil") { confirm("Mektup silinsin mi?") {
                save(journal.copy(letters=journal.letters-l),Page.MAIL)
            } }
        } }
    }
}
