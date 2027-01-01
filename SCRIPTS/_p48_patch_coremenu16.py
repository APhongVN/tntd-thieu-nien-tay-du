# -*- coding: utf-8 -*-
"""P48: CoreMenu 16 items — move ASK & INFO into main rows (rows already have 4+4+4), total 16."""
import io, sys
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/CoreMenu.java'
s = io.open(p, encoding='utf-8').read()

old = '''        // Hàng 2 (ô 10, 12, 14, 16) — Nhân vật & Chiến đấu (4 ô)
        place(menu, 10, Material.PLAYER_HEAD, "menu.hero-name", "Tướng Tây Du",
                "menu.hero-lore", "Xem 30 tướng & chi tiết 4 chiêu (/hero)", "PhongRpg", "hero");
        place(menu, 12, Material.EMERALD, "menu.heroshop-name", "Cửa Hàng Tướng",
                "menu.heroshop-lore", "Mua đầu tướng bằng Linh Thạch (/heroshop)", "PhongRpg", "heroshop");
        place(menu, 14, Material.BLAZE_ROD, "menu.skills-name", "Kỹ Năng",
                "menu.skills-lore", "Chi tiết 4 chiêu phím 1-4 (/skills)", "PhongSkills", "skills");
        place(menu, 16, Material.DRAGON_BREATH, "Chọn Tộc Tây Du", "Tộc Tây Du",
                "Mua & kích hoạt 7 tộc Tây Du (/toc)", "Mua & kích hoạt 7 tộc Tây Du (/toc)", "PhongRpg", "toc");

        // Hàng 3 (ô 19, 21, 23, 25) — Thế giới & Hoạt động (4 ô)
        place(menu, 19, Material.COMPASS, "menu.islands-name", "Bản Đồ 5 Cõi",
                "menu.islands-lore", "5 thế giới Tây Du độc lập (/warps)", "PhongWorld", "warps");
        place(menu, 21, Material.WRITABLE_BOOK, "menu.quests-name", "Nhiệm Vụ",
                "menu.quests-lore", "15 chặng hành trình & ngày (/nhiemvu)", "PhongWorld", "nhiemvu");
        place(menu, 23, Material.NETHER_STAR, "menu.events-name", "Sự Kiện",
                "menu.events-lore", "Lịch sự kiện giờ VN (/events)", "PhongWorld", "events");
        place(menu, 25, Material.DRAGON_EGG, "menu.boss-name", "Boss Thế Giới",
                "menu.boss-lore", "Săn Boss 3D Ngũ Cõi (/boss)", "PhongBoss", "boss");

        // Hàng 4 (ô 28, 30, 32, 34) — Chế tạo & Kinh tế (4 ô)
        place(menu, 28, Material.ANVIL, "menu.craft-name", "Xưởng Chế Tạo",
                "menu.craft-lore", "Rèn Vũ Khí Cờ & trang bị (/chetao)", "PhongCraft", "chetao");
        place(menu, 30, Material.ENCHANTING_TABLE, "menu.enhance-name", "Cường Hóa",
                "menu.enhance-lore", "Cường hóa vũ khí +0..+12 (/enhance)", "PhongCraft", "enhance");
        base.buttonNoDebounce(menu, 32, icon(Material.GOLD_INGOT, "§6▸ Chợ Đấu Giá",
                List.of("§fMua bán vật phẩm giữa người chơi (/ah)", "§e▸ Bấm để mở /ah")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ah");
        });
        base.buttonNoDebounce(menu, 34, icon(Material.ENCHANTED_BOOK, "§6▸ Phù Chú",
                List.of("§fThư viện sách & bàn phù chú (/ce)", "§e▸ Bấm để mở /enchants")), p2 -> {
            p2.closeInventory();
            p2.performCommand("enchants");
        });

        // Hàng 5 (ô 39, 41) — Hạng & Phúc Lợi Thẻ Bài (2 ô) — TỔNG ĐÚNG 14 MỤC CHÍNH CÂN XỨNG
        base.buttonNoDebounce(menu, 39, icon(Material.NAME_TAG, "§6▸ Hạng & Tu Tiên",
                List.of("§fHuy hiệu pixel, kho /kho & quyền lợi (/rank)", "§e▸ Bấm để mở /rank")), p2 -> {
            p2.closeInventory();
            p2.performCommand("rank");
        });
        base.buttonNoDebounce(menu, 41, icon(Material.CHEST, "§6▸ Thẻ Bài Ngày",
                List.of("§fRút thưởng miễn phí mỗi ngày (/thebai)", "§e▸ Bấm để mở /thebai")), p2 -> {
            p2.closeInventory();
            p2.performCommand("thebai");
        });

        // Thanh đáy (ô 45, 46, 48, 49, 53)
        base.buttonNoDebounce(menu, SLOT_SETTINGS, icon(Material.REDSTONE_TORCH, "§6Cài Đặt",
                List.of("§fTùy chỉnh phím chiêu, La Bàn, giáp", "§e▸ Bấm để mở /settings")), p2 -> {
            p2.closeInventory();
            p2.performCommand("settings");
        });
        base.buttonNoDebounce(menu, SLOT_GUIDE, icon(Material.BOOK, "§6Hướng Dẫn",
                List.of("§fHướng dẫn chi tiết 12 mục (/help)", "§e▸ Bấm để mở /help")), p2 -> {
            p2.closeInventory();
            p2.performCommand("help");
        });
        base.buttonNoDebounce(menu, SLOT_ASK, icon(Material.ENDER_PEARL, "§bTrợ Lý Máy Chủ",
                List.of("§fHỏi đáp thông tin Tây Du (/ask)", "§e▸ Bấm để mở /ask")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ask");
        });
        base.buttonNoDebounce(menu, SLOT_INFO, icon(Material.WRITTEN_BOOK, "§6Thông Tin Máy Chủ",
                List.of("§fThiếu Niên Tây Du · Paper 1.21.11",
                        "§f30 tướng · 120 chiêu · 5 cõi độc lập",
                        "§fHộp thư: §e/mail §8· §fBiệt hiệu: §e/nickname")), p2 -> {
            p2.closeInventory();
            p2.performCommand("mail");
        });
        base.setCloseAt(menu, SLOT_CLOSE);'''

