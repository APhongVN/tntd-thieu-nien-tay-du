# CHANGELOG

## 2026-12-23 — P22: PAPER RPG FULL PASS (audit baseline + PhongCore + 40 chiêu + LuckPerms + WorldGuard + BlueMap)
- **Audit** `P21_BASELINE_AUDIT.md`: giải mâu thuẫn (22 plugin không phải 20; BetterModel đã cài+enable;
  server chạy **Java 25.0.4** không phải 21). Backup pre-audit: `BACKUPS\P22_PAPER_AUDIT_20261223\PRE` (343 file).
- **PhongCore 1.0.0** (author A_PhongVN, tự viết) — `plugins\PhongCore-1.0.0.jar` (15,065 B, SHA `8728D2D3…`):
  message `[TNTD]`, scoreboard (tiền Vault + nhóm LuckPerms), tab, `/tntd status|actions|reload`, `/hoso`,
  ActionRegistry (`server.status`, `world.list`) — nền BotAdmin AI.
- **TntdRpgBridge 1.1.0** — thêm `HeroSkills.java`, `SkillCast.java`, lệnh `/chieu [1-4]` (cooldown + Linh Khí
  + MythicMobs `castSkill` qua reflection). Backup `TntdRpgBridge-1.0.0.jar.retired_v100`.
- **40 skill MythicMobs** (10 tướng × 4) — `phong\content\skills_data_*.txt` + generator `phong\gen_skills.ps1`
  → `plugins\MythicMobs\skills\tntd_skills.yml`; `Loaded 43 skills` (40 TNTD + 3 Example); **KHÔNG BlockDisplay**.
- **LuckPerms**: 6 nhóm default/player/helper/moderator/admin/owner (weight 0..50, inheritance, perms đúng).
- **WorldGuard** region `tntd_spawn` (x±40,y60..200,z±40) + 7 flag an toàn; `setworldspawn 0 142 0`.
- **BlueMap** bật `accept-download: true` → WebServer port 8100.
- **Chat/MOTD** thương hiệu TNTD (6 group-formats); `starting-balance: 100`.
- **Fix**: ghim JDK-25 trong `start.bat` (Java 21 → BetterModel `UnsupportedClassVersionError` v69);
  `PARTICLERAIN` → `particles`; BlueMap EULA.
- **Scripts**: `SCRIPTS\rcon.ps1`, `SCRIPTS\lp_dump.ps1`, `SCRIPTS\paper_console.ps1`.
- **Verify run8.log**: `Done (34.626s)` · 23 plugin · 0 ERROR · 43 skill.
- **CẢNH BÁO**: RCON đang mở `0.0.0.0:25575` (tạm) — TẮT trước khi mở Internet.

## 2026-12-23 — P21: ĐỘT PHÁ — Paper server 1.21.11 + 20 plugin + plugin TntdRpgBridge
- Dự án mới `TNTD_WORKSPACE/SERVER_PAPER/` (KHÔNG xoá gì của mod Fabric).
- Paper 1.21.11 build 133 + 20 plugin (GrimAC, LuckPerms, Vault, EssentialsX+Chat, WorldEdit,
  WorldGuard, CoreProtect, GriefPrevention, AuraSkills, MythicMobs, Quests, PlaceholderAPI,
  Veinminer, TimberReplant, GravesX, BlueMap, AuthMe, ItemEdit, LANBroadcaster, + tự viết TntdRpgBridge).
- LAN broadcast bật (LANBroadcaster 2.4.0 — log `Broadcasting server with port 25565 over LAN`).
- World: copy map dự án `TNTD_WORLD_V2_STAGING_PREBAKE_P3` (68.9 MB).
- Plugin tự viết `TntdRpgBridge 1.0.0`: `/tuvi`, `/chontuong`, `/tuvi setxp`, 10 tướng + 9 bậc tu vi
  + lưu JSON + tab name.
- Verify: server `Done (79.302s)`, 20 plugin `Enabling`, 0 ERROR.
- Báo cáo + bảng tick plugin: `DOCUMENTATION/P21_PAPER_SERVER_BAO_CAO.md`.
- TRUNG THỰC: chưa test client; chưa map chiêu/boss/quest; chưa cài ItemsAdder/Nexo/BetterModel.

## 2026-12-23 — P20: SỬA NGUYÊN NHÂN GỐC "VFX 0 ĐIỂM" (góc nhìn thứ nhất) + mana mặc định
- Chủ dự án: "VFX 0đ. Làm lại tất cả đi quá tệ." → tìm ra lỗi THIẾT KẾ THỊ GIÁC, không phải thiếu code.
- **NGUYÊN NHÂN GỐC:** MỌI hiệu ứng (vòng chân, castSignature helix, model voxel ult + chiêu
  thường, impact NOVA/TAUNT/BUFF, preparation implode) đều sinh **TẠI THÂN người chơi** →
  ở góc nhìn THỨ NHẤT camera nằm đúng trong đó → **không thấy gì** → "0đ".
- **SỬA:** `SkillVfx.frontAnchor` (điểm neo trước mặt theo getRotationVector) + `castFront`
  (quạt 2 lớp + crossBurst + vệt lao từ mắt + flash, gọi trong cast()) + `impactFront`
  (vòng đồng tâm trước mặt, gọi trong SkillEngine.run cho MỌI chiêu) + model 3D chiêu
  thường neo `look*2.2` + model ult mọi tướng `frontAnchor(p,2.6,0)`.
- **MANA MẶC ĐỊNH 300** (trước là 0): người chơi mới mana=0 < cost (min 10) → cast bị
  CHẶN "Không đủ Linh Khí!" → không tung được chiêu → càng "không thấy VFX".
- **GameTest 36/36** (tăng 3): `P20FrontVfxGameTests` chạy world thật — frontAnchor dịch
  trước mặt; `SkillEngine.cast(p,4)` TĂNG `DisplayEngine.activeDisplayCount`; 10/10 tướng
  spawn voxel > 0. JUnit 275/275 (thêm `P20FirstPersonVfxTest`).
- Candidate `STAGING/P20_20261223/…P20_20261223.jar` SHA-256 `FF4021BF…36712` (1,090,179 B)
  — đã cài QA (P19 giữ `.P19_33ED9649.bak`). Primary KHÔNG đụng.
- Vòng kiểm 10 lần: `TEST_RESULTS/P20_x10_*.log` (đang chạy → xem số cuối).
- TRUNG THỰC: chưa click-test mắt thường (model không chạy client); xin lỗi chủ dự án vì
  tôi từng chẩn đoán sai "chơi primary jar cũ" — bạn chơi QA như đã nói.

## 2026-12-23 — P19: VanillaPager (phân trang) + 4 GUI admin hết SGui + quy ước xoá SHIFT
- Candidate `STAGING/P19_20261223/…P19_20261223.jar` SHA-256 `33ED9649…A144` (1,086,069 B), đã cài QA
  (P18b `64504612` giữ `.P18b_64504612.bak`), Primary `38A6EAE4…A661` KHÔNG đụng (verify).
- **Vòng kiểm 10 lần PASS** (`TEST_RESULTS/P19_x10_1..10.log`), JUnit **271/271** (0 fail), GameTest **33/33**.
- **`VanillaPager`** (MỚI): `pagesFor/pageOf/slice/navClick/prevSlot/infoSlot/nextSlot` + `drawNav` —
  phân trang dùng chung, thuần số học nên có **test hành vi thật** (`VanillaPagerTest`, 6 test).
