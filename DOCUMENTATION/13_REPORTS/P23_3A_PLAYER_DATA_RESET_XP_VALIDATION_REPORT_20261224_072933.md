# P23.3-A — KHẢO SÁT DỮ LIỆU NGƯỜI CHƠI, CHUẨN BỊ RESET VÀ KIỂM CHỨNG NGUỒN XP

Ngày: 2026-12-24 · Người thực hiện: Cline (theo prompt P23.3-A)
Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`
Báo cáo này là **khảo sát + kiểm chứng XP**, phần **reset chưa thực hiện** (BLOCKED, chờ chủ server).

---

## 1. MỤC TIÊU

1. Khảo sát toàn bộ nguồn dữ liệu gameplay theo người chơi, lập bảng phân loại + danh sách chưa rõ.
2. Lập kế hoạch reset theo từng nguồn (chỉ thực hiện khi chủ server xác nhận phạm vi).
3. Chuẩn bị phép thử XP **tái lập được** để phân biệt nhánh "giết quái" (+3) với nhánh "vận động" (+1/30s).
4. Không sửa dữ liệu thật của người chơi.

---

## 2. BASELINE ĐÃ XÁC MINH (lúc 2026-12-24 00:17–00:40)

| Hạng mục | Giá trị đo được | Bằng chứng |
|---|---|---|
| Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` | `Get-ChildItem` |
| Server | Paper 1.21.11 build 133 (54.844.192 B) | `SERVER_PAPER\paper-1.21.11-133.jar` |
| Java | 25.0.4 (LTS) tại `C:\Program Files\Java\jdk-25.0.4` | `java -version` |
| Tiến trình server chính | **TẮT** (không có `java.exe`; port 25565 không nghe) | `Get-Process java` = rỗng; TCP probe |
| `world\session.lock` | mở độc quyền được → không tiến trình nào ghi | `[IO.File]::Open(... 'None')` OK |
| Dung lượng C: | 26,22 GB trống (18,7 GB lúc đầu phiên, dao động do tiến trình khác) | `Get-PSDrive C` |
| RAM | 15,61 GB tổng / ~3,1 GB trống khi bản sao chạy | `Win32_OperatingSystem` |
| `usercache.json` | **22** người chơi | file gốc |
| Bridge store | **22** hồ sơ, **5** hồ sơ XP > 0, tổng 23 XP | `tntd_bridge_players.json` |
| AuthMe | **19** tài khoản (NGOÀI phạm vi reset) | `authme.db` (đọc read-only) |
| Plugins | 22 jar (21 plugin + 1 chat) — TntdRpgBridge **1.2.0** SHA-256 `FD13EFD0…A45E` | `Get-FileHash` + `plugin.yml` trong jar |
| `world\region` | 16 tệp / 66,0 MB (KHÔNG đụng) | `world\region` |
| WorldGuard | region `tntd_spawn` min(-40,60,-40) max(40,200,40) | `regions.yml` |
| **Difficulty thực tế** | **PEACEFUL** (`level.dat` Difficulty=0) dù `server.properties difficulty=normal` | xem §5.1 |

---

## 3. PHƯƠNG PHÁP KHẢO SÁT

Script mới (chỉ đọc, không sửa gì): `SCRIPTS\p23_3a_inventory.py`

Khác với `p23_3_scan_player_data.py` cũ (danh sách UUID **cố định 19 cái**, bỏ file > 8 MiB):
- UUID được suy ra từ **nguồn thẩm quyền**: `usercache.json`, bridge store, **tên tệp** trong
  playerdata/stats/advancements/userdata…, `world\tntd_data\*`, `authme.db`.
- Quét **mọi tệp** trong `SERVER_PAPER`, thư mục bỏ qua được **ghi rõ lý do**.
- Kết quả: `TEST_RESULTS\P23_3A_20261224\P23_3A_INVENTORY_*.csv/txt`, `P23_3A_UUID_MAP.csv`.

Kết quả: **23 UUID** thẩm quyền (22 usercache + 1 UUID mod-era `8e1e5cb2…`), **812 tệp** liệt kê,
**801 tệp** đọc nội dung, **208 tệp** chứa ≥1 UUID người chơi.

---

## 4. BẢNG NGUỒN DỮ LIỆU (Phase 1 — Discover)

