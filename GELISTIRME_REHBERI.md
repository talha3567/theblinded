# TheBlinded Client — Geliştirme Rehberi

## 🛠️ Geliştirme Ortamı Kurulumu

### Gereksinimler
- Java 21+
- IntelliJ IDEA veya VS Code
- Git
- Gradle 8.10+

### IDE Kurulumu

#### IntelliJ IDEA
```bash
cd theblinded-client
./gradlew idea
```
Sonra IDEA'da `theblinded-client.iml` dosyasını aç.

#### VS Code
```bash
cd theblinded-client
./gradlew eclipse
```

### Gradle Refresh
```bash
./gradlew clean build
```

---

## 📁 Proje Yapısı

```
src/client/java/com/theblinded/
├── TheBlindedClient.java          ← Entry point
├── module/
│   ├── Module.java                ← Base class
│   ├── Category.java              ← Enum
│   ├── ModuleManager.java         ← Manager
│   └── modules/
│       ├── combat/
│       ├── movement/
│       ├── player/
│       ├── render/
│       ├── world/
│       └── misc/
├── gui/
│   ├── ClickGui.java              ← Main GUI
│   └── HudRenderer.java           ← HUD overlay
└── mixin/
    ├── KeyboardMixin.java
    ├── MinecraftClientMixin.java
    ├── PlayerMoveC2SPacketMixin.java
    ├── ClientPlayerEntityMixin.java
    ├── LivingEntityMixin.java
    └── GameRendererMixin.java
```

---

## 🆕 Yeni Modül Ekleme

### Adım 1: Modül Sınıfı Oluştur

```java
package com.theblinded.module.modules.combat;

import com.theblinded.module.Category;
import com.theblinded.module.Module;

public class MyModule extends Module {

    public MyModule() {
        super("MyModule", "Açıklama", Category.COMBAT);
    }

    @Override
    public void onEnable() {
        // Etkinleştirildiğinde
    }

    @Override
    public void onDisable() {
        // Devre dışı bırakıldığında
    }

    @Override
    public void onTick() {
        // Her tick'te çalışır
        if (mc.player == null) return;
        // Modül mantığı
    }
}
```

### Adım 2: ModuleManager'a Ekle

```java
// ModuleManager.java içinde registerModules() metodunda:
register(new MyModule());
```

### Adım 3: Test Et

```bash
./gradlew build
```

---

## 🔧 Mixin Ekleme

### Adım 1: Mixin Sınıfı Oluştur

```java
package com.theblinded.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TargetClass.class)
public class MyMixin {

    @Inject(method = "targetMethod", at = @At("HEAD"))
    private void onTargetMethod(CallbackInfo ci) {
        // Hook mantığı
    }
}
```

### Adım 2: theblinded.mixins.json'a Ekle

```json
{
  "client": [
    "MyMixin"
  ]
}
```

### Adım 3: Test Et

```bash
./gradlew build
```

---

## 🎨 GUI Özelleştirme

### ClickGui Renkleri

```java
// ClickGui.java içinde:
private static final int COLOR_BG         = 0xCC0D0D0D;
private static final int COLOR_HEADER      = 0xFF1A1A2E;
private static final int COLOR_ACCENT      = 0xFF00D4FF;
```

### Renk Formatı
```
0xAARRGGBB
AA = Alpha (00-FF)
RR = Red (00-FF)
GG = Green (00-FF)
BB = Blue (00-FF)
```

---

## 📦 Bağımlılık Ekleme

### build.gradle'a Ekle

```gradle
dependencies {
    // Fabric API
    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
    
    // Diğer bağımlılıklar
    modImplementation "com.example:library:1.0.0"
}
```

### Gradle Refresh
```bash
./gradlew build
```

---

## 🧪 Test Etme

### Lokal Test
```bash
./gradlew runClient
```

### Build Test
```bash
./gradlew build
```

### Sorun Giderme
```bash
./gradlew clean build --stacktrace
```

---

## 📝 Kod Standartları

### Adlandırma
```java
// Sınıflar: PascalCase
public class MyModule extends Module { }

// Metodlar: camelCase
public void onTick() { }

// Sabitler: UPPER_SNAKE_CASE
private static final int MAX_RANGE = 100;

// Değişkenler: camelCase
private int timer = 0;
```

### Yorum Yazma
```java
/**
 * Modülün açıklaması.
 * Daha detaylı bilgi.
 */
public class MyModule extends Module {
    
    // Önemli not
    private int value = 0;
}
```

### Null Kontrolleri
```java
@Override
public void onTick() {
    if (mc.player == null) return;
    if (mc.world == null) return;
    // Güvenli kod
}
```

---

## 🔍 Debugging

### Konsol Çıktısı
```java
TheBlindedClient.LOGGER.info("Mesaj: {}", value);
TheBlindedClient.LOGGER.warn("Uyarı!");
TheBlindedClient.LOGGER.error("Hata!");
```

### Breakpoint Ayarlama
1. IDE'de satırın yanına tıkla
2. Debug mode'da çalıştır
3. Adım adım ilerle

---

## 🚀 Derleme ve Dağıtım

### Release Build
```bash
./gradlew build
```

### JAR Konumu
```
build/libs/theblinded-client-1.0.0.jar
```

### Dağıtım
1. JAR dosyasını `.minecraft/mods/` klasörüne kopyala
2. Minecraft'ı başlat
3. Test et

---

## 📚 Kaynaklar

### Resmi Dokümantasyon
- [Fabric Wiki](https://fabricmc.net/wiki/)
- [Mixin Documentation](https://github.com/SpongePowered/Mixin/wiki)
- [Minecraft Wiki](https://minecraft.wiki/)

### Örnek Projeler
- [Fabric Example Mod](https://github.com/FabricMC/fabric-example-mod)
- [Meteor Client](https://github.com/MeteorDevelopment/meteor-client)
- [Wurst Client](https://github.com/Wurst-Imperium/Wurst7)

---

## 🐛 Yaygın Hatalar

### "Cannot find symbol"
```
→ Import eksik
→ Sınıf adı yanlış
→ Gradle refresh et
```

### "Mixin not found"
```
→ theblinded.mixins.json'a ekle
→ Paket adı doğru mu?
→ Gradle clean build yap
```

### "Module not registered"
```
→ ModuleManager.registerModules() içine ekle
→ Sınıf adı doğru mu?
→ Gradle rebuild yap
```

---

## 💡 İpuçları

1. **Küçük Adımlarla Geliştir**: Bir seferde bir özellik
2. **Sık Test Et**: Her değişiklikten sonra build et
3. **Kod Gözden Geçir**: Diğer modülleri örnek al
4. **Dokümantasyon Yaz**: Gelecek sen için
5. **Git Kullan**: Değişiklikleri takip et

---

## 🔄 Katkı Süreci

1. Fork et
2. Feature branch oluştur: `git checkout -b feature/MyFeature`
3. Değişiklikleri commit et: `git commit -m "Add MyFeature"`
4. Push et: `git push origin feature/MyFeature`
5. Pull Request aç

---

## 📋 Kontrol Listesi

Yeni modül eklemeden önce:
- [ ] Modül sınıfı oluşturdum
- [ ] ModuleManager'a ekledim
- [ ] onEnable/onDisable/onTick metodları var
- [ ] Null kontrolleri yaptım
- [ ] Build başarılı
- [ ] Oyunda test ettim
- [ ] Kod standartlarına uydum
- [ ] Yorum yazdım

---

**TheBlinded Client v1.0.0** — Geliştirme rehberi tamamlandı! 🛠️✨
