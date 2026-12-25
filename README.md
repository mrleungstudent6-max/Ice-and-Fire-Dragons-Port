# Ice and Fire 下載（一個 JAR 就夠）

揀啱你嘅 Minecraft 版本；放入 `mods` 資料夾，server 同每個玩家都要裝。

**2026-12-25 更新（三）：26.4.1、26.4、26.3 請換新 JAR（NeoForge 同 Fabric），世界照用**
- 舊 JAR 有錯：由 26.3 開始，Minecraft 改用 tag 決定方塊係咪實心，之前漏咗加。112 款 mod 方塊（燒焦／冰封地面、龍骨磚、礦石等）畀遊戲當成唔係實心，影響水流、窒息、生物傳送同地形高度計算；12 款植物、火把同錢幣堆唔會畀水沖走。而家全部正常
- 舊 JAR 已經生成咗嘅地形唔會改變

**2026-12-25 更新（二）：效能模式**——1.21.1 至 26.4.1 全部有新 JAR，世界同設定照用（1.20.1 同 1.19.2 Fabric 暫時冇呢個模式）：
- `config/iceandfire-common.toml` 嘅 `["Performance"]` → `Performance Mode = true`。預設係 `false`，即係 1.20.1 原版行為
- 開咗之後，冇玩家喺 64 格內嘅野生龍同成年 Myrmex，冇事做就會休息。12 條瞓緊嘅成年龍，扣除空世界底線後，每 tick 用時少咗大約 52–59%（26.3）同 61–76%（1.21.1）。農場、Myrmex 工蟻同噴火冇可靠改善。完整數字同代價見各版本嘅 PORTING.md
- 修正：用 `/data` 之類改 Hydra 頭數，有機會令 server crash

**2026-12-25 更新**：新增 Minecraft 26.4、26.3、26.2、26.1.2、1.21.11。以下舊 JAR 請換新，世界照用：
- **26.4.1（NeoForge 同 Fabric）——重要**：舊 JAR 一俾海妖歌聲迷惑，就會將玩家踢出世界；冰龍同 Dread 生物會受粉雪冰凍；精靈罐放低之後唔見咗精靈。全部已修正
- **1.21.1 Fabric**：發射器識用 mod 嘅生怪蛋（NeoForge 版冇改）

**2026-12-24 更新**：新增 Minecraft 1.21.8；其他版本都有新 JAR，請換新，世界照用。
- **全部 Fabric 版**：馴服龍殺怪會有經驗同玩家戰利品；1.19.2、1.20.1、1.21.1 騎龍撳 X 可以落地（之前落唔到）
- **1.21.1 同 26.4.1**：合併咗上游 2.1.13-beta.19 嘅修正，詳情見各自嘅 PORTING.md
- **26.4.1**：騎緊嘅龍可以撞開樹葉同泥土起飛
- **1.19.2 同 1.20.1**：修正原版 bug——Myrmex 手杖按鈕同圖鑑講台提示而家見到、蟲群記得召喚者、主選單唔會因網絡慢停住
- **1.19.2**：召喚水晶可以叫返喺遠處（未載入區塊）嘅龍
- **1.20.1**：兩個玩家同時用召喚水晶唔會再互相影響，而且主世界以外都用到
- 大型生物喺遠處出現嘅距離還原做原版

<!-- merged -->
# 合併版：Ice and Fire ＋ Eden Ring（Fabric）

一個 JAR 有齊兩個模組。喺 `config/iceandfire-common.toml` 第一個設定揀玩邊個（第一次開遊戲會自動整呢個檔）：

```toml
content = "ice_and_fire"   # 只玩 Ice and Fire（預設）
content = "eden_ring"      # 只玩 Eden Ring
content = "both"           # 兩個都玩
```

- 只留一行；改完要重開遊戲。Server 同每個玩家要揀同一個
- 用呢個就唔好再放普通版 Ice and Fire、Eden Ring、BCLib 或 WorldWeaver
- **世界要先 backup**：熄咗邊個模組，再開世界時嗰個模組嘅方塊同物品就會消失

