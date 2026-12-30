package vn.tntd.bot;

import java.util.List;
import java.util.Map;

/**
 * ActionSchemaValidator + DryRunPreview (Chặng 7.4) — kiểm tra JSON lựa chọn hành động của AI
 * trước khi hệ thống xem xét; mọi hành động phải nằm trong ActionRegistry và không bao giờ chạy trực tiếp.
 */
public final class ActionSchemaValidator {

    private ActionSchemaValidator() {}

    public static final class Validation {
        public final boolean valid;
        public final String actionId;
        public final String args;
        public final String error;
        public Validation(boolean valid, String actionId, String args, String error) {
            this.valid = valid; this.actionId = actionId; this.args = args; this.error = error;
        }
    }

    /** Xác thực câu trả lời có thể chứa {"action":"...","args":"..."} — chỉ chấp nhận action có trong registry. */
    public static Validation validate(String modelOutput, ActionRegistry registry) {
        if (modelOutput == null || modelOutput.isBlank()) return new Validation(false, null, "", "rỗng");
        String s = modelOutput.trim();
        if (!AiSafetyLogic.isValidActionJson(s)) return new Validation(false, null, "", "không phải JSON hành động");
        String action = KnowledgeIndex.extractJson(s, "action");
        String args = KnowledgeIndex.extractJson(s, "args");
        String id = AiSafetyLogic.sanitizeActionId(action == null ? "" : action);
        if (id.isEmpty()) return new Validation(false, null, "", "action id không hợp lệ");
        if (registry == null || registry.isForbidden(id) || registry.get(id) == null) {
            return new Validation(false, id, args == null ? "" : args, "action không có trong registry hoặc bị cấm");
        }
        return new Validation(true, id, args == null ? "" : args, "");
    }

    /** Xem trước thay đổi (dry-run) hiển thị trong ConfirmGui để chủ duyệt trước khi thực thi. */
    public static String dryRunPreview(ActionRegistry.Action a, String args, Map<String, String> currentState) {
        if (a == null) return "(không có hành động)";
        String oldVal = currentState == null ? "" : currentState.getOrDefault(a.id, "");
        return AiSafetyLogic.diffPreview(a.id, oldVal, args == null ? "" : args)
                + " [kind=" + a.kind + ", perm=" + a.permission + "]";
    }

    /** Các hành động CONFIRM luôn cần hậu tố xác nhận; trả danh sách id cần xác nhận. */
    public static List<String> confirmActions(ActionRegistry registry) {
        if (registry == null) return List.of();
        return registry.all().stream().filter(x -> x.kind == ActionRegistry.Kind.CONFIRM).map(x -> x.id).toList();
    }
}
