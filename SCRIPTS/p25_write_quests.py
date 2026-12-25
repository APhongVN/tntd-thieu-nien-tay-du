import os, io
realms = [
  ("HoaQuaSon", "Hoa Quả Sơn", -600, -600, 1),
  ("LongCung", "Long Cung", 600, -600, 3),
  ("DiaPhu", "Địa Phủ", -600, 600, 5),
  ("ThienDinh", "Thiên Đình", 600, 600, 7),
  ("TayThien", "Tây Thiên", 0, -1400, 9),
]
lines = []
lines.append("# Nhiệm vụ Thiếu Niên Tây Du — 25 nhiệm vụ chuỗi chính (5 cõi × 5) + 3 nhiệm vụ ngày")
lines.append("# Định dạng Quests 5.3.2; phần thưởng trao qua lệnh PhongCore: /tntd reward <player> <linh thạch> <xp> <lý do>")
lines.append("# Tiếng Việt có dấu đầy đủ — giữ nguyên mã hóa UTF-8")
lines.append("quests:")
for rid, rname, rx, rz, rank in realms:
    offsets = [(0, 0, "Cổng vào " + rname), (14, 0, "Điện Tiền " + rname), (0, 14, "Hậu Sơn " + rname), (-14, 0, "Tây Uyển " + rname), (0, -14, "Đông Lĩnh " + rname)]
    for i, (dx, dz, locname) in enumerate(offsets, start=1):
        y = 142
        questId = f"TNTD_{rid}_{i}"
        x = rx + dx
        z = rz + dz
        lines.append(f"  {questId}:")
        lines.append(f"    name: '{questId} · Chuỗi {rname} — {locname}'")
        lines.append(f"    ask-message: 'Hãy thám hiểm và đặt chân đến <gold>{locname}</gold> tại cõi <aqua>{rname}</aqua>.'")
        lines.append(f"    finish-message: 'Tuyệt vời! Bạn đã hoàn thành nhiệm vụ <gold>{locname}</gold> của cõi <aqua>{rname}</aqua>.'")
        if i == 1:
            lines.append("    redo-delay: 0")
        lines.append("    requirements:")
        if i > 1:
            lines.append("      quests:")
            lines.append(f"        - TNTD_{rid}_{i-1}")
            lines.append(f"      fail-requirement-message: 'Hãy hoàn thành nhiệm vụ trước đó trong chuỗi {rname} trước.'")
        lines.append("    stages:")
        lines.append("      ordered:")
        lines.append("        1:")
        lines.append("          locations-to-reach:")
        lines.append(f"            - 'world {x} {y} {z}'")
        lines.append("          reach-location-radii:")
        lines.append("            - 15")
        lines.append("          reach-location-names:")
        lines.append(f"            - '{locname}'")
        lines.append("    rewards:")
        lines.append("      money: 0")
        lines.append("      quest-points: 1")
        lines.append("      commands:")
        lines.append(f"        - 'tntd reward <player> 100 50 nhiemvu_{questId}'")
lines.append("  # ===== 3 nhiệm vụ ngày xoay vòng =====")
dailies = [
  ("TNTD_Daily_1", "Nhiệm vụ ngày 1 — Tuần hành Trung Tâm", "Hãy ghé qua Quảng trường Trung Tâm (khu vực xuất phát) để nhận thưởng tu luyện hằng ngày.", "world 0 143 0", 15, "Quảng trường Trung Tâm"),
  ("TNTD_Daily_2", "Nhiệm vụ ngày 2 — Thăm Hoa Quả Sơn", "Hãy đến cổng Hoa Quả Sơn thăm thú và nhận Linh Thạch hằng ngày.", "world -600 44 -600", 15, "Cổng Hoa Quả Sơn"),
  ("TNTD_Daily_3", "Nhiệm vụ ngày 3 — Dạo chơi Long Cung", "Bậc 3 trở lên có thể đến Long Cung nhận thưởng nhiệm vụ ngày.", "world 600 66 -600", 15, "Cổng Long Cung"),
]
for qid2, name, ask, loc, rad, lname in dailies:
    lines.append(f"  {qid2}:")
    lines.append(f"    name: '{qid2} · {name}'")
    lines.append(f"    ask-message: '{ask}'")
    lines.append("    finish-message: 'Hoàn thành nhiệm vụ ngày — hãy quay lại vào ngày mai để nhận tiếp!'")
    lines.append("    redo-delay: 86400")
    lines.append("    stages:")
    lines.append("      ordered:")
    lines.append("        1:")
    lines.append("          locations-to-reach:")
    lines.append(f"            - '{loc}'")
    lines.append("          reach-location-radii:")
    lines.append(f"            - {rad}")
    lines.append("          reach-location-names:")
    lines.append(f"            - '{lname}'")
    lines.append("    rewards:")
    lines.append("      money: 0")
    lines.append("      quest-points: 1")
    lines.append("      commands:")
    lines.append(f"        - 'tntd reward <player> 200 0 {qid2}'")
out = "\n".join(lines) + "\n"
root = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
for base in [r"SERVER_PAPER\plugins\Quests\storage", r"STAGING\P23_3A_TESTCOPY_20261224\SERVER_PAPER_TEST\plugins\Quests\storage"]:
    p = os.path.join(root, base, "quests.yml")
    io.open(p, "w", encoding="utf-8").write(out)
    print("wrote", p, len(out))
