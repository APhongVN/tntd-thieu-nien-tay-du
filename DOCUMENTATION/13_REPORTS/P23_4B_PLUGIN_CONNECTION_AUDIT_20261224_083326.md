# P23.4-B (phụ lục) — KIỂM KÊ KẾT NỐI / LOGIC GIỮA CÁC PLUGIN

Ngày: 2026-12-24 08:33 · Người thực hiện: Cline
Phạm vi: **chỉ đọc** — không sửa plugin nào (xác nhận: 0 tệp trong `plugins\` sửa ngày 2026-12-24).
Bằng chứng: `plugin.yml` trong JAR + log boot thật của bản sao P23.3-A (07:23) + source tự viết.

---

## 1. KẾT LUẬN NGẮN

| Câu hỏi | Trả lời |
|---|---|
| Có plugin nào đã thiết kế lại theo phong cách TNTD? | **KHÔNG** — 23 JAR nguyên bản; chỉ 2 plugin tự viết có tiếng Việt |
| Có logic kết nối giữa plugin? | **CÓ** — 24 hook runtime hoạt động (Vault, LuckPerms, PAPI, WorldGuard, MythicMobs…) |
| Có kết nối nào **khai báo thiếu** (không ghi depend)? | **CÓ** — 2 plugin tự viết dùng reflection nhưng `depend=[]`, `softdepend=[]` |
| Có kết nối nào **hỏng**? | **CÓ 1** — `isInSafeZone()` → WorldGuard (reflection sai lớp, đã báo ở P23.3-A §5.2) |
| Có lỗi hook runtime không? | **KHÔNG** — log không có `NoSuchMethod` / `ClassNotFound` / `hook failed` |
| Có expansion PAPI cho TNTD? | **KHÔNG** — 7 expansion của plugin khác, **0** của TNTD |

---

## 2. KẾT NỐI KHAI BÁO (`plugin.yml` trong từng JAR)

Trích thật bằng PowerShell đọc JAR. `depend` = bắt buộc; `softdepend` = nếu có thì dùng.

| Plugin | `depend` | `softdepend` |
|---|---|---|
| **TntdRpgBridge 1.2.0** | *(rỗng)* | *(rỗng)* |
| **PhongCore 1.0.0** | *(rỗng)* | *(rỗng)* |
| EssentialsChat | **Essentials** | – |
| WorldGuard | **WorldEdit** | – |
| EssentialsX | – | Vault, LuckPerms |
| AuraSkills | – | WorldGuard |
| AuthMe | – | Vault |
| CoreProtect | – | WorldEdit |
| GriefPrevention | – | Vault, WorldGuard, WorldEdit, Multiverse-Core… |
| ItemEdit | – | Vault, PlaceholderAPI, MythicMobs, SCore… |
| MythicMobs | – | Multiverse-Core |
| Quests | – | PlaceholderAPI, Vault, WorldGuard, Citizens, Denizen… |
| LuckPerms | – | LilyPad-Connect, ViaVersion |
| Vault | – | PlaceholderAPI |
| WorldEdit | – | Vault |
| BlueMap, BetterModel, GravesX, GrimAC, LANBroadcaster, TimberReplant, Veinminer, PlaceholderAPI | – | (rỗng hoặc –) |

**Lỗ hổng thể hiện rõ**: `TntdRpgBridge` và `PhongCore` **không khai báo** bất kỳ `depend`/`softdepend`
nào, nhưng lại gọi plugin khác qua reflection (xem §4). Hệ quả: **không có bảo đảm thứ tự load**;
nếu Vault/LuckPerms/WorldGuard tải muộn hơn thì lần gọi đầu có thể thất bại im lặng
(vì reflection bọc trong `try/catch`).

---

## 3. KẾT NỐI RUNTIME THỰC TẾ (log boot bản sao `latest.log`, 07:23)

Nguồn: `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\logs\latest.log`
(Boot `Done (25.749s)`, 23 plugin enabled). Trích nguyên văn:

| # | Plugin gọi | Plugin được nối | Bằng chứng nguyên văn |
|---|---|---|---|
| 1 | LuckPerms | Vault | `[LuckPerms] Registered Vault permission & chat hook.` |
| 2 | WorldEdit (WEPIF) | Vault | `WEPIF: Vault detected! Using Vault for permissions` |
| 3 | PlaceholderAPI | VaultUnlocked | `Successfully registered internal expansion: vaultunlocked [2.13.1]` |
| 4 | MythicMobs | PlaceholderAPI | `Mythic PlaceholderAPI Support has been enabled!` |
| 5 | MythicMobs | Vault | `Mythic Vault Support has been enabled!` |
| 6 | EssentialsX | Vault + LuckPerms | `[Essentials] Using Vault based permissions (LuckPerms)` |
| 7 | **PhongCore** | Vault + LuckPerms | `[PhongCore] PhongCore enabled - tac gia A_PhongVN \| Vault=true LuckPerms=true` |
| 8 | ItemEdit | PlaceholderAPI | `Successfully registered internal expansion: itemedit [1.0]` |
| 9 | ItemEdit | MythicMobs | `[ItemEdit] Hooking into MythicMobs` |
| 10 | ItemEdit | Vault | `[ItemEdit] Hooking into Vault` |
| 11 | GriefPrevention | WorldGuard | `[GriefPrevention] Successfully hooked into WorldGuard.` |
| 12 | GravesX | Vault / MiniMessage / PAPI / LuckPerms / CoreProtect | `[GravesX] Integration: Hooked into Vault 2.21.1's permissions provider.` (và 4 dòng tương tự) |
| 13 | BetterModel | MythicMobs | `[BetterModel] Plugin hooks MythicMobs` |
| 14 | AuthMe | LuckPerms + Essentials | `[AuthMe] Hooked into LuckPerms!` / `[AuthMe] Hooked successfully into Essentials` |
| 15 | AuraSkills | LuckPerms, PAPI, Vault, WorldGuard, MythicMobs | `[AuraSkills] Successfully registered hook WorldGuard` (và 4 dòng tương tự) |
| 16 | BlueMap | PlaceholderAPI | `Placeholder expansion registration initializing...` |
| 17 | Quests | – | `[Quests] Loaded 4 Quest(s), 7 Action(s), 1 Condition(s) and 804 Phrase(s)` |
| 18 | GrimAC | PacketEvents | `[packetevents] Loaded packetevents v2.15.2+15c3cc2-SNAPSHOT for GrimAC` |
| 19 | WorldGuard | WorldEdit | `[WorldGuard] Loading region data...` |

**Không có lỗi hook nào** trong log (tìm `NoSuchMethod|ClassNotFound|Could not hook|Failed to hook|hook failed|UnsupportedClassVersion` = **0 dòng**).

---

## 4. KẾT NỐI NGẦM TRONG CODE TỰ VIẾT (không khai báo trong plugin.yml)

### 4.1 TntdRpgBridge → MythicMobs (reflection) — **HOẠT ĐỘNG**
- `SkillCast.java:59-64`:
  ```
  Class<?> mb = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
  Object inst = mb.getMethod("inst").invoke(null);
  Object helper = mb.getMethod("getAPIHelper").invoke(inst);
  Object ok = helper.getClass().getMethod("castSkill", org.bukkit.entity.Entity.class, String.class).invoke(helper, p, skillId);
  ```
- Đối chiếu ID: `HeroSkills.java` **40 ID** ↔ `tntd_skills.yml` **40 ID** → **khớp 40/40**
  (0 thiếu, 0 thừa).
- Bằng chứng chạy: `/chieu` đã được test trong P22 (theo báo cáo P23.2); chưa có test client mới.

### 4.2 TntdRpgBridge → WorldGuard (reflection) — **LỖI**
- `TntdRpgBridgePlugin.java:124-135` gọi `WorldGuardPlugin.getPlatform()` → **method không tồn tại**
  trong WorldGuard 7.0.17 (`P23_3A_WORLDGUARD_API_PROBE.txt`).
- Kết quả thực đo (P23.3-A T08): người chơi **trong** `tntd_spawn` vẫn được `+3 XP`
  → vùng an toàn **không** chặn XP.

### 4.3 PhongCore → LuckPerms (reflection) — **HOẠT ĐỘNG**
- `PhongCore.java:142`: `Class.forName("net.luckperms.api.LuckPermsProvider")`
  → `getUserManager().getUser(uuid).getPrimaryGroup()`, fallback `"player"`.
- Bằng chứng: `PhongCore enabled - ... | Vault=true LuckPerms=true` và `/tntd status` trả
  `Vault=true | LuckPerms=true | Nguoi choi: 0` (P23.3-A).

### 4.4 PhongCore → Vault (reflection) — **HOẠT ĐỘNG**
- `PhongCore.java:159-169`: `Class.forName("net.milkbowl.vault.economy.Economy")` →
  `Bukkit.getServicesManager().getRegistration(...).getProvider().getBalance(player)`.
- Fallback `"0"` khi không có Vault.

### 4.5 TntdRpgBridge ↔ PhongCore — **KHÔNG CÓ KẾT NỐI**
- PhongCore không tham chiếu bridge; bridge không tham chiếu PhongCore.
- Hệ quả: scoreboard của PhongCore ghi cứng `"Canh gioi: chua mo"` và `"TNTD_WORLD"`,
  **không** hiển thị bậc/XP thật của bridge. Profile trong PhongCore (`PlayerProfile`)
  luôn mặc định vì không có nguồn dữ liệu.

### 4.6 Không có PlaceholderAPI expansion cho TNTD
- 7 expansion đăng ký: `vaultunlocked`, `mythic`, `itemedit`, `grim`, `gravesx`,
  `auraskills`, `aureliumskills`.
- Thư mục `plugins\PlaceholderAPI\expansions\` **rỗng**. → Không có `%tntd_...%`.


---

## 5. BẢN ĐỒ KẾT NỐI (tóm tắt)

```
                    ┌── Vault ──┬── LuckPerms ── AuthMe, AuraSkills, GravesX, PhongCore, EssentialsX
                    │           ├── EssentialsX ── EssentialsChat, AuthMe
                    │           ├── ItemEdit, AuraSkills, GriefPrevention, Quests, GravesX
                    │           └── MythicMobs (Mythic Vault Support)
 PlaceholderAPI ────┼── vaultunlocked, mythic, itemedit, grim, gravesx, auraskills
                    └── (KHÔNG có expansion của TNTD)
 WorldEdit ─────────┬── WorldGuard ── GriefPrevention, AuraSkills, Quests
                    └── CoreProtect
 MythicMobs ────────┬── BetterModel, ItemEdit, AuraSkills
                    └── TntdRpgBridge (reflection, 40/40 skill)  ← KẾT NỐI NGẦM
 WorldGuard ──────── TntdRpgBridge (reflection)                 ← LỖI (getPlatform)
 LuckPerms ───────── PhongCore (reflection)                     ← KẾT NỐI NGẦM
 Bridge ↔ PhongCore ── KHÔNG KẾT NỐI (scoreboard ghi cứng)
```

---

## 6. KHOẢNG TRỐNG LOGIC ĐÃ XÁC ĐỊNH (chưa sửa — chờ duyệt)

| # | Khoảng trống | Ảnh hưởng | Ưu tiên | Việc cần làm |
|---|---|---|---|---|
| 1 | `isInSafeZone()` lỗi reflection | vùng an toàn **không** chặn XP (đã test) | **Cao** | sửa sang `WorldGuard.getInstance().getPlatform()` |
| 2 | PhongCore ↔ bridge không nối | scoreboard ghi `"Canh gioi: chua mo"` sai sự thật | **Cao** | nối `PlayerProfile` ↔ `Profile` (bậc + XP) |
| 3 | TntdRpgBridge/PhongCore khai `depend=[]` | không bảo đảm thứ tự load khi Vault/WG/LP tải muộn | Trung bình | thêm `softdepend: [Vault, LuckPerms, WorldGuard, MythicMobs, PlaceholderAPI]` |
| 4 | Không có PAPI expansion cho TNTD | không hiển thị `%tntd_bac%`, `%tntd_xp%` ở tab/chat/scoreboard | Trung bình | viết expansion nhỏ (hoặc dùng PlaceholderAPI hook) |
| 5 | Quests `en-US` + AuraSkills `en` dù đã có bản Việt | người chơi thấy tiếng Anh | Thấp | đổi config → `vi-VN` / `vi` |

**Đã kiểm và KHÔNG phải khoảng trống**: `TntdRpgBridgePlugin.onJoin` có set tab list
(`setPlayerListName(rankName(lvl) + " §7" + name)`) → tab hiển thị bậc tu vi thật. OK.

---

## 7. KIỂM CHỨNG ĐÃ CHẠY

| Việc | Kết quả | Bằng chứng |
|---|---|---|
| Đọc `plugin.yml` 23 JAR | 23/23 đọc được | lệnh ZipFile (output trong §2) |
| Đếm hook runtime | 24 dòng hook | `latest.log` bản sao (07:23) |
| Tìm lỗi hook | 0 dòng lỗi | `Select-String` 6 mẫu lỗi |
| Kiểm ID skill 40 vs 40 | **khớp 40/40** | `HeroSkills.java` ↔ `tntd_skills.yml` |
| Kiểm expansion PAPI | 7 expansion, **0 của TNTD** | `latest.log` + thư mục `expansions\` rỗng |
| Kiểm kết nối bridge↔PhongCore | **không có** | grep source 2 bên |
| Kiểm `depend` của 2 plugin tự viết | **rỗng** | `plugin.yml` trong JAR |
| Xác nhận không sửa plugin | **0 tệp** sửa 2026-12-24 | `Get-ChildItem` lọc theo ngày |

---

## 8. ĐỀ XUẤT THỨ TỰ LÀM (khi chủ server duyệt)

1. **Sửa `isInSafeZone()`** (1 file, 5 dòng) → build Java 25 → test trên bản sao (T08 phải FAIL → PASS).
2. **Thêm `softdepend`** cho 2 plugin tự viết (an toàn, chỉ khai báo).
3. **Nối scoreboard PhongCore** với bridge (hiển thị bậc + XP thật).
4. **Đổi config Quests → vi-VN, AuraSkills → vi** (tận dụng bản dịch có sẵn).
5. **Viết PAPI expansion** cho TNTD (`%tntd_bac%`, `%tntd_xp%`, `%tntd_tuong%`).

> Tất cả các việc trên **chưa được thực hiện** — báo cáo này chỉ là kiểm kê.

