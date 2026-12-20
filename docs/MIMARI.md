# MindMirror mimarisi

Android uygulaması tek bir Activity içinde çalışır. Kullanıcı bir ekran seçtiğinde MainActivity ilgili görünümü oluşturur. Web sürümü aynı işlevleri ayrı bir JavaScript uygulamasında sunar. İki sürüm arasında ortak sunucu veya veri eşitleme katmanı yoktur.

```mermaid
flowchart TD
  UI[MainActivity] -->|Giriş ve gezinme| S[Studio]
  UI -->|Günlük kaydı| J[Journal]
  J -->|Kişisel profil| V[Vault ve Codec]
  V -->|Şifreli kayıt| P[SharedPreferences]
  J -->|Duygu ve enerji| A[Avatar ve Trend]
  J -->|Son 30 gün| T[Twin]
  J -->|Son 60 kayıt| F[FocusModel]
  J -->|Profil tercihleri| C[Choice]
```

## Bir günü düzenleyince ne olur?

1. [MainActivity](../app/src/main/java/tr/mindmirror/MainActivity.kt) seçilen tarihin kaydını forma getirir. Kullanıcı değerleri değiştirip kaydeder.
2. [Journal.record](../app/src/main/java/tr/mindmirror/Twin.kt) aynı tarihli eski kaydı çıkarır, yenisini ekler ve listeyi tarihe göre sıralar. Böylece aynı gün iki kez sayılmaz.
3. Kişisel modda [Vault](../app/src/main/java/tr/mindmirror/Vault.kt) yeni günlüğü saklar. Demo modunda uygulama bu adımı atlar.
4. Uygulama eski sohbet yanıtlarını temizler. [Visuals](../app/src/main/java/tr/mindmirror/Visuals.kt) yeni değerlerle avatarı ve grafiği çizer.

## Kodda nereden başlamalı?

| Soru | İncelenecek yer |
| --- | --- |
| Ortak kartlar ve kaydırıcılar nasıl üretiliyor? | [Studio.kt](../app/src/main/java/tr/mindmirror/Studio.kt) |
| Odak simülasyonu hangi günleri seçiyor? | [Forecast.kt](../app/src/main/java/tr/mindmirror/Forecast.kt) |
| Web sürümünde veri nerede işleniyor? | [app.js](../web/app.js) içindeki persist, answer ve predict işlevleri |

Android ve web hesaplamaları ayrı kodlarda tutuluyor. Bir formül değiştirildiğinde iki sürümün aynı girdilerle karşılaştırılması gerekir.
