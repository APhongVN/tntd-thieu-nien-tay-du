package vn.tntd.skills;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * SkillSpecs — SSOT thuần cho 40 chiêu (10 tướng × 4 chiêu) của Gate C (21_HERO_40_SKILLS_COMBO_AND_VFX_SPEC §2)
 * + luật Mana, cửa sổ combo và debounce. Không phụ thuộc Bukkit để unit test chạy thuần.
 * Bảng số liệu (cd / mana / dmg / range / type) đồng bộ 100% với PROJECTS/content/heroes/tntd_heroes.yml.
 */
public final class SkillSpecs {

    private SkillSpecs() {}

    public static final int MAX_MANA_BASE = 80;
    public static final int MAX_MANA_PER_RANK = 8;
    public static final double MANA_REGEN_PER_SEC = 4.0;
    public static final double MANA_REGEN_PER_RANK = 0.5;
    public static final double MANA_ON_MELEE_HIT = 4.0;
    public static final long MELEE_MANA_COOLDOWN_MS = 500L;
    public static final long COMBO_DEBOUNCE_MS = 180L;
    public static final long COMBO_WINDOW_MS = 1500L;
    public static final long HUD_IDLE_HIDE_MS = 4000L;
    public static final int ULT_TELEGRAPH_MIN_TICKS = 12;
    public static final int ULT_TELEGRAPH_MAX_TICKS = 18;

    /** Một đặc tả kỹ năng đầy đủ (thuần dữ liệu, bất biến sau khi khởi tạo). */
    public static final class Spec {
        public final String id;
        public final String hero;
        public final int slot;          // 1..4
        public final String label;
        public final int cooldownSec;
        public final int mana;
        public final int unlockRank;
        public final double dmgMult;    // 0 = chiêu tiện ích / hồi máu / buff
        public final double range;      // khối (0 = tự thân)
        public final double radius;     // bán kính nổ / vùng ảnh hưởng
        public final String type;       // single | aoe | buff | heal | dot | taunt | cc
        public final String shape;      // hình dạng Lớp 2 cho VfxService
        public final String castSound;  // âm thanh tầng khởi chiêu (Lớp 1)
        public final String impactSound;// âm thanh va chạm (Lớp 3)
        public final String statusText; // nhãn trạng thái / phản hồi (Lớp 4)
        public final String description;
        public final int telegraphTicks; // chỉ Ult > 0 (0.6–0.9s theo 21_ §1.4)
        public final int aftermathTicks; // vệt dư chấn 10–80 tick (Lớp 5)
        public final boolean ult;
        public final boolean heal;
        public final boolean dash;
        public final double dotPercentPerSec;
        public final int dotSeconds;
        public final int maxTargets;
        // Trường mở rộng cho 19 tướng đại tu: liên kích, kênh niệm, khiên, khống chế lặp, hoán HP↔Mana.
        public int hits = 1;
        public int hitIntervalTicks = 0;
        public double maxRadius = 0.0;
        public double radiusPerRank = 0.0;
        public double healPct = 0.0;
        public double shieldPct = 0.0;
        public double drPct = 0.0;
        public double buffSec = 0.0;
        public double manaRestorePct = 0.0;
        public double hpToManaPct = 0.0;
        public double manaToHpPct = 0.0;
        public double ccSec = 0.0;
        public int ccCapWindowSec = 0;
        public double tauntSec = 0.0;
        public double reflectPct = 0.0;
        public double speedPct = 0.0;
        public boolean cleanse = false;
        public boolean pull = false;
        public double healCapPct = 0.0;

        public Spec(String id, String hero, int slot, String label, int cooldownSec, int mana, int unlockRank,
                    double dmgMult, double range, double radius, String type, String shape,
                    String castSound, String impactSound, String statusText, String description,
                    int telegraphTicks, int aftermathTicks, boolean heal, boolean dash,
                    double dotPercentPerSec, int dotSeconds, int maxTargets) {
            this.id = id;
            this.hero = hero;
            this.slot = slot;
            this.label = label;
            this.cooldownSec = cooldownSec;
            this.mana = mana;
            this.unlockRank = unlockRank;
            this.dmgMult = dmgMult;
            this.range = range;
            this.radius = radius;
            this.type = type;
            this.shape = shape;
            this.castSound = castSound;
            this.impactSound = impactSound;
            this.statusText = statusText;
            this.description = description;
            this.telegraphTicks = telegraphTicks;
            this.aftermathTicks = aftermathTicks;
            this.ult = slot == 4;
            this.heal = heal;
            this.dash = dash;
            this.dotPercentPerSec = dotPercentPerSec;
            this.dotSeconds = dotSeconds;
            this.maxTargets = maxTargets;
        }

        /** Nhãn combo 3 nhịp: RRR / RLR / RLL / RRL. */
        public String combo() { return comboOf(slot); }
        public String comboArrows() { return comboArrowsOf(slot); }
        public String comboWords() { return comboWordsOf(slot); }
        /** Dòng mô tả ngắn dùng trong GUI/lore: tiếng Việt rõ ràng, không dùng R/L/P/T. */
        public String shortCost() {
            return comboShortOf(slot) + " · " + mana + " Mana · " + cooldownSec + " giây";
        }
    }

    private static final Map<String, Spec> BY_ID = new LinkedHashMap<>();
    private static final Map<String, Spec[]> BY_HERO = new LinkedHashMap<>();

    private static void add(String hero, int slot, String id, String label, int cd, int mana, double dmg,
                            double range, double radius, String type, String shape,
                            String castSound, String impactSound, String status, String desc,
                            int telegraph, int aftermath, boolean heal, boolean dash,
                            double dotPct, int dotSec, int maxTargets) {
        // 5.4: sau khi mua & chọn tướng, cả 4 kỹ năng tự động có mặt (không khóa theo bậc).
        int unlock = 1;
        Spec s = new Spec(id, hero, slot, label, cd, mana, unlock, dmg, range, radius, type, shape,
                castSound, impactSound, status, desc, telegraph, aftermath, heal, dash, dotPct, dotSec, maxTargets);
        BY_ID.put(id, s);
        BY_HERO.computeIfAbsent(hero, k -> new Spec[4])[slot - 1] = s;
    }

    /** Cấu hình trường mở rộng cho chiêu đặc biệt (liên kích, khiên, CC cap, hoán HP↔Mana...). */
    private static void extra(String id, int hits, int interval, double maxRadius, double radiusPerRank,
                              double healPct, double shieldPct, double drPct, double buffSec,
                              double manaRestorePct, double hpToManaPct, double manaToHpPct,
                              double ccSec, int ccCapWindowSec, double tauntSec, double reflectPct,
                              double speedPct, boolean cleanse, boolean pull) {
        Spec s = BY_ID.get(id);
        if (s == null) return;
        s.hits = Math.max(1, hits);
        s.hitIntervalTicks = Math.max(0, interval);
        s.maxRadius = Math.max(0, maxRadius);
        s.radiusPerRank = Math.max(0, radiusPerRank);
        s.healPct = Math.max(0, healPct);
        s.shieldPct = Math.max(0, shieldPct);
        s.drPct = Math.max(0, drPct);
        s.buffSec = Math.max(0, buffSec);
        s.manaRestorePct = Math.max(0, manaRestorePct);
        s.hpToManaPct = Math.max(0, hpToManaPct);
        s.manaToHpPct = Math.max(0, manaToHpPct);
        s.ccSec = Math.max(0, ccSec);
        s.ccCapWindowSec = Math.max(0, ccCapWindowSec);
        s.tauntSec = Math.max(0, tauntSec);
        s.reflectPct = Math.max(0, reflectPct);
        s.speedPct = Math.max(0, speedPct);
        s.cleanse = cleanse;
        s.pull = pull;
    }

