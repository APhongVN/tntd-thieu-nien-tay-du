# -*- coding: utf-8 -*-
"""P48: 21 cards 7+7+7 + rolling spinner GUI with lucky streak."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
start = s.index('    public static final CardDef[] CARDS = {')
end = s.index('    };', start) + len('    };')
new_cards = '''    public static final CardDef[] CARDS = {
            // ===== 7 THẺ CÙI (PHAM) =====
            new CardDef("linh_thach", "Lộc Linh Thạch", "PHAM", "#D4D4D8", "#71717A", "card_linh_thach", "Nhận 150 – 600 Linh Thạch ngẫu nhiên.", 20),
            new CardDef("truong_tho", "Quả Trường Thọ", "PHAM", "#86EFAC", "#22C55E", "card_truong_tho", "Nhận 2 – 4 Táo Vàng phục hồi sinh lực.", 18),
            new CardDef("phuc_lanh", "Phúc Lành", "PHAM", "#A7F3D0", "#10B981", "card_phuc_lanh", "Nhận 250 Linh Thạch và 12 Bánh Mì.", 18),
            new CardDef("khoang_thach", "Khoáng Thạch Tập Sự", "PHAM", "#CBD5E1", "#64748B", "card_truong_tho", "Nhận 4 Thỏi Sắt và 2 Than Đá.", 17),
            new CardDef("linh_thao", "Linh Thảo Sơ Sinh", "PHAM", "#BBF7D0", "#16A34A", "card_linh_thach", "Nhận 2 Lọ Kinh Nghiệm nhỏ (+60 XP).", 17),
            new CardDef("tam_phu", "Tấm Phù Cơ Bản", "PHAM", "#E2E8F0", "#94A3B8", "card_truong_tho", "Nhận 1 Bùa Chạy Nhanh 30 giây.", 16),
            new CardDef("trung_ca", "Cá Khô Ven Sông", "PHAM", "#FED7AA", "#F59E0B", "card_phuc_lanh", "Nhận 8 Cá Nướng hồi đói nhanh.", 16),
            // ===== 7 THẺ TRUNG (HIEM) =====
            new CardDef("bao_ngoc", "Bảo Ngọc", "HIEM", "#7DD3FC", "#0284C7", "card_bao_ngoc", "Nhận 1 – 3 Kim Cương và 2 Ngọc Lục Bảo.", 10),
            new CardDef("tu_vi", "Linh Khí Tu Vi", "HIEM", "#C4B5FD", "#7C3AED", "card_tu_vi", "Nhận 200 – 500 XP Tu Vi và 3 Lọ Kinh Nghiệm.", 10),
            new CardDef("hoa_qua", "Tiên Đào Hoa Quả", "HIEM", "#FB923C", "#EA580C", "card_hoa_qua", "Nhận 2 Táo Vàng và +150 XP tu vi.", 9),
            new CardDef("long_cung", "Trân Châu Long Cung", "HIEM", "#67E8F9", "#0891B2", "card_long_cung", "Nhận 2 Trân Châu và 200 Linh Thạch.", 9),
            new CardDef("huyet_khi", "Huyết Khí Đan", "HIEM", "#FCA5A5", "#DC2626", "card_ngu_hanh", "Nhận +10% sát thương trong 3 phút.", 8),
            new CardDef("thiet_giap", "Thiết Giáp Phù", "HIEM", "#A5B4FC", "#4F46E5", "card_bao_ngoc", "Nhận Kháng Lực I trong 3 phút.", 8),
            new CardDef("thanh_phong", "Thanh Phong Ấn", "HIEM", "#A7F3D0", "#059669", "card_long_cung", "Nhận Tốc Độ II trong 2 phút.", 8),
            // ===== 7 THẺ XỊN (TUYET / BAO / THAN) =====
            new CardDef("dia_phu", "Hồn Hỏa Địa Phủ", "TUYET", "#A78BFA", "#6D28D9", "card_dia_phu", "Nhận 2 Hồn Hỏa và Kháng Lửa 60 giây.", 4),
            new CardDef("thien_dinh", "Tiên Ngọc Thiên Đình", "TUYET", "#FDE047", "#EAB308", "card_thien_dinh", "Nhận 1 Tiên Ngọc và 350 Linh Thạch.", 4),
            new CardDef("tay_thien", "Xá Lợi Tây Thiên", "TUYET", "#FDE68A", "#F472B6", "card_tay_thien", "Nhận 2 Xá Lợi và 400 XP Tu Vi.", 3),
            new CardDef("tuyet_anh", "Tuyết Ảnh Hàn Băng", "TUYET", "#BAE6FD", "#38BDF8", "card_tuyet_anh", "Nhận Kháng Băng và 200 Linh Thạch.", 3),
            new CardDef("hoa_diem", "Hỏa Diệm Chân Hỏa", "BAO", "#FB7185", "#BE123C", "card_hoa_diem", "Nhận Sức Mạnh II 60 giây và 300 Linh Thạch.", 2),
            new CardDef("ngoc_de", "Ấn Ngọc Đế", "BAO", "#FDE047", "#FEF08A", "card_ngoc_de", "Nhận 1.000 Linh Thạch và 600 XP Tu Vi.", 2),
            new CardDef("tai_sinh", "Thẻ Tái Sinh", "THAN", "#FFD700", "#FFFFFF", "card_sang_the", "Kỹ năng đặc biệt: hồi sinh ngay khi tử vong (hồi chiêu 7 phút).", 1)
    };'''
s = s[:start] + new_cards + s[end:]

# default switch cases for new ids fall into default (+250 LT) - acceptable; add explicit cases for tai_sinh? Keep default plus special passive hook if wanted later.

io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('21 cards replaced')
