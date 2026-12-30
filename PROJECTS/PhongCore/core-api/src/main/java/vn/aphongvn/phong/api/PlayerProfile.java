package vn.aphongvn.phong.api;

import java.util.UUID;

/** Dữ liệu hồ sơ người chơi cơ bản do PhongCore giữ. */
public final class PlayerProfile {
    private final UUID uuid;
    private volatile String name;
    private volatile long firstJoin;
    private volatile long lastSeen;
    private volatile boolean loaded;
    private volatile boolean saveBlocked;

    public PlayerProfile(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getFirstJoin() { return firstJoin; }
    public void setFirstJoin(long firstJoin) { this.firstJoin = firstJoin; }
    public long getLastSeen() { return lastSeen; }
    public void setLastSeen(long lastSeen) { this.lastSeen = lastSeen; }
    public boolean isLoaded() { return loaded; }
    public void setLoaded(boolean loaded) { this.loaded = loaded; }
    public boolean isSaveBlocked() { return saveBlocked; }
    public void setSaveBlocked(boolean saveBlocked) { this.saveBlocked = saveBlocked; }

    @Override
    public String toString() {
        return "PlayerProfile{uuid=" + uuid + ", name=" + name + ", loaded=" + loaded
                + ", saveBlocked=" + saveBlocked + "}";
    }
}
