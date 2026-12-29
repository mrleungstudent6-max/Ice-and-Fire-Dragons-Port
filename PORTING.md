# 關於呢個 fork / About this fork — Minecraft 26.4.1

- 原版 Original: [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire) 2.1.13 (1.20.1, LGPL-3.0)，喺 `main` branch。
- 呢個 branch 以 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 `mc/26.3` branch (commit `b367ac498`, 2.1.13-beta.19, LGPL-3.0) 為基礎。
  1.21.1 至 26.3 嘅移植係 Vladeezyy 嘅功勞；26.3 → 26.4.1 由呢個 fork 做（上游未有 26.4.1）。
- [Rampart](https://github.com/Vladeezyy/rampart) 1.1.0（LGPL-3.0，取代 Citadel）已經包入個 mod JAR（jar-in-jar），玩家唔使另外裝。
  由 Rampart commit `16cffe031e553cfac2511c62103474d2e43d8be4` build，只改咗 build 版本號，改動喺 [rampart-26.4.1.patch](rampart-26.4.1.patch)。
- 需要：Java 25；NeoForge 26.4.1.5-beta 或以上（NeoForge 26.4.1 暫時只有 beta），或者 Fabric Loader 0.20.1 + Fabric API 0.170.0+26.4.1。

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

測試（NeoForge）：自動測試 114/114（`both`、`ice_and_fire`）；畫面檢查全過；連線、騎龍飛行 39/39；正式 server 同 client；舊版世界換新 JAR；對圖見到光柱同箱蓋。

## 2.1.13-beta.19.2（2026-12-27）

放低 Eden Ring 嘅告示牌之後，冇即刻彈出打字畫面。
呢個 Minecraft 版本本身冇呢個問題，只係跟其他版本統一版本號。

## 2.1.13-beta.19.1（2026-12-27）

修正材質包次序：玩家將材質包（例如 64x 包）放喺「Eden Ring」上面，重開遊戲後「Eden Ring」可能跳返上最頂。
成因：Fabric 將同一個 pack 登記兩次（資源、資料），冇 `pack.mcmeta` 時自動產生嘅格式號唔同；遊戲用咗資料嗰份就當佢唔兼容，踢出次序再加返喺最頂。

呢個 Minecraft 版本冇受影響（修正前後各重開 6 次，次序都啱），所以今次只改版本號，內容同 beta.19 一樣。

由舊版更新、而「Eden Ring」已經喺最頂嘅玩家，要自己將材質包移返上去一次。

## NeoForge 合併版（2026-12-27）

NeoForge 26.4.1 而家同 Fabric 一樣，一個 JAR 有齊 Ice and Fire 同 Eden Ring（NeoForge 26.4.1.5-beta 或以上；NeoForge 26.4.1 暫時只有 beta）。

- `eden/src/main`：兩個 loader 共用。`eden/src/fabric`、`eden/src/neoforge`：每個 loader 自己嘅部份（`EdenPlatform`、`EdenClientPlatform`、`ConfigDir`、入口）。
- Eden Ring 全部方塊喺 NeoForge 嘅 `RegisterEvent`（BLOCK）一次過登記；renderer 同粒子喺 client registry 嘅 `RegisterEvent`；其他（顏色、模型層、剝皮、戰利品⋯⋯）用 NeoForge 事件。
- Ice and Fire 嘅資料同物品模型喺 `resourcepacks/ice_and_fire`，揀 `eden_ring` 時先可以熄到。
- 兩個內置資源包放喺最底：玩家嘅材質包一定喺佢哋上面。

| 測試 | 結果 |
|---|---|
| 自動測試：NeoForge `both`、NeoForge `ice_and_fire`、Fabric `both`（共用源碼改咗，所以重跑） | 114/114、114/114、113/113 |
| 498 個 Eden Ring 方塊狀態嘅數值，同 Fabric 版對比 | 完全一樣 |
| 物品資料同 tag、剝皮、導覽書戰利品、植物落腳位、配方、重力、點傳送門同傳送、vex 變 allay，同 Fabric 版對比 | 一樣（欠咗嘅 `c:fence_gates` tag 已補） |
| 47 張 Eden Ring 畫面（`both`、`eden_ring`）同 Fabric 對圖；Limphium 畫 51 幅；Ice and Fire 場景檢查 | 一致（個別樹同藤每次生成都可能唔同，兩個 loader 都係）；51/51；55/55 |
| 獨立 server ＋ client；騎龍飛行 | 正常；39/39 |
| 正式 server 26.4.1.5-beta 同 26.4.1.7-beta：冇設定檔、三個 `content` 喺同一個世界切換 | 8 次都正常開關 |
| 舊版（淨係 Ice and Fire）世界換新 JAR，再轉 `both` | 龍、方塊、箱內物品仲喺度；設定保留 |
| 正式 client 入正式 server：26.4.1.7-beta（JEI 32.5.0.18）、26.4.1.5-beta（冇 JEI，開 64x 材質包） | 正常；箱、告示牌、吊牌畫面都開到 |
| 材質包次序：切換 `content` 重開 5 次 | 5 次都啱 |

未測試：聲音、真顯示卡／Vulkan、幾個真人一齊玩、JEI 以外嘅 mod、NeoForge 26.4.1 正式版（未出）。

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

### 合併版測試（26.4.1 Fabric，2026-12-25）

| 測試 | 結果 |
|---|---|
| 正式 Fabric server（唔係開發環境），`ice_and_fire`／`eden_ring`／`both` 各開一次 | 三個都正常開關；Eden Ring 維度生成到，生物召喚到 |
| 自動測試，`ice_and_fire` 同 `both` 各一次 | 112/112、112/112 |
| 真 client 影全部 Eden Ring 方塊、物品、天空、傳送門、導覽書 | 同其他版本對圖一致 |
| Limphium 畫掛牆：東南西北四面牆，10 款逐幅掛，再用物品掛 | 51 幅全部掛到；server 同 client 嘅位置、方向、款式一致 |
| 獨立 server ＋ client 用 `both` 騎龍飛行 | 正常 |
| 正式 client（唔係開發環境）用出好嘅 JAR 入正式 server（連 JEI 32.5.0.18；2026-12-26） | 入到；龍、Eden Ring 維度、透明方塊正常 |
| 舊世界換上呢個 JAR；再轉 `both`、轉返、再轉 `both` | 世界開到，冇 crash |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、幾個真人一齊玩、同其他 mod（Sodium、Iris 等）一齊用。

## 26.4.1 改咗啲乜（行為照舊，只係換 API）

- 投射物發射器行為、出生蛋、中毒／凋零免疫、金幣堆聲音：改為 26.4 嘅 data pack 格式（`dispense_behavior`、entity type tag、`block_sound_set`）。
- Renderer、screen、item model、龍嘅分層貼圖：改用 26.4 嘅 client registry。
- 龍／hydra 部件嘅 entity 判斷、loot 驗證、世界生成 log mixin：跟 26.4 新 API。

## 後補修正（2026-12-26）

- 藍寶石礦、銀礦同龍冰刺：用有任何附魔（例如 Fortune）嘅工具挖，之前會當做 Silk Touch，跌返方塊本身；而家只有 Silk Touch 先會，Fortune 正常加倍，同原版一樣。
- Eden Ring 嘅椅：坐低之後玩家低咗四分一格，而家返到原來高度。

## 後補修正：騎乘（2026-12-25）

- 騎龍（同其他騎得嘅飛行生物）：伺服器太慢、龍飛出有 tick 嘅區塊之後，玩家會卡喺龍上落唔到龍（原版同 Minecraft 自己嘅限制）；而家區塊會跟住玩家載入，隨時落得。
- Dread 馬：Minecraft 1.21.4 起將馬模型放大咗 10%，而家改返原版大細。

## 測試（2026-12-25 重跑；Rampart 測試係 2026-12-22）

| 測試 | NeoForge | Fabric |
|---|---|---|
| Server self-test（功能、config 選項、mixin） | 113/113 | 112/112 |
| Client 場景（龍、全部生物、盔甲、GUI、圖鑑、石像、鎖鏈、粒子、hydra 戰；軟件渲染） | 55/55 | 55/55 |
| 方塊同手持物品場景（講台、冰封蛋、精靈罐、傳送門、巨魔武器、冰封、鎖鏈、海妖畫面；`SCENE_ONLY=tiles`） | 12/12 | 12/12 |
| 真按鍵騎龍飛行：起飛、撞爛樹葉、前進、轉彎、X 下降、落龍，三種龍（`IAF_NETTEST=flight tools/nettest.sh`） | 39/39 | 39/39 |
| 獨立 server + 1 個 client 連線騎龍、騎 deathworm | 通過 | 通過 |
| 正式 server 淨係裝呢個 JAR（Fabric 加 Fabric API），召喚龍同 Myrmex | 通過 | 通過 |
| Rampart 自己嘅 self-test | 8/8 | 8/8 |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡／Vulkan 後端、多個真人長時間遊玩、由 1.20.1／1.21.1 升級真實存檔、同其他 mod（Sodium、Iris 等）一齊用。JEI 只係喺 NeoForge client 見到有載入，冇逐個配方檢查；Fabric 冇試 JEI。

Build：將 `rampart-26.4.1.patch` 套用喺上面嗰個 Rampart commit，行 `./gradlew publishToMavenLocal`，再喺呢度用 Java 25 行 `./gradlew build`。

## 合併上游 2.1.13-beta.19（2026-12-24）

- 騎緊嘅龍會再撞爛周圍方塊，可以喺樹底或者岩石下面起飛（1.21.2 之後 Minecraft 改咗，之前會卡住）
- Server 會知道騎緊嘅龍向前飛；之前以為佢停喺半空
- 龍鱗同海蛇鱗方塊嘅物品說明再次顯示顏色名
- **NeoForge：** 漏斗接觸過嘅容器唔會再一直佔住記憶體
- 主選單嘅 splash 文字改為背景下載，網絡慢唔會再令遊戲停住
- Myrmex 手杖畫面嘅按鈕同圖鑑講台嘅費用提示，原版整咗但冇畫出嚟，而家見到
- 用 Myrmex 蟲群物品召喚嘅蟲，重新載入區塊之後會記得召喚者（原版會唔記得）
- 按鍵只控制自己騎緊嘅坐騎，唔會影響視線內其他玩家嘅坐騎
- 羊等動物搵獨眼巨人（大約每秒一次）、閒置 Myrmex 兵蟻搵守衛對象（大約每秒兩次）嘅次數少咗，減輕 lag；原版係每兩 tick 搵一次，所以反應最多慢大約一秒

## 後補修正（2026-12-25）

2026-12-24 或之前下載嘅 26.4.1 JAR（兩個 loader）都有以下問題，請換新：

- **被海妖歌聲迷惑時，遊戲會將玩家踢出世界**：畫面效果用咗 26.4 已經改名嘅 shader。而家正常顯示。
- 冰龍同 Dread 生物喺粉雪入面會受冰凍傷害：26.4 改咗 entity type tag 嘅名。而家同原版一樣免疫。
- 精靈罐放低之後，入面嘅精靈會喺畫面消失。
- 海妖迷惑畫面嘅粉紅色濃度改返原版。

## 後補修正（2026-12-24）

- **只限 Fabric**：之前漏咗一個 Forge 改動——馴服咗嘅龍（同其他馴服生物）殺死怪物，應該計入主人，所以會跌經驗同「玩家擊殺」先有嘅戰利品。舊 JAR 冇做到，而家同原版一樣。NeoForge 版本身冇呢個問題
- 龍、海蛇、Amphithere 等大型生物喺遠處出現嘅距離改返原版數值（128／256 個 chunk 上限，實際由 server 視距決定）；之前係 8–10 個 chunk

## 同 1.20.1 原版對比

冇發現欠缺嘅功能。冇開關嘅上游 bug 修正同效能改寫（例如龍息路徑點樣取樣）仍然同原版唔完全一樣，見 [README](README.md) 同 [PORTLOG](PORTLOG.md)。

### 效能模式

`config/iceandfire-common.toml` 嘅 `["Performance"]` → `Performance Mode = true`（預設 `false`，即係原版行為；舊 config 會自動加返呢項）。多人遊戲以 server 嗰份為準。開咗會：

- **冇事做嘅野生龍同成年 Myrmex（蟻后除外）喺 64 格內冇玩家時休息**：每 79 tick 只醒 20 tick。要企定或者瞓緊、冇目標、冇受傷、冇騎乘先會休息；玩家行近、受傷就會即刻醒。龍嘅年齡同飢餓照常計。代價：遠處嘅龍最多遲 3 秒先會對周圍有反應（例如自己搵獵物）。馴服咗嘅龍唔受影響。
- `Dragon Breath Block Interval` 最少 5、`Animal Fear Check Interval` 最少 20、`Myrmex Forage Pause` 最少 100、`Limit Wild Dragon Search Height` 開。
- 鎖鏈、Gorgon head、權杖、dragon forge 嘅規則唔會變。

另外，唔使開任何設定：龍身邊全部係空氣時，唔再逐格問方塊有冇效果（火、蜘蛛網、傳送門等）；有任何方塊就照遊戲原本做法，結果一樣。

每 tick 用幾多毫秒（平均；**改之前 / 而家預設 / 效能模式**）（喺 26.3 量度；呢個版本用同一份 code，冇另外量度）：

| 場景 | NeoForge | Fabric |
|---|---|---|
| 12 條成年野生龍瞓緊 | 1.33 / 1.26 / 0.80 | 1.53 / 1.37 / 0.87 |
| 8 條成年龍醒住飛行（下面有 120 隻洞穴怪） | 2.17 / 1.76 / 1.67 | 2.31 / 2.05 / 1.97 |
| 3 條成年龍不停噴火拆牆 | 0.84 / 0.78 / 0.69 | 0.99 / 0.93 / 0.81 |
| 200 隻農場動物加一條龍 | 2.71 / 2.83 / 2.85 | 2.79 / 2.59 / 2.59 |
| 40 隻 Myrmex 工蟻 | 1.54 / 1.54 / 1.53 | 1.39 / 1.42 / 1.39 |
| 冇生物嘅底線 | 0.31 / 0.31 / 0.31 | 0.40 / 0.42 / 0.42 |

三種做法喺同一個 server 輪流行。數字係整個 server 嘅 tick，包括底線；重跑時會有 0.1 至 0.4 ms 上落（農場最大），所以農場、Myrmex 工蟻同噴火**冇可靠嘅改善**。醒住飛行嘅龍，預設已經快咗少少。穩定見到嘅係冇玩家喺附近嘅龍。你部機嘅毫秒會唔同。冇同其他移植版比較過。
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
