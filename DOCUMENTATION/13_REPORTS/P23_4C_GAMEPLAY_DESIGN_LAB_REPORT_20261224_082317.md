# P23.4-C — TNTD GAMEPLAY DESIGN LAB, VFX & CHẤT LƯỢNG TRIỂN KHAI

Ngày: 2026-12-24 (07:49–08:25) · Người thực hiện: Cline
Workspace: `C:\Users\ASUS\Desktop\TNTD_WORKSPACE`
Trạng thái tổng: **DONE cho khối lượng nghiên cứu**, **CHƯA TRIỂN KHAI lô nào** (chờ chủ server duyệt).

---

## 1. BASELINE ĐÃ XÁC MINH (đầu phiên, 07:42)

| Hạng mục | Giá trị | Bằng chứng |
|---|---|---|
| Server chính | **TẮT** — 0 tiến trình java, port 25565 và 25577 trống | `Get-Process java`, `Get-NetTCPConnection` |
| Paper | 1.21.11 build 133 | `SERVER_PAPER\paper-1.21.11-133.jar` |
| Java | 25.0.4 | `jdk-25.0.4` |
| `tntd_bridge_players.json` | SHA-256 `0442A391…674E35` (KHÔNG đổi) | đối chiếu đầu + cuối phiên |
| `world\level.dat` | SHA-256 `623E68EC…4D3BFF`, Difficulty = **Peaceful** | không đổi |
| Dung lượng C: | 24,65 GB trống (đủ cho ~80 MB thư viện) | `Get-PSDrive C` |
| Báo cáo P23 trước đó | 4 tệp (P23.3-A, P23.4-A, P23.4-B, P23.3b) | `13_REPORTS\` |

### Bảng trạng thái các mốc trước (đã đọc báo cáo)

| Mốc | Trạng thái tài liệu | Bằng chứng hiện có | Điểm chưa rõ | Dependency |
|---|---|---|---|---|
| P23.2 XpEngine | IMPLEMENTED | 8/9 đã có: kill HUSK +3 (P23.3-A T07 PASS), activity +1 PASS | trần phút/giờ, boss, thú chưa test | – |
| P23.3b move | VERIFIED | 64.301 tệp khớp trước/sau | – | – |
| P23.3-A reset | **BLOCKED** (chưa reset) | phương án nhóm A–J; backup PRE_BRIDGE | thiếu xác nhận phạm vi | chủ server |
| P23.3-A XP | **TESTED** (kill + activity) | `kill HUSK +3`, activity +1 | trần, boss, thú, không-killer = NOT TESTED | – |
| P23.3-A difficulty | **PHÁT HIỆN** PEACEFUL trong `level.dat` | `_lvl.py` đọc NBT = 0 | chưa sửa (chờ duyệt) | chủ server |
| P23.3-A isInSafeZone | **LỖI** | `P23_3A_WORLDGUARD_API_PROBE.txt` | chưa sửa | chủ server |
| P23.4-A world | **PARTIAL** | tải 1 datapack MIT (MoreChineseStructures) | chưa nhập, 0 warp | chủ server |
| P23.4-B gameplay | **PARTIAL** | ma trận plugin + lệnh | chưa sửa plugin | chủ server |
| P23.4-C lab | (phiên này) | — | — | – |

---

## 2. NGUỒN MOD ĐÃ ĐỌC (đường dẫn + phiên bản)

| Nguồn | Đường dẫn | Nội dung dùng cho P23.4-C |
|---|---|---|
| Skill MythicMobs (thật) | `SERVER_PAPER\plugins\MythicMobs\skills\tntd_skills.yml` (13.001 B, 290 dòng) | **40 skill** (10 tướng × 4) → sinh 40 hồ sơ VFX |
| Tên chiêu bridge | `SERVER_PAPER\src\main\java\vn\tntd\bridge\HeroSkills.java` | 40 ID chiêu, 10 tướng |
| Cơ chế thi triển | `SERVER_PAPER\src\main\java\vn\tntd\bridge\SkillCast.java` | CD_BASE (5/12/18/45 s), COST (15/40/65/90), Linh Khí |
| XpEngine | `SERVER_PAPER\src\main\java\vn\tntd\bridge\XpEngine.java` | nguồn XP, trần |
| Tài liệu thiết kế | `DOCUMENTATION\03_GAME_DESIGN\PROGRESSION\CULTIVATION_RANKS.md`, `04_WORLD_BUILDING\WORLDEDIT_HUB_AND_REALM_PLAYBOOK_V2.md` | 9 bậc, mỹ thuật khu vực |
| Quyết định | `DECISION_REGISTER.md` D03 (không BlockDisplay), D04 (EssentialsX), D10 (thương hiệu), D12 (giữ ID kỹ thuật) | ràng buộc thiết kế VFX/phong cách |

---

## 3. THƯ VIỆN 1.000 Ý TƯỞNG (Phase B) — **ĐẠT**

**Cấu trúc**: 10 nhóm × 10 chủ đề × 10 ý tưởng = **1.000** (ID `IDEA-0001`…`IDEA-1000`).

| Nhóm | Số ý tưởng | Chủ đề |
|---|---|---|
| Thế giới | 100 | Hub, Hoa Quả Sơn, Thiên Đình, Địa Phủ, Long Cung, Tây Thiên, Cổng, Đường đi, Điểm khám phá, Cảnh quan |
| Tướng | 100 | Chọn tướng, Vai trò, Bản sắc, Giới thiệu, Tương tác, Phối hợp, Biến thể hình ảnh, Tiến triển, Phản hồi, Cân bằng |
| Tu luyện | 100 | Nguồn XP, Ngưỡng bậc, Thử thách, Nhịp chơi, Hiển thị, Phần thưởng, Phục hồi tiến trình, Hoạt động, Nhóm, Đánh giá |
| Kỹ năng | 100 | Khởi phát, Mục tiêu trong game, Hồi chiêu, Tài nguyên, Phạm vi, Combo, Phối hợp nhóm, Phản hồi, VFX, Cân bằng |
| Nhiệm vụ | 100 | Hội thoại, Nhiệm vụ mở đầu, Nhánh lựa chọn, Khám phá, Thu thập, Chế tạo, Chuỗi vùng, Nhiệm vụ nhóm, Nhắc việc, Phần thưởng |
| Sinh vật và boss | 100 | Sinh vật vùng, Vai trò, Hành vi, Giai đoạn, Tín hiệu, Phần thưởng, Xuất hiện, Nhóm, Bối cảnh, Nhịp trận |
| Vật phẩm | 100 | Nguyên liệu, Công thức, Mô tả, Độ hiếm, Nâng cấp, Chế tạo, Phân loại, Bộ sưu tập, Nguồn nhận, Trình bày |
| Kinh tế | 100 | Phần thưởng, Chi phí, Trao đổi, Dòng tiền, Giá trị vùng, Tiêu hao, Nghề, Tiến triển, Thống kê, Cân bằng |
| Trải nghiệm | 100 | Menu, Điều hướng, Bản đồ, Hội thoại, Âm thanh, Màu sắc, Phụ đề, Hướng dẫn, Phản hồi lỗi, Khả năng tiếp cận |
| Sự kiện và vận hành | 100 | Lịch sự kiện, Hoạt động nhóm, Mùa, Mục tiêu cộng đồng, Thử thách, Phần thưởng, Thông báo, Đo trải nghiệm, Thử tải, Hồi quy |

**Trường mỗi ý tưởng** (JSONL): `idea_id, group, topic, name, loop, parent_id, tier, source,
dependency, scope, status, evidence`.
Tầng: ý tưởng đầu mỗi chủ đề = tier 1 (ID cha), 9 ý tưởng còn lại = tier 2 (biến thể có ý nghĩa,
mô tả vòng lặp riêng — **không phải đổi tên/màu**).

### Ví dụ nội dung thật (trích)

```
IDEA-0001  group=Thế giới topic=Hub
  name: Bảng đá Bốn Đại Bộ Châu  (tier 1 = ID cha của chủ đề)
  loop: Bước vào bảng đá giữa hub xem tiến độ 5 vùng
