# 關於呢個 fork / About this fork

- 原版 Original: [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire) 2.1.13 (1.20.1, LGPL-3.0)，喺 `main` branch。
- 呢個 branch 以 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 `multiloader` branch (commit `c897b5302`, 2.1.13-beta.19, LGPL-3.0) 為基礎，
  支援 Minecraft 1.21.1 (NeoForge / Fabric)。1.21.1 移植工作嘅功勞屬於 Vladeezyy。
- [Rampart](https://github.com/Vladeezyy/rampart) 1.1.0（LGPL-3.0，取代 Citadel）已經包入個 mod JAR（jar-in-jar），玩家唔使另外裝。

## 2.1.13-beta.20（2026-12-29）

**內建 64x 材質**：資源包畫面多咗「Ice and Fire 64x」同「Eden Ring 64x」，喺 JAR 入面，唔使另外下載。預設熄咗，畫面同以前一樣；`content` 冇開嘅 mod 唔會出現佢嗰個。
圖片同獨立 64x 材質包 1.0.1 一樣（無損再壓縮），喺 `eden/src/main/resources/resourcepacks/*_64x`，授權見每個資料夾嘅 `CREDITS.txt`。遊戲內容冇改。

## 2.1.13-beta.19.4（2026-12-28）

**`content` 自己變返 `ice_and_fire`**：設定檔畀人寫到一半嗰陣，負責設定嘅程式庫（NeoForge）有機會當佢係空檔，將全部選項變返預設。
`both` 變咗 `ice_and_fire`，下次開世界，Eden Ring 嘅嘢就會冇咗。修正：重設時保留今次開遊戲嘅選擇。其他選項仍然有機會變返預設（原版都係咁），有自訂設定請 backup。

Fabric 1.20.5 或以上用呢個 port 自己嘅設定讀寫，冇呢個問題，所以冇新嘅 Fabric JAR。

## 2.1.13-beta.19.3（2026-12-28）

NeoForge：Eden Ring 傳送門嘅底座唔喺畫面入面時，光柱會消失；打開嘅 Eden Ring 箱蓋同大箱另一半都一樣。
成因：NeoForge 預設只當呢啲畫面得一格咁大。修正：寫明實際大細（光柱 3 格高，箱 2 格高）。Fabric 冇呢個問題，所以冇新嘅 Fabric JAR。

測試（NeoForge）：自動測試 107/107（`both`、`ice_and_fire`）；畫面檢查全過；連線、騎龍飛行 39/39；正式 server 同 client；舊版世界換新 JAR；對圖見到光柱同箱蓋。

## 2.1.13-beta.19.2（2026-12-27）

放低 Eden Ring 嘅告示牌之後，冇即刻彈出打字畫面。
修正：改用遊戲自己嘅告示牌物品（`SignItem`），同原版 Eden Ring 一樣。舊 JAR 要放低後再右 click 告示牌先打到字。

## 2.1.13-beta.19.1（2026-12-27）

修正材質包次序：玩家將材質包（例如 64x 包）放喺「Eden Ring」上面，重開遊戲後「Eden Ring」可能跳返上最頂。
成因：Fabric 將同一個 pack 登記兩次（資源、資料），冇 `pack.mcmeta` 時自動產生嘅格式號唔同；遊戲用咗資料嗰份就當佢唔兼容，踢出次序再加返喺最頂。

修正：加咗 `eden/src/main/resources/resourcepacks/eden_ring/pack.mcmeta`，寫明支援嘅格式。修正前重現到（Eden Ring 跳咗上去）；修正後重開 6 次都啱。

由舊版更新、而「Eden Ring」已經喺最頂嘅玩家，要自己將材質包移返上去一次。

## NeoForge 合併版（2026-12-27）

NeoForge 1.21.1 而家同 Fabric 一樣，一個 JAR 有齊 Ice and Fire 同 Eden Ring（最低 NeoForge 21.1.197）。

- `eden/src/main`：兩個 loader 共用。`eden/src/fabric`、`eden/src/neoforge`：每個 loader 自己嘅部份（`EdenPlatform`、`EdenClientPlatform`、`ConfigDir`、入口）。
- Eden Ring 全部方塊喺 NeoForge 嘅 `RegisterEvent`（BLOCK）一次過登記；其他（顏色、模型、燃料、剝皮、戰利品⋯⋯）用 NeoForge 事件。
- 天空：NeoForge 靠 dimension type 嘅 `effects` 搵天空，所以 build NeoForge JAR 時改成 `edenring:edenring`（`neoforge/build.gradle`）。
- Ice and Fire 嘅資料搬咗入 `resourcepacks/ice_and_fire`，揀 `eden_ring` 時先可以熄到。
- Eden Ring 嘅資源包放喺最底：玩家嘅材質包一定喺佢上面，由舊版更新都唔使自己移。

| 測試 | 結果 |
|---|---|
| 自動測試，`ice_and_fire` 同 `both` | 107/107、107/107 |
| 498 個 Eden Ring 方塊狀態嘅數值，同 Fabric 版對比 | 完全一樣 |
| 剝皮／鋤／鏟、燃料、堆肥、導覽書戰利品、植物落腳位、配方、重力、點傳送門，同 Fabric 版對比 | 一樣（NeoForge 自己多加咗柵欄 tag） |
| 34 張 Eden Ring 畫面（`both` 同 `eden_ring`）同 Fabric 對圖；Ice and Fire 場景檢查 | 一致；52/52 |
| 獨立 server ＋ client，騎龍飛行 | 正常 |
| 正式 server 21.1.197 同 21.1.262：三個 `content` 喺同一個世界切換；舊版世界換新 JAR | 全部正常開關 |
| 正式 client 入正式 server：21.1.262（有 JEI）、21.1.197（冇 JEI，JEI 自己要 21.1.238） | 正常 |
| 材質包次序：重開 6 次 | 6 次都啱 |

修正（兩個 loader 共用嘅源碼）：放低 Eden Ring 嘅告示牌，而家會好似原版咁即刻彈出編輯畫面。Fabric 由 2.1.13-beta.19.2 開始有呢個修正。

未測試：聲音、真顯示卡、幾個真人一齊玩、JEI 以外嘅 mod。

## 合併版：Ice and Fire ＋ Eden Ring

一個 JAR，三個玩法。`config/iceandfire-common.toml` 第一個選項：

| `content =` | 玩咩 |
|---|---|
| `"ice_and_fire"`（預設） | 只玩 Ice and Fire |
| `"eden_ring"` | 只玩 Eden Ring |
| `"both"` | 兩個都玩 |

改完要重開遊戲；server 同每個玩家要揀同一樣。用緊嘅世界熄咗其中一個 mod，佢嘅方塊、物品、生物同維度會喺世界消失，所以改之前一定要 backup。

**Eden Ring 係邊個做：** 原作 [paulevs](https://github.com/paulevsGitch/EdenRing)（code、美術），y3z0n（音樂、音效）、Firel（音樂）；
移植 [Eden Ring Reforked](https://github.com/ErzeKawek/EdenRing-Reforked)：Erzekawek、ChristopherJ123、OpenBagTwo、Villhume。MIT 授權，見 `LICENSE_edenring`。
Source 喺 `eden/`，以 Reforked（1.21.1）為準，再對返 1.20.1。

**BCLib 同 WorldWeaver 冇包入去**：佢哋有部份檔案唔准咁樣轉載（All Rights Reserved／CC BY-NC-SA）。只抄咗 MIT 授權而又用到嘅少量 code（`paulevs.edenring.lib`），傢俬、梯、活板門模型由呢個 fork 重新畫。所以玩家唔使另外裝呢兩個 mod。

### 同原版 Eden Ring 唔同嘅地方

- 冇咗：逐個方塊／物品／生物熄嘅設定（原版會 crash，[#64](https://github.com/paulevsGitch/EdenRing/issues/64)）；Iris 專用嘅畫面晃動修正；BCLib 自己嘅設定畫面同歡迎畫面。
- 群系分佈：同一個 seed 每次一樣。原版每次開遊戲都會唔同。地形形狀同原版同 seed 對比 98% 以上一樣。
- 傢俬、梯同活板門嘅貼圖位置同原版有少少出入；彩蛋貼圖係呢個 fork 畫。
- 洞穴用普通空氣，唔係 `cave_air`。
- 補返 1.21.1 Reforked 漏咗嘅嘢：成套木材配方、三個熔爐配方、limphium 畫配方、門／吊牌／青苔／雙層半磚掉落、鎬鏟鋤 tag。
- 修正：導覽書插圖（1.21.1 會貼錯圖）；limphium 畫嘅碰撞箱（原版大咗 16 倍）。
- 刪除：原版一個用唔到嘅 `gravilite_block_recipe`。

### 合併版測試（1.21.1 Fabric，2026-12-25）

| 測試 | 結果 |
|---|---|
| 正式 Fabric server（唔係開發環境），`ice_and_fire`／`eden_ring`／`both` 各開一次 | 三個都正常開關；Eden Ring 維度生成到，生物召喚到 |
| 自動測試，`ice_and_fire` 同 `both` 各一次 | 105/105、105/105 |
| 真 client 影全部 Eden Ring 方塊、物品、天空、傳送門、導覽書 | 同其他版本對圖一致 |
| Limphium 畫掛牆：東南西北四面牆，10 款逐幅掛，再用物品掛 | 51 幅全部掛到；server 同 client 嘅位置、方向、款式一致 |
| 獨立 server ＋ client 用 `both` 騎龍飛行 | 正常 |
| 舊世界換上呢個 JAR；再轉 `both`、轉返、再轉 `both` | 世界開到，冇 crash |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、幾個真人一齊玩、同其他 mod（Sodium、Iris 等）一齊用。

## 狀態

2026-12-22 用 Rampart `98e7eae` build 同測試（Minecraft 1.21.1）：

- `./gradlew build`：NeoForge 同 Fabric 都成功。
- Server self-test：NeoForge 106/106，Fabric 105/105（2026-12-25 重跑，包括下面全部 config 選項嘅測試）。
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

## 後補修正（2026-12-26）

- 藍寶石礦、銀礦同龍冰刺：用有任何附魔（例如 Fortune）嘅工具挖，之前會當做 Silk Touch，跌返方塊本身；而家只有 Silk Touch 先會，Fortune 正常加倍，同原版一樣。
- Eden Ring 嘅椅：坐低之後玩家低咗四分一格，而家返到原來高度。
- **Minecraft 1.21／1.21.1 本身嘅 bug**：熄 server 或者退出單人世界時，如果啱啱離開又返去嘅區塊仲生成緊（騎龍快速飛行好易發生），遊戲會永遠停喺「Saving worlds」。Mojang 喺 1.21.2 先修正；呢個 mod 幫 1.21.1 修埋。測試：冇裝 mod 嘅原版 server 6 次有 6 次停唔到，裝咗呢個 JAR 6 次全部正常停到（喺 1.21.1 Fabric 測試）。

## 後補修正：騎乘（2026-12-25）

- 騎龍（同其他騎得嘅飛行生物）：伺服器太慢、龍飛出有 tick 嘅區塊之後，玩家會卡喺龍上落唔到龍（原版同 Minecraft 自己嘅限制）；而家區塊會跟住玩家載入，隨時落得。
- 配方同食物：舊版 Fabric API 冇嘅共用標籤（種子、金粒、黑曜石、羽毛）由 mod 自己補返。

## 後補修正：limphium 畫（2026-12-25）

- 掛喺某啲方向嘅牆，或者闊／高兩格嘅畫，client 見到嘅位置或方向同 server 唔同（可以偏一格）。之前嘅測試只喺一面牆數數目，冇發現。而家同原版畫一樣，傳送掛牆嘅方塊同方向；測試改為四面牆逐幅對位。

## 後補修正（2026-12-25）

- **只限 Fabric**：發射器識用 mod 嘅生怪蛋；之前會將隻蛋當物品射出。NeoForge 版本身冇呢個問題。

## 後補修正（2026-12-24）

- **只限 Fabric**：之前漏咗一個 Forge 改動——馴服咗嘅龍（同其他馴服生物）殺死怪物，應該計入主人，所以會跌經驗同「玩家擊殺」先有嘅戰利品。舊 JAR 冇做到，而家同原版一樣。NeoForge 版本身冇呢個問題
- 龍、海蛇、Amphithere 等大型生物喺遠處出現嘅距離改返原版數值（128／256 個 chunk 上限，實際由 server 視距決定）；之前係 8–10 個 chunk

## 同 1.20.1 原版對比

原版 registry class 入面嘅 item、block、entity、block entity、sound、container、recipe 名稱，同埋 `IafConfig` 嘅欄位，全部搵到。
Myrmex 系列齊全。欠缺嘅 tag 係 1.21 改名或者取消（例如 `tools/bows` → `tools/bow`）。

### 效能模式

`config/iceandfire-common.toml` 嘅 `["Performance"]` → `Performance Mode = true`（預設 `false`，即係原版行為；舊 config 會自動加返呢項）。多人遊戲以 server 嗰份為準。開咗會：

- **冇事做嘅野生龍同成年 Myrmex（蟻后除外）喺 64 格內冇玩家時休息**：每 79 tick 只醒 20 tick。要企定或者瞓緊、冇目標、冇受傷、冇騎乘先會休息；玩家行近、受傷就會即刻醒。龍嘅年齡同飢餓照常計。代價：遠處嘅龍最多遲 3 秒先會對周圍有反應（例如自己搵獵物）。馴服咗嘅龍唔受影響。
- `Dragon Breath Block Interval` 最少 5、`Animal Fear Check Interval` 最少 20、`Myrmex Forage Pause` 最少 100、`Limit Wild Dragon Search Height` 開。
- 鎖鏈、Gorgon head、權杖、dragon forge 嘅規則唔會變。

另外，唔使開任何設定：龍身邊全部係空氣時，唔再逐格問方塊有冇效果（火、蜘蛛網、傳送門等）；有任何方塊就照遊戲原本做法，結果一樣。

每 tick 用幾多毫秒（平均；**改之前 / 而家預設 / 效能模式**）：

| 場景 | NeoForge | Fabric |
|---|---|---|
| 12 條成年野生龍瞓緊 | 2.08 / 1.93 / 1.01 | 1.81 / 1.44 / 0.67 |
| 8 條成年龍醒住飛行（下面有 120 隻洞穴怪） | 1.95 / 2.15 / 1.91 | 1.66 / 1.51 / 1.32 |
| 3 條成年龍不停噴火拆牆 | 0.69 / 0.77 / 0.61 | 0.55 / 0.53 / 0.55 |
| 200 隻農場動物加一條龍 | 3.64 / 3.68 / 3.23 | 3.36 / 3.70 / 3.52 |
| 40 隻 Myrmex 工蟻 | 1.63 / 1.73 / 1.26 | 1.36 / 1.37 / 1.26 |
| 冇生物嘅底線 | 0.33 / 0.40 / 0.34 | 0.33 / 0.34 / 0.31 |

三種做法喺同一個 server 輪流行。數字係整個 server 嘅 tick，包括底線；重跑時會有 0.1 至 0.4 ms 上落（農場最大），所以農場、Myrmex 工蟻同噴火**冇可靠嘅改善**。喺 1.21.1「身邊全部係空氣」嗰項都量度唔到穩定得益（1.21.1 本身嘅檢查較輕）。穩定見到嘅係冇玩家喺附近嘅龍。你部機嘅毫秒會唔同。冇同其他移植版比較過。
順帶修正（1.20.1 原版都有）：Hydra 喺兩個 tick 之間俾 `/data` 之類改咗頭數、而新頭正噴毒，會令 server crash。

重做測量：`IAF_BENCH=1 sh tools/stresstest.sh`（`LOADER=fabric` 或 `neoforge`）。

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
