package vn.aphongvn.phong.api;

import org.bukkit.entity.Player;

import java.util.List;

/**
 * Sidebar có mục: mỗi module đóng góp một mục (section).
 * PhongCore chỉ cập nhật dòng nào đổi, mỗi 20 ticks (hoặc theo config).
 */
public interface SidebarService {

    /** Một mục trên sidebar: tiêu đề + các dòng nội dung đã dựng sẵn. */
    interface Section {
        String id();
        int order();
        String title();
        List<String> lines(Player player);
    }

    void registerSection(Section section);

    void unregisterSection(String id);

    /** Yêu cầu vẽ lại sidebar cho 1 người chơi ở tick kế tiếp. */
    void refresh(Player player);

    /** Yêu cầu vẽ lại cho tất cả. */
    void refreshAll();
}
