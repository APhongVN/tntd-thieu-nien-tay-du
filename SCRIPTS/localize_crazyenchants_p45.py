# -*- coding: utf-8 -*-
"""Localize CrazyEnchantments (config, Messages, Enchantment-Types, Enchantments 105, Tinker, GKitz)
to Vietnamese for TNTD Wave P45, preserving all internal keys, sounds, materials, and placeholders.
Copies localized configs to both P38_SMOKE_TEST and P27_TEST_READY.
"""
import pathlib
import re
import shutil

ROOT = pathlib.Path(r'C:\Users\ASUS\Desktop\TNTD_WORKSPACE')
P38_CE = ROOT / 'STAGING' / 'P38_SMOKE_TEST' / 'plugins' / 'CrazyEnchantments'
P27_CE = ROOT / 'STAGING' / 'P27_TEST_READY' / 'plugins' / 'CrazyEnchantments'

# 105 enchantments: key -> (Vietnamese display name, color/style prefix, short Vietnamese description lines)
ENCH_VI = {
    'Glowing': ('Hào Quang', '&e', ['Cho hiệu ứng nhìn trong bóng tối', 'khi đội mũ trên đầu.']),
    'BurnShield': ('Hỏa Khiên', '&6', ['Cho khả năng kháng lửa hoàn toàn', 'khi mặc trang bị giáp.']),
    'Piercing': ('Xuyên Giáp', '&c', ['Có tỉ lệ gây sát thương gấp đôi', 'lên mục tiêu khi bắn trúng.']),
    'OverLoad': ('Bạo Huyết', '&c&l', ['Tăng giới hạn máu tối đa', 'khi mặc trên người.']),
    'SelfDestruct': ('Tự Bạo', '&4', ['Khi tử trận sẽ tạo vụ nổ lớn', 'ngay tại vị trí ngã xuống.']),
    'Springs': ('Lò Xo', '&a', ['Tăng nhẹ độ cao bước nhảy', 'khi mang ủng.']),
    'Gears': ('Thần Tốc', '&b', ['Tăng tốc độ di chuyển', 'khi mang ủng trên chân.']),
    'Hulk': ('Lực Sĩ', '&4', ['Tăng sức mạnh và chống chịu', 'nhưng giảm nhẹ tốc chạy.']),
    'Mermaid': ('Ngư Nhân', '&3', ['Cho phép thở dưới nước vô hạn', 'khi đội mũ.']),
    'Ninja': ('Ẩn Sát', '&8', ['Tăng tốc độ chạy và máu tối đa', 'khi mặc giáp.']),
    'Vampire': ('Huyết Quỷ', '&c', ['Có tỉ lệ hồi phục sinh lực', 'trong lúc giao chiến.']),
    'LifeSteal': ('Hút Máu', '&4', ['Có tỉ lệ hút sinh lực từ đối thủ', 'chuyển về cho bản thân.']),
    'Doctor': ('Thần Y', '&a', ['Có tỉ lệ hồi máu cho đồng đội', 'khi bắn trúng bằng cung.']),
    'Boom': ('Nổ Phá', '&6', ['Có tỉ lệ triệu hồi thuốc nổ', 'tại nơi mũi tên rơi xuống.']),
    'Venom': ('Độc Tiễn', '&2', ['Có tỉ lệ gây hiệu ứng trúng độc', 'lên kẻ trúng mũi tên.']),
    'DoubleDamage': ('Song Kích', '&c&l', ['Có tỉ lệ giáng đòn sát thương', 'gấp đôi lên mục tiêu.']),
    'SlowMo': ('Chậm Rãi', '&b', ['Có tỉ lệ làm chậm tốc chạy', 'của kẻ địch khi trúng đòn.']),
    'Blindness': ('Mù Lòa', '&8', ['Có tỉ lệ khiến đối thủ bị mù', 'khi trúng chém.']),
    'Viper': ('Xà Độc', '&2', ['Có tỉ lệ tiêm chất độc nguy hiểm', 'vào đối thủ khi giao chiến.']),
    'AntiGravity': ('Khinh Công', '&d', ['Tăng cao lực bật nhảy', 'khi mang ủng.']),
    'FastTurn': ('Liệt Phong', '&e', ['Có tỉ lệ gia tăng sát thương', 'khi xoay chuyển đòn chém.']),
    'LightWeight': ('Nhẹ Nhàng', '&b', ['Có tỉ lệ tăng tốc độ đánh', 'trong lúc chiến đấu.']),
    'Blessed': ('Thanh Tẩy', '&e', ['Có tỉ lệ xóa bỏ mọi hiệu ứng xấu', 'trên bản thân khi chém.']),
    'FeedMe': ('No Đủ', '&6', ['Có tỉ lệ hồi điểm đói', 'trong khi giao chiến.']),
    'Dizzy': ('Choáng Váng', '&5', ['Có tỉ lệ làm đối thủ hoa mắt', 'khi bị bổ trúng.']),
    'Berserk': ('Cuồng Chiến', '&4&l', ['Có tỉ lệ tăng mạnh sức mạnh', 'nhưng giảm tốc đào.']),
    'Cursed': ('Nguyền Rủa', '&5', ['Có tỉ lệ gây mỏi tay nặng', 'lên mục tiêu.']),
    'Rekt': ('Tàn Phá', '&4&l', ['Có tỉ lệ bổ ra sát thương', 'gấp đôi bình thường.']),
    'TreeFeller': ('Đốn Mộc', '&2', ['Chặt hạ cả thân cây cực nhanh', 'chỉ với vài nhát rìu.']),
    'Enlightened': ('Khai Ngộ', '&e', ['Có tỉ lệ hồi máu tức thì', 'khi bị đối thủ tấn công.']),
    'Freeze': ('Đóng Băng', '&b', ['Có tỉ lệ làm chậm đối phương', 'khi đánh trúng bạn.']),
    'Fortify': ('Củng Cố', '&7', ['Có tỉ lệ khiến kẻ tấn công', 'bị suy yếu sát thương.']),
    'Molten': ('Dung Nham', '&6', ['Có tỉ lệ thiêu cháy kẻ địch', 'dám tấn công bạn.']),
    'PainGiver': ('Phản Độc', '&2', ['Có tỉ lệ khiến kẻ đánh trúng', 'bị nhiễm độc nặng.']),
    'Savior': ('Cứu Thế', '&a', ['Có tỉ lệ giảm một nửa', 'sát thương nhận vào.']),
    'Nursery': ('Tĩnh Dưỡng', '&a', ['Có tỉ lệ tự hồi sinh lực', 'trong khi bước đi.']),
    'AutoSmelt': ('Tự Nung', '&6', ['Có tỉ lệ tự động nung quặng', 'và rơi nhiều thỏi hơn.']),
    'Experience': ('Giàu Kinh Nghiệm', '&a', ['Có tỉ lệ nhận gấp đôi kinh nghiệm', 'khi khai thác quặng.']),
    'Telepathy': ('Hút Khoáng', '&d', ['Tự động chuyển vật phẩm đào được', 'thẳng vào túi đồ.']),
    'Haste': ('Thần Công', '&e', ['Tăng tốc độ đào khoáng', 'khi cầm công cụ trên tay.']),
    'Oxygenate': ('Dưỡng Khí', '&3', ['Cho phép thở dưới nước', 'khi cầm công cụ này.']),
    'IceFreeze': ('Hàn Tiễn', '&b', ['Có tỉ lệ đóng băng chậm bước', 'mục tiêu trúng tên.']),
    'Lightning': ('Lôi Tiễn', '&e&l', ['Có tỉ lệ giáng thiên lôi', 'tại nơi mũi tên rơi xuống.']),
    'Decapitation': ('Trảm Thủ', '&4', ['Có tỉ lệ rơi đầu mục tiêu', 'khi hạ gục.']),
    'Confusion': ('Mê Hoặc', '&5', ['Có tỉ lệ gây buồn nôn choáng váng', 'lên đối thủ.']),
    'Disarmer': ('Tước Giáp', '&c', ['Có tỉ lệ làm rơi một mảnh giáp', 'ngẫu nhiên của đối thủ.']),
    'Execute': ('Kết Liễu', '&4&l', ['Tăng mạnh sức mạnh khi đối thủ', 'còn ít sinh lực.']),
    'Headless': ('Đoạt Thủ', '&4', ['Có tỉ lệ thu thập đầu kẻ địch', 'sau khi hạ gục.']),
    'Inquisitive': ('Tri Thức', '&b', ['Tăng mạnh lượng kinh nghiệm rơi', 'theo cấp độ phù chú.']),
    'Insomnia': ('Mất Ngủ', '&5', ['Chịu hiệu ứng chậm và hoa mắt', 'đổi lại tỉ lệ sát thương đôi.']),
    'Nutrition': ('Dinh Dưỡng', '&6', ['Có tỉ lệ hồi thanh thức ăn', 'khi đang chiến đấu.']),
    'Obliterate': ('Oanh Kích', '&c', ['Có tỉ lệ đánh bay đối thủ', 'lui thật xa về sau.']),
    'Paralyze': ('Tê Liệt', '&7', ['Có tỉ lệ làm kẻ địch tê liệt', 'chậm chạp nặng nề.']),
    'SkillSwipe': ('Đoạt Tu Vi', '&d', ['Có tỉ lệ đánh cắp kinh nghiệm', 'của kẻ địch khi chém.']),
    'Snare': ('Bẫy Trói', '&2', ['Có tỉ lệ trói chậm và làm yếu', 'tốc độ đánh kẻ địch.']),
    'Trap': ('Giam Cầm', '&8', ['Có tỉ lệ giảm mạnh tốc chạy', 'khóa chân đối thủ.']),
    'Wither': ('Héo Úa', '&8', ['Có tỉ lệ gây hiệu ứng héo úa', 'bào mòn máu đối phương.']),
    'Rage': ('Phẫn Nộ', '&4&l', ['Đánh trúng liên tục sẽ cộng dồn', 'sát thương ngày càng khủng.']),
    'Valor': ('Dũng Khí', '&6', ['Tăng khả năng chống chịu sát thương', 'theo cấp độ phù chú.']),
    'SmokeBomb': ('Khói Độc', '&8', ['Có tỉ lệ gây mù và chậm kẻ địch', 'giúp bạn thoát thân an toàn.']),
    'Drunk': ('Túy Quyền', '&6', ['Tăng sức mạnh vượt trội', 'nhưng giảm tốc chạy và đào.']),
    'Voodoo': ('Vu Cổ', '&5', ['Có tỉ lệ nguyền yếu sát thương', 'lên kẻ đánh trúng bạn.']),
    'MultiArrow': ('Liên Tiễn', '&b', ['Có tỉ lệ bắn ra nhiều mũi tên', 'cùng một lúc.']),
    'Recover': ('Tái Sinh', '&a', ['Khi hạ gục kẻ địch sẽ nhận', 'giáp ảo và hồi máu.']),
    'Cactus': ('Gai Độc', '&2', ['Có tỉ lệ phản lại sát thương', 'lên kẻ tấn công bạn.']),
    'Rocket': ('Phi Tiễn', '&e', ['Khi gần hết máu có tỉ lệ', 'bật ngược lùi xa để thoát thân.']),
    'Adrenaline': ('Kích Huyết', '&c', ['Khi máu thấp sẽ có tỉ lệ', 'tăng vọt tốc độ chạy.']),
    'Angel': ('Thiên Sứ', '&e&l', ['Hồi máu liên tục cho đồng đội', 'ở gần xung quanh bạn.']),
    'HellForged': ('Địa Hỏa Luyện', '&6', ['Có tỉ lệ tự sửa chữa độ bền', 'trang bị khi đang bước đi.']),
    'Commander': ('Thống Lĩnh', '&e', ['Tăng tốc độ đào cho đồng đội', 'đứng gần xung quanh bạn.']),
    'StormCaller': ('Hô Phong Hoán Vũ', '&b&l', ['Có tỉ lệ gọi tia sét đánh thẳng', 'xuống đầu kẻ địch.']),
    'Leadership': ('Chiến Ý', '&6', ['Tăng mạnh sát thương tấn công', 'khi có đồng đội ở gần.']),
    'Implants': ('Dưỡng Sinh', '&a', ['Tự động hồi thanh thức ăn', 'liên tục khi di chuyển.']),
    'Wings': ('Ngự Phong', '&f&l', ['Cho phép bay lượn tự do', 'trong khu vực lãnh địa riêng.']),
    'VeinMiner': ('Đào Mạch Khoáng', '&b&l', ['Khai thác toàn bộ mạch quặng liền kề', 'cấp càng cao phá càng nhiều.']),
    'Blast': ('Nổ Hầm', '&6&l', ['Đào khối theo vùng 3 × cấp × 3', 'siêu nhanh và gọn.']),
    'Furnace': ('Lò Luyện', '&6', ['Luôn tự nung chảy mọi quặng đào', 'thành thỏi ngay lập tức.']),
    'Blizzard': ('Bão Tuyết', '&b', ['Làm chậm mọi kẻ địch trong', 'bán kính 3 ô xung quanh.']),
    'AcidRain': ('Mưa Axit', '&2', ['Gây trúng độc mọi kẻ địch', 'trong bán kính 3 ô.']),
    'SandStorm': ('Bão Cát', '&e', ['Làm mù mọi kẻ địch đứng trong', 'bán kính 3 ô xung quanh.']),
    'Radiant': ('Thái Dương', '&6', ['Thiêu đốt kẻ địch xung quanh', 'trong bán kính 3 ô.']),
    'Intimidate': ('Uy Áp', '&5', ['Làm suy yếu kẻ địch đứng trong', 'bán kính 3 ô xung quanh.']),
    'Pull': ('Hút Hồn', '&d', ['Có tỉ lệ kéo bật kẻ địch', 'bay ngược lại về phía bạn.']),
    'Tamer': ('Ngự Thú', '&a', ['Triệu hồi bầy sói trung thành', 'khi bạn rơi vào nguy hiểm.']),
    'Guards': ('Hộ Vệ', '&7', ['Triệu hồi Người Sắt bảo vệ', 'khi bạn gần hết máu.']),
    'Infestation': ('Trùng Triều', '&8', ['Triệu hồi bọ Ender và sâu đá', 'hỗ trợ khi nguy cấp.']),
    'Necromancer': ('Triệu Hồn', '&5', ['Triệu hồi thây ma chiến đấu', 'giúp bạn lúc gặp nguy.']),
    'BeeKeeper': ('Ngự Phong Sư', '&e', ['Triệu hồi đàn ong tấn công', 'khi bạn bị vây hãm.']),
    'Maneuver': ('Thân Pháp', '&b', ['Có tỉ lệ né tránh hoàn toàn', 'một đòn tấn công.']),
    'Crouch': ('Thủ Thế', '&7', ['Khi ngồi lén sẽ giảm &610% (+5%/cấp)', 'sát thương nhận vào.']),
    'Shockwave': ('Chấn Động', '&e', ['Có tỉ lệ hất văng kẻ địch', 'mỗi khi chúng đánh trúng bạn.']),
    'SystemReboot': ('Hoán Cốt', '&d&l', ['Có tỉ lệ hồi đầy sinh lực', 'khi bị đánh lúc gần chết.']),
    'Sticky-Shot': ('Tơ Nhện', '&f', ['Có tỉ lệ tạo mạng nhện trói chân', 'tại nơi mũi tên rơi.']),
    'Disorder': ('Loạn Pháp', '&5', ['Có tỉ lệ xáo trộn thanh đồ nhanh', 'của kẻ địch khi chém.']),
    'Charge': ('Xung Phong', '&e', ['Khi hạ gục đối thủ, bạn và đồng đội', 'gần đó đều tăng tốc chạy.']),
    'Revenge': ('Báo Thù', '&4', ['Khi đồng đội gần bị hạ gục', 'bạn nhận tốc chạy, hồi máu, tốc đánh.']),
    'BattleCry': ('Chiến Hống', '&c', ['Có tỉ lệ &610% (+5%/cấp) &7hất văng', 'kẻ địch xung quanh khi giao chiến.']),
    'DemonForged': ('Ma Hỏa', '&4', ['Có tỉ lệ &610% (+5%/cấp) &7làm hỏng nhanh', 'độ bền giáp của đối thủ.']),
    'Famished': ('Hút Thể Lực', '&6', ['Có tỉ lệ &610% (+5%/cấp) &7gây đói', 'lên đối thủ khi tấn công.']),
    'GreenThumb': ('Linh Nông', '&a', ['Chuột phải cây giống có &610% (+10%/cấp)', 'làm chín ngay tức thì.']),
    'Harvester': ('Gặt Nhanh', '&a', ['Thu hoạch nông sản chín tự động', 'trên vùng 3×3 xung quanh.']),
    'Tiller': ('Cày Ruộng', '&6', ['Xới đất tự động mở rộng', 'ra toàn vùng 3×3.']),
    'Planter': ('Gieo Hạt', '&a', ['Khi xới đất sẽ tự động gieo hạt', 'từ tay phụ hoặc túi đồ.']),
    'Cyborg': ('Cơ Khí', '&b', ['Tăng tốc độ chạy, sức mạnh', 'và nhảy cao khi mặc giáp.']),
    'Sniper': ('Thần Tiễn', '&2', ['Bắn trúng mục tiêu có tỉ lệ cao', 'gây sát thương độc cực mạnh.']),
}

