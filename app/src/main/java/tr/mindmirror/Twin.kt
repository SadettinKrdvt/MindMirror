package tr.mindmirror

import java.time.LocalDate
import java.util.Locale
import kotlin.math.*

val activities = listOf("Yürüyüş","Müzik","Arkadaş","Okuma","Spor","Dinlenme")
val feelings = listOf("Zor","Durgun","Dengeli","İyi","Harika")
data class Day(val date:Long, val mood:Int, val energy:Int, val focus:Int,
               val sleep:Int, val activity:String, val note:String, val habit:Boolean)
data class Letter(val opens:Long, val body:String)
data class Profile(val name:String="Gezgin", val goal:String="Kitap oku",
                   val social:Int=3, val order:Int=3, val explore:Int=3)
data class Journal(val profile:Profile=Profile(), val days:List<Day> = emptyList(),
                   val letters:List<Letter> = emptyList()) {
    fun record(d:Day) = copy(days=(days.filterNot { it.date==d.date } + d).sortedBy { it.date })
    fun recent(now:Long,n:Int) = days.filter { it.date in (now-n+1)..now }
    fun streak(now:Long):Int {
        val dates=days.filter { it.habit }.map { it.date }.toSet()
        var cursor=if(now in dates) now else now-1
        var count=0
        while(cursor-- in dates) count++
        return count
    }
    fun best(now:Long) = recent(now,30).groupBy { it.activity }.filterValues { it.size>=2 }
        .maxByOrNull { (_,list) -> list.map { it.mood }.average() }
    companion object {
        fun sample(now:Long):Journal {
            val days=(0..20).map { i ->
                Day(now-20+i, listOf(3,4,2,5,4,3,5)[i%7],1+(i*3)%5,1+(i*7)%5,
                    6+i%4,activities[i%6],listOf("Kütüphanede projeme başladım.",
                    "Sahilde yürüyüş yaptım.","Sınav hazırlığı yorucuydu.",
                    "Arkadaşımla kahve içtim.")[i%4],i%6!=0)
            }
            return Journal(Profile("Deniz","15 dakika çizim",4,5,2),days,
                listOf(Letter(now,"İlk çizimini sakladın mı? Bugünküyle karşılaştır.")))
        }
    }
}

enum class Topic(val samples:String) {
    ENERGY("enerjim düşük yorgunum uyku uykum dinlenmek bitkin hissediyorum yoruldum gücüm yok"),
    PEOPLE("arkadaşım arkadaşlarımla arkadaş yalnız sosyal insanlarla konuşmak buluşmak ailem"),
    WORK("ders çalışmak sınav odaklanmak iş proje plan hedef hedefim odak nasıl çalışayım alışkanlık"),
    MEMORY("geçmiş geçmişte daha önce ne zaman anılar anılarım hatırla hatırlıyor musun mutluydum günlerim nasıldı"),
    SELF("beni tanıyor musun ben kimim kişiliğim özelliklerim anlat nasıl biriyim karakterim"),
    MOOD("bugün nasılım ne yapayım moralim ruh halim keyfim mutsuzum mutluyum iyi kötü üzgün hissediyorum")
}
data class Reply(val text:String,val evidence:String)

object Twin {
    private fun terms(text:String) = Regex("[a-zçğıöşü]+").findAll(text.lowercase(Locale.forLanguageTag("tr")))
        .map { it.value.take(5) }.filter { it.length>2 }.toList()
    private val training = Topic.entries.associateWith { terms(it.samples) }
    private val vocabulary = training.values.flatten().toSet()

    // Multinomial naive Bayes with uniform priors and add-one smoothing.
    fun topic(question:String):Topic? {
        val words=terms(question).filter { it in vocabulary }
        if(words.isEmpty()) return null
        return training.maxBy { (_,sample) ->
            words.sumOf { w -> ln((1.0+sample.count { it==w })/(sample.size+vocabulary.size)) }
        }.key
    }

