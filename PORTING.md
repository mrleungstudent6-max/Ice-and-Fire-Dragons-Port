# Ice and Fire 2.1.13 ＋ Eden Ring：Forge 1.18.2

一個 JAR 有齊 Ice and Fire 同 Eden Ring。Ice and Fire 部分以原版 Forge 1.18.2 source（`1.18.2` branch）為準，加埋呢個 fork 嘅修正；Eden Ring 部分同 Fabric 1.18.2 版係同一份 code，只換咗接駁 Forge 嘅位置。

## 安裝

- Minecraft 1.18.2、Java 17 或以上、Forge 40.2.0 或以上（用 40.2.0 同 40.3.12 測試）
- 一個 JAR 就夠：Citadel（只限用到嘅部分）已經包埋，**唔使**另外裝。其他 mod 要用 Citadel 都可以照裝
- 要刪走原版 Ice and Fire 同原版 Eden Ring 嘅 JAR：mod 名一樣，唔可以一齊放
- Server 同每個玩家都要裝
- JEI 係可選（用 10.7.0.1028 測試）。**唔好用 JEI 10.81.0.1029**：佢喺 Forge 40.3.12 自己會出錯，一入世界就斷線，唔裝呢個 mod 都一樣
- 設定檔同原版一樣：`config/iceandfire-common.toml`、`config/iceandfire-client.toml`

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

**`content` 自己變返 `ice_and_fire`**：設定檔畀人寫到一半嗰陣，負責設定嘅程式庫（Forge）有機會當佢係空檔，將全部選項變返預設。
`both` 變咗 `ice_and_fire`，下次開世界，Eden Ring 嘅嘢就會冇咗。修正：重設時保留今次開遊戲嘅選擇。其他選項仍然有機會變返預設（原版都係咁），有自訂設定請 backup。

**小氣球菇**：可以種喺普通草地同泥土，原版同 Fabric 版只可以種喺 Eden 菌絲。修正咗。之前寫「同 Fabric 零差異」，漏咗呢一項。

## 2.1.13-beta.19.2（2026-12-28）

第一個 Forge 二合一版本。內容同同一版本號嘅 Fabric 版一樣。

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
Source 喺 `eden/`，以 Reforked（1.21.1）為準轉做 1.18.2，寫法參考原版 1.18.2 嘅 code。

**BCLib 同 WorldWeaver 冇包入去**：佢哋有部份檔案唔准咁樣轉載（All Rights Reserved／CC BY-NC-SA）。只抄咗 MIT 授權而又用到嘅少量 code（`paulevs.edenring.lib`），傢俬、梯、活板門模型由呢個 fork 重新畫。所以玩家唔使另外裝呢兩個 mod。

### 同原版 Eden Ring 唔同嘅地方

