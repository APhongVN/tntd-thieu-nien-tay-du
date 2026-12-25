import io
p = r"DOCUMENTATION\13_REPORTS\P25_TONG_HOP_VFX_ITEM_NPC_WORLD_VIET_HOA_20261225.md"
t = io.open(p, encoding="utf-8").read()
add = '''

## 5. Cập nhật P26 — NPC dùng model người chơi A_PhongVN (25/12/2026)

- **Không còn dùng dân làng**: toàn bộ 13 NPC sinh bằng `Mannequin` (Paper 1.21.9+, qua reflection nên vẫn tương thích 1.16–1.21.8) mang **skin chính chủ A_PhongVN** (UUID `8e1e5cb2-1158-4193-858b-7adfaf7a7837`, property textures + chữ ký Mojang lưu sẵn trong jar `npc_profile.json`, không cần mạng khi chạy). Dân làng chỉ còn là phương án dự phòng khi server < 1.21.9 hoặc tắt `settings.player-model`.
- NPC tại hub tự quay mặt về Quảng trường Trung Tâm; tên + danh hiệu `TextDisplay` nâng lên y=2.55, biểu tượng `ItemDisplay` y=2.05 (hiển thị trên đầu model người chơi cao 1.8).
- Chặn click đúp 250ms khi bấm cả `PlayerInteractEntityEvent` và `PlayerInteractAtEntityEvent` (Mannequin bắn cả 2 sự kiện).
- Cấu hình mới: `settings.player-model: true`; NPC 5 cõi đặt y=142 (trên nền công trình).
- Kiểm chứng: `SCRIPTS\\logs\\p24_p26_data5_20261225-110557.log` — 13/13 Mannequin, NBT `profile: {name: "A_PhongVN", id: [8e1e5cb2…], properties: [{name:"textures", value+signature}]}`; `SCRIPTS\\logs\\p24_p26_main_20261225-110746.log` — máy chính `Model: Mannequin A_PhongVN`, Done 46.5s, `/phongadmin npc` lệnh mới hoạt động; bot `/npc talk` mở GUI bình thường.
- Backup trước thay đổi: `BACKUPS\\P26_NPC_MODEL_PRE_MAIN_20261225-104718` và `P26_NPC_MODEL_PRE_COPY_20261225-104718`.
'''
if "Cập nhật P26" not in t:
    io.open(p, "a", encoding="utf-8").write(add)
    print("report updated")
