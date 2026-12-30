package vn.aphongvn.phong.api;

import java.util.List;
import java.util.function.Supplier;

/** Cổng quản trị /phongadmin: các module đăng ký trang quản trị. */
public interface AdminRegistry {

    interface AdminPage {
        String id();
        int order();
        String title();
        /** Các dòng trạng thái hiển thị cho admin. */
        List<String> lines();
    }

    void registerPage(AdminPage page);

    void unregisterPage(String id);

    List<AdminPage> pages();

    /** Đăng ký lệnh con nhanh cho /phongadmin. */
    void registerSubcommand(String name, Supplier<String> handler);

    /** Đăng ký lệnh con có tham số: handler nhận args phía sau tên lệnh con (args[0] là tên lệnh con). */
    void registerSubcommand(String name, java.util.function.Function<String[], String> handler);
}
