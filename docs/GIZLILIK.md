# Kişisel kayıtların korunması

Sunum için Deniz’in örnek profilini kullan. Demo değişiklikleri kişisel günlüğe kaydedilmez. Android ile web birbirine veri göndermez.

| Konu | Android | Web |
| --- | --- | --- |
| Depolama | Profil, günlük ve mektuplar şifreli bir kayıt olarak SharedPreferences içinde tutulur. | Aynı veriler tarayıcının localStorage alanında düz metin olarak saklanır. |
| Erişim | Anahtar Android Keystore içinde yönetilir. Ayrı uygulama parolası yoktur. | Aynı tarayıcı profiline ve siteye erişen kişi kayıtları görebilir. |
| Silme | Profil → Tüm verilerimi sil | Profil → Tüm kayıtlarımı sil |
| Kurtarma | Uygulama yedeklemeyi kapatır. Uygulamayı kaldırmak kayıtları siler. | Site verilerinin temizlenmesi veya özel pencerenin kapatılması veri kaybına yol açabilir. |

## Android'de kayıt zinciri

[Vault.kt](../app/src/main/java/tr/mindmirror/Vault.kt) günlük nesnesini JSON biçimine dönüştürür. Android Keystore üzerinden alınan anahtarla AES-GCM şifrelemesi uygular. Her kayıtta üretilen başlangıç vektörü şifreli verinin önüne eklenir. Okuma sırasında bütünlük denetimi başarısız olursa uygulama hata ekranı gösterir.

[Manifest](../app/src/main/AndroidManifest.xml) internet izni istemez. [Yedekleme kuralları](../app/src/main/res/xml/backup.xml) tercih dosyalarını bulut yedeği ve cihaz aktarımının dışında tutar.

## Kullanım sırasında dikkat edilecekler

- Web demosunda gerçek sağlık bilgisi, parola veya kimlik bilgisi kullanma. Android'deki ekran yakalama kısıtlaması tarayıcıda uygulanmaz.
- Mektup açılışı cihaz tarihine göre kontrol edilir. Saat değiştirildiğinde içerik erken görünebilir.
- Günlük kaydını silmekle tüm profili silmek farklı işlemlerdir. Tek gün için Günlük → Düzenle → Kaydı sil yolunu kullan.
- İkizin yorumları kullanıcının kendi puanlarına ve tercihlerine dayanır. Bunlardan klinik sonuç çıkarılamaz.
