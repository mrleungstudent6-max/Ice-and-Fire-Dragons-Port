# Ice and Fire 2.1.13：Fabric 1.20.1 移植

由原版 Forge 1.20.1 source（`main` branch）直接移植。目標係原版行為：生物、數值、AI、生成、配方、設定檔都沿用原版程式碼同資料。

## 安裝

- Minecraft 1.20.1、Java 17 或以上、Fabric Loader 0.16.14 或以上、Fabric API（用 0.92.13+1.20.1 測試）
- 一個 JAR 就夠：Citadel（只限用到嘅部分）同 Forge Config API Port 已經包埋，**唔使**另外裝
- Server 同每個玩家都要裝
- JEI 係可選；JEI 15.75.0.244 要 Fabric Loader 0.19.4 或以上
- 設定檔同 Forge 版一樣：`config/iceandfire-common.toml`、`config/iceandfire-client.toml`，可以直接搬過嚟

## 2.1.13-beta.21（2026-12-29）

加咗「效能模式」同「可以揀嘅行為」，同 1.20.5 或以上版本一樣。**預設全部熄咗，即係原版行為**；舊 config 會自動加返呢啲選項。多人遊戲以 server 嗰份為準。

### 效能模式

`config/iceandfire-common.toml` 嘅 `["Performance"]` → `Performance Mode = true`（預設 `false`）。開咗會：

- **冇事做嘅野生龍同成年 Myrmex（蟻后除外）喺 64 格內冇玩家時休息**：每 79 tick 只醒 20 tick。要企定或者瞓緊、冇目標、冇受傷、冇騎乘先會休息；玩家行近、受傷就會即刻醒。龍嘅年齡同飢餓照常計。代價：遠處嘅龍最多遲 3 秒先會對周圍有反應。馴服咗嘅龍唔受影響。
- `Dragon Breath Block Interval` 最少 5、`Animal Fear Check Interval` 最少 20、`Myrmex Forage Pause` 最少 100、`Limit Wild Dragon Search Height` 開。
- 龍身邊全部係空氣時，唔再逐格問方塊有冇效果；有任何方塊就照遊戲原本做法。
- 鎖鏈、Gorgon head、權杖、dragon forge 嘅規則唔會變。

呢個版本冇量度過慳幾多毫秒；1.20.6 量度過，數字喺嗰個 branch 嘅 PORTING.md。

### 可以喺 config 揀嘅行為（預設係原版）

`config/iceandfire-common.toml` 嘅 `["Original Behaviour"]`：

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

## 2.1.13-beta.20（2026-12-29）

**內建 64x 材質**：資源包畫面多咗「Ice and Fire 64x」同「Eden Ring 64x」，喺 JAR 入面，唔使另外下載。預設熄咗，畫面同以前一樣；`content` 冇開嘅 mod 唔會出現佢嗰個。
圖片同獨立 64x 材質包 1.0.1 一樣（無損再壓縮），喺 `eden/src/main/resources/resourcepacks/*_64x`，授權見每個資料夾嘅 `CREDITS.txt`。遊戲內容冇改。

## 2.1.13-beta.19.4（2026-12-28）

**`content` 自己變返 `ice_and_fire`**：設定檔畀人寫到一半嗰陣，負責設定嘅程式庫（Forge Config API Port）有機會當佢係空檔，將全部選項變返預設。
`both` 變咗 `ice_and_fire`，下次開世界，Eden Ring 嘅嘢就會冇咗。修正：重設時保留今次開遊戲嘅選擇。其他選項仍然有機會變返預設（原版都係咁），有自訂設定請 backup。

**九頭蛇**：用指令（例如 `/data`）突然加頭，而新嘅頭正在噴吐，伺服器會 crash。修正咗。

## 2.1.13-beta.19.2（2026-12-27）

放低 Eden Ring 嘅告示牌之後，冇即刻彈出打字畫面。
修正：改用遊戲自己嘅告示牌物品（`SignItem`），同原版 Eden Ring 一樣。舊 JAR 要放低後再右 click 告示牌先打到字。

## 2.1.13-beta.19.1（2026-12-27）

修正材質包次序：玩家將材質包（例如 64x 包）放喺「Eden Ring」上面，重開遊戲後「Eden Ring」可能跳返上最頂。
成因：Fabric 將同一個 pack 登記兩次（資源、資料），冇 `pack.mcmeta` 時自動產生嘅格式號唔同；遊戲用咗資料嗰份就當佢唔兼容，踢出次序再加返喺最頂。

呢個 Minecraft 版本冇受影響（修正前後各重開 6 次，次序都啱），所以今次只改版本號，內容同 beta.19 一樣。

由舊版更新、而「Eden Ring」已經喺最頂嘅玩家，要自己將材質包移返上去一次。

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
Source 喺 `eden/`，以 Reforked（1.21.1）為準轉做 1.20.1，寫法參考原版 1.19.2 嘅 code。

