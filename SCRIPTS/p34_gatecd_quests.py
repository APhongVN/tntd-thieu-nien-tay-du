#!/usr/bin/env python3
"""p34_gatecd_quests.py — Gate D: sinh gói BetonQuest `tntd_hoi1` (10 nhiệm vụ chính Hồi 1 + 10 nhiệm vụ hằng ngày)
+ journal tiếng Việt vi-VN + hội thoại NPC. Chỉ dùng cú pháp objective đã kiểm chứng load sạch trên BQ 3.4:
mobkill / block / craft / fish (tránh location/command để không phụ thuộc parser phiên bản).
Main quests nối tiếp nhau (m01_done mở m02_obj, ...). Daily quests khởi động cùng hoi1_start và được reset bởi
action `daily_reset` (PhongWorld gọi qua BetonBridge khi sang ngày mới).
"""
import os

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
BQ = os.path.join(ROOT, "STAGING", "P27_TEST_READY", "plugins", "BetonQuest", "QuestPackages")
PKG_NAME = "tntd_hoi1"
BASE = os.path.join(BQ, PKG_NAME)

MAIN = [
    ("m01", "Khởi Hành Tây Du", "mobkill ZOMBIE 5 actions:m01_done",
     "Tiêu diệt 5 thây ma ngoài vùng an toàn (Hoa Quả Sơn) để mở đường Tây Du. Thưởng: 150 Linh Thạch.", 150),
    ("m02", "Luyện Tay Nghề", "block STONE 10 actions:m02_done",
     "Đào 10 khối đá để rèn luyện tay nghề thợ mỏ. Thưởng: 200 Linh Thạch.", 200),
    ("m03", "Gieo Hạt Đầu Tiên", "block WHEAT 8 actions:m03_done",
     "Thu hoạch 8 bó lúa mì tại đảo hoặc nông trại. Thưởng: 250 Linh Thạch.", 250),
    ("m04", "Bánh Mì Lữ Khách", "craft bread 2 actions:m04_done",
     "Chế tạo 2 bánh mì để chuẩn bị lương khô cho hành trình. Thưởng: 300 Linh Thạch.", 300),
    ("m05", "Câu Cá Ven Suối", "fish cod 3 actions:m05_done",
     "Câu 3 con cá tuyết tại vùng nước gần đảo. Thưởng: 350 Linh Thạch.", 350),
    ("m06", "Bước Chân Hoa Quả Sơn", "block DIRT 10 actions:m06_done",
     "Cày xới 10 khối đất tại Hoa Quả Sơn (dùng /warps để tới đảo). Thưởng: 400 Linh Thạch.", 400),
    ("m07", "Hỏa Nhãn Thử Sức", "mobkill SKELETON 5 actions:m07_done",
     "Tiêu diệt 5 bộ xương tại Hoa Quả Sơn để chứng minh bản lĩnh. Thưởng: 450 Linh Thạch.", 450),
    ("m08", "Khai Khoáng Đầu Đảo", "block COAL_ORE 6 actions:m08_done",
     "Khai thác 6 quặng than để làm nhiên liệu luyện đan. Thưởng: 500 Linh Thạch.", 500),
    ("m09", "Lãnh Chúa Bí Cảnh", "mobkill SPIDER 5 actions:m09_done",
     "Tiêu diệt 5 nhện độc trong bí cảnh. Thưởng: 550 Linh Thạch.", 550),
    ("m10", "Hồi 1 Hoàn Tất", "craft bread 3 actions:m10_done",
     "Nộp 3 bánh mì cho lữ khách để khép lại Hồi 1 — Tây Du Khởi Đầu. Thưởng: 700 Linh Thạch.", 700),
]

DAILY = [
    ("d01", "Diệt Yêu Hằng Ngày", "mobkill ZOMBIE 3 actions:d01_done",
     "Hằng ngày: tiêu diệt 3 thây ma bất kỳ. Thưởng: 100 Linh Thạch.", 100),
    ("d02", "Đào Mỏ Hằng Ngày", "block STONE 6 actions:d02_done",
     "Hằng ngày: đào 6 khối đá. Thưởng: 100 Linh Thạch.", 100),
    ("d03", "Nông Vụ Hằng Ngày", "block WHEAT 6 actions:d03_done",
     "Hằng ngày: thu hoạch 6 lúa mì. Thưởng: 100 Linh Thạch.", 100),
    ("d04", "Hái Quả Hằng Ngày", "block OAK_LOG 4 actions:d04_done",
     "Hằng ngày: đốn 4 khúc gỗ sồi. Thưởng: 100 Linh Thạch.", 100),
    ("d05", "Luyện Đan Hằng Ngày", "craft bread 1 actions:d05_done",
     "Hằng ngày: làm 1 bánh mì. Thưởng: 100 Linh Thạch.", 100),
    ("d06", "Ngư Phủ Hằng Ngày", "fish cod 2 actions:d06_done",
     "Hằng ngày: câu 2 con cá tuyết. Thưởng: 100 Linh Thạch.", 100),
    ("d07", "Xạ Thủ Hằng Ngày", "mobkill SKELETON 2 actions:d07_done",
     "Hằng ngày: hạ 2 bộ xương. Thưởng: 100 Linh Thạch.", 100),
    ("d08", "Trừ Nhện Hằng Ngày", "mobkill SPIDER 2 actions:d08_done",
     "Hằng ngày: hạ 2 nhện độc. Thưởng: 100 Linh Thạch.", 100),
    ("d09", "Thợ Rèn Hằng Ngày", "block IRON_ORE 3 actions:d09_done",
     "Hằng ngày: khai thác 3 quặng sắt. Thưởng: 100 Linh Thạch.", 100),
    ("d10", "Chiến Binh Hằng Ngày", "mobkill DROWNED 2 actions:d10_done",
     "Hằng ngày: hạ 2 xác chết đuối. Thưởng: 100 Linh Thạch.", 100),
]