    fun answer(question:String, journal:Journal, now:Long):Reply {
        val p=journal.profile
        val days=journal.recent(now,30)
        val today=days.lastOrNull { it.date==now }
        val query=terms(question).toSet()
        val memory=days.asReversed().map { d ->
            val words=terms(d.note+" "+d.activity).toSet()
            d to (words.intersect(query).size.toDouble()/max(1,words.union(query).size))
        }.maxByOrNull { it.second }?.takeIf { it.second>0 }?.first
        val activity=journal.best(now)
        val evidence="Son 30 günde ${days.size} kayıt • Bugünkü enerji ${today?.energy ?: "—"}/5"
        val kind=topic(question)
        val message=when(kind) {
            Topic.ENERGY -> if(today==null) "Bugünkü enerjini kaydedersen önerimi ona göre ayarlayabilirim."
                else if(today.energy<=2) "Bugün kendine alan aç. «${p.goal}» için yalnızca iki dakikalık bir başlangıç yeterli olabilir."
                else "Enerjini ${today.energy}/5 seçtin. «${p.goal}» için 15 dakika ayırıp sonra yeniden değerlendirmek ister misin?"
            Topic.PEOPLE -> if(p.social>=4) "Bir arkadaşını «${p.goal}» hedefine ortak etmeyi düşünür müsün?"
                else "Önce kendine biraz vakit ayırıp sonra güvendiğin birine kısa bir mesaj yazabilirsin."
            Topic.WORK -> if(p.order>=4) "«${p.goal}» için ilk adımı yaz ve takviminde yer aç. Son 7 günün ${journal.recent(now,7).count { it.habit }} gününde hedefini tamamladın."
                else "«${p.goal}» için iki küçük başlangıç düşün. Şu an en kolay geleni seç."
            Topic.SELF -> "Tercihlerine göre ${if(p.social>3) "birlikte" else "kendi hızında"} ilerlemeyi, ${if(p.order>3) "planlı çalışmayı" else "esnek kalmayı"} ve ${if(p.explore>3) "yenilikleri" else "tanıdık yolları"} seçiyorsun. Bu tarif sana uyuyor mu?"
            Topic.MEMORY -> {
                val d=memory ?: days.maxByOrNull { it.mood }
                if(d==null) "Henüz bir anı kaydetmedin." else "${LocalDate.ofEpochDay(d.date)} • ${d.activity} • ${d.mood}/5\n${d.note.ifBlank { "Bu gün için not yok." }}"
            }
            Topic.MOOD -> if(activity!=null) "Tekrarlanan etkinlikler arasında en yüksek ortalama «${activity.key}» günlerinde (${activity.value.size} kayıt). Bugün buna yer var mı? Bu bir neden-sonuç ilişkisi göstermez."
                else "Bugünü bir kelimeyle nasıl anlatırdın? Bir etkinliği en az iki gün kaydettiğinde ortalamaları karşılaştırabiliriz."
            null -> if(memory!=null) "Bir notun aklıma geldi. ${LocalDate.ofEpochDay(memory.date)} • ${memory.note.ifBlank { memory.activity }}"
                else "Bu konuda yeterli ipucum yok. Enerji, arkadaşlar, hedefin veya geçmiş kayıtların hakkında sorabilirsin."
        }
        return Reply("${p.name}, $message",when(kind) {
            Topic.PEOPLE,Topic.SELF -> "Profil • Sosyallik ${p.social}, düzen ${p.order}, keşif ${p.explore} / 5"
            Topic.WORK -> "Düzen tercihi ${p.order}/5 • Son 7 gün"
            Topic.MEMORY,null -> if(memory!=null) "Günlükte ortak sözcükler • Son 30 gün" else if(kind==Topic.MEMORY) "Son 30 günün en yüksek ruh hâli puanı" else "Konu eşleşmedi"
            else -> evidence
        })
    }
}

data class Choice(val joy:Int,val progress:Int,val effort:Int) {
    fun score(p:Profile,energy:Int):Int {
        val weights=listOf(2+p.explore,2+p.order,7-energy)
        return (20.0*(joy*weights[0]+progress*weights[1]+(6-effort)*weights[2])/weights.sum()).roundToInt()
    }
}
