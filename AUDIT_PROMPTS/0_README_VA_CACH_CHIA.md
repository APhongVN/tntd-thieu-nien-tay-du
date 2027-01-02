# AUDIT PROMPTS — THIẾU NIÊN TÂY DU (chia 5 mảng đều nhau)

**Repo:** `APhongVN/tntd-thieu-nien-tay-du` (PRIVATE) · branch `main` · commit mốc `dac1318`
**Tổng quy mô thật (đo từ GitHub tree):** 2.670 file / ~207 MB. Con số repo gồm assets/log/test snapshots nên không thể chia đúng bằng file count thuần; cân bằng ở đây theo 10 hạng mục/mảng, độ sâu review dự kiến và 20% trọng số mỗi agent.
**Nguyên tắc chia:** mỗi prompt = **20% khối lượng review**, **10 hạng mục kiểm định**, **cùng 1 thang điểm 7 trục**, **cùng 1 khung báo cáo**. Không prompt nào được chấm phần của prompt khác.

| # | File prompt | Mảng phụ trách | File phụ trách (đếm thật) | Trọng số |
|---|---|---|---|---|
| # | File prompt | Mảng phụ trách | File/module phụ trách (đếm từ GitHub tree) | Trọng số |
|---|---|---|---|---|
| 1 | [P1_CORE_KERNEL.md](P1_CORE_KERNEL.md) | Lõi nền: PhongCore, core-api, adapter, DB, GUI framework, build/deploy, kiến trúc | PhongCore **142** + GuardTests **5** + Architecture/Plugin System **9** + build subset | 20% |
| 2 | [P2_PROGRESSION_COMBAT.md](P2_PROGRESSION_COMBAT.md) | Tu vi 15 cảnh giới, tướng, 40 chiêu, VFX, ActionBar, đột phá, tộc | PhongRpg **41** + PhongSkills **36** + Game Design **17** | 20% |
| 3 | [P3_ECONOMY_ITEMS_PACK.md](P3_ECONOMY_ITEMS_PACK.md) | Kinh tế, chợ, chế tạo, cường hóa, lore item, resource pack, phát hành | PhongEconomy **52** + PhongCraft **33** + Resource Pack **849** + Releases **89** + asset/license docs | 20% |
| 4 | [P4_WORLD_NPC_BOSS.md](P4_WORLD_NPC_BOSS.md) | 5 cõi, teleport/RTP, NPC + skin + TextDisplay, Boss + BetterModel, bằng chứng visual | PhongWorld **41** + PhongNpc **26** + PhongBoss **25** + World Building **2** + Test Results **448** | 20% |
| 5 | [P5_SECURITY_AI_OPS_DOCS.md](P5_SECURITY_AI_OPS_DOCS.md) | AuthMe, PhongGuard/GrimAC, PhongBot AI, PhongOps backup, bí mật, quản trị tài liệu, QA | PhongBot **51** + PhongOps **27** + Documentation **207** (các phần còn lại) + Scripts/Logs/LOGS (evidence) | 20% |

### Ranh giới chống trùng lặp (bắt buộc tuân thủ)
- **Race/Tộc**: chỉ số tộc & cân bằng → **P2**; Tộc Lệnh mua/bán/`/ah` → **P3**.
- **Item lore**: hàm `LoreComposer` (thư viện) → **P1**; nội dung/typography từng item → **P3**.
- **Resource pack model**: khai báo model id trong code item → **P3**; model 3D boss `.bbmodel` → **P4**.
- **Sidebar/TAB**: khung render + API → **P1**; số liệu tu vi/tướng hiển thị đúng → **P2**.
- **Backup**: cơ chế `PhongOps` → **P5**; tính toàn vẹn jar trong `RELEASES` → **P3**.
- **Tài liệu**: tính đúng của tài liệu so với code → **P5** (nhưng được trích dẫn để phản biện trong mọi prompt).
- **Log/smoke**: log trong `SCRIPTS/logs` → **P5**; log phục vụ bằng chứng visual world/npc/boss → **P4**.

### Cách dùng
1. Mở 5 phiên độc lập (5 agent/session khác nhau), dán **nguyên văn** mỗi prompt.
2. Mỗi phiên trả về đúng 2 artifact: `AUDIT_P<n>_<slug>.md` + `AUDIT_P<n>_summary.json`.
3. Điểm dự án = trung bình cộng 5 điểm (mỗi điểm 0–100). Ghi rõ công thức ở báo cáo tổng.
4. **Không** cho phép bất kỳ prompt nào tự cộng điểm sang mảng khác hoặc nâng điểm vì "đã cố gắng".
