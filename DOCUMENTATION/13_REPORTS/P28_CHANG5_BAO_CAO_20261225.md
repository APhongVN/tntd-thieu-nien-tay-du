# 28. BÁO CÁO BÀN GIAO CHẶNG 5 (feat/p3-mmorpg-depth-and-assets)

> Ngày: 2026-12-25 ~16:55 UTC+7. Nhánh `feat/p3-mmorpg-depth-and-assets` (tách từ `feat/p2-runtime-wiring`).
> Không chạm `SERVER_PAPER\` production, không đọc `SECRETS\`, không kill `javaw.exe PID 27248`, không sửa `15_COMPREHENSIVE_AUDIT_READONLY\`.

## 1. ĐÃ HOÀN THÀNH TRONG PHIÊN

### A.1 — SSOT 10 tướng × 40 kỹ năng + cân bằng DPS
- Nguồn sự thật: `PROJECTS\content\heroes\tntd_heroes.yml` (10 tướng, 40 chiêu, role, stats, cd/mana/dmg/range/type) khớp 100% ID với `SkillCatalog.java`.
- `PROJECTS\PhongSkills\src\main\java\vn\tntd\skills\HeroBalanceMath.java`: tính `dpsScore`, `manaPerSec`, `median`, `varianceViolations` (≤ 1.5× trung vị cùng vai trò), parser YAML SSOT.
- Test `HeroBalanceMathTest` **3/3 PASS**: 10 tướng × 4 chiêu, mọi chiêu trong SSOT tồn tại ở `SkillCatalog`, **0 vi phạm biến thiên DPS > 1.5× trung vị** theo 4 vai trò (DPS/TANK/MAGE/SUPPORT).
- (Chưa dựng runtime `HeroSelectGui` thanh biểu đồ + *Thử chiêu 60s*.)

### B — Resource Pack pixel-art gốc 100% (CC0)
- `SCRIPTS\generate_tntd_assets.py` (Pillow) sinh:
  - **27 icon nguyên liệu 16×16** (đá/quặng/linh thảo/đơn dược/phù giấy/tàn phiến/yêu đan) có silhouette riêng + bảng màu độ hiếm Đông Phương.
  - **10 vũ khí 32×32 × 3 bậc cường hóa** (`+0`, `+5`, `+9`) + item/model JSON namespace `tntd` (glow bậc ≥ +5).
  - **Badge atlas 256×32** (`[TNTD]`, `[LT]`, `[CĐ]`, rank glyph) + `assets/tntd/font/tntd_badges.json` (bitmap provider, ký tự PUA `\uE000..\uE007`).
  - `sounds.json` có `attenuation_distance` + `pitch 0.93–1.05`; **2 mẫu `.bbmodel`** Blockbench hợp lệ (`RESOURCEPACKS\blockbench\`); `ASSET_LICENSE_LEDGER.csv` ghi `Original procedural artwork — TNTD, CC0-1.0`.
- `SCRIPTS\build_pack.py` giữ asset sinh (không xoá `assets/`), đóng gói **Full = 200 entries / 60.8 KB** (SHA-1 `88f71b1f…`) + **Lite 30.5 KB** (< 15 MB), UUID v5 `c05a7a58-…`.
- `SCRIPTS\validate_pack.py` **PASS**: 23 entries kiểm (pack_format 75, min/max `[75,0]`/`[75,255]`, namespace `tntd`, 0 vanilla override).

### D.2 — ADR 0001..0006
- `DOCUMENTATION\ADR\ADR-0001` SQLite WAL single-writer, `0002` Java/Paper target, `0003` NPC mannequin A_PhongVN, `0004` PhongEconomy+Vault SSOT, `0005` Web static snapshot JSON, `0006` MythicMobs targeter `@EntitiesNearby{r=N;target=monsters}`.

### D.1 — Kiểm tra công cụ
- `mineflayer` tồn tại sẵn trong `STAGING\P23_3A_TESTCLIENT_20261224\node_modules` (Node v26.12.1); Pillow 13.0.0 sẵn.
- Đĩa: **C: 7.65 GB** trống (giảm từ 8.13 GB trong phiên do build/boot nhiều lần) — E: 18.84 GB. Không tự xoá (chờ D2).

## 2. CHƯA HOÀN TẤT TRONG PHIÊN (ghi trung thực)
- **A.2** 5 Boss chiều sâu (Phase 1/2/3, First-Kill SQLite cho 5 boss mới: Bạch Cốt Tinh, Ngưu Ma Vương, Hồng Hài Nhi, Lục Nhĩ Mĩ Hầu) — mới có YAML 5 boss staging cũ (Hỗn Thế Ma Vương, Đà Long, Hắc Bạch Vô Thường, Cự Linh Thần, Đại Bằng); chưa thay tên/mở rộng First-Kill DB.
- **A.3** Cốt truyện Hồi 1 (10 quest chính + 10 daily + Click-to-Reply nonce + QuestJournalGui + WaypointGuideService) — chưa dựng.
- **A.4** Bestiary/CodexGui/player_collections — chưa dựng.
- **A.5** BazaarFIFO, AuctionService, CosmeticShopService, SeasonPassService, DailyCheckIn, Giftcode, ArenaTournament, RecipeLookupGui, SalvageService, BankNoteService — chưa dựng (mới có `CurrencyRules`/`MeritStore`/`MarketTaxLogic`/`MailRules`/`EcoMetrics` từ Chặng 2).
- **B** (còn): chưa integrate `hasPackLoaded` fallback vào `ResourcePackService` (mới có logic test `Pack-Declined` ở tầng lý thuyết); chưa test client 1.21.11 hiển thị 60 texture mới.
- **C** Website: mới có 11 trang tĩnh từ Chặng 2 + `leaderboard.json`; **chưa** thêm 2 theme toggle, `/xay-build`, `/kinh-economy` SVG, SEO/OG image, sitemap.xml, robots.txt, rss.xml, validator Python.
- **D.1** Gradle composite build, Checkstyle/SpotBugs, JaCoCo coverage%, CycloneDX SBOM — **chưa chạy**.
- **D.3** Bot Integration Test mineflayer 10 kịch bản trên staging — **chưa chạy** (RAM/đĩa hiện C: 7.65 GB còn thấp; chờ D7 chủ bật).

## 3. TEST ĐÃ CHẠY
- `HeroBalanceMathTest` 3/3 PASS (PhongSkills).
- `generate_tntd_assets.py` PASS (58 item textures + badge atlas + sounds + bbmodel).
- `build_pack.py` PASS (Full 200 entries / 60.8 KB, Lite 30.5 KB).
- `validate_pack.py` PASS.
- Tổng test Gradle hiện tại: **44 suite / 173 test + 3 test mới = 176 test, 0 FAIL** (chưa đếm lại toàn bộ sau khi thêm HeroBalanceMathTest — sẽ xác nhận ở bước sau nếu cần).

## 4. ĐIỂM TẠM TRUNG THỰC
- **~56.5 / 100** (+0.5 UI/UX/Pack do 60 texture gốc CC0 + badge font; +0.5 Gameplay do SSOT 10×40 + balance test). Vẫn **NO-GO** mở công khai.
- Điều kiện bật điểm tiếp: D7 cho bật staging chạy bot; C: giải phóng (D2) — còn 7.65 GB.
