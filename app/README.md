# Decentralized WiFi Chat

Bu repo, lokal WiFi ağı üzerinden merkezi sunucu olmadan şifreli mesajlaşma sağlayan **Android (Kotlin)** proje iskeletidir. README genişletildi ve temel çalışma kodları eklendi (Crypto, Discovery, Connection).

## Hedef
- Lokal WiFi üzerinden cihazları keşfetmek
- ECDH (X25519) ile ortak anahtar oluşturmak
- HKDF ile simetrik anahtar türetmek
- AES-GCM ile mesajları şifreleyip iletmek
- Room DB'de mesaj geçmişini saklamak

## Kısa kullanım
1. Repo'yu indirip Android Studio'da açın.
2. build.gradle.scripts güncellemeleri gerekebilir (AndroidX, Hilt setupları).
3. Uygulamayı iki cihazda aynı ağa bağlayıp çalıştırın — DiscoveryService UDP paketleri ile peer'leri bulur.
4. Mevcut implementasyon demo mantıklı gönder/receive iş akışı sağlar; TODO'lar tamamlanmalı.

## Dosyalar
- `crypto/` — CryptoManagerImpl: X25519 + HKDF + AES-GCM
- `network/DiscoveryServiceImpl.kt` — UDP broadcast discovery
- `network/ConnectionServiceImpl.kt` — TCP server + client (satır bazlı JSON iletim)
- `ui/` — Basit Compose ekranı (TODO)

## Güvenlik notları
- Private/public anahtarların byte[] encode/decode'ü platforma göre farklılık gösterir; production için AndroidKeyStore kullanın.
- Bu örnek eğitim amaçlıdır; performans, hata/exception handling ve key storage iyileştirilmeli.

## Portlar
- Discovery (UDP): 54545
- Messaging (TCP): 55555

## Daha fazla
Geliştirmemi ister misin: grup sohbet, dosya transferi, daha sağlam framing (length-prefixed), TLS-over-TCP, Android Keystore entegrasyonu?