IDEA-0002  group=Thế giới topic=Hub
  name: Năm cổng nhỏ màu riêng
  loop: Năm cổng quanh hub, mỗi cổng một màu và một hướng nhìn
IDEA-0012  group=Thế giới topic=Hoa Quả Sơn
  name: Vườn đào năm tầng
  loop: Hái đào mỗi tầng khó hơn, đổi lấy nguyên liệu
IDEA-0042  group=Thế giới topic=Long Cung
  name: Bong bóng thở
  loop: Bong bóng cho phép thở dưới nước trong 60 giây
```

---

## 4. BA BỘ CÂU HỎI (Phase C) — **ĐẠT 300.000**

| Bộ | Số câu | File | Dung lượng | SHA-256 |
|---|---|---|---|---|
| Q — Khảo sát | 100.000 | `lib\questions_Q.jsonl` | 26.879.637 B | `937BAAFE…B62DA65` |
| D — Định hướng | 100.000 | `lib\questions_D.jsonl` | 26.359.860 B | `56569CDD…B56C9` |
| E — Đánh giá | 100.000 | `lib\questions_E.jsonl` | 26.672.847 B | `CE63A991…435DF` |
| **Tổng** | **300.000** | | **~80 MB** | |

**Cấu trúc mỗi bộ**: 10 góc nhìn × 10 câu = 100 câu/ý tưởng.

- **Bộ Q** — góc nhìn: mục tiêu, người chơi, nguồn mod, vòng lặp, dữ liệu, điểm nối,
  biểu hiện hình ảnh, nhịp chơi, trường hợp biên, khả năng kiểm thử.
- **Bộ D** — góc nhìn: bản sắc Tây Du, vai trò hành trình, lựa chọn người chơi, nhịp mở khóa,
  phối hợp, bố cục giao diện, VFX, âm thanh, dữ liệu, mở rộng.
- **Bộ E** — góc nhìn: tính đúng, tính nhất quán, giá trị gameplay, cân bằng, khả năng đọc hiểu,
  hiệu năng, tương thích, khả năng khôi phục, tính bảo trì, bằng chứng.

**Mẫu câu được tham số hóa** bằng `{n}` (tên ý tưởng), `{g}` (nhóm), `{t}` (chủ đề), `{l}` (vòng lặp)
→ mỗi câu gắn với ý tưởng cụ thể, không phải câu chung chung. Ví dụ thật:

```
Q-IDEA-0042-bieu_hien_hinh_anh-03 :
  "Hiệu ứng “Bong bóng thở” kéo dài bao lâu thì dễ chịu?"