- **`/quest` phân trang**: trước đây CẮT dữ liệu ở 21 ô cố định (QuestManager > 21 quest là mất ngầm);
  nay prev/next 45/53 + chỉ báo trang ô 0, nhận/nhận thưởng giữ nguyên, giữ lại trang sau khi cập nhật.
- **4 GUI admin hết SGui** (trước P19 có 4 chỗ): `openBossConfigGui` (+DetailedListener, 12 nút trái/phải/shift),
  `ItemEditGui`, `TradeEditorGui` (+`openWithInventory` + `staticMask` cho ô ∞/XP/X nằm trong 36 ô kéo-thả),
  `NpcTradeAdminGui`. GUI admin giờ 0 SGui; GUI người chơi 0 SGui.
- **Quy ước "hành động phá huỷ = SHIFT"**: xoá 1 trade và xoá toàn bộ trade NPC phải SHIFT + click
  (trước đây 1 click là mất).
- **`VanillaMenu.openWithInventory`**: thêm `boolean[] staticMask` + overload `DetailedListener`.
- +10 JUnit test: `VanillaPagerTest` (6), `P19AdminGuisVanillaTest` (4); sửa 1 test P18b theo chữ ký mới.
- Checkpoint `BACKUPS/P19_VANILLA_PAGER_ADMIN_GUI_20261223/PRE` (213 file + MANIFEST). Đánh giá + ý tưởng:
  `DOCUMENTATION/P19_DANH_GIA_VA_Y_TUONG.md`.
- TRUNG THỰC: 4 file còn import SGui là helper/legacy private không được gọi (P20 dọn); chưa click-test in-game.

## 2026-12-23 — P18b: GUI vanilla đợt cuối + 6 lỗi thật (quest/lp/ec/hero-confirm/profile/market) + DetailedListener
- Candidate `STAGING/P18b_20261223/…P18b_20261223.jar` SHA-256 `64504612…96128` (1,084,024 B), đã cài QA
  (P18 `07E12D0B` giữ `.P18_07E12D0B.bak`), Primary `38A6EAE4…A661` KHÔNG đụng.
- **10/10 build PASS** (P18c_x10_1..10), JUnit **261/261** (0 fail), GameTest **33/33**.
- **6 lỗi thật đã sửa:** (1) `/quest` còn SGui; (2) `/lp`,`/ec` SGui slot-redirect;
  (3) đổi tướng trừ $2500 ngay 1 click; (4) profile ô "Chưa chọn nhân vật" bị ghi đè;
  (5) market banner trùng ô listing; (6) tradeadmin admin GUI còn SGui.
- **Engine mới:** `VanillaMenu.DetailedListener` (trái/phải/shift) + `simple()` adapter,
  `openWithInventory` (kéo-thả trên Inventory thật), `isDroppable`/`droppableInventory`.
- +13 JUnit test: P18bGuiVanillaContractTest (5), P18bImpactDirectionTest (4), P18bMannequinNpcTest (4).
- Checkpoint `BACKUPS/P18b_GUI_VANILLA_20261223/PRE` (213 file + MANIFEST). Đánh giá + vòng đời ý tưởng:
  `DOCUMENTATION/P18b_DANH_GIA_VA_Y_TUONG.md`.
- TRUNG THỰC: chưa click-test in-game; GUI admin còn bossconfig/ItemEditGui/TradeEditorGui là SGui.

## 2026-12-22 — P18: mannequin NPC (skin người chơi) + Market/RpgGui/Aura SGui→VanillaMenu + impact theo hướng nhìn
- Theo HANDOVER_PROMPT_P18.md, làm 3 mục KỸ (mục 1 "ảnh visual" và mục 5 "map đẹp" cần owner nên bỏ qua phiên này):
- **Mannequin NPC skin người chơi** (`NpcManager.spawnMannequinNpc` + tag `tntd_mannequin`): MannequinEntity (vanilla 1.21.5+, đã javap verify có trong 1.21.11) mang skin người chơi qua `DataComponentTypes.PROFILE` + `ProfileComponent.ofStatic` — người online lấy GameProfile thật, offline fallback static (client tự resolve). Giữ NGUYÊN hành vi NPC: tag tntd_npc/tntd_protected, invulnerable, config/home/dialog persist (skinOwnerUuid thêm vào NpcConfig + save/load), respawn giữ đúng loài. Quét NPC (count/nearest/remove/rename/tick/ensureAllSpawned) chuyển sang `taggedNpcs()` theo TAG (villager+witch+mannequin). Lệnh mới: `/spawnnpcmannequin [player]`, `/npc skin <uuid|tên>`.
- **MarketGuis SGui → VanillaMenu**: `openAuction` + `openShop` (GUI player-facing cuối cùng còn SGui) chuyển sang chest thuần — khách Radmin LAN không cần mod thấy + bấm được. Áp design system (chrome + corners amethyst), phân trang giữ slot cũ (45/53/49), mapping slot→listingId trong closure (không đoán). XOÁ HẲN `createGui` + legacy daily-reward SGui.
- **AuraCommands.openGui (/aura, /tuvi) SGui → VanillaMenu**: giữ 100% số liệu (máu số, DEF, crit, mana, 6 skill + tiến độ), chrome + corners (không banner để không đè ô skill). XOÁ import SGui.
- **RpgGuis: openSkills / openProfile / openRanks / openFx SGui → VanillaMenu**: content y hệt (skillItem → skillStack cùng lore), bấm ô chiêu trong bảng THẬT SỰ cast được (VanillaMenu listener → SkillEngine.cast). Đây là các GUI người chơi mở nhiều nhất (/skill, /hoso, /capbac, /hieuung).
- **TutorialManager: XOÁ legacy SGui** (openTutorialGuiLegacySGui + frame/closeButton SGui) — chỉ còn bản VanillaMenu.
- **Impact VFX theo hướng nhìn** (`SkillVfx.impact` overload `lookX/lookZ` + `normalizeLookDir`): trước SLAM/CONE vẽ swordSlash cứng +X bất kể người nhìn đâu; nay dùng `p.getRotationVector()` từ SkillEngine.run. SLAM = quạt hẹp 45° + vệt xung kích dọc hướng; CONE = quạt rộng 75°; DASH = vệt line dọc hướng lướt. Legacy overload giữ nguyên (fallback +X).
- **KIỂM 10 LẦN:** `gradlew build` 10 lần liên tiếp → 10/10 BUILD SUCCESSFUL (exit=0). JUnit 248/248 (0 fail), GameTest 33/33. Log: TEST_RESULTS/P18_x10_01..10.log (+ P18_build1.log build đầu).
- Candidate STAGING/P18_20261222/ThieuNienTayDu-1.0.0-P18_20261222.jar SHA-256 `07E12D0B26C4B03AFDD978FA7839CDB2F14C4E0A4630638D4D58933AF6066A65` (1,079,140 B) — cài QA (P16 B602029E giữ `.P18_PREV_B602029E.bak`). Primary không đụng (38A6EAE4…A661). Checkpoint BACKUPS/P18_VFX_MARKET_MANNEQUIN_20261222/PRE (210 file + MANIFEST).
- CHƯA (trung thực): mannequin chưa click-test trên server thật (cần chủ dự án vào QA world `/spawnnpcmannequin` + xem skin render — model không đọc ảnh); visual vẫn cần owner chụp P12_SHOTLIST.md; map đẹp cần owner duyệt nguồn; BLK-07 peer LAN; 4 mod overlap click-test.

## 2026-12-22 — P17: tài liệu 3000 mục (6 danh mục × 500) + kiểm lại tất cả
- Yêu cầu chủ dự án: "tăng lên thành 500. mỗi cái 500, nhớ cũng phải kiểm lại tất cả".
- **Tài liệu 3000 mục** (`DOCUMENTATION/P17_500_MUC_TONG.md`, 941KB): 6 danh mục × 500 mục — vấn đề · ý tưởng · câu hỏi · kỹ thuật code · VFX · GUI. Mỗi mục ĐƯỢC SINH CÓ CẤU TRÚC từ trục code thật (10 tướng × 11 kind × 11 theme × 5 realm × 9 bậc × 154 file × 182 lệnh), không bịa. Mỗi mục có nhãn [S]/[L]/[O]/[K] + cách kiểm chứng.
- **Kiểm lại tất cả:** `gradlew clean build` SUCCESS — JUnit 248/248 (0 fail), GameTest 33/33. Log TEST_RESULTS/P17_VERIFY_BUILD.log. QA=B602029E (P16), Primary=38A6EAE4 không đụng.
- TRUNG THỰC: 3000 mục là DANH MỤC có cấu trúc, KHÔNG phải 3000 thứ đã làm xong. Làm 3000 mục cùng lúc = nông (chủ dự án cảnh báo "đừng thêm tính năng bề nổi"). Mỗi mục [L] khi làm phải kèm test + kiểm 10 lần; mục [O] chờ owner; ưu tiên theo tác động người chơi.

## 2026-12-22 — P16: impact theo kind + GUI tộc hiện cấp + dash trail (3 mục từ tài liệu 100)
- Tiếp tục vòng lặp tự chủ: lấy 3 mục từ P15_100_VAN_DE_va_Y_TUONG.md, làm KỸ từng cái + test + build.
- **Impact VFX theo kind** (`SkillVfx.impact` overload nhận `Skill.Kind`): trước mọi skill dùng cùng ring đồng tâm → nay NOVA=ring rộng+dome, BEAM=star3D+shoot, ZONE=runes+residualAura, PROJECTILE=nổ+shatter, SLAM/CONE=swordSlash, DASH=line+cloud, BUFF/HEAL/TAUNT/STORM=ring+torus. Người chơi phân biệt được loại chiêu khi nhìn hiệu ứng.
- **GUI tộc hiện cấp** (`RaceManager.raceXp/levelProgress` + RaceGui): tộc đang dùng giờ hiện "Cấp tộc: X/5 · XP: N" + thanh tiến độ █/░. Trước đây không hiện cấp → không biết tộc lên cấp mấy.
- **Dash afterimage trail** (`SkillEngine.dash`): particle bám theo người lướt (6 vệt × bounded), tạo cảm giác lướt nhanh để lại tàn ảnh.
- **JUnit 248/248 (0 fail, +4 P16VfxAndRaceTest), GameTest 33/33.** Candidate STAGING/P16_20261222/…P16_20261222.jar SHA-256 B602029E…945 (1,077,412 B) — cài QA. Primary không đụng (38A6EAE4…A661). Checkpoint BACKUPS/P16_IMPACT_RACE_DASH_20261222/PRE (209 file).

## 2026-12-22 — P15: VFX chữ ký theo tướng + vòng kiểm 10 lần + tài liệu 100 mục
- Yêu cầu chủ dự án: tự làm hoạt động, tự đặt 100 mục tiêu/vấn đề/câu hỏi/ý tưởng/..., học và làm xịn hơn, kiểm đi kiểm lại 10 lần.
- **VFX chữ ký theo tướng** (`SkillVfx.castSignature` — MỚI): trước đây mọi tướng tung chiêu cùng MỘT vòng tròn → không nhận diện được. Nay 10 tướng có "dáng" particle riêng (Ngộ Không helix kép, Bát Giới column+ring, Thái Thượng khói xoắn, Dương Ngọc Hoàn sakura, Phi Thiên lụa+orbital, Như Lai runes+sen, Bạch Cốt soul spiral, Hằng Ma flame column, Lục Nhĩ vortex, Đường Tam Tạng ring+runes). Dùng Fx bounded (không phá TPS). Nối vào cast() thật.
- **Vòng kiểm 10 lần**: chạy `gradlew build` 10 lần liên tiếp → 10/10 PASS (exit=0, build+gametest), không flaky/regression. Log: TEST_RESULTS/P15_X10/run_1..10.log.
- **Tài liệu 100 mục**: DOCUMENTATION/P15_100_VAN_DE_va_Y_TUONG.md — 100 vấn đề + 100 ý tưởng + 100 kỹ thuật code, MỖI mục trích từ code thật/API đã verify (không bịa), có đánh dấu [Đã-sửa]/[P15]/[P16+].
- **JUnit 244/244 (0 fail, +3 SkillVfxSignatureTest), GameTest 33/33.** Candidate STAGING/P15_20261222/…P15_20261222.jar SHA-256 56A893D6…B38 (1,074,861 B) — cài QA. Primary không đụng (38A6EAE4…A661). Checkpoint BACKUPS/P15_VFX_POLISH_20261222/PRE (208 file).
- TRUNG THỰC: "100 mục" là DANH MỤC có thật, không phải 100 thứ đã làm xong. Làm 100 thứ cùng lúc = nông (chủ dự án đã cảnh báo). Mỗi mục P16+ làm kỹ + test + kiểm 10 lần.

## 2026-12-22 — P14: SGui → VanillaMenu cho NPC trade + NPC quest (vanilla-compat)
- Tiếp P13: chuyển 2 GUI player-facing quan trọng nhất còn dùng SGui sang VanillaMenu (chest thuần — khách vanilla Radmin LAN KHÔNG thấy SGui, đây là lỗi vanilla-compat lớn nhất còn sót).
- **NpcTradeGui.openTrade + openNpcShopGui**: SGui → VanillaMenu. Logic giao dịch atomic (kiểm đủ tiền/item/chỗ → trừ → trao, audit P0) giữ nguyên 100%, tách executeTrade/doShopTrade rõ ràng. Áp design system (khung + góc amethyst + banner người chơi).
- **NpcQuestManager.openGui**: SGui → VanillaMenu. Nhận/nhận thưởng nhiệm vụ giữ nguyên (atomic, synchronized trong claimQuest).
- Kết quả: mọi GUI người chơi dùng hằng ngày (help/hero/race/trade/quest/daily/clan/dailyreward) giờ đều là vanilla chest — không còn phụ thuộc mod client.
- **JUnit 241/241 (0 fail), GameTest 33/33.** Candidate STAGING/P14_20261222/…P14_20261222.jar SHA-256 B7AB83E0…DD60 (1,073,351 B) — cài QA. Primary không đụng (38A6EAE4…A661).
- CHƯA (trung thực): RpgGuis/MarketGuis (shop/auction) còn SGui một phần (legacy, người chơi ít dùng hơn trade/quest); ảnh visual cần chủ dự án chụp; map đẹp; mannequin NPC.

## 2026-12-22 — P13: VFX MÔ HÌNH MỌI TƯỚNG + GUI DESIGN SYSTEM (tập trung THỊ GIÁC)
- Phản hồi "vẫn 1đ": P12 sửa lỗi ẩn (sidebar/dedup/flaky) nhưng cái chủ dự án NHÌN THẤY vẫn cũ. P13 làm 2 thứ nhìn thấy được.
- **Mô hình voxel cho MỌI tướng khi ult** (HeroVfxModels — MỚI): trước chỉ 2/10 tướng có mô hình (Ngộ Không, Như Lai), 8 tướng còn lại chỉ particle → "VFX 0/10, phải có mô hình". Nay 10/10 tướng có signature voxel riêng (chùy Bát Giới, vortex Lục Nhĩ, xương Bạch Cốt, lò Bát Quái Thái Thượng, lụa Phi Thiên, kim cô Đường Tam Tạng, hoa Dương Ngọc Hoàn, lửa Hằng Ma, bàn tay Như Lai, gậy Ngộ Không). Spawn qua DisplayEngine (BlockDisplay, TTL+budget). Nối vào UltimateEngine.cast.
- **GUI design system đồng bộ** (VanillaGuiKit): corners (góc amethyst) + playerBanner (đầu người chơi + tên + tướng + cảnh giới) + applyDesign (khung+dải+góc+banner). Áp cho Help/Hero/Race — hết "gui cùi, nền trống".
- **JUnit 241/241 (0 fail, +8 test), GameTest 33/33.** Candidate STAGING/P13_20261222/…P13_20261222.jar SHA-256 1965A877…9F912 (1,073,481 B) — cài QA. Primary không đụng (38A6EAE4…A661). Checkpoint BACKUPS/P13_VISUAL_20261222/PRE (205 file).
- CHƯA (trung thực): ảnh visual cần chủ dự án chụp; map đẹp; mannequin NPC; SGui→vanilla.

## 2026-12-22 — P12: VFX + GUI + NPC + TRADE + COOLDOWN (nâng chất lượng thực sự)
- Bàn giao: HANDOVER_PROMPT_P12.md → trả lời 100 câu (P12_ANSWERS.md) → báo cáo (WAVE_P12_VFX_GUI_NPC_REPORT.md).
- Sidebar score VÔ HÌNH (gốc "chưa có score"): holder #tntd_ bị vanilla ẩn (ScoreboardEntry.hidden()=owner.startsWith("#")). Đổi tntd_row_. +ScoreboardRowNamingTest.
- VFX tướng: SkillVfx (tier F→SSS) là code chết → nối vào cast thật + impact theo tier.
- Cooldown item: set ItemCooldownManager khi cast → vanilla vẽ vòng sweep.
- tellraw spam: TntdChat dedup cùng nội dung 2.5s. +TntdChatDedupTest.
- Trade item: nguyên liệu TỰ ĐẾM từ túi (bỏ nạp tay) + 8 công thức theo realm. +CraftTradeRecipeTest.
- NPC: villager bị sét → PHÙ THỦY (witch), giữ tag+tên+config. +WitchConversionTest.
- GUI đầu người chơi: TntdHeads (PROFILE component) trong help + hero GUI.
- Font smallcaps: resource pack font tự sinh (PNG deterministic). +HeadsAndFontPackTest.
- Display leak: TTL sweep (DisplayEngine.setExpiry/sweepExpired). +DisplayTtlSweepTest.
- Flaky test: retry backoff trong AtomicJsonFile. +AtomicJsonFileRetryTest.
- JUnit 233/233 (0 fail, +24 test), GameTest 33/33, headless Done 0.321s 0 ERROR.
  Candidate STAGING/P12_20261222/ThieuNienTayDu-1.0.0-P12_20261222.jar SHA-256 E43EEC4B…6C8A4 (1,065,164 B) — cài QA. Primary không đụng (38A6EAE4…A661).

## 2026-12-22 — P10: THIÊN MỆNH BÀI (Destiny Card) — hệ thống sáng tạo mới
- Mỗi ngày rút 3 lá định mệnh, chọn 1 lá → phúc lành trong ngày (8 loại: +XP, +tiền, regen,
  speed, resistance, luck, strength, haste). Khoá trong ngày, làm mới theo ngày UTC.
- `DestinyCardManager` (MỚI): rút 3 lá deterministic theo (uuid, ngày), chọn 1, hiệu lực theo
  ngày, lưu JSON atomic, `applyBuff` + `claimEconomic`. `DestinyCardGui` (MỚI, 54 ô vanilla).
- Lệnh `/destiny`; nối init/tick; help cập nhật; `DestinyCardManagerTest` 5 JUnit.
- **JUnit 203/203 (42 suite), GameTest 33/33**; candidate
  `STAGING/P10_20261222/ThieuNienTayDu-1.0.0-P10_20261222.jar`
  SHA-256 `C66C69CB4C27AE177698985E1A547899A40246C3D4C9A30C0F02519E2BAAC1BA` (1,054,937 B) — cài QA.
  Primary không đụng (`38A6EAE4…`).
## 2026-12-21 — PHIÊN P9 SERVER POLISH (jail/mute, lệnh chuẩn, hero GUI, trade 54ô, panel, bảo vệ)
- **Bỏ tiền tố `tntd`** → lệnh TÊN CHUẨN: `/home /sethome /delhome /homes /rtp /race /sec /tgive`;
  `/reload` bỏ (trùng vanilla + thân idempotent). Cần `essential_commands` tắt
  `enable_home`/`enable_rtp` (đã tắt ở QA, backup `.bak_p9_*`; **primary chưa**).
- **JAIL + MUTE** thật: `PunishmentManager` (thời hạn/vĩnh viễn, JSON, leash+expire), hook
  chat/command, lệnh `/jail /unjail /mute /unmute`; `PunishmentManagerTest` 7 JUnit.
- **Hero GUI vanilla** `VanillaHeroGui` — sửa lỗi "không thể đổi tướng" (đổi có phí $2500).
- **Trade 54ô crafting** `VanillaCraftTradeGui` — `/npctrade` nhiều nguyên liệu, ô KẾT QUẢ rõ ràng.
- **Bảng quản trị** `/panel` (5 tab) + `/perm op|deop|info` + LuckPerms read-only (`PermReflect`).
- **Bảo vệ**: mixin chặn nổ (`ExplosionBehaviorMixin`) + chặn ném đồ (`ServerPlayerEntityDropMixin`)
  + `SafeZoneManager.canDrop`; verify applied trong gameTest log.
- **Mod audit** `PROTECTION_MODS_AUDIT_P9.md` (7 giữ / 4 xem xét tắt, chưa tắt).
- **Test:** `gradlew build` SUCCESS 25s — JUnit **196/196**, GameTest **24/24**, PermissionAudit PASSED.
- **Candidate:** `STAGING/P9_20261221/ThieuNienTayDu-1.0.0-P9_20261221.jar`
  SHA-256 `3F2A7A17C3632B78D627F971F694ADD69DE4D0DFA2F7513F1792520D5ED33CB9` (1,037,996 B) — cài QA.
  Primary không đụng (`38A6EAE4…`). Checkpoint `BACKUPS/P9_CMD_DROP_TNTD_20261221/PRE` (178 file).
- **Báo cáo:** `WAVE_P9_SERVER_POLISH.md`, kế hoạch `ROADMAP_P9_SERVER_POLISH.md`.

## 2026-12-20 — PHIÊN P8 (sửa xung đột tên lệnh TNTD ↔ mod/vanilla)
- **Chứng minh:** brigadier `CommandNode.addChild` (javap) gộp node khi trùng tên: `existing.command = new.command`,
  gộp children, `requires()` giữ của bản trước. Thí nghiệm sống: đăng ký trùng không ném lỗi, `/trade` thắng theo thứ tự.
- **Đụng tên:** `trade` (mod trade-1.4.2), `home/rtp` (essential_commands, level-2 gate), `lp` (LuckPerms),
  `reload` (vanilla `ReloadCommand`), `/hero` trùng nội bộ (HeroCommands + ModCommands), Aura alias đè `stats`/`kynang`.
- **Sửa:** `/trade`→`/npctrade`; `/home /sethome /delhome /homes`→`/tntdhome /tntdsethome /tntddelhome /tntdhomes`;
  `/rtp`→`/tntdrtp`; `/reload`→`/tntdreload`; bỏ `/lp` (giữ `/kho`); hợp nhất `/hero` (giữ `reset` admin-only);
  Aura bỏ alias `stats`/`kynang`; help/tip trỏ tên mới + bỏ lệnh ma `/skillkit`, `/diemdanh`;
  CombatTag chặn thêm `tntdhome/tntdsethome/tntdrtp`; `PermissionAuditTest` sửa đường dẫn chết (luôn SKIP).
- **Test:** `clean build` SUCCESS 40s — JUnit **183/183** (39 suite, +9 `CommandCollisionContractTest`),
  GameTest **24/24** (+1 `CommandTreeGameTests` dựng dispatcher thật). `PermissionAuditTest`: ALL PASSED, 0 SKIP.
- **Candidate:** `STAGING/P8_20261220/ThieuNienTayDu-1.0.0-P8_20261220.jar`
  SHA-256 `980A2E903CA34EEEC95A289E12EECC3D6B50B01CE750D1B1734875DBF4A6534E` (987,814 B) — cài QA
  `TNTD_MapMoi_20261217` (P6B `.P6B_438C4F3E.bak`). Primary không đụng (`38A6EAE4…`).
- **Checkpoint:** `BACKUPS/P8_COMMAND_COLLISION_20261220-2235/PRE` (181 file).
- **Báo cáo:** `DOCUMENTATION/WAVE_P8_COMMAND_COLLISION.md`. Còn mở: runtime client (BLK-12/BLK-14); `day/night/fly/...` vẫn trùng essential (cả hai gate level 2).

## 2026-12-20 — PHIÊN P6-QA (chứng thực wave GUI/HUD + sửa build đỏ + đóng mod manifest)
- **Đảo ngược kết luận sai của chính phiên này (bằng bytecode):** JavaDoc `ScoreboardManager.plain()`
  từng ghi "client 1.21.11 in thô `§`". `javap` JAR Minecraft 1.21.11 cho thấy
  `TextVisitFactory.visitFormatted` (`sipush 167` = U+00A7 + `Formatting.byCode`) được
  `TextHandler` gọi 5 lần trong đường render ⇒ **`§` vẫn parse thành màu**. Vậy 760 dòng
  `Text.literal("§…")`/51 file KHÔNG phải bug → không cải tạo. JavaDoc viết lại đúng lý do
  (giữ palette làm nguồn màu duy nhất). Hex `&#RRGGBB` (vanilla không parse) chỉ còn 2 tham
  chiếu trong test/doc. Bằng chứng: `TEST_RESULTS/P7_SECTION_BYTESCODE_EVIDENCE.txt`.
  Build lại cho JAR **y hệt bit** `438C4F3E…` ⇒ JavaDoc không vào bytecode, build tái lập được.
- **⚠ Giới hạn tool:** model phiên này không đọc được ảnh (`read_files` báo
  `Current model does not support image input`) ⇒ không tự xem ảnh 19/12 lẫn ảnh mới; BLK-12
  bắt buộc owner hoặc model có vision.
- **Xác minh wave P7 (19/12, `P7_CODE_CLEANUP_REPORT.md`):** `RANK_NAMES` (`§7Phàm`/`§dĐịa`,
  không trùng "Thổ"), `DMG_BONUS` tăng chặt, BossManager 13 loại boss + BossBar 128 block,
  KiepNanEngine 81 wing — **đã nằm trong source hiện tại**. Lưu ý hồ sơ: candidate
  `prompt7-rc1` (`AC059E88`, 860,304 B) mà báo cáo P7 ghi là STAGED **không còn trên đĩa**;
  STAGING chỉ còn `prompt7-rc7` (`A14BF1BC`, 882,085 B) cùng bậc thang P2→P5 ngày 20/12.
- **Phát hiện resume:** wave P6 GUI/HUD (source 20/12 10:41–13:09: `TntdPalette`, `TntdGlyphs`,
  `GuiDesignSystemTest`, ActionBar/Scoreboard/BossManager + 17 file GUI) đã build `FCFD9756`
  và cài vào QA instance nhưng **chưa chạy GameTest, không candidate, không báo cáo**.
- **FIX CRITICAL (P6-QA-1):** `AntiBotEngine` (nối vào JOIN từ Wave 11) kick mock player của
  Fabric GameTest (`test-mock-player` chứa `-` → INVALID_NAME; IP rỗng → "unknown") khiến
  `:runGameTest` và toàn bộ `gradlew build` ĐỎ từ 19/12 (test boss fail). Thêm
  `TEST_HARNESS_PREFIX`/`isTestHarness()` bypass trong `AntiBotEngine.evaluateJoin` +
  `TntdSecurityBridge` JOIN; test mới chứng minh harness được cho qua mà tên thật vẫn bị chặn.
- **Kết quả:** GameTest **20/20 pass** (trước: 19/20 fail 1), JUnit **174/174** (38 suite),
  `gradlew clean build` BUILD SUCCESSFUL 1m16s, headless `runServer` `Done (1.125s)` 0 ERROR.
- **P6-QA-2 — HUD chưa từng được test:** `ActionBarManager.tick`/`ScoreboardManager.tick` nuốt
  mọi `Throwable` ⇒ HUD hỏng vẫn build xanh. Tách `buildBar`/`buildContent`/`update`
  package-visible (không đổi hành vi) + **`gametest/HudVisualGameTests.java` (MỚI, 3 GameTest)**:
  ActionBar đọc được ở mọi trạng thái máu/nộ/tag (`maxHp=0` không chia 0, luôn 5 ô thanh đo,
  ≤100 ký tự); sidebar ≤ **15 dòng** trần client + font-safe + **tên cảnh giới theo BẬC** (khoá
  regression `getRankName(xp)`); `update()` ×3 không ném (khoá objective tạo lại từng làm văng
  client ở `bc40f03`). **SELF-CHECK:** lần đầu fail do **test sai** (so chuỗi đã strip `§` với
  `"§7Phàm"` chưa strip) — sửa test, **không bẻ production**. → **GameTest 23/23**.
- **Candidate cuối phiên:** `STAGING/P6_20261220/ThieuNienTayDu-1.0.0-P6B_20261220.jar` SHA-256
  `438C4F3E1D77F96974A29AE3638EF6440B81A2E074CDE0D760F52EB38591E664` (985,319 B) — **đang nằm
  trong QA** `TNTD_MapMoi_20261217`. Bản trung gian `EAA527B0…AD334` (980,186 B) vẫn giữ trong
  STAGING. Primary không đụng (`38A6EAE4…`).
- **Mod manifest (BLK-13, QA + primary):** `SCRIPTS/build_mod_manifest.ps1` +
  `DOCUMENTATION/QA_MODMANIFEST_MAPMOI_20261220.csv` (**77 file** = 66 bật + 11 disable) và
  `DOCUMENTATION/PRIMARY_MODMANIFEST_20261220.csv` (**80 file** = 70 bật + 10 disable — khớp ghi
  nhận lịch sử). 12 cột; 0 trùng mod_id, 0 thiếu metadata, 0 REVIEW. (Bản nháp đầu lọc `*.jar`
  nên bỏ sót file `.disabled` → đã sửa script, hiệu đính số liệu.)
  Flag 4 mod trùng chức năng TNTD (`antilog`, `phongcheckprofiles`,
  `noobtrade`, `trade`) + nghi vấn `essential_commands` đè `/home` (chưa có bằng chứng runtime).
- **Báo cáo:** `DOCUMENTATION/WAVE_P6_GUI_VISUAL_AND_GAMETEST_FIX.md`.
  Checkpoint: `BACKUPS/P6_QA_FIX_20261220-161128/PRE` (174 file + SHA manifest).
- **Chưa kiểm chứng:** ảnh client HUD/GUI/boss (BLK-12), glyph/contrast trên client thật,
  xung đột lệnh/GUI do 4 mod overlap, LAN 2 máy (BLK-07/09).

## 2026-12-19 — PROMPT 4 (gameplay polish + persistence parity + cumulative report)

- RaceManager.cast: apply effect trước, charge mana+cooldown sau (parity SkillEngine);
  race cooldown persist qua RaceStore (`cd`, tương thích file cũ); RaceCastCooldownTest mới;
  GameTest race đổi semantics (cooldown sống qua disconnect — anti-abuse).
- NpcTradeGui.saveOffers + TradeEditorGui → AtomicJsonFile (hết FileWriter trong player-data
  path); dọn import thừa HomeWarpManager/PvPManager.
- Audit 150+ lệnh: mọi tham chiếu lệnh trong text người chơi hợp lệ.
- `clean build`: JUnit 141/141, GameTest 14/14. Candidate STAGING/…prompt4-rc1.jar
  (683FFA22…, 848,915 B). Checkpoint BACKUPS/PROMPT4_20261219-121817. QA profile nâng lên.
- Report: DOCUMENTATION/TNTD_CUMULATIVE_PROMPT1_TO_4.md.

## 2026-12-19 — PROMPT 3 (resume + certify; không sửa source mới)
- Verify bằng hash: phiên ngắt PROMPT4 (06:52–07:12) đã sửa 12 file + thêm 1 test; candidate
  `3DDF6B27…` (build/libs) khớp source. Chạy lại `clean build`: SUCCESS, JUnit 139/139,
  GameTest 14/14, hash tái lập → wave mana/atomic-config/quest-chain được công nhận.
- Candidate mới stage: `STAGING/ThieuNienTayDu-1.0.0-prompt3-rc1.jar` (3DDF6B27…, 848,270 B).
- Checkpoint: `BACKUPS/PROMPT3_20261219-20261219-115941/PRE`. QA profile TNTD_P2_QA_20261219
  nâng mods lên candidate (prompt2 giữ .bak_prompt2). Report: PROMPT3_RESUME_VISUAL_QA.md.
- BLK-06 RESOLVED (env đã clear cả 3 scope); thêm BLK-11 (/time set cần cheats) và BLK-12
  (runtime QA client chờ Prompt 4).

## 2026-12-19 — PROMPT 2: independent audit + onboarding/perf/heart-HUD runtime QA

Report: `DOCUMENTATION/PROMPT2_AUDIT_FIX_QA_REPORT.md`.

### Prompt 1 regressions found and fixed
- **P0**: `VanillaMenu` passed `rows=0` to `GenericContainerScreenHandler` -> ZERO container slots (every migrated GUI broken). Fixed to `rows`; 2 new GameTests (`VanillaMenuGameTests`).
- **P1**: heart-pack server started on first tick AFTER first JOIN -> pack never sent on first join. Fixed by `ensureServerInit()` shared by tick + JOIN.
- **P1**: `RealmInteriorBaker.readManifestAnchors` leaked a reader every tick; NPC maintenance every tick caused ~20s server stalls (`Can't keep up` up to 11.3s). Fixed: try-with-resources + 100-tick cadence -> re-run 0 stalls.
- **P1**: join chat flood (quest + pet + welcome + drop-chest + boss in 1s). Fixed: welcome panel first, story_arrive +4s, pet +4.5s, boss/chest first cycle at init -> re-run 10 lines, no boss/chest.

### Verified with real clients
- Candidate in singleplayer copy: first-join flow ok, 0 stalls (screenshots `TEST_RESULTS/P2_QA_20261219`).
- **Vanilla client (fabric-api only, NO TNTD jar) on dedicated server**: resource-pack prompt shown; with `acceptTextures=1` pack downloaded (14,252 B) and reload list contains `server/00000000/7a1e7d2c-...`; **HUD heart pixels 0** vs control 13.
- Primary TNTD `38A6EAE4`, TntdBackup `8E494DF3`, original world (63 files) untouched.

### Artifacts
- JUnit 135/135, GameTest 14/14, clean build OK; JAR 847,247 B SHA `3D311C5C74EAFE3B1E239B27EDF0CDE5449034029A792CB4B34A0779FB8FF214`.
- Candidate: `STAGING/ThieuNienTayDu-1.0.0-prompt2-rc1.jar` (same hash).
- PRE `BACKUPS/PROMPT2_20261219-022402/PRE`, POST `BACKUPS/PROMPT2_20261219-040241/POST`.
- QA profiles: `TNTD_P2_QA_20261219`, `TNTD_P2_VANILLA_QA_20261219` (copies); worlds `TNTD_P2_QA_WORLD`, `run/world_p2_srv` (copies).

### Still open
- Owner: clear User env `TNTD_WORLD_BAKE`; manual accept of the vanilla pack prompt; remote pack URL (`-Dtntd.heartPackUrl`); VFX/map visual QA not re-run.

## 2026-12-19 — PROMPT 1: audit + direct fixes (source workspace, candidate staged)

Full report: `DOCUMENTATION/PROMPT1_AUDIT_AND_FIX_REPORT.md` (A–K).

### P0/P1 fixes implemented (source, tested, NOT installed)
- **P0 `VanillaMenu`**: handler now installed via `openHandledScreen(SimpleNamedScreenHandlerFactory)`
  (vanilla assigns syncId + sets currentScreenHandler). Before: hand-made `OpenScreenS2CPacket` reusing
  `playerScreenHandler.syncId` + handler never installed → every vanilla-menu click hit the player inventory.
  Clicks consumed in `onSlotClick` (rate-limited 150ms), cleared in `onClosed`.
- **P0 `/lp` personal chest**: was RAM-only (`HashMap`) → items lost on restart. Now `PersonalChestStore`
  (atomic JSON, full ItemStack components, listener + periodic/on-stop flush).
- **P1 cooldowns**: `SkillEngine.onDisconnect` did `CD.remove` → relog cancelled all cooldowns. Now
  `SkillCooldownStore` (world data `tntd_cooldowns.json`), restored on join, flushed on disconnect/stop/10s.
- **P1 join health + combat-logout**: `CombatLogoutPolicy` full-heals on join after `updateStats`; a player
  tagged by damage within 60s keeps clamped health + 10s weakness/slowness (tag persisted in `tntd_combat.json`,
  survives restart/crash; cleared on respawn). Admin (permission level 2) bypass is audit-logged.
- **P1 newbie dead-ends**: `/chonnghe` alias registered (quest + hub sign referenced it); tutorial step 0 (welcome
  + clickable button) now shown on join (`TutorialManager.resumeOnJoin`); tutorial tips fixed to real commands.
- **P1 `/hero reset`**: now admin-only (was wiping all XP free and dodging the $2,500 switch fee).
- **P1 `/rtp`**: `setPosition` → `teleport(...)` (client synced) + 15s per-player cooldown (cleaned on disconnect).
- **Req C heart HUD**: `HeartHudPack` (transparent 9×9 sprites for all 47 vanilla heart sprites + 1.21.11
  `pack.mcmeta` 75/75) + `HeartHudPackService` (per-player `ResourcePackSendS2CPacket` from loopback HTTP host;
  admins get `ResourcePackRemove`). ActionBar HP now ticks all dimensions and shows absorption.