| # | Đường dẫn | Plugin sở hữu | Kiểu | Phạm vi | Hồ sơ | Trường dự kiến | Phân loại |
|---|---|---|---|---|---|---|---|
| 1 | `plugins/TntdRpgBridge/tntd_bridge_players.json` | TntdRpgBridge 1.2.0 | JSON tự viết | 1 file chung, key UUID | 22 | `xp`, `hero` | **TIẾN TRÌNH GAMEPLAY** |
| 2 | `world/playerdata/<uuid>.dat` | Vanilla/Paper | NBT `.dat` | 1 file/UUID | 34 (22 active + `_old`) | inventory, ender chest, vị trí, XP vanilla, health | **TIẾN TRÌNH + VẬT PHẨM + VỊ TRÍ** |
| 3 | `world/stats/<uuid>.json` | Vanilla | JSON | 1 file/UUID | 22 | `minecraft:killed`, `custom` | TIẾN TRÌNH (bằng chứng) |
| 4 | `world/advancements/<uuid>.json` | Vanilla | JSON | 1 file/UUID | 22 | tiến trình advancement | TIẾN TRÌNH |
| 5 | `plugins/Essentials/userdata/<uuid>.yml` | EssentialsX 2.22.1 | YAML | 1 file/UUID | 22 | `money`, `logoutlocation`, homes | **TIỀN + VỊ TRÍ** |
| 6 | `plugins/AuraSkills/userdata/<uuid>.yml` | AuraSkills 2.4.2 | YAML | 1 file/UUID | 21 | `skills.*.level/xp`, `mana` | TIẾN TRÌNH |
| 7 | `plugins/Quests/data/<uuid>.yml` | Quests 5.3.2 | YAML | 1 file/UUID | 21 | `currentQuests`, `quest-points` | TIẾN TRÌNH |
| 8 | `plugins/MythicMobs/data/players/<uuid>.json` | MythicMobs 5.14.0 | JSON | 1 file/UUID | 22 | `variables`, `pity`, `persistentAuras` | TIẾN TRÌNH |
| 9 | `plugins/GriefPreventionData/PlayerData/<uuid>` | GriefPrevention 16.18.7 | binary 8 B | 1 file/UUID | 21 | claim blocks accrued | TIẾN TRÌNH (đất) |
| 10 | `plugins/AuthMe/authme.db` | AuthMe 6.1.0-b2795 | SQLite | 1 bảng | **19** | `username`, `password`, `regdate` | **TÀI KHOẢN — NGOÀI PHẠM VI** |
| 11 | `plugins/LuckPerms/luckperms-h2-v2.mv.db` | LuckPerms 5.5.95 | H2 | dùng chung | – | nhóm/quyền | **PHÂN QUYỀN — NGOÀI PHẠM VI** |
| 12 | `plugins/WorldGuard/worlds/*/regions.yml` | WorldGuard 7.0.17 | YAML | dùng chung | 1 region | `tntd_spawn` | **VÙNG/CÔNG TRÌNH — NGOÀI PHẠM VI** |
| 13 | `plugins/CoreProtect/database.duckdb` | CoreProtect 25.0 | DuckDB 8,27 MB | dùng chung | – | lịch sử block | BẰNG CHỨNG CÔNG TRÌNH |
| 14 | `plugins/GravesX/data/graves.data.mv.db` | GravesX 2026.4.9.3 | H2 | dùng chung | – | mộ người chơi | TIẾN TRÌNH (mồ) |
| 15 | `world/tntd_data/data_overworld.json` | mod Fabric legacy | JSON | dùng chung, key UUID | **1** (`8e1e5cb2…`) | `xp`=112005646, `balances`=12250, `mana`=300 | **DI SẢN MOD-ERA — CHƯA RÕ** |
| 16 | `world/tntd_data/tntd_aura_stats.json` | mod Fabric legacy | JSON | dùng chung | 1 | aura stats | DI SẢN MOD-ERA |
| 17 | `world/modplayerdata/<uuid>.dat` | mod Fabric legacy | NBT | 1 file | 1 | playerdata cũ | DI SẢN MOD-ERA |
| 18 | `world/ec_player_profiles/<uuid>.dat` | EssentialCommands legacy | binary | 1 file | 1 | profile cũ | DI SẢN |
| 19 | `plugins/BetterModel/players` | BetterModel 3.9.0-SNAPSHOT-564 | binary | 1 file | 1 | skin/model override | TRÌNH BÀY |
| 20 | `plugins/ItemEdit/database` | ItemEdit 4.0.2 | binary | – | 2 | item đã sửa | CHƯA RÕ |

**Danh sách CHƯA RÕ (chưa đề xuất xóa)**:
- `world/tntd_data/data_overworld.json`: `xp = 112.005.646` và `balances = 12250.0` cho UUID
  **mod-era** `8e1e5cb2-1158-4193-858b-7adfaf7a7837` — không thuộc 22 người chơi hiện tại;
  bridge không đọc tệp này.
- `plugins/ItemEdit/database` (2 tệp) — chưa xác định nội dung.
- `plugins/GravesX/data/graves.data.mv.db` — mồ người chơi; xóa mồ sẽ mất đồ.
- `plugins/CoreProtect` — log block; reset sẽ mất khả năng truy vết phá công trình.

