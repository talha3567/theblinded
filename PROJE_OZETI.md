# TheBlinded Client — Proje Özeti

## 📋 Proje Yapısı

```
theblinded-client/
├── src/client/
│   ├── java/com/theblinded/
│   │   ├── TheBlindedClient.java          ← Ana entry point
│   │   ├── module/
│   │   │   ├── Module.java                ← Base class
│   │   │   ├── Category.java              ← Kategoriler
│   │   │   ├── ModuleManager.java         ← Modül yöneticisi
│   │   │   └── modules/
│   │   │       ├── combat/                ← 7 modül
│   │   │       ├── movement/              ← 12 modül
│   │   │       ├── player/                ← 6 modül
│   │   │       ├── render/                ← 10 modül
│   │   │       ├── world/                 ← 3 modül
│   │   │       └── misc/                  ← 4 modül
│   │   ├── gui/
│   │   │   ├── ClickGui.java              ← Ana GUI (Sağ Shift)
│   │   │   └── HudRenderer.java           ← Ekran overlay
│   │   └── mixin/
│   │       ├── KeyboardMixin.java         ← Tuş kontrolleri
│   │       ├── MinecraftClientMixin.java  ← Tick loop
│   │       ├── PlayerMoveC2SPacketMixin.java ← NoFall
│   │       ├── ClientPlayerEntityMixin.java  ← SafeWalk, NoSlow
│   │       ├── LivingEntityMixin.java     ← Step
│   │       └── GameRendererMixin.java     ← NoFog
│   └── resources/
│       ├── fabric.mod.json                ← Mod metadata
│       ├── theblinded.mixins.json         ← Mixin config
│       └── assets/theblinded/icon.png     ← Icon
├── build.gradle                           ← Build config
├── gradle.properties                      ← Gradle props
├── settings.gradle                        ← Gradle settings
├── gradlew.bat                            ← Gradle wrapper
└── README.md                              ← Dokümantasyon
```

## 🎮 Modüller (42 toplam)

### Combat (7)
✅ KillAura, CrystalAura, AutoTotem, Criticals, BowAimbot, Reach, AntiKnockback

### Movement (12)
✅ Flight, NoFall, Speed, Sprint, SafeWalk, Step, Jesus, Spider, HighJump, NoSlow, Blink, Scaffold

### Player (6)
✅ AutoEat, AutoArmor, FastPlace, NoHunger, InfiniteChat, AutoReconnect

### Render (10)
✅ ESP, Fullbright, Tracers, Nametags, Xray, NoFog, Freecam, StorageESP, ChestESP, ItemESP

### World (3)
✅ Nuker, AutoMine, VeinMiner

### Misc (4)
✅ AntiAFK, AutoSign, FancyChat, NameProtect

## 🎨 GUI Özellikleri

### ClickGUI
- **Açılış**: Sağ Shift tuşu
- **Tema**: Koyu (Wurst tarzı)
- **Özellikler**:
  - Kategoriye göre paneller
  - Sürüklenebilir paneller
  - Daraltılabilir kategoriler
  - Modülleri tıkla/aç-kapat
  - Accent renkleri (Cyan #00D4FF)

### HUD Overlay
- Aktif modülleri sağ üst köşede gösterir
- Watermark: "TheBlinded v1.0"
- Renk kodlu göstergeler

## 🔧 Mixin Hooks

| Mixin | Amaç | Modüller |
|-------|------|----------|
| KeyboardMixin | Tuş kontrolleri | Tüm keybind'ler |
| MinecraftClientMixin | Tick loop | ModuleManager.onTick() |
| PlayerMoveC2SPacketMixin | Paket manipülasyonu | NoFall |
| ClientPlayerEntityMixin | Oyuncu özellikleri | SafeWalk, NoSlow |
| LivingEntityMixin | Varlık özellikleri | Step |
| GameRendererMixin | Render pipeline | NoFog |

## 📦 Bağımlılıklar

- **Minecraft**: 1.21.4
- **Fabric Loader**: 0.16.10+
- **Fabric API**: 0.119.3+1.21.4
- **Java**: 21+

## 🚀 Derleme

```bash
cd theblinded-client
./gradlew build
```

JAR: `build/libs/theblinded-client-1.0.0.jar`

## 📥 Kurulum

1. JAR dosyasını `.minecraft/mods/` klasörüne kopyalayın
2. Fabric Loader yüklü olduğundan emin olun
3. Minecraft'ı başlatın

## ⌨️ Kontroller

| Tuş | İşlev |
|-----|-------|
| **Sağ Shift** | ClickGUI aç/kapat |
| **Sol Tık** | Modülü etkinleştir/devre dışı bırak |
| **Sağ Tık** | Paneli daralt/genişlet |
| **Sürükle** | Paneli taşı |

## 🎯 Mimari Kararlar

### Module System
- **Meteor Client** tarzı modüler yapı
- Her modül bağımsız `onEnable()`, `onDisable()`, `onTick()` metodları
- Kategoriye göre organize edilmiş

### Event System
- **Fabric API** ile entegre
- Mixin'ler aracılığıyla Minecraft hook'ları
- Düşük overhead

### GUI Design
- **Wurst Client** tarzı ClickGUI
- Panel tabanlı, sürüklenebilir
- Koyu tema, Cyan accent renkleri

## ⚠️ Uyarılar

- **PvP Sunucularında Yasak**: Çoğu sunucu anti-cheat kullanır
- **Kendi Sunucunuzda Kullanın**: Sadece izin verilen ortamlarda
- **Sorumluluğu Kabul Edin**: Yasaklanma riski sizin

## 📝 Lisans

MIT License — Özgürce kullanın, değiştirin, dağıtın.

---

## 🔄 Sonraki Adımlar (İsteğe Bağlı)

- [ ] Modül ayarları (JSON config)
- [ ] Keybind sistemi
- [ ] Makro sistemi
- [ ] Friends listesi
- [ ] Waypoints
- [ ] Daha fazla render modülü
- [ ] Packet logging
- [ ] Server finder

---

**TheBlinded Client v1.0.0** — Hazır kullanıma sunulmuştur! 🎮✨
