package vn.tntd.bot;

/** Provider AI trừu tượng (Gemini free tier trước; fallback FAQ khi không có AI). */
public interface AiProvider {
    String name();
    boolean isAvailable();
    String ask(String systemPrompt, String userMessage) throws Exception;
}
