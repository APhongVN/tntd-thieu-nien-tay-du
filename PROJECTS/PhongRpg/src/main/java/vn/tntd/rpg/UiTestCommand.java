package vn.tntd.rpg;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import vn.aphongvn.phong.api.TextStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * /uitest diacritics — IDEA-0722: in mẫu kiểm tra dấu tiếng Việt + bold/italic indicator cho Visual QA.
 * Chỉ dùng cho chụp ảnh client 1.21.11 (scale 2/3/4, 1366×768 và 1920×1080).
 */
public final class UiTestCommand {

    private UiTestCommand() {}

    public static String sampleLines() {
        StringBuilder sb = new StringBuilder("§6── KIỂM TRA DẤU TIẾNG VIỆT ──§r\n");
        sb.append("§fChữ thường: §7a ă â b c d đ e ê g h i k l m n o ô ơ p q r s t u ư v x y\n");
        sb.append("§fChữ hoa: §7A Ă Â B C D Đ E Ê G H I K L M N O Ô Ơ P Q R S T U Ư V X Y\n");
        sb.append("§fCâu mẫu: §eThiếu Niên Tây Du — Đường Tăng sang Tây Thiên thỉnh kinh; Ngộ Không đại náo thiên cung\n");
        sb.append("§fTên tướng: §6Tôn Ngộ Không §7| §6Trư Bát Giới §7| §6Thái Thượng Lão Quân §7| §6Đường Tam Tạng\n");
        sb.append("§fKhông bold: §aThường §cĐỏ §bXanh lơ §eVàng §6Cam §dTím\n");
        return sb.toString();
    }

    public static void send(CommandSender sender) {
        for (String line : sampleLines().split("\n")) {
            if (sender instanceof Player p) p.sendMessage(TextStyle.plainStyle(net.kyori.adventure.text.Component.text(line)));
            else sender.sendMessage(line);
        }
        sender.sendMessage("§7(/uitest diacritics — xem VISUAL_QA_MATRIX.md; ghi kết quả vào báo cáo)");
    }
}
