# MindMirror • Kişisel dijital ikiz

<img src="docs/home.png" width="23%" alt="Ayna"> <img src="docs/chat.png" width="23%" alt="Sohbet"> <img src="docs/stats.png" width="23%" alt="Analiz"> <img src="docs/model.png" width="23%" alt="Odak simülatörü">

Kotlin ile yazılmış, internet izni gerektirmeyen Android bitirme projesi. Kullanıcı günlük tutar, hareketli avatarla etkileşir ve kendi kayıtlarına dayanarak iki farklı senaryoyu karşılaştırır. Uygulama öz değerlendirme içindir. Psikolojik test, tanı ya da profesyonel danışmanlık sunmaz.

## Sunum ve kullanım rehberi

| İhtiyaç | Belge |
| --- | --- |
| Beş dakikalık tanıtımı planlamak | [Jüri sunumu](SUNUM.md) |
| Uygulamayı adım adım denemek | [Ekran akışları](docs/SENARYOLAR.md) |
| Bir kaydın hangi bileşenlerden geçtiğini göstermek | [Mimari ve veri akışı](docs/MIMARI.md) |
| Tahmin ve karar puanlarını açıklamak | [Model örnekleri](docs/MODELLER.md) |
| Testlerin kapsamını ve ölçülen hatayı incelemek | [Doğrulama raporu](docs/TESTLER.md) |
| Verilerin nerede tutulduğunu öğrenmek | [Gizlilik ve silme](docs/GIZLILIK.md) |

### Mac üzerinde hızlı deneme

