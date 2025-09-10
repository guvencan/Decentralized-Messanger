# Decentralized Messanger

Bu repo, lokal WiFi ağı üzerinden merkezi sunucu olmadan şifreli mesajlaşma sağlayan **Android (Kotlin)** proje iskeletidir. README genişletildi ve temel çalışma kodları eklendi (Crypto, Discovery, Connection).

## 🎯 Hedef
- Lokal WiFi üzerinden cihazları keşfetmek
- ECDH (X25519) ile ortak anahtar oluşturmak
- HKDF ile simetrik anahtar türetmek
- AES-GCM ile mesajları şifreleyip iletmek
- Room DB'de mesaj geçmişini saklamak

## 🚀 Kısa kullanım
1. Repo'yu indirip Android Studio'da açın.
2. `build.gradle` dosyalarında AndroidX + Hilt konfigürasyonlarını tamamlayın.
3. Uygulamayı iki cihazda aynı ağa bağlayıp çalıştırın.
    - **DiscoveryService** UDP paketleri ile peer'leri bulur.
    - **ConnectionService** TCP üstünden mesaj aktarır.
4. Mevcut implementasyon demo amaçlıdır; TODO’lar tamamlanmalı.

## 📂 Dosya yapısı
- `crypto/` — **CryptoManagerImpl**: X25519 + HKDF + AES-GCM
- `network/DiscoveryServiceImpl.kt` — UDP broadcast discovery
- `network/ConnectionServiceImpl.kt` — TCP server + client (satır bazlı JSON iletim)
- `ui/` — Basit Compose ekranı (**TODO**)

## 🔒 Güvenlik notları
- Private/public anahtarların byte[] encode/decode işlemleri platforma göre değişebilir.
- Production için **AndroidKeyStore** kullanılmalı.
- Bu proje eğitim amaçlıdır; hata yönetimi, performans ve key storage iyileştirilmeli.

## 🌐 Portlar
- Discovery (UDP): **54545**
- Messaging (TCP): **55555**

## 📌 Yol haritası
- [ ] Grup sohbet desteği
- [ ] Dosya transferi
- [ ] Daha sağlam framing (length-prefixed)
- [ ] TLS-over-TCP
- [ ] Android Keystore entegrasyonu

---