**BCLib 同 WorldWeaver 冇包入去**：佢哋有部份檔案唔准咁樣轉載（All Rights Reserved／CC BY-NC-SA）。只抄咗 MIT 授權而又用到嘅少量 code（`paulevs.edenring.lib`），傢俬、梯、活板門模型由呢個 fork 重新畫。所以玩家唔使另外裝呢兩個 mod。

### 同原版 Eden Ring 唔同嘅地方

- 冇咗：逐個方塊／物品／生物熄嘅設定（原版會 crash，[#64](https://github.com/paulevsGitch/EdenRing/issues/64)）；Iris 專用嘅畫面晃動修正；BCLib 自己嘅設定畫面同歡迎畫面。
- 群系分佈：同一個 seed 每次一樣。原版每次開遊戲都會唔同。地形形狀同原版同 seed 對比 98% 以上一樣。
- 傢俬、梯同活板門嘅貼圖位置同原版有少少出入；彩蛋貼圖係呢個 fork 畫。
- 洞穴用普通空氣，唔係 `cave_air`。
- 補返 1.21.1 Reforked 漏咗嘅嘢：成套木材配方、三個熔爐配方、limphium 畫配方、門／吊牌／青苔／雙層半磚掉落、鎬鏟鋤 tag。
- 修正：導覽書插圖（1.21.1 會貼錯圖）；limphium 畫嘅碰撞箱（原版大咗 16 倍）。
- 刪除：原版一個用唔到嘅 `gravilite_block_recipe`。
- 熔爐一次燒出多過一件嘢：呢個 Minecraft 版本本身唔支援，所以加咗自己嘅配方類型 `edenring:smelting`，只有 slime ball 一個配方用。

### 合併版測試（1.20.1 Fabric，2026-12-25）

| 測試 | 結果 |
|---|---|
| 正式 Fabric server（唔係開發環境），`ice_and_fire`／`eden_ring`／`both` 各開一次 | 三個都正常開關；Eden Ring 維度生成到，生物召喚到 |
| 自動測試，`ice_and_fire` 同 `both` 各一次 | 104/104、104/104 |
| 真 client 影全部 Eden Ring 方塊、物品、天空、傳送門、導覽書 | 同其他版本對圖一致 |
| Limphium 畫掛牆：東南西北四面牆，10 款逐幅掛，再用物品掛 | 51 幅全部掛到；server 同 client 嘅位置、方向、款式一致 |
| 獨立 server ＋ client 用 `both` 騎龍飛行 | 正常 |
| 舊世界換上呢個 JAR；再轉 `both`、轉返、再轉 `both` | 世界開到，冇 crash |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、幾個真人一齊玩、同其他 mod（Sodium、Iris 等）一齊用。

## 點樣移植

- 模組邏輯盡量逐行保留原版
- `forge/`：自己寫嘅一層薄 API，只包原版用到嘅 Forge 事件、註冊、網絡同設定介面
- `citadel/`：由 Citadel 搬入嚟嘅動畫、Tabula 模型同相關工具
- `mixin/`、`fabric/`：Forge 改過 Minecraft 嘅位置，用 mixin 或者 Fabric API 喺同一個位置接返
- `data/forge/tags` 加返 Forge 自帶嘅 tag；同時會接受其他 Fabric mod 嘅 `#c:` tag（銀、銅粒、藍寶石等）

## 同原版嘅差異

冇刻意移除任何生物、方塊、物品、結構或者配方。已知嘅細微差異：

- 召喚水晶強制載入區塊嘅 ticket 唔會跨伺服器重啟保存
- 換維度用 vanilla 嘅 `changeDimension`，冇 Forge 嘅 teleporter 介面俾其他 mod 用
- Forge 主選單嘅額外文字（mod 數量、更新提示）唔會出現；Ice and Fire 自己嘅主選單有
- 創造模式分頁喺第二頁（Fabric API 嘅排法）
- 海馬唔會浸死，由 `canBreatheUnderwater` 做；原版用 Forge 嘅 `canDrownInFluidType`
- Tinkers' Construct 喺 Fabric 1.20.1 冇對應版本，所以冇做相關兼容

修正咗嘅原版問題：

- 九頭蛇停止噴吐嘅 entity event 由 60+ 改做 70+，因為 63 號同 vanilla 嗅探獸相撞，client 會出錯
- Myrmex 執裝備時用物品本身嘅裝備欄；原版呢度可能 crash
- 四個 Myrmex resin／龍箭檔案喺原版有兩份，只保留 datagen 嗰份

修正咗嘅原版 bug（所以呢幾樣同原版唔同；修正由上游 2.1.13-beta.19 搬過嚟）：

- Myrmex 手杖畫面嘅按鈕同圖鑑講台嘅費用提示，原版整咗但冇畫出嚟，而家見到
- 召喚水晶：每次召喚獨立記錄，兩個玩家同時召喚唔會再互相影響；原版只可以喺主世界用，而家其他維度都得（龍要同玩家喺同一個維度）；已經死咗嘅龍唔會再留低位置
- 用 Myrmex 蟲群物品召喚嘅蟲，重新載入區塊之後會記得召喚者
- 主選單嘅 splash 文字改為背景下載，網絡慢唔會再令遊戲停住；網上版本到咗先用，之前用 mod 自己嗰份
- 騎乘同轉視角嘅按鍵只處理自己，唔會因為視線內有其他玩家而重複處理

照原版保留嘅問題：

- 龍眼發光層讀 `firedragon_Ground.tbl`，但檔名係細楷，所以喺 JAR 入面唔會顯示；開 client 時 log 會有 `in is null`
- `firedragon_swimming.tbl` 同 `firedragon_swim5.tbl` 原版都冇，log 會有警告
- Stymphalian 鳥射出嘅羽毛落地後唔會跌物品，因為原版只喺 client 做

## 後補修正：騎乘（2026-12-25）

- 騎龍（同其他騎得嘅飛行生物）：伺服器太慢、龍飛出有 tick 嘅區塊之後，玩家會卡喺龍上落唔到龍（原版同 Minecraft 自己嘅限制）；而家區塊會跟住玩家載入，隨時落得。

## 後補修正：limphium 畫（2026-12-25）

- 掛喺某啲方向嘅牆，或者闊／高兩格嘅畫，client 見到嘅位置或方向同 server 唔同（可以偏一格）。之前嘅測試只喺一面牆數數目，冇發現。而家同原版畫一樣，傳送掛牆嘅方塊同方向；測試改為四面牆逐幅對位。
- 生物動畫同「揮動武器」（鬼魂劍）嘅網絡訊息，原版喺網絡執行緒直接改遊戲：動畫偶然漏播，亦有機會令遊戲不穩定。而家排返入遊戲主執行緒。

## 後補修正（2026-12-24）

- 之前漏咗一個 Forge 改動——馴服咗嘅龍（同其他馴服生物）殺死怪物，應該計入主人，所以會跌經驗同「玩家擊殺」先有嘅戰利品。舊 JAR 冇做到，而家同原版一樣
- 龍、海蛇、Amphithere 等大型生物喺遠處出現嘅距離改返原版數值（128／256 個 chunk 上限，實際由 server 視距決定）；之前係 8–10 個 chunk
- 騎龍時按 X 可以落地：Forge 會將按鍵傳俾同一個鍵嘅全部功能，原版 Minecraft 只傳俾其中一個，而 X 亦係「載入快捷欄」。之前嘅 JAR 冇補返呢個 Forge 改動

## 測試

用軟件渲染，喺 Linux 自動測試：

| 測試 | 結果 |
|---|---|
| Server 自動測試（`tools/selftest.sh`） | 104/104 |
| Client 畫面同操作：生物、龍、石像、GUI、圖鑑、粒子（`tools/scenetest.sh`） | 55/55 |
| Client：九頭蛇戰、騎龍飛行同噴火、護甲、方塊（`tools/scenetest.sh hydra`） | 18/18 |
| 獨立伺服器加真 client 連線，包括 JEI 分類（`tools/nettest.sh`） | server 12/12，client 10/10 |
| 真按鍵騎龍飛行：起飛、撞爛樹葉、前進、轉彎、X 下降、落龍，三種龍（`IAF_NETTEST=flight tools/nettest.sh`） | 39/39 |
| 正式 JAR 喺非開發環境嘅 server 同 client（`tools/prodtest.sh`） | 連到、生到龍、畫面正常 |
| 原版 2.1.13-beta-5 喺 NeoForge 47.1.106 開嘅世界，用呢個版本載入（`tools/worldcmp.py`） | 93 項實體同方塊資料、123 種方塊一致；只有計時器、屬性次序、會過期嘅藥水效果同 Forge 專用欄位有別 |

粒子檢查喺機器好忙時試過失敗（背景牆未畫好），之後重跑通過。

**未測試**：

- 聲音（測試機冇音效裝置）
- 真 GPU、Windows 同 macOS
- 多個真人玩家長時間一齊玩
- 其他 mod（JEI 除外），包括 Sodium、Iris 等渲染 mod
- 玩家自己嘅舊 Forge 世界；上面嘅存檔測試係細細個、專登整嘅世界。用舊世界之前請先 backup

## Build

```bash
./gradlew build
```

Gradle 要用 Java 25 或以上行（JAR 本身 Java 17 就行到）；JAR 喺 `build/libs`。

## 來源同授權

- 原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)：LGPL-3.0
- [Citadel](https://github.com/AlexModGuy/Citadel) 1.20 branch，commit `8c09dce8a1574d210de72eb0bf5874fe1dc6532e`：LGPL-3.0，package 改名放入 `citadel/`
- [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) 8.0.3：MPL-2.0，原封不動包喺 JAR 入面
- 部分測試同 Fabric 接駁碼來自 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 1.21.1 移植：LGPL-3.0
