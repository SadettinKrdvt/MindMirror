# Doğrulama raporu

İncelenen uygulama sürümü [b74275b](https://github.com/SadettinKrdvt/MindMirror/commit/b74275b). JDK 17 ve Android SDK 35 kullanıldı. Gradle görevleri yerel ortamda yeniden çalıştırıldı.

| Test sınıfı | Geçen | Kapsam |
| --- | ---: | --- |
| [TwinTest](../app/src/test/java/tr/mindmirror/TwinTest.kt) | 15 | Konu seçimi, anı bulma, gün güncelleme, seri ve karar puanları |
| [ForecastTest](../app/src/test/java/tr/mindmirror/ForecastTest.kt) | 5 | Veri eşiği, komşu sayısı, tarih sırası ve sabit odak |
| [ScreenTest](../app/src/test/java/tr/mindmirror/ScreenTest.kt) | 7 | Demo ayrımı, sohbet, analiz, mektup, profil, karar ekranı ve kayıt biçimi |
| [PreviewTest](../app/src/test/java/tr/mindmirror/PreviewTest.kt) | 1 | Dört ekranın Robolectric ile oluşturulması |

**28 test geçti.** Başarısız veya atlanan test yok. Android Lint 0 hata ve 5 uyarı verdi. Geliştirme APK’sı oluşturuldu. Robolectric ekranları gerçek cihazdaki Android Keystore davranışını veya pil tüketimini doğrulamaz.

## Tarayıcı kontrolü

Chromium üzerinde günlük ekleme, arama, sohbet, analiz dönemi seçimi, karar karşılaştırması, odak simülasyonu, mektup mühürleme ve profilin yeniden yükleme sonrasında korunması kontrol edildi. 375 piksel genişlikte gezilen sayfalarda yatay taşma görülmedi. Bu kontrol Android test sayısına dahil değildir.

## Odak modeli performansı

Deniz’in değişiklik yapılmamış 21 günlük demo profilinde ilk beş gün başlangıç verisi sağlar. Kalan 16 günde her günün odak puanı yalnızca o günden önceki kayıtlardan tahmin edilir. Tahminle kayıt arasındaki mutlak farkların ortalaması alınır.

| Yöntem | Ortalama mutlak hata |
| --- | ---: |
| En yakın üç gün | 0,85 puan |
| Önceki tüm günlerin ortalaması | 1,34 puan |

Bu örnekte benzer günleri kullanan yöntem daha düşük hata verdi. Sentetik profil tek kişilik bir gösterimdir. Gerçek kullanıcılar için doğruluk oranı veya genel bir üstünlük çıkarılamaz.

## Yeniden çalıştırma

Proje kökünde `./gradlew testDebugUnitTest lintDebug assembleDebug --rerun-tasks` komutunu çalıştır. Sonuçları aşağıdaki dosyalardan kontrol et.

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/reports/lint-results-debug.html`

Model karşılaştırmasını tekrarlamak için demodan çıkıp yeniden gir. Ayna → Odak simülatörü bölümünde hata tablosuna bak. Kayıtları değiştirirsen sonuçlar farklılaşabilir.
