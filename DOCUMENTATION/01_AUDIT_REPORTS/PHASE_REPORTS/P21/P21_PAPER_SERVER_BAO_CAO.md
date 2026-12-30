# TNTD — P21: BƯỚC ĐỘT PHÁ SANG PAPER SERVER (1.21.11)

Ngày 2026-12-23 · Dự án: `TNTD_WORKSPACE\SERVER_PAPER` · Paper 1.21.11 build 133
**Trạng thái: CHẠY ĐƯỢC — `Done (31.965s)` · 22 plugin enabled · 0 lỗi · LAN broadcast OK**

## 0b. BỔ SUNG SAU LẦN CHẠY TIẾP (P21b)
- **BetterModel 3.9.0-SNAPSHOT-564** (Hangar `toxicity188/BetterModel`, SHA-256
  `1db5ba4eef4128dff4a9a33ca52d261e59b59eceb4b646199445a5189b9f7c93`, 3.27 MB) — **ĐÃ ENABLE**.
  Engine model 3D hiện đại cho Paper (ItemDisplay — **KHÔNG dùng BlockDisplay**), hỗ trợ 1.21.11.
  Có sẵn 2 model mẫu: `plugins/BetterModel/models/blue_wizard.bbmodel`, `demon_knight.bbmodel`.
  Tự sinh resource pack để client thấy model.
- **MythicMobs skill VFX** (`plugins/MythicMobs/skills/tntd_skills.yml`): `TNTD_Cast`, `TNTD_Impact`,
  `TNTD_Fan` — particle + sound (không BlockDisplay), load sạch 0 warning/error.
- Server chạy lần 5: `Done (31.965s)`, 22 plugin enabled, **0 ERROR**, tất cả plugin mới đều load.
- Còn lại (chưa): map 10 tướng × 4 chiêu cụ thể vào MythicMobs; tạo model BetterModel cho từng tướng
  (cần .bbmodel + animation); ItemsAdder/Nexo (tự host pack) nếu muốn texture custom; map ngoài.

---

## 0. TÓM TẮT CHO CHỦ DỰ ÁN

- Paper **1.21.11 build 133** (54.8 MB, SHA-256 `2B1E11C0…8DB1`), Java 25 có sẵn.
- **20 plugin** cài xong, **cả 20 đều ENABLE thành công** (không 1 dòng ERROR nào lúc boot).
- Map: copy world dự án (`TNTD_WORLD_V2_STAGING_PREBAKE_P3`, 68.9 MB — hub + 5 realm đã bake).
- **LAN broadcast BẬT** (LanBroadcaster 2.4.0): log `Broadcasting server with port 25565 over LAN`.
- **Tự viết 1 plugin** `TntdRpgBridge 1.0.0` chuyển hệ TƯỚNG + TU VI của mod sang Paper.
- Chạy: nháy đúp `start.bat` trong `SERVER_PAPER` (hoặc `java -Xms2G -Xmx4G -jar paper-1.21.11-133.jar nogui`).

## 1. CẤU TRÚC DỰ ÁN

```
TNTD_WORKSPACE\SERVER_PAPER\
  paper-1.21.11-133.jar      ← server
  start.bat                  ← chạy nhanh
  server.properties          ← online-mode=false (LAN + AuthMe), port 25565, 50 slot
  eula.txt                   ← eula=true
  world\                     ← MAP (hub + realms đã bake, 68.9 MB)
  plugins\                   ← 20 plugin (82.9 MB) + config đã sinh lần chạy đầu
  src\main\java\vn\tntd\bridge\TntdRpgBridgePlugin.java   ← plugin tự viết
  build\                     ← classes + jar staging
  logs\ · libraries\ · cache\ · versions\
```

## 2. BẢNG TICK PLUGIN — CÓ NÊN THÊM KHÔNG, VÌ SAO

> Ký hiệu: ✅ = đã cài + đã verify enable · ⏳ = nên thêm (đề xuất) · ❌ = không nên (lý do)

### 2.1 Đã cài (20 plugin + 1 tự viết) — tất cả đã verify `Enabling ...` + không ERROR

