# 關於呢個 fork / About this fork — Minecraft 1.21.8

- 原版 Original: [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire) 2.1.13 (1.20.1, LGPL-3.0)，喺 `main` branch。
- 呢個 branch 以 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 `mc/1.21.11` branch (commit `4d0005c5e`, 2.1.13-beta.19, LGPL-3.0) 為基礎。
  1.21.11 嘅移植係 Vladeezyy 嘅功勞；1.21.11 → 1.21.8（向後移植）由呢個 fork 做，上游未有 1.21.8。
- [Rampart](https://github.com/Vladeezyy/rampart) 1.1.0（LGPL-3.0，取代 Citadel）已經包入個 mod JAR（jar-in-jar），玩家唔使另外裝。
  由 Rampart commit `dbe6c6a74f16d99c3a71cd44cb958984efda31f5` 改到 1.21.8，改動喺 [rampart-1.21.8.patch](rampart-1.21.8.patch)。
- 需要：Java 21；NeoForge 21.8.57 或以上，或者 Fabric Loader 0.19.5 + Fabric API 0.136.1+1.21.8。

## 2.1.13-beta.20（2026-12-29）

**內建 64x 材質**：資源包畫面多咗「Ice and Fire 64x」同「Eden Ring 64x」，喺 JAR 入面，唔使另外下載。預設熄咗，畫面同以前一樣；`content` 冇開嘅 mod 唔會出現佢嗰個。
圖片同獨立 64x 材質包 1.0.1 一樣（無損再壓縮），喺 `eden/src/main/resources/resourcepacks/*_64x`，授權見每個資料夾嘅 `CREDITS.txt`。遊戲內容冇改。

## 2.1.13-beta.19.4（2026-12-29）

**NeoForge 1.21.8 都係二合一**：一個 JAR 有齊 Ice and Fire 同 Eden Ring，用 `content` 揀，預設仍然係 `ice_and_fire`。之前嘅 NeoForge JAR 淨係有 Ice and Fire。

**brain tree 帶電方塊射出嘅閃電**：材質路徑寫錯咗（1.21.2 至 1.21.11 都係），變咗紫黑色「缺材質」。修正咗，兩個 loader 都啱。

**`content` 自己變返 `ice_and_fire`**（NeoForge）：設定檔畀人寫到一半嗰陣，負責設定嘅程式庫有機會當佢係空檔，將選項變返預設。重設時保留今次開遊戲嘅選擇。其他選項仍然有機會變返預設（原版都係咁）。

## 2.1.13-beta.19.2（2026-12-27）

放低 Eden Ring 嘅告示牌之後，冇即刻彈出打字畫面。
修正：改用遊戲自己嘅告示牌物品（`SignItem`），同原版 Eden Ring 一樣。舊 JAR 要放低後再右 click 告示牌先打到字。

## 2.1.13-beta.19.1（2026-12-27）

修正材質包次序：玩家將材質包（例如 64x 包）放喺「Eden Ring」上面，重開遊戲後「Eden Ring」可能跳返上最頂。
成因：Fabric 將同一個 pack 登記兩次（資源、資料），冇 `pack.mcmeta` 時自動產生嘅格式號唔同；遊戲用咗資料嗰份就當佢唔兼容，踢出次序再加返喺最頂。

修正：加咗 `eden/src/main/resources/resourcepacks/eden_ring/pack.mcmeta`，寫明支援嘅格式。修正前重現到（Eden Ring 跳咗上去）；修正後重開 6 次都啱。

由舊版更新、而「Eden Ring」已經喺最頂嘅玩家，要自己將材質包移返上去一次。

## NeoForge 合併版（2026-12-29）

NeoForge 1.21.8 而家同 Fabric 一樣，一個 JAR 有齊 Ice and Fire 同 Eden Ring（NeoForge 21.8.57 或以上）。

- `eden/src/main`：兩個 loader 共用。`eden/src/fabric`、`eden/src/neoforge`：每個 loader 自己嘅部份（`EdenPlatform`、`EdenClientPlatform`、`ConfigDir`、入口）。
- Eden Ring 全部方塊喺 NeoForge 嘅 `RegisterEvent`（BLOCK）一次過登記；其他（顏色、模型層、剝皮、戰利品⋯⋯）用 NeoForge 事件。
- 雲、閃電喺 `RenderLevelStageEvent.AfterParticles` 畫；天空用同 Fabric 一樣嘅 mixin；透明方塊用 `ItemBlockRenderTypes`。
- Ice and Fire 嘅資料同物品模型喺 `resourcepacks/ice_and_fire`，揀 `eden_ring` 時先可以熄到。
- 兩個內置資源包放喺最底：玩家嘅材質包一定喺佢哋上面。

| 測試 | 結果 |
|---|---|
| 自動測試：NeoForge `both`、`ice_and_fire`；Fabric `both`（共用源碼改咗，所以重跑） | 112/112、112/112；111/111 |
| 全部 Eden Ring 方塊狀態嘅數值，同 Fabric 版對比 | 完全一樣 |
| 物品資料同 tag、剝皮、導覽書戰利品、植物落腳位、配方、重力、點傳送門同傳送、vex 變 allay，同 Fabric 版對比 | 一樣；唯一分別：4 款圍欄喺 NeoForge 有 `c:fences`、`c:fences/wooden` tag |
| Eden Ring 畫面（天空、雲、閃電、方塊、物品、傳送門光柱、箱蓋）；Ice and Fire 場景檢查 | 正常；54/54 |
| 獨立 server ＋ client；騎龍飛行 | 正常；飛行 39/39 |
| 正式 server 21.8.57（1.21.8 嘅最新版）：冇設定檔、三個 `content` 喺同一個世界切換 | 正常 |
| 舊版（淨係 Ice and Fire）世界換新 JAR，再轉 `both` | 龍、方塊、箱內物品仲喺度 |
| 正式 client 入正式 server（21.8.57）：有 JEI 24.2.0.6、冇 JEI 但開 64x 材質包 | 正常 |
| 材質包次序：切換 `content` 重開 5 次 | 5 次都啱 |

雲同閃電只會喺 128 格以外出現（原版設計），視距要大過 8。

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

### 合併版測試（1.21.8 Fabric，2026-12-25）

| 測試 | 結果 |
|---|---|
| 正式 Fabric server（唔係開發環境），`ice_and_fire`／`eden_ring`／`both` 各開一次 | 三個都正常開關；Eden Ring 維度生成到，生物召喚到 |
| 自動測試，`ice_and_fire` 同 `both` 各一次 | 110/110、110/110 |
| 真 client 影全部 Eden Ring 方塊、物品、天空、傳送門、導覽書 | 同其他版本對圖一致 |
| Limphium 畫掛牆：東南西北四面牆，10 款逐幅掛，再用物品掛 | 51 幅全部掛到；server 同 client 嘅位置、方向、款式一致 |
| 獨立 server ＋ client 用 `both` 騎龍飛行 | 正常 |
| 正式 client（唔係開發環境）用出好嘅 JAR 入正式 server（連 JEI 24.2.0.6；2026-12-26） | 入到；龍、Eden Ring 維度、透明方塊正常 |
| 舊世界換上呢個 JAR；再轉 `both`、轉返、再轉 `both` | 世界開到，冇 crash |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、幾個真人一齊玩、同其他 mod（Sodium、Iris 等）一齊用。

## 後補修正（2026-12-26）

- 藍寶石礦、銀礦同龍冰刺：用有任何附魔（例如 Fortune）嘅工具挖，之前會當做 Silk Touch，跌返方塊本身；而家只有 Silk Touch 先會，Fortune 正常加倍，同原版一樣。
- Eden Ring 嘅椅：坐低之後玩家低咗四分一格，而家返到原來高度。

## 後補修正：騎乘（2026-12-25）

- 騎龍（同其他騎得嘅飛行生物）：伺服器太慢、龍飛出有 tick 嘅區塊之後，玩家會卡喺龍上落唔到龍（原版同 Minecraft 自己嘅限制）；而家區塊會跟住玩家載入，隨時落得。
- Dread 馬：Minecraft 1.21.4 起將馬模型放大咗 10%，而家改返原版大細。

## 後補修正：limphium 畫（2026-12-25）

- 掛喺某啲方向嘅牆，或者闊／高兩格嘅畫，client 見到嘅位置或方向同 server 唔同（可以偏一格）。之前嘅測試只喺一面牆數數目，冇發現。而家同原版畫一樣，傳送掛牆嘅方塊同方向；測試改為四面牆逐幅對位。

## 由 1.21.11 搬去 1.21.8 改咗啲乜（行為照 1.20.1）

- 繪圖：1.21.8 未有 1.21.9 嘅「提交式」繪圖。`SubmitNodeCollector` 係 mod 自己嘅小類別，即場畫出嚟；方塊、物品、盔甲、粒子、鬼魂同海妖嘅畫面都跟返 1.21.8 嘅方法。
- 42 種透明方塊（精靈罐、冰封龍蛋、Myrmex 樹脂玻璃、花、火把等）重新指定繪圖層：上游 1.21.11 冇咗呢段，喺 1.21.8 玻璃會變黑。
- 海妖迷惑畫面：新版 shader 嘅飽和度固定係 1.8，數值換算返做原版 0.8 嘅顏色。
- 精靈罐：放低之後 client 仍然見到入面嘅精靈（新版會讀空白更新而清走佢）。
- **Fabric**：X 掣同「載入工具列」共用，加返 key mapping 處理（NeoForge 自己有）；龍鍛造配方由 mod 自己嘅封包傳去 client（Fabric API 1.21.9 先有呢個功能）；發射器識用全部生怪蛋；馴服生物嘅擊殺計入主人。
- 大型生物嘅出現距離係原版數值；`["Original Behaviour"]` config 選項、寵物擊殺、單一 JAR 同其他版本一樣。
- 其餘係改名：`minecraft:chain`、game rules、`ResourceLocation`、容器同方塊方法等。

## 測試（2026-12-24）

| 測試 | NeoForge | Fabric |
|---|---|---|
| Server self-test（功能、config 選項、mixin、世界生成） | 111/111 | 110/110 |
| Client 場景（龍、全部生物、盔甲、GUI、圖鑑、石像、鎖鏈、粒子、hydra 戰；軟件渲染） | 54/54 | 54/54 |
| 方塊同手持物品場景（講台、冰封蛋、精靈罐、傳送門、巨魔武器、冰封、鎖鏈、海妖畫面；`SCENE_ONLY=tiles`） | 11/11 | 11/11 |
| 真按鍵騎龍飛行：起飛、撞爛樹葉、前進、轉彎、X 下降、落龍，三種龍（`IAF_NETTEST=flight tools/nettest.sh`） | 39/39 | 39/39 |
| 獨立 server + 1 個 client 連線騎龍、騎 deathworm | 2/2 | 2/2 |
| 正式 server 淨係裝呢個 JAR（Fabric 加 Fabric API），召喚龍同 Myrmex | OK | OK |
| Rampart 自己嘅 self-test 同畫面測試 | 8/8、9/9 | 8/8、9/9 |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、多個真人長時間遊玩、由 1.20.1／1.21.1 升級真實存檔、同其他 mod（Sodium、Iris 等）一齊用。JEI 只係喺 NeoForge client 見到有載入，冇逐個配方檢查；Fabric 冇試 JEI。

Build：將 `rampart-1.21.8.patch` 套用喺上面嗰個 Rampart commit，行 `./gradlew publishToMavenLocal`，再喺呢度行 `./gradlew build`（Gradle 用 Java 25 行，遊戲用 Java 21）。

## 已包含上游 2.1.13-beta.19

- 騎緊嘅龍會再撞爛周圍方塊，可以喺樹底或者岩石下面起飛（1.21.2 之後 Minecraft 改咗，之前會卡住）
- Server 會知道騎緊嘅龍向前飛；之前以為佢停喺半空
- 龍鱗同海蛇鱗方塊嘅物品說明再次顯示顏色名
- **NeoForge：** 漏斗接觸過嘅容器唔會再一直佔住記憶體
- 主選單嘅 splash 文字改為背景下載，網絡慢唔會再令遊戲停住
- Myrmex 手杖畫面嘅按鈕同圖鑑講台嘅費用提示，原版整咗但冇畫出嚟，而家見到
- 用 Myrmex 蟲群物品召喚嘅蟲，重新載入區塊之後會記得召喚者（原版會唔記得）
- 按鍵只控制自己騎緊嘅坐騎，唔會影響視線內其他玩家嘅坐騎
- 羊等動物搵獨眼巨人（大約每秒一次）、閒置 Myrmex 兵蟻搵守衛對象（大約每秒兩次）嘅次數少咗，減輕 lag；原版係每兩 tick 搵一次，所以反應最多慢大約一秒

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
