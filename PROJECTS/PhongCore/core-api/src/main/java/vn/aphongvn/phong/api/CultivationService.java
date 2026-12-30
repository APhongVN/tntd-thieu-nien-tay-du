package vn.aphongvn.phong.api;

import java.util.UUID;

/** Dịch vụ tu vi cơ sở do PhongRpg cung cấp (PhongCore đọc qua ServicesManager/reflection). */
public interface CultivationService {
    UUID NONE = new UUID(0L, 0L);

    int rankOf(UUID player);
    int stageOf(UUID player);
    int stepOf(UUID player);
    long xpOf(UUID player);
    String rankName(int rank);
    String heroOf(UUID player);

    /** Chủng tộc của tướng đang dùng (Tiên tộc/Phật tộc/Yêu tộc/Nhân tộc/Thần tộc/Long tộc/Quỷ tộc). */
    default String raceOf(UUID player) { return "Nhân tộc"; }

    /** Tiến độ nhiệm vụ ngắn gọn cho scoreboard (VD "Hoa Quả Sơn 2/5"). */
    default String questOf(UUID player) { return "Chưa nhận"; }

    /** Trạng thái sự kiện hiện tại (VD "Đang diễn ra · 12:30" / "Chưa có"). */
    default String eventOf(UUID player) { return "Chưa có"; }
}
