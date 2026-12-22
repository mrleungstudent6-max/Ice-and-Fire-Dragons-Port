# Ice and Fire 2.1.13-beta.17（Minecraft 1.21.1）

## 下載（一個 JAR 就夠，已包 Rampart）

- **NeoForge**（21.1.197 或以上）：[IceAndFire-neoforge-2.1.13-beta.17+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.17%2B1.21.1-all.jar)
- **Fabric**：[IceAndFire-fabric-2.1.13-beta.17+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.17%2B1.21.1-all.jar)（另外要裝 Fabric API）

放入 `mods` 資料夾；server 同每個玩家都要裝。更新時請刪走舊嘅 Ice and Fire JAR；舊嘅 Rampart JAR 可以一齊刪。
用舊世界之前請先 backup。

## 設定
預設係 1.20.1 原版行為；可以喺 `config/iceandfire-common.toml` 嘅 `["Original Behaviour"]` 改。選項見 [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.1/PORTING.md)。

## 測試
Server 自動測試：NeoForge 96/96，Fabric 95/95。
未測試：Fabric client 畫面、聲音、真人多人連線、升級真實 1.20.1 存檔。

## 來源（LGPL-3.0）
- 原版：[AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)
- 1.21.1 移植：[Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)
- Rampart 1.1.0（未改動，由 commit [`98e7eae`](https://github.com/Vladeezyy/rampart/commit/98e7eae5d95725cd93cdddf8e9b1620a4fd3a99b) build）：[Vladeezyy/rampart](https://github.com/Vladeezyy/rampart)

呢個係非官方 fork，有問題請唔好搵原作者。

合併版 JAR 對應 source commit：[`20c214abb`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/20c214abb)

## 舊嘅分開版本（內容一樣，兩個都要裝）

- NeoForge：[IceAndFire-neoforge-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.17%2B1.21.1.jar) + [rampart-neoforge-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-neoforge-1.1.0%2B1.21.1.jar)
- Fabric：[IceAndFire-fabric-2.1.13-beta.17+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.17%2B1.21.1.jar) + [rampart-fabric-1.1.0+1.21.1.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/rampart-fabric-1.1.0%2B1.21.1.jar)