    static {
        // ============ 1. TÔN NGỘ KHÔNG — DPS ============
        add("Tôn Ngộ Không", 1, "TNTD_TonNgoKhong_KimCoBong", "Kim Cô Bổng", 5, 10, 1.0, 4.0, 4.0, "single", "slash",
                "BLOCK_ENCHANTMENT_TABLE_USE", "BLOCK_ANVIL_LAND", "Đẩy Lùi",
                "Quét gậy vàng rực hình vòng cung 180°, đẩy lùi nhẹ mục tiêu trong 4m.",
                0, 10, false, false, 0.0, 0, 4);
        add("Tôn Ngộ Không", 2, "TNTD_TonNgoKhong_CanDauVan", "Cân Đẩu Vân", 8, 15, 0.0, 0.0, 0.0, "buff", "cloud",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_PLAYER_ATTACK_SWEEP", "Tăng Tốc",
                "Cưỡi mây lao 6m theo hướng nhìn, tăng tốc +25% trong 3s và miễn đẩy lùi 1.5s.",
                0, 15, false, true, 0.0, 0, 1);
        add("Tôn Ngộ Không", 3, "TNTD_TonNgoKhong_HoaNhanKimTinh", "Hỏa Nhãn Kim Tinh", 18, 30, 1.4, 18.0, 3.0, "aoe", "beam",
                "ENTITY_BLAZE_SHOOT", "ENTITY_GENERIC_EXPLODE", "Lộ Diện 5s",
                "Phóng tia mắt vàng rực xuyên 18m, nổ bán kính 3m và đánh dấu lộ diện mục tiêu 5s.",
                0, 20, false, false, 0.0, 0, 6);
        add("Tôn Ngộ Không", 4, "TNTD_TonNgoKhong_DaiNaoThienCung", "Đại Náo Thiên Cung", 45, 60, 2.5, 12.0, 12.0, "aoe", "meteor_storm",
                "ENTITY_GENERIC_ROAR", "ENTITY_LIGHTNING_BOLT_THUNDER", "Choáng 1.2s",
                "Gọi 5 phân thân gậy vàng giáng xuống vòng tròn 12m trong 3 đợt, choáng 1.2s đợt cuối. Có báo trước 0.8s.",
                16, 40, false, false, 0.0, 0, 10);

        // ============ 2. TRƯ BÁT GIỚI — TANK ============
        add("Trư Bát Giới", 1, "TNTD_TruBatGioi_DinhBaDapDat", "Đinh Ba Đập Đất", 5, 10, 0.9, 5.0, 5.0, "aoe", "earthquake",
                "BLOCK_ENCHANTMENT_TABLE_USE", "BLOCK_STONE_BREAK", "Giảm Tốc",
                "Đập đinh ba xuống đất tạo chấn động bán kính 5m, làm chậm 25% trong 2s.",
                0, 12, false, false, 0.0, 0, 6);
        add("Trư Bát Giới", 2, "TNTD_TruBatGioi_KhieuKhich", "Khiêu Khích", 12, 15, 0.0, 10.0, 10.0, "taunt", "roar",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_IRON_GOLEM_HURT", "Khiêu Khích",
                "Gầm vang, ép quái quanh 10m tấn công mình trong 4s và giảm sát thương quái gây cho đồng đội 15%.",
                0, 20, false, false, 0.0, 0, 6);
        add("Trư Bát Giới", 3, "TNTD_TruBatGioi_AnNoHoiSuc", "Ăn No Hồi Sức", 18, 20, 0.0, 0.0, 0.0, "heal", "heal_aura",
                "ENTITY_GENERIC_EAT", "ENTITY_PLAYER_LEVELUP", "+Hồi Máu",
                "Hồi dần 18% HP tối đa trong 3s và giảm 15% sát thương nhận trong lúc ăn.",
                0, 30, true, false, 0.0, 3, 1);
        add("Trư Bát Giới", 4, "TNTD_TruBatGioi_ThienBongNguyenSoai", "Thiên Bồng Nguyên Soái", 45, 50, 1.8, 8.0, 8.0, "aoe", "giant_transform",
                "ENTITY_WITHER_SPAWN", "ENTITY_GENERIC_EXPLODE", "Thiên Bồng 6s",
                "Hóa thân Thiên Bồng 6s: miễn khống chế, -30% sát thương nhận, mỗi chấn động đập đất gây 180% ATK. Báo trước 0.6s.",
                12, 40, false, false, 0.0, 0, 10);

        // ============ 3. THÁI THƯỢNG LÃO QUÂN — MAGE ============
        add("Thái Thượng Lão Quân", 1, "TNTD_LaoQuan_TamMuoiChanHoa", "Tam Muội Chân Hỏa", 5, 12, 1.1, 14.0, 2.5, "aoe", "fireball",
                "ITEM_FIRECHARGE_USE", "ENTITY_BLAZE_BURN", "Thiêu Đốt 3s",
                "Phóng cầu lửa tam sắc xanh-vàng-đỏ, nổ bán kính 2.5m để lại vệt thiêu 3s.",
                0, 20, false, false, 0.0, 0, 6);
        add("Thái Thượng Lão Quân", 2, "TNTD_LaoQuan_BatQuaiLo", "Bát Quái Lô", 14, 25, 1.6, 10.0, 5.0, "aoe", "bagua",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_BEACON_POWER_SELECT", "Bát Quái 4s",
                "Đặt lò Bát Quái tại điểm chỉ định 4s, hút quái nhẹ và nổ 8 phương khi kết thúc.",
                0, 40, false, false, 0.0, 0, 6);
        add("Thái Thượng Lão Quân", 3, "TNTD_LaoQuan_KimDanHoThe", "Kim Đan Hộ Thể", 20, 20, 0.0, 0.0, 0.0, "buff", "shield_orb",
                "BLOCK_AMETHYST_BLOCK_CHIME", "BLOCK_BEACON_ACTIVATE", "+Khiên 25%",
                "Tạo Kim Đan hộ thể hấp thụ 25% HP tối đa trong 5s và hồi 1% Mana mỗi giây.",
                0, 30, false, false, 0.0, 0, 1);
        add("Thái Thượng Lão Quân", 4, "TNTD_LaoQuan_ThienHoaLuyenDan", "Thiên Hỏa Luyện Đan", 42, 55, 2.4, 12.0, 12.0, "aoe", "fire_storm",
                "ENTITY_WITHER_SHOOT", "ENTITY_GENERIC_EXPLODE", "Thiêu Đốt",
                "Triệu hồi lò luyện thiên hỏa 12m trong 4 đợt, đốt 5% HP/giây và giảm hồi máu 50% trong 4s. Báo trước 0.8s.",
                16, 60, false, false, 5.0, 4, 10);

        // ============ 4. DƯƠNG NGỌC HOÀN — SUPPORT ============
        add("Dương Ngọc Hoàn", 1, "TNTD_NgocHoan_PhuDungTanVu", "Phù Dung Tán Vũ", 6, 12, 0.8, 8.0, 8.0, "aoe", "petal",
                "BLOCK_AZALEA_LEAVES_BREAK", "ENTITY_PLAYER_LEVELUP", "+Hồi Máu",
                "Rắc cánh hoa phù dung gây sát thương nhẹ vùng 8m và hồi 2% HP cho đồng đội trúng vùng.",
                0, 20, false, false, 0.0, 0, 6);
        add("Dương Ngọc Hoàn", 2, "TNTD_NgocHoan_HongNhanKhuc", "Hồng Nhan Khúc", 14, 20, 0.0, 10.0, 0.0, "heal", "melody",
                "BLOCK_NOTE_BLOCK_HARP", "BLOCK_BELL_RESONATE", "+Hồi Máu",
                "Gảy khúc đàn hồi sinh: hồi 20% HP cho đồng đội gần nhất và xóa 1 trạng thái xấu.",
                0, 20, true, false, 0.0, 0, 1);
        add("Dương Ngọc Hoàn", 3, "TNTD_NgocHoan_HoaVuKinhHong", "Hoa Vũ Kinh Hồng", 18, 25, 1.2, 12.0, 12.0, "aoe", "flower_ring",
                "ENTITY_EVOKER_CAST_SPELL", "ENTITY_PLAYER_LEVELUP", "Bảo Hộ",
                "Vũ điệu hoa bay tạo vòng hoa quanh đồng đội 12m, giảm 20% sát thương nhận 3s và đẩy lùi nhẹ quái.",
                0, 30, false, false, 0.0, 0, 6);
        add("Dương Ngọc Hoàn", 4, "TNTD_NgocHoan_ThienNuGiangThe", "Thiên Nữ Giáng Thế", 44, 55, 1.2, 14.0, 14.0, "heal", "celestial_col",
                "BLOCK_BEACON_ACTIVATE", "ENTITY_VILLAGER_CELEBRATE", "Bất Tử 1.5s",
                "Hiện thân Thiên Nữ: hồi 35% HP cả đội 14m, thanh tẩy toàn bộ trạng thái xấu và tặng khiên 15% HP trong 4s. Báo trước 0.6s.",
                12, 60, true, false, 0.0, 0, 10);

        // ============ 5. PHI THIÊN — DPS ============
        add("Phi Thiên", 1, "TNTD_PhiThien_PhiThienLienKich", "Phi Thiên Liên Kích", 4, 8, 0.85, 16.0, 1.5, "single", "volley",
                "ENTITY_ARROW_SHOOT", "ENTITY_ARROW_HIT", "Liên Kích",
                "Bắn 3 mũi tên ánh sáng liên tiếp vào mục tiêu gần tâm ngắm, mỗi mũi +10% sát thương nếu trúng liên tục.",
                0, 12, false, false, 0.0, 0, 1);
        add("Phi Thiên", 2, "TNTD_PhiThien_VuDieuPhiThien", "Vũ Điệu Phi Thiên", 10, 16, 0.0, 0.0, 0.0, "buff", "dash_back",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_ENDERMAN_TELEPORT", "Né 25%",
                "Lướt nhẹ ra sau 4m để lại ảo ảnh, tăng né 25% và tầm bắn +4m trong 4s.",
                0, 15, false, true, 0.0, 0, 1);
        add("Phi Thiên", 3, "TNTD_PhiThien_LuaTroiXuyenVan", "Lửa Trời Xuyên Vân", 16, 28, 1.6, 20.0, 3.0, "single", "fire_arrow",
                "ENTITY_FIREWORK_ROCKET_LAUNCH", "ENTITY_FIREWORK_ROCKET_LARGE_BLAST", "Xuyên Thấu",
                "Bắn mũi tiễn hỏa xuyên thấu mục tiêu đầu tiên 20m và nổ nhỏ phía sau 3m.",
                0, 20, false, false, 0.0, 0, 3);
        add("Phi Thiên", 4, "TNTD_PhiThien_ThienYVoPhung", "Thiên Y Vô Phùng", 40, 50, 2.2, 16.0, 16.0, "aoe", "meteor_rain",
                "ENTITY_FIREWORK_ROCKET_TWINKLE", "ENTITY_GENERIC_EXPLODE", "Thiên Thạch",
                "Bắn chùm 12 tên thiên thạch phủ vùng 16m trong 2s, mục tiêu trúng đòn thứ 2 chịu thêm 15%. Báo trước 0.8s.",
                16, 40, false, false, 0.0, 0, 10);

        // ============ 6. HÀNG MA — MAGE ============
        add("Hàng Ma", 1, "TNTD_HangMa_HangMaHoaChuong", "Hàng Ma Hỏa Chưởng", 5, 12, 1.2, 12.0, 2.0, "single", "flame_palm",
                "ITEM_FIRECHARGE_USE", "ENTITY_BLAZE_SHOOT", "Thiêu Đốt 3s",
                "Chưởng lửa đỏ cam tầm 12m, đốt mục tiêu trong 3s.",
                0, 15, false, false, 0.0, 0, 1);
        add("Hàng Ma", 2, "TNTD_HangMa_LuaDiaNguc", "Lửa Địa Ngục", 12, 22, 1.5, 10.0, 5.0, "aoe", "lava_erupt",
                "BLOCK_LAVA_POP", "ENTITY_BLAZE_SHOOT", "Thiêu Đốt",
                "Nứt đất phun dung nham bán kính 5m, để lại vũng lửa 3s.",
                0, 30, false, false, 0.0, 0, 6);
        add("Hàng Ma", 3, "TNTD_HangMa_ThieuDotHuyetMach", "Thiêu Đốt Huyết Mạch", 18, 25, 1.3, 10.0, 3.0, "dot", "burn_mark",
                "ENTITY_WITHER_SHOOT", "ENTITY_BLAZE_BURN", "Thiêu đốt 3%/s",
                "Khắc ấn lửa đỏ lên mục tiêu: đốt 3% HP/giây trong 5s, nếu mục tiêu chết sẽ lan sang mục tiêu gần nhất.",
                0, 40, false, false, 3.0, 5, 1);
        add("Hàng Ma", 4, "TNTD_HangMa_DaiHoaThieuThien", "Đại Hỏa Thiêu Thiên", 43, 55, 2.3, 12.0, 12.0, "aoe", "fire_sea",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Biển Lửa",
                "Tạo biển lửa bán kính 12m trong 4s, thiêu 4% HP/giây và giảm 20% phòng ngự quái. Báo trước 0.8s.",
                16, 80, false, false, 4.0, 4, 10);

        // ============ 7. NHƯ LAI — SUPPORT ============
        add("Như Lai", 1, "TNTD_NhuLai_PhatQuangPhoChieu", "Phật Quang Phổ Chiếu", 6, 12, 1.0, 10.0, 10.0, "aoe", "halo",
                "BLOCK_BELL_USE", "BLOCK_BELL_RESONATE", "+Hồi Máu",
                "Vòng kim quang quét 10m gây sát thương nhẹ và hồi 3% HP cho bản thân.",
                0, 20, false, false, 0.0, 0, 6);
        add("Như Lai", 2, "TNTD_NhuLai_KimThanBatHoai", "Kim Thân Bất Hoại", 20, 25, 0.0, 0.0, 0.0, "buff", "gold_body",
                "BLOCK_ANVIL_USE", "BLOCK_BEACON_ACTIVATE", "Kim Thân -45%",
                "Hóa Kim Thân hộ thể: giảm 45% sát thương nhận trong 4s, chống choáng và đẩy lùi.",
                0, 30, false, false, 0.0, 0, 1);
        add("Như Lai", 3, "TNTD_NhuLai_NguChiSon", "Ngũ Chỉ Sơn", 16, 25, 1.5, 10.0, 5.0, "cc", "palm_mountain",
                "BLOCK_ANVIL_LAND", "ENTITY_GENERIC_EXPLODE", "Trói Chân 1.8s",
                "Ấn bàn tay núi vàng rơi xuống vùng 5m, trói chân và choáng mục tiêu 1.8s.",
                0, 40, false, false, 0.0, 0, 6);
        add("Như Lai", 4, "TNTD_NhuLai_ThienPhatGiangThe", "Thiên Phật Giáng Thế", 48, 60, 2.2, 14.0, 14.0, "aoe", "buddha_statues",
                "BLOCK_BEACON_POWER_SELECT", "ENTITY_LIGHTNING_BOLT_THUNDER", "Phá Giáp 50%",
                "Triệu hồi 3 tượng Phật kim quang giáng xuống 14m, xuyên 50% giáp và hồi 20% HP đồng đội trong vùng. Báo trước 0.9s.",
                18, 80, false, false, 0.0, 0, 10);

        // ============ 8. BẠCH CỐT PHU NHÂN — MAGE ============
        add("Bạch Cốt Phu Nhân", 1, "TNTD_BachCot_XuongTrangTrao", "Xương Trắng Trào", 5, 12, 1.1, 12.0, 4.0, "aoe", "bone_fan",
                "BLOCK_BONE_BLOCK_BREAK", "ENTITY_SKELETON_HURT", "Giảm Tốc",
                "Phun chùm gai xương trắng hình quạt 12m, gây sát thương và giảm 10% tốc chạy.",
                0, 15, false, false, 0.0, 0, 6);
        add("Bạch Cốt Phu Nhân", 2, "TNTD_BachCot_HutHon", "Hút Hồn", 12, 20, 0.9, 10.0, 3.0, "dot", "soul_chain",
                "ENTITY_WITHER_AMBIENT", "ENTITY_PLAYER_LEVELUP", "+Hút Máu",
                "Sợi chỉ tím xanh nối vào mục tiêu hút máu 3s, hồi 50% sát thương thành HP và sinh 1 Linh Hồn (tối đa 3).",
                0, 25, false, false, 2.0, 3, 1);
        add("Bạch Cốt Phu Nhân", 3, "TNTD_BachCot_ThiKhiLanTran", "Thi Khí Lan Tràn", 18, 25, 1.4, 8.0, 8.0, "aoe", "miasma",
                "ENTITY_ELDER_GUARDIAN_CURSE", "ENTITY_ELDER_GUARDIAN_CURSE", "Độc Khí",
                "Tỏa khí độc tím quanh người 8m, gây sát thương và giảm 20% hồi máu địch trong 4s.",
                0, 40, false, false, 0.0, 0, 6);
        add("Bạch Cốt Phu Nhân", 4, "TNTD_BachCot_VanCotHoaSinh", "Vạn Cốt Hóa Sinh", 46, 55, 2.4, 12.0, 12.0, "aoe", "bone_storm",
                "ENTITY_WITHER_SPAWN", "ENTITY_WITHER_SPAWN", "Bão Xương",
                "Dùng Linh Hồn tích lũy triệu hồi bão xương 12m trong 4s, mỗi Linh Hồn +10% sát thương và hồi HP bản thân. Báo trước 0.8s.",
                16, 80, false, false, 0.0, 0, 10);

        // ============ 9. LỤC NHĨ MĨ HẦU — DPS ============
        add("Lục Nhĩ Mĩ Hầu", 1, "TNTD_LucNhi_LinhNhiThinhPhong", "Linh Nhĩ Thính Phong", 5, 10, 0.9, 6.0, 2.0, "single", "sound_arc",
                "ENTITY_PLAYER_ATTACK_CRIT", "ENTITY_PLAYER_ATTACK_SWEEP", "Xuyên Giáp 15%",
                "Đòn đánh nhanh xuyên 15% phòng ngự, phát hiện quái ẩn gần đó trong 12m.",
                0, 12, false, false, 0.0, 0, 1);
        add("Lục Nhĩ Mĩ Hầu", 2, "TNTD_LucNhi_PhanThanAoAnh", "Phân Thân Ảo Ảnh", 16, 22, 0.0, 0.0, 0.0, "buff", "clone",
                "ENTITY_ILLUSIONER_MIRROR_MOVE", "ENTITY_ENDERMAN_TELEPORT", "2 Phân Thân",
                "Tạo 2 ảo ảnh kế bên trong 5s gây 30% ATK (không kéo aggro) và dịch chuyển nhẹ thoát khóa mục tiêu.",
                0, 30, false, false, 0.0, 0, 1);
        add("Lục Nhĩ Mĩ Hầu", 3, "TNTD_LucNhi_HauQuyenLienHoan", "Hầu Quyền Liên Hoàn", 12, 20, 1.5, 5.0, 2.5, "single", "punch_flurry",
                "ENTITY_PLAYER_ATTACK_SWEEP", "BLOCK_ANVIL_LAND", "Đẩy Lùi",
                "4 cú quyền nối tiếp trong 0.8s, cú cuối đấm văng mục tiêu 3m.",
                0, 15, false, false, 0.0, 0, 2);
        add("Lục Nhĩ Mĩ Hầu", 4, "TNTD_LucNhi_LucNhiChanThien", "Lục Nhĩ Chấn Thiên", 44, 55, 2.4, 10.0, 10.0, "aoe", "hex_shockwave",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Choáng 1s",
                "Phóng 6 đạo chấn động hình lục giác bán kính 10m làm choáng quái 1s mỗi đạo. Báo trước 0.6s.",
                12, 40, false, false, 0.0, 0, 10);

        // ============ 10. ĐƯỜNG TAM TẠNG — SUPPORT ============
        add("Đường Tam Tạng", 1, "TNTD_TamTang_KimCoChu", "Kim Cô Chú", 6, 12, 0.8, 10.0, 5.0, "cc", "golden_ring",
                "BLOCK_BELL_USE", "BLOCK_BELL_RESONATE", "Kim Cô 3s",
                "Niệm chú tạo vòng vàng siết yêu quái 10m, làm chậm 40% và giảm 15% sát thương gây ra trong 3s.",
                0, 25, false, false, 0.0, 0, 6);
        add("Đường Tam Tạng", 2, "TNTD_TamTang_NiemKinhHoiSinh", "Niệm Kinh Hồi Sinh", 14, 20, 0.0, 9.0, 0.0, "heal", "healing_script",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "+Hồi Máu",
                "Hồi 22% HP cho đồng đội gần nhất trong 3s và xóa thiêu đốt/độc.",
                0, 30, true, false, 0.0, 0, 1);
        add("Đường Tam Tạng", 3, "TNTD_TamTang_CaSaBaoHo", "Cà Sa Bảo Hộ", 22, 25, 0.0, 11.0, 11.0, "buff", "kasaya",
                "ITEM_ARMOR_EQUIP_GOLD", "BLOCK_BEACON_ACTIVATE", "Cà Sa 5s",
                "Phủ áo Cà Sa vàng đỏ cho đồng đội 11m: khiên 22% HP 5s, giảm 25% sát thương nhận và miễn khống chế 2s.",
                0, 30, false, false, 0.0, 0, 6);
        add("Đường Tam Tạng", 4, "TNTD_TamTang_PhatQuangDoThe", "Phật Quang Độ Thế", 45, 55, 1.0, 13.0, 13.0, "heal", "buddha_light",
                "BLOCK_BEACON_ACTIVATE", "ENTITY_LIGHTNING_BOLT_THUNDER", "Thanh Tẩy",
                "Kinh văn Phật quang phủ 13m: hồi 30% HP nhóm, thanh tẩy trạng thái xấu và giảm 30% sát thương địch trong vùng 5s. Báo trước 0.9s.",
                18, 80, true, false, 0.0, 0, 10);

        // ============ 11. DAO TRÌ KIM MẪU — SUPPORT ============
        add("Dao Trì Kim Mẫu", 1, "TNTD_KimMau_SuongSenHoiSinh", "Sương Sen Hồi Sinh", 6, 14, 0.8, 12.0, 5.0, "heal", "lotus_dew",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "+Hồi HP/Mana",
                "Rải sương sen 12m hồi 8% HP, thanh tẩy độc và hồi 8% Mana cho đồng đội.",
                0, 25, true, false, 0.0, 0, 6);
        extra("TNTD_KimMau_SuongSenHoiSinh", 1, 0, 0.0, 0.0, 0.08, 0.0, 0.0, 0.0, 0.08, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Dao Trì Kim Mẫu", 2, "TNTD_KimMau_DaoTienBatLao", "Đào Tiên Bất Lão", 12, 20, 0.0, 0.0, 8.0, "buff", "peach_aura",
                "BLOCK_AZALEA_LEAVES_BREAK", "BLOCK_BEACON_ACTIVATE", "Đào Tiên 5s",
                "Tặng đào tiên cho đồng đội 8m: hồi 15% HP và 15% Mana trong 5s, tổng hồi giới hạn 25% HP mỗi 10s.",
                0, 30, true, false, 0.0, 0, 8);
        extra("TNTD_KimMau_DaoTienBatLao", 1, 0, 0.0, 0.0, 0.15, 0.0, 0.0, 5.0, 0.15, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Dao Trì Kim Mẫu", 3, "TNTD_KimMau_HoanMenhCanKhon", "Hoán Mệnh Càn Khôn", 18, 22, 0.9, 10.0, 4.0, "cc", "yin_yang_swap",
                "BLOCK_AMETHYST_BLOCK_CHIME", "BLOCK_BELL_RESONATE", "Hoán HP↔Mana",
                "Hoán 20% HP hiện tại thành Mana rồi chuyển hóa Mana thành HP cho đồng đội 10m; làm choáng địch 1.2s (hồi tối đa 25% HP/10s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_KimMau_HoanMenhCanKhon", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 4.0, 0.0, 0.2, 0.2, 1.2, 0, 0.0, 0.0, 0.0, false, false);
        add("Dao Trì Kim Mẫu", 4, "TNTD_KimMau_VanHoaThanhMau", "Vạn Hoa Thánh Mẫu", 44, 55, 1.4, 14.0, 14.0, "heal", "empress_bloom",
                "BLOCK_BEACON_ACTIVATE", "ENTITY_LIGHTNING_BOLT_THUNDER", "Thánh Mẫu 6s",
                "Hiện thân Vạn Hoa Thánh Mẫu: hồi 30% HP nhóm 14m, khiên 16% HP, hồi 25% Mana, thanh tẩy trạng thái xấu; khóa khống chế kẻ địch 1.5s (tối đa 1 lần/4s). Báo trước 0.7s.",
                14, 70, true, false, 0.0, 0, 10);
        extra("TNTD_KimMau_VanHoaThanhMau", 1, 0, 0.0, 0.0, 0.3, 0.16, 0.0, 0.0, 0.25, 0.0, 0.0, 1.5, 4, 0.0, 0.0, 0.0, true, false);

        // ============ 12. ĐẤU CHIẾN THẮNG PHẬT — DPS ============
        add("Đấu Chiến Thắng Phật", 1, "TNTD_DauChien_PhaVanQuyen", "Phá Vân Quyền", 5, 10, 0.7, 5.0, 3.0, "single", "victory_fist",
                "ENTITY_PLAYER_ATTACK_SWEEP", "ENTITY_PLAYER_ATTACK_CRIT", "Đẩy Lùi",
                "2 cú quyền liên hoàn phá vân 5m, đẩy lùi nhẹ. Sát thương thấp hơn Tuyệt Kỹ rất nhiều.",
                0, 10, false, false, 0.0, 0, 2);
        extra("TNTD_DauChien_PhaVanQuyen", 2, 2, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Đấu Chiến Thắng Phật", 2, "TNTD_DauChien_BoChienVan", "Bộ Chiến Vân", 8, 14, 0.65, 8.0, 4.0, "single", "war_step",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_PLAYER_ATTACK_SWEEP", "Tăng Tốc",
                "Lướt 6m theo bước chiến, đánh phụ 65% và tăng 15% tốc độ trong 3s.",
                0, 12, false, true, 0.0, 0, 2);
        extra("TNTD_DauChien_BoChienVan", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.15, false, false);
        add("Đấu Chiến Thắng Phật", 3, "TNTD_DauChien_ThangPhatAn", "Thắng Phật Ấn", 14, 22, 0.85, 10.0, 5.0, "aoe", "victory_seal",
                "BLOCK_BELL_USE", "BLOCK_ANVIL_LAND", "Choáng 0.8s",
                "Ấn vàng trấn áp vùng 5m trong 10m, gây 85% sát thương và choáng 0.8s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_DauChien_ThangPhatAn", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.8, 0, 0.0, 0.0, 0.0, false, false);
        add("Đấu Chiến Thắng Phật", 4, "TNTD_DauChien_DaiChienPhatThien", "Đại Chiến Thắng Phật Thiên", 48, 75, 2.6, 14.0, 10.0, "aoe", "hundred_fists",
                "ENTITY_GENERIC_ROAR", "ENTITY_LIGHTNING_BOLT_THUNDER", "Vạn Quyền",
                "Hóa thân Đấu Chiến Thắng Phật: 12 luồng quyền quang tốc độ cao trong 2.4s; bán kính tăng theo bậc tới tối đa 20m, tiêu hao Mana rất lớn, hồi lâu, tối đa 20 mục tiêu. Báo trước 0.8s.",
                16, 70, false, false, 0.0, 0, 20);
        extra("TNTD_DauChien_DaiChienPhatThien", 12, 4, 20.0, 0.4, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.5, 5, 0.0, 0.0, 0.0, false, false);

        // ============ 13. QUAN THẾ ÂM BỒ TÁT — SUPPORT ============
        add("Quan Thế Âm Bồ Tát", 1, "TNTD_QuanAm_CamLoPhoTu", "Cam Lồ Phổ Tứ", 6, 14, 0.75, 10.0, 6.0, "heal", "willow_dew",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "+Hồi Máu",
                "Nhỏ giọt cam lồ 10m: hồi 10% HP, tạo khiên 6% HP và thanh tẩy trạng thái xấu cho đồng đội.",
                0, 22, true, false, 0.0, 0, 6);
        extra("TNTD_QuanAm_CamLoPhoTu", 1, 0, 0.0, 0.0, 0.1, 0.06, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Quan Thế Âm Bồ Tát", 2, "TNTD_QuanAm_TinhBinhHoThe", "Tịnh Bình Hộ Thế", 14, 22, 0.0, 0.0, 10.0, "buff", "vase_shield",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_BEACON_POWER_SELECT", "Khiên Tịnh Bình",
                "Tịnh bình hóa khiên 22% HP, giảm 20% sát thương nhận trong 5s cho đồng đội 10m.",
                0, 30, false, false, 0.0, 0, 8);
        extra("TNTD_QuanAm_TinhBinhHoThe", 1, 0, 0.0, 0.0, 0.0, 0.22, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Quan Thế Âm Bồ Tát", 3, "TNTD_QuanAm_LienHoaTranHon", "Liên Hoa Trấn Hồn", 16, 24, 1.1, 10.0, 5.0, "cc", "lotus_seal",
                "BLOCK_BELL_USE", "BLOCK_ANVIL_LAND", "Trấn Hồn 1.6s",
                "Hóa sen vàng khóa kẻ địch 10m trong 1.6s và kéo nhẹ vào tâm (mỗi mục tiêu tối đa 1 lần/5s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_QuanAm_LienHoaTranHon", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.6, 5, 0.0, 0.0, 0.0, false, true);
        add("Quan Thế Âm Bồ Tát", 4, "TNTD_QuanAm_ThienThuDoThe", "Thiên Thủ Thiên Nhãn Độ Thế", 46, 60, 1.8, 14.0, 14.0, "heal", "thousand_hands",
                "BLOCK_BEACON_ACTIVATE", "ENTITY_LIGHTNING_BOLT_THUNDER", "Thiên Thủ Hộ Trì",
                "Thiên thủ hộ trì 14m: hồi 28% HP, khiên 18%, giảm 25% sát thương nhận 5s, thanh tẩy; địch bị khống chế 2s (tối đa 1 lần/6s). Báo trước 0.8s.",
                16, 80, true, false, 0.0, 0, 10);
        extra("TNTD_QuanAm_ThienThuDoThe", 1, 0, 0.0, 0.0, 0.28, 0.18, 0.25, 5.0, 0.0, 0.0, 0.0, 2.0, 6, 0.0, 0.0, 0.0, true, false);

        // ============ 14. NA TRA — DPS ============
        add("Na Tra", 1, "TNTD_NaTra_PhongHoaThuong", "Phong Hỏa Thương", 5, 10, 0.95, 5.0, 2.0, "single", "fire_spear",
                "ITEM_TRIDENT_THROW", "ENTITY_PLAYER_ATTACK_CRIT", "Xuyên Mục Tiêu",
                "Đâm ngọn thương lửa 5m gây 95% sát thương lên mục tiêu phía trước.",
                0, 10, false, false, 0.0, 0, 1);
        add("Na Tra", 2, "TNTD_NaTra_PhongHoaLuan", "Phong Hỏa Luân", 9, 16, 0.7, 7.0, 4.0, "aoe", "flame_wheels",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_GENERIC_EXPLODE", "Tăng Tốc",
                "Lướt 7m trên bánh xe lửa gây 70% sát thương quanh đường lướt và tăng 25% tốc độ trong 3s.",
                0, 15, false, true, 0.0, 0, 4);
        extra("TNTD_NaTra_PhongHoaLuan", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.25, false, false);
        add("Na Tra", 3, "TNTD_NaTra_CanKhonVong", "Càn Khôn Vòng", 14, 22, 1.2, 12.0, 4.0, "aoe", "chakram_ring",
                "ITEM_TRIDENT_THROW", "ENTITY_PLAYER_ATTACK_SWEEP", "Choáng 0.7s",
                "Ném Càn Khôn Vòng quét vòng cung 12m gây 120% sát thương và choáng 0.7s.",
                0, 20, false, false, 0.0, 0, 6);
        extra("TNTD_NaTra_CanKhonVong", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.7, 0, 0.0, 0.0, 0.0, false, false);
        add("Na Tra", 4, "TNTD_NaTra_TamDauLucTy", "Tam Đầu Lục Tỷ Hóa Thân", 42, 58, 2.4, 10.0, 10.0, "aoe", "three_head_fire",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Tam Đầu Hỏa",
                "Hóa Tam Đầu Lục Tỷ phun lửa 6 đợt bán kính 10m, thiêu đốt và choáng ngắn (tối đa 1 lần/4s). Báo trước 0.7s.",
                14, 50, false, false, 0.0, 0, 10);
        extra("TNTD_NaTra_TamDauLucTy", 6, 5, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.6, 4, 0.0, 0.0, 0.0, false, false);

        // ============ 15. NGƯU MA VƯƠNG — TANK ============
        add("Ngưu Ma Vương", 1, "TNTD_NguuMa_CuPhuTranDia", "Cự Phủ Trấn Địa", 5, 10, 0.85, 5.0, 4.0, "aoe", "bull_stomp",
                "BLOCK_STONE_BREAK", "ENTITY_GENERIC_EXPLODE", "Chấn Động",
                "Dậm mạnh xuống đất tạo chấn động 4m gây 85% sát thương và choáng 0.6s.",
                0, 12, false, false, 0.0, 0, 6);
        extra("TNTD_NguuMa_CuPhuTranDia", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.6, 0, 0.0, 0.0, 0.0, false, false);
        add("Ngưu Ma Vương", 2, "TNTD_NguuMa_MaNguuGam", "Ma Ngưu Gầm", 11, 16, 0.6, 8.0, 8.0, "taunt", "bull_roar",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_IRON_GOLEM_HURT", "Khiêu Khích 3s",
                "Gầm thét ép quái 8m tấn công mình trong 3s và giảm 15% sát thương nhận trong 4s.",
                0, 20, false, false, 0.0, 0, 8);
        extra("TNTD_NguuMa_MaNguuGam", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.15, 4.0, 0.0, 0.0, 0.0, 0.0, 0, 3.0, 0.0, 0.0, false, false);
        add("Ngưu Ma Vương", 3, "TNTD_NguuMa_BatDongMaThan", "Bất Động Ma Thân", 20, 24, 0.0, 0.0, 6.0, "buff", "iron_hide",
                "ITEM_ARMOR_EQUIP_IRON", "BLOCK_ANVIL_USE", "Ma Thân 5s",
                "Hóa da trâu đá: giảm 35% sát thương nhận, khiên 18% HP và phản 15% sát thương trong 5s.",
                0, 25, false, false, 0.0, 0, 1);
        extra("TNTD_NguuMa_BatDongMaThan", 1, 0, 0.0, 0.0, 0.0, 0.18, 0.35, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.15, 0.0, false, false);
        add("Ngưu Ma Vương", 4, "TNTD_NguuMa_VanThuTrieuTay", "Vạn Thú Triều Tây", 44, 56, 2.2, 10.0, 10.0, "aoe", "bull_quake",
                "ENTITY_WITHER_SPAWN", "ENTITY_GENERIC_EXPLODE", "Đại Chấn 10m",
                "Hiện thân Ngưu Ma Vương: 3 đợt sóng chấn động 10m, hút quái vào tâm, choáng 1.2s (tối đa 1 lần/4s) và giảm 25% sát thương nhận 5s. Báo trước 0.7s.",
                14, 60, false, false, 0.0, 0, 12);
        extra("TNTD_NguuMa_VanThuTrieuTay", 3, 8, 0.0, 0.0, 0.0, 0.0, 0.25, 5.0, 0.0, 0.0, 0.0, 1.2, 4, 0.0, 0.0, 0.0, false, true);

        // ============ 16. CỬU THIÊN THẦN NỮ — MAGE ============
        add("Cửu Thiên Thần Nữ", 1, "TNTD_CuuThien_TienAmKhuc", "Tiên Âm Khúc", 5, 12, 0.9, 14.0, 3.0, "aoe", "nine_string",
                "BLOCK_NOTE_BLOCK_HARP", "BLOCK_NOTE_BLOCK_CHIME", "Pháp Âm",
                "Gảy khúc tiên âm 14m gây 90% sát thương lan tới mục tiêu trong bán kính 3m.",
                0, 15, false, false, 0.0, 0, 6);
        add("Cửu Thiên Thần Nữ", 2, "TNTD_CuuThien_HuyenVuTran", "Huyền Vũ Trận", 13, 24, 1.1, 10.0, 6.0, "aoe", "star_array",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_AMETHYST_BLOCK_CHIME", "Trận Sao 1s",
                "Dựng trận sao 6m hút kẻ địch vào tâm và khóa 1s (tối đa 1 lần/4s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_CuuThien_HuyenVuTran", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 4, 0.0, 0.0, 0.0, false, true);
        add("Cửu Thiên Thần Nữ", 3, "TNTD_CuuThien_ThanQuangHoThe", "Thần Quang Hộ Thể", 18, 22, 0.5, 0.0, 8.0, "buff", "moon_veil",
                "BLOCK_AMETHYST_BLOCK_CHIME", "BLOCK_BEACON_ACTIVATE", "Nguyệt Quang",
                "Ánh trăng bảo hộ đồng đội 8m: khiên 15% HP, giảm 15% sát thương nhận, tăng 10% tốc độ trong 4s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_CuuThien_ThanQuangHoThe", 1, 0, 0.0, 0.0, 0.0, 0.15, 0.15, 4.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.1, false, false);
        add("Cửu Thiên Thần Nữ", 4, "TNTD_CuuThien_CuuThienNgocVuc", "Cửu Thiên Ngọc Vực", 44, 58, 2.3, 14.0, 12.0, "aoe", "nine_heavens",
                "ENTITY_WITHER_SPAWN", "ENTITY_LIGHTNING_BOLT_THUNDER", "Ngọc Vực 6s",
                "Mở Cửu Thiên Ngọc Vực 12m: 4 đợt thần quang, kéo địch và khống chế 1.8s (tối đa 1 lần/6s), đồng đội +15% tốc độ. Báo trước 0.8s.",
                16, 80, false, false, 0.0, 0, 10);
        extra("TNTD_CuuThien_CuuThienNgocVuc", 4, 8, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.8, 6, 0.0, 0.0, 0.0, false, true);

        // ============ 17. SA NGỘ TỊNH — TANK ============
        add("Sa Ngộ Tịnh", 1, "TNTD_SaNgo_KhangYeuTruong", "Hàng Yêu Trượng", 5, 10, 0.8, 4.0, 3.0, "aoe", "staff_arc",
                "BLOCK_ANVIL_LAND", "ENTITY_PLAYER_ATTACK_SWEEP", "Choáng Ngắn",
                "Quét bảo trượng vòng cung 4m gây 80% sát thương và choáng 0.4s.",
                0, 10, false, false, 0.0, 0, 5);
        extra("TNTD_SaNgo_KhangYeuTruong", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.4, 0, 0.0, 0.0, 0.0, false, false);
        add("Sa Ngộ Tịnh", 2, "TNTD_SaNgo_SaMacCanBuoc", "Sa Mạc Cản Bước", 12, 18, 0.6, 9.0, 5.0, "cc", "sand_trap",
                "BLOCK_SAND_BREAK", "BLOCK_STONE_BREAK", "Trói Chân 1.4s",
                "Rải cát Lưu Sa 9m: trói chân địch 1.4s, hút nhẹ vào tâm (tối đa 1 lần/4s).",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_SaNgo_SaMacCanBuoc", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.4, 4, 0.0, 0.0, 0.0, false, true);
        add("Sa Ngộ Tịnh", 3, "TNTD_SaNgo_ThuyGioiTinhTho", "Thủy Giới Tịnh Thổ", 18, 22, 0.4, 10.0, 7.0, "buff", "river_guard",
                "ITEM_ARMOR_EQUIP_IRON", "BLOCK_BEACON_ACTIVATE", "Hộ Thân",
                "Dòng nước tịnh thổ bao đồng đội 10m: khiên 18% HP, giảm 20% sát thương nhận trong 5s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_SaNgo_ThuyGioiTinhTho", 1, 0, 0.0, 0.0, 0.0, 0.18, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Sa Ngộ Tịnh", 4, "TNTD_SaNgo_KimThanLaHan", "Kim Thân La Hán", 42, 54, 1.8, 8.0, 8.0, "aoe", "arhat_guard",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Kim Thân 6s",
                "Hóa Kim Thân La Hán: kéo quái 4s, giảm 30% sát thương nhận, phản 20% và choáng 1s (tối đa 1 lần/5s). Báo trước 0.7s.",
                14, 50, false, false, 0.0, 0, 8);
        extra("TNTD_SaNgo_KimThanLaHan", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.3, 6.0, 0.0, 0.0, 0.0, 1.0, 5, 4.0, 0.2, 0.0, false, false);

        // ============ 18. VẠN THÁNH LONG VƯƠNG — MAGE ============
        add("Vạn Thánh Long Vương", 1, "TNTD_LongVuong_LongTucThuyTrieu", "Long Tức Thủy Triều", 5, 12, 1.0, 14.0, 4.0, "aoe", "tide_wave",
                "ENTITY_DROWNED_HURT", "ENTITY_GENERIC_SPLASH", "Thủy Triều",
                "Phun sóng triều 14m gây 100% sát thương và kéo nhẹ kẻ địch về phía người chơi.",
                0, 15, false, false, 0.0, 0, 6);
        extra("TNTD_LongVuong_LongTucThuyTrieu", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, true);
        add("Vạn Thánh Long Vương", 2, "TNTD_LongVuong_BangGiapLongLan", "Băng Giáp Long Lân", 14, 20, 0.0, 0.0, 8.0, "buff", "scale_guard",
                "ITEM_ARMOR_EQUIP_TURTLE", "BLOCK_BEACON_ACTIVATE", "Long Lân 5s",
                "Vảy rồng băng phủ đồng đội 8m: khiên 20% HP và giảm 15% sát thương nhận trong 5s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_LongVuong_BangGiapLongLan", 1, 0, 0.0, 0.0, 0.0, 0.2, 0.15, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Vạn Thánh Long Vương", 3, "TNTD_LongVuong_LoiDienLongChau", "Lôi Điện Long Châu", 16, 26, 1.4, 16.0, 4.0, "aoe", "thunder_pearl",
                "ENTITY_LIGHTNING_BOLT_THUNDER", "ENTITY_LIGHTNING_BOLT_IMPACT", "Điện Choáng 1.2s",
                "Ném Long Châu gọi sét 16m, nổ bán kính 4m và choáng 1.2s (tối đa 1 lần/4s).",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_LongVuong_LoiDienLongChau", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.2, 4, 0.0, 0.0, 0.0, false, false);
        add("Vạn Thánh Long Vương", 4, "TNTD_LongVuong_VanThanhLongHai", "Vạn Thánh Long Hải", 46, 60, 2.4, 16.0, 14.0, "aoe", "dragon_tsunami",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Đại Hồng Thủy",
                "Triệu hồi Long Hải 3 đợt sóng thần 14m, hút quái và khống chế 1.5s (tối đa 1 lần/6s). Báo trước 0.8s.",
                16, 80, false, false, 0.0, 0, 12);
        extra("TNTD_LongVuong_VanThanhLongHai", 3, 8, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.5, 6, 0.0, 0.0, 0.0, false, true);

        // ============ 19. VẠN THÁNH CÔNG CHÚA — SUPPORT ============
        add("Vạn Thánh Công Chúa", 1, "TNTD_CongChua_ThanhAnChiHuy", "Thánh Ấn Chỉ Huy", 6, 14, 1.0, 12.0, 4.0, "aoe", "royal_seal",
                "BLOCK_BELL_USE", "BLOCK_ANVIL_LAND", "Ấn Chỉ Huy",
                "Đóng ấn vàng 12m gây 100% sát thương và choáng 0.6s.",
                0, 15, false, false, 0.0, 0, 6);
        extra("TNTD_CongChua_ThanhAnChiHuy", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.6, 0, 0.0, 0.0, 0.0, false, false);
        add("Vạn Thánh Công Chúa", 2, "TNTD_CongChua_ChienThuatDieuBinh", "Chiến Thuật Điều Binh", 15, 22, 0.0, 0.0, 10.0, "buff", "banner_command",
                "BLOCK_BEACON_ACTIVATE", "ENTITY_VILLAGER_CELEBRATE", "Điều Binh 5s",
                "Cắm cờ hiệu 10m: đồng đội +15% tốc độ và giảm 15% sát thương nhận trong 5s.",
                0, 25, false, false, 0.0, 0, 8);
        extra("TNTD_CongChua_ChienThuatDieuBinh", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.15, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.15, false, false);
        add("Vạn Thánh Công Chúa", 3, "TNTD_CongChua_ThanQuyenCuuVien", "Thần Quyền Cứu Viện", 18, 24, 0.0, 0.0, 10.0, "heal", "royal_grace",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "+Hồi Máu",
                "Chiếu thánh quyền 10m: hồi 18% HP, tạo khiên 12% HP và thanh tẩy trạng thái xấu cho đồng đội.",
                0, 25, true, false, 0.0, 0, 8);
        extra("TNTD_CongChua_ThanQuyenCuuVien", 1, 0, 0.0, 0.0, 0.18, 0.12, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Vạn Thánh Công Chúa", 4, "TNTD_CongChua_VanThanhQuangMinhGioi", "Vạn Thánh Quang Minh Giới", 45, 58, 2.0, 14.0, 14.0, "heal", "princess_domain",
                "BLOCK_BEACON_POWER_SELECT", "ENTITY_LIGHTNING_BOLT_IMPACT", "Quang Minh Giới",
                "Mở Quang Minh Giới 14m: hồi 26% HP, khiên 20%, giảm 20% sát thương nhận, +15% tốc, thanh tẩy; địch bị khống chế 1.5s (tối đa 1 lần/6s). Báo trước 0.8s.",
                16, 80, true, false, 0.0, 0, 10);
        extra("TNTD_CongChua_VanThanhQuangMinhGioi", 1, 0, 0.0, 0.0, 0.26, 0.2, 0.2, 5.0, 0.0, 0.0, 0.0, 1.5, 6, 0.0, 0.0, 0.15, true, false);

        // ============ 20. NHỊ LANG THẦN DƯƠNG TIỄN — DPS ============
        add("Nhị Lang Thần Dương Tiễn", 1, "TNTD_NhiLang_ThienNhanTram", "Thiên Nhãn Trảm", 5, 10, 1.0, 6.0, 2.0, "single", "third_eye_slash",
                "ENTITY_PLAYER_ATTACK_CRIT", "ENTITY_PLAYER_ATTACK_SWEEP", "Truy Kích",
                "Chém dứt khoát 6m bằng đao quang Thiên Nhãn.",
                0, 10, false, false, 0.0, 0, 1);
        add("Nhị Lang Thần Dương Tiễn", 2, "TNTD_NhiLang_KhieuThienKhuyen", "Khiếu Thiên Khuyển", 12, 18, 0.9, 10.0, 3.0, "single", "hound_fang",
                "ENTITY_WOLF_GROWL", "ENTITY_WOLF_ATTACK", "Khóa Mục Tiêu",
                "Thả Khiếu Thiên Khuyển lao 10m cắn mục tiêu, choáng 0.8s.",
                0, 15, false, false, 0.0, 0, 2);
        extra("TNTD_NhiLang_KhieuThienKhuyen", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.8, 0, 0.0, 0.0, 0.0, false, false);
        add("Nhị Lang Thần Dương Tiễn", 3, "TNTD_NhiLang_PhucMaTamDao", "Phục Ma Tam Đao", 14, 22, 1.4, 12.0, 3.0, "aoe", "triple_blade",
                "ENTITY_PLAYER_ATTACK_SWEEP", "ENTITY_PLAYER_ATTACK_CRIT", "Tam Đao",
                "Ba đường đao quang 12m cắt ngang mục tiêu trong bán kính 3m.",
                0, 20, false, false, 0.0, 0, 4);
        extra("TNTD_NhiLang_PhucMaTamDao", 3, 2, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Nhị Lang Thần Dương Tiễn", 4, "TNTD_NhiLang_PhapTuongNhiLang", "Pháp Tướng Nhị Lang", 44, 56, 2.5, 14.0, 10.0, "aoe", "celestial_general",
                "ENTITY_GENERIC_ROAR", "ENTITY_LIGHTNING_BOLT_THUNDER", "Pháp Tướng",
                "Hiện Pháp Tướng Nhị Lang 4 đợt đao quang 10m, khống chế 1s (tối đa 1 lần/5s). Báo trước 0.8s.",
                16, 60, false, false, 0.0, 0, 10);
        extra("TNTD_NhiLang_PhapTuongNhiLang", 4, 6, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 5, 0.0, 0.0, 0.0, false, false);

        // ============ 21. BẠCH LONG MÃ TIỂU BẠCH — SUPPORT ============
        add("Bạch Long Mã Tiểu Bạch", 1, "TNTD_BachLong_LongVanDap", "Long Vân Đạp", 6, 12, 1.0, 8.0, 3.0, "aoe", "white_dragon_dash",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_GENERIC_SPLASH", "Tăng Tốc",
                "Lướt 6m trên mây bạc gây 100% sát thương và tăng 20% tốc độ trong 3s.",
                0, 12, false, true, 0.0, 0, 5);
        extra("TNTD_BachLong_LongVanDap", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.2, false, false);
        add("Bạch Long Mã Tiểu Bạch", 2, "TNTD_BachLong_HoTongThanQuang", "Hộ Tống Thần Quang", 14, 20, 0.0, 0.0, 10.0, "buff", "escort_light",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_BEACON_POWER_SELECT", "Hộ Tống 5s",
                "Quang lộ hộ tống đồng đội 10m: khiên 14% HP, giảm 20% sát thương nhận, +10% tốc trong 5s.",
                0, 25, false, false, 0.0, 0, 8);
        extra("TNTD_BachLong_HoTongThanQuang", 1, 0, 0.0, 0.0, 0.0, 0.14, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.1, false, false);
        add("Bạch Long Mã Tiểu Bạch", 3, "TNTD_BachLong_ThanhLongCamLo", "Thanh Long Cam Lồ", 16, 22, 0.0, 10.0, 6.0, "heal", "dragon_rain",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "Long Vũ",
                "Mưa rồng cam lồ 10m: hồi 16% HP, thanh tẩy trạng thái xấu và hồi 10% Mana cho đồng đội.",
                0, 25, true, false, 0.0, 0, 6);
        extra("TNTD_BachLong_ThanhLongCamLo", 1, 0, 0.0, 0.0, 0.16, 0.0, 0.0, 0.0, 0.1, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Bạch Long Mã Tiểu Bạch", 4, "TNTD_BachLong_BachLongHangThe", "Bạch Long Hàng Thế", 44, 56, 1.8, 14.0, 14.0, "heal", "white_dragon_sky",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_LIGHTNING_BOLT_THUNDER", "Bạch Long",
                "Bạch Long giáng thế 14m: hồi 24% HP, khiên 16%, giảm 20% sát thương nhận 5s, thanh tẩy; địch bị khống chế 1.2s (tối đa 1 lần/5s). Báo trước 0.8s.",
                16, 70, true, false, 0.0, 0, 10);
        extra("TNTD_BachLong_BachLongHangThe", 1, 0, 0.0, 0.0, 0.24, 0.16, 0.2, 5.0, 0.0, 0.0, 0.0, 1.2, 5, 0.0, 0.0, 0.0, true, false);

        // ============ 22. THIẾT PHIẾN CÔNG CHÚA — MAGE ============
        add("Thiết Phiến Công Chúa", 1, "TNTD_ThietPhien_PhienHoa", "Phiến Hỏa", 5, 12, 1.1, 12.0, 3.0, "aoe", "fan_flame",
                "ENTITY_BLAZE_SHOOT", "ENTITY_BLAZE_BURN", "Thiêu Đốt",
                "Quạt ngọn lửa 12m nổ bán kính 3m, gây 110% sát thương.",
                0, 15, false, false, 0.0, 0, 4);
        add("Thiết Phiến Công Chúa", 2, "TNTD_ThietPhien_CuongPhongPhien", "Cuồng Phong Phiến", 12, 22, 0.8, 10.0, 6.0, "aoe", "gale_fan",
                "ITEM_TRIDENT_RIPTIDE_1", "ENTITY_GENERIC_EXPLODE", "Kéo Quái",
                "Quạt cuồng phong 10m kéo kẻ địch vào tâm và khóa 0.8s (tối đa 1 lần/4s).",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_ThietPhien_CuongPhongPhien", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.8, 4, 0.0, 0.0, 0.0, false, true);
        add("Thiết Phiến Công Chúa", 3, "TNTD_ThietPhien_HoaDiemSonAn", "Hỏa Diệm Sơn Ấn", 16, 26, 1.5, 12.0, 4.0, "dot", "flame_mountain_curse",
                "ENTITY_BLAZE_BURN", "BLOCK_LAVA_POP", "Thiêu 2.5%/s",
                "Khắc ấn núi lửa 12m: đốt 2.5% HP mỗi giây trong 4s.",
                0, 40, false, false, 2.5, 4, 4);
        add("Thiết Phiến Công Chúa", 4, "TNTD_ThietPhien_BaTieuHoaLongPhong", "Ba Tiêu Hỏa Long Phong", 44, 58, 2.5, 14.0, 12.0, "aoe", "hurricane_fire",
                "ENTITY_GENERIC_ROAR", "ENTITY_GENERIC_EXPLODE", "Bão Lửa",
                "Quạt bão lửa 12m: 3 đợt sát thương, thiêu 3%/s trong 4s, choáng 1s (tối đa 1 lần/5s). Báo trước 0.8s.",
                16, 80, false, false, 3.0, 4, 10);
        extra("TNTD_ThietPhien_BaTieuHoaLongPhong", 3, 8, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 5, 0.0, 0.0, 0.0, false, false);

        // ============ 23. HỒNG HÀI NHI — MAGE ============
        add("Hồng Hài Nhi", 1, "TNTD_HongHai_TamMuoiHoaCau", "Tam Muội Hỏa Cầu", 5, 12, 1.0, 12.0, 3.0, "aoe", "child_fireball",
                "ITEM_FIRECHARGE_USE", "ENTITY_BLAZE_BURN", "Thiêu 1.5%/s",
                "Phóng hỏa cầu tam sắc 12m, nổ bán kính 3m và thiêu 1.5%/s trong 3s.",
                0, 18, false, false, 1.5, 3, 4);
        add("Hồng Hài Nhi", 2, "TNTD_HongHai_HoaXaLuot", "Hỏa Xa Lướt", 10, 18, 0.9, 8.0, 3.0, "aoe", "fire_cart",
                "ENTITY_BLAZE_SHOOT", "ENTITY_GENERIC_EXPLODE", "Tăng Tốc",
                "Cưỡi xe lửa lao 8m gây 90% sát thương và tăng 15% tốc trong 3s.",
                0, 15, false, true, 0.0, 0, 4);
        extra("TNTD_HongHai_HoaXaLuot", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.15, false, false);
        add("Hồng Hài Nhi", 3, "TNTD_HongHai_TamMuoiChanHoaAn", "Tam Muội Chân Hỏa Ấn", 16, 25, 1.3, 10.0, 5.0, "aoe", "inferno_seal",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_LAVA_POP", "Hỏa Ấn 0.9s",
                "Đóng ấn Tam Muội 5m gây 130% sát thương và choáng 0.9s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_HongHai_TamMuoiChanHoaAn", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.9, 0, 0.0, 0.0, 0.0, false, false);
        add("Hồng Hài Nhi", 4, "TNTD_HongHai_TamMuoiLuyenNguc", "Tam Muội Luyện Ngục", 42, 56, 2.4, 14.0, 12.0, "aoe", "fire_prison",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Luyện Ngục",
                "Mở lò Tam Muội 12m: 4 đợt hỏa công, thiêu 3.5%/s trong 5s. Báo trước 0.8s.",
                16, 80, false, false, 3.5, 5, 10);
        extra("TNTD_HongHai_TamMuoiLuyenNguc", 4, 8, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);

        // ============ 24. TRẤN NGUYÊN TỬ ĐẠI TIÊN — TANK ============
        add("Trấn Nguyên Tử Đại Tiên", 1, "TNTD_TranNguyen_DiaTienTranTho", "Địa Tiên Trấn Thổ", 5, 10, 0.8, 6.0, 5.0, "aoe", "earth_palm",
                "BLOCK_STONE_BREAK", "ENTITY_GENERIC_EXPLODE", "Trấn Đất",
                "Chưởng đất 6m gây 80% sát thương và choáng 0.6s.",
                0, 12, false, false, 0.0, 0, 6);
        extra("TNTD_TranNguyen_DiaTienTranTho", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.6, 0, 0.0, 0.0, 0.0, false, false);
        add("Trấn Nguyên Tử Đại Tiên", 2, "TNTD_TranNguyen_CanKhonTuLy", "Càn Khôn Tụ Lý", 16, 24, 0.7, 12.0, 5.0, "cc", "sleeve_gourd",
                "ENTITY_ENDERMAN_TELEPORT", "ENTITY_GENERIC_EXPLODE", "Thu Vật 1.8s",
                "Tay áo Càn Khôn hút kẻ địch 12m vào tâm và giam giữ 1.8s (tối đa 1 lần/5s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_TranNguyen_CanKhonTuLy", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.8, 5, 0.0, 0.0, 0.0, false, true);
        add("Trấn Nguyên Tử Đại Tiên", 3, "TNTD_TranNguyen_NhanSamQuaHoMenh", "Nhân Sâm Quả Hộ Mệnh", 20, 24, 0.0, 0.0, 8.0, "buff", "ginseng_bless",
                "BLOCK_AZALEA_LEAVES_BREAK", "BLOCK_BEACON_ACTIVATE", "Hộ Mệnh 5s",
                "Chia Nhân Sâm Quả cho đồng đội 8m: hồi 15% HP, khiên 20% HP, giảm 20% sát thương nhận trong 5s.",
                0, 25, true, false, 0.0, 0, 8);
        extra("TNTD_TranNguyen_NhanSamQuaHoMenh", 1, 0, 0.0, 0.0, 0.15, 0.2, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Trấn Nguyên Tử Đại Tiên", 4, "TNTD_TranNguyen_DiaTienTranSon", "Địa Tiên Trấn Sơn", 45, 56, 2.1, 10.0, 10.0, "aoe", "mountain_press",
                "ENTITY_WITHER_SPAWN", "ENTITY_GENERIC_EXPLODE", "Trấn Sơn 2s",
                "Dời non trấn địa 10m: kéo quái, khống chế 2s (tối đa 1 lần/6s), giảm 30% sát thương nhận 5s. Báo trước 0.7s.",
                14, 60, false, false, 0.0, 0, 12);
        extra("TNTD_TranNguyen_DiaTienTranSon", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.3, 5.0, 0.0, 0.0, 0.0, 2.0, 6, 0.0, 0.0, 0.0, false, true);

        // ============ 25. THÁI BẠCH KIM TINH — SUPPORT ============
        add("Thái Bạch Kim Tinh", 1, "TNTD_ThaiBach_TienSuChieu", "Tiên Sứ Chiếu", 6, 12, 0.85, 10.0, 4.0, "aoe", "star_decree",
                "BLOCK_BELL_USE", "BLOCK_BELL_RESONATE", "Chiếu Lệnh",
                "Chiếu lệnh 10m gây 85% sát thương và khóa 0.7s.",
                0, 18, false, false, 0.0, 0, 5);
        extra("TNTD_ThaiBach_TienSuChieu", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.7, 0, 0.0, 0.0, 0.0, false, false);
        add("Thái Bạch Kim Tinh", 2, "TNTD_ThaiBach_LoDanTienQuang", "Lộ Dẫn Tiên Quang", 14, 20, 0.0, 0.0, 10.0, "buff", "guiding_light",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_NOTE_BLOCK_CHIME", "Dẫn Đường 4s",
                "Thắp tiên quang 10m: đồng đội +20% tốc, giảm 10% sát thương nhận, hồi 8% HP trong 4s.",
                0, 25, true, false, 0.0, 0, 8);
        extra("TNTD_ThaiBach_LoDanTienQuang", 1, 0, 0.0, 0.0, 0.08, 0.0, 0.1, 4.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.2, false, false);
        add("Thái Bạch Kim Tinh", 3, "TNTD_ThaiBach_NgocChiDieuHoa", "Ngọc Chỉ Điều Hòa", 18, 22, 0.0, 10.0, 6.0, "heal", "jade_harmony",
                "BLOCK_NOTE_BLOCK_CHIME", "ENTITY_PLAYER_LEVELUP", "+Hồi HP/Mana",
                "Ngọc chỉ điều hòa 10m: hồi 16% HP, hồi 18% Mana và thanh tẩy trạng thái xấu cho đồng đội.",
                0, 25, true, false, 0.0, 0, 6);
        extra("TNTD_ThaiBach_NgocChiDieuHoa", 1, 0, 0.0, 0.0, 0.16, 0.0, 0.0, 0.0, 0.18, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Thái Bạch Kim Tinh", 4, "TNTD_ThaiBach_ThienDinhChieuLenh", "Thiên Đình Chiếu Lệnh", 42, 54, 1.6, 12.0, 12.0, "buff", "celestial_edict",
                "BLOCK_BEACON_POWER_SELECT", "ENTITY_LIGHTNING_BOLT_IMPACT", "Thiên Lệnh 6s",
                "Thiên đình chiếu lệnh 12m: hồi 20% HP, khiên 15%, giảm 15% sát thương nhận, +15% tốc trong 6s. Báo trước 0.8s.",
                16, 60, true, false, 0.0, 0, 10);
        extra("TNTD_ThaiBach_ThienDinhChieuLenh", 1, 0, 0.0, 0.0, 0.2, 0.15, 0.15, 6.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.15, false, false);

        // ============ 26. NGỌC HOÀNG ĐẠI ĐẾ — SUPPORT ============
        add("Ngọc Hoàng Đại Đế", 1, "TNTD_NgocHoang_ThienUyChuong", "Thiên Uy Chưởng", 6, 14, 0.9, 10.0, 4.0, "aoe", "sovereign_palm",
                "ENTITY_PLAYER_ATTACK_SWEEP", "BLOCK_ANVIL_LAND", "Thiên Uy",
                "Chưởng thiên uy 10m gây 90% sát thương trong bán kính 4m.",
                0, 18, false, false, 0.0, 0, 5);
        add("Ngọc Hoàng Đại Đế", 2, "TNTD_NgocHoang_ThienDinhPhapLenh", "Thiên Đình Pháp Lệnh", 16, 24, 0.7, 12.0, 8.0, "cc", "heavenly_decree",
                "BLOCK_BELL_USE", "ENTITY_LIGHTNING_BOLT_IMPACT", "Pháp Lệnh 1.4s",
                "Ban pháp lệnh 12m: khóa kẻ địch 1.4s (tối đa 1 lần/5s).",
                0, 28, false, false, 0.0, 0, 8);
        extra("TNTD_NgocHoang_ThienDinhPhapLenh", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.4, 5, 0.0, 0.0, 0.0, false, false);
        add("Ngọc Hoàng Đại Đế", 3, "TNTD_NgocHoang_VanTienTrieuBai", "Vạn Tiên Triều Bái", 20, 26, 0.0, 0.0, 10.0, "buff", "jade_throne",
                "ITEM_ARMOR_EQUIP_GOLD", "BLOCK_BEACON_ACTIVATE", "Long Uy 5s",
                "Long uy Thiên Đình 10m: khiên 22% HP, giảm 20% sát thương nhận trong 5s.",
                0, 25, false, false, 0.0, 0, 8);
        extra("TNTD_NgocHoang_VanTienTrieuBai", 1, 0, 0.0, 0.0, 0.0, 0.22, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Ngọc Hoàng Đại Đế", 4, "TNTD_NgocHoang_ThienDeGiangLam", "Thiên Đế Giáng Lâm", 46, 64, 2.0, 14.0, 14.0, "aoe", "emperor_avatar",
                "BLOCK_BEACON_POWER_SELECT", "ENTITY_LIGHTNING_BOLT_THUNDER", "Thiên Đế 6s",
                "Thiên Đế giáng lâm 14m: hồi 20% HP, khiên 18%, giảm 20% sát thương nhận 6s; địch bị khống chế 1.8s (tối đa 1 lần/6s). Báo trước 0.9s.",
                18, 80, true, false, 0.0, 0, 12);
        extra("TNTD_NgocHoang_ThienDeGiangLam", 1, 0, 0.0, 0.0, 0.2, 0.18, 0.2, 6.0, 0.0, 0.0, 0.0, 1.8, 6, 0.0, 0.0, 0.0, false, false);

        // ============ 27. THÁC THÁP LÝ THIÊN VƯƠNG — TANK ============
        add("Thác Tháp Lý Thiên Vương", 1, "TNTD_LyThienVuong_ThapTran", "Tháp Trấn", 5, 10, 0.8, 5.0, 4.0, "aoe", "pagoda_slam",
                "BLOCK_ANVIL_LAND", "ENTITY_GENERIC_EXPLODE", "Tháp Trấn 0.7s",
                "Giáng tháp 5m gây 80% sát thương và choáng 0.7s.",
                0, 12, false, false, 0.0, 0, 5);
        extra("TNTD_LyThienVuong_ThapTran", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.7, 0, 0.0, 0.0, 0.0, false, false);
        add("Thác Tháp Lý Thiên Vương", 2, "TNTD_LyThienVuong_KimLungHoSThan", "Kim Lung Hộ Thân", 16, 22, 0.0, 0.0, 8.0, "buff", "golden_pagoda",
                "ITEM_ARMOR_EQUIP_GOLD", "BLOCK_BEACON_ACTIVATE", "Kim Lung 5s",
                "Kim Lung Tháp hộ thân: khiên 25% HP, giảm 20% sát thương nhận trong 5s.",
                0, 25, false, false, 0.0, 0, 6);
        extra("TNTD_LyThienVuong_KimLungHoSThan", 1, 0, 0.0, 0.0, 0.0, 0.25, 0.2, 5.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Thác Tháp Lý Thiên Vương", 3, "TNTD_LyThienVuong_ThatBaoTranYeu", "Thất Bảo Trấn Yêu", 16, 24, 1.0, 10.0, 5.0, "cc", "seven_treasure",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_ANVIL_LAND", "Trấn Yêu 1.8s",
                "Bảy bảo vật tỏa sáng 10m: hút quái vào tâm và giam giữ 1.8s (tối đa 1 lần/5s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_LyThienVuong_ThatBaoTranYeu", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.8, 5, 0.0, 0.0, 0.0, false, true);
        add("Thác Tháp Lý Thiên Vương", 4, "TNTD_LyThienVuong_ThienVuongHangMa", "Thiên Vương Hàng Ma", 44, 56, 2.0, 10.0, 10.0, "aoe", "heavenly_king",
                "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_GENERIC_EXPLODE", "Thiên Vương 5s",
                "Hiện thân Thiên Vương: kéo quái 4s, choáng 1.5s (tối đa 1 lần/5s), giảm 30% sát thương nhận 5s. Báo trước 0.7s.",
                14, 60, false, false, 0.0, 0, 10);
        extra("TNTD_LyThienVuong_ThienVuongHangMa", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.3, 5.0, 0.0, 0.0, 0.0, 1.5, 5, 4.0, 0.0, 0.0, false, false);

        // ============ 28. DIÊM LA VƯƠNG — MAGE ============
        add("Diêm La Vương", 1, "TNTD_DiemLa_DiemHoaChuong", "Diêm Hỏa Chưởng", 5, 12, 1.1, 12.0, 3.0, "aoe", "hell_flame_palm",
                "ITEM_FIRECHARGE_USE", "ENTITY_BLAZE_BURN", "Thiêu 1.5%/s",
                "Chưởng u minh hỏa 12m gây 110% sát thương và thiêu 1.5%/s trong 3s.",
                0, 18, false, false, 1.5, 3, 4);
        add("Diêm La Vương", 2, "TNTD_DiemLa_SoSinhTu", "Sổ Sinh Tử", 14, 24, 1.3, 10.0, 3.0, "dot", "death_ledger",
                "ENTITY_WITHER_AMBIENT", "ENTITY_WITHER_SHOOT", "Ghi Tội 3%/s",
                "Ghi tội vào Sổ Sinh Tử 10m: đốt 3% HP mỗi giây trong 5s.",
                0, 30, false, false, 3.0, 5, 2);
        add("Diêm La Vương", 3, "TNTD_DiemLa_HonXich", "Hồn Xích", 16, 24, 1.0, 10.0, 5.0, "cc", "soul_net",
                "ENTITY_WITHER_AMBIENT", "BLOCK_CHAIN_BREAK", "Trói Hồn 1.6s",
                "Phóng xích hồn 10m kéo kẻ địch vào tâm và trói 1.6s (tối đa 1 lần/5s).",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_DiemLa_HonXich", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.6, 5, 0.0, 0.0, 0.0, false, true);
        add("Diêm La Vương", 4, "TNTD_DiemLa_UminhThamPhan", "U Minh Thẩm Phán", 46, 60, 2.5, 12.0, 12.0, "aoe", "underworld_trial",
                "ENTITY_WITHER_SPAWN", "ENTITY_GENERIC_EXPLODE", "Thẩm Phán",
                "Mở phiên tòa U Minh 12m: 4 đợt phán xét, thiêu 3.5%/s trong 5s, khống chế 1.6s (tối đa 1 lần/6s). Báo trước 0.9s.",
                18, 80, false, false, 3.5, 5, 10);
        extra("TNTD_DiemLa_UminhThamPhan", 4, 8, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.6, 6, 0.0, 0.0, 0.0, false, false);

        // ============ 29. ĐỊA TẠNG VƯƠNG BỒ TÁT — SUPPORT ============
        add("Địa Tạng Vương Bồ Tát", 1, "TNTD_DiaTang_MinhChauChieuDuong", "Minh Châu Chiếu Đường", 6, 14, 0.9, 12.0, 5.0, "aoe", "lantern_glow",
                "BLOCK_LANTERN_PLACE", "BLOCK_NOTE_BLOCK_CHIME", "Chiếu Đường",
                "Minh châu tỏa sáng 12m gây 90% sát thương cho địch, hồi 6% HP và thanh tẩy trạng thái xấu cho đồng đội.",
                0, 22, true, false, 0.0, 0, 6);
        extra("TNTD_DiaTang_MinhChauChieuDuong", 1, 0, 0.0, 0.0, 0.06, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, true, false);
        add("Địa Tạng Vương Bồ Tát", 2, "TNTD_DiaTang_DiaNgucBatKhong", "Địa Ngục Bất Không", 16, 24, 0.0, 0.0, 10.0, "buff", "vow_shield",
                "BLOCK_BEACON_ACTIVATE", "BLOCK_BELL_RESONATE", "Đại Nguyện 6s",
                "Đại nguyện hộ thân 10m: khiên 24% HP, giảm 22% sát thương nhận trong 6s.",
                0, 30, false, false, 0.0, 0, 8);
        extra("TNTD_DiaTang_DiaNgucBatKhong", 1, 0, 0.0, 0.0, 0.0, 0.24, 0.22, 6.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, false);
        add("Địa Tạng Vương Bồ Tát", 3, "TNTD_DiaTang_DoHonLien", "Độ Hồn Liên", 16, 24, 0.9, 12.0, 6.0, "cc", "salvation_chain",
                "ENTITY_WITHER_AMBIENT", "BLOCK_BELL_RESONATE", "Siêu Độ 1.6s",
                "Xích sen siêu độ 12m: khóa kẻ địch 1.6s (tối đa 1 lần/5s) và hồi 10% HP cho đồng đội.",
                0, 30, false, false, 0.0, 0, 6);
        extra("TNTD_DiaTang_DoHonLien", 1, 0, 0.0, 0.0, 0.1, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.6, 5, 0.0, 0.0, 0.0, false, false);
        add("Địa Tạng Vương Bồ Tát", 4, "TNTD_DiaTang_DiaTangDoThe", "Địa Tạng Độ Thế", 46, 60, 1.8, 14.0, 14.0, "heal", "ksitigarbha_vow",
                "BLOCK_BEACON_POWER_SELECT", "ENTITY_LIGHTNING_BOLT_THUNDER", "Độ Thế 6s",
                "Địa Tạng độ thế 14m: hồi 30% HP, khiên 20%, giảm 20% sát thương nhận 6s, thanh tẩy; địch bị khống chế 1.8s (tối đa 1 lần/6s). Báo trước 0.9s.",
                18, 80, true, false, 0.0, 0, 10);
        extra("TNTD_DiaTang_DiaTangDoThe", 1, 0, 0.0, 0.0, 0.3, 0.2, 0.2, 6.0, 0.0, 0.0, 0.0, 1.8, 6, 0.0, 0.0, 0.0, true, false);

        // ============ 30. HẠO THIÊN KHUYỂN — DPS ============
        add("Hạo Thiên Khuyển", 1, "TNTD_HaoThien_CanhGiacThienNha", "Cảnh Giác Thiên Nha", 5, 10, 1.05, 5.0, 2.0, "single", "hound_bite",
                "ENTITY_WOLF_GROWL", "ENTITY_WOLF_ATTACK", "Cắn Xé",
                "Lao tới cắn xé mục tiêu trong 5m bằng nanh thần, gây sát thương trực diện và đẩy lùi nhẹ.",
                0, 10, false, false, 0.0, 0, 1);
        add("Hạo Thiên Khuyển", 2, "TNTD_HaoThien_KhaiThienTruyAn", "Khai Thiên Truy Ấn", 12, 16, 0.8, 12.0, 3.0, "single", "hound_pounce",
                "ENTITY_WOLF_HOWL", "ENTITY_WOLF_ATTACK", "Truy Kích 3s",
                "Phóng tới đánh dấu mục tiêu trong 12m, gây 80% sát thương, khống chế 0.8s và tăng 15% tốc độ bản thân 3s.",
                0, 14, false, true, 0.0, 0, 2);
        extra("TNTD_HaoThien_KhaiThienTruyAn", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 3.0, 0.0, 0.0, 0.0, 0.8, 0, 0.0, 0.0, 0.15, false, false);
        add("Hạo Thiên Khuyển", 3, "TNTD_HaoThien_ThienKhuyenPhongBao", "Thiên Khuyển Phong Bạo", 15, 22, 1.35, 10.0, 4.0, "aoe", "hound_whirlwind",
                "ENTITY_WOLF_GROWL", "ENTITY_GENERIC_EXPLODE", "Cuồng Phong",
                "Xoáy nanh thần như vòi rồng 10m, cắn xé mọi kẻ địch trong bán kính 4m.",
                0, 18, false, false, 0.0, 0, 5);
        extra("TNTD_HaoThien_ThienKhuyenPhongBao", 1, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0, 0.0, false, true);
        add("Hạo Thiên Khuyển", 4, "TNTD_HaoThien_HaoThienThienKhuyen", "Hạo Thiên Thần Khuyển", 44, 54, 2.2, 14.0, 9.0, "aoe", "celestial_hound",
                "ENTITY_WOLF_HOWL", "ENTITY_LIGHTNING_BOLT_THUNDER", "Thần Khuyển Giáng Thế",
                "Hóa thân cự khuyển 9m cắn xé liên hoàn 3 đợt, khống chế 1.2s (tối đa 1 lần/6s). Báo trước 0.8s.",
                16, 60, false, false, 0.0, 0, 10);
        extra("TNTD_HaoThien_HaoThienThienKhuyen", 3, 4, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.2, 6, 0.0, 0.0, 0.0, false, false);

    }

    /** Tra theo ID chiêu (null nếu không có). */
    public static Spec byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /** Tra theo tướng + slot 1..4 (null nếu không có). */
    public static Spec byHeroSlot(String hero, int slotOneBased) {
        if (hero == null) return null;
        String h = hero;
        if (h.equals("Hằng Ma")) h = "Hàng Ma";
        if (h.equals("Lục Nhĩ")) h = "Lục Nhĩ Mĩ Hầu";
        Spec[] arr = BY_HERO.get(h);
        int idx = slotIndex(slotOneBased);
        return arr == null ? null : arr[idx];
    }

    public static Spec[] ofHero(String hero) {
        if (hero == null) return null;
        String h = hero;
        if (h.equals("Hằng Ma")) h = "Hàng Ma";
        if (h.equals("Lục Nhĩ")) h = "Lục Nhĩ Mĩ Hầu";
        return BY_HERO.get(h);
    }

    public static int totalSpecs() { return BY_ID.size(); }

    public static java.util.Collection<Spec> all() { return BY_ID.values(); }

    /** Chỉ số slot an toàn 0..3. */
    public static int slotIndex(int oneBased) {
        return Math.max(0, Math.min(3, oneBased - 1));
    }

    /** Chuỗi combo 3 nhịp: slot 1 RRR, 2 RLR, 3 RLL, 4 RRL. */
    public static String comboOf(int slotOneBased) {
        switch (slotIndex(slotOneBased)) {
            case 0: return "RRR";
            case 1: return "RLR";
            case 2: return "RLL";
            default: return "RRL";
        }
    }

    /** Chuỗi combo dạng mũi tên tiếng Việt rõ ràng (không dùng R/L/P/T). */
    public static String comboArrowsOf(int slotOneBased) {
        String c = comboOf(slotOneBased);
        return clickWord(c.charAt(0)) + " → " + clickWord(c.charAt(1)) + " → " + clickWord(c.charAt(2));
    }

    /** Chuỗi combo dạng từ cho tooltip tiếng Việt: Chuột Phải → Chuột Trái → Chuột Trái. */
    public static String comboWordsOf(int slotOneBased) {
        return comboArrowsOf(slotOneBased);
    }

    /** Chuỗi combo hiển thị trên lore vũ khí (tiếng Việt rõ ràng, không dùng P/T). */
    public static String comboShortOf(int slotOneBased) {
        return comboArrowsOf(slotOneBased);
    }

    public static String clickWord(char key) {
        return key == 'R' ? "Chuột Phải" : "Chuột Trái";
    }

    /** @deprecated không dùng ký hiệu P/T trong UI; dùng {@link #clickWord(char)}. */
    @Deprecated public static String pOrT(char key) { return clickWord(key); }

    /** Mana tối đa theo bậc tu vi: 80 + 8 mỗi bậc trên 1. */
    public static double maxManaFor(int rank) {
        return MAX_MANA_BASE + Math.max(0, rank - 1) * MAX_MANA_PER_RANK;
    }

    /** Tốc độ hồi Mana mỗi giây theo bậc: 4.0 + 0.5 mỗi bậc trên 1. */
    public static double manaRegenPerSec(int rank) {
        return MANA_REGEN_PER_SEC + Math.max(0, rank - 1) * MANA_REGEN_PER_RANK;
    }

    /** Hồi Mana sau dt giây (kẹp trong [0, max]); dt âm hoặc NaN coi như 0. */
    public static double regenMana(double current, double max, double dtSec, double regenPerSec) {
        if (!Double.isFinite(current) || current < 0) current = 0;
        if (!Double.isFinite(max) || max < 0) max = 0;
        double regen = Double.isFinite(dtSec) && dtSec > 0 && Double.isFinite(regenPerSec) && regenPerSec > 0
                ? dtSec * regenPerSec : 0;
        return Math.max(0, Math.min(max, current + regen));
    }

    /** Trừ Mana nếu đủ; trả về mảng {ok(1/0), manaSau}. Không bao giờ âm. */
    public static double[] spendMana(double current, double max, int cost) {
        double c = Double.isFinite(current) ? Math.max(0, Math.min(max, current)) : 0;
        if (cost <= 0) return new double[]{1, c};
        if (c + 1e-9 < cost) return new double[]{0, c};
        return new double[]{1, Math.max(0, c - cost)};
    }

    /** Cộng Mana khi đánh thường trúng quái (không vượt trần). */
    public static double manaOnMeleeHit(double current, double max) {
        double c = Double.isFinite(current) ? Math.max(0, Math.min(max, current)) : 0;
        return Math.min(max, c + MANA_ON_MELEE_HIT);
    }

    /** Định dạng thông báo thiếu Mana theo 21_ §1.1. */
    public static String manaShortMessage(int need, double current) {
        return "✖ Thiếu Mana (cần " + need + ", hiện " + (int) Math.floor(Math.max(0, current))
                + ") — Hồi: /skills hoặc đánh thường";
    }

    /** Định dạng thông báo đang hồi chiêu theo 21_ §1.1. */
    public static String cooldownMessage(String label, long leftMs) {
        return String.format(Locale.ROOT, "✖ %s đang hồi %.1fs", label == null ? "Chiêu" : label,
                Math.max(0, leftMs) / 1000.0);
    }

    /** Dòng HUD chuẩn tiếng Việt: không dùng R/L/P/T, kèm thanh đếm ngược 1.5s dạng ▰▰▱. */
    public static String hudIdleLine(String hero, String seq, long leftMs, double hp, double maxHp,
                                     double mana, double maxMana) {
        String h = hero == null || hero.isBlank() ? "Chưa chọn tướng" : hero;
        String a = charAtOr(seq, 0, "?");
        String b = charAtOr(seq, 1, "?");
        String c = charAtOr(seq, 2, "?");
        int bars = (seq == null || seq.isEmpty()) ? 0
                : (int) Math.max(1, Math.min(3, Math.ceil((Math.max(0, leftMs) / (double) COMBO_WINDOW_MS) * 3.0)));
        String timerBar = "§e" + "▰".repeat(bars) + "§8" + "▱".repeat(3 - bars);
        return String.format(Locale.ROOT, "§d❖ §f%s §8| §7Combo: §b%s §8→ §b%s §8→ §b%s %s §8(§e%.1fs§8) | §c❤ %d/%d §b✦ %d/%d",
                h, a, b, c, timerBar, Math.max(0, leftMs) / 1000.0,
                (int) Math.round(Math.max(0, hp)), (int) Math.round(Math.max(0, maxHp)),
                (int) Math.floor(Math.max(0, mana)), (int) Math.round(Math.max(0, maxMana)));
    }

    /** Dòng HUD khi kích hoạt thành công (tiếng Việt rõ ràng). */
    public static String hudCastLine(String label, int slot, int manaCost) {
        return "§6✦ §eKÍCH HOẠT: §f" + (label == null ? "Chiêu" : label)
                + " §8(§b" + comboArrowsOf(slot) + "§8) §8| §bMana: " + manaCost;
    }

    private static String charAtOr(String seq, int idx, String def) {
        if (seq == null || seq.length() <= idx) return def;
        char ch = seq.charAt(idx);
        return ch == 'R' ? "Chuột Phải" : ch == 'L' ? "Chuột Trái" : def;
    }

    /** Lời khuyên hiển thị sau khi đủ 3 phím (rỗng nếu ngoài phạm vi). */
    public static String shapeOf(String skillId) {
        Spec s = byId(skillId);
        return s == null ? "slash" : s.shape;
    }

    /** Kiểm tra 1 bước nhịp combo (thuần): trả [seq mới, slot(0..4), cònTrongCửaSổ]. */
    public static Object[] applyKey(String currentSeq, long lastAt, long now, char key, boolean rightDebounce,
                                    long lastRightAt, boolean leftDebounce, long lastLeftAt) {
        long debounceAt = key == 'R' ? lastRightAt : lastLeftAt;
        if (debounceAt > 0 && now - debounceAt < COMBO_DEBOUNCE_MS) {
            return new Object[]{currentSeq, 0, true};
        }
        boolean inWindow = lastAt > 0L && now - lastAt <= COMBO_WINDOW_MS;
        String seq = inWindow && currentSeq != null ? currentSeq : "";
        if (seq.length() >= 3) seq = seq.substring(seq.length() - 2);
        seq = seq + key;
        int slot = slotForSeq(seq);
        return new Object[]{seq, slot, true};
    }

    /** Mã chiêu 1..4 từ 3 nhịp cuối của chuỗi; 0 nếu chưa đủ. */
    public static int slotForSeq(String seq) {
        if (seq == null || seq.length() < 3) return 0;
        String s = seq.substring(seq.length() - 3);
        switch (s) {
            case "RRR": return 1;
            case "RLR": return 2;
            case "RLL": return 3;
            case "RRL": return 4;
            default: return 0;
        }
    }
}
