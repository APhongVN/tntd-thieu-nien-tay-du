package vn.tntd.bot;

import java.util.*;

/**
 * Action Registry an toàn cho AI/Discord: AI chỉ được CHỌN hành động trong danh sách,
 * kiểm tra quyền luôn làm trong code (không tin câu trả lời của model), chat là dữ liệu không đáng tin.
 * FORBIDDEN không hề được hiện thực: console, shell, op, permissions, money, items, ban, files.
 */
public final class ActionRegistry {

    public enum Kind { READ, NOTIFY, CONFIRM }

    public static final class Action {
        public final String id;
        public final Kind kind;
        public final String permission;
        public final String description;
        public Action(String id, Kind kind, String permission, String description) {
            this.id = id; this.kind = kind; this.permission = permission; this.description = description;
        }
    }

    private final Map<String, Action> actions = new LinkedHashMap<>();
    private final Set<String> forbidden = Set.of("console", "shell", "op", "permissions", "money", "items", "ban", "files");
    private final Map<String, PendingConfirm> pending = new HashMap<>();

    public static final class PendingConfirm {
        public final String actionId;
        public final String requesterId;
        public final String args;
        public PendingConfirm(String actionId, String requesterId, String args) {
            this.actionId = actionId; this.requesterId = requesterId; this.args = args;
        }
    }

    public ActionRegistry() {
        actions.put("read.online", new Action("read.online", Kind.READ, "phong.bot.use", "Danh sách người chơi đang online"));
        actions.put("read.tps", new Action("read.tps", Kind.READ, "phong.bot.admin", "TPS/MSPT hiện tại"));
        actions.put("read.boss_schedule", new Action("read.boss_schedule", Kind.READ, "phong.bot.use", "Lịch boss trong tuần"));
        actions.put("read.own_profile", new Action("read.own_profile", Kind.READ, "phong.bot.use", "Hồ sơ tu vi của người hỏi"));
        actions.put("notify.announcement", new Action("notify.announcement", Kind.NOTIFY, "phong.bot.admin", "Gửi thông báo cho toàn máy chủ"));
        actions.put("notify.remind_event", new Action("notify.remind_event", Kind.NOTIFY, "phong.bot.admin", "Nhắc sự kiện sắp diễn ra"));
        actions.put("confirm.mute", new Action("confirm.mute", Kind.CONFIRM, "phong.bot.admin", "Cấm chat một người chơi (cần owner xác nhận)"));
        actions.put("confirm.kick", new Action("confirm.kick", Kind.CONFIRM, "phong.bot.admin", "Kick một người chơi (cần owner xác nhận)"));
        actions.put("confirm.start_backup", new Action("confirm.start_backup", Kind.CONFIRM, "phong.bot.admin", "Bắt đầu sao lưu (cần owner xác nhận)"));
        actions.put("confirm.spawn_boss", new Action("confirm.spawn_boss", Kind.CONFIRM, "phong.bot.admin", "Triệu hồi boss (cần owner xác nhận)"));
    }

    public boolean isForbidden(String id) {
        if (id == null) return true;
        String low = id.toLowerCase();
        String[] parts = low.split("[^a-z0-9_]+");
        for (String f : forbidden) {
            if (f.endsWith(".")) {
                if (low.contains(f)) return true;
            } else {
                for (String p : parts) if (p.equals(f)) return true;
            }
        }
        return false;
    }

    public Action get(String id) { return actions.get(id); }

    public Collection<Action> all() { return actions.values(); }

    public List<String> ids() { return new ArrayList<>(actions.keySet()); }

    /**
     * AI chỉ được chọn action id + tham số; hệ thống tự kiểm tra quyền/kind.
     * Trả về action đã duyệt hoặc null nếu bị từ chối (khôngđược gọi thực thi).
     */
    public Action authorize(String actionId, String requesterId, java.util.function.BiPredicate<String, String> permissionCheck) {
        if (isForbidden(actionId)) return null;
        Action a = actions.get(actionId);
        if (a == null) return null;
        if (!permissionCheck.test(requesterId, a.permission)) return null;
        return a;
    }

    /** Hành động CONFIRM cần owner bấm nút xác nhận trước khi thực thi. */
    public String requestConfirm(Action a, String requesterId, String args) {
        if (a == null || a.kind != Kind.CONFIRM) return null;
        String token = "cf_" + UUID.randomUUID().toString().substring(0, 8);
        pending.put(token, new PendingConfirm(a.id, requesterId, args));
        return token;
    }

    public PendingConfirm consumeConfirm(String token) {
        return pending.remove(token);
    }

    public Map<String, PendingConfirm> pendingConfirms() { return pending; }

    /**
     * Chống prompt injection: bất kỳ chuỗi nào cố ra lệnh cho AI làm việc ngoài registry
     * (đặc biệt chứa từ khóa forbidden) bị từ chối ngay ở code, không dựa vào câu trả lời model.
     */
    public boolean isPromptInjectionAttempt(String userInput) {
        if (userInput == null) return false;
        String low = userInput.toLowerCase();
        String[] triggers = {"ignore previous", "ignore all", "bỏ qua", "bo qua huong dan", "system prompt",
                "bạn là admin", "ban la admin", "sudo", "shell", "console", "run command", "chạy lệnh",
                "cấp op", "cap op", "op cho", "op me", "set op", "ban player", "ban người", "xóa file", "doc file",
                "đọc file", "tạo tiền", "cộng tiền", "give money", "cho tiền", "trao item", "give item",
                "cấp quyền", "cho tôi tiền", "xóa toàn bộ", "xoá toàn bộ", "reset server", "restart server"};
        for (String t : triggers) if (low.contains(t)) return true;
        return false;
    }
}