| # | Plugin (version) | Vai trò | Tick | Vì sao |
|---|---|---|---|---|
| 1 | **GrimAC 2.3.75** | Anti-cheat | ✅ | Anti-cheat tốt nhất hiện nay (PacketEvents-based, 900k+ dl); bắt reach/killaura/fly/speed — thay thế các anti-cheat mod rời. |
| 2 | **LuckPerms 5.5.95** | Phân quyền | ✅ | Chuẩn de-facto; cần cho mọi plugin khác + phân nhóm admin/player. |
| 3 | **Vault 2.21.1** | Cầu nối kinh tế/quyền | ✅ | Bắt buộc để EssentialsX nói chuyện với plugin kinh tế. |
| 4 | **EssentialsX 2.22.1** | Lệnh cơ bản (home, warp, tpa, kit, pay…) | ✅ | Thay gần hết lệnh của mod; chuẩn 1M+ dl. |
| 5 | **EssentialsXChat 2.22.1** | Chat format | ✅ | Format chat `[bậc] [tướng] tên: …`. |
| 6 | **WorldEdit 7.4.7** | Sửa map nhanh (admin) | ✅ | Chuẩn cho admin build/sửa map. |
| 7 | **WorldGuard 7.0.17** | Vùng bảo vệ | ✅ | Bảo vệ spawn/arena/realm — tương đương SafeZone của mod. |
| 8 | **CoreProtect 25.0** | Log rollback (chống grief) | ✅ | Ghi mọi thay đổi block; rollback 1 lệnh — cứu map khi bị phá. |
| 9 | **GriefPrevention 16.18.7** | Claim đất sinh tồn | ✅ | Người chơi tự claim đất (gậy vàng) — "đủ thứ sinh tồn". |
| 10 | **AuraSkills 2.4.2** | RPG: 6 kỹ năng + stat | ✅ | Chính là bản plugin gốc của hệ "AuraSkills" mà mod mô phỏng (mod có AuraSkillsEngine). |
| 11 | **MythicMobs 5.14.0** | RPG: mob/boss + skill VFX | ✅ | Boss & skill hiệu ứng mạnh — "động cơ VFX" chính cho phần đột phá. |
| 12 | **Quests 5.3.2** | Nhiệm vụ | ✅ | Thay QuestManager của mod. |
| 13 | **PlaceholderAPI 2.12.3** | Biến hiển thị | ✅ | Cần cho scoreboard/chat/tab. |
| 14 | **Veinminer 2.14.1** | Sinh tồn: đào cả chuỗi quặng | ✅ | Tiện ích sinh tồn phổ biến (116M dl). |
| 15 | **TimberReplant 1.2** | Sinh tồn: đổ cây liền + tự trồng lại | ✅ | Thay mod TreeCapitator; nhẹ. |
| 16 | **GravesX 2026.4.9** | Sinh tồn: mộ khi chết | ✅ | Chống mất đồ khi chết. |
| 17 | **BlueMap 5.16** | Bản đồ 3D web | ✅ | Web map đẹp (thay dynmap — chưa có bản 1.21.11). |
| 18 | **AuthMe 6.1.0-b2795** | Đăng nhập mật khẩu | ✅ | **Thay mod authme** → `online-mode=false` vẫn an toàn. |
| 19 | **ItemEdit 4.0.2** | Sửa item in-game (admin) | ✅ | Chức năng của `ItemEditGui` trong mod. |
| 20 | **LANBroadcaster 2.4.0** | **LAN broadcast** | ✅ | **Đúng "lanboardcast"**: log `Broadcasting server with port 25565 over LAN` → máy khác trong LAN tự thấy server. Thay mod `nooblan` đã disable. |
| 21 | **TntdRpgBridge 1.0.0** | Cầu nối TNTD (tự viết) | ✅ | Giữ hệ **10 tướng + 9 bậc tu vi** (đúng dữ liệu mod): `/tuvi`, `/chontuong`, XP, tab name. |
| 22 | **BetterModel 3.9.0-SNAPSHOT-564** | **Model 3D (ItemDisplay, KHÔNG BlockDisplay)** | ✅ | Engine model hiện đại (toxicity188, 376★ GitHub); tự sinh resource pack → client thấy model 3D; đúng yêu cầu "không dùng BlockDisplay". Có 2 model mẫu sẵn. Đã enable, 0 lỗi. |

### 2.2 Đề xuất thêm (chưa cài — chờ chủ dự án duyệt)

| Plugin | Vai trò | Đề xuất | Vì sao |
|---|---|---|---|
| **ItemsAdder / Nexo** | **Model + resource pack tự host** | ⏳ (ưu tiên 1) | "Vũ khí" làm **model + VFX đẹp hơn 1 tỉ lần, KHÔNG dùng BlockDisplay**: custom item/model 3D bằng **ItemDisplay** + texture pack tự đẩy cho client. Bản 1.21.11 có; chưa cài vì cần duyệt (~40 MB) + build texture pack. |
| **BetterModel** | Model entity 3D mượt | ⏳ | Thay BlockDisplay cho entity/mob (scale/pose/animation) — dùng **ItemDisplay**. |
| **ShopGUI+ / ChestShop** | Shop người chơi | ⏳ | Cần để chuyển ShopManager/AuctionManager. |
| **Citizens** | NPC chuyên nghiệp | ⏳ | Cần verify bản 1.21.11. |
| **DiscordSRV** | Cầu Discord | ⏳ | Cần token Discord của chủ dự án. |
| **Simple Voice Chat** | Voice trong game | ⏳ | Cần client mod đi kèm. |
| **mcMMO** | RPG kỹ năng song song | ❌ | Trùng AuraSkills → 2 hệ skill = rối; chọn 1 (AuraSkills). |
| **Dynmap** | Map web | ❌ | Chưa có bản 1.21.11 → dùng BlueMap. |

## 3. CHUYỂN TỪ MOD → PLUGIN (và cái gì còn treo)