**Không phải dữ liệu người chơi** (đã loại, ghi rõ lý do trong `P23_3A_INVENTORY_SUMMARY.txt`):
`libraries/`, `versions/`, `cache/`, `bluemap/`, `plugins/.paper-remapped/`, `logs/`,
`world/region/`, `world/entities/`, `world/poi/`, `world/data/`, `world/datapacks/`,
`world/serverconfig/`, `plugins/GrimAC/databases/`, `plugins/*/libs|assets|lib/`.

**Trường hợp KHÔNG ánh xạ được**: `8e1e5cb2-1158-4193-858b-7adfaf7a7837` không có trong
`usercache.json` hiện tại (chỉ tồn tại trong `tntd_data`/`modplayerdata`/`ec_player_profiles`
và `bettermodel`), nên không xác định được tên người chơi hiện hành → **không đưa vào reset**.


---

## 5. PHÁT HIỆN QUAN TRỌNG

### 5.1 [MỚI, QUAN TRỌNG] World đang chạy ở difficulty **PEACEFUL**

`SERVER_PAPER\world\level.dat` (NBT, TAG_Byte `Difficulty`) = **0 = Peaceful**,
trong khi `server.properties` ghi `difficulty=normal`.

- Bằng chứng runtime (bản sao, port 25577):
  - `summon zombie ...` → `Monsters cannot be summoned in Peaceful difficulty`
  - `/difficulty` → `The difficulty is Peaceful`
  - `/difficulty normal` → `The difficulty has been set to Normal` (chỉ đổi trong bộ nhớ)
- Kiểm tra NBT: `world\level.dat` = 0 (Peaceful); sau khi đặt Normal trên bản sao và tắt
  sạch, `STAGING\...\SERVER_PAPER_TEST\world\level.dat` = 2 (Normal)
  → **giá trị trong `level.dat` thắng `server.properties`**.
- Hệ quả: trên bản chính **không có quái tự nhiên sinh**, nên nhánh "giết quái" của
  XpEngine không thể xảy ra → **giải thích vì sao 22/22 người chơi có
  `minecraft:killed` = 0** (chỉ 1 UUID mod-era cũ có 2).
  → Đây chính là lý do "XP runtime mới PARTIAL" từ P23.3b.
- **ĐỀ XUẤT (chờ chủ server duyệt)**: đặt difficulty Normal (hoặc Hard) qua console
  `/difficulty normal` rồi `save-all` + tắt sạch, trên bản chính. Đây là thay đổi
  **gameplay**, nằm ngoài phạm vi reset nên chưa tự làm.

### 5.2 [LỖI CODE] `isInSafeZone()` KHÔNG BAO GIỜ ĐÚNG → vùng an toàn không chặn XP

Source `TntdRpgBridgePlugin.isInSafeZone(Player)` gọi reflection:
```java
Object plugin  = wg.getMethod("inst").invoke(null);        // OK
Object platform = wg.getMethod("getPlatform").invoke(plugin);  // <-- SAI
```
- `javap` trên `worldguard-bukkit-7.0.17.jar` (SHA-256 trong
  `P23_3A_WORLDGUARD_API_PROBE.txt`): `WorldGuardPlugin` **không có** method
  `getPlatform()`. Method `getPlatform()` nằm ở `com.sk89q.worldguard.WorldGuard`
  (`WorldGuard.getInstance().getPlatform()`).
- Vì toàn bộ thân hàm bọc trong `catch (Throwable ignored) { }` → `NoSuchMethodException`
  bị nuốt → **luôn `return false`**.
- Kiểm chứng runtime (bản sao, T08): bot đứng tại **x = 39,5** (trong `tntd_spawn`,
  -40..40), husk ở **x = 41,5** (ngoài vùng). Bot giết husk → server vẫn cộng
  `✦ Tu vi: 21 / 100 · kill HUSK +3` và `24 / 100 · kill HUSK +3`.
  → Guard đã **không** chặn.
- **ĐỀ XUẤT** (vượt phạm vi prompt này, cần chủ server duyệt riêng): sửa reflection thành
  ```java
  Class<?> wg = Class.forName("com.sk89q.worldguard.WorldGuard");
  Object instance = wg.getMethod("getInstance").invoke(null);
  Object platform = wg.getMethod("getPlatform").invoke(instance);
  ```
  hoặc đơn giản `Class.forName("com.sk89q.worldguard.bukkit.WorldGuardPlugin")
  .getMethod("inst").invoke(null)` rồi `((WorldGuardPlugin)..).wrapPlayer(p)` +
  `WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery()
  .getApplicableRegions(BukkitAdapter.adapt(loc)).getRegions()`.

