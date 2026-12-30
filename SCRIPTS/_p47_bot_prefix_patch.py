# -*- coding: utf-8 -*-
from pathlib import Path
root = Path(r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE")

# Unify prefix
old_variants = ['\u00a7b[TNTD] \u00a77', '\u00a7b[TNTD] \u00a7f']
new_pref = '\u00a7a[\u00a7bTNTD\u00a7a] \u00a7f'
for f in [
    "PROJECTS/PhongSkills/src/main/java/vn/tntd/skills/PhongSkillsPlugin.java",
    "PROJECTS/PhongRpg/src/main/java/vn/tntd/rpg/PhongRpgPlugin.java",
    "PROJECTS/PhongWorld/src/main/java/vn/tntd/world/PhongWorldPlugin.java",
    "PROJECTS/PhongNpc/src/main/java/vn/tntd/npc/PhongNpcPlugin.java",
    "PROJECTS/PhongBoss/src/main/java/vn/tntd/boss/PhongBossPlugin.java",
    "PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotPlugin.java",
    "PROJECTS/PhongCraft/src/main/java/vn/tntd/craft/PhongCraftPlugin.java",
    "PROJECTS/PhongEconomy/src/main/java/vn/tntd/economy/PhongEconomyPlugin.java",
]:
    pp = root / f
    if not pp.exists():
        print("missing", f); continue
    tt = pp.read_text(encoding="utf-8", errors="ignore")
    n = 0
    for old in old_variants:
        n += tt.count(old)
        tt = tt.replace(old, new_pref)
    if n:
        pp.write_text(tt, encoding="utf-8")
        print("prefix updated", f, n)

# PhongBot config: clean FAQ + system prompt + one bot helper
p = root / "STAGING/P38_SMOKE_TEST/plugins/PhongBot/config.yml"
txt = p.read_text(encoding="utf-8", errors="ignore")
# Replace system-prompt block lines via regex
import re
new_prompt = r'''  system-prompt: >
    Bạn là trợ lý duy nhất (BotHelper) của máy chủ Minecraft Thiếu Niên Tây Du (Paper 1.21.11).
    Chỉ trả lời câu hỏi liên quan trực tiếp đến máy chủ TNTD (30 tướng Tây Du, 4 kỹ năng dùng phím 1-4,
    vũ khí Thương Thiên Chiến Kỳ, 15 cảnh giới Phàm Nhân đến Sáng Thế, /fly từ Thần Du bậc 6,
    /heal từ Nhập Thánh bậc 8, /feed từ Thánh Vương bậc 9, /repair từ Đế Tôn bậc 12, /buff từ Khai Thiên bậc 13,
    /kho, /thebai 20 thẻ bài, /toc 7 tộc mua bằng vật phẩm Tộc Lệnh, /nickname 14 biệt hiệu vĩnh viễn,
    /chetao, /enhance, /ce, /enchants, /ah, /shop, /nhiemvu, /warps 5 cõi, /rtp, /boss, /events, /giatoc, /top).
    Trả lời thật ngắn gọn (2-4 câu hoặc tối đa 4 dòng), có màu dễ đọc bằng mã legacy § (ví dụ §6 tên lệnh, §a thông số),
    chia đoạn bằng xuống dòng, KHÔNG dùng markdown (** * __ # ```), KHÔNG tự thêm đường kẻ ngang hay dấu gạch trang trí.
    Không bao giờ tiết lộ IP, mật khẩu, API key hoặc dữ liệu AuthMe.'''
txt = re.sub(r"  system-prompt: >.*?(?=\n\ndiscord:)", new_prompt, txt, flags=re.S)

new_faq = r'''faq:
  - keys: ["xin chao", "chao", "hello", "hi", "alo"]
    answer: "§aXin chào! §fMình là trợ lý của §6Thiếu Niên Tây Du§f.\n§e/tntd §7mở Đại Sảnh Menu · §e/help §7xem hướng dẫn."
  - keys: ["giup", "huong dan", "help", "menu"]
    answer: "§e/tntd §7(hoặc §e/menu§7) mở Đại Sảnh 54 ô: hồ sơ, tướng, tu vi, chiêu, nhiệm vụ, chợ, chế tạo, sự kiện.\n§e/help §7mở hướng dẫn chi tiết."
  - keys: ["tu vi", "xp", "tang bac", "dot pha", "dotpha", "canh gioi"]
    answer: "§6Tu vi §fcó §e15 bậc × 9 tầng§f: Phàm Nhân → ... → Thần Du → Đạo Nguyên → Sáng Thế.\n§e/stats §7xem tiến độ · §e/dotpha §7đột phá (đứng yên 3s, tốn Linh Thạch, hao 50% máu/mana)."
  - keys: ["tuong", "doi tuong", "chon tuong", "hero"]
    answer: "§e/hero §7xem 30 tướng Tây Du · §e/heroshop §7mua Đầu Tướng bằng Linh Thạch (sắp xếp từ rẻ đến đắt, không có tướng miễn phí).\n§fMỗi tướng có 4 kỹ năng phím §e1-4§f và thanh 5 chỉ số."
  - keys: ["chieu", "ky nang", "skill", "combo", "vfx"]
    answer: "§fDùng phím §e1 2 3 4 §7(hoặc phím tùy chỉnh trong §e/settings§7) để tung 4 kỹ năng của tướng.\n§7Không dùng combo Chuột Phải · chi tiết tại §e/skills§7."
  - keys: ["heroshop", "mua tuong", "lenh bai", "shoptuong"]
    answer: "§e/heroshop §7mở 30 tướng xếp theo giá tăng dần.\n§fMua nhận §eĐầu Tướng §7(PLAYER_HEAD) cầm chuột phải để kích hoạt hoặc bán tại §e/ah§7."
  - keys: ["boss"]
    answer: "§cBoss §fxuất hiện §e20:00§f theo lịch tuần.\n§e/boss §7xem lịch & tọa độ · §e/warp dungeon §7tới đấu trường."
  - keys: ["tien", "linh thach", "shop", "cho", "market", "ah", "sell", "worth", "dau gia"]
    answer: "§6Tiền tệ §flà §eLinh Thạch§f.\n§e/shop §7mua bán thường · §e/ah §7chợ đấu giá · §e/sell §e/worth §e/mail §e/trade <tên>."
  - keys: ["che tao", "chetao", "cuong hoa", "craft", "enhance"]
    answer: "§e/chetao §7mở xưởng rèn 3 tầng (chọn ải → món → công thức).\n§e/enhance §7cường hóa vũ khí +0..+12, có pity và Búa Hộ Khí."
  - keys: ["di chuyen", "the gioi", "coi", "islands", "warps"]
    answer: "§e/warps §7mở bản đồ 6 nút: Hoa Quả Sơn (bậc 1+), Long Cung (Thần Du 6+), Địa Phủ (Đạo Nguyên 11+), Thiên Đình (Khai Thiên 13+), Tây Thiên (Sáng Thế 15+) và Khu Sinh Tồn /rtp.\n§fNút §eVề Đại Sảnh §7đưa về sảnh chính."
  - keys: ["phu chu", "enchant", "enchants", "auraskills", "ky nang doi song"]
    answer: "§e/enchants §7xem thư viện phù chú · §e/segui §7mở bàn áp dụng · §e/ce §7bàn phù chú CrazyEnchantments.\n§e/rank §e/race §e/nickname §7xem tộc, cảnh giới, biệt hiệu."
  - keys: ["toc", "race", "chung toc", "chontoc"]
    answer: "§e/toc §7mở GUI 7 tộc Tây Du: Nhân, Yêu, Tiên, Phật, Long, Thần, Quỷ.\n§fTộc mua bằng §6Tộc Lệnh§f (vật phẩm, bán được trên §e/ah§7); dùng trên tay để kích hoạt."
  - keys: ["rank", "hang", "capbac"]
    answer: "§e/rank §7xem bảng 15 cảnh giới tu tiên · §e/hoso §7mở hồ sơ cá nhân 54 ô."
  - keys: ["biet danh", "nickname", "nick", "biet hieu"]
    answer: "§e/nickname §7mở GUI mua §e14 biệt hiệu vĩnh viễn§7 (mua 1 lần, không mua lại).\n§fLệnh §e/nick <tên> §7chỉ Quản Trị Viên dùng được."
  - keys: ["the bai", "thebai"]
    answer: "§e/thebai §7mở bộ sưu tập 20 thẻ bài phúc lợi: 1 lượt miễn phí mỗi ngày, rút thêm 250 Linh Thạch."
  - keys: ["admin", "shell", "op", "ban", "sudo"]
    answer: "§7Mình chỉ hỗ trợ thông tin và dùng dữ liệu an toàn của server."
'''
txt = re.sub(r"faq:\n.*\Z", new_faq, txt, flags=re.S)
p.write_text(txt, encoding="utf-8")
print("PhongBot config FAQ/prompt updated")

# P27 copy bot config too
p27 = root / "STAGING/P27_TEST_READY/plugins/PhongBot/config.yml"
if p27.exists():
    p27.write_text(txt, encoding="utf-8")
    print("P27 bot config synced")

# PhongBot engine postProcess: concise, color, wrapped lines, no dash separators, single bot
eng = root / "PROJECTS/PhongBot/src/main/java/vn/tntd/bot/PhongBotEngine.java"
et = eng.read_text(encoding="utf-8", errors="ignore")
et = et.replace('''        if (!isServerTopic(safeQuestion)) {
            String polite = "\\n§8§m────────────────────────────────\\n"
                    + "§b[TNTD] §fMình là trợ lý riêng của máy chủ §6Thiếu Niên Tây Du§f.\\n"
                    + "§fBạn hãy hỏi chuyện liên quan game (tướng, kỹ năng, tu vi, phù chú, chế tạo, 5 cõi, boss, chợ, lệnh) nhé!\\n"
                    + "§8§m────────────────────────────────\\n";
            return CompletableFuture.completedFuture(polite);
        }''', '''        if (!isServerTopic(safeQuestion)) {
            String polite = "§a[Dữ liệu thực server] §fMình là trợ lý riêng của máy chủ §6Thiếu Niên Tây Du§f.\\n"
                    + "§eBạn hãy hỏi chuyện liên quan game (tướng, kỹ năng, tu vi, phù chú, chế tạo, 5 cõi, boss, chợ, lệnh) nhé!";
            return CompletableFuture.completedFuture(polite);
        }''')
old_post = '''    public String postProcess(String ans, String question) {
        if (ans == null || ans.isBlank()) return faqOrKbFallback(question);
        String out = ans.replace("**", "").replace("__", "").replace("`", "")
                .replaceAll("(?m)^#{1,6}\\\\s*", "")
                .replaceAll("(?<!\\\\S)\\\\*(?!\\\\s)([^*]+)\\\\*(?!\\\\S)", "$1")
                .trim();
        out = AiSafetyLogic.childSafe(out);
        out = maskSecrets(out);
        if (out.length() > maxOutputChars) out = out.substring(0, maxOutputChars);
        if (ResponseVerifier.shouldBlock(out)) {
            return faqOrKbFallback(question);
        }
        if (!out.contains("§")) {
            out = "§f" + out;
        }
        return "\\n§8§m────────────────────────────────\\n"
                + "§b[TNTD] §f" + out.replace("\\n", "\\n§f")
                + "\\n§8§m────────────────────────────────\\n";
    }'''
new_post = '''    public String postProcess(String ans, String question) {
        if (ans == null || ans.isBlank()) return faqOrKbFallback(question);
        String out = ans.replace("**", "").replace("__", "").replace("`", "")
                .replaceAll("(?m)^#{1,6}\\\\s*", "")
                .replaceAll("(?<!\\\\S)\\\\*(?!\\\\s)([^*]+)\\\\*(?!\\\\S)", "$1")
                .replaceAll("(?m)^\\\\s*[-─━═]{3,}\\\\s*$", "")
                .trim();
        out = AiSafetyLogic.childSafe(out);
        out = maskSecrets(out);
        // P47: gọn 2–5 dòng, tự ngắt dòng dài thành từng đoạn dễ đọc, có màu legacy
        int maxChars = Math.min(420, Math.max(160, maxOutputChars / 2));
        if (out.length() > maxChars) out = out.substring(0, maxChars).trim();
        if (ResponseVerifier.shouldBlock(out)) {
            return faqOrKbFallback(question);
        }
        StringBuilder sb = new StringBuilder();
        String[] rawLines = out.split("\\\\n", -1);
        for (int li = 0; li < rawLines.length; li++) {
            String line = rawLines[li].trim();
            if (line.isEmpty()) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\\n') sb.append('\\n');
                continue;
            }
            boolean hasColor = line.indexOf('\\u00A7') >= 0;
            String wrapped = wrapColoredLine(line, 46);
            if (li > 0 && sb.length() > 0) sb.append('\\n');
            sb.append(hasColor ? wrapped : ("§f" + wrapped));
        }
        return "§a[§bBotHelper-TNTD§a] §f" + sb.toString().trim();
    }

    /** Ngắt dòng dài ≤ maxChars, giữ nguyên mã màu § đang mở. */
    private static String wrapColoredLine(String line, int maxChars) {
        if (line.length() <= maxChars) return line;
        StringBuilder out = new StringBuilder();
        String active = "";
        int vis = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\u00A7' && i + 1 < line.length()) {
                char k = line.charAt(i + 1);
                if ((k == 'x' || k == 'X') && i + 13 < line.length()) {
                    active = line.substring(i, i + 14);
                    out.append(active);
                    i += 13;
                } else {
                    if ("0123456789abcdef".indexOf(Character.toLowerCase(k)) >= 0) active = line.substring(i, i + 2);
                    out.append(c).append(k);
                    i++;
                }
                continue;
            }
            if (c == '\\n') { vis = 0; out.append(c); continue; }
            if (vis >= maxChars && c == ' ') { out.append('\\n').append(active); vis = 0; continue; }
            out.append(c);
            vis++;
        }
        return out.toString();
    }'''
if old_post in et:
    et = et.replace(old_post, new_post)
    print("postProcess patched")
else:
    print("POSTPROCESS MISS")

# Update isServerTopic keywords for 15 ranks + new topics (keep broad)
et = et.replace('"canh gioi", "hoa than", "huyet canh", "tien canh", "than canh", "pham nhan", "luyen khi",',
                '"canh gioi", "hoa than", "huyet canh", "tien canh", "than canh", "pham nhan", "luyen khi", "than du", "dao nguyen", "sang the", "khai thien", "de ton", "nhap thanh", "thanh vuong",')
eng.write_text(et, encoding="utf-8")
print("engine updated")

# FaqProvider tag cleanup: use single BotHelper prefix in answer()
fb = root / "PROJECTS/PhongBot/src/main/java/vn/tntd/bot/helper/BotHelper.java"
bt = fb.read_text(encoding="utf-8", errors="ignore")
bt = bt.replace('public static final String PREFIX = ChatFormatter.PREFIX_BOT_HELPER;',
                'public static final String PREFIX = "§a[§bBotHelper-TNTD§a] §f";')
bt = bt.replace('public static String decorate(String text) {\n        return ChatFormatter.PREFIX_BOT_HELPER + (text == null ? "" : text);\n    }',
                'public static String decorate(String text) {\n        String s = text == null ? "" : text;\n        return s.startsWith("§") ? s : (PREFIX + s);\n    }')
fb.write_text(bt, encoding="utf-8")
print("BotHelper updated")

# ChatFormatter prefix single helper
cf = root / "PROJECTS/PhongCore/core-api/src/main/java/vn/aphongvn/phong/api/ChatFormatter.java"
ct = cf.read_text(encoding="utf-8", errors="ignore")
ct = ct.replace('public static final String PREFIX_BOT_HELPER = "§a[BotHelper-TNTD] §7";', 'public static final String PREFIX_BOT_HELPER = "§a[§bBotHelper-TNTD§a] §f";')
ct = ct.replace('public static final String PREFIX_BOT_ADMIN = "§c[BotAdmin-TNTD] §7";', 'public static final String PREFIX_BOT_ADMIN = "§a[§bBotHelper-TNTD§a] §f";')
cf.write_text(ct, encoding="utf-8")
print("ChatFormatter updated")
