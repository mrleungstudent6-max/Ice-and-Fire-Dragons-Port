# Ice and Fire 下載（一個 JAR 就夠）

揀啱你嘅 Minecraft 版本；放入 `mods` 資料夾，server 同每個玩家都要裝。

**2026-12-24 更新**：新增 Minecraft 1.21.8；其他版本都有新 JAR，請換新，世界照用。
- **全部 Fabric 版**：馴服龍殺怪會有經驗同玩家戰利品；1.19.2、1.20.1、1.21.1 騎龍撳 X 可以落地（之前落唔到）
- **1.21.1 同 26.4.1**：合併咗上游 2.1.13-beta.19 嘅修正，詳情見各自嘅 PORTING.md
- **26.4.1**：騎緊嘅龍可以撞開樹葉同泥土起飛
- **1.19.2 同 1.20.1**：修正原版 bug——Myrmex 手杖按鈕同圖鑑講台提示而家見到、蟲群記得召喚者、主選單唔會因網絡慢停住
- **1.19.2**：召喚水晶可以叫返喺遠處（未載入區塊）嘅龍
- **1.20.1**：兩個玩家同時用召喚水晶唔會再互相影響，而且主世界以外都用到
- 大型生物喺遠處出現嘅距離還原做原版

# Minecraft 26.4.1（2.1.13-beta.19）

- **NeoForge**（26.4.1.5-beta 或以上，NeoForge 暫時只有 beta）：[IceAndFire-neoforge-2.1.13-beta.19+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.4.1-all.jar)
- **Fabric**（Loader 0.20.1 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.4.1-all.jar)（另外要裝 Fabric API 0.170.0+26.4.1）

需要 Java 25。用舊世界之前請先 backup。設定、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；移植到 26.3 嘅係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)，26.4.1 由呢個 fork 做。
對應 source commit：[`a49658506`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/a49658506)；入面嘅 Rampart 1.1.0 由 [`16cffe0`](https://github.com/Vladeezyy/rampart/commit/16cffe031e553cfac2511c62103474d2e43d8be4) 加 [rampart-26.4.1.patch](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/rampart-26.4.1.patch) build。

# Minecraft 1.21.8（2.1.13-beta.19）

- **NeoForge**（21.8.57 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+1.21.8-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B1.21.8-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+1.21.8-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B1.21.8-all.jar)（另外要裝 Fabric API 0.136.1+1.21.8）

需要 Java 21。用舊世界之前請先 backup。設定、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.8/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；移植到 1.21.11 嘅係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)，1.21.8 由呢個 fork 做。
對應 source commit：[`566f0cafd`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/566f0cafd)；入面嘅 Rampart 1.1.0 由 [`dbe6c6a`](https://github.com/Vladeezyy/rampart/commit/dbe6c6a74f16d99c3a71cd44cb958984efda31f5) 加 [rampart-1.21.8.patch](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.8/rampart-1.21.8.patch) build。

# Minecraft 1.21.1（2.1.13-beta.19）

## 下載（一個 JAR 就夠，已包 Rampart）

- **NeoForge**（21.1.197 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B1.21.1-all.jar)
- **Fabric**：[IceAndFire-fabric-2.1.13-beta.19+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B1.21.1-all.jar)（另外要裝 Fabric API）

放入 `mods` 資料夾；server 同每個玩家都要裝。更新時請刪走舊嘅 Ice and Fire JAR；舊嘅 Rampart JAR 可以一齊刪。
用舊世界之前請先 backup。

## 設定
預設係 1.20.1 原版行為；可以喺 `config/iceandfire-common.toml` 嘅 `["Original Behaviour"]` 改。選項見 [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.1/PORTING.md)。

## 測試
Server 自動測試：NeoForge 98/98，Fabric 97/97。
Client 場景測試：兩個都係 52/52。真按鍵騎龍飛行測試：兩個都係 39/39。
未測試：聲音、多個真人一齊玩、升級真實 1.20.1 存檔。

## 來源（LGPL-3.0）
- 原版：[AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)
- 1.21.1 移植：[Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)
- Rampart 1.1.0（未改動，由 commit [`98e7eae`](https://github.com/Vladeezyy/rampart/commit/98e7eae5d95725cd93cdddf8e9b1620a4fd3a99b) build）：[Vladeezyy/rampart](https://github.com/Vladeezyy/rampart)

呢個係非官方 fork，有問題請唔好搵原作者。

合併版 JAR 對應 source commit：[`df529d90d`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/df529d90d)

## 舊嘅分開版本（beta.17，未有 2026-12-24 嘅修正，建議用上面嘅合併版；兩個都要裝）

- NeoForge：[IceAndFire-neoforge-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.17%2B1.21.1.jar) + [rampart-neoforge-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-neoforge-1.1.0%2B1.21.1.jar)
- Fabric：[IceAndFire-fabric-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.17%2B1.21.1.jar) + [rampart-fabric-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-fabric-1.1.0%2B1.21.1.jar)

# Minecraft 1.20.1 Fabric（2.1.13）

- **Fabric**（Loader 0.16.14 或以上）：[IceAndFire-fabric-2.1.13+1.20.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13%2B1.20.1-all.jar)（另外要裝 Fabric API 0.92.13+1.20.1；唔使裝 Citadel）

需要 Java 17 或以上。由原版 Forge 1.20.1 source 直接移植，行為同設定檔跟原版（修正咗幾個原版 bug，見 PORTING.md）。用舊世界之前請先 backup。差異、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.20.1-fabric/PORTING.md)。

來源：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)（LGPL-3.0）；入面包咗 [Citadel](https://github.com/AlexModGuy/Citadel) 用到嘅部分（LGPL-3.0）同 [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) 8.0.3（MPL-2.0）。
對應 source commit：[`6ed3ae2fc`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/6ed3ae2fc)。

# Minecraft 1.19.2 Fabric（2.1.13）

- **Fabric**（Loader 0.16.14 或以上）：[IceAndFire-fabric-2.1.13+1.19.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13%2B1.19.2-all.jar)（另外要裝 Fabric API 0.77.0+1.19.2；唔使裝 Citadel）

需要 Java 17 或以上。由原版 Forge 1.19.2 source 直接移植，行為同設定檔跟原版（修正咗幾個原版 bug，見 PORTING.md）。用舊世界之前請先 backup。差異、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.19.2-fabric/PORTING.md)。

來源：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)（LGPL-3.0）；入面包咗 [Citadel](https://github.com/AlexModGuy/Citadel) 用到嘅部分（LGPL-3.0）同 [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) 4.2.11（MPL-2.0）。
對應 source commit：[`ead9b06c2`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/ead9b06c2)。
