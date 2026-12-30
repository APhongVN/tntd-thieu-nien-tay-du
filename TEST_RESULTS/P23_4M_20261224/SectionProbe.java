import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import vn.aphongvn.phong.core.TntdText;
import vn.aphongvn.phong.core.TntdGlyphs;
import vn.aphongvn.phong.core.TntdPalette;

public class SectionProbe {
    public static void main(String[] a) {
        var s = PlainTextComponentSerializer.plainText();
        int i = 0;
        System.out.println("--ORDER (top -> bottom)--");
        System.out.println("[14] " + s.serialize(TntdText.rainbow7(TntdText.smallCaps("Thiếu Niên Tây Du"))));
        System.out.println("[13] " + s.serialize(TntdText.divider()));
        System.out.println("[12] " + s.serialize(TntdText.section("Player")));
        System.out.println("[11] " + s.serialize(TntdText.child(TntdGlyphs.HP, "Nhân vật", "XpBot01", TntdPalette.IVORY)));
        System.out.println("[10] " + s.serialize(TntdText.child(TntdGlyphs.ATK, "Tướng", "chưa chọn", TntdPalette.BASALT)));
        System.out.println("[09] " + s.serialize(TntdText.child(TntdGlyphs.MANA, "Cảnh giới", "Phàm", TntdPalette.MIST)));
        System.out.println("[08] " + s.serialize(TntdText.child(TntdGlyphs.XP, "Bậc", "1/9", TntdPalette.SAND)));
        System.out.println("[07] " + s.serialize(TntdText.child(TntdGlyphs.MONEY, "Tiền", "100", TntdPalette.VITAL_GOLD)));
        System.out.println("[06] " + s.serialize(TntdText.section("Server")));
        System.out.println("[05] " + s.serialize(TntdText.child(TntdGlyphs.OK, "Khu vực", "An Toàn", TntdPalette.JADE)));
        System.out.println("[04] " + s.serialize(TntdText.child(TntdGlyphs.COOLDOWN, "Playtime", "37p 35s", TntdPalette.IVORY)));
        System.out.println("[03] " + s.serialize(TntdText.child(TntdGlyphs.PORTAL, "World", "world", TntdPalette.AZURE)));
        System.out.println("[02] " + s.serialize(TntdText.child(TntdGlyphs.CARET, "Time", "19:02", TntdPalette.IVORY)));
        System.out.println("[01] " + s.serialize(TntdText.divider()));
    }
}