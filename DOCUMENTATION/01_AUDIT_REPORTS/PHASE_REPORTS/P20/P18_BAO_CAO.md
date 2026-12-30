# TNTD — BÁO CÁO P18 (mannequin + GUI vanilla đợt cuối + impact theo hướng)

Ngày: 2026-12-22 · Nguồn: HANDOVER_PROMPT_P18.md · Checkpoint: BACKUPS/P18_VFX_MARKET_MANNEQUIN_20261222/PRE (210 file + MANIFEST_SHA256)

## 1. Đã làm (3 mục, KỸ từng cái)

### Mục 2 — Mannequin NPC skin người chơi
- `NpcManager.spawnMannequinNpc(w, pos, type, name, skinOwnerUuid, stableKey)` — MỚI:
  - MannequinEntity (vanilla 1.21.5+, **javap verify** tồn tại trong
    `minecraft-merged-1.21.11-...yarn.1_21_11+build.4-v2.jar`: class
    `net.minecraft.entity.decoration.MannequinEntity` + `EntityType.MANNEQUIN`).
  - Skin: `entity.setComponent(DataComponentTypes.PROFILE, ProfileComponent.ofStatic(profile))`
    (bytecode `setApplicableComponent` xử lý PROFILE → `setMannequinProfile`, đã verify javap -c).
    Người online → lấy GameProfile thật từ PlayerManager (skin render ngay); offline →
    `new GameProfile(uuid, uuidStr)` (client tự resolve qua session server — cùng cơ chế
    TntdHeads P12 đã chạy tốt).
  - Giữ 100% hành vi NPC cũ: tag `tntd_npc`+`tntd_protected`+type + `tntd_mannequin`,
    invulnerable, silent, noGravity, custom name persist, NPCConfigManager
    (thêm field `skinOwnerUuid`, save + load backward-compatible), home position, NPC_WORLD,
    DisplayEngine quảng cáo KHÔNG đặt (để nhìn thấy người thật).
  - `respawn()` (ensureAllSpawned) giờ respawn lại ĐÚNG LOÀI mannequin khi config có
    skinOwnerUuid (migrate config + giữ dialogLines).
  - Quét NPC: helper `taggedNpcs(w, box)` theo TAG `tntd_npc` thay vì
    `getEntitiesByClass(VillagerEntity.class)` → count/nearest/remove/rename/tickNpc/
    ensureAllSpawned ĐỀU thấy mannequin (tránh bug NPC vô hình với hệ thống).
- Lệnh: `/spawnnpcmannequin [player|as <name>]` (skin chính mình hoặc người online),
  `/npc skin <uuid|tên>` (đổi skin mannequin gần nhất trong 8 ô), `/npc list` hiển thị skinOwner.

### Mục 3 — MarketGuis SGui → VanillaMenu
- `openAuction` / `openShop`: chest thuần 54 ô, design system (chrome + corners amethyst),
  mapping slot→listingId trong closure (không đoán theo tên nữa), phân trang giữ slot cũ
  (45/53/49/4), banner người chơi. Mua = logic `AuctionManager.purchase` /
  `ShopManager.buyItem` nguyên vẹn (server re-validate).
- XOÁ HẲN: `createGui` (SGui builder) + `openDailyRewardLegacySGui`. File KHÔNG còn import SGui.

### Mục 3 mở rộng (theo đúng tinh thần "RpgGuis... GUI player-facing cuối còn SGui")
- `RpgGuis.openSkills` (bảng chiêu — bấm ô chiêu THẬT SỰ cast được qua VanillaMenu listener),
  `openProfile`, `openRanks`, `openFx`: SGui → VanillaMenu, content y hệt
  (skillItem → skillStack cùng lore, rank bar, FX picker). GUI người chơi mở nhiều nhất.
- `AuraCommands.openGui` (/aura, /tuvi): SGui → VanillaMenu, số liệu giữ nguyên 100%.
- `TutorialManager`: XOÁ legacy SGui (openTutorialGuiLegacySGui + frame/closeButton SGui) —
  chỉ còn bản VanillaMenu P13.

### Mục 4 — Impact VFX theo hướng nhìn (SLAM/CONE/DASH)
- `SkillVfx.impact` overload `(…, kind, lookX, lookZ)` + `normalizeLookDir(lookX, lookZ)`
  (0,0 → fallback (1,0) giữ hành vi legacy). SLAM = swordSlash quạt hẹp 45° + vệt xung kích
  dọc hướng; CONE = quạt rộng 75°; DASH = line dọc hướng lướt. Trước đây tất cả cứng +X.
- `SkillEngine.run` truyền `p.getRotationVector()` thật (look.x, look.z).

## 2. Test + kiểm 10 lần (bằng chứng)
- Build đầu: TEST_RESULTS/P18_build1.log — BUILD SUCCESSFUL (exit=0), gồm GameTest.
- Vòng kiểm 10 lần: TEST_RESULTS/P18_x10_01..10.log — **10/10 BUILD SUCCESSFUL** (exit=0).
- JUnit: **248/248** (0 fail, 0 error) — tổng từ build/test-results/*.xml (54 file).
- GameTest: **33/33** — "All 33 required tests passed :)".
- Fix trong phiên: 2 file bị PowerShell ghi BOM (\ufeff) → chuyển UTF-8 no-BOM;
  `ServerCommandSource.sendMessage` (không nhận boolean) → đổi sang player.sendMessage;
  MannequinEntity KHÔNG kế thừa MobEntity → bỏ setPersistent/setAiDisabled (javap verify).

## 3. Candidate + cài QA
- Candidate: `STAGING/P18_20261222/ThieuNienTayDu-1.0.0-P18_20261222.jar`
  SHA-256 `07E12D0B26C4B03AFDD978FA7839CDB2F14C4E0A4630638D4D58933AF6066A65` (1,079,140 B)
  (SHA256.txt kèm).
- QA: đã copy vào `instances/TNTD_MapMoi_20261217/minecraft/mods/ThieuNienTayDu-1.0.0.jar`
  (hash khớp candidate). Bak cũ giữ nguyên + thêm `.P18_PREV_B602029E.bak`.
- Primary: KHÔNG đụng — verify `38A6EAE4…A661` (797,597 B) còn nguyên.

## 4. CHƯA làm / cần owner (trung thực)
- **Click-test trên server thật** cho mannequin: spawn, xem skin render, chuột phải mở GUI,
  đổi skin, respawn sau restart. Model không tự chạy client được.
- **Ảnh visual** (P12_SHOTLIST.md): cần chủ dự án chụp — GUI mới (shop/auction/profile/
  skills/aura), mannequin, SLAM/CONE theo hướng.
- **Map đẹp**: cần owner duyệt nguồn công trình hợp pháp + bake world QA.
- 4 mod overlap, BLK-07 peer LAN, primary enable_home/rtp — như trạng thái treo cũ.

## 5. Trung thực về phạm vi GUI vanilla (quan trọng cho phiên sau)
- GUI ĐÃ vanilla hoá 100% ở P18: help/hero/race/trade/quest-NPC/daily/dailyreward/clan/auction/shop/aura/skills/profile/ranks/fx/tutorial.
- VẪN CÒN SGui (P19+):
  - `RpgGuis.openQuestBookGui` (/quest) — SGui, người chơi dùng thường xuyên → ƯU TIÊN chuyển VanillaMenu.
  - `RpgGuis.openBossConfigGui` (admin) — SGui.
  - `RpgGuis.openPersonalChest` (/lp) + `openEnderChestGui` (/ec) — SGui dùng `setSlotRedirect` (Slot thật để kéo-thả item) — VanillaMenu hiện KHÔNG hỗ trợ Slot redirect → cần mở rộng engine hoặc giữ nguyên có lý do (ghi rõ ở đây để không "sửa ẩu").
  - `RpgGuis.openHeroPreview` (SGui) + `openHeroSelectLegacySGui` (private legacy, không ai gọi).
  - `NpcTradeAdminGui`, `TradeEditorGui`, `ItemEditGui`, `GuiFx.marquee` (dùng SimpleGui), `RaceGui`, `GuiStyle` — còn tham chiếu SGui.
  - `DailyQuestManager.openGui` + `ClanManager` GUI — kiểm ở P19.
- Mannequin: chưa click-test trên server thật (spawn/skin/GUI/respawn) — cần chủ dự án.