| Minecraft | JAR | 需要 | Source commit | 測試結果、同原版唔同嘅地方 |
|---|---|---|---|---|
| 26.4.1 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B26.4.1-all.jar) | Loader 0.20.1 或以上、Fabric API 0.170.0+26.4.1、Java 25 | [`6d650c6d0`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/6d650c6d0) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1-eden/PORTING.md) |
| 26.4 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B26.4-all.jar) | Loader 0.20.1 或以上、Fabric API 0.169.4+26.4、Java 25 | [`bfe0a3d25`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/bfe0a3d25) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4-eden/PORTING.md) |
| 26.3 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B26.3-all.jar) | Loader 0.19.5 或以上、Fabric API 0.165.0+26.3、Java 25 | [`b9d1b4432`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/b9d1b4432) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.3-eden/PORTING.md) |
| 26.2 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B26.2-all.jar) | Loader 0.19.5 或以上、Fabric API 0.161.0+26.2、Java 25 | [`f7e8854bd`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/f7e8854bd) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.2-eden/PORTING.md) |
| 26.1.2 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B26.1.2-all.jar) | Loader 0.19.5 或以上、Fabric API 0.155.3+26.1.2、Java 25 | [`92bcddc1d`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/92bcddc1d) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.1.2-eden/PORTING.md) |
| 1.21.11 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B1.21.11-all.jar) | Loader 0.19.5 或以上、Fabric API 0.141.6+1.21.11、Java 21 | [`682e1a676`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/682e1a676) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.11-eden/PORTING.md) |
| 1.21.8 | [下載](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-EdenRing-fabric-2.1.13-beta.19%2B1.21.8-all.jar) | Loader 0.19.5 或以上、Fabric API 0.136.1+1.21.8、Java 21 | [`fe971ec30`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/fe971ec30) | [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.8-eden/PORTING.md) |

Eden Ring 來源（MIT）：[paulevsGitch/EdenRing](https://github.com/paulevsGitch/EdenRing) 同 [ErzeKawek/EdenRing-Reforked](https://github.com/ErzeKawek/EdenRing-Reforked)。
<!-- /merged -->

# Minecraft 26.4.1（2.1.13-beta.19）

- **NeoForge**（26.4.1.5-beta 或以上，NeoForge 暫時只有 beta）：[IceAndFire-neoforge-2.1.13-beta.19+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.4.1-all.jar)
- **Fabric**（Loader 0.20.1 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.4.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.4.1-all.jar)（另外要裝 Fabric API 0.170.0+26.4.1）

需要 Java 25。用舊世界之前請先 backup。設定、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；移植到 26.3 嘅係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)，26.4.1 由呢個 fork 做。
對應 source commit：[`2e5022d0a`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/2e5022d0a)；入面嘅 Rampart 1.1.0 由 [`16cffe0`](https://github.com/Vladeezyy/rampart/commit/16cffe031e553cfac2511c62103474d2e43d8be4) 加 [rampart-26.4.1.patch](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4.1/rampart-26.4.1.patch) build。

# Minecraft 26.4（2.1.13-beta.19）

- **NeoForge**（26.4.0.34-beta 或以上，NeoForge 26.4 暫時只有 beta）：[IceAndFire-neoforge-2.1.13-beta.19+26.4-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.4-all.jar)
- **Fabric**（Loader 0.20.1 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.4-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.4-all.jar)（另外要裝 Fabric API 0.169.4+26.4）

需要 Java 25。用舊世界之前請先 backup。設定、同上游唔同嘅地方、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.4/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；26.4 嘅移植係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 做（上游都有出呢個版本），呢度加咗原版行為設定同修正。
對應 source commit：[`e501521fc`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/e501521fc)；入面嘅 Rampart 1.1.0 由 [`662d7bf`](https://github.com/Vladeezyy/rampart/commit/662d7bfe44ec0ace3746e396bc5e06cc4942fe88) build，未改動。

# Minecraft 26.3（2.1.13-beta.19）

- **NeoForge**（26.3.0.99 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+26.3-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.3-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.3-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.3-all.jar)（另外要裝 Fabric API 0.165.0+26.3）

需要 Java 25。用舊世界之前請先 backup。設定、同上游唔同嘅地方、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.3/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；26.3 嘅移植係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 做（上游都有出呢個版本），呢度加咗原版行為設定同修正。
對應 source commit：[`ada82c5f9`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/ada82c5f9)；入面嘅 Rampart 1.1.0 由 [`16cffe0`](https://github.com/Vladeezyy/rampart/commit/16cffe031e553cfac2511c62103474d2e43d8be4) build，未改動。

# Minecraft 26.2（2.1.13-beta.19）

- **NeoForge**（26.2.0.93 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+26.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.2-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.2-all.jar)（另外要裝 Fabric API 0.161.0+26.2）