TYPE_VI = {
    'Helmet': 'Mũ', 'Boots': 'Ủng', 'Armor': 'Giáp', 'Bow': 'Cung',
    'Sword': 'Kiếm', 'Axe': 'Rìu', 'Hoe': 'Cuốc đất', 'PickAxe': 'Cuốc mỏ',
    'Tool': 'Công cụ', 'Damaged-Items': 'Trang bị có độ bền',
}

def localize_config(src: pathlib.Path):
    txt = src.read_text('utf-8')
    replacements = [
        ("Prefix: '&8[&aCrazyEnchantments&8]: '", "Prefix: '&8[&6TNTD&8] &7'"),
        ("InvName: '&4&l&nCrazy Enchanter'", "InvName: '&6&l✦ Phù Chú Tây Du ✦'"),
        ("    - '&7Drag book and drop on Item.'\n    - '&7Right click for more Info.'\n    - ''\n    - '%description%'\n    - ''\n    - '&4%destroy_rate%% Destroy Chance'\n    - '&a%success_rate%% Success Chance'",
         "    - '&7Kéo sách thả vào trang bị để ép.'\n    - '&7Chuột phải để xem chi tiết.'\n    - ''\n    - '%description%'\n    - ''\n    - '&c%destroy_rate%% &7Tỉ lệ phá hủy'\n    - '&a%success_rate%% &7Tỉ lệ thành công'"),
        ("Name: '&8&l&nA Lost %category%&8&l&n Book'", "Name: '&8[&eCổ Tịch&8] &7Sách %category% &7Thất Truyền'"),
        ("      - '&7This book has been lost for centuries'\n      - '&7It is said to be an enchantment book from %category%'\n      - '&7But you must clean it off to find out what kind it is.'\n      - '&7&l(&6&l!&7&l) &7Right Click to clean off.'",
         "      - '&7Cuốn cổ tịch thất lạc hàng trăm năm,'\n      - '&7tương truyền thuộc bậc %category%&7.'\n      - '&7Hãy lau bụi để giải mã phù chú.'\n      - '&e▸ Chuột phải để khai mở.'"),
        ("Name: '&e&lThe Grand Scrambler'", "Name: '&e&lLinh Phù Tẩy Luyện'"),
        ("GUIName: '&e&lThe Grand Scrambler'", "GUIName: '&e&lLinh Phù Tẩy Luyện'"),
        ("Name: '&8Rolling the &eScrambler'", "Name: '&8Đang xoay &eLinh Phù'"),
        ("Name: '&c&lPointer'", "Name: '&c&lKim Chỉ'"),
        ("Name: '&5&lSlot &b&lCrystal'", "Name: '&d&lLinh Tinh Mở Ô'"),
        ("GUIName: '&5&lSlot &b&lCrystal'", "GUIName: '&d&lLinh Tinh Mở Ô'"),
        ("Name: '&c&lGKitz'", "Name: '&6&lBộ Quà Phù Chú'"),
        ("Protected: '&6Ancient Protection'", "Protected: '&6❖ Hộ Mệnh Cổ Đại'"),
        ("Name: '&5&lProtection &b&lCrystal'", "Name: '&b&lTinh Thạch Hộ Mệnh'"),
        ("GUIName: '&5&lProtection &b&lCrystal'", "GUIName: '&b&lTinh Thạch Hộ Mệnh'"),
        ("Name: '&7&lThe &b&lBlack &9&lSmith'", "Name: '&6&lLò Rèn Phù Chú'"),
        ("GUIName: '&8&lThe Black Smith'", "GUIName: '&8Lò Rèn Phù Chú'"),
        ("None: '&c&lNo Results'", "None: '&cChưa có kết quả'"),
        ("Found: '&c&lCost: &6&l%cost%XP'", "Found: '&7Chi phí: &e%cost% XP'"),
        ("Name: '&7&lThe &b&lCrazy &9&lTinkerer'", "Name: '&b&lBàn Tái Chế Phù Chú'"),
        ("Name: '&eInfo on the Enchantments'", "Name: '&eCẩm Nang Phù Chú'"),
        ("Name: '&7Mystery Dust'", "Name: '&dBụi Huyền Bí'"),
        ("GUIName: '&aMagical Angel Dust'", "GUIName: '&aLinh Phấn Tăng Tỉ Lệ'"),
        ("Name: '&aMagical Angel Dust'", "Name: '&aLinh Phấn Tăng Tỉ Lệ'"),
        ("GUIName: '&eMagical Fixing Dust'", "GUIName: '&eLinh Phấn Giảm Phá'"),
        ("Name: '&eMagical Fixing Dust'", "Name: '&eLinh Phấn Giảm Phá'"),
        ("Name: '&7Failed Dust'", "Name: '&7Tro Tàn Phế Phẩm'"),
        ("Name: '&8&l&nBlack Scroll'", "Name: '&8&lHắc Thư Gỡ Phù'"),
        ("GUIName: '&7Black Scroll'", "GUIName: '&8Hắc Thư Gỡ Phù'"),
        ("Name: '&e&lWhite Scroll'", "Name: '&f&lBạch Thư Hộ Bảo'"),
        ("GUIName: '&7White Scroll'", "GUIName: '&fBạch Thư Hộ Bảo'"),
        ("ProtectedName: '&b&lPROTECTED'", "ProtectedName: '&b❖ ĐÃ BẢO VỆ'"),
        ("Name: '&d&lTransmog Scroll'", "Name: '&d&lThiên Thư Sắp Xếp'"),
        ("GUIName: '&dTransmog Scroll'", "GUIName: '&dThiên Thư Sắp Xếp'"),
        ("    Name: '&a&l&nCommon'", "    Name: '&a&l◆ Phổ Thông'"),
        ("    Name: '&9&l&nRare'", "    Name: '&b&l▲ Linh Phẩm'"),
        ("    Name: '&4&l&nLegendary'", "    Name: '&6&l★ Truyền Thuyết'"),
        ("    Name: '&5&l&nMythical'", "    Name: '&d&l❖ Thần Thoại'"),
        ("&b>>&7&nClick to open&b<<", "&e▸ Bấm để mở"),
        ("&b>>&7&nClick to view&b<<", "&e▸ Bấm để xem"),
        ("&eCost: &6&l20 &6XP Levels", "&7Giá: &e20 &7cấp XP"),
        ("&eCost: &6&l40 &6XP Levels", "&7Giá: &e40 &7cấp XP"),
        ("&eCost: &6&l60 &6XP Levels", "&7Giá: &e60 &7cấp XP"),
        ("&eCost: &6&l120 &6XP Levels", "&7Giá: &e120 &7cấp XP"),
        ("&eCost: &a&l$500", "&7Giá: &e500 Linh Thạch"),
        ("&eCost: &a&l$800", "&7Giá: &e800 Linh Thạch"),
        ("&eCost: &a&l$1000", "&7Giá: &e1000 Linh Thạch"),
        ("&eCost: &a&l$2000", "&7Giá: &e2000 Linh Thạch"),
        ("&eCost: &a&l$200", "&7Giá: &e200 Linh Thạch"),
        ("&c&lCost: &6&l$1000", "&7Giá: &e1000 Linh Thạch"),
        ("&c&lCost: &6&l$2000", "&7Giá: &e2000 Linh Thạch"),
        ("&c&lCost: &6&l$3000", "&7Giá: &e3000 Linh Thạch"),
        ("&c&lCost: &6&l$10000", "&7Giá: &e10000 Linh Thạch"),
        ("      - '&7Dust allows you to bring'\n      - '&7up your &aSuccess Rate&7.'",
         "      - '&fTăng tỉ lệ &aép thành công &fcho sách.'"),
        ("      - '&7Dust allows you to bring'\n      - '&7down your &4Destroy Rate&7.'",
         "      - '&fGiảm tỉ lệ &cphá hủy &fcho sách.'"),
        ("      - '&a+%percent%% Success Rate'\n      - '&7Apply to an Enchantment Book to'\n      - '&7Increase the Success Rate by &e%percent%%'",
         "      - '&a+%percent%% &fTỉ lệ thành công'\n      - '&7Kéo thả vào sách phù chú để tăng.'"),
        ("      - '&c-%percent%% Destroy Rate'\n      - '&7Apply to an Enchantment Book to'\n      - '&7Decrease the Destroy Rate by &e%percent%%'",
         "      - '&c-%percent%% &fTỉ lệ phá hủy'\n      - '&7Kéo thả vào sách phù chú để giảm.'"),
        ("      - '&7Black Scrolls allow you to'\n      - '&7take off random enchantments.'",
         "      - '&fGỡ ngẫu nhiên 1 phù chú khỏi trang bị.'"),
        ("      - '&7White Scrolls allow you to'\n      - '&7protect items from breaking.'",
         "      - '&fBảo vệ trang bị khỏi bị vỡ khi ép sách.'"),
        ("        - '&7No results could be found.'\n        - '&7Please put in two books of'\n        - '&7the same enchantment and level.'\n        - '&7Or put in two items to combined'\n        - '&7the enchantments on them.'",
         "        - '&fChưa thể ghép đồ.'\n        - '&7Đặt 2 sách cùng loại và cùng cấp,'\n        - '&7hoặc 2 trang bị để gộp phù chú.'"),
    ]
    for old, new in replacements:
        txt = txt.replace(old, new)
    # Also replace leftover English dust/scroll lores with clean concise Vietnamese
    txt = txt.replace("      - '&7Have a custom enchantment you don''t want?'\n      - '&7Drag and drop this on an item with a custom enchantment'\n      - '&7and it will remove a random enchantment for you.'\n      - '&7&l(&6&l!&7&l) &7Only works on Custom Enchantments.'",
                      "      - '&fKéo thả lên trang bị để gỡ ngẫu nhiên'\n      - '&fmột phù chú đang ép.'\n      - '&e▸ Chỉ áp dụng cho phù chú đặc biệt.'")
    txt = txt.replace("      - '&7Want to protect an item from a book''s destroy rate?'\n      - '&7Drag and drop this on an enchant-able item'\n      - '&7and it will protect the item from the destroy rate.'",
                      "      - '&fKéo thả lên trang bị để bảo vệ'\n      - '&fkhỏi nguy cơ vỡ đồ khi ép sách lỗi.'")
    txt = txt.replace("      - '&7The &e&lThe Grand Scrambler &7will allow'\n      - '&7you to re-roll the destroy and success rates.'\n      - '&7Drag and drop it on an enchantment book'\n      - '&7to get a new destroy and success rate.'",
                      "      - '&fTẩy luyện lại tỉ lệ thành công'\n      - '&fvà phá hủy của sách phù chú.'")
    txt = txt.replace("      - '&7A rare crystal that is said to'\n      - '&7increase the amount of enchants'\n      - '&7that can be added onto an item.'",
                      "      - '&fTinh thạch hiếm giúp tăng thêm'\n      - '&fô phù chú tối đa cho trang bị.'")
    txt = txt.replace("      - '&7A rare crystal that is said to'\n      - '&7protect items from getting lost'\n      - '&7while the owners away in the after life.'",
                      "      - '&fGiữ lại trang bị khi tử trận'\n      - '&fkhông bị rơi mất khỏi túi đồ.'")
    txt = txt.replace("      - '&7&l(&6&l!&7&l) &7Drag and drop on an item.'", "      - '&e▸ Kéo thả lên trang bị.'")
    txt = txt.replace("        - '&a1-%percent%% &7will be on a'\n        - '&aMagical AngelDust &7or &eMagical Fixing &7Dust'\n        - '&7&l(&6&l!&7&l) &7Right click'",
                      "        - '&e1–%percent%% &fLinh Phấn ngẫu nhiên.'\n        - '&e▸ Chuột phải để khai mở.'")
    txt = txt.replace("      - '&7This dust has failed.'\n      - '&7It is now useless unless you'\n      - '&7needed to make TNT or a throwable potion.'",
                      "      - '&7Linh phấn luyện thất bại, không thể dùng.'")
    txt = txt.replace("      - '&7This scroll allows you to organize'\n      - '&7your enchantments and tell you how many'\n      - '&7enchantments you currently have on the item.'",
                      "      - '&fSắp xếp gọn danh sách phù chú'\n      - '&fvà đếm tổng số dòng trên trang bị.'")
    txt = txt.replace("      - '&7Whatever percents the item lands on'\n      - '&7will be the new percents on your book.'",
                      "      - '&fTỉ lệ kim dừng lại sẽ là chỉ số mới.'")
    # Use clean single-border black glass (remove white interior wall clutter in /ce)
    txt = txt.replace("WHITE_STAINED_GLASS_PANE", "AIR")
    # Also localize lost book tier lores
    for tier_num, label in [('1', 'Phổ Thông'), ('2', 'Linh Phẩm'), ('3', 'Truyền Thuyết'), (' 10', 'Thần Thoại')]:
        txt = txt.replace(f"Name: '&8&l&nLost&c&l Tier{tier_num} &8&l&nBooks'", f"Name: '&8[&eCổ Tịch&8] &6Sách {label}'")
    txt = txt.replace("        - '&7These are lost books that are'", "        - '&fCuốn cổ tịch thất truyền chứa'")
    txt = re.sub(r"        - '&7Said to be &c&lTier\s*\d+ &7Enchantment books\.'", "        - '&fphù chú bí ẩn chờ khai mở.'", txt)
    txt = txt.replace("        - '&7But no one has tried to clean the books yet.'\n        - '&7Will you be the one to clean the books?'",
                      "        - '&e▸ Chuột phải để giải mã ngay.'")
    src.write_text(txt, 'utf-8')