1. [Kaynak arşivini indir](https://github.com/SadettinKrdvt/MindMirror/archive/refs/heads/main.zip) ve çıkar.
2. Finder üzerinden **web → index.html** dosyasını Safari veya Chrome ile aç. Bu deneme için Android Studio gerekmez.
3. Deniz’in örnek profilinde **Karar laboratuvarı** ekranını aç. Enerjiyi 5 seçip **İki yolu karşılaştır** düğmesine bas. Proje ve mola seçeneklerinin sırasını iki enerji düzeyinde karşılaştır.
4. **Demodan çık** ile kendi profiline geçebilirsin. Web kayıtları şifrelenmeden tutulduğu için örnek veri kullan.

### Android Studio ile ilk çalıştırma

1. Android Studio Ladybug veya üzeri ile settings.gradle içeren proje kökünü aç. Gradle JDK 17, Android SDK 35 ve Build Tools 35.0.0 kullan.
2. İlk Gradle eşitlemesi için internet gerekir. Android 8.0 veya üzeri bir telefon ya da emülatör seçip app modülünü çalıştır.
3. Ayna ekranında **21 günlük demoyu aç** seçeneğine dokun. Kayıtlı kullanıcılarda bu seçenek Profil sayfasındadır. **Demodan çık** ile kişisel verilerine dön. Demo değişiklikleri kalıcı olmaz.
4. Kendi adını, günlük hedefini ve üç tercihini Profil ekranında kaydet. Her tarih için bir kayıt tutulur. Eski kayıtları Günlük üzerinden düzenleyebilirsin.

Terminal doğrulaması için macOS ve Linux üzerinde aşağıdaki komutu kullan. Windows'ta ./gradlew yerine gradlew.bat yaz.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

APK app/build/outputs/apk/debug/app-debug.apk dosyasına yazılır. Test raporu app/build/reports/tests/testDebugUnitTest/index.html altında oluşur. GitHub Actions her push için aynı kontrolleri çalıştırır ve geliştirme APK’sını artefakt olarak saklar. Farklı makinelerde debug imzaları değişebilir. Uygulamayı kaldırmak günlük verilerini siler.

## Modüller

| Bölüm | İşlev |
| --- | --- |
| Ayna | Ruh hâline göre değişen ifade, enerjiye bağlı hareket hızı, seri ve günlük hedef |
| Günlük | Tarih seçimi, not arama, geçmiş günü düzenleme ve silme |
| İkizim | Altı konu, son 30 gün içinden anı bulma ve cevap dayanağı |
| Analiz | 7, 14 veya 30 günlük ruh hâli, enerji, odak, uyku ve etkinlik karşılaştırması |
| Odak simülatörü | Üç komşu ile kişisel tahmin ve geçmişe dönük hata ölçümü |
| Karar laboratuvarı | Farklı enerji düzeylerinde iki seçeneği karşılaştırma |
| Mektuplar | Cihaz tarihine göre 1–365 gün sonra okunabilen notlar |
| Profil | Sosyallik, düzen, keşif, kişisel hedef ve verileri silme |

## Model nasıl çalışır?

**Twin.kt** soru içindeki kelimeleri Türkçe küçük harfe çevirip ilk beş karakterini alır. Küçük bir el yapımı sözcük kümesiyle eğitilen çok terimli Naive Bayes sınıflandırıcısı eşit önsel olasılık ve Laplace düzeltmesi kullanır. Anı arama için sorgu ve notların sözcük kümeleri arasındaki Jaccard benzerliği hesaplanır. Cevaplar yerel şablonlardan üretilir. Genel amaçlı bir dil modeli yoktur. Kısa kökler, eş anlamlılar ve olumsuz ifadeler hatalı eşleşebilir.

**Forecast.kt** en fazla son 60 kaydı kullanır. Mesafe, enerji farkının mutlak değerinin iki katı artı mutlak uyku farkıdır. Etkinlik değiştiyse 3 eklenir. En yakın üç günün ortalama odak puanı döner. Eşit mesafede yeni kayda öncelik verilir. Beş kayıttan önce tahmin üretilmez. Sekiz kayıttan itibaren her test günü için yalnızca daha eski kayıtlar kullanılır. Ortalama mutlak hata, geçmiş ortalamasını kullanan basit modelle karşılaştırılır. Bu değerler kişinin öz bildirimlerine dayanır. Örnek veriler gerçek kullanıcı başarımını göstermez.

**Choice** keyif, hedefe katkı ve ters çevrilmiş çabanın ağırlıklı ortalamasını 20 ile çarpar. Ağırlıklar sırasıyla 2 + keşif, 2 + düzen ve 7 − enerjidir. Sonuç 20–100 arasındadır ve olasılık belirtmez.

## Veri ve sınırlar

Vault.kt Android Keystore ile üretilen AES anahtarını kullanır. Günlük, profil ve mektuplar tek bir AES-GCM şifreli kayıt içinde cihazda tutulur. Uygulama ağ izni istemez. Android yedekleme kapalıdır. Cihazın kilidini açabilen biri uygulamayı da açabilir. Mektup tarihi cihaz saatine bağlıdır. Tarih değiştirilerek erken okunabilir. Sistem bildirimi yoktur.

Sohbet belleği en fazla 12 soru tutar. Kayıt değişince veya uygulama etkinliği yeniden oluşturulunca temizlenir. Hedef güncellemesi geçmiş tamamlanma işaretlerini korur. Günlük araması son 50 eşleşmeyi gösterir.

[Sunum akışı ve cihaz kontrolü](SUNUM.md)

## Tarayıcıda deneme

Proje klasöründe `python3 -m http.server 3000 --bind 127.0.0.1 --directory web` komutunu çalıştırıp http://localhost:3000 adresini aç. Python kurulu değilse web klasöründeki index.html dosyasını doğrudan açabilirsin. Dosya olarak açıldığında tarayıcı ayarlarına göre kalıcı kayıt kısıtlanabilir.

İlk açılışta Deniz'in örnek profili yüklenir. Demodan çık düğmesi kişisel profile geçer. Demo değişiklikleri geçicidir. Kişisel kayıtlar yalnızca bu tarayıcının localStorage alanında **şifrelenmeden** tutulur. Hassas veri kullanma. Android ile eşitleme yapılmaz. Profil ekranından yerel kayıtları silebilirsin.
