package vn.aphongvn.phong.core;

import com.google.gson.Gson;
import vn.aphongvn.phong.api.EasternPalette;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NicknameService — lưu biệt danh tự do (Admin/Thần Cảnh) VÀ 12 Biệt Hiệu Tây Du ([BIỆT HIỆU])
 * gắn sau tên người chơi trong chat/TAB/hồ sơ (SQLite WAL qua PhongCore).
 */
public final class NicknameService {

    public static final class ColorPreset {
        public final String key;
        public final String label;
        public final String legacy;
        public final String hex;
        ColorPreset(String key, String label, String legacy, String hex) {
            this.key = key; this.label = label; this.legacy = legacy; this.hex = hex;
        }
    }

    /** P45: 12 Biệt Hiệu Tây Du kiểu dáng đẹp, đặt SAU tên người chơi (không sao chép nguyên văn mẫu ngoài). */
    public static final class TitleTag {
        public final String id;
        public final String label;
        public final String styled;
        public final String hexStart;
        public final String hexEnd;
        public final long price;
        TitleTag(String id, String label, String styled, String hexStart, String hexEnd, long price) {
            this.id = id;
            this.label = label;
            this.styled = styled;
            this.hexStart = hexStart;
            this.hexEnd = hexEnd;
            this.price = price;
        }
        public String colored() {
            return TextStyle.gradientHex(styled, hexStart, hexEnd, false);
        }
    }

    private static final List<TitleTag> TAGS = List.of(
            new TitleTag("DAI_THANH", "Đại Thánh", "꧁༒✦Đạɪ Tʜáɴʜ✦༒꧂", "#FACC15", "#F97316", 1200),
            new TitleTag("NGO_KHONG", "Ngộ Không", "『⚔Nɢộ Kʜôɴɢ⚔』", "#FB923C", "#EF4444", 1000),
            new TitleTag("LINH_TIEN", "Linh Tiên", "ミ★✧Lɪɴʜ Tɪêɴ✧★彡", "#38BDF8", "#A7F3D0", 800),
            new TitleTag("BACH_LONG", "Bạch Long", "✿❖Bạᴄʜ Lᴏɴɢ❖✿", "#E0F2FE", "#38BDF8", 900),
            new TitleTag("THIEN_TON", "Thiên Tôn", "【♛Tʜɪêɴ Tôɴ♛】", "#C084FC", "#F472B6", 1500),
            new TitleTag("NGOC_DE", "Ngọc Đế", "꧁✧♛Nɢọᴄ Đế♛✧꧂", "#FDE047", "#FEF08A", 2000),
            new TitleTag("HAC_DE", "Hắc Đế", "『☠Hắᴄ Đế☠』", "#94A3B8", "#EF4444", 1200),
            new TitleTag("PHAT_QUANG", "Phật Quang", "ミ❖✦Pʜậᴛ Qᴜᴀɴɢ✦❖彡", "#FACC15", "#FDE68A", 1800),
            new TitleTag("LIEN_HOA", "Liên Hoa", "✿❀Lɪêɴ Hᴏᴀ❀✿", "#F472B6", "#FBCFE8", 900),
            new TitleTag("TAM_MUOI", "Tam Muội", "【♨Tᴀᴍ Mᴜộɪ♨】", "#EF4444", "#FACC15", 1100),
            new TitleTag("LOI_CHU", "Lôi Chủ", "꧁⚡★Lôɪ Cʜủ★⚡꧂", "#60A5FA", "#E0E7FF", 1300),
            new TitleTag("U_MINH", "U Minh", "『☽U Mɪɴʜ☾』", "#A855F7", "#4C1D95", 1400),
            new TitleTag("TAY_DU", "Tây Du", "꧁✦Tâʏ Dᴜ✦꧂", "#FACC15", "#38BDF8", 1600),
            new TitleTag("SANG_THE", "Sáng Thế", "彡❖Sáɴɢ Tʜế❖彡", "#FFD700", "#FFFFFF", 3000)
    );

