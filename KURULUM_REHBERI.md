# TheBlinded Client — Kurulum Rehberi

## 📋 Gereksinimler

- **Java 21+** (OpenJDK veya Oracle JDK)
- **Gradle 8.10+** (otomatik indirilir)
- **Minecraft Launcher** (Fabric profili)
- **Fabric Loader 0.16.10+**

## 🔧 Adım 1: Java Kurulumu

### Windows
1. [OpenJDK 21](https://jdk.java.net/21/) indir
2. Kur ve `JAVA_HOME` ortam değişkenini ayarla:
   ```
   JAVA_HOME=C:\Program Files\jdk-21
   ```
3. Kontrol et:
   ```cmd
   java -version
   ```

## 📦 Adım 2: Projeyi Derle

### Windows CMD
```cmd
cd C:\Users\dalha\OneDrive\Desktop\theblinded\theblinded-client
gradlew.bat build
```

### PowerShell
```powershell
cd "C:\Users\dalha\OneDrive\Desktop\theblinded\theblinded-client"
.\gradlew.bat build
```

**Çıktı**: `build/libs/theblinded-client-1.0.0.jar`

## 🎮 Adım 3: Minecraft Kurulumu

### Fabric Loader Kurma
1. [Fabric Installer](https://fabricmc.net/use/) indir
2. Çalıştır ve "Install" seç
3. Minecraft 1.21.4 seç
4. Launcher'da "Fabric" profili seç

### Mod Yükleme
1. `.minecraft/mods/` klasörünü aç:
   ```
   %APPDATA%\.minecraft\mods\
   ```
2. `theblinded-client-1.0.0.jar` dosyasını buraya kopyala
3. Minecraft'ı başlat

## ✅ Adım 4: Doğrulama

Minecraft başladığında:
- ✅ Başlangıç ekranında "TheBlinded" logosunu göreceksin
- ✅ Oyunda **Sağ Shift** tuşuna bas
- ✅ ClickGUI açılmalı

## 🎯 İlk Kullanım

### GUI Açma
```
Sağ Shift → ClickGUI açılır
```

### Modül Etkinleştirme
```
Sol Tık → Modülü aç/kapat
Sağ Tık → Paneli daralt/genişlet
Sürükle → Paneli taşı
```

### Örnek Kombinasyon
1. **Flight** + **NoFall** = Güvenli uçuş
2. **KillAura** + **AutoTotem** = Savaş
3. **Xray** + **Fullbright** = Madencilik
4. **Scaffold** + **Speed** = Hızlı inşaat

## 🐛 Sorun Giderme

### "Java not found" hatası
```
JAVA_HOME ortam değişkenini kontrol et
java -version komutunu çalıştır
```

### Build başarısız
```
gradlew.bat clean build
```

### Mod yüklenmedi
```
1. Fabric Loader kurulu mu? (Launcher'da görün)
2. JAR dosyası .minecraft/mods/ klasöründe mi?
3. Minecraft 1.21.4 sürümü mü?
```

### GUI açılmıyor
```
1. Sağ Shift tuşu doğru mu?
2. Oyun içinde misin? (Menüde değil)
3. Mod başarıyla yüklendi mi?
```

## 📝 Yapılandırma

Şu anda yapılandırma dosyası yoktur. Gelecek sürümlerde eklenecek:
- Modül ayarları (JSON)
- Keybind'ler
- GUI pozisyonları

## 🚀 Geliştirme

### Kaynak Koddan Derleme
```bash
git clone <repo>
cd theblinded-client
./gradlew build
```

### IDE Kurulumu (IntelliJ IDEA)
```bash
./gradlew idea
```

### IDE Kurulumu (Eclipse)
```bash
./gradlew eclipse
```

## 📚 Kaynaklar

- [Fabric Wiki](https://fabricmc.net/wiki/)
- [Mixin Documentation](https://github.com/SpongePowered/Mixin/wiki)
- [Minecraft Wiki](https://minecraft.wiki/)

## ⚠️ Yasal Uyarı

- **Sunucu Kurallarını Kontrol Et**: Çoğu sunucu hack modlarını yasaklar
- **Kendi Sunucunuzda Kullanın**: Sadece izin verilen ortamlarda
- **Sorumluluğu Kabul Edin**: Yasaklanma riski sizin

## 💬 Destek

Sorun yaşıyorsan:
1. Bu rehberi tekrar oku
2. Hata mesajını not et
3. Sorun giderme bölümünü kontrol et

---

**TheBlinded Client v1.0.0** — Kurulum tamamlandı! 🎮✨
