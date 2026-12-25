# ADR-0003 — NPC mannequin A_PhongVN (PhongNpc) thay vì FancyNpcs/skin ngoài

## Bối cảnh
Yêu cầu của chủ dự án: NPC phải dùng model người chơi `A_PhongVN`. Audit đề xuất `FancyNpcs`/`SkinsRestorer` nhưng chưa có quyết định D5.

## Quyết định
- Giữ `PhongNpc` tự viết, spawn 13 NPC dạng Mannequin (1.21) với `ResolvableProfile` (UUID `8e1e5cb2-1158-4193-858b-7adfaf7a7837`, name `A_PhongVN`, textures property), fallback Villager/ArmorStand nếu server cũ.
- Không bắt buộc phụ thuộc plugin ngoài (SkinsRestorer/FancyNpcs) để chạy; nếu chủ chọn D5=thay plugin sẽ tạo ADR mới và giữ dữ liệu `npc_defs.yml`.
- Bỏ cờ WorldGuard `mob-spawning: deny` ở `tntd_spawn` (gây chặn spawn Mannequin) và thay bằng bộ đếm/chặn quái thủ công trong PhongNpc.

## Hệ quả
- NPC hiển thị đúng model `A_PhongVN` trên staging; không cần internet khi spawn sau khi đã lưu profile.
- Chờ D5 để quyết định có chuyển sang FancyNpcs hay không.