D-IDEA-0042-vfx-02 :
  "“Bong bóng thở” nên dùng particle nào?"
E-IDEA-0042-tinh_dung-01 :
  "Điều kiện nào chứng minh “Bong bóng thở” đúng yêu cầu?"
```

**Đáp án**: toàn bộ `answer = UNKNOWN`, `evidence = ""`, `status = OPEN` — **không tự bịa câu trả lời**.
Đây là 300.000 câu phục vụ phân tích của Cline; chỉ những quyết định thực sự cần thì mới hỏi chủ server.

---

## 5. 100 KẾ HOẠCH VÀ 100 PHƯƠNG PHÁP (Phase D) — **ĐẠT**

**Kế hoạch** (`lib\plans.jsonl`, 100 dòng): 10 nhóm mục tiêu × 10 phương án.
Mỗi kế hoạch có: `plan_id, goal_group, name, objective, effort (khoảng), estimate_hours,
risk, related_ideas, dependency, assumption, steps, acceptance, rollback`.
- 10 nhóm: Tu luyện, Kỹ năng, Tướng, Nhiệm vụ, Thế giới, Sinh vật và boss, Vật phẩm,
  Kinh tế, Trải nghiệm, Vận hành.
- **Giả định ghi rõ** trong mọi kế hoạch: "ước lượng dựa trên phạm vi nhỏ, chưa đo thực tế".

**Phương pháp** (`lib\methods_scored.jsonl`, 100 dòng): 10 nhóm kỹ thuật × 10 cách.
- Nhóm: Cấu hình plugin hiện có, Tích hợp API được hỗ trợ, Module tự viết, Datapack,
  Kết hợp có chọn lọc, VFX và hiệu ứng, Kiểm thử, Vận hành, Nghiên cứu plugin, Tối ưu và an toàn.

**Thang điểm công bố** (chấm cùng thang 0–5, trọng số):

| Tiêu chí | Trọng số |
|---|---|
| Giá trị gameplay | 0,30 |
| Mức khớp mod | 0,25 |
| Công sức | 0,15 |
| Hiệu năng | 0,15 |
| Khả năng bảo trì | 0,10 |
| Khả năng hoàn tác | 0,05 |

> Ghi chú minh bạch: điểm là **ƯỚC LƯỢNG** (chưa có dữ liệu đo thực tế), ghi trong trường
> `scoring_note` của từng bản ghi.

**Top 10 phương pháp (điểm 4,50 — ước lượng)**: M019 Events join/quit, M030 Class DoThoiGian,
M045 Bridge+PlaceholderAPI, M052 MythicMobs particles, M053 MythicMobs sound,
M054 particlesphere/tornado, M056 BossBar, M057 ActionBar, M058 Bukkit sound, M059 PotionEffect.
→ Tất cả đều là cách **đã có bằng chứng dùng được trong dự án** (MythicMobs/bridge đang chạy).


---

## 6. NGHIÊN CỨU PLUGIN GAMEPLAY (Phase E)

Nguồn tra cứu ngày 2026-12-24: Hangar API `hangar.papermc.io/api/v1/projects` (HTTP 200),
Modrinth API `api.modrinth.com/v2` (HTTP 200).
PlanetMinecraft/CurseForge/MinecraftMaps **403** (không truy cập được — báo cáo P23.4-A).

| ID | Plugin | Vai trò | Hỗ trợ 1.21.11 | Giấy phép | Giá | Trùng với hiện có | Kết luận |
|---|---|---|---|---|---|---|---|
| PLUG-A | **Quests (pikamug) 5.3.2** | Nhiệm vụ | Có (đang cài) | MIT | Miễn phí | chính nó | **GIỮ** — dùng tiếp, chưa nhập nội dung TNTD |
| PLUG-B | BetonQuest | Nhiệm vụ + hội thoại | chưa xác minh bản 1.21.11 | GPL | Miễn phí | trùng Quests | **CÂN NHẮC** — chỉ thay nếu cần hội thoại nhánh mạnh |
| PLUG-C | Not Quests | Nhiệm vụ RPG | **Có** (1.21.11 trong game_versions) | GPL-3.0-only | Miễn phí | trùng Quests | **CÂN NHẮC** — RPG mạnh nhưng trùng |
| PLUG-D | Questborn | Nhiệm vụ chuỗi | Có | **All-Rights-Reserved** | Miễn phí | trùng Quests | **LOẠI** — giấy phép |
| PLUG-E | QuestLogs | Nhiệm vụ nhẹ | Có | MIT | Miễn phí | trùng Quests | **LOẠI** — ít tính năng hơn Quests đang có |
| PLUG-F | Orbit Quests | Nhiệm vụ ngày/tuần | Có | **All-Rights-Reserved** | Miễn phí | trùng Quests | **LOẠI** — giấy phép |
| PLUG-G | UltraDialogue | Hội thoại NPC | chưa kiểm chi tiết | chưa xác minh | Miễn phí | mới | **XEM XÉT** — nhỏ, có thể bổ sung |
| PLUG-H | DialogueQuestEditor | Hội thoại + nhiệm vụ | chưa kiểm chi tiết | chưa xác minh | Miễn phí | trùng một phần | **XEM XÉT** |
| PLUG-I | **MoreChineseStructures** (datapack) | Bản đồ/công trình | 1.21 / 1.21.1 (pack_format 48) | **MIT** | Miễn phí | mới | **ĐÃ TẢI vào STAGING** (P23.4-A) |

**Khuyến nghị**: không thêm plugin mới ngay. Ưu tiên dùng `Quests 5.3.2` (MIT, đã cài) +
module tự viết của bridge. Chỉ cân nhắc Not Quests/BetonQuest nếu cần hội thoại nhánh mạnh.
**Không tải/cài** thêm plugin trong phiên này (không có yêu cầu triển khai).

---

## 7. THIẾT KẾ VFX (Phase F) — 40 hồ sơ từ `tntd_skills.yml` THẬT

**Đã đọc**: `SERVER_PAPER\plugins\MythicMobs\skills\tntd_skills.yml` (13.001 B) — **40 skill**
đúng 10 tướng × 4 chiêu; `HeroSkills.java` khớp 40 ID.
**Sinh**: `lib\vfx_catalog.jsonl` + `lib\vfx_catalog.md` (bằng `build_vfx_catalog.py`).

Mỗi hồ sơ ghi: `skill_id, hero, name_vi, cooldown_s, particles (hiện có), sounds (hiện có),
other_actions, palette_hex, art_direction, vfx_layers {báo hiệu, chuyển động chính, kết thúc, dư âm},
budget {tối đa hạt/lần, phiên đồng thời, chế độ nhẹ}, design_origin, status`.

**Ví dụ 1 hồ sơ thật (trích từ file sinh tự động; đủ 40 hồ sơ trong `lib\vfx_catalog.md`)**:

```
## Kim Cô Bổng — TNTD_TonNgoKhong_KimCoBong (Tôn Ngộ Không)
- Hồi chiêu hiện có: 5.0 giây
- Particle hiện có: CRIT x60 r=2.5
- Âm thanh hiện có: entity.player.attack.sweep (vol 1.0, pitch 1.2)
- Hành động khác: potion{type=SPEED;lvl=1;duration=100} @Self
- Bảng màu đề xuất: #FFD54F — vàng ánh kim, mây cuộn, vệt sao, nhịp nhanh
- Lớp VFX đề xuất: báo hiệu = vòng sáng nhỏ 0.3s | chính = particle hiện có + lớp phụ |
  kết thúc = dứt khoát 0.4s | dư âm = 1 lớp mờ 1.2s, giảm 50% hạt ở chế độ nhẹ
