# P31 — BÁO CÁO V2 GATE A/B (BACKEND CODE + BUILD + STAGING SMOKE)

> Ngày: 2026-12-26 06:25 UTC+7 · Nhánh `feat/p4-close-runtime-debt`
> **Điểm sản phẩm thực tế giữ nguyên `1/100` (chưa có ảnh/video client 1.21.11 của chủ).** Báo cáo này chỉ ghi những gì **đã verify bằng lệnh/build/smoke**, không chấm khống.

## 1. ĐÃ SỬA & BUILD ĐẠT (10 module)

- Tổng test sau rebuild: **62 suite / 223 test / 0 failure / 0 error / 0 skip** (đếm từ `PROJECTS\*\build\test-results\test\TEST-*.xml`).
- Đã đồng bộ 10 JAR sang `RELEASES\P28_STAGING_READY\` + `STAGING\P27_TEST_READY\plugins\`, cập nhật `SHA256SUMS.txt` (3-way rel=stg=build đều `True`).

| Hạng mục V2 | Thay đổi thực tế | Test/Bằng chứng |
|---|---|---|
| T1 Chữ small-caps tiếng Việt | `TextStyle.keepAccentedUnchanged=true` mặc định; `smallCaps()` giữ nguyên chuỗi có dấu tiếng Việt; `plainStyle()` parse `§` legacy thành Component thật (không hiện `§6`), `TextStyle.legacy()`; config `text.keep-accented-unchanged: true` cả source & staging | `TextStyleTest`, `TextStyleS12Test` PASS |
| T8 Combo chuột Wynncraft | `ComboCastListener` (R-R-R=1, R-L-R=2, R-L-L=3, R-R-L=4; ActionBar `[P]-[T]-[?]`; 1,5s) + đăng ký trong `PhongSkillsPlugin`; lore vũ khí & `/skills` ghi rõ combo; `SkillService` báo `CombatHudTask.markCombat` | `ComboCastListenerTest` PASS |
| T8 VFX 5 lớp | `VfxService.cast/impact` pháp trận 2 vòng, cung 3 lớp, vệt tàn ảnh, sóng xung kích 2 đợt, dư chấn CLOUD, âm thanh ult (trong ngân sách hạt/tick) | `SkillMathTest`, `HeroBalanceMathTest` PASS |
| T2 NPC | `NpcGui` khung 54 ô (8 nút 20..31, đầu NPC 4, về Đại Sảnh 45, đóng 53); `NpcService`: `ResolvableProfile` builder ép `SkinModel.CLASSIC` (fallback cũ), `setDescription(d.name)`, bật `customNameVisible`, TextDisplay màu parse chuẩn, `huongdan` mở `/tntd` thay tellraw, `/link` + `/ask` | `NpcGuiDataTest` PASS; smoke `phongadmin npc list` |
| T3/T5/T6 Lệnh tiếng Anh + GUI 54 ô | Alias tiếng Anh: `profile, hero, settings, guide, skills, cast, stats, cultivation, breakthrough, islands/realms, journal, events, craft, enhance, market/ah, trade, mailbox/mail, lock, ask, link`; `HelpGui` 54 ô (`/guide`, `/trogiup`); `CoreMenu` 54 ô (16 nút, `/tntd` học lệnh mới); `RpgGui` 54 ô (bảng 5 chỉ số + thanh 5 ô cho 10 tướng); `SkillGui` 54 ô (combo + bảng 40 chiêu); `SettingsGui` 54 ô; `CraftStationGui` 54 ô 3 tầng (`GROUPS → LIST → DETAIL`, lore `Đang có: X/Y`, tự kéo kho, chế tạo ở 29, quay lại 48); `MarketGui.openShop` 54 ô; `WorldHubGui` 54 ô (`/events`, `/journal`, `/islands`); `NpcGui` 54 ô | `HelpGuiTest`, `CoreMenuLayoutTest`, `HeroStatsTest`, `CraftStationGuiTest`, `NpcGuiDataTest` PASS; smoke `tntd help` |
| T8 Resource Pack | `PhongOps.config` trỏ `tntd_pack_full.zip` (200 entry, SHA-1 `88f71b1f9324ba26df8ad3f8fe7430fbc4c23336`); `ResourcePackLogic` nhận zip trực tiếp; `ResourcePackService` resolve thêm thư mục gốc workspace; staging `server.properties` đặt URL/SHA-1/prompt | `ResourcePackLogicTest` PASS; smoke `phongadmin ops resourcepack status` |
| T4 Datapack `mcs` | Đã đổi tên thư mục staging `mcs → mcs_DISABLED_1211_incompatible_bak` | Smoke log: 0 lỗi `mcs` |
| Bot `/ask` | `FaqProvider.matches()` tách fallback; FAQ config có key `alo`, `giup`, `hero`, `combo`, `craft`, `islands`, câu trả lời dùng lệnh tiếng Anh + `/tntd` | `FaqMatchesTest` + smoke `ask alo`, `ask giup toi` |
| Lệnh conflict | Bỏ command `help` khỏi PhongCore để `/help` thuộc EssentialsX; giữ `guide`/`trogiup`; cấu hình staging EssentialsX `disabled-commands` chỉ thêm `mail` để alias `/mail` hoạt động | Smoke boot |

## 2. CHƯA XONG / ĐANG CHỜ (KHÔNG CHẤM ĐIỂM)

- Gate B/C/D plugin bên thứ ba (TAB, PacketEvents, FancyNpcs, SkinsRestorer, FancyHolograms, EconomyShopGUI, Auction House, SuperEnchants/CustomEnchants, BetonQuest, Multiverse-Core, DeluxeMenus, MiniMOTD, Chunky, DiscordSRV) **chưa tải/cài**; chưa tải map Đông Phương miễn phí. Cần chủ duyệt tải/chạy mạng hoặc cung cấp JAR hợp lệ.
- Client 1.21.11 thực tế (ảnh chụp GUI 54 ô, NPC, combo chuột, pack) **chưa test** → mọi hạng mục Gate E = `0`.
- Gemini API key thật (D9) vẫn chưa có → `/ask` chạy FAQ fallback (đã vá để `alo`/`giup` trả lời được).
- Báo cáo smoke log: xem `SCRIPTS\logs\p24_v2_gateab_verify_*.log`.
