package vn.tntd.rpg;

import vn.aphongvn.phong.api.EasternPalette;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * RaceCatalog — 7 tộc Tây Du độc lập với tướng (P45):
 * phải MUA & KÍCH HOẠT từng tộc, lore thiết kế theo mẫu mau lore toc.jpg:
 * tên màu, mô tả ngắn, ↑ ưu điểm xanh, ↓ nhược điểm đỏ, 3 nhóm Sức Mạnh / Khéo Léo / Trí Tuệ.
 */
public final class RaceCatalog {

    public enum RaceType {
        NHAN("NHAN", "Nhân tộc", "Nhân", "§f", EasternPalette.COMMON_HEX, MaterialKind.STICK,
                "Thích nghi", "Tự do, đa dụng, không yếu điểm", "+5% tu vi nhận được", 500,
                "Dòng dõi phàm trần giàu nghị lực, lĩnh ngộ nhanh và thích ứng mọi hoàn cảnh Tây Du.",
                new String[]{"Tăng tốc tu vi", "Cân bằng công thủ"},
                new String[]{"Không nổi trội sát thương", "Kháng phép trung bình"},
                "1 (+0)", "4 (+0)", "20 (+0)",
                "5% (+1%)", "20 (+0)", "5% (+1%)",
                "20 (+0)", "0.10 (+0)", "0.18 (+0)"),
        YEU("YEU", "Yêu tộc", "Yêu", "§a", EasternPalette.UNCOMMON_HEX, MaterialKind.BONE,
                "Bùng nổ", "Sức mạnh bản năng, ít phòng thủ", "+4% sát thương gây ra", 1200,
                "Thừa hưởng yêu lực hoang dã từ Hoa Quả Sơn, bùng nổ chiến lực mạnh mẽ khi giáp lá cà.",
                new String[]{"Sát thương cận chiến cao", "Hồi lực nhanh khi đánh"},
                new String[]{"Giáp mỏng hơn tộc khác", "Khó giữ mana dài hơi"},
                "3 (+1)", "4.5 (+0)", "19 (+0)",
                "10% (+1%)", "21 (+0)", "6% (+1%)",
                "18 (+0)", "0.12 (+0)", "0.15 (+0)"),
        TIEN("TIEN", "Tiên tộc", "Tiên", "§b", EasternPalette.RARE_HEX, MaterialKind.FEATHER,
                "Nhẹ linh", "Thanh thoát, ít máu tối đa", "+5% tốc chạy", 1500,
                "Tu hành chốn Bồng Lai thanh tịnh, thân pháp nhẹ như mây trời và linh lực dồi dào.",
                new String[]{"Tốc chạy nhanh vượt trội", "Kháng bật lùi cao"},
                new String[]{"Máu tối đa thấp", "Yếu trước đòn sốc dame"},
                "1 (+0)", "4 (+0)", "18 (+0)",
                "15% (+1%)", "23 (+1)", "10% (+2%)",
                "24 (+2)", "0.10 (+0)", "0.22 (+0)"),
        PHAT("PHAT", "Phật tộc", "Phật", "§e", EasternPalette.LEGENDARY_HEX, MaterialKind.LOTUS,
                "Từ bi", "Bền bỉ, ít bùng nổ", "+2 máu tối đa", 1800,
                "Lĩnh hội Phật pháp Tây Thiên, tâm tĩnh như nước, sinh lực bền bỉ giữa vạn yêu.",
                new String[]{"Máu tối đa vượt trội", "Hồi sinh lực ổn định"},
                new String[]{"Sát thương bùng nổ thấp", "Tốc chạy chậm hơn"},
                "1 (+0)", "3.8 (+0)", "24 (+2)",
                "12% (+1%)", "19 (+0)", "8% (+1%)",
                "22 (+1)", "0.18 (+0)", "0.20 (+0)"),
        LONG("LONG", "Long tộc", "Long", "§b", EasternPalette.RARE_HEX, MaterialKind.DRAGON,
                "Kiên cố", "Chống chịu tốt, nặng nề", "+2 giáp", 2000,
                "Hậu duệ Long Vương Đông Hải, vảy rồng kiên cố bảo hộ thân thể trước đòn vật lý.",
                new String[]{"Giáp dày giảm sát thương", "Kháng bật lùi rất cao"},
                new String[]{"Di chuyển hơi nặng nề", "Tốc đánh trung bình"},
                "2 (+0)", "3.7 (+0)", "22 (+1)",
                "20% (+2%)", "19 (+0)", "12% (+2%)",
                "20 (+0)", "0.12 (+0)", "0.16 (+0)"),
        THAN("THAN", "Thần tộc", "Thần", "§6", EasternPalette.LEGENDARY_HEX, MaterialKind.NETHER_STAR,
                "Uy quyền", "Thân pháp nhanh, đơn độc", "+4% tốc đánh", 2500,
                "Mang huyết mạch Thiên Đình cao quý, ra đòn sắc bén với nhịp công tốc độ cao.",
                new String[]{"Tốc đánh cực nhanh", "Mana tối đa dồi dào"},
                new String[]{"Giá kích hoạt cao", "Cần điều phối chuẩn xác"},
                "2.5 (+1)", "4.8 (+1)", "20 (+0)",
                "12% (+1%)", "21 (+0)", "8% (+1%)",
                "25 (+2)", "0.12 (+0)", "0.21 (+0)"),
        QUY("QUY", "Quỷ tộc", "Quỷ", "§5", EasternPalette.EPIC_HEX, MaterialKind.SKULL,
                "U minh", "Bạo lực, khó hồi phục", "+1.5 sát thương", 2200,
                "Ngự trị nơi U Minh Địa Phủ, chiêu thức mang hàn khí thấu xương và sức ép lớn.",
                new String[]{"Sát thương cơ bản cao", "Uy hiếp PvP mạnh"},
                new String[]{"Tự hồi máu thấp", "Giảm sức chịu đựng phép"},
                "3.5 (+1)", "4.2 (+0)", "19 (+0)",
                "8% (+1%)", "21 (+0)", "6% (+1%)",
                "21 (+1)", "0.08 (+0)", "0.19 (+0)");