    private static final Map<String, ColorPreset> COLORS = new LinkedHashMap<>();
    static {
        COLORS.put("TRANG", new ColorPreset("TRANG", "Trắng ngà", "§f", "#EAE4D6"));
        COLORS.put("XANH_LA", new ColorPreset("XANH_LA", "Xanh ngọc", "§a", EasternPalette.UNCOMMON_HEX));
        COLORS.put("XANH_DUONG", new ColorPreset("XANH_DUONG", "Xanh thiên", "§b", EasternPalette.RARE_HEX));
        COLORS.put("TIM", new ColorPreset("TIM", "Tím tiên", "§d", EasternPalette.EPIC_HEX));
        COLORS.put("VANG", new ColorPreset("VANG", "Vàng đồng", "§6", EasternPalette.LEGENDARY_HEX));
        COLORS.put("HONG", new ColorPreset("HONG", "Hồng sen", "§d", EasternPalette.MYTHIC_HEX));
        COLORS.put("DO", new ColorPreset("DO", "Đỏ chu sa", "§c", EasternPalette.WARNING_HEX));
    }

    private static final Gson GSON = new Gson();
    private final PhongCore plugin;
    private final Map<UUID, String> cacheName = new ConcurrentHashMap<>();
    private final Map<UUID, String> cacheColor = new ConcurrentHashMap<>();
    private final Map<UUID, String> cacheTag = new ConcurrentHashMap<>();
    private final Map<UUID, List<String>> cacheOwnedTags = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> loaded = new ConcurrentHashMap<>();

    public NicknameService(PhongCore plugin) {
        this.plugin = plugin;
    }

    public static List<TitleTag> allTags() { return TAGS; }

    public static TitleTag tagById(String id) {
        if (id == null || id.isBlank()) return null;
        for (TitleTag t : TAGS) {
            if (t.id.equalsIgnoreCase(id.trim())) return t;
        }
        return null;
    }

    public static Map<String, ColorPreset> colors() { return COLORS; }

    public static ColorPreset colorOf(String key) {
        if (key == null) return COLORS.get("TRANG");
        return COLORS.getOrDefault(key.trim().toUpperCase(Locale.ROOT), COLORS.get("TRANG"));
    }

    public static boolean isValidColor(String key) {
        return key != null && COLORS.containsKey(key.trim().toUpperCase(Locale.ROOT));
    }

    private void ensureLoaded(UUID id) {
        if (id == null) return;
        loaded.computeIfAbsent(id, k -> {
            try {
                String json = plugin.database() == null ? null : plugin.database().get(k, "nickname");
                if (json != null && !json.isEmpty()) {
                    Saved s = GSON.fromJson(json, Saved.class);
                    if (s != null) {
                        if (s.name != null && !s.name.isEmpty()) cacheName.put(k, s.name);
                        if (s.color != null && isValidColor(s.color)) cacheColor.put(k, s.color.toUpperCase(Locale.ROOT));
                        if (s.activeTag != null && tagById(s.activeTag) != null) cacheTag.put(k, s.activeTag.toUpperCase(Locale.ROOT));
                        if (s.ownedTags != null && !s.ownedTags.isEmpty()) {
                            List<String> clean = new ArrayList<>();
                            for (String t : s.ownedTags) {
                                TitleTag td = tagById(t);
                                if (td != null && !clean.contains(td.id)) clean.add(td.id);
                            }
                            cacheOwnedTags.put(k, clean);
                        }
                    }
                }
            } catch (Throwable ignored) { }
            return Boolean.TRUE;
        });
    }

    public List<String> ownedTags(UUID id) {
        if (id == null) return Collections.emptyList();
        ensureLoaded(id);
        return cacheOwnedTags.getOrDefault(id, Collections.emptyList());
    }

    public boolean ownsTag(UUID id, String tagId) {
        TitleTag t = tagById(tagId);
        if (t == null) return false;
        return ownedTags(id).contains(t.id);
    }

    public String activeTagId(UUID id) {
        if (id == null) return "";
        ensureLoaded(id);
        return cacheTag.getOrDefault(id, "");
    }

