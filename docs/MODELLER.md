# İkiz nasıl yanıt veriyor?

## Konu seçimi ve anı bulma

[Twin.kt](../app/src/main/java/tr/mindmirror/Twin.kt) önce Türkçe küçük harfe dönüştürür. İki karakterden uzun kelimelerin ilk beş harfini alır. Böylece “kütüphane” ve “kütüphanede” aynı “kütüp” parçasını üretir.

- **Konu seçimi** için altı elle hazırlanmış örnek sözcük grubu kullanılır. Çok terimli Naive Bayes, bilinen sözcüklerin her gruptaki log olasılıklarını toplar. Bir sözcüğün hiç görülmediği gruplara sıfır olasılık vermemek için her sayıma bir eklenir. Sözlükte tek bir eşleşme yoksa konu boş kalır.
- **Anı arama** son 30 gündeki notları ve etkinlikleri tarar. Jaccard benzerliği, ortak sözcük sayısının iki kümedeki toplam benzersiz sözcük sayısına oranıdır. Tek sözcüklü bir sorgu üç benzersiz sözcüğü olan bir notta geçiyorsa puan 1/3 olur.
- **Yanıt** seçilen konuya uygun şablonun profil ve kayıtlarla doldurulmasıyla oluşur. Kullanıcı kayıtları değiştikçe yanıt değişebilir. Konu sınıflandırıcısının sözcük listesi sabit kalır.

## Odak tahmini için elle kontrol

[FocusModel](../app/src/main/java/tr/mindmirror/Forecast.kt) en az beş kayıt ister. Örnek senaryoda enerji 3, uyku 7 saat ve etkinlik yürüyüş olsun. Mesafe hesabında enerji farkının mutlak değeri ikiyle çarpılır, mutlak uyku farkı eklenir. Etkinlik farklıysa üç puan daha eklenir.

| Gün | Enerji | Uyku | Etkinlik | Mesafe | Odak |
| --- | ---: | ---: | --- | ---: | ---: |
| A | 3 | 7 | Yürüyüş | 0 | 4 |
| B | 3 | 8 | Yürüyüş | 1 | 3 |
| C | 4 | 7 | Yürüyüş | 2 | 5 |
| D | 3 | 7 | Müzik | 3 | 2 |
| E | 1 | 6 | Yürüyüş | 5 | 1 |

En yakın üç gün A, B ve C olur. Tahmin **(4 + 3 + 5) / 3 = 4** çıkar. Eşit mesafede daha yeni gün önceliklidir. Odak değeri komşular seçildikten sonra kullanılır.

## Karar puanı

Karar laboratuvarı tercih ağırlıklarını doğrudan uygular. Keyif ağırlığı 2 + keşif, katkı ağırlığı 2 + düzen, çaba ağırlığı 7 − enerjidir. Çaba için 6 − çaba puanı kullanılır. Ağırlıklı ortalama 20 ile çarpılarak yuvarlanır. Sonuç 20 ile 100 arasında bir uyum puanıdır. Başarı olasılığı olarak yorumlanmamalıdır.
