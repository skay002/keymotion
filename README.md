# KeyMotion

Android özel klavye uygulaması. Bu sürüm 1. aşama kapsamındadır.

## 1. Aşama

- Kotlin `InputMethodService` klavye
- `minSdk 23`, `targetSdk 36`
- Türkçe Q ve İngilizce Q yerleşimleri
- Tek kullanımlık büyük harf (`SHIFT`)
- Sayı ve sembol katmanı
- Emoji katmanı
- Silme tuşuna uzun basıldığında sürekli silme
- Şifre alanlarında sahnenin kapatılması
- Yazılan metnin kaydedilmemesi, loglanmaması veya ağa gönderilmemesi

Mevcut buz sahnesi ve tema sınıfları sonraki aşamalar için korunmuştur.

## Derleme

JDK 17 ve Android SDK Platform 36 gereklidir.

```bash
./gradlew assembleDebug
```

APK çıktısı:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Telefonda test

1. Debug APK’yı telefona aktarın ve kurun.
2. Android Ayarlar > Sistem > Diller ve giriş > Sanal klavye bölümünden KeyMotion’ı etkinleştirin.
3. KeyMotion klavyesini seçili klavye yapın.
4. Bir metin alanına `ğüşiöçĞÜŞİÖÇ` yazın.
5. `TR` / `EN` tuşuyla iki yerleşimi karşılaştırın.
6. `SHIFT` ile büyük harf, `?123` ile sayı/sembol ve `😀` ile emoji katmanlarını deneyin.
7. Silme tuşuna uzun basın; karakterlerin sürekli silindiğini doğrulayın.
8. Şifre alanını açın; sahnenin görünmediğini kontrol edin.
9. Klavyeyi kapatıp yeniden açın; yazılan metnin hiçbir yerde saklanmadığını doğrulayın.
