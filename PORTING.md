# 關於呢個 fork / About this fork

- 原版 Original: [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire) 2.1.13 (1.20.1, LGPL-3.0)，喺 `main` branch。
- 呢個 branch 以 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 `multiloader` branch (commit `c897b5302`, 2.1.13-beta.19, LGPL-3.0) 為基礎，
  支援 Minecraft 1.21.1 (NeoForge / Fabric)。1.21.1 移植工作嘅功勞屬於 Vladeezyy。
- [Rampart](https://github.com/Vladeezyy/rampart) 1.1.0（LGPL-3.0，取代 Citadel）已經包入個 mod JAR（jar-in-jar），玩家唔使另外裝。

## 狀態

2026-12-22 用 Rampart `98e7eae` build 同測試（Minecraft 1.21.1）：

- `./gradlew build`：NeoForge 同 Fabric 都成功。
- Server self-test：NeoForge 102/102，Fabric 101/101（2026-12-25 重跑，包括下面全部 config 選項嘅測試）。
- 真按鍵騎龍飛行測試（獨立 server 加真 client，三種龍）：NeoForge 39/39，Fabric 39/39。
- Client 場景（軟件渲染，2026-12-24）：NeoForge 52/52，Fabric 52/52。
- 未測試：聲音、真人長時間遊玩、多個真人連線、由 1.20.1 升級真實存檔。

Build 方法：先喺 Rampart 行 `./gradlew publishToMavenLocal`，再喺呢度行 `./gradlew build`。

## 合併上游 2.1.13-beta.19（2026-12-24）

- **Fabric：** 騎龍時按 X 可以落地。之前 X 同 Minecraft「載入快捷欄」撞鍵，落唔到
- 主選單嘅 splash 文字改為背景下載，網絡慢唔會再令遊戲停住
- Myrmex 手杖畫面嘅按鈕同圖鑑講台嘅費用提示，原版整咗但冇畫出嚟，而家見到
- 用 Myrmex 蟲群物品召喚嘅蟲，重新載入區塊之後會記得召喚者（原版會唔記得）
- 按鍵只控制自己騎緊嘅坐騎，唔會影響視線內其他玩家嘅坐騎
- 羊等動物搵獨眼巨人（大約每秒一次）、閒置 Myrmex 兵蟻搵守衛對象（大約每秒兩次）嘅次數少咗，減輕 lag；原版係每兩 tick 搵一次，所以反應最多慢大約一秒

## 後補修正（2026-12-25）

- **只限 Fabric**：發射器識用 mod 嘅生怪蛋；之前會將隻蛋當物品射出。NeoForge 版本身冇呢個問題。

## 後補修正（2026-12-24）

- **只限 Fabric**：之前漏咗一個 Forge 改動——馴服咗嘅龍（同其他馴服生物）殺死怪物，應該計入主人，所以會跌經驗同「玩家擊殺」先有嘅戰利品。舊 JAR 冇做到，而家同原版一樣。NeoForge 版本身冇呢個問題
- 龍、海蛇、Amphithere 等大型生物喺遠處出現嘅距離改返原版數值（128／256 個 chunk 上限，實際由 server 視距決定）；之前係 8–10 個 chunk

## 同 1.20.1 原版對比

原版 registry class 入面嘅 item、block、entity、block entity、sound、container、recipe 名稱，同埋 `IafConfig` 嘅欄位，全部搵到。
Myrmex 系列齊全。欠缺嘅 tag 係 1.21 改名或者取消（例如 `tools/bows` → `tools/bow`）。

### 可以喺 config 揀嘅行為（預設係原版）

上游 port 改咗以下行為；呢個 fork 將預設改返做 1.20.1 原版，並加咗開關。
檔案係 `config/iceandfire-common.toml` 嘅 `["Original Behaviour"]`。多人遊戲以 server 嗰份為準。

| 選項 | 預設（原版） | 改成 | 效果 |
|---|---|---|---|
| `Chains Bind Players` | `true` | `false` | 鎖鏈唔可以鎖玩家 |
| `Chains Bind Other Players Pets` | `true` | `false` | 鎖鏈唔可以鎖其他人嘅寵物 |
| `Gorgon Head Respects Protection` | `false` | `true` | Gorgon head 放過其他人嘅寵物，遵守 PvP / 領地 |
| `Gorgon Head Blocked By Blocks` | `false` | `true` | Gorgon head 會被方塊擋住 |
| `Cockatrice Scepter Respects Protection` | `false` | `true` | 權杖放過其他人嘅寵物，遵守 PvP / 領地 |
| `Limit Wild Dragon Search Height` | `false` | `true` | 野生龍只搵上下 32 格內嘅生物（較慳效能） |
| `Fix Dragon Chain Check` | `false` | `true` | 修正原版反轉咗嘅「被鎖住」判斷（飛行時間、卡住處理） |
| `Dragon Forge Ignores Wild Dragons` | `false` | `true` | 只有已馴服或者被鎖住嘅龍會被 dragon forge 吸引 |
| `Dragon Breath Block Interval` | `1` | `5` | 龍息每幾多 tick 改變方塊（較慳效能） |
| `Animal Fear Check Interval` | `1` | `20` | 動物／村民每幾多 tick 檢查可怕生物（較慳效能） |
| `Myrmex Forage Pause` | `0` | `100` | Myrmex 搵唔到食物後暫停幾多 tick（較慳效能） |

「改成」嗰欄就係上游 port 嘅設定。冇開關嘅其他 bug 修正同效能改寫（例如龍息路徑點樣取樣）見 [README](README.md) 同 [PORTLOG](PORTLOG.md)。