def localize_messages(src: pathlib.Path):
    out = """Messages:
  Config-Reload: '&aĐã tải lại cấu hình phù chú.'
  Need-To-UnStack-Item: '&cHãy tách lẻ vật phẩm trước khi sử dụng.'
  Not-An-Enchantment: '&cĐó không phải là phù chú hợp lệ.'
  Right-Click-Black-Scroll: '&7Hắc Thư sẽ gỡ ngẫu nhiên 1 phù chú khỏi trang bị.'
  Black-Scroll-Unsuccessful: '&cHắc Thư thất bại. Vui lòng thử cuốn khác.'
  Need-More-XP-Lvls: '&cBạn cần thêm &e%xp% &ccấp XP.'
  Need-More-Total-XP: '&cBạn cần thêm &e%xp% &cđiểm XP.'
  Need-More-Money: '&cBạn cần thêm &e%money_needed% Linh Thạch&c.'
  Hit-Enchantment-Max:
    - '&cTrang bị đã đạt giới hạn phù chú tối đa.'
    - '&7Dùng &e/ce limit &7để kiểm tra giới hạn hiện tại.'
  Conflicting-Enchant: '&cPhù chú này xung khắc với dòng đã có trên trang bị.'
  Hit-Slot-Max: '&cTrang bị đã mở tối đa số ô phù chú.'
  Applied-Slot-Crystal: '&aĐã mở thêm ô phù chú! Tổng ô cộng thêm: &e%slot%&a.'
  Inventory-Full: '&cTúi đồ đã đầy. Vui lòng dọn chỗ trống trước.'
  Tinker-Inventory-Full: '&cÔ tái chế đã đầy. Hãy đổi hoặc lấy đồ ra.'
  Need-To-Use-Player-Inventory: '&cChỉ được thao tác trong túi đồ cá nhân.'
  Tinker-Sold-Msg: '&aCảm ơn bạn đã tái chế tại &eBàn Tái Chế Phù Chú&a.'
  Players-Only: '&cChỉ người chơi mới dùng được lệnh này.'
  No-Perm: '&cBạn không có quyền thực hiện lệnh này.'
  Not-Online: '&cNgười chơi này hiện không trực tuyến.'
  Remove-Enchantment: '&aĐã gỡ phù chú &e%enchantment% &akhỏi trang bị.'
  Doesnt-Have-Enchantment: '&cTrang bị không có phù chú &e%enchantment%&c.'
  Doesnt-Have-Item-In-Hand: '&cBạn phải cầm vật phẩm trên tay.'
  Not-A-Number: '&c%Arg% không phải là con số hợp lệ.'
  Get-Success-Dust: '&aBạn nhận được &e%amount% &aLinh Phấn Tăng Tỉ Lệ.'
  Give-Success-Dust: '&aĐã trao &e%amount% &aLinh Phấn Tăng Tỉ Lệ cho &f%player%&a.'
  Get-Destroy-Dust: '&aBạn nhận được &e%amount% &aLinh Phấn Giảm Phá.'
  Give-Destroy-Dust: '&aĐã trao &e%amount% &aLinh Phấn Giảm Phá cho &f%player%&a.'
  Get-Mystery-Dust: '&aBạn nhận được &e%amount% &aBụi Huyền Bí.'
  Give-Mystery-Dust: '&aĐã trao &e%amount% &aBụi Huyền Bí cho &f%player%&a.'
  Not-A-Category: '&c%category% không phải là bậc sách hợp lệ.'
  Clean-Lost-Book: '&aĐã khai mở cổ tịch và nhận được &f%found%&a.'
  Book-Works: '&aÉp phù chú thành công! Trang bị rạng rỡ linh quang.'
  Book-Failed: '&cÉp phù chú thất bại. Sách đã tan thành linh khí.'
  Item-Destroyed: '&cKhông may, lực phù chú quá mạnh làm vỡ trang bị.'
  Item-Was-Protected: '&bBạch Thư Hộ Bảo đã kịp bảo vệ trang bị khỏi bị vỡ.'
  Player-Is-In-Creative-Mode: '&cHãy thoát chế độ Sáng Tạo để thực hiện.'
  Give-Protection-Crystal: '&aĐã trao %amount% Tinh Thạch Hộ Mệnh cho %player%.'
  Get-Protection-Crystal: '&aBạn nhận được %amount% Tinh Thạch Hộ Mệnh.'
  Give-Scrambler-Crystal: '&aĐã trao %amount% Linh Phù Tẩy Luyện cho %player%.'
  Get-Slot-Crystal: '&aBạn nhận được %amount% Linh Tinh Mở Ô.'
  Give-Slot-Crystal: '&aĐã trao %amount% Linh Tinh Mở Ô cho %player%.'
  Get-Scrambler-Crystal: '&aBạn nhận được %amount% Linh Phù Tẩy Luyện.'
  Break-Enchantment-Shop-Sign: '&cĐã phá bảng cửa hàng phù chú.'
  Send-Enchantment-Book: '&aĐã gửi sách phù chú cho &e%player%&a.'
  Not-A-GKit: '&cBộ quà %kit% không tồn tại.'
  Still-In-Cooldown: '&cCòn %day%n %hour%g %minute%p %second%s hồi chiêu cho bộ &e%kit%&c.'
  Given-GKit: '&aĐã trao bộ quà %kit% cho %player%.'
  Received-GKit: '&aBạn đã nhận bộ quà %kit%.'
  No-GKit-Permission: '&cBạn không có quyền nhận bộ %kit%.'
  Spawned-Book: '&aĐã rơi sách phù chú tại &e%world%, %x%, %y%, %z%&a.'
  Reset-GKit: '&aĐã đặt lại hồi chiêu bộ %gkit% cho %player%.'
  GKitz-Not-Enabled: '&cBộ quà phù chú hiện đang tạm đóng.'
  Disordered-Enemy-Hot-Bar: '&7Đã xáo trộn thanh đồ nhanh của kẻ địch.'
  Invalid-Item-String: '&cChuỗi vật phẩm không hợp lệ.'
  Show-Enchants-Format:
    Main: '%item% %itemEnchants%'
    Base: '&b%enchant%&7: &e%level% '
  Enchantment-Upgrade:
    Success: '&aĐã nâng cấp &e%enchantment% &alên cấp &e%level%&a.'
    Destroyed: '&cNâng cấp thất bại, phù chú cấp thấp bị tan biến.'
    Failed: '&cSách nâng cấp không thể dung hợp vào trang bị.'
  Rage:
    Building: '&c[Phẫn Nộ] &7Đang tích tụ chiến ý...'
    Cooled-Down: '&7[Phẫn Nộ] Chiến ý đã lắng xuống.'
    Rage-Up: '&c[Phẫn Nộ] &fSát thương nhân &e%level%x&f!'
    Damaged: '&7[Phẫn Nộ] Bạn bị trúng đòn nên mất cộng dồn.'
  Limit-Command:
    - '&8──────────────────────────────'
    - '&6[TNTD] &eGiới hạn phù chú cá nhân:'
    - '&7Bỏ qua giới hạn: &f%bypass%'
    - '&7Tính phù chú gốc: &f%vanilla%'
    - '&7Tối đa hiện tại: &e%limit%'
    - '&7Giới hạn cơ bản: &f%baseLimit%'
    - '&7Ô mở từ Tinh Thạch: &a+%slotCrystal%'
    - '&7Đang ép trên đồ: &b%item%'
    - '&7Tổng ô cho phép: &e%canHave%'
    - '&7Còn trống: &a%space% &7ô phù chú'
    - '&8──────────────────────────────'
  Help:
    - '&6✦ Hệ Thống Phù Chú (/ce)'
    - '&e/ce &7— Mở bảng phù chú Tây Du'
    - '&e/enchants &7— Thư viện 122 sách phù chú'
    - '&e/tinker &7— Mở Bàn Tái Chế Phù Chú'
    - '&e/gkitz &7— Mở Bộ Quà Phù Chú'
    - '&e/ce info [tên] &7— Xem chi tiết từng phù chú'
    - '&e/ce limit &7— Kiểm tra giới hạn ô trên trang bị'
"""
    src.write_text(out, 'utf-8')

