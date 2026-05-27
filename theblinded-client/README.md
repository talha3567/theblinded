# TheBlinded Client

**TheBlinded** — Meteor Client ve Wurst Client'ın en iyi modüllerini birleştiren, Minecraft 1.21.4 için Fabric mod.

## Özellikler

### Combat (Savaş)
- **KillAura** — Otomatik olarak yakındaki varlıkları saldırır
- **CrystalAura** — End Kristallerini otomatik yerleştirir ve patlatır
- **AutoTotem** — Totem of Undying'i offhand'de tutar
- **Criticals** — Her saldırıyı kritik hit yapar
- **BowAimbot** — Yay kullanırken otomatik hedefleme
- **Reach** — Saldırı ve etkileşim mesafesini uzatır
- **AntiKnockback** — Aldığınız knockback'i azaltır

### Movement (Hareket)
- **Flight** — Serbestçe uçmanızı sağlar
- **NoFall** — Düşme hasarını engeller
- **Speed** — Hareket hızınızı artırır
- **Sprint** — Sürekli koşu yapar
- **SafeWalk** — Kenarlardan düşmekten korur
- **Step** — Tam blokları anında tırmanır
- **Jesus** — Su üzerinde yürümeyi sağlar
- **Spider** — Herhangi bir duvarı tırmanır
- **HighJump** — Zıplama yüksekliğini artırır
- **NoSlow** — Eşya kullanırken yavaşlamayı engeller
- **Blink** — Hareket paketlerini tamponlar, devre dışı bırakınca teleport eder
- **Scaffold** — Altınıza otomatik blok yerleştirir

### Player (Oyuncu)
- **AutoEat** — Aç olunca otomatik yemek yer
- **AutoArmor** — En iyi zırhı otomatik giydirir
- **FastPlace** — Blok yerleştirme gecikmesini kaldırır
- **NoHunger** — Açlık azalmasını engeller
- **InfiniteChat** — Sohbet mesaj uzunluğu limitini kaldırır
- **AutoReconnect** — Bağlantı kesilince otomatik yeniden bağlanır

### Render (Görüntü)
- **ESP** — Varlıkların etrafına kutular çizer
- **Fullbright** — Oyunu tamamen aydınlatır
- **Tracers** — Varlıklara çizgiler çizer
- **Nametags** — Varlıkların üstüne isim ve sağlık gösterir
- **Xray** — Cevher dışındaki blokları görünmez yapar
- **NoFog** — Sis efektlerini kaldırır
- **Freecam** — Kamerayı vücuttan ayırır
- **StorageESP** — Sandık ve depolama bloklarını vurgular
- **ChestESP** — Sandıkları vurgular
- **ItemESP** — Düşen eşyaları vurgular

### World (Dünya)
- **Nuker** — Çevredeki tüm blokları kırar
- **AutoMine** — Baktığınız bloğu otomatik kazar
- **VeinMiner** — Bağlı tüm aynı blokları kazar

### Misc (Çeşitli)
- **AntiAFK** — AFK kick'ten korur
- **AutoSign** — Levhalara otomatik yazı yazar
- **FancyChat** — Sohbete Unicode formatı ekler
- **NameProtect** — Gerçek adınızı sohbette gizler

## Kurulum

### Gereksinimler
- Java 21+
- Gradle
- Fabric Loader 0.16.10+

### Derleme
```bash
cd theblinded-client
./gradlew build
```

JAR dosyası `build/libs/` klasöründe oluşturulacak.

### Yükleme
1. JAR dosyasını `.minecraft/mods/` klasörüne kopyalayın
2. Minecraft'ı başlatın

## Kullanım

### GUI Açma
**Sağ Shift** tuşuna basın.

### Modülleri Etkinleştirme
- GUI'de modüle tıklayın veya
- Modüle keybind atayın

### Modülleri Yapılandırma
Her modülün ayarlanabilir parametreleri vardır (range, speed, vb.)

## Kontrol

| Tuş | İşlev |
|-----|-------|
| **Sağ Shift** | ClickGUI aç/kapat |
| **Sol Tık** | Modülü etkinleştir/devre dışı bırak |
| **Sağ Tık** | Paneli daralt/genişlet |
| **Sürükle** | Paneli taşı |

## Mimarı

- **Module System** — Meteor Client'tan esinlenen modüler yapı
- **Event Bus** — Fabric API ile entegre
- **Mixin Hooks** — Minecraft koduna doğrudan erişim
- **ClickGUI** — Wurst Client'tan esinlenen koyu tema GUI

## Uyarı

Bu mod **PvP sunucularında** kullanıldığında **yasaklanabilir**. Sadece **kendi sunucunuzda** veya **izin verilen sunucularda** kullanın.

## Lisans

MIT License — Özgürce kullanın, değiştirin ve dağıtın.

---

**TheBlinded Client** — Oyun oynamayı daha eğlenceli hale getirmek için yapılmıştır. 🎮