    /** Hậu tố biệt hiệu đặt SAU tên người chơi (rỗng nếu chưa chọn). */
    /** P48: biệt hiệu sở hữu gần nhất (để bật lại nhanh khi đang tắt). */
    public String lastOwnedTag(UUID id) {
        java.util.List<String> owned = ownedTags(id);
        return owned.isEmpty() ? "" : owned.get(owned.size() - 1);
    }

    public String activeTagSuffix(UUID id) {
        TitleTag t = tagById(activeTagId(id));
        return t == null ? "" : " " + t.colored();
    }

    public boolean grantTag(UUID id, String tagId) {
        TitleTag t = tagById(tagId);
        if (id == null || t == null) return false;
        ensureLoaded(id);
        List<String> owned = new ArrayList<>(cacheOwnedTags.getOrDefault(id, Collections.emptyList()));
        if (!owned.contains(t.id)) owned.add(t.id);
        cacheOwnedTags.put(id, owned);
        cacheTag.put(id, t.id);
        save(id);
        return true;
    }

    /** P47: Mua vĩnh viễn 1 biệt hiệu — nếu đã sở hữu trả về false (không mua lại). */
    public boolean purchaseTag(UUID id, String tagId) {
        if (ownsTag(id, tagId)) return false;
        return grantTag(id, tagId);
    }

    public boolean equipTag(UUID id, String tagId) {
        if (id == null) return false;
        ensureLoaded(id);
        if (tagId == null || tagId.isBlank()) {
            cacheTag.remove(id);
            save(id);
            return true;
        }
        TitleTag t = tagById(tagId);
        if (t == null || !ownsTag(id, t.id)) return false;
        cacheTag.put(id, t.id);
        save(id);
        return true;
    }

    /** Tên biệt danh gốc (chưa ghép màu); null nếu chưa đặt. */
    public String plainOf(UUID id) {
        if (id == null) return null;
        ensureLoaded(id);
        return cacheName.get(id);
    }

    public String plainOrDefault(UUID id, String fallback) {
        String n = plainOf(id);
        return n == null || n.isBlank() ? fallback : n;
    }

    /** Chuỗi hiển thị có mã màu legacy đã kiểm soát (chỉ preset Đông Phương). */
    public String displayOf(UUID id, String fallback) {
        String name = plainOrDefault(id, fallback);
        String ck = colorKeyOf(id);
        return colorOf(ck).legacy + name;
    }

    public String colorKeyOf(UUID id) {
        if (id == null) return "TRANG";
        ensureLoaded(id);
        return cacheColor.getOrDefault(id, "TRANG");
    }

    public boolean set(UUID id, String cleanName, String colorKey) {
        if (id == null || cleanName == null || cleanName.isEmpty()) return false;
        String ck = isValidColor(colorKey) ? colorKey.toUpperCase(Locale.ROOT) : colorKeyOf(id);
        cacheName.put(id, cleanName);
        cacheColor.put(id, ck);
        loaded.put(id, Boolean.TRUE);
        save(id);
        return true;
    }

    public boolean setColor(UUID id, String colorKey) {
        if (id == null || !isValidColor(colorKey)) return false;
        String ck = colorKey.toUpperCase(Locale.ROOT);
        ensureLoaded(id);
        cacheColor.put(id, ck);
        save(id);
        return true;
    }

    public boolean clear(UUID id) {
        if (id == null) return false;
        ensureLoaded(id);
        cacheName.remove(id);
        cacheColor.remove(id);
        loaded.put(id, Boolean.TRUE);
        save(id);
        return true;
    }

    private void save(UUID id) {
        Saved s = new Saved();
        s.name = cacheName.get(id);
        s.color = cacheColor.getOrDefault(id, "TRANG");
        s.activeTag = cacheTag.get(id);
        s.ownedTags = new ArrayList<>(cacheOwnedTags.getOrDefault(id, Collections.emptyList()));
        s.updatedAt = System.currentTimeMillis();
        try { if (plugin.database() != null) plugin.database().put(id, "nickname", GSON.toJson(s)); }
        catch (Throwable ignored) { }
    }

    private static final class Saved {
        String name;
        String color;
        String activeTag;
        List<String> ownedTags;
        long updatedAt;
    }
}