        public final String key;
        public final String display;
        public final String shortName;
        public final String legacy;
        public final String hex;
        public final MaterialKind icon;
        public final String theme;
        public final String balance;
        public final String bonus;
        public final long price;
        public final String desc;
        public final String[] pros;
        public final String[] cons;
        public final String smDmg, smAtkSpd, smHp;
        public final String klKb, klSpd, klFric;
        public final String ttMana, ttHpRegen, ttManaRegen;

        RaceType(String key, String display, String shortName, String legacy, String hex, MaterialKind icon,
                 String theme, String balance, String bonus, long price, String desc,
                 String[] pros, String[] cons,
                 String smDmg, String smAtkSpd, String smHp,
                 String klKb, String klSpd, String klFric,
                 String ttMana, String ttHpRegen, String ttManaRegen) {
            this.key = key; this.display = display; this.shortName = shortName; this.legacy = legacy;
            this.hex = hex; this.icon = icon; this.theme = theme; this.balance = balance; this.bonus = bonus;
            this.price = price; this.desc = desc; this.pros = pros; this.cons = cons;
            this.smDmg = smDmg; this.smAtkSpd = smAtkSpd; this.smHp = smHp;
            this.klKb = klKb; this.klSpd = klSpd; this.klFric = klFric;
            this.ttMana = ttMana; this.ttHpRegen = ttHpRegen; this.ttManaRegen = ttManaRegen;
        }
    }

    public enum MaterialKind { STICK, BONE, FEATHER, LOTUS, DRAGON, NETHER_STAR, SKULL }

    private RaceCatalog() {}

    public static List<RaceType> all() {
        List<RaceType> out = new ArrayList<>();
        Collections.addAll(out, RaceType.values());
        return out;
    }

    public static RaceType resolve(String raw) {
        if (raw == null || raw.isBlank()) return RaceType.NHAN;
        String s = raw.trim().toLowerCase(Locale.ROOT);
        for (RaceType r : RaceType.values()) {
            if (r.key.equalsIgnoreCase(s) || r.display.equalsIgnoreCase(raw.trim())
                    || r.shortName.equalsIgnoreCase(raw.trim())) return r;
        }
        if (s.contains("yeu") || s.contains("yêu") || s.contains("quái") || s.contains("quai")) return RaceType.YEU;
        if (s.contains("tien") || s.contains("tiên")) return RaceType.TIEN;
        if (s.contains("phat") || s.contains("phật")) return RaceType.PHAT;
        if (s.contains("long") || s.contains("rồng") || s.contains("rong")) return RaceType.LONG;
        if (s.contains("than") || s.contains("thần")) return RaceType.THAN;
        if (s.contains("quy") || s.contains("quỷ")) return RaceType.QUY;
        return RaceType.NHAN;
    }

    /** Gợi ý tộc tương ứng chủng tộc của tướng đang dùng (cho hồ sơ cũ chưa chọn tộc). */
    public static RaceType fromHeroRace(String heroRace) {
        return resolve(heroRace);
    }
}
