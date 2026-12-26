# INDEX_CURRENT_TRUTH.md — Nguồn sự thật duy nhất (TNTD — A_PhongVN)

> **Cập nhật V2 Gate E:** `2026-12-26 15:35 UTC+7` — **chưa mở Gate E (`BLOCKED_OWNER_PREREQUISITES`)** vì thiếu ảnh/clip + xác nhận của chủ cho Gate A–D, chưa có phép chạy benchmark 20–30 bot, RAM trống ~2.05 GB (2 client PrismLauncher của chủ đang chạy), `white-list=false`, D1–D12 chưa quyết. **Phần đã kiểm chứng:** Restore Drill cô lập staging **PASS** (15.71s, 547 file / 110.51 MB, 0 mismatch, `integrity_check=ok`, schema 10 — `QA\P35_RESTORE_DRILL_RESULT.json`), `EconomyFuzzer10kTest` **PASS**, 7 bộ kiểm tra an toàn offline **PASS**; `spark`/2-client/30 ngày Beta **NOT TESTED**. **Không công bố 95–100/100; giữ điểm `1/100`** (báo cáo `13_REPORTS\P35_V2_GATE_E_READINESS_AND_BLOCKERS_20261226.md`, runbook `QA\P35_GATE_E_BENCHMARK_RUNBOOK.md`).
> **Cập nhật V2 Gate C/D:** `2026-12-26 15:15 UTC+7` — đã triển khai 40 kỹ năng click-combo + VFX 5 tầng + Mana/HUD, 10 vũ khí 3D + 5 boss 3D BetterModel + 6 âm thanh CC0, boss MythicMobs/telegraph/First-Kill SQL v10 + GUI `/boss`, BetonQuest gói `tntd_hoi1` (10 chính + 10 hằng ngày + hội thoại), hoàn thiện Việt hóa AuraSkills/SuperEnchants/BQ, phí `/ah sell` 1%; **67 suite/229 test PASS**, smoke `p24_gateCD_smoke3_20261226-151124.log` `BOOTED True EXIT 0` 0 ERROR/SEVERE. **Vẫn giữ điểm thật `1/100` chờ chủ playtest trực tiếp** (báo cáo `13_REPORTS\P34_V2_GATE_CD_IMPLEMENTATION_20261226.md`).
> **Cập nhật V2:** `2026-12-26 00:36 UTC+7` (sau phiên chủ test trực tiếp trong game `2026-12-25 22:36–22:57` trên staging `127.0.0.1:25578`).
> **Trạng thái sản phẩm thật:** **`1 / 100` — REJECTED (`NO-GO`)**. Toàn bộ điểm trung gian `72.0/100` (backend Chặng 6–7) **đã bị hủy bỏ làm điểm sản phẩm** vì chưa từng có ảnh/clip client thật và thực tế lỗi 8/8 hạng mục `T1–T8`.
> **Baseline kiểm định bất biến (KHÔNG sửa):** `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` — `34.5/100` (NO-GO), 68 file nguyên vẹn.