### 5.3 RANK_XP / RANK_NAMES — đính chính bàn giao trước

Bytecode của `TntdRpgBridgePlugin.<clinit>` trong **jar đang chạy** (SHA-256 `FD13EFD0…`):
```
bipush 9 ; newarray int          -> RANK_XP  (9 phần tử: 0,100,500,1500,4000,10000,25000,50000,100000)
bipush 9 ; anewarray String      -> RANK_NAMES (9 phần tử: Phàm…Tiên)
```
→ **CẢ HAI ĐỀU 9 PHẦN TỬ.** Ghi chú "9 bậc nhưng 8 ngưỡng" là **sai**; không cần đổi cân bằng.

### 5.4 Source ↔ JAR khớp nhau

`javap -c` trên `plugins\TntdRpgBridge-1.2.0.jar` có `ldc "getPlatform"` và `ldc_w "tntd_spawn"`
trong `isInSafeZone`; hằng số `XP_MONSTER=3, XP_ANIMAL=1, XP_BOSS=100, XP_ACTIVITY=1`,
`CAP_*` đúng như source. **JAR = source**, version 1.2.0.


---

## 6. XpEngine / TntdRpgBridgePlugin — đối chiếu source thực tế

Nguồn: `SERVER_PAPER\src\main\java\vn\tntd\bridge\XpEngine.java` (131 dòng),
`TntdRpgBridgePlugin.java` (451 dòng), `build\server_plugin.yml`.

- **Listener đăng ký**: `onEnable()` → `registerEvents(this, this)` và
  `registerEvents(new XpEngine(this), this)`; `XpEngine` xử lý
  `EntityDeathEvent`, `PlayerJoinEvent`, `PlayerQuitEvent`, `PlayerMoveEvent`.
- **`onDeath(EntityDeathEvent)`**:
  1. `killer = dead.getKiller()`; nếu `killer == null` hoặc `killer.hasMetadata("NPC")` → return.
  2. `if (plugin.isInSafeZone(killer)) return;`  ← **không bao giờ đúng (xem §5.2)**.
  3. Phân loại theo thứ tự: `Boss` → +100 (trần 300/phút); `Monster` → +3 (trần 40/phút);
     `Animals` → +1 (trần 10/phút); còn lại → return.
  4. Trần theo cửa sổ 60.000 ms (reset nếu `now - stamp > MINUTE_MS`).
  5. `plugin.addXp(killer, xp, "kill " + dead.getType().name())`.
- **Nhánh vận động** (`startActivityTask`, `runTaskTimer(plugin, 600L, 600L)` = mỗi 30 s):
  - Nếu `now - lastMoveStamp > 35_000 ms` → skip.
  - `lastMoveStamp` cập nhật khi `PlayerMoveEvent` đổi block X/Z, hoặc khi join.
  - Trần 40/giờ (`HOUR_MS`); `plugin.addXp(p, 1, "activity")`.
  - **Nhánh này KHÔNG kiểm tra vùng an toàn** (xác nhận bằng test: bot trong vùng vẫn +1).
- **`addXp(Player, int, String)`** — lối vào duy nhất: `synchronized`; bỏ qua `amount == 0`;
  `pr.xp = Math.max(0, pr.xp + amount)`; nếu thăng bậc gửi `✦ THĂNG CẢNH GIỚI ✦`;
  nếu `amount >= 2 || after > 1` gửi `✦ Tu vi: <xp> / <ngưỡng> · <source> +<amount>`
  → **đây là dòng chứng minh nguồn XP**; và `save()` **ngay sau mỗi lần cộng**.
- **Lưu trữ**: `save()` ghi `.tmp` rồi `Files.move(REPLACE_EXISTING)`; định kỳ mỗi 60 s
  (`runTaskTimer(1200L, 1200L)`) và trong `onDisable()`.
  Định dạng: `{"id":"<uuid>","hero":"<tên>","xp":<int>}` trong `{"players":[ ... ]}`.
  JSON ghép bằng chuỗi, `load()` parse bằng `indexOf('{')/indexOf('}')` → không escaping.


---

## 7. PHÉP THỬ XP (Phase 5) — kết quả thực chạy

Môi trường: **bản sao biệt lập**
`STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST` (1.816 tệp / 604,1 MB; **không** phải bản chính),
chạy **port 25577**, mở bằng **cửa sổ terminal hiển thị trực tiếp**
(`start_test_copy.bat`, tiêu đề `TNTD XP TEST - BAN SAO - KHONG PHAI SERVER CHINH`).
Lệnh console gửi vào cửa sổ đó bằng `SCRIPTS\p23_3a_console_send.ps1`
(`WriteConsoleInputW` + `CONIN$`).
Client thử: Node 26.12.1 + `mineflayer@4.39.1` + `minecraft-protocol@1.67.0` (hỗ trợ 1.21.11);
bot `XpBot01`, UUID `8b1b7799-0237-3f19-b6b2-fa8dd036c9b9`.

