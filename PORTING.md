# 關於呢個 fork / About this fork

- 原版 Original: [AlexModGuy/Ice_and_Fire](https://github.com/AlexModGuy/Ice_and_Fire) 2.1.13 (1.20.1, LGPL-3.0)，喺 `main` branch。
- 呢個 branch 以 [Vladeezyy/IceAndFire](https://github.com/Vladeezyy/IceAndFire) 嘅 `multiloader` branch (commit `37056351`, LGPL-3.0) 為基礎，
  支援 Minecraft 1.21.1 (NeoForge / Fabric)。1.21.1 移植工作嘅功勞屬於 Vladeezyy。
- 需要 [Rampart](https://github.com/Vladeezyy/rampart) 1.1.0+（取代 Citadel）。

## 狀態

2026-12-22 用 Rampart `98e7eae` build 同測試（Minecraft 1.21.1）：

- `./gradlew build`：NeoForge 同 Fabric 都成功。
- Server self-test：NeoForge 82/82，Fabric 81/81。
- NeoForge client scene（軟件渲染）：1 項 fail，「mod particles drawn」。之後嘅截圖見到粒子有畫出，判斷係測試截圖時機問題，未重跑證實。
- 未測試：Fabric client、聲音、真人長時間遊玩、多人連線、由 1.20.1 升級真實存檔。

Build 方法：先喺 Rampart 行 `./gradlew publishToMavenLocal`，再喺呢度行 `./gradlew build`。

## 同 1.20.1 原版對比

原版 registry class 入面嘅 item、block、entity、block entity、sound、container、recipe 名稱，同埋 `IafConfig` 嘅欄位，全部搵到。
Myrmex 系列齊全。欠缺嘅 tag 係 1.21 改名或者取消（例如 `tools/bows` → `tools/bow`）。

### 上游 port 刻意改咗嘅行為（唔係 100% 一樣）

- 鎖鏈 (chain) 唔可以再鎖玩家，亦唔可以鎖其他玩家嘅寵物。
- Gorgon head 同 cockatrice scepter 唔會影響其他玩家嘅寵物，並會遵守 PvP / 領地設定；gorgon head 會被第一個方塊擋住。
- 野生龍只會搵上下 32 格內嘅生物（玩家不受限）；飛行時間亦因 `isChained` 修正而改變。
- 得被鎖住或者已馴服嘅龍先會被 dragon forge 吸引。
- 龍息每 5 tick 先改變方塊；動物對恐懼生物嘅反應約慢至 1 秒；Myrmex 搵唔到食物後會暫停一陣。
- 其他 bug 修正見 [README](README.md) 同 [PORTLOG](PORTLOG.md)。