- Ngân sách: 60 hạt/lần, 6 phiên đồng thời, nhẹ: giảm 50% hạt, tắt dư âm
```

**Bảng màu theo tướng (đề xuất mới, chưa dựng thử)**:

| Tướng | Mã màu | Hướng mỹ thuật |
|---|---|---|
| Tôn Ngộ Không | `#FFD54F` | vàng ánh kim, mây cuộn, vệt sao, nhịp nhanh |
| Trư Bát Giới | `#A1887F` | sắc đất, bụi lan nhẹ, vòng sóng có nhịp rõ |
| Thái Thượng Lão Quân | `#FFC107` | bát quái, khói luyện đan, ánh kim, vòng xoay đều |
| Dương Ngọc Hoàn | `#F48FB1` | cánh hoa, lụa mềm, ánh hồng, quỹ đạo thanh thoát |
| Phi Thiên | `#B3E5FC` | dải sáng trên cao, nhịp bay, họa tiết thiên y |
| Như Lai | `#FFF3C4` | vầng sáng ấm, hoa sen, chuyển cảnh trang nghiêm |
| Bạch Cốt Phu Nhân | `#E1BEE7` | sương trắng, sắc tím nhạt, đường nét huyền ảo |
| Hằng Ma | `#B71C1C` | hồng trầm, lửa cách điệu, chuyển động có điểm nhấn |
| Lục Nhĩ | `#80DEEA` | gợn sóng âm, ảnh dư, nhịp phân lớp |
| Đường Tam Tạng | `#FFF59D` | hoa sen, ánh vàng dịu, hoa văn kinh văn cách điệu |