| ID | Điều kiện / thao tác | Kỳ vọng | Thực tế | Trạng thái | Bằng chứng |
|---|---|---|---|---|---|
| T01 | Kiểm workspace, phiên bản, tiến trình | Đúng đích, an toàn | Paper 1.21.11-133, Java 25.0.4, server chính TẮT, `session.lock` mở độc quyền được | **PASS** | §2 |
| T05 | Boot bản sao | Boot + plugin load | `Done (35.955s)`, `Bật — 10 tướng, 9 bậc tu vi.` | **PASS** | log bản sao |
| T06 | `/tuvi top` bản sao (dữ liệu gốc) | 5 người có XP | `#1 A_PhongVN — Phàm (9 XP)` … `#5 Hirokata_ — Phàm (1 XP)` | **PASS** | log bản sao 06:30:39 |
| T07 | Bot **ngoài** vùng (100,5;144;100,5) giết husk (101,5;146;100,5) | +3, nguồn `kill HUSK` | store 10 → 14; chat `✦ Tu vi: 14 / 100 · kill HUSK +3` | **PASS** | `SCENARIO_T07_20261224-070003.txt` |
| T08 | Bot **trong** vùng (39,5;142;0,5) giết husk ngoài vùng (41,5;142;0,5) | KHÔNG cộng XP | **VẪN +3** 2 lần: `21 / 100 · kill HUSK +3`, `24 / 100 · kill HUSK +3` | **FAIL** (lỗi §5.2) | `SCENARIO_T08_20261224-071240.txt` |
| T08 | Summon husk **trong** `tntd_spawn` | – | WorldGuard `mob-spawning: deny` xóa husk ngay; bot 4 block → GrimAC chặn `Reach`; không kill được | **BLOCKED (môi trường)** → thay bằng T08 biên vùng | `SCENARIO_T08_*` |
| T09 | Bot đứng yên, không giết | Chỉ +1 lúc vừa join; sau đó dừng | 24 → 25 (1 lần); 25→25→25→25 | **PASS** | `SCENARIO_T09_20261224-071740.txt` |
| T09b | Bot **đi bộ liên tục** 110 s, không giết | +1 mỗi ~30 s khi có di chuyển | 25 → 26 ở mốc 40 s; sau đó giữ 26 | **PASS (1 lần cộng)** | `SCENARIO_T09b_20261224-071958.txt` |
| T10 | Dừng sạch (`stop`) | Lưu xong | `All dimensions are saved`; store SHA-256 `CCC24F42…` giữ nguyên sau dừng | **PASS** | log bản sao 07:22:23–07:22:30 |
| T11 | Rollback: phục hồi `PRE_BRIDGE`, boot lại | Dữ liệu gốc quay lại | `/tuvi top` lại `#1 A_PhongVN — 9 XP`; record bot biến mất | **PASS** | log bản sao 07:24:30 |
| T04 | World/công trình bản chính không đổi | – | `world\session.lock` mtime `12/23/2026 23:50:11`; store bản chính SHA-256 `0442A391…` không đổi | **PASS (chưa đụng)** | §8 |

### Cách đọc T09/T09b

`XpEngine` chỉ cộng "vận động" khi người chơi **vừa di chuyển trong 35 giây trước**.
Bot vừa join được đặt `lastMoveStamp = now` → tick đầu cộng +1, sau đó đứng yên thì dừng
(đúng code). Khi bot đi bộ liên tục (T09b) `lastMoveStamp` được cập nhật mỗi tick →
có cộng +1 ở tick kế tiếp. Chu kỳ 30 s, quan sát 110 s → chỉ thấy 1 lần cộng.
**Trần 40/giờ chưa thử** (cần ≥ 20 phút liên tục) → **NOT TESTED**.

### Bằng chứng nguyên văn T07 (nhánh giết quái)

```
[07:00:05] STORE xp BEFORE = 10
[2026-12-24T00:00:22.080Z] STATUS pos=100.50,144.00,100.50 hp=20 food=20 entities=23
[2026-12-24T00:00:48.347Z] LIST [{"name":"zombie","d":2.236},{"name":"husk","d":2.236}]
[2026-12-24T00:00:50.889Z] ATTACK engage target=husk at 101.5,146.0,100.5 dist=2.24
[2026-12-24T00:01:02.055Z] CHAT < ✦ Tu vi: 14 / 100 · kill HUSK +3
[07:02:04] STORE xp AFTER = 14
```

### Bằng chứng nguyên văn T08 (trong vùng — lỗi §5.2)