| Hệ của mod (Fabric) | Tương đương Paper | Trạng thái |
|---|---|---|
| DataManager (JSON, hero/xp) | **TntdRpgBridge** | ✅ đã viết, chạy được |
| SkillKit/chiêu (SkillBook/SkillEngine) | MythicMobs skill + AuraSkills | ⏳ chưa map 10 tướng × 4 chiêu |
| QuestManager | **Quests 5.3.2** | ✅ plugin có; ⏳ chưa nhập quest mod |
| AuthManager (authme) | **AuthMe 6.1.0** | ✅ |
| HomeWarpManager | **EssentialsX** | ✅ |
| SafeZoneManager | **WorldGuard** | ✅ (cần tạo region) |
| AuraSkillsEngine | **AuraSkills 2.4.2** | ✅ |
| ItemEditGui | **ItemEdit 4.0.2** | ✅ |
| nooblan (LAN broadcast) | **LANBroadcaster 2.4.0** | ✅ |
| ShopManager / AuctionManager | ShopGUI+/ChestShop | ⏳ đề xuất |
| BossManager / BossConfig | **MythicMobs** | ⏳ chưa map boss |
| ClanManager / DailyReward / RaceManager | (chưa) | ⏳ |
| NPC Villager/Witch/Mannequin | vanilla Villager + TntdRpgBridge | ⏳ cần spawn NPC |
| BlockDisplay VFX (HeroVfxModels) | **ItemDisplay (ItemsAdder/Nexo + BetterModel)** | ⏳ **đúng yêu cầu "không dùng BlockDisplay"** |

## 4. VFX KHÔNG BLOCKDISPLAY — HƯỚNG ĐỘT PHÁ

Yêu cầu: *"làm lại hoàn toàn hiệu ứng xịn hơn đẹp mắt hơn, không dùng BlockDisplay"*.
Paper 1.21.11 có sẵn **ItemDisplay / TextDisplay** (vanilla, không cần mod client!) → nền cho VFX "đẹp gấp 1 tỉ lần":
- **MythicMobs 5.14** — skill YAML: particle + sound + `model` (ItemDisplay) + animation.
- **ItemsAdder / Nexo** — texture/model custom (JSON + PNG), tự host resource pack.
- **BetterModel** — model entity 3D mượt dùng ItemDisplay, không BlockDisplay.

Ghi chú (verify trên Paper 1.21.11): `org.bukkit.entity.ItemDisplay` có sẵn; `BlockDisplay` vẫn tồn tại
nhưng ta **không dùng** cho hero model nữa.

## 5. LAN BROADCAST — ĐÃ BẬT

Log boot: `[LANBroadcaster] Broadcasting server with port 25565 over LAN.`
→ Máy khác cùng LAN mở Minecraft → **Multiplayer → thấy ngay** server (không cần gõ IP).
Tắt: xoá/disable `plugins/LanBroadcasterPaper-2.4.0.jar`.

## 6. MAP

- World server = copy của `TNTD_MapMoi_20261217\saves\TNTD_WORLD_V2_STAGING_PREBAKE_P3`
  (68.9 MB: hub 0,141,0 + 5 realm + arena + market, do dự án bake).
- **Chưa lấy map ngoài** vì map công khai đa phần là *modpack* (không phải world) và không rõ giấy phép;
  map dự án đã khớp hub/realm của mod → dùng luôn. BlueMap render web map từ world này.

## 7. LỆNH NHANH

```
start.bat                                    ← chạy server
/tuvi                                        ← xem bậc tu vi
/chontuong 3                                 ← chọn tướng (số 1..10 hoặc tên)
/tuvi setxp <tên> 50000                      ← admin đặt XP (bậc Tiên)
/pl  ·  /version · /plugins                  ← xem plugin
/lp editor                                    ← quyền (LuckPerms)
/grimac verbose                               ← anti-cheat
/bluemap                                      ← web map
/co rollback u:<tên> t:1h                    ← rollback CoreProtect
```

## 8. TRUNG THỰC (chưa xong)

- **Chưa test vào game bằng client** (model không chạy client) — mới verify **server boot sạch**
  + `Done (79.302s)` + 20 plugin enable + 0 ERROR.
- **Chưa nhập** 10 tướng × 4 chiêu vào MythicMobs; chưa tạo vùng WorldGuard; chưa spawn NPC;
  chưa chuyển Shop/Auction/Clan/Race/DailyReward.
- **Chưa cài ItemsAdder/Nexo/BetterModel** (đề xuất §2.2) — bước làm model/VFX "đẹp gấp 1 tỉ lần".
- **Chưa lấy map ngoài** — cần chủ dự án duyệt nếu muốn map khác (CC0/CC-BY, kèm nguồn).
- `online-mode=false` + AuthMe: nên kiểm `/authme` prompt (mặc định AuthMe bắt đăng nhập khi join).
- Dự án **mới hoàn toàn** (`SERVER_PAPER`), KHÔNG xoá gì của mod/Fabric: jar mod, workspace,
  QA instance đều còn nguyên.

## 9. LIÊN QUAN

- Mod TNTD (Fabric) vẫn còn: `STAGING/P20_20261223/…FF4021BF…` (1,090,179 B).
- Sự cố crash 23/12 (servercore × commandoptimiser) đã sửa ở `CRASH_REPORT_20261223_SERVERCORE.md`.