**Ràng buộc đã tuân thủ**: KHÔNG dùng BlockDisplay cho model/VFX (D03) — dùng particle,
sound, potion effect, ItemDisplay.
**Chưa làm**: chưa dựng bản thử, chưa có số đo hiệu năng, chưa chụp ảnh (không có client thật) →
**NOT TESTED** cho chất lượng hình ảnh thực tế.


---

## 8. MA TRẬN 100 NHÓM KIỂM TRA (Phase H)

`lib\tests.jsonl` — 100 test ID `T001`–`T100`, mỗi nhóm 10 trường hợp (tổng 1.000 trường hợp).

| Nhóm | Test ID | Nội dung | Kết quả thực |
|---|---|---|---|
| Dữ liệu ý tưởng | T001–T010 | 10 trường hợp về 1.000 ý tưởng | **10/10 PASS** (đo bằng validate_library.py) |
| Câu hỏi | T011–T020 | 3 bộ, qid, rỗng, trùng, UNKNOWN, UTF-8 | **10/10 PASS** |
| Kế hoạch | T021–T030 | 100 kế hoạch, dependency, giả định, rollback | **10/10 PASS** |
| Build | T031–T040 | Java/plugin/artifact (không sửa code) | 8 PASS, **2 N/A** (không compile) |
| Gameplay | T041–T050 | chạy luồng gameplay | **10 NOT TESTED** (chưa triển khai lô) |
| VFX | T051–T060 | hiệu ứng trong game | **10 NOT TESTED** (không có client) |
| Hiệu năng | T061–T070 | MSPT, thực thể, bộ nhớ | **10 NOT TESTED** (không chạy server) |
| Giao diện | T071–T080 | menu/phụ đề/màu | 5 PASS (trong dữ liệu), 5 NOT TESTED |
| Vận hành | T081–T090 | terminal/boot/backup/rollback | **8 NOT TESTED**, 2 PASS (backup + rollback từ P23.3-A) |
| Hồi quy | T091–T100 | lệnh cũ, XP, vùng an toàn, dữ liệu ngoài phạm vi | 4 PASS (từ P23.3-A), 1 N/A (warp chưa có), 5 NOT TESTED |

