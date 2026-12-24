# Ice and Fire 下載（一個 JAR 就夠）

揀啱你嘅 Minecraft 版本；放入 `mods` 資料夾，server 同每個玩家都要裝。

**2026-12-24 更新**：新增 1.19.2 Fabric；其餘版本嘅 `-all` JAR 都換咗新版。Fabric 版修正馴服龍殺怪冇經驗同玩家戰利品嘅問題；1.20.1 至 26.4.1（包括 NeoForge）亦還原大型生物喺遠處出現嘅原版距離。之前下載過嘅請換新 JAR，世界照用。

# Minecraft 26.4.1（2.1.13-beta.18）

- **NeoForge**（26.4.1.5-beta 或以上，NeoForge 暫時只有 beta）：[IceAndFire-neoforge-2.1.13-beta.18+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.18%2B26.4.1-all.jar)
- **Fabric**（Loader 0.20.1 或以上）：[IceAndFire-fabric-2.1.13-beta.18+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.18%2B26.4.1-all.jar)（另外要裝 Fabric API 0.170.0+26.4.1）

需要 Java 25。用舊世界之前請先 backup。設定、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；移植到 26.3 嘅係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)，26.4.1 由呢個 fork 做。
對應 source commit：[`1d0f8ea84`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/1d0f8ea84)；入面嘅 Rampart 1.1.0 由 [`16cffe0`](https://github.com/Vladeezyy/rampart/commit/16cffe031e553cfac2511c62103474d2e43d8be4) 加 [rampart-26.4.1.patch](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/rampart-26.4.1.patch) build。

# Minecraft 1.21.1（2.1.13-beta.17）

## 下載（一個 JAR 就夠，已包 Rampart）

- **NeoForge**（21.1.197 或以上）：[IceAndFire-neoforge-2.1.13-beta.17+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.17%2B1.21.1-all.jar)
- **Fabric**：[IceAndFire-fabric-2.1.13-beta.17+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.17%2B1.21.1-all.jar)（另外要裝 Fabric API）

放入 `mods` 資料夾；server 同每個玩家都要裝。更新時請刪走舊嘅 Ice and Fire JAR；舊嘅 Rampart JAR 可以一齊刪。
用舊世界之前請先 backup。

## 設定
預設係 1.20.1 原版行為；可以喺 `config/iceandfire-common.toml` 嘅 `["Original Behaviour"]` 改。選項見 [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.1/PORTING.md)。

## 測試
Server 自動測試：NeoForge 97/97，Fabric 96/96。
Client 場景測試：NeoForge 50/50；Fabric 兩次都係 49/50（每次 fail 嘅項目唔同，見 PORTING.md）。
未測試：聲音、真人多人連線、升級真實 1.20.1 存檔。

## 來源（LGPL-3.0）
- 原版：[AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)
- 1.21.1 移植：[Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)
- Rampart 1.1.0（未改動，由 commit [`98e7eae`](https://github.com/Vladeezyy/rampart/commit/98e7eae5d95725cd93cdddf8e9b1620a4fd3a99b) build）：[Vladeezyy/rampart](https://github.com/Vladeezyy/rampart)

呢個係非官方 fork，有問題請唔好搵原作者。

合併版 JAR 對應 source commit：[`6fb05acf2`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/6fb05acf2)

## 舊嘅分開版本（未有 2026-12-24 嘅修正，建議用上面嘅合併版；兩個都要裝）

- NeoForge：[IceAndFire-neoforge-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.17%2B1.21.1.jar) + [rampart-neoforge-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-neoforge-1.1.0%2B1.21.1.jar)
- Fabric：[IceAndFire-fabric-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.17%2B1.21.1.jar) + [rampart-fabric-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-fabric-1.1.0%2B1.21.1.jar)

# Minecraft 1.20.1 Fabric（2.1.13）

- **Fabric**（Loader 0.16.14 或以上）：[IceAndFire-fabric-2.1.13+1.20.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13%2B1.20.1-all.jar)（另外要裝 Fabric API 0.92.13+1.20.1；唔使裝 Citadel）

需要 Java 17 或以上。由原版 Forge 1.20.1 source 直接移植，行為同設定檔跟原版。用舊世界之前請先 backup。差異、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.20.1-fabric/PORTING.md)。

來源：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)（LGPL-3.0）；入面包咗 [Citadel](https://github.com/AlexModGuy/Citadel) 用到嘅部分（LGPL-3.0）同 [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) 8.0.3（MPL-2.0）。
對應 source commit：[`2269fcd77`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/2269fcd77)。

# Minecraft 1.19.2 Fabric（2.1.13）

- **Fabric**（Loader 0.16.14 或以上）：[IceAndFire-fabric-2.1.13+1.19.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13%2B1.19.2-all.jar)（另外要裝 Fabric API 0.77.0+1.19.2；唔使裝 Citadel）

需要 Java 17 或以上。由原版 Forge 1.19.2 source 直接移植，行為同設定檔跟原版。用舊世界之前請先 backup。差異、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.19.2-fabric/PORTING.md)。

來源：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)（LGPL-3.0）；入面包咗 [Citadel](https://github.com/AlexModGuy/Citadel) 用到嘅部分（LGPL-3.0）同 [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) 4.2.11（MPL-2.0）。
對應 source commit：[`02df30ee0`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/02df30ee0)。
