package vn.tntd.bot;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * RequestCoalescer — gộp các request trùng khóa đang bay để chống thundering herd — IDEA-0869.
 * Nếu nhiều người hỏi cùng một câu trong lúc request đầu đang chờ, tất cả dùng chung 1 kết nối.
 */
public final class RequestCoalescer<K, V> {

    private final ConcurrentHashMap<K, CompletableFuture<V>> inflight = new ConcurrentHashMap<>();

    public CompletableFuture<V> run(K key, Supplier<V> loader) {
        CompletableFuture<V> existing = inflight.get(key);
        if (existing != null) return existing;
        CompletableFuture<V> created = new CompletableFuture<>();
        CompletableFuture<V> prev = inflight.putIfAbsent(key, created);
        if (prev != null) return prev;
        try {
            V v = loader.get();
            created.complete(v);
        } catch (Throwable t) {
            created.completeExceptionally(t);
        } finally {
            inflight.remove(key, created);
        }
        return created;
    }

    /**
     * Phiên bản async thực sự coalesce: giữ future trong map cho tới khi loader async hoàn tất,
     * nên mọi caller trùng key đồng thời đều dùng chung 1 future.
     */
    public CompletableFuture<V> runAsync(K key, Supplier<CompletableFuture<V>> loader) {
        CompletableFuture<V> existing = inflight.get(key);
        if (existing != null) return existing;
        CompletableFuture<V> created = new CompletableFuture<>();
        CompletableFuture<V> prev = inflight.putIfAbsent(key, created);
        if (prev != null) return prev;
        try {
            CompletableFuture<V> inner = loader.get();
            inner.whenComplete((v, err) -> {
                if (err != null) created.completeExceptionally(err); else created.complete(v);
                inflight.remove(key, created);
            });
        } catch (Throwable t) {
            created.completeExceptionally(t);
            inflight.remove(key, created);
        }
        return created;
    }

    public int inflightCount() { return inflight.size(); }
}
