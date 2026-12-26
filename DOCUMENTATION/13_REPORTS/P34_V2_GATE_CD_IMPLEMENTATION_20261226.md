# P34 — OVERHAUL V2 GATE C & GATE D: 40 KỸ NĂNG CLICK-COMBO + VFX 5 TẦNG, 3D MODEL, BOSS MYTHIC/TELEGRAPH, BETONQUEST HỒI 1 (2026-12-26)

> **Trạng thái trung thực:** **`GATE_C_IMPLEMENTED_PENDING_OWNER_PLAYTEST` · `GATE_D_IMPLEMENTED_PENDING_OWNER_PLAYTEST`** — code/config/asset/test/smoke đã xong trong khả năng phiên chạy, **chưa có ảnh/clip client MC `1.21.11` của chủ dự án** nên **KHÔNG tự cộng điểm**; điểm sản phẩm thực tế giữ nguyên **`1 / 100`**.
> **Nhánh Git:** `PROJECTS` `feat/overhaul-v2-gate-cd` (tách từ `feat/overhaul-v2-gate-b` `0ac5fec`); root commit Gate B `59cf061`.
> **Phạm vi đụng tới:** `STAGING\P27_TEST_READY`, `PROJECTS\`, `DOCUMENTATION\`, `SCRIPTS\`, `RESOURCEPACKS\tntd_pack`, `RELEASES\P28_STAGING_READY` (backup cấu hình trước khi sửa: `STAGING\P27_TEST_READY\_BACKUP_GATECD`). **KHÔNG** chạm `SERVER_PAPER\`, `SECRETS\`, `15_COMPREHENSIVE_AUDIT_READONLY\`, **KHÔNG** kill `javaw.exe PID 27248` (đã kiểm tra không còn tiến trình Java nào sau smoke). `PhongGuard-2.0.0.jar` giữ nguyên SHA-256 `9FB000513115B09A292BD434F3FDCFBA561ECBAB4AA90F0BAF5B72D6F69F9881` ở cả staging và production.

---

## 1. GATE C — 40 KỸ NĂNG CLICK-COMBO + VFX 5 TẦNG + MANA/HUD

### 1.1. Code Java mới/viết lại (`PROJECTS\PhongSkills`)
| File | Thay đổi | Ghi chú |
|---|---|---|
| `...\skills\SkillSpecs.java` **(mới)** | SSOT thuần 40/40 chiêu (ID, nhãn, cd, mana, dmgMult, tầm, bán kính, type, hình VFX Lớp 2, âm thanh Lớp 1/3, nhãn trạng thái, mô tả tiếng Việt, telegraph 12–18 tick cho Ult, dư chấn 10–80 tick) khớp 100% `PROJECTS\content\heroes\tntd_heroes.yml` + luật Mana `80 + 8×(bậc−1)`, hồi `4 + 0.5×(bậc−1)/s`, đánh thường +4 Mana | Hình VFX duy nhất cho từng chiêu (≥30 hình khác nhau) |
| `...\skills\ManaService.java` **(mới)** | Mana theo người chơi: hồi mượt theo thời gian, kẹp trần theo bậc, `has/spend/onMeleeHit(debounce 500ms)/restore/reset` | Không lưu DB (reset đầy khi vào game) |
| `...\skills\ComboHudTask.java` **(mới)** | ActionBar HUD `❖ <Tướng> \| Combo: R → R → ? (1.2s) \| ❤ HP ✦ Mana`, flash thông báo `✖ Thiếu Mana…` / `✖ <Chiêu> đang hồi 2.4s` / `✦ KÍCH HOẠT…`, tự ẩn sau 4s không dùng (nhường `CombatHudTask` qua `markCombo`) | 1 task chung 4 tick/lần |
| `...\skills\ComboCastListener.java` | `R` = `PlayerInteractEvent` (bỏ qua block tương tác thật & NPC, `sneak` block), `L` = `EntityDamageByEntityEvent` khi đánh trúng quái (không đánh block/NPC), cửa sổ 1.5s, debounce 180ms từng phím, xoá chuỗi khi đổi vũ khí, hồi Mana khi đánh thường; `PlayerItemHeldEvent` phím 1–4 khi bật `comboHotbar` trong `/settings` | Giữ static `slotForCombo/comboBar/withinWindow/COMBO_WINDOW_MS` cho test cũ |
| `...\skills\VfxService.java` **viết lại** | Engine 5 tầng thực: L1 pháp trận/âm mồi, L2 hình chiêu (cung chém 3D, tia xoắn kép, cột lửa/băng/tượng Phật, mưa thiên thạch, bão xương, phân thân, lướt mây…), L3 vòng sóng 2 lớp + tia lửa + âm theo hệ + hitstop Ult, L4 số sát thương/hồi máu bay `TextDisplay` packet-only (màu vàng cam/đỏ/xanh/tím + nhãn trạng thái), L5 dư chấn 10–80 ticks; 1 `VfxTicker` chung 2 tick/lần, pool `ItemDisplay` (`MAX_POOL_PER_WORLD=16`), ngân sách cứng ≤120 hạt/cast & ≤2 display/cast, tôn trọng `/settings` VFX (`LOW` = tắt), telegraph đỏ 0.6–0.9s cho Ult, đánh tiếng CC0 `tntd.skill.*`; giữ `showPhapTuong` bậc 7+ | Xoá hoàn toàn vòng 22 hạt DUST cũ |
| `...\skills\SkillService.java` | Kiểm theo thứ tự: tướng → bậc → vùng an toàn (`world_hub`) → CD → Mana → trừ Mana/CD → **chống friendly-fire tuyệt đối** (chỉ `Monster`/`Slime`/boss, không bao giờ `Player`/thú cưng/NPC) → sát thương theo `SkillSpecs` + bonus trần 40% + boss cap 1.5% → trạng thái (đẩy lùi, thiêu, slow/choáng/taunt, buff/khiên/hồi máu/giải debuff/lao) → DOT theo giây (`floatingText` tím) → Ult telegraph 12–18 tick → gọi `playSkill5Layers`; **không còn PvP damage lên đồng đội** | PvP damage trước Gate C gây lên mọi Player → đã bỏ để khớp Gate C "không trúng đồng đội" |
| `...\skills\PhongSkillsPlugin.java` | Khởi tạo `ManaService`, `ComboHudTask`, `vfx.start()/shutdown()`; `/cast` hiển thị Mana + combo từng chiêu; lore Linh Bài có combo/Mana/trạng thái | |
| `...\skills\SkillGui.java` | Tooltip 54 ô: combo `[Chuột Phải]…`, mô tả, `%.0f% ATK`, tầm/bán kính, Mana, CD, telegraph Ult, trạng thái, Mana hiện tại | |
| `...\skills\WeaponModeService.java` | Lore vũ khí 3 dòng đầu ghi `P-P-P / P-T-P / P-T-T / P-P-T` + tên chiêu + Mana + CD; hướng dẫn `R`/`L`/`Shift+F`/`/settings` | |
| `PROJECTS\PhongRpg\...\RpgGui.java` | Mẹo combo `/hero` cập nhật `R-R-R / R-L-R / R-L-L / R-R-L`, phím 1–4 `/settings` | |
| `PROJECTS\PhongCore\...\PlayerSettings.java`, `SettingsGui.java`, `SettingsService.java` | Thêm toggle `comboHotbar` (ô 17 `/settings`: "Chiêu phím 1-4 (Shift+F)"), `vfxLevel(uuid)` cho VFX | |
| `PROJECTS\PhongCore\...\CombatHudTask.java` | Nhường ActionBar khi combo HUD đang giữ (`markCombo/isComboHeld`) | |
| `PROJECTS\PhongCore\...\ItemModelUtil.java` | Sửa `Dương Ngọc Hoàn → wpn_lua_nghe_thuong`, `Phi Thiên → wpn_ty_ba` (bỏ trùng `ba_tieu_quat` cũ); thêm `bossModel(id)` | |
| `PROJECTS\PhongCore\...\PluginItemPolicy.java` | Chặn cả namespace `phongrpg` `linhbai*` khỏi chợ/AH | |

### 1.2. Test hồi quy mới
- `PhongSkills\...\SkillSpecsTest.java` **(mới, 4 test)**: đủ 40/40 chiêu có đặc tả + hình VFX riêng + âm thanh + mô tả + dư chấn 10–80 tick + telegraph Ult 0.6–0.9s; khớp 100% `tntd_heroes.yml` (cd/mana/dmg/id); luật Mana/hồi/kẹp trần/định dạng HUD; cửa sổ 1.5s + debounce 180ms thuần.
- Toàn bộ test `PhongSkills` hiện tại: **5 suite / 23 test PASS** (`ComboCastListenerTest` 3, `HeroBalanceMathTest` 3, `SkillMathTest` 7, `SkillSpecsTest` 4, `WeaponModeLogicTest` 6) — giữ nguyên công thức cân bằng DPS ≤1.5× trung vị (SSOT không đổi).

### 1.3. Model 3D + âm thanh CC0 (`SCRIPTS\p34_gatecd_assets.py`, `p34_repack_pack.py`)
- **10 vũ khí 3D**: `tntd_wpn_{ruyi_jingu_bang, dinh_ba, phat_tran, lua_nghe_thuong, ty_ba, hang_ma_truong, kim_lien, cot_trao, thiet_bong, tich_truong}.bbmodel` (3–8 khối, texture 64×64 nhúng base64, animation `idle` + `attack`) trong `STAGING\P27_TEST_READY\plugins\BetterModel\models\`; kèm model JSON 3D nhiều khối + texture 64×64 × 3 bậc cường hóa (`wpn_*`, `_t5`, `_t9`) + item definition 1.21.4+ trong Resource Pack.
- **5 boss 3D**: `tntd_boss_{honthe_mavuong, dalong, hacbach_vothuong, culinhthan, daibang_kimsidieu}.bbmodel` (21 khối: thân, giáp vai, đầu, sừng, mắt phát sáng, tay, chân, cánh; texture 128×128; animation `idle/walk/attack`) + icon `boss_*` trong pack.
- **6 âm thanh CC0** `.ogg` procedural (Python sine+noise → ffmpeg libvorbis): `cast/impact/dash/heal/ult/boss` tại `RESOURCEPACKS\tntd_pack\assets\tntd\sounds\skill\`, khai báo `tntd.skill.*` trong `sounds.json`; `VfxService` phát kèm âm vanilla theo hệ.
- **Resource Pack**: 265 entries (`PACK_SUMMARY.json` full 485.060 bytes, SHA-1 `a44f99d2347a619eb09d10c91d5c02ab40167f74`, SHA-256 `2ef4059b…`, UUID `e3df7d54-590a-5a56-aaa5-b5d43570e98d`), `validate_pack.py` **PASS**, 0 đè vanilla, giữ NegativeSpaceFont; đã đồng bộ `PACK_DIST`, `plugins\PhongOps\resourcepack\tntd_resourcepack.zip`, `RELEASES\P27/P28`, `PROJECTS\PhongOps\build\resourcepack`, `server.properties` (`resource-pack-sha1`, `resource-pack-id`); 30+ dòng Gate C ghi trong `DOCUMENTATION\ASSET_LICENSE_LEDGER.csv` (CC0-1.0 / A_PhongVN).

---

## 2. GATE D — BOSS 3D, TELEGRAPH, FIRST-KILL SQL, BETONQUEST HỒI 1, AURA/ENCHANT, KINH TẾ

### 2.1. Boss (`PROJECTS\PhongBoss`, `PhongCore\Database` schema v10)
| Hạng mục | Chi tiết |
|---|---|
| Spawn qua MythicMobs | `BossService.spawn` gọi `MythicBukkit.inst().getAPIHelper().spawnMythicMob(mythicId, loc)` trước (fallback vanilla). Config `PhongBoss/config.yml` thêm `mythic-id`, `model-id`, `telegraph-percent/radius/interval-sec`, arena 5 đảo `y=152`: `world,-600,152,-600` (Hỗn Thế Ma Vương), `world,600,152,-600` (Đà Long), `world,-600,152,600` (Hắc Bạch Vô Thường), `world,600,152,600` (Cự Linh Thần), `world,0,152,-1400` (Đại Bằng Kim Sí Điểu). Smoke log: `Đã spawn boss qua MythicMobs: HonTheMaVuong_Boss`. |
| Model 3D BetterModel | `tryAttachBetterModel` dùng reflection `BetterModel.modelOrNull(id)` → `BukkitAdapter.adapt(Entity)` → `BaseEntity.of(...)` → `ModelRenderer.getOrCreate(BaseEntity)`; smoke 3 không còn WARN gắn model. `MythicMobs/mobs/tntd_bosses_staging.yml` thêm mechanic `model{m=tntd_boss_*}` (`~onSpawn`, `~onTimer:600`) — **lưu ý:** MythicMobs load 0 WARN, 5 dialog, 13 mobs. Tắt `BossBar` Mythic để tránh trùng thanh với BossBar của PhongBoss. |
| Telegraph thật | `triggerGroundTelegraph`: vòng đỏ hạt lửa + title + âm cảnh báo `0.8–1.5s` (theo config), sau đó gây damage vùng đỏ `BossMath.telegraphDamage` (mặc định 12% HP, pha 2 ×1.15, pha 3 ×1.35, trần 35%), bán kính `BossMath.telegraphRadius` 5m→7.5m. |
| First-Kill + Top DPS SQLite v10 | `Database.SCHEMA_VERSION = 10`: bảng `boss_first_kill` (`INSERT OR IGNORE` chỉ 1 lần/boss, bền) + `boss_top_dps` (thay thế theo `boss_id`). `BossService.recordFirstKillInternal/saveBossTopDps` cập nhật lúc boss chết; broadcast `FIRST-KILL` + top 5; `/boss` đọc lại `firstKills()/topDpsHistory()`. |
| `/boss` GUI 54 ô | `BossGui` mới: 5 thẻ boss (icon pack, model 3D, mythic-id, lịch thứ, HP, toạ độ, trạng thái sống, First-Kill, Top 3 DPS, telegraph) + click xem chi tiết/dịch chuyển gần đấu trường; console vẫn in lịch. |
| Test | `BossGateDLogicTest` **(mới, 4 test)** + `BossMathTest` 6 + `BossHpLogicTest` 3 = **12 test PASS** (kiểm telegraph cap/radius, sắp xếp top DPS chịu NaN, First-Kill bất biến + Top DPS replace trên SQLite thật v10, layout 54 ô). `PhongBoss/build.gradle` thêm `sqlite-jdbc`/`slf4j` test deps. |

### 2.2. BetonQuest Hồi 1 (`SCRIPTS\p34_gatecd_quests.py`)
- Gói mới `STAGING\P27_TEST_READY\plugins\BetonQuest\QuestPackages\tntd_hoi1`:
  - **10 nhiệm vụ chính nối tiếp** (`m01` diệt 5 zombie → `m02` đào 10 đá → `m03` gặt 8 lúa → `m04` làm 2 bánh mì → `m05` câu 3 cá → `m06` cày 10 đất → `m07` diệt 5 skeleton → `m08` khai 6 than → `m09` diệt 5 nhện → `m10` nộp 3 bánh mì), thưởng 150→700 LT, mở khoá dần từng bước.
  - **10 nhiệm vụ hằng ngày** (`d01..d10`: diệt quái/đào đá/nông/gỗ/nấu ăn/câu cá/khai sắt/diệt drowned), mỗi ngày 100 LT, có action `daily_reset` xoá tag + start lại.
  - Hội thoại `hub_huongdan_hoi1` (Hướng Dẫn Viên) nhận Hồi 1/giới thiệu/tạm biệt; journal tiếng Việt có dấu vi-VN.
  - Sửa cả gói Gate B `tntd_khoi_dau` sang section `actions:` (BQ 3.4 đổi `events` → `actions`; trước đó 0 Actions được nạp).
  - Smoke xác nhận: `BetonQuest: [28 Actions, 36 Conditions, 2 Conversations, 4 Items, 53 Journal Entries, 25 Objectives] loaded from '2' packages` — **0 WARN/ERROR**.
- Java bridge (`PhongWorld\QuestService.java`, `RealmService.java`, `WorldHubGui.java`, `plugin.yml` thêm `softdepend: BetonQuest`): gọi action BQ qua reflection (`hoi1_start`, `daily_reset`) và đọc tag `hoi1_started`; `/quests` 54 ô thêm ô 39 "Bắt đầu/Sổ tay Hồi 1 (BetonQuest)" + ô 41 "Làm mới nhiệm vụ hằng ngày"; vào cõi tự bắt đầu Hồi 1 nếu chưa có tag.
- **Hạn chế ghi trung thực:** chưa có cron/scheduler BQ tự reset 0h (theo cron của BQ cần jar cron-utils/format riêng) → người chơi bấm nút làm mới hoặc tự reset khi vào cõi; chưa chạy thật tương tác NPC/sổ tay trong client.

### 2.3. Kinh tế, Enchant, AuraSkills, Bot
- `EconomyGuards.java`: `/ah sell <giá>` trừ thêm **phí đăng tin 1%** qua Vault (ghi sink `market_fee`, chặn khi thiếu tiền/kinh tế đóng băng) bổ sung cho thuế bán 5% của AuctionHouse (`tax: 0.05`); vẫn chặn đồ khoá/soulbound/Công Đức/linh bài (mở rộng `PluginItemPolicy` cho namespace `phongrpg`). `/market` SQL vẫn giữ 1%+5% + hết hạn trả `/mail`.
- `AuraSkills\messages\messages_vi.yml`: dịch nốt `one_stat_entry`, `cooldown_reset`, `unknown_mana_ability`, `mana: Nội lực`, `xp: Tu vi` + quét sạch chuỗi tiếng Anh còn sót (scan regex 0 hit).
- `SuperEnchants`: xác nhận **24/24 file phù chú tiếng Việt** load thành công (`Loaded 24 custom enchant(s)`), sửa prefix `Phù Chú »`; 98 default enchant tắt từ Gate B; WARN duy nhất `Failed to save default enchant: piercing` (plugin nội bộ khi tạo file mặc định đã bị xoá, không ảnh hưởng 24 phù chú).
- `PhongBot\config.yml`: FAQ skill cập nhật combo `R-R-R / R-L-R / R-L-L / R-R-L`, bỏ hướng dẫn dùng `/cast` làm chính.
- `BetonQuest\lang\vi-VN.yml`: dịch nốt vài chuỗi Anh-Việt lẫn (`has nothing to say`, `inventory_full_*`, `Your points`).

---

## 3. BUILD, TEST, SMOKE BOOT & ĐỒNG BỘ (số liệu thật)

| Hạng mục | Kết quả |
|---|---|
| Build offline Gradle | `PhongCore` (`test bundleJar`) + `PhongRpg`, `PhongSkills`, `PhongEconomy`, `PhongBoss`, `PhongWorld` (`test jar`) đều **BUILD SUCCESSFUL** (PhongCraft/Npc/Bot/Ops không đổi code). |
| Test XML thật | **67 file suite / 229 test / 0 failure / 0 error** (tăng 1 suite +1 test so Gate B: thêm `SkillSpecsTest` 4, `BossGateDLogicTest` 4; `SettingsSqlTest` 1 thêm kiểm tra `comboHotbar`; `PhongSkills` 23, `PhongBoss` 12, `PhongWorld` 19, `PhongCore` 56, `PhongEconomy` 34, `PhongRpg` 25, `PhongCraft` 17, `PhongNpc` 3, `PhongBot` 28, `PhongOps` 12). |
| Smoke boot staging | `SCRIPTS\logs\p24_gateCD_smoke3_20261226-151124.log`: `BOOTED True EXIT 0`, **0 ERROR/SEVERE**, `PhongCore DB migrated to schema_version 10`, `PhongSkills 1.0.0 bật — 40 chiêu…`, `PhongBoss 1.0.0 bật — 5 boss`, `Đã spawn boss qua MythicMobs: HonTheMaVuong_Boss` (0 WARN BetterModel), `BetonQuest [28 Actions, 36 Conditions, 2 Conversations, 4 Items, 53 Journal Entries, 25 Objectives] from 2 packages`, `PhongWorld [WorldIntegrity] OK`, `phongadmin boss stop` → `Đã dừng toàn bộ boss`, dừng sạch EXIT 0. (Smoke 1/2 trước đó phát hiện lỗi reflection BetterModel + BQ events→actions và đã vá.) |
| Đồng bộ JAR 3 nơi | `PhongCore e1c867d412ae`, `PhongRpg fbc3f8c40957`, `PhongSkills 12c9bd42dbff`, `PhongEconomy 41cd1725b06e`, `PhongBoss 1a7a17bbb37b`, `PhongWorld 6def2e6506a4`, `PhongCraft 73874…` (Gate B), `PhongNpc`, `PhongBot`, `PhongOps` — 3-way build/staging/`RELEASES\P28_STAGING_READY` khớp; `SHA256SUMS.txt` cập nhật; `PACK_DIST\PACK_SUMMARY.json` 265 entries SHA-1 `a44f99d2…`. |
| Bảo toàn | `PhongGuard-2.0.0.jar` staging + production cùng hash `9FB00051…9881`; không còn tiến trình Java sau smoke; không đổi DB production/world; secret scan nguồn sửa 0 hit. |

---

## 4. CHƯA LÀM ĐƯỢC / CHỜ CHỦ NGHIỆM THU (ghi trung thực — KHÔNG tự cộng điểm)

1. **Chưa có ảnh/clip client MC 1.21.11**: 40/40 chiêu (3 ảnh `Wind-up`/`Peak`/`Impact` hoặc clip 3s mỗi chiêu), 10 tướng cast bằng click-combo chuột thật, HUD ActionBar, model vũ khí 3D cầm tay, 5 boss 3D BetterModel, 24 phù chú tiếng Việt trong GUI, `/quests` + hội thoại NPC BetonQuest, `/boss` 54 ô, `/shop` `/ah` `/craft` (Gate B).
2. **Chưa kiểm chứng runtime trong client** các đường: cast 2 client cạnh nhau không trúng đồng đội, cast ở `world_hub` báo vùng an toàn, `/ah sell` trừ phí 1% thực tế qua AuctionHouse, mở rộng `tntd_hoi1` tiến độ nhiệm vụ thật, reset daily BQ, hiển thị `TextDisplay` số bay (reflection theo 1.21.11), pool `ItemDisplay` không rò entity.
3. **Chưa có 10 người chơi cùng cast** đo TPS ≥19.5 / MSPT p95 ≤30ms, chưa `spark`/30-bot; chưa có cron tự động reset daily BQ; chưa thay `PhongNpc` sang `FancyNpcs` (chờ D11); chưa bật DiscordSRV (chờ bot token); chưa chọn D1/D2/D8/D12.
4. **Điểm sản phẩm thực tế giữ `1/100`** — chỉ chủ dự án chấm lại sau khi xem trực tiếp trong game theo Gate E.

---

## 5. BƯỚC CHỦ DỰ ÁN CẦN LÀM KẾ TIẾP
1. Bật staging `127.0.0.1:25578` (không tự bật ẩn), vào client 1.21.11 nhận Resource Pack mới (SHA-1 `a44f99d2347a619eb09d10c91d5c02ab40167f74`).
2. Kiểm nhanh: `/hero` → chọn tướng → `Shift+F` → bấm `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L` vào quái; `/settings` bật phím 1-4; `/boss` xem 5 boss + `phongadmin boss spawn HonTheMaVuong` để thấy model 3D/telegraph; `/quests` bấm nhận Hồi 1 + `/journal`; `/enchants`/`/auraskills` kiểm chữ Việt; `/shop` `/ah` `/craft`.
3. Chụp ảnh/clip theo checklist Gate C & D (`21_` §4 và `22_` §6) gửi lại để chuyển trạng thái `PENDING_OWNER_PLAYTEST → PASS` và cập nhật điểm.
