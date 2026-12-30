import vn.aphongvn.phong.core.TntdText;
public class CapsProbe {
    public static void main(String[] a) {
        String[] labels = {"Time","World","Playtime","Khu vực","Tiền","Bậc","Cảnh giới","Tướng","Nhân vật","Thiếu Niên Tây Du"};
        for (String s : labels) {
            System.out.println("IN : " + s);
            System.out.println("OUT: " + TntdText.smallCaps(s));
        }
    }
}