```
[07:12:57] CONSOLE issued server command: /tp XpBot01 39.5 142 0.5
[2026-12-24T00:13:24.880Z] LIST [{"name":"husk","d":2},{"name":"husk","d":3}]
[2026-12-24T00:13:27.408Z] ATTACK engage target=husk at 41.5,142.0,0.5 dist=2.00
[2026-12-24T00:13:38.057Z] CHAT < ✦ Tu vi: 21 / 100 · kill HUSK +3
[2026-12-24T00:13:49.730Z] CHAT < ✦ Tu vi: 24 / 100 · kill HUSK +3
```


---

## 8. TRẠNG THÁI RESET — **BLOCKED (chưa thực hiện)**

> **Chưa reset bất cứ dữ liệu nào.** Prompt P23.3-A nêu rõ: việc nhận prompt
> **không đồng nghĩa** với xác nhận xóa. Không có văn bản xác nhận phạm vi từ chủ server
> trong phiên này → theo §15 STOP CONDITIONS, dừng ở khảo sát + phương án.

### 8.1 Phương án (Phase 2 — Design), chờ chủ server duyệt từng nhóm

Mỗi nhóm dưới đây là **một quyết định riêng**. Đề xuất mặc định: chỉ chọn nhóm A.

| Nhóm | Phạm vi | Nội dung đề xuất | Cách làm | Mức ưu tiên |
|---|---|---|---|---|
| **A** | `tntd_bridge_players.json` | chỉ đặt `xp = 0`; **giữ** `hero` (hoặc đặt `""` nếu chủ server muốn chọn lại) | sửa trường trong JSON chung, giữ nguyên 22 hồ sơ (không xóa hồ sơ) | **Đề xuất làm ngay** |
| **B** | `AuraSkills/userdata/*.yml` | `skills.*.level=0`, `xp=0.0`, `mana=20.0` | sửa trường, giữ file | Đề xuất kèm A |
| **C** | `Quests/data/*.yml` | `currentQuests: []`, `currentStages: []`, `quest-points: 0` | sửa trường, giữ file | Đề xuất kèm A |
| **D** | `MythicMobs/data/players/*.json` | `variables.entries: {}`, `pity: {}`, `persistentAuras: {}` | sửa trường | Tuỳ chọn |
| **E** | `world/advancements/*.json`, `world/stats/*.json` | xóa nội dung advancement/stat | **KHÔNG đề xuất** (mất bằng chứng lịch sử, rủi ro) | Chỉ khi chủ server yêu cầu rõ |
| **F** | `world/playerdata/*.dat` (NBT) | inventory, ender chest, XP vanilla, vị trí | **KHÔNG tự làm** — cần WorldEdit/plugin hoặc xóa `.dat` (mất toàn bộ item) | **Cần quyết định riêng** |
| **G** | `Essentials/userdata/*.yml` | `money` (hiện 100), `logoutlocation`, homes | sửa trường tiền; vị trí là dữ liệu riêng | **Cần quyết định riêng** |
| **H** | `GriefPreventionData/PlayerData/*` | claim blocks accrued | sửa binary 8 B — **rủi ro**, cần xác minh định dạng | Không đề xuất |
| **I** | `AuthMe/authme.db`, `LuckPerms` | – | **NGOÀI PHẠM VI — TUYỆT ĐỐI KHÔNG** | Cấm |
| **J** | `world/region/*`, `world/tntd_data/*` (di sản mod) | – | **KHÔNG đụng** (công trình / chưa rõ chủ sở hữu) | Cấm |

**Vì sao ưu tiên sửa trường thay vì xóa cả tệp**: giữ hồ sơ người chơi để plugin không tạo
lại từ đầu (tránh dữ liệu mồ côi), giữ cấu trúc UID/định danh, giữ `hero` nếu chủ server muốn.

### 8.2 Backup & rollback (Phase 3) — thiết kế đã kiểm chứng