def localize_types(src: pathlib.Path):
    txt = src.read_text('utf-8')
    pairs = [
        ("Name: '&c&lEnchantment Info'", "Name: '&6&lCẩm Nang Phù Chú'"),
        ("Name: '&7&l<<&b&lBack'", "Name: '&e◂ Quay lại'"),
        ("Name: '&b&lBack&7&l>>'", "Name: '&eQuay lại ▸'"),
        ("Name: '&e&lHelmet Enchantments'", "Name: '&ePhù Chú Mũ'"),
        ("Name: '&e&lBoot Enchantments'", "Name: '&ePhù Chú Ủng'"),
        ("Name: '&e&lArmor Enchantments'", "Name: '&ePhù Chú Giáp'"),
        ("Name: '&e&lBow Enchantments'", "Name: '&ePhù Chú Cung'"),
        ("Name: '&e&lSword Enchantments'", "Name: '&ePhù Chú Kiếm'"),
        ("Name: '&e&lAxe Enchantments'", "Name: '&ePhù Chú Rìu'"),
        ("Name: '&e&lHoe Enchantments'", "Name: '&ePhù Chú Cuốc Đất'"),
        ("Name: '&e&lPickaxe Enchantments'", "Name: '&ePhù Chú Cuốc Mỏ'"),
        ("Name: '&e&lTool Enchantments'", "Name: '&ePhù Chú Công Cụ'"),
        ("Name: '&e&lDamaged Item Enchantments'", "Name: '&ePhù Chú Độ Bền'"),
        ("'&7Enchantable Items:'", "'&7Áp dụng cho:'"),
        ("Leather Helmet", "Mũ da"), ("Chain Helmet", "Mũ xích"), ("Gold Helmet", "Mũ vàng"),
        ("Iron Helmet", "Mũ sắt"), ("Diamond Helmet", "Mũ kim cương"), ("Netherite Helmet", "Mũ netherite"),
        ("Turtle Helmet", "Mũ rùa"),
        ("Leather Boots", "Ủng da"), ("Chain Boots", "Ủng xích"), ("Gold Boots", "Ủng vàng"),
        ("Iron Boots", "Ủng sắt"), ("Diamond Boots", "Ủng kim cương"), ("Netherite Boots", "Ủng netherite"),
        ("Leather Armor", "Giáp da"), ("Chain Armor", "Giáp xích"), ("Gold Armor", "Giáp vàng"),
        ("Iron Armor", "Giáp sắt"), ("Diamond Armor", "Giáp kim cương"), ("Netherite Armor", "Giáp netherite"),
        ("Wooden Sword", "Kiếm gỗ"), ("Stone Sword", "Kiếm đá"), ("Gold Sword", "Kiếm vàng"),
        ("Iron Sword", "Kiếm sắt"), ("Diamond Sword", "Kiếm kim cương"), ("Netherite Sword", "Kiếm netherite"),
        ("Wooden Axe", "Rìu gỗ"), ("Stone Axe", "Rìu đá"), ("Golden Axe", "Rìu vàng"),
        ("Iron Axe", "Rìu sắt"), ("Diamond Axe", "Rìu kim cương"), ("Netherite Axe", "Rìu netherite"),
        ("Wooden Hoe", "Cuốc đất gỗ"), ("Stone Hoe", "Cuốc đất đá"), ("Gold Hoe", "Cuốc đất vàng"),
        ("Iron Hoe", "Cuốc đất sắt"), ("Diamond Hoe", "Cuốc đất kim cương"), ("Netherite Hoe", "Cuốc đất netherite"),
        ("Wooden Pickaxe", "Cuốc gỗ"), ("Stone Pickaxe", "Cuốc đá"), ("Gold Pickaxe", "Cuốc vàng"),
        ("Iron Pickaxe", "Cuốc sắt"), ("Diamond Pickaxe", "Cuốc kim cương"), ("Netherite Pickaxe", "Cuốc netherite"),
        ("All Pickaxes", "Mọi loại cuốc mỏ"), ("All Axes", "Mọi loại rìu"),
        ("All Shovels", "Mọi loại xẻng"), ("All Hoes", "Mọi loại cuốc đất"),
        ("Shears", "Kéo"), ("Fishing Rods.", "Cần câu cá"), ("All Tools", "Mọi công cụ"),
        ("All Armor", "Mọi bộ giáp"), ("All Weapons", "Mọi vũ khí"),
        ("'- Bow'", "'- Cung'"),
    ]
    for old, new in pairs:
        txt = txt.replace(old, new)
    src.write_text(txt, 'utf-8')