- **P2**: P13 reconcile log no longer every tick; SGui bumped `1.6.0+1.21` → `1.12.0+1.21.11` (exact MC match).

### Tests / artifacts
- JUnit **135/135** (was 115; +20 incl. 12 new this pass), GameTest **12/12** (`All 12 required tests passed`).
- `gradlew clean build` (TNTD_WORLD_BAKE cleared in child): BUILD SUCCESSFUL; JAR 844,221 B, 246 entries,
  `META-INF/jars/sgui-1.12.0+1.21.11.jar`.
- Staged candidate (NOT installed): `STAGING/ThieuNienTayDu-1.0.0-prompt1-rc1.jar` SHA-256
  `D71EB277EBC8B57C832DE03660D795C2F1923C83C62504FA6A051B7E9BCA284B`.
- PRE checkpoint: `BACKUPS/PROMPT1_20261219-003849/PRE/` (manifests only; originals untouched).
- Untouched verified: primary TNTD `38A6EAE4…A661`, TntdBackup `8E494DF3…DCE39`, all prior STAGING,
  original world (63 files), QA profile mods.

### Owner actions / blockers
- Clear User env var `TNTD_WORLD_BAKE=tam_gioi_slice` (forces a bake + server stop on launch).
- Remote/LAN heart pack: host the zip and set `-Dtntd.heartPackUrl=<url>`; loopback only works same-machine.
- Client-runtime verification of menu clicks / hidden hearts / ActionBar / relog cooldown = NOT-TESTED.
- Not fixed: non-atomic `FileWriter` saves in several config managers (P1-9); skill mana-cost gap; join message pile-up.

## 2026-12-17 — P13 STAGE 2 COMPLETE (Unified Release + Instance Integration)

### Source consolidation + unified build
- Verify Stage 1 handover vs source thực tế (GUI routing, NPC reconcileP13, backup guard) — khớp, không conflict.
- Unified build từ source hợp nhất: BUILD SUCCESSFUL 20s, JUnit 67/67, GameTest sạch.
- `RELEASES/ThieuNienTayDu-1.0.0-P13-unified-rc1.jar` 797,597B SHA `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`. Metadata + classes verified.

### Instance integration (1.21.11(1)) — có backup, không phá mod khác
- Pre-install backup TNTD intermediate (CC9427E4) + mods manifest → `BACKUPS/MODS_PRE_UNIFIED_20261217-221721/`.
- Thay đúng TNTD intermediate JAR bằng unified P13. KHÔNG update mod khác.
- Kết quả: 70 jar active + 10 disabled; TNTD SHA 38A6EAE4 (match); TntdBackup P2 SHA 8E494DF3 (match); **0 duplicate mod ID (70 unique)**.
- Backup P2 rebuild từ source: SHA match P2, 11/11 unit test.

### World + network
- TNTD_RADMIN_WORLD snapshot trước thay đổi → `BACKUPS/WORLDS/...pre_unified_20261217-221808/` (63 files). 14 NPC (9 stableKey + 5 legacy, 0 dup).
- Radmin re-verify: adapter Up, IP 26.246.145.51/8 vẫn đúng, route OK, self-ping 0% loss. Firewall 3 profile tắt (trạng thái có sẵn, không tự sửa).

### Final report
- `DOCUMENTATION/TNTD_P13_STAGE_1_2_FINAL_REPORT.md` (PART A-H) gộp cả Stage 1 + Stage 2. Quality 86/100.
- **FULL ACCEPTANCE KHÔNG đánh dấu** — gate runtime host / vanilla peer / map visual / backup runtime còn external/owner-required.

### Safety
P12 intact (27D629E4…), Original World không đụng, candidate cũ không xóa, 0 Minecraft process, không tự launch GUI, không mở thêm client.

## 2026-12-17 — P13 STAGE 1 COMPLETE (Vanilla GUI Migration)

### Migrated player-facing GUIs (SGui → vanilla VanillaMenu), legacy SGui kept private
- RaceGui.open → vanilla race selection (8 tộc, choose server-side).
- TutorialManager.openTutorialGui → vanilla tutorial (5 bước, progress persist, nav prev/next, tips toggle, reopen/reconnect safe, completion không khóa gameplay).
- ClanManager.openGui → vanilla read-only overview (mutations qua commands server-side).
- DailyQuestManager.openGui → vanilla read-only progress (5 quest/ngày, auto-claim server-side, anti-dup via completed set + ensureToday reset).
- MarketGuis.openDailyReward → vanilla claim (claimDaily server-side, anti-double-claim).
- (Trước đó cùng phiên: Help, Shop, NPC Trade, Quest NPC đã migrate.)

### Consolidated build/test (Stage 1)
- Full `gradlew build`: BUILD SUCCESSFUL 27s (compile + test + remapJar + runGameTest).
- JUnit 67/67 PASS, 0 failures. GameTest 9 chạy sạch (server shut down không lỗi).
- Stage 1 candidate JAR: `RELEASES/ThieuNienTayDu-1.0.0-P13-stage1.jar` 797,597B SHA `38A6EAE4653030F82E4D3EB1B812A65CC1C16776EFAF739251DF60B06256A661`.

### Admin GUIs — Stage 2 backlog (S2-01)
ItemEdit/NpcTradeAdmin/TradeEditor: đã có permission check server-side; reimplement vanilla cần thiết kế kỹ + test riêng → để Stage 2. SGui dependency chưa remove (còn admin/legacy dùng — đúng §8).

### Handover docs (Stage 2)
STAGE_1_COMPLETION_REPORT.md, STAGE_2_HANDOVER.md, STAGE_2_BLOCKER_REGISTER.md, STAGE_2_SOURCE_MANIFEST.csv. NEXT_ACTION + STATE + LEDGER cập nhật.

### Safety
P12 intact (27D629E4…), Original World không đụng, instance 70+10 không đổi, 0 Minecraft process, không cài candidate vào instance.

## 2026-12-17 — P13 Vanilla GUI Engine (BLK-04 partial)

### New vanilla GUI engine (no SGui, no custom ScreenHandlerType, no custom packets)
- `gui/VanillaMenu.java`: foundation — GenericContainerScreenHandler (GENERIC_9X1..6) + OpenScreenS2CPacket; subclass onSlotClick consumes all clicks server-side (items never move); anti-spam rate-limit 150ms; cleanup on disconnect.
- `gui/VanillaTradeGui.java`: shop/trade chest menu — offers, price/stock lore, pagination (45/page), balance, buy via atomic ShopManager.buyItem (TransactionJournal).
- `gui/VanillaHelpGui.java`: Help Center chest menu — 14 topics, navigation, player-only content.

### Wiring (legacy SGui bypassed, retained for reference)
- `RpgGuis.openHelpGui` → VanillaHelpGui (legacy SGui kept as private openHelpGuiLegacySGui).
- `MarketCommands /shop` → VanillaTradeGui (legacy MarketGuis.openShop retained).
- `ModEvents` DISCONNECT → VanillaMenu.closeFor (no state leak).

### Build/test (evidence thật)
- compileJava PASS từng bước; full `gradlew build` BUILD SUCCESSFUL 59s; GameTest "All 9 required tests passed"; JUnit 67/67 (regression sạch).
- Inventory: 13 class SGui refs; player-facing HIGH (Help/Shop) đã MIGRATED; còn Pending: NpcTradeGui click-path, Tutorial, Race, Clan, DailyQuest, NpcQuest, admin GUIs.

