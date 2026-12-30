package vn.aphongvn.phong.api;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.Map;
import java.util.function.Consumer;

/** Khung GUI dùng InventoryHolder riêng; mọi thao tác lấy/đặt/dịch vật phẩm bị chặn. */
public interface MenuService {

    interface Menu {
        Inventory getInventory();
        Map<Integer, Consumer<org.bukkit.entity.Player>> getActions();
        /** Hành động khi bấm chuột phải (nếu có; ngược lại dùng getActions()). */
        Map<Integer, Consumer<org.bukkit.entity.Player>> getRightActions();
    }

    /** Tạo GUI an toàn với menu chặn click, shift-click, phím số, đổi tay chính-phụ và kéo thả. */
    Menu createMenu(Component title, int size);

    /** Đăng ký hành động khi bấm vào ô slot. */
    void onSlot(Consumer<org.bukkit.entity.Player> action, int slot, Menu menu);

    /** Đăng ký hành động khi bấm chuột phải vào ô slot (tùy chọn). */
    void onSlotRight(Consumer<org.bukkit.entity.Player> action, int slot, Menu menu);

    void open(org.bukkit.entity.Player player, Menu menu);

    /** Lấy holder nếu inventory thuộc MenuService, ngược lại null. */
    Menu holderOf(InventoryHolder holder);
}