def localize_enchantments(src: pathlib.Path):
    txt = src.read_text('utf-8')
    parts = re.split(r'(?m)^  (?=[A-Za-z][A-Za-z0-9_-]*:\s*(?:#.*)?$)', txt)
    rebuilt = [parts[0]]
    count = 0
    for block in parts[1:]:
        m = re.match(r'([A-Za-z][A-Za-z0-9_-]*):', block)
        if not m:
            rebuilt.append(block)
            continue
        key = m.group(1)
        if key not in ENCH_VI:
            rebuilt.append(block)
            continue
        vi_name, col, desc_lines = ENCH_VI[key]
        et_m = re.search(r"Enchantment-Type:\s*'([^']*)'", block)
        et_vi = TYPE_VI.get(et_m.group(1), et_m.group(1)) if et_m else 'Trang bị'
        cats = re.findall(r"- '(Common|Rare|Legendary|Mythical)'", block)
        cat_map = {
            'Common': '&a◆ Phổ Thông',
            'Rare': '&b▲ Linh Phẩm',
            'Legendary': '&6★ Truyền Thuyết',
            'Mythical': '&d❖ Thần Thoại',
        }
        # Replace Name: '...' (in-game enchant lore line)
        block = re.sub(r"(?m)^    Name:\s*'.*'$", f"    Name: '{col}{vi_name}'", block, count=1)
        # Replace Info.Name: '...'
        mp_m = re.search(r"MaxPower:\s*(\d+)", block)
        mp = int(mp_m.group(1)) if mp_m else 1
        roman_map = {1: 'I', 2: 'II', 3: 'III', 4: 'IV', 5: 'V', 6: 'VI', 10: 'X'}
        rom = roman_map.get(mp, str(mp))
        block = re.sub(r"(?m)^      Name:\s*'.*'$", f"      Name: '{col}{vi_name} &7(&f{rom}&7)'", block, count=1)
        # Build new Description list
        new_desc = ["      Description:"]
        for dl in desc_lines:
            new_desc.append(f"        - '&f{dl}'")
        new_desc.append("        - ''")
        new_desc.append("        - '&eBậc sách:'")
        for c in cats:
            new_desc.append(f"        - '&7 - {cat_map.get(c, c)}'")
        new_desc.append(f"        - '&eÁp dụng: &a{et_vi}'")
        new_desc_str = "\n".join(new_desc)
        # Replace Description list line-by-line without DOTALL so Categories:/Conflicts: stay untouched!
        block = re.sub(r"(?m)^      Description:\r?\n(?:        - [^\r\n]*\r?\n?)+", new_desc_str + "\n", block, count=1)
        rebuilt.append(block)
        count += 1
    src.write_text(rebuilt[0] + "".join("  " + b for b in rebuilt[1:]), 'utf-8')
    print(f"Localized {count} CrazyEnchantments entries in {src.name} (Categories count={src.read_text('utf-8').count('Categories:')})")