### Status
- BLK-04 PARTIAL: engine + 2 GUI player-facing chính (Help, Shop) đã vanilla. SGui dependency CHƯA remove hoàn toàn (còn module dùng) — đúng §8 (không xóa khi còn thành phần hợp lệ dùng).
- VANILLA RUNTIME: CHƯA verify (cần vanilla peer thật) — đánh dấu VANILLA LIVE TEST REQUIRED.

### P13 GUI continuation (cùng phiên)
- Thêm `VanillaMenu.openInfoMenu` (dialogue book vanilla).
- MIGRATED thêm: `RpgGuis.openNpcTradeGui` → VanillaTradeGui (click NPC trade); `RpgGuis.openQuestNpcGui` → vanilla info menu (quest dialog). Legacy SGui giữ private.
- Build 2+3: BUILD SUCCESSFUL 47s/46s, GameTest 9/9, JUnit 67/67 regression sạch.
- Candidate: `RELEASES/ThieuNienTayDu-1.0.0-P13-vcandidate4.jar` 792,358B SHA `9A88744EAF24D9E2063207A2D21C142ABF5DE8DC9AEE1D908DD8BBDD5F64E5CA`.
- Player-facing đã vanilla: Help, Shop, NPC Trade, Quest NPC. Còn pending: Tutorial, Race, Clan, DailyQuest, admin GUIs.

## 2026-12-17 — P13: NPC Identity, Stable Key & Persistence Hardening (BLK-03)

### Root cause (đã điều tra, NPC_STABLE_ID_AUDIT.md)
- Interior NPC stableKey rỗng (spawn trước hệ key); hasNpcNamed so tên §code thô → duplicate; findByStableKey mù với key rỗng.

### Source changes (chỉ workspace copy PROJECTS/ThieuNienTayDu; source gốc KHÔNG sửa, git gốc giữ 92 dirty)
- MỚI: `npc/NpcIdentity.java` (key grammar tntd:v1:scope:role + translit VN + strip §), `npc/NpcTemplate.java`, `npc/NpcRegistry.java` (reconcile engine pure-Java).
- SỬA: `NpcManager.hasNpcNamed` → canonicalName; thêm `reconcileP13()` + P13_TEMPLATES.
- SỬA: `ModEvents` wire reconcileP13 mỗi tick (idempotent).

### Tests (evidence thật)
- JUnit 67/67 PASS (18 test NPC mới, 12/12 mục §4 + count invariant).
- GameTest "All 9 required tests passed". Full build SUCCESSFUL 1m5s.

### World migration (TNTD_RADMIN_WORLD, backup trước)
- Backfill 5/14 NPC → keys tntd:v1:*; 5 NPC không template giữ nguyên (không xóa); 0 dup key; 14→14.

### P13 candidate
- `RELEASES/ThieuNienTayDu-1.0.0-P13-npc-hardening.jar` 776,494B SHA `CF75489C51D2A96BC21CF45B42435A940C7612818A69CDD2A73C5BA57878D450`.
- KHÔNG thay P12, KHÔNG cài instance (chờ gate + owner runtime test).

## 2026-12-17 — PHASE 1 (Backup integration + Workspace migration + Instance integrity + Vanilla audit)

### Workspace migration
- Tạo `TNTD_WORKSPACE/` bên trong primary instance `1.21.11(1)\minecraft\` với 14 thư mục con (PROJECTS, WORLDS, DATAPACKS, RESOURCEPACKS, BACKUPS, STAGING, RELEASES, MOD_RESEARCH, DOCUMENTATION, REPORTS, LOGS, TEST_RESULTS, RECOVERY).
- Migrate source `TntdBackup` từ `Minecraft-Mods\01_PROJECTS\TntdBackup` → `TNTD_WORKSPACE\PROJECTS\TntdBackup` (robocopy, giữ bản gốc).
- Verify artifact SHA-256 `9CB02BA9…ECE3` khớp expected → copy vào RELEASES.

### Backup engine audit + fix (2 lỗi thật phát hiện)
- **FIX 1:** backup path đổi từ `gameDir/tntd_backups` → `gameDir/TNTD_WORKSPACE/BACKUPS/WORLDS/<world>` (theo yêu cầu §2).
- **FIX 2:** thêm recursive-backup guard — từ chối backup nếu backup root overlap world dir (`absRoot.startsWith(absWorld) || absWorld.startsWith(absRoot)`).
- Thêm 2 test audit: `backupRootIsOutsideWorldDir`, `restoreNeverOverwritesSourceWorldSilently`.
- Kết quả: **11/11 JUnit PASS** (build_audit2.log, XML tests=11 failures=0 errors=0).
- Build JAR P2: `TntdBackup-1.0.0.jar` 19,324B, SHA-256 `8E494DF3A0EB52A6804786540FE171580B4A28612ECE1939410E68B553FDCE39`.

### Instance integration (an toàn, có backup)
- Backup mods list + TNTD JAR cũ → `BACKUPS/MODS_20261217-013249/`.
- Cài `TntdBackup-1.0.0-P2.jar` → `mods/TntdBackup-1.0.0.jar` (SHA match, 70 JAR tổng, không dup mod ID).
- KHÔNG thay thế 69 mod khác, KHÔNG đụng TNTD intermediate JAR (vẫn CC9427E4).

### World prep
- Tạo `TNTD_RADMIN_WORLD` trong primary instance = copy từ `TNTD_QA_P12` (61 files, full hash verify 0 diff).
- Backup world mới → `BACKUPS/WORLDS/TNTD_RADMIN_WORLD_initial_<ts>/`.

### Vanilla client compatibility audit (source-level)
- Tài liệu `TNTD_VANILLA_AUDIT_PHASE1.md`: phân loại module A/B/C/D.
- Phát hiện: core gameplay = Class A (vanilla blocks, BossBar/Scoreboard, vanilla items, server commands). Custom packets có graceful degrade (`canSend()` guard). **1 điểm Class C: NPC Trade GUI dùng SGui** — cần redesign nếu muốn vanilla player mua bán NPC (chưa sửa, chỉ ghi nhận).
- KHÔNG có forced resource pack, KHÔNG có clientMod requirement.

### Radmin network (VERIFIED thực tế)
- Adapter Up, IP `26.246.145.51/8`, self-ping 0% loss, route 26.0.0.0/8 present.
- Firewall: cả 3 profile ĐANG TẮT (trạng thái có sẵn, không tự sửa) — ghi nhận rủi ro + đề xuất rule.
- Tài liệu `RADMIN_DEPLOYMENT.md` với quy trình host LAN cho owner.

### World NPC duplicate defect — FIX (world data)
- Phát hiện: `TNTD_RADMIN_WORLD` có 29 NPC nhưng nhiều trùng tên (Thương Nhân x3, Trọng Tài x3...) do NPC nội thất realm có `stableKey` trống → named-dup guard không chặn khi bake nhiều lần.
- Đã dedup an toàn (world đóng, có backup `.bak_dedup_...`): 29 → 14 NPC, 0 trùng, giữ đủ 10 NPC chuẩn + 4 NPC bổ sung.
- Source Java KHÔNG sửa (defect source-level vẫn OPEN cho world bake mới — cần owner duyệt fix NpcManager).
- Tài liệu: `REPORTS/WORLD_NPC_DUPLICATE_DEFECT.md`.

### Blocker thực sự (cần owner, không giả lập)
- Launch GUI Minecraft + chọn world + Open to LAN + vanilla peer thật join: cần tương tác owner (§6, §18, §21). Không chạy 2 client trên 1 máy.
- Runtime mod-load validation của tntd-backup: cần owner launch (không headless được).