- 冇咗：逐個方塊／物品／生物熄嘅設定（原版會 crash，[#64](https://github.com/paulevsGitch/EdenRing/issues/64)）；Iris 專用嘅畫面晃動修正；BCLib 自己嘅設定畫面同歡迎畫面。
- 群系分佈：同一個 seed 每次一樣。原版每次開遊戲都會唔同。地形形狀同原版同 seed 對比 98% 以上一樣。
- 傢俬、梯同活板門嘅貼圖位置同原版有少少出入；彩蛋貼圖係呢個 fork 畫。
- 洞穴用普通空氣，唔係 `cave_air`。
- 補返 1.21.1 Reforked 漏咗嘅嘢：成套木材配方、三個熔爐配方、limphium 畫配方、門／吊牌／青苔／雙層半磚掉落、鎬鏟鋤 tag。
- 修正：導覽書插圖（1.21.1 會貼錯圖）；limphium 畫嘅碰撞箱（原版大咗 16 倍）。
- 刪除：原版一個用唔到嘅 `gravilite_block_recipe`。
- 冇吊牌同吊牌畫面：Minecraft 1.18.2 未有吊牌（原版 1.18.2 嘅 Eden Ring 都冇）。反而多咗原版 1.18.2 冇、後來 Reforked 先加嘅嘢，例如 astrallium 礦同 Diskwing 生怪蛋。
- 冇 Allay 同 Vex 互相轉化：Minecraft 1.18.2 未有 Allay（原版 1.18.2 嘅 Eden Ring 都冇呢個功能）。
- 冇「黑暗」效果嘅天空處理：Minecraft 1.18.2 未有呢個效果。
- 熔爐一次燒出多過一件嘢：呢個 Minecraft 版本本身唔支援，所以加咗自己嘅配方類型 `edenring:smelting`，只有 slime ball 一個配方用。

### 合併版測試（Forge 1.18.2，2026-12-28）

| 項目 | 結果 |
|---|---|
| 自動測試（`both`；`ice_and_fire`） | 101/101；101/101；世界讀寫 4/4 |
| 畫面測試：全部生物、裝備、介面、雕像、粒子、九頭蛇打鬥 | 主場景 55/55；九頭蛇 18/18 |
| 獨立 server ＋ client；騎龍飛行 | 伺服器 12/12、client 9/9；飛行 39/39 |
| Eden Ring 同 Fabric 1.18.2 逐項比較（群系內容、方塊、配方、掉落、堆肥、傳送門、重力） | 零差異；同一個 seed，11 種群系嘅位置一樣 |
| Eden Ring 畫面（`both`、`eden_ring`）同 Fabric 對圖；Limphium 畫 51 幅 | 內容一致；51/51 |
| 正式 Forge server（40.2.0、40.3.12）：三個玩法、玩法之間轉換 | 6 次都正常開同關 |
| 正式 Forge client ＋ server：加入世界、箱、告示牌、Eden 維度、JEI、64x 材質包 | 正常 |
| 原版 Forge 1.18.2（Ice and Fire ＋ Citadel）做嘅世界，換呢個 JAR 開 | 可以直接開：方塊、箱入面嘅物品、寵物、龍嘅年齡同設定都冇失去；原版 1.18.2 自己嘅銅同紫水晶（6 種）會變成 Minecraft 嘅（試咗 34 種生物、每種方塊、每件物品） |

**未測試**：聲音（測試機冇音效裝置）、真顯示卡、Windows 同 macOS、幾個真人一齊玩、JEI 以外嘅 mod（Sodium 類、Iris／Oculus、Citadel 原裝 JAR 一齊放等）、玩家自己玩過嘅大型舊世界（換 JAR 之前請先 backup）。

## 點樣做

- `src/`：原版 Forge code 嘅結構（event、capability、network、DeferredRegister）
- `citadel/`：由 Citadel 搬入嚟嘅動畫、Tabula 模型同相關工具，package 改名，唔會撞原裝 Citadel
- `eden/`：Eden Ring；`paulevs.edenring.forge` 係接駁 Forge 嘅部分
- 兩個 mod 嘅資料放喺 JAR 入面兩個內置 pack（`resourcepacks/ice_and_fire`、`resourcepacks/eden_ring`），熄咗邊個就唔載入邊個

## 同原版嘅差異

冇刻意移除任何生物、結構或者配方。已知嘅差異：

- **原版 1.18.2 自己嘅銅錠、銅塊、銅礦、紫水晶、紫水晶塊、紫水晶礦冇咗**：原作者喺 1.19 起改用 Minecraft 本身嘅銅同紫水晶，呢個版本跟佢。開舊世界時會自動變成 Minecraft 嘅（紫水晶礦變紫水晶塊）
- 移植嘅係 source branch 最新版，比已發佈嘅 2.1.13-beta-2 JAR 新少少：多咗粗銀（raw silver）物品同方塊；凍結、鎖鏈、海妖迷惑等暫時狀態亦改咗儲存位置，所以由舊 JAR 嘅世界升級時，呢啲暫時狀態會清走（原版更新都係咁）
- 用啟動參數 `--server` 直接入服，Minecraft 1.18.2 會喺資源未載入完就入世界，有機會 crash（呢段係 Minecraft 自己嘅程式碼）。由主選單入服就冇事

修正咗嘅原版問題：

- Myrmex 執裝備時用物品本身嘅裝備欄；原版呢度可能 crash
- 三個 Myrmex resin／龍箭檔案喺原版有兩份，只保留 datagen 嗰份

修正咗嘅原版 bug（所以呢幾樣同原版唔同；修正由上游 2.1.13-beta.19 搬過嚟）：

- Myrmex 手杖畫面嘅按鈕同圖鑑講台嘅費用提示，原版整咗但冇畫出嚟，而家見到
- 原版嘅 Myrmex 手杖畫面睇唔到標題、聲望同房間名，「加房間」畫面嘅背景會畫錯做字型圖；而家兩個都正常
- 召喚水晶可以叫返喺未載入區塊嘅龍（設定 `Chunk Load Summon Crystal`，預設開）；原版喺錯嘅一邊檢查 `isClientSide`，所以冇反應。搵唔到龍時會顯示訊息。龍要同玩家喺同一個維度
- 用 Myrmex 蟲群物品召喚嘅蟲，重新載入區塊之後會記得召喚者
- 主選單嘅 splash 文字改為背景下載，網絡慢唔會再令遊戲停住；網上版本到咗先用，之前用 mod 自己嗰份
- 旗幟圖案嘅名：原版 1.18.2 嘅語言檔同遊戲用嘅名對唔上，所以顯示唔到；而家正常
- 生物動畫同「揮動武器」（鬼魂劍）嘅網絡訊息，原版喺網絡執行緒直接改遊戲：動畫偶然漏播，亦有機會令遊戲不穩定。而家排返入主執行緒先做
- 有穿透附魔嘅箭射中鬼魂（或者射中自己騎緊嘅馴服生物）：原版 Forge 會無限 loop，伺服器卡死；而家支箭會穿過去
- 騎乘同轉視角嘅按鍵只處理自己，唔會因為視線內有其他玩家而重複處理

照原版保留嘅問題：

- 龍眼發光層讀 `firedragon_Ground.tbl`，但檔名係細楷，所以會用原版嘅後備畫法（樣一樣）；開 client 時 log 會有 `in is null`
- `firedragon_swimming.tbl` 同 `firedragon_swim5.tbl` 原版都冇，log 會有警告
- Stymphalian 鳥射出嘅羽毛落地後唔會跌物品，因為原版只喺 client 做

## 後補修正：騎乘（2026-12-25）

- 騎龍（同其他騎得嘅飛行生物）：伺服器太慢、龍飛出有 tick 嘅區塊之後，玩家會卡喺龍上落唔到龍（原版同 Minecraft 自己嘅限制）；而家區塊會跟住玩家載入，隨時落得。

## 後補修正：limphium 畫（2026-12-25）

- 掛喺某啲方向嘅牆，或者闊／高兩格嘅畫，client 見到嘅位置或方向同 server 唔同（可以偏一格）。之前嘅測試只喺一面牆數數目，冇發現。而家同原版畫一樣，傳送掛牆嘅方塊同方向；測試改為四面牆逐幅對位。


## Build

```bash
./gradlew build
```

Gradle 要用 Java 25 或以上行（JAR 本身 Java 17 就行到）；JAR 喺 `build/libs`。

## 來源同授權

- 原版 [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire)：LGPL-3.0
- [Citadel](https://github.com/AlexModGuy/Citadel) 1.19.2 branch，commit `1494a739518cfbbac25e195f63494256038ffa08`：LGPL-3.0，package 改名放入 `citadel/`
- 部分測試來自 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 1.21.1 移植：LGPL-3.0
