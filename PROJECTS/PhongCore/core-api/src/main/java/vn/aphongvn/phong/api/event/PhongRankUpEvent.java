package vn.aphongvn.phong.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Bắn khi người chơi tăng bước tu vi (tự động lên tầng hoặc đột phá thành công). */
public final class PhongRankUpEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final int oldRank;
    private final int newRank;
    private final int oldStep;
    private final int newStep;
    private final boolean breakthrough;

    public PhongRankUpEvent(Player player, int oldRank, int newRank, int oldStep, int newStep, boolean breakthrough) {
        this.player = player;
        this.oldRank = oldRank;
        this.newRank = newRank;
        this.oldStep = oldStep;
        this.newStep = newStep;
        this.breakthrough = breakthrough;
    }

    public Player getPlayer() { return player; }
    public int getOldRank() { return oldRank; }
    public int getNewRank() { return newRank; }
    public int getOldStep() { return oldStep; }
    public int getNewStep() { return newStep; }
    public boolean isBreakthrough() { return breakthrough; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