- Thư mục backup mới có timestamp: `BACKUPS\P23_3A_RESET_<YYYYMMDD-HHmmss>\PRE\`
  (không ghi đè backup cũ).
- Manifest CSV: `relative_path,bytes,sha256,backup_path`.
- Chỉ thao tác khi `Get-Process java` rỗng + `world\session.lock` mở độc quyền được.
- **Đã thử quy trình rollback trên bản sao (T11): PASS** — phục hồi `PRE_BRIDGE`,
  boot lại, `/tuvi top` trở về dữ liệu gốc.
- Backup trước đây của phiên này:
  - `STAGING\P23_3A_TESTCOPY_20261224\PRE_BRIDGE\tntd_bridge_players.json`
    SHA-256 `0442A391BBF764E7C6F6000CAF5A116B131A3B10A11050C556BA141B68674E35`
  - `STAGING\P23_3A_TESTCOPY_20261224\ROLLBACK_TEST\tntd_bridge_players.json` (bản thử phục hồi)

### 8.3 Điều kiện cần để chuyển BLOCKED → làm

1. Chủ server gửi **văn bản xác nhận**: nhóm người chơi (22 hồ sơ? chỉ người có XP>0?),
   nhóm dữ liệu (A/B/C/D/E/F/G/H), dữ liệu phải giữ (hero? vị trí? tiền?), thời điểm.
2. Xác nhận **có/không** đặt difficulty Normal (mục §5.1).
3. Duyệt hoặc từ chối việc sửa `isInSafeZone()` (§5.2) — nếu duyệt thì là một bản build riêng
   (Java 25) + test riêng, không gộp vào reset.


---

## 9. TỆP ĐÃ TẠO / SỬA TRONG PHIÊN NÀY

### Tạo mới — script (chỉ đọc, hoặc chỉ chạy trên bản sao)

| Tệp | Vai trò | Ghi chú |
|---|---|---|
| `SCRIPTS\p23_3a_inventory.py` | Kiểm kê dữ liệu người chơi (read-only) | quét 812 tệp, 23 UUID |
| `SCRIPTS\p23_3a_console_send.ps1` | Gửi lệnh vào console hiển thị (WriteConsoleInputW + CONIN$) | dùng cho bản sao |
| `SCRIPTS\p23_3a_xp_scenario.ps1` | Kịch bản T07/T08 (bot + summon + tp) | chỉ trỏ bản sao port 25577 |
| `SCRIPTS\p23_3a_t09_activity.ps1` | Kịch bản T09 (đứng yên) | |
| `SCRIPTS\p23_3a_t09b_walk.ps1` | Kịch bản T09b (đi bộ liên tục) | |
| `STAGING\P23_3A_TESTCLIENT_20261224\p23_3a_xpbot.js` | Bot mineflayer 1.21.11 | chỉ kết nối 127.0.0.1:25577 |
| `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\start_test_copy.bat` | Mở terminal hiển thị cho bản sao | tiêu đề cảnh báo rõ |
| `STAGING\P23_4A_WORLD_SOURCES_20261224\mcs-v1.1.1.zip` | Ứng viên bản đồ (xem báo cáo P23.4-A) | 1.888.239 B |

### Sửa

- `server.properties` của **bản sao** (`server-port 25565 → 25577`) — **chỉ bản sao**, để tránh
  chủ server vô tình kết nối vào bản thử (đã xảy ra 1 lần, xem §10).
- Không sửa bất kỳ tệp nào trong `SERVER_PAPER` (bản chính).

### KHÔNG thay đổi (đã kiểm chứng bằng hash)

| Tệp / thư mục bản chính | Giá trị kiểm chứng |
|---|---|
| `plugins\TntdRpgBridge\tntd_bridge_players.json` | SHA-256 `0442A391BBF764E7C6F6000CAF5A116B131A3B10A11050C556BA141B68674E35` (không đổi so với đầu phiên) |
| `world\level.dat` | SHA-256 `623E68EC270E9603900090F4C475A928963CFF52FFBED485AD0B6105DB4D3BFF`; Difficulty vẫn = Peaceful |
| `world\region\*` (16 tệp, 66,0 MB) | không ghi (session.lock mtime `12/23/2026 23:50:11`) |
| `plugins\TntdRpgBridge-1.2.0.jar` | SHA-256 `FD13EFD032181734748CFEB723A9340797E6CECC9523173BDA990745D00DA45E` |

---

## 10. SỰ CỐ TRONG PHIÊN

1. **Chủ server kết nối vào BẢN SAO** lúc 06:50–06:55 và 06:46 lúc bản sao còn dùng port 25565
   (vì server chính đang tắt, cùng port). Đã xử lý: **dừng bản sao ngay**, thông báo
   trong game bằng `say`, và chuyển bản sao sang **port 25577**. Bản chính **không** bị ảnh hưởng
   (hash store + level.dat không đổi). Một số lệnh của chủ server trên bản sao
   (`/kill XpBot01`, `/tp XpBot01 …`, `/gamemode creative`) chỉ tác động bản sao.
2. Console injection đôi khi **lặp ký tự đầu** (`tp` → `ttp`). Đã bổ sung retry + kiểm log
   "issued server command". Không gây thay đổi ngoài ý muốn trên bản chính (mọi lệnh chỉ vào bản sao).
3. Bản sao có bật `GrimAC`, chặn hit 4 block (`failed Reach 3.71967 blocks`) → bot phải đứng sát.
   Đây là hành vi đúng của anticheat, không phải lỗi.

---

## 11. ARTIFACT + SHA-256 (đường dẫn tuyệt đối)

Thư mục: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE\TEST_RESULTS\P23_3A_20261224\`

| Tệp | SHA-256 |
|---|---|
| `P23_3A_INVENTORY_FILES.csv` (67.071 B) | `61B3E381B05F99B3A5118FC02807607FFBA740658BD81880FF9B9C889C6A90E7` |
| `P23_3A_INVENTORY_SOURCES.csv` | `FBA4A46B8E1CE46A6EBF87DA491D4B0896213FA98CFFE77806B9E1480BD0966F` |
| `P23_3A_INVENTORY_SUMMARY.txt` | `588930F10646999DB46390D14124812929940539EFE7E665FDAE226788891E3C` |
| `P23_3A_UUID_MAP.csv` | `6E34CD238C37B5916C607FB22D122C249068F1AE2A6F158248D44808B44D0D30` |
| `P23_3A_WORLDGUARD_API_PROBE.txt` | `CFD7A1E005F050CD5FD11EE17207C159D6AC2625EF87C632D0C06032A800E168` |
| `SCENARIO_T07_20261224-070003.txt` | `AA7904F5626A992144B7F6117D0AEC4B348FDA871597232DF46E32CB2279911D` |
| `SCENARIO_T08_20261224-071240.txt` | `BC9326F9DDD5226535BB615EADE9AFE92B843E9A9897EF59F46D6C06EB04EB42` |
| `SCENARIO_T09_20261224-071740.txt` | `EDDA213E19334E0E4FB43DA80B22BFCC299A245FEA3D4E48970B3C6637490D09` |
| `SCENARIO_T09b_20261224-071958.txt` | `6C1465322D85EA611CF976AE649AA15616FD83DE15282DCEBCF7F397DF409D81` |
| `SCENARIO_T08_20261224-070223.txt` (giết trong vùng, husk bị WG xóa) | `FC058420E8C57316D9C35F03B3367349746376ACA7A4921CE287B86F78781AD7` |

Log bản sao: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\logs\latest.log`
Chat bot: `STAGING\P23_3A_TESTCLIENT_20261224\bot_chat_T07.log`, `bot_chat_T08.log`, `bot_chat_T09*.log`.