## 1. Vị trí quan trọng
| Mục | Đường dẫn |
|---|---|
| Workspace | `C:\Users\ASUS\Desktop\TNTD_WORKSPACE` |
| Server production (KHÔNG sửa khi chưa duyệt) | `SERVER_PAPER\` — chưa đụng; JAR `PhongGuard-2.0.0.jar` SHA-256 `9FB00051…9881` |
| Staging cô lập đang thử | `STAGING\P27_TEST_READY\` — cổng **25578** (query 25578), BlueMap `8124` |
| Mã nguồn module | `PROJECTS\Phong*` (10 module Gradle) — Git `PROJECTS\.git`, nhánh hiện tại `feat/p4-close-runtime-debt` |
| Audit baseline (READ-ONLY) | `DOCUMENTATION\15_COMPREHENSIVE_AUDIT_READONLY\` |
| Hồ sơ Overhaul V2 (đọc trước khi sửa) | `DOCUMENTATION\19_MASTER_OVERHAUL_SPEC_V2.md` · `20_PLUGIN_GUI_MAP_VFX_REFERENCE_PACK.md` · `21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC.md` · `22_ISLANDS_CRAFTING_ECONOMY_CATALOG.md` · `23_OVERHAUL_V2_EXECUTION_ROADMAP.md` |
| Tracker (nhật ký Chặng 1–7 + §11 V2 Gate A–E) | `DOCUMENTATION\16_REMEDIATION_TRACKER.md` |
| Báo cáo Chặng 6–7 (đã đính chính V2) | `DOCUMENTATION\18_FINAL_READINESS_AND_100PT_REPORT.md` |
| Quyết định chờ chủ (D1–D12, ưu tiên D11) | `DOCUMENTATION\DECISIONS_NEEDED_FROM_OWNER.md` |
| Chỉ mục cơ sở dữ liệu/plugin hash | `DOCUMENTATION\PLUGIN_LOCKFILE.csv` |

## 2. Trạng thái kỹ thuật & thực tế hiện hành
- **Backend Java/unit test:** 10 module Phong* build OK; 198 test Phong* PASS / 0 FAIL (54 suite; +11 legacy `TntdBackup` = 210 test); smoke boot staging `p24_p28_c7_runtime4` `BOOTED True`, DB `schema_version 8`, `integrity_check=ok`.
- **Thực tế trong game (quan trọng nhất):** chủ test `22:36–22:57` → **`1/100` REJECTED**:
  - `NpcGui.java:47` crash `ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5` mọi lần bấm NPC (`22:38:11`, `22:39:52`, `22:57:42`).
  - 13 NPC dùng chung `npc_profile.json` `"slim"` (Alex), ẩn tên (`NpcService.java:138,154,424`).
  - `TextStyle.java:32` `keepAccentedUnchanged=false` làm chữ Việt có dấu vỡ IPA small-caps.
  - `server.properties` để trống `resource-pack=`/`resource-pack-sha1=`; `PhongOps/config.yml` trỏ `STAGING/PACK_PREVIEW_V2` cũ → client không nhận Pack/3D/icon.
  - `TAB.jar` chưa cài (đã thay draft `TAB/config.yml` sạch V2, có `&l`/URL giả cũ đã xóa); datapack `mcs` lỗi trên 1.21.11; `VfxService.java:143-160` chỉ 22 hạt `DUST`; thiếu click-combo `R-R-R`/`R-L-R`/`R-L-L`/`R-R-L`; thiếu `EconomyShopGUI`, `Auction House`, `SuperEnchants`/`Custom Enchants`, `FancyNpcs`, `SkinsRestorer`, `FancyHolograms`, `PacketEvents`, `BetonQuest`, `Multiverse-Core`.
- **Đã có sẵn đáng tận dụng:** `AuraSkills-2.4.2.jar` (chưa Việt hóa), `BetterModel` (3 mẫu), `MythicMobs 5.14`, `LuckPerms`, `VaultUnlocked`, `PlaceholderAPI`, `EssentialsX`, `WorldEdit/WorldGuard`, `AuthMe`, `BlueMap`.
- **Build tool:** Gradle wrapper `C:\Users\ASUS\.gradle\wrapper\dists\gradle-9.4.1-bin\arn2x92ynaizyzdaamcbpbhtj\gradle-9.4.1\bin\gradle.bat` (KHÔNG dùng `C:\Gradle` 9.5.1); Java `jdk-25.0.4`.
- **Ổ đĩa sau dọn dẹp PC (2026-12-25):** `C:` còn **~27.80 GB** trống / 274.46 GB; `E:` còn **~23.23 GB** trống / 200.88 GB (giải phóng tổng ~25.62 GB; đã gom đồ mod `Minecraft-Mods`, học tập `C:\Users\ASUS\HocTap\`).

## 3. Nguyên tắc & ranh giới
- Không đọc/in/commit `SECRETS\`, mật khẩu, API key, IP cá nhân.
- Không sửa `SERVER_PAPER\` khi chưa có backup + xác nhận chủ dự án.
- Không sửa/ghi đè `15_COMPREHENSIVE_AUDIT_READONLY\`.
- Không bật console server ẩn hoặc tự động; khi chủ yêu cầu mở phải mở **cửa sổ console trực tiếp**.
- Chỉ dùng plugin/map miễn phí, giấy phép mở, ghi rõ tác giả; không crack plugin trả phí (`ExcellentEnchants`, `EcoEnchants`, `zAuctionHouse`, `AxAuctions`, `ItemsAdder`, `Nexo`, `ModelEngine`).
- Mọi thay đổi code/config phải có ảnh/clip client thật mới được cộng điểm theo **Gate A–E** (`23_OVERHAUL_V2_EXECUTION_ROADMAP.md`).
- Lệnh người chơi chuẩn **tiếng Anh** (giữ `/tntd` làm thương hiệu), văn bản hiển thị bên trong **tiếng Việt có dấu chuẩn, 0 bold `&l`/`§l`**, không small-caps IPA lên chữ Việt có dấu.