new = '''        // P48 (M2-12 / M6-12): 16 mục chính — Trợ Lý Máy Chủ + Thông Tin Máy Chủ vào hàng chính (hàng 3 và hàng 4)
        // Hàng 2 (ô 10, 12, 14, 16) — Nhân vật & Chiến đấu (4 ô)
        place(menu, 10, Material.PLAYER_HEAD, "menu.hero-name", "Tướng Tây Du",
                "menu.hero-lore", "Xem 30 tướng & chi tiết 4 chiêu (/hero)", "PhongRpg", "hero");
        place(menu, 12, Material.EMERALD, "menu.heroshop-name", "Cửa Hàng Tướng",
                "menu.heroshop-lore", "Mua đầu tướng bằng Linh Thạch (/heroshop)", "PhongRpg", "heroshop");
        place(menu, 14, Material.BLAZE_ROD, "menu.skills-name", "Kỹ Năng",
                "menu.skills-lore", "Chi tiết 4 chiêu phím 1-4 (/skills)", "PhongSkills", "skills");
        place(menu, 16, Material.DRAGON_BREATH, "Chọn Tộc Tây Du", "Tộc Tây Du",
                "Mua & kích hoạt 7 tộc Tây Du (/toc)", "Mua & kích hoạt 7 tộc Tây Du (/toc)", "PhongRpg", "toc");

        // Hàng 3 (ô 19, 21, 23, 25) — Thế giới & Hoạt động (4 ô)
        place(menu, 19, Material.COMPASS, "menu.islands-name", "Bản Đồ 5 Cõi",
                "menu.islands-lore", "5 thế giới Tây Du độc lập (/warps)", "PhongWorld", "warps");
        place(menu, 21, Material.WRITABLE_BOOK, "menu.quests-name", "Nhiệm Vụ",
                "menu.quests-lore", "15 chặng hành trình & ngày (/nhiemvu)", "PhongWorld", "nhiemvu");
        place(menu, 23, Material.NETHER_STAR, "menu.events-name", "Sự Kiện",
                "menu.events-lore", "Lịch sự kiện giờ VN (/events)", "PhongWorld", "events");
        place(menu, 25, Material.DRAGON_EGG, "menu.boss-name", "Boss Thế Giới",
                "menu.boss-lore", "Săn Boss 3D Ngũ Cõi (/boss)", "PhongBoss", "boss");

        // Hàng 4 (ô 28, 30, 32, 34) — Chế tạo, Kinh tế & Hỗ trợ (4 ô)
        place(menu, 28, Material.ANVIL, "menu.craft-name", "Xưởng Chế Tạo",
                "menu.craft-lore", "Rèn Vũ Khí & trang bị (/chetao)", "PhongCraft", "chetao");
        place(menu, 30, Material.ENCHANTING_TABLE, "menu.enhance-name", "Cường Hóa",
                "menu.enhance-lore", "Cường hóa vũ khí +0..+12 (/enhance)", "PhongCraft", "enhance");
        base.buttonNoDebounce(menu, 32, icon(Material.ENDER_PEARL, "§b▸ Trợ Lý Máy Chủ",
                List.of("§fHỏi đáp thông tin Tây Du (/ask)", "§e▸ Bấm để mở /ask")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ask");
        });
        base.buttonNoDebounce(menu, 34, icon(Material.WRITTEN_BOOK, "§6▸ Thông Tin Máy Chủ",
                List.of("§fThiếu Niên Tây Du · Paper 1.21.11",
                        "§f30 tướng · 120 chiêu · 5 cõi độc lập",
                        "§fDiscord: §9discord.gg/thieunientaydu")), p2 -> {
            p2.closeInventory();
            p2.performCommand("mail");
        });

        // Hàng 5 (ô 37, 39, 41, 43) — Kinh tế, Phù chú & Phúc lợi (4 ô) -> tổng 16 mục chính
        base.buttonNoDebounce(menu, 37, icon(Material.GOLD_INGOT, "§6▸ Chợ Đấu Giá",
                List.of("§fMua bán vật phẩm giữa người chơi (/ah)", "§e▸ Bấm để mở /ah")), p2 -> {
            p2.closeInventory();
            p2.performCommand("ah");
        });
        base.buttonNoDebounce(menu, 39, icon(Material.NAME_TAG, "§6▸ Hạng & Tu Tiên",
                List.of("§fHuy hiệu pixel, kho /kho & quyền lợi (/rank)", "§e▸ Bấm để mở /rank")), p2 -> {
            p2.closeInventory();
            p2.performCommand("rank");
        });
        base.buttonNoDebounce(menu, 41, icon(Material.ENCHANTED_BOOK, "§6▸ Phù Chú",
                List.of("§fThư viện sách & bàn phù chú (/ce)", "§e▸ Bấm để mở /enchants")), p2 -> {
            p2.closeInventory();
            p2.performCommand("enchants");
        });
        base.buttonNoDebounce(menu, 43, icon(Material.CHEST, "§6▸ Thẻ Bài Ngày",
                List.of("§fRút thưởng miễn phí mỗi ngày (/thebai)", "§e▸ Bấm để mở /thebai")), p2 -> {
            p2.closeInventory();
            p2.performCommand("thebai");
        });

        // Thanh đáy (45, 46, 48, 53)
        base.buttonNoDebounce(menu, SLOT_SETTINGS, icon(Material.REDSTONE_TORCH, "§6Cài Đặt",
                List.of("§fTùy chỉnh phím chiêu, La Bàn, giáp", "§e▸ Bấm để mở /settings")), p2 -> {
            p2.closeInventory();
            p2.performCommand("settings");
        });
        base.buttonNoDebounce(menu, SLOT_GUIDE, icon(Material.BOOK, "§6Hướng Dẫn",
                List.of("§fHướng dẫn chi tiết 12 mục (/help)", "§e▸ Bấm để mở /help")), p2 -> {
            p2.closeInventory();
            p2.performCommand("help");
        });
        base.setCloseAt(menu, SLOT_CLOSE);'''

if old not in s:
    print('COREMENU ANCHOR NOT FOUND')
else:
    s = s.replace(old, new, 1)
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
    print('CoreMenu 16 items patched')
