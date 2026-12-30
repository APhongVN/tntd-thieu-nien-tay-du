package vn.aphongvn.phong.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Bắn khi người chơi sắp nhận XP tu vi; có thể hủy hoặc giảm amount. */
public final class PhongXpGainEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private int amount;
    private final String source;
    private boolean cancelled;

    public PhongXpGainEvent(Player player, int amount, String source) {
        this.player = player;
        this.amount = amount;
        this.source = source == null ? "unknown" : source;
    }

    public Player getPlayer() { return player; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = Math.max(0, amount); }
    public String getSource() { return source; }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancel) { this.cancelled = cancel; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
