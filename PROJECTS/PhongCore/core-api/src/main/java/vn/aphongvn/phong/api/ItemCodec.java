package vn.aphongvn.phong.api;

import org.bukkit.inventory.ItemStack;

import java.util.Base64;

/**
 * ItemCodec — thay thế BukkitObjectInputStream/OutputStream (IDEA-0033).
 * Dùng ItemStack.serializeAsBytes()/deserializeBytes() chuẩn Paper (không deserialize class tùy ý → an toàn chống
 * deserialization). Nếu môi trường test/1.16 không có method mới, trả về null an toàn thay vì dùng ObjectStream.
 *
 * Định dạng Base64: "v2:" + base64(serializeAsBytes). Đầu vào không có tiền tố v2 bị từ chối (không đọc object Java
 * tuỳ ý trong dữ liệu ngoài — tránh CVE deserialization: nếu cần migrate dữ liệu cũ, caller xuất bản ghi mới).
 */
public final class ItemCodec {

    public static final String PREFIX = "v2:";

    private ItemCodec() {}

    /** Mã hoá ItemStack thành chuỗi an toàn; trả "" nếu item null hoặc lỗi. */
    public static String encode(ItemStack item) {
        if (item == null) return "";
        try {
            byte[] bytes = (byte[]) ItemStack.class.getMethod("serializeAsBytes").invoke(item);
            return PREFIX + Base64.getEncoder().encodeToString(bytes);
        } catch (Throwable t) {
            return "";
        }
    }

    /** Giải mã chuỗi do encode() tạo ra; từ chối dữ liệu không đúng định dạng v2 (fail-closed). */
    public static ItemStack decode(String encoded) {
        if (encoded == null || !encoded.startsWith(PREFIX)) return null;
        try {
            byte[] bytes = Base64.getDecoder().decode(encoded.substring(PREFIX.length()));
            Object item = ItemStack.class.getMethod("deserializeBytes", byte[].class).invoke(null, bytes);
            return item instanceof ItemStack it ? it : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Kiểm tra chuỗi có phải định dạng v2 hợp lệ (không thử deserialize). */
    public static boolean isV2(String encoded) {
        return encoded != null && encoded.startsWith(PREFIX) && encoded.length() > PREFIX.length();
    }
}