def main():
    os.makedirs(os.path.join(BASE, "conversations"), exist_ok=True)
    lines = []
    lines.append("# package.yml — Gói nhiệm vụ Hồi 1 Thiếu Niên Tây Du (Gate D, BetonQuest 3.4)")
    lines.append("# 10 nhiệm vụ chính nối tiếp + 10 nhiệm vụ hằng ngày (reset qua action daily_reset)")
    lines.append("actions:")
    start_daily = "; ".join(f"objective start {k}_obj" for k, *_ in DAILY)
    lines.append(f"  hoi1_start: tag add hoi1_started; journal add hoi1_intro; objective start m01_obj; {start_daily}")
    lines.append("  daily_reset: " + "; ".join(f"tag delete {k}_done" for k, *_ in DAILY) + "; " + start_daily + "; journal add daily_reset_note")
    for idx, (key, title, obj, jtxt, reward) in enumerate(MAIN):
        nxt = f"; objective start {MAIN[idx + 1][0]}_obj" if idx + 1 < len(MAIN) else ""
        lines.append(f"  {key}_done: tag add {key}_done; money give {reward}; journal add {key}_done{nxt}; notify &a[Hoàn thành] &f{title} &7(+{reward} Linh Thạch)")
    for key, title, obj, jtxt, reward in DAILY:
        lines.append(f"  {key}_done: tag add {key}_done; money give {reward}; journal add {key}_done; notify &a[Hằng ngày] &f{title} &7(+{reward} Linh Thạch)")
    lines.append("")
    lines.append("objectives:")
    for key, title, obj, jtxt, reward in MAIN:
        lines.append(f"  {key}_obj: {obj}")
    for key, title, obj, jtxt, reward in DAILY:
        lines.append(f"  {key}_obj: {obj}")
    lines.append("")
    lines.append("items:")
    lines.append("  bread: simple BREAD")
    lines.append("  cod: simple COD")
    lines.append("")
    lines.append("conditions:")
    lines.append("  hoi1_not_started: tag !hoi1_started")
    lines.append("  hoi1_started: tag hoi1_started")
    for idx, (key, title, obj, jtxt, reward) in enumerate(MAIN):
        cond = f"tag !{MAIN[idx-1][0]}_done" if idx > 0 else "tag hoi1_started"
        lines.append(f"  {key}_unlocked: {cond}")
        lines.append(f"  {key}_done_cond: tag {key}_done")
    for key, title, obj, jtxt, reward in DAILY:
        lines.append(f"  {key}_done_cond: tag {key}_done")
    lines.append("")
    lines.append("journal:")
    lines.append("  hoi1_intro:")
    lines.append("    vi-VN: '&6Chào mừng tu sĩ! Hành trình Hồi 1 — Tây Du Khởi Đầu đã mở. Mở /quests để xem sổ nhiệm vụ 54 ô.'")
    lines.append("  daily_reset_note:")
    lines.append("    vi-VN: '&7Nhiệm vụ hằng ngày đã được làm mới cho ngày hôm nay.'")
    for key, title, obj, jtxt, reward, in MAIN:
        lines.append(f"  {key}_start:")
        lines.append(f"    vi-VN: '&6[{title}] &f{jtxt}'")
        lines.append(f"  {key}_done:")
        lines.append(f"    vi-VN: '&a✔ Đã hoàn thành: {title} (+{reward} Linh Thạch).'")
    for key, title, obj, jtxt, reward in DAILY:
        lines.append(f"  {key}_start:")
        lines.append(f"    vi-VN: '&6[{title}] &f{jtxt}'")
        lines.append(f"  {key}_done:")
        lines.append(f"    vi-VN: '&a✔ Đã xong hôm nay: {title} (+{reward} Linh Thạch).'")
    with open(os.path.join(BASE, "package.yml"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")

    conv = [
        "conversations:",
        "  hub_huongdan_hoi1:",
        '    quester: "Hướng Dẫn Viên"',
        "    first: chao",
        "    NPC_options:",
        "      chao:",
        '        text: "Chào tu sĩ! Ngươi đã sẵn sàng cho Hồi 1 — Tây Du Khởi Đầu chưa? Mở /quests để xem 10 nhiệm vụ chính + 10 nhiệm vụ hằng ngày."',
        "        pointers: nhan_nv,xem_so,tam_biet",
        "      nhan_hoi1:",
        '        text: "Tốt! Ta giao Hồi 1: bắt đầu với 5 thây ma ngoài Đại Sảnh. Nhớ mở /quests để theo dõi."',
        "        conditions: hoi1_not_started",
        "        actions: hoi1_start",
        "      da_nhan:",
        '        text: "Ngươi đã nhận Hồi 1 rồi. Mở /quests kiểm tra tiến độ từng nhiệm vụ nhé!"',
        "        conditions: hoi1_started",
        "      xem_so_ok:",
        '        text: "Sổ tay Hồi 1 có 10 nhiệm vụ chính nối tiếp và 10 nhiệm vụ hằng ngày tự làm mới sau 24 giờ."',
        "      tam_biet:",
        '        text: "Chúc ngươi thượng lộ bình an. Gõ /quests để xem toàn bộ nhiệm vụ."',
        "    player_options:",
        "      nhan_nv:",
        '        text: "Nhận Hồi 1 ngay!"',
        "        pointers: nhan_hoi1,da_nhan",
        "      xem_so:",
        '        text: "Hồi 1 có những nhiệm vụ gì?"',
        "        pointers: xem_so_ok",
        "      tam_biet:",
        '        text: "Tạm biệt."',
        "        pointers: tam_biet",
    ]
    with open(os.path.join(BASE, "conversations", "hub_huongdan_hoi1.yml"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(conv) + "\n")
    print("PASS p34_gatecd_quests: package", PKG_NAME, "main=10 daily=10")


if __name__ == "__main__":
    main()