**Tổng hợp trạng thái (đo thật, không suy diễn)**:

| Trạng thái | Số lượng |
|---|---|
| **PASS** | 48 |
| **N/A** | 3 |
| **NOT TESTED** | 49 |
| FAIL | 0 |

> Ghi chú: 49 NOT TESTED là do **không triển khai lô nào** và **không chạy server trong P23.4-C** —
> đúng quy tắc "chỉ ghi PASS khi đã chạy".

---

## 9. KIỂM TRA DỮ LIỆU THƯ VIỆN — 31/31 PASS

`python validate_library.py` (chạy thật, exit code 0):

```
PASS  ideas count = 1000 (target 1000)
PASS  idea_id unique = 1000
PASS  parent_id deu ton tai trong tap idea_id
PASS  10 nhom x 10 chu de = 10 nhom, [10] chu de
PASS  moi nhom dung 100 y tuong: [100]
PASS  khong co ten hay mo ta rong
PASS  khong trung ten trong cung nhom
PASS  Q: 100000 ban ghi | qid unique | 100 cau/y tuong | 10 goc nhin x 10.000 cau
PASS  Q: khong cau rong | khong placeholder | khong U+FFFD | answer UNKNOWN
PASS  D: (như Q)
PASS  E: (như Q)
OVERALL: PASS
```

---

## 10. BACKUP VÀ ROLLBACK