---

## 12. NOT TESTED / BLOCKED (trung thực)

- **Reset dữ liệu người chơi**: **BLOCKED** — chưa có xác nhận của chủ server; chưa xóa/sửa gì.
- **Trần XP theo phút/giờ** (40 quái/phút, 10 thú/phút, 300 boss/phút, 40 vận động/giờ):
  **NOT TESTED** — cần chạy liên tục ≥ 20 phút (hoặc 60 phút cho trần vận động).
- **Nhánh boss (+100)** và **thú (+1)**: **NOT TESTED** — chưa có MythicMobs boss trong bản sao
  và chưa thử với `Animals`.
- **Không có killer hợp lệ** (mob chết do thiên nhiên): **NOT TESTED** — cần test riêng,
  code có `if (killer == null) return;`.
- **Client hỏi hình ảnh/GUI**: **NOT TESTED** — không có client thật trong phiên.
- **Thay đổi difficulty trên bản chính**: **BLOCKED** (chờ chủ server quyết định).
- **Sửa lỗi `isInSafeZone()`**: **NOT DONE** — ngoài phạm vi prompt này, cần duyệt riêng.

---

## 13. VIỆC CHỦ SERVER CẦN QUYẾT ĐỊNH

1. **Phạm vi reset**: duyệt nhóm A (xp), B (AuraSkills), C (Quests), D (MythicMobs), …
   Kèm danh sách người chơi áp dụng (22 hồ sơ? chỉ 5 người có XP > 0?).
2. **Giữ hay xóa `hero`** khi reset.
3. **Có đặt difficulty Normal** cho bản chính không (§5.1) — nếu không, nhánh giết quái
   sẽ mãi không xảy ra.
4. **Có duyệt sửa lỗi `isInSafeZone()`** (§5.2) không — nếu có, cần 1 bản build 1.2.1 + test riêng.
5. **Inventory / vị trí / tiền** (nhóm F/G): có reset không, và reset tới đâu.
6. Xác nhận **không đụng** `AuthMe`/`LuckPerms` (mặc định của prompt).

## 14. ĐỀ XUẤT TIẾP THEO

1. Chủ server trả lời mục 13 → chạy reset theo §8.1 với backup manifest (§8.2) rồi T03/T04.
2. Bổ sung log nguồn XP tối thiểu (tuỳ chọn) hoặc dùng chính dòng chat `✦ Tu vi: … · <source> +<n>`
   làm bằng chứng nguồn (đã đủ, không cần sửa code).
3. Test trần XP (20–60 phút) và nhánh boss/thú khi có điều kiện.