def localize_tinker(src: pathlib.Path):
    txt = src.read_text('utf-8')
    txt = txt.replace("GUIName: '&7&lThe &4&lCrazy &c&lTinkerer'", "GUIName: '&8Bàn Tái Chế Phù Chú'")
    txt = txt.replace("TradeButton: '&eClick to accept the trade'", "TradeButton: '&aBấm để xác nhận tái chế'")
    txt = txt.replace("Name: '&aRecycled XP'", "Name: '&aBình Kinh Nghiệm Tái Chế'")
    txt = txt.replace("      - '&a&lRecycled &6%total%XP'\n      - '&7&l(&6&l!&7&l) &7Throw to get XP.'",
                      "      - '&fTích trữ: &e%total% XP'\n      - '&e▸ Ném xuống đất để nhận XP.'")
    src.write_text(txt, 'utf-8')

def localize_gkitz(src: pathlib.Path):
    txt = src.read_text('utf-8')
    txt = txt.replace("Inventory-Name: '&8List of all GKitz'", "Inventory-Name: '&8Bộ Quà Phù Chú'")
    txt = txt.replace("Name: '&6&lThe Hero GKit'", "Name: '&6&lBộ Anh Hùng Tây Du'")
    txt = txt.replace("Name: '&9&lThe Peace Keeper GKit'", "Name: '&b&lBộ Hộ Pháp Tây Thiên'")
    txt = txt.replace("Name: '&4&lThe Villain GKit'", "Name: '&c&lBộ Ma Tướng Hỏa Diễm'")
    txt = txt.replace("&7Cooldown: &624 Hours", "&7Hồi chiêu: &e24 giờ")
    txt = txt.replace("&7Available in: &6%day%d, %hour%h, %minute%m, %second%s", "&7Sẵn sàng sau: &e%day%n %hour%g %minute%p %second%s")
    txt = txt.replace("Right click to preview", "Chuột phải để xem trước")
    src.write_text(txt, 'utf-8')

def main():
    localize_config(P38_CE / 'config.yml')
    localize_messages(P38_CE / 'Messages.yml')
    localize_types(P38_CE / 'Enchantment-Types.yml')
    localize_enchantments(P38_CE / 'Enchantments.yml')
    localize_tinker(P38_CE / 'Tinker.yml')
    localize_gkitz(P38_CE / 'GKitz.yml')
    if P27_CE.exists():
        for fn in ('config.yml', 'Messages.yml', 'Enchantment-Types.yml', 'Enchantments.yml', 'Tinker.yml', 'GKitz.yml'):
            shutil.copy2(P38_CE / fn, P27_CE / fn)
        print("Synced localized CrazyEnchantments configs -> P27_TEST_READY")
    print("DONE localize_crazyenchants_p45.py")

if __name__ == '__main__':
    main()