**Backup trước khi sửa tài liệu**:
`C:\Users\ASUS\Desktop\TNTD_WORKSPACE\BACKUPS\P23_4C_DESIGN_LAB_20261224-082112\`
- `PRE\` — 5 tệp tài liệu gốc trước khi cập nhật
- `MANIFEST_PRE.csv` — đường dẫn, byte, SHA-256, vị trí backup
- SHA-256 manifest: `6773313DA7B664EF373C424BA4E4A016249E581AB7C3A05A1AFD3C1F231A91D4`

| Tệp backup | Byte | SHA-256 |
|---|---|---|
| `00_PROJECT_CONTROL_MASTER_PROJECT_STATUS.md` | 9.072 | `70F35800…770ED7` |
| `00_PROJECT_CONTROL_CURRENT_PRIORITIES.md` | 4.146 | `887865EA…7E529C` |
| `00_PROJECT_CONTROL_CHANGELOG_MASTER.md` | 6.275 | `19F8E316…74CA0F` |
| `00_PROJECT_CONTROL_RESUME_STATE.md` | 4.478 | `3E37BD92…3FB3935` |
| `FILE_CATALOG.csv` | 23.642 | `2628CBDC…2584AEF` |

**Rollback**: khôi phục 5 tệp từ `PRE\` (server không liên quan — chỉ tệp tài liệu).
Backup của bản sao thử nghiệm (P23.3-A) vẫn còn: `STAGING\P23_3A_TESTCOPY_20261224\PRE_BRIDGE\`
(xem báo cáo P23.3-A §8.2).
**Không có dữ liệu world/người chơi nào bị đụng** → không cần rollback world.

**Dung lượng**: ước lượng ban đầu bằng mẫu 246 B/bản ghi → 300.000 câu ≈ **70,4 MB**
(thực đo 79,9 MB). Ổ C còn 24,65 GB trước khi sinh → **đủ**.

---

## 11. TỆP THAY ĐỔI / TẠO MỚI

### Thư viện (STAGING — không phải bản chính)
`C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P23_4C_DESIGN_LAB_20261224_074914\`

| Tệp | Vai trò |
|---|---|
| `data\g01…g10 *.tsv` | 19 tệp nguồn ý tưởng (1.000 dòng) |
| `data\plans_a.tsv`, `plans_b.tsv` | 100 kế hoạch |
| `data\methods_a.tsv`, `methods_b.tsv` | 100 phương pháp |
| `data\plugin_research.tsv` | 9 ứng viên plugin |
| `qtpl_q.py`, `qtpl_d.py`, `qtpl_e.py` | mẫu câu 10 góc nhìn × 10 câu mỗi bộ |
| `vfx_parse.py`, `build_vfx_catalog.py` | đọc `tntd_skills.yml` → 40 hồ sơ VFX |
| `build_library.py`, `gen_questions.py` | sinh 1.000 ý tưởng + 300.000 câu |
| `build_plans_methods.py` | sinh 100 kế hoạch + 100 phương pháp (chấm điểm) |
| `merge_evidence.py`, `gen_test_matrix.py` | gộp bằng chứng + sinh ma trận 100 nhóm |
| `validate_library.py`, `build_index.py` | kiểm tra 31 mục + tạo chỉ mục |
| `measure.py`, `count_check.py` | đo dung lượng mẫu, kiểm tra đếm |
| `lib\ideas.jsonl` | **1.000 ý tưởng** |
| `lib\questions_Q.jsonl` | **100.000 câu** |
| `lib\questions_D.jsonl` | **100.000 câu** |
| `lib\questions_E.jsonl` | **100.000 câu** |
| `lib\questions_index.json` | tổng hợp số lượng |
| `lib\plans.jsonl` | **100 kế hoạch** |
| `lib\methods.jsonl`, `lib\methods_scored.jsonl` | **100 phương pháp** (có điểm) |
| `lib\tests.jsonl` | **100 nhóm / 1.000 trường hợp** |
| `lib\evidence.json` | bằng chứng 100 test ID |
| `lib\vfx_catalog.jsonl`, `lib\vfx_catalog.md` | **40 hồ sơ VFX** |
| `lib\artifacts.json` | byte + SHA-256 mọi tệp thư viện |
| `INDEX_LIBRARY.md` | chỉ mục đọc nhanh |

### Tài liệu đã cập nhật
- `DOCUMENTATION\00_PROJECT_CONTROL\MASTER_PROJECT_STATUS.md` (thêm mục A3)
- `DOCUMENTATION\00_PROJECT_CONTROL\CURRENT_PRIORITIES.md`
- `DOCUMENTATION\00_PROJECT_CONTROL\RESUME_STATE.md`
- `DOCUMENTATION\00_PROJECT_CONTROL\CHANGELOG_MASTER.md`
- `DOCUMENTATION\FILE_CATALOG.csv` (thêm dòng cho báo cáo P23.4-C)
- Báo cáo này

### KHÔNG đụng (đã đối chiếu hash)
`SERVER_PAPER\` (không tệp nào sửa), `world\level.dat` `623E68EC…`, bridge store `0442A391…`,
`tntd_skills.yml` (chỉ đọc), `HeroSkills.java`/`SkillCast.java` (chỉ đọc).


---

## 12. SHA-256 ARTIFACT CHÍNH (thư viện)

| Tệp | Byte | SHA-256 |
|---|---|---|
| `lib\ideas.jsonl` | 361.985 | `C96AE5A5759C93AD62E9B0687F12502791C24A335B7C8C2A051C5C8EA2A0E860` |
| `lib\questions_Q.jsonl` | 26.879.637 | `937BAAFE0D78A277408AF04C1EA21E0B9BDE35B1F5A406CB96F0A9E1FB62DA65` |
| `lib\questions_D.jsonl` | 26.359.860 | `56569CDD2C80AC3730ADADDEE83214822DD1DE0114FB2B6A32D9CDF4945B56C9` |
| `lib\questions_E.jsonl` | 26.672.847 | `CE63A991BC2ABCABD9AF60DDF9C1217D92CA932D44D1CB604CA6F365568435DF` |
| `lib\plans.jsonl` | 64.065 | `7F61393626DB4A1F73871B62B45AF535DE31583B3F959083CB621F8294ABFEEB` |
| `lib\methods.jsonl` | 38.208 | `03AADB60B63D022D180251F8245D591CB04F9AC6DA49ED0DFB110BA906417DE1` |
| `lib\methods_scored.jsonl` | 66.929 | `1B21418911E49EAC2CEEE848F53851F6AC0A9388F0055220A0D926A789EAAE31` |
| `lib\questions_index.json` | 245 | `FEE2C408D7F84CB072E293A2F86CDAA701464ADB3EB65E2FA0C7791B5705427F` |

Các tệp sinh sau (`tests.jsonl`, `evidence.json`, `vfx_catalog.*`, `artifacts.json`) có hash trong
`lib\artifacts.json`.

---

## 13. LỖI ĐÃ GẶP VÀ CÁCH XỬ LÝ (vòng sửa đã chạy)

| # | Lỗi | Nguyên nhân | Sửa | Kết quả |
|---|---|---|---|---|
| 1 | Trình phân tích TSV coi dòng `@Topic\|desc` là ý tưởng | `topic` không tách trước `\|` | `line[1:].split("|")[0]` | PASS |
| 2 | 2 tệp TSV có BOM UTF-8 → chủ đề đầu tiên bị nuốt | PowerShell `Set-Content` ghi BOM | Đọc bằng `utf-8-sig` + `lstrip("\ufeff")` | PASS |
| 3 | Nhóm "Tướng" thiếu 1 ý tưởng (9 thay vì 10) | Khi sửa tay bị mất dòng | Thêm "Xác nhận chọn tướng hai bước" | PASS (100/nhóm) |
| 4 | Nhóm "Sinh vật" có 12 chủ đề | Viết dư 2 chủ đề (VFX boss, Hồi quy) | Cắt về 10 chủ đề | PASS |
| 5 | Tệp mẫu `qtpl_*.py` bị editor từ chối (> 6.000 ký tự) | Giới hạn editor | Chia 2 lần ghi mỗi bộ | PASS |
| 6 | Phương pháp có 101 thay vì 100 | Có thêm `M026B` khi sửa trùng | Đổi sang M101 rồi xoá | PASS (100) |
| 7 | `evidence.json` quá lớn một lần ghi | Giới hạn editor | Chia `evidence_a/b.json` + merge | PASS |
| 8 | Ví dụ trong báo cáo lệch ID (IDEA-0002/0012) | Ghi tay không đối chiếu | Đã đối chiếu lại file thật và sửa | PASS |

**Số vòng sửa**: 8 (đều là lỗi dữ liệu/tool, không phải lỗi gameplay). Không có vòng nào trên 100.

---

## 14. TỔNG HỢP KẾT LUẬN

| Hạng mục | Trạng thái | Ghi chú |
|---|---|---|
| 1.000 ý tưởng (IDEA-0001..1000) | **DONE** | 10×10×10, không trùng, có tier/nguồn |
| 300.000 câu hỏi Q/D/E | **DONE** | 100.000 mỗi bộ, answer=UNKNOWN |
| 100 kế hoạch | **DONE** | có dependency/giả định/rollback |
| 100 phương pháp | **DONE** | có chấm điểm 6 tiêu chí, có trọng số |
| 100 nhóm test (1.000 trường hợp) | **DONE** | PASS 48 / N/A 3 / NOT TESTED 49 |
| 40 hồ sơ VFX | **DONE** | từ 40 skill thật (tntd_skills.yml) |
| Nghiên cứu plugin | **DONE** | 9 ứng viên, 3 loại vì giấy phép |
| Triển khai lô gameplay | **CHƯA** (PROPOSED) | chờ chủ server duyệt |
| Dựng VFX bản thử | **CHƯA** (PROPOSED) | không có client thật |
| Test client/hình ảnh | **NOT TESTED** | 49/100 nhóm |

---

## 15. VIỆC CHỦ SERVER CẦN QUYẾT ĐỊNH

1. **Chọn 1 lô** từ 100 kế hoạch để triển khai trên bản sao. Đề xuất khởi đầu (chi phí thấp, rủi ro thấp):
   - `PLAN-002` Minh bạch trần XP (3-5 ngày, 2-4h, rủi ro Thấp)
   - `PLAN-008` Hiển thị tu vi rõ (1 tuần, 3-6h, rủi ro Thấp)
   - `PLAN-062` Công thức dễ hiểu (1-2 tuần, 4-8h, rủi ro Thấp)
2. Duyệt/không duyệt 4 việc đang mở từ P23.3-A/P23.4-A: phạm vi reset, difficulty Normal,
   sửa `isInSafeZone()`, dùng datapack MIT MoreChineseStructures.
3. Có bổ sung plugin mới không (Not Quests / BetonQuest / UltraDialogue) hay giữ `Quests 5.3.2`.
4. Có cho phép dựng bản thử VFX (dựa trên 40 hồ sơ) rồi test bằng client thật không.

## 16. BƯỚC TIẾP THEO (theo bằng chứng)

1. Chủ server chọn lô → backup + triển khai trên **bản sao** `STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST`
   (port 25577) → chạy `gen_test_matrix.py` cập nhật `evidence.json` cho các test liên quan.
2. Dựng bản thử 1-2 VFX ưu tiên (ví dụ Tôn Ngộ Không) → đo số hiệu ứng → xin client test.
3. Bổ sung đáp án cho các câu Q/D/E thực sự cần quyết định của chủ server (không điền hàng loạt).
4. Khi có client: chụp ảnh/video từng vùng + VFX → cập nhật trạng thái NOT TESTED → TESTED.

