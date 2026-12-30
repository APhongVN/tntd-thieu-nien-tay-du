# -*- coding: utf-8 -*-
"""Việt hóa an toàn 98 file SuperEnchants YAML (giữ nguyên trigger/actions/costs/conflicts)."""
import os
import re

# id -> (MiniMessage display_name, [description lines with MiniMessage])
TRANSLATIONS = {
    "abiding": ("<gold>Bất Hoại", ["<gray>Giúp vật phẩm <yellow>không bao giờ hỏng<gray>."]),
    "adrenaline": ("<dark_red>Huyết Chiến", ["<gray>Gây thêm sát thương khi máu còn <red>≤ 2 tim<gray>."]),
    "anchor": ("<gray>Bàn Thạch", ["<gray>Tăng mạnh khả năng <aqua>kháng đẩy lùi<gray>."]),
    "angler": ("<blue>Ngư Phủ", ["<gray>Nhận thêm <green>kinh nghiệm<gray> khi câu cá."]),
    "aquabound": ("<blue>Hải Thần", ["<gray>Thở dưới nước và bơi nhanh như cá heo", "<gray>khi cầm <aqua>đinh ba<gray>."]),
    "archer": ("<yellow>Thần Tiễn", ["<gray>Tăng sát thương gây ra từ <yellow>mũi tên<gray>."]),
    "arrowstorm": ("<gold>Vạn Tiễn Quy Tông", ["<gray>Gọi <gold>mưa tên<gray> giáng xuống đầu mục tiêu."]),
    "ascend": ("<white>Đằng Vân", ["<gray>Bấm <aqua>Chuột Phải<gray> để vút bay lên trời cao."]),
    "autoreel": ("<aqua>Tự Thu Cần", ["<gray>Tự động <aqua>giật cần<gray> ngay khi cá cắn câu."]),
    "autosmelt": ("<red>Luyện Kim Tự Động", ["<gray>Tự động <gold>nung chảy quặng<gray> ngay khi đào."]),
    "backstabber": ("<dark_red>Ám Sát", ["<gray>Gây thêm sát thương ở <red>đòn đầu tiên<gray> ngoài giao tranh."]),
    "bait": ("<aqua>Mồi Thần", ["<gray>Cơ hội nhận <green>nhiều chiến lợi phẩm<gray> khi câu cá."]),
    "berserk": ("<dark_red>Cuồng Chiến", ["<gray>Nhận hiệu ứng <red>Sức Mạnh<gray> khi chịu sát thương."]),
    "blastoff": ("<gold>Khí Lưu Bộc Phát", ["<gray>Khi máu thấp, cơ hội <yellow>hất tung lên trời<gray> lúc bị đánh."]),
    "bleed": ("<dark_red>Xuất Huyết", ["<gray>Khiến mục tiêu <red>chảy máu rút dần<gray> theo thời gian."]),
    "blindness": ("<gold>Mù Quáng", ["<gray>Gây <yellow>mù lòa<gray> mục tiêu khi đánh trúng."]),
    "bloodlust": ("<dark_red>Khát Máu", ["<gray>Nhận <red>Sức Mạnh, Hồi Máu và Tốc Độ<gray>", "<gray>khi hạ gục người chơi."]),
    "bounding": ("<aqua>Khinh Công", ["<gray>Nhận <aqua>Bật Cao<gray> khi bắt đầu chạy nhanh."]),
    "concussion": ("<dark_purple>Chấn Não", ["<gray>Giáng đòn nặng làm mục tiêu <light_purple>choáng váng<gray>."]),
    "confusion": ("<dark_purple>Mê Loạn", ["<gray>Khiến mục tiêu <light_purple>hoa mắt chóng mặt<gray> khi trúng đòn."]),
    "consume": ("<green>Thực Khí", ["<gray>Mỗi vài giây tự hồi <green>nửa thanh thức ăn<gray>."]),
    "coward": ("<yellow>Tẩu Thoát", ["<gray>Cơ hội tăng <yellow>tốc độ chạy<gray> khi bị tấn công."]),
    "critical": ("<gold>Chí Mạng Tuyệt Đối", ["<gray>Biến mọi đòn đánh thường thành <gold>đòn chí mạng<gray>."]),
    "cubism": ("<green>Phá Khối", ["<gray>Gây thêm sát thương lên <green>quái dạng khối<gray>."]),
    "dash": ("<aqua>Lướt Gió", ["<gray>Bấm <aqua>Chuột Phải<gray> để lướt nhanh thoát khỏi đối thủ."]),
    "decapitation": ("<dark_red>Trảm Thủ", ["<gray>Cơ hội nhỏ rơi <red>đầu mục tiêu<gray> khi hạ gục người chơi."]),
    "deflecting": ("<aqua>Phản Tiễn", ["<gray>Cơ hội <aqua>bật ngược mũi tên<gray> khỏi giáp."]),
    "detonate": ("<red>Bộc Phá Tiễn", ["<gray>Khiến mũi tên <red>phát nổ<gray> khi chạm mục tiêu."]),
    "disarm": ("<yellow>Đoạt Binh", ["<gray>Cơ hội <yellow>tước vũ khí<gray> trên tay đối thủ."]),
    "dismantle": ("<red>Phá Giáp", ["<gray>Cơ hội <red>giảm độ bền giáp<gray> của đối thủ."]),
    "dodge": ("<aqua>Thân Pháp Né Đòn", ["<gray>Cơ hội <aqua>né hoàn toàn<gray> một đòn tấn công."]),
    "doublestrike": ("<red>Song Kích", ["<gray>Cơ hội gây <red>gấp đôi sát thương<gray> mỗi đòn đánh."]),
    "dragonhunter": ("<light_purple>Đồ Long", ["<gray>Gây thêm sát thương lên <light_purple>Rồng Ender<gray>."]),
    "enderaura": ("<dark_purple>Hư Không Ấn", ["<gray>Tăng số <light_purple>Ngọc Ender<gray> rơi ra khi diệt Enderman."]),
    "enlightened": ("<yellow>Khai Ngộ", ["<gray>Nhận thêm <yellow>kinh nghiệm<gray> khi đào quặng."]),
    "entangle": ("<green>Trói Buộc", ["<gray>Làm <green>chậm mạnh<gray> mục tiêu bị mũi tên bắn trúng."]),
    "excavator": ("<gold>Khai Sơn", ["<gray>Đào cùng lúc <gold>nhiều khối<gray> xung quanh."]),
    "explosive": ("<red>Chân Hỏa Nổ", ["<gray>Ngồi xuống (<yellow>Shift<gray>) để tạo vụ nổ dưới chân."]),
    "famine": ("<dark_green>Cơ Hàn", ["<gray>Khiến đối thủ <green>mất nhanh thức ăn<gray>."]),
    "farmer": ("<green>Nông Thần", ["<gray>Tự động <green>gieo lại hạt giống<gray> khi thu hoạch."]),
    "feast": ("<green>Thôn Phệ", ["<gray>Cơ hội hồi thức ăn bằng cách <green>hút của đối thủ<gray>."]),
    "flippers": ("<blue>Lướt Sóng", ["<gray>Tăng mạnh <aqua>tốc độ bơi<gray> dưới nước."]),
    "fortify": ("<blue>Kim Cang", ["<gray>Nhận <aqua>Kháng Sát Thương<gray> khi bị đánh trúng."]),
    "fortress": ("<gold>Thành Trì", ["<gray>Nhận <gold>tim hấp thụ<gray> khi đỡ đòn bằng khiên."]),
    "freeze": ("<aqua>Đóng Băng", ["<gray>Tạm thời <aqua>đóng băng<gray> đối thủ khi đánh trúng."]),
    "frostbite": ("<blue>Hàn Sương", ["<gray>Làm <aqua>chậm bước chân<gray> mục tiêu khi trúng đòn."]),
    "gravity": ("<dark_purple>Hút Tinh Đại Pháp", ["<gray>Bấm <aqua>Chuột Phải<gray> để kéo đối thủ về phía mình."]),
    "growth": ("<red>Sinh Mệnh", ["<gray>Tăng trực tiếp <red>lượng máu tối đa<gray>."]),
    "harvester": ("<green>Mùa Vàng", ["<gray>Cơ hội tăng <green>sản lượng thu hoạch<gray> nông sản."]),
    "headshot": ("<red>Xuyên Tâm Tiễn", ["<gray>Gây thêm sát thương lớn khi bắn <red>trúng đầu<gray>."]),
    "healthsteal": ("<dark_red>Huyết Tế", ["<gray>Hút <red>máu của mục tiêu<gray> hồi cho bản thân."]),
    "heavy": ("<dark_gray>Trọng Giáp", ["<gray>Tăng mạnh <green>máu tối đa<gray> nhưng giảm tốc độ chạy."]),
    "hellhunter": ("<red>Trảm Ma Địa Ngục", ["<gray>Gây thêm sát thương lên quái ở <red>Địa Ngục<gray>."]),
    "hook": ("<gray>Câu Hồn", ["<gray>Khi thu cần sẽ <yellow>kéo thực thể<gray> bay về phía bạn."]),
    "ignite": ("<red>Hỏa Tiễn", ["<gray>Thiêu đốt mục tiêu bằng <red>mũi tên lửa<gray>."]),
    "inflame": ("<red>Tam Muội Bộc", ["<gray>Bấm <aqua>Chuột Phải<gray> để thiêu đốt quái quanh mình."]),
    "ironclad": ("<white>Thiết Giáp", ["<gray>Tăng độ cứng cáp và <white>chống xuyên giáp<gray>."]),
    "jetpack": ("<gold>Phong Hỏa Luân", ["<gray>Giữ <yellow>Shift<gray> để bay lên trên không trung."]),
    "lavawalker": ("<red>Đạp Hỏa Bộ", ["<gray>Bước đi an toàn trên <red>dung nham<gray> như băng."]),
    "leap": ("<green>Đằng Không", ["<gray>Tăng <green>độ cao khi nhảy<gray> vượt địa hình."]),
    "lifeline": ("<gold>Hồi Sinh Chớp Nhoáng", ["<gray>Sống sót sau đòn chí tử với <red>nửa tim<gray>."]),
    "lightning": ("<yellow>Thiên Lôi", ["<gray>Gọi <yellow>sét đánh<gray> khi tấn công hoặc Chuột Phải."]),
    "lightweight": ("<white>Thân Nhẹ Như Yên", ["<gray>Di chuyển <aqua>nhanh hơn<gray> nhưng giảm nhẹ máu."]),
    "magnet": ("<gray>Từ Trường", ["<gray>Tự động <yellow>hút vật phẩm rơi<gray> gần bạn."]),
    "martyrdom": ("<red>Đồng Quy Vu Tận", ["<gray>Phát nổ khi tử trận để <red>trừng phạt kẻ hạ gục<gray>."]),
    "missile": ("<red>Hỏa Cầu Tiễn", ["<gray>Biến mũi tên thành <red>cầu lửa<gray> uy lực."]),
    "nightowl": ("<dark_blue>Dạ Hành", ["<gray>Tăng sát thương gây ra vào <blue>ban đêm<gray>."]),
    "ninja": ("<dark_gray>Ẩn Sát", ["<gray>Gây thêm sát thương khi đang <gray>ngồi lén (Shift)<gray>."]),
    "nourished": ("<green>Dưỡng Khí", ["<gray>Ăn thức ăn kích hoạt <green>hồi máu<gray>."]),
    "overload": ("<gold>Cương Khí Quá Tải", ["<gray>Cung cấp <gold>tim hấp thụ<gray> thụ động liên tục."]),
    "predator": ("<yellow>Thần Nhãn Truy Tung", ["<gray>Làm mục tiêu trúng đòn <yellow>phát sáng<gray> vài giây."]),
    "rejuvenation": ("<red>Tái Sinh", ["<gray>Tự động <green>hồi phục máu<gray> theo thời gian."]),
    "resilience": ("<gold>Bất Khuất", ["<gray>Cơ hội miễn sát thương khi máu còn <red>≤ 2 tim<gray>."]),
    "retaliation": ("<red>Phản Chấn", ["<gray>Phản lại một phần <red>sát thương<gray> khi đỡ bằng khiên."]),
    "shockwave": ("<gold>Chấn Thiên Ba", ["<gray>Bấm <aqua>Chuột Phải<gray> tạo sóng đẩy lùi kẻ địch gần."]),
    "skullcrusher": ("<white>Phá Cốt", ["<gray>Gây thêm sát thương lên <white>bộ xương (Skeleton)<gray>."]),
    "slaughter": ("<red>Sát Lục", ["<gray>Gây thêm sát thương lên <red>sinh vật hiền<gray>."]),
    "soulbound": ("<light_purple>Khóa Hồn", ["<gray>Giữ lại <light_purple>vật phẩm này<gray> khi tử trận."]),
    "speed": ("<aqua>Thần Hành", ["<gray>Tăng trực tiếp <aqua>tốc độ di chuyển<gray>."]),
    "spiritlink": ("<light_purple>Linh Hồn Liên Kết", ["<gray>Nhận <light_purple>tim hấp thụ<gray> mỗi khi hạ gục."]),
    "spotlight": ("<yellow>Tuệ Nhãn", ["<gray>Nhìn rõ mọi vật trong <yellow>bóng tối<gray>."]),
    "stealth": ("<dark_gray>Tàng Hình Chi Thuật", ["<gray>Quái hung dữ <gray>bỏ qua bạn<gray> khi ngồi lén."]),
    "swapper": ("<light_purple>Hoán Vị", ["<gray>Đổi vị trí với <light_purple>mục tiêu<gray> khi đánh trúng."]),
    "teleport": ("<dark_purple>Thuấn Di", ["<gray>Bấm <aqua>Chuột Phải<gray> cầm kiếm để dịch chuyển tới trước."]),
    "tempest": ("<aqua>Lôi Bạo", ["<gray>Triệu hồi <yellow>tia sét<gray> giáng xuống kẻ vừa bị hạ."]),
    "thanos": ("<dark_purple>Diệt Thế Chỉ", ["<gray>Cơ hội cắt giảm <red>một nửa máu<gray> đối thủ."]),
    "tiller": ("<green>Khai Hoang", ["<gray>Cuốc đất <green>phạm vi rộng<gray> mỗi lần Chuột Phải."]),
    "timber": ("<green>Đốn Mộc", ["<gray>Chặt một khối gỗ sẽ <green>đốn cả thân cây<gray>."]),
    "updraft": ("<white>Toàn Phong", ["<gray>Cơ hội <aqua>hất tung kẻ tấn công<gray> lên không."]),
    "vampiric": ("<dark_red>Huyết Tiễn", ["<gray>Hút <red>máu mục tiêu<gray> khi bắn trúng bằng cung."]),
    "vanish": ("<white>Ẩn Thân", ["<gray>Cơ hội <white>tàng hình ngắn<gray> khi bị đánh trúng."]),
    "veinminer": ("<aqua>Mạch Khoáng", ["<gray>Đào một khối sẽ thu gọn <aqua>cả mạch quặng<gray>."]),
    "venom": ("<dark_green>Độc Ấn", ["<gray>Gây hiệu ứng <green>trúng độc<gray> lên mục tiêu khi trúng đòn."]),
    "warlord": ("<gold>Chiến Thần", ["<gray>Nhận <gold>tim hấp thụ<gray> khi hạ gục kẻ địch."]),
    "weaken": ("<gray>Suy Nhược", ["<gray>Cơ hội gây <gray>suy yếu<gray> lên đối thủ."]),
    "windrunner": ("<green>Ngự Phong", ["<gray>Nhận <aqua>tăng tốc<gray> ngay khi bắt đầu chạy nhanh."]),
    "withering": ("<dark_gray>Khô Héo", ["<gray>Cơ hội gây hiệu ứng <dark_gray>khô héo (Wither)<gray>."]),
    "xpboost": ("<green>Tụ Linh", ["<gray>Nhận thêm <green>kinh nghiệm<gray> khi hạ quái và người chơi."]),
}


def patch_yaml_text(text, disp, desc_lines):
    lines = text.splitlines()
    out = []
    i = 0
    replaced_name = False
    replaced_desc = False
    while i < len(lines):
        ln = lines[i]
        if ln.startswith("display_name:") and not replaced_name:
            esc = disp.replace('"', '\\"')
            out.append(f'display_name: "{esc}"')
            replaced_name = True
            i += 1
            continue
        if ln.startswith("description:") and not replaced_desc:
            out.append("description:")
            for dl in desc_lines:
                esc = dl.replace('"', '\\"')
                out.append(f'  - "{esc}"')
            replaced_desc = True
            i += 1
            while i < len(lines) and (lines[i].startswith("  -") or lines[i].startswith("  ") and not re.match(r"^[a-z_]+:", lines[i])):
                # Chỉ bỏ qua các dòng con của description
                if lines[i].strip().startswith("-") or lines[i].strip() == "":
                    i += 1
                else:
                    break
            continue
        out.append(ln)
        i += 1
    return "\n".join(out) + ("\n" if text.endswith("\n") else ""), replaced_name, replaced_desc


def main():
    dirs = [
        r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P38_SMOKE_TEST\plugins\SuperEnchants\enchants",
        r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\STAGING\P27_TEST_READY\plugins\SuperEnchants\enchants",
    ]
    for d in dirs:
        if not os.path.isdir(d):
            print("SKIP missing:", d)
            continue
        patched = 0
        missing = []
        for fn in sorted(os.listdir(d)):
            if not fn.endswith(".yml"):
                continue
            eid = fn[:-4]
            if eid not in TRANSLATIONS:
                continue
            fp = os.path.join(d, fn)
            raw = open(fp, "r", encoding="utf-8").read()
            disp, desc = TRANSLATIONS[eid]
            new_text, ok_n, ok_d = patch_yaml_text(raw, disp, desc)
            if not (ok_n and ok_d):
                missing.append((eid, ok_n, ok_d))
            else:
                with open(fp, "w", encoding="utf-8", newline="\n") as f:
                    f.write(new_text)
                patched += 1
        print(f"DIR={os.path.basename(os.path.dirname(os.path.dirname(os.path.dirname(d))))} patched={patched} issues={missing}")


if __name__ == "__main__":
    main()