需要 Java 25。用舊世界之前請先 backup。設定、同上游唔同嘅地方、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.2/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；26.2 嘅移植係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 做（上游都有出呢個版本），呢度加咗原版行為設定同修正。
對應 source commit：[`082245c12`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/082245c12)；入面嘅 Rampart 1.1.0 由 [`cecaf51`](https://github.com/Vladeezyy/rampart/commit/cecaf51053e48fb20c30fc3f896d3017abcc3924) build，未改動。

# Minecraft 26.1.2（2.1.13-beta.19）

- **NeoForge**（26.1.2.121 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+26.1.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B26.1.2-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+26.1.2-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B26.1.2-all.jar)（另外要裝 Fabric API 0.155.3+26.1.2）

需要 Java 25。用舊世界之前請先 backup。設定、同上游唔同嘅地方、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/26.1.2/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；26.1.2 嘅移植係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 做（上游都有出呢個版本），呢度加咗原版行為設定同修正。
對應 source commit：[`795d7d135`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/795d7d135)；入面嘅 Rampart 1.1.0 由 [`62255f6`](https://github.com/Vladeezyy/rampart/commit/62255f6b973c2e6fb68ae37de136bc9a5a816359) build，未改動。

# Minecraft 1.21.11（2.1.13-beta.19）

- **NeoForge**（21.11.48 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+1.21.11-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B1.21.11-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+1.21.11-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B1.21.11-all.jar)（另外要裝 Fabric API 0.141.6+1.21.11）

需要 Java 21。用舊世界之前請先 backup。設定、同上游唔同嘅地方、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.11/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；1.21.11 嘅移植係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 做（上游都有出呢個版本），呢度加咗原版行為設定同修正。
對應 source commit：[`5c9f3079f`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/5c9f3079f)；入面嘅 Rampart 1.1.0 由 [`dbe6c6a`](https://github.com/Vladeezyy/rampart/commit/dbe6c6a74f16d99c3a71cd44cb958984efda31f5) build，未改動。

# Minecraft 1.21.8（2.1.13-beta.19）

- **NeoForge**（21.8.57 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+1.21.8-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B1.21.8-all.jar)
- **Fabric**（Loader 0.19.5 或以上）：[IceAndFire-fabric-2.1.13-beta.19+1.21.8-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B1.21.8-all.jar)（另外要裝 Fabric API 0.136.1+1.21.8）

需要 Java 21。用舊世界之前請先 backup。設定、測試結果同未測試嘅項目：[PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.8/PORTING.md)。

來源（LGPL-3.0）：原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)；移植到 1.21.11 嘅係 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)，1.21.8 由呢個 fork 做。
對應 source commit：[`702412177`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/702412177)；入面嘅 Rampart 1.1.0 由 [`dbe6c6a`](https://github.com/Vladeezyy/rampart/commit/dbe6c6a74f16d99c3a71cd44cb958984efda31f5) 加 [rampart-1.21.8.patch](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.8/rampart-1.21.8.patch) build。

# Minecraft 1.21.1（2.1.13-beta.19）

## 下載（一個 JAR 就夠，已包 Rampart）

- **NeoForge**（21.1.197 或以上）：[IceAndFire-neoforge-2.1.13-beta.19+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-neoforge-2.1.13-beta.19%2B1.21.1-all.jar)
- **Fabric**：[IceAndFire-fabric-2.1.13-beta.19+1.21.1-all.jar](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/raw/downloads/IceAndFire-fabric-2.1.13-beta.19%2B1.21.1-all.jar)（另外要裝 Fabric API）

放入 `mods` 資料夾；server 同每個玩家都要裝。更新時請刪走舊嘅 Ice and Fire JAR；舊嘅 Rampart JAR 可以一齊刪。
用舊世界之前請先 backup。

## 設定
預設係 1.20.1 原版行為；可以喺 `config/iceandfire-common.toml` 嘅 `["Original Behaviour"]` 改。選項見 [PORTING.md](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/blob/1.21.1/PORTING.md)。

## 測試
Server 自動測試：NeoForge 106/106，Fabric 105/105（2026-12-25）。
Client 場景測試：兩個都係 52/52。真按鍵騎龍飛行測試：兩個都係 39/39。
未測試：聲音、多個真人一齊玩、升級真實 1.20.1 存檔。

## 來源（LGPL-3.0）
- 原版：[AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)
- 1.21.1 移植：[Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire)
- Rampart 1.1.0（未改動，由 commit [`98e7eae`](https://github.com/Vladeezyy/rampart/commit/98e7eae5d95725cd93cdddf8e9b1620a4fd3a99b) build）：[Vladeezyy/rampart](https://github.com/Vladeezyy/rampart)

呢個係非官方 fork，有問題請唔好搵原作者。

合併版 JAR 對應 source commit：[`ebb88a7d8`](https://github.com/mrleungstudent6-max/Ice-and-Fire-Dragons-Port/tree/ebb88a7d8)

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
