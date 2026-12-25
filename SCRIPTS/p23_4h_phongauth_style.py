# -*- coding: utf-8 -*-
"""
p23_4h_phongauth_style.py — P23.4-H: đổi thông điệp login/register của AuthMe
               sang ĐÚNG STYLE PhongAuth mod (đọc từ source thật trong ARCHIVE).

Nguồn style thật (đã đọc):
  ARCHIVE_20261220/OLD_COPY_01_PROJECTS_ThieuNienTayDu/src/main/java/A_TNTD/rpg/auth/
    utils/MessageUtil.java   -> getAuthPrompt(), getWelcomeBox()
    commands/AuthCommands.java -> các dòng Text.literal(...)

Nguyên văn PhongAuth:
  §7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!
  §7[§bPhong§eAuth§7] §fVui lòng gõ §c/register <mật khẩu> <nhập lại> §fđể đăng ký!
  §a✔ Đăng nhập thành công!          §a✔ Đăng ký tài khoản thành công!
  §c✕ Sai mật khẩu xác thực!         §c✕ Bạn chưa đăng ký tài khoản! Hãy dùng /register
  §c✕ Tài khoản này đã tồn tại, vui lòng dùng /login!
  §c✕ Mật khẩu xác nhận không khớp nhau!
  §c✕ Bạn đã đăng nhập rồi!
  §e✔ Bạn đã đăng nhập trước đó rồi!
  §7[§bPhong§eAuth§7]  §a✔ Đổi mật khẩu thành công!
Chat màu: AuthMe dùng '&' thay '§' -> đổi § thành & theo cú pháp AuthMe.

Chỉ sửa message (không đổi tên plugin/ID kỹ thuật). Backup trước khi chạy.
"""
import io
import os
import re
import sys

ROOT = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE"
SRC = os.path.join(ROOT, r"SERVER_PAPER\plugins\AuthMe\messages\messages_vn.yml")
WELCOME = os.path.join(ROOT, r"SERVER_PAPER\plugins\AuthMe\welcome.txt")

# prefix PhongAuth dạng AuthMe (& thay vì §)
P = "&7[&bPhong&eAuth&7] "

NEW = {
    ("registration", "register_request"): P + "&fVui lòng gõ &c/phongdangky <mật khẩu> <nhập lại> &fđể đăng ký!",
    ("registration", "success"): "&a✔ Đăng ký tài khoản thành công!",
    ("registration", "name_taken"): "&c✕ Tài khoản này đã tồn tại, vui lòng dùng /phongdangnhap!",
    ("registration", "command_usage"): "&c✕ Cách dùng: /phongdangky <mật khẩu> <nhập lại>",
    ("registration", "disabled"): "&c✕ Đăng ký trong game đang bị tắt!",
    ("registration", "kicked_admin_registered"): "&e✔ Admin đã đăng ký cho bạn; vui lòng đăng nhập lại.",
    ("password", "match_error"): "&c✕ Mật khẩu xác nhận không khớp nhau!",
    ("login", "login_request"): P + "&fVui lòng gõ &e/phongdangnhap <mật khẩu> &fđể đăng nhập!",
    ("login", "success"): "&a✔ Đăng nhập thành công!",
    ("login", "wrong_password"): "&c✕ Sai mật khẩu xác thực!",
    ("login", "command_usage"): "&c✕ Cách dùng: /phongdangnhap <mật khẩu>",
    ("login", "timeout_error"): "&c✕ Hết thời gian đăng nhập, bạn đã bị văng khỏi máy chủ!",
    ("error", "not_logged_in"): "&c✕ Bạn chưa đăng nhập! Hãy dùng &e/phongdangnhap",
    ("error", "logged_in"): "&c✕ Bạn đã đăng nhập rồi!",
    ("error", "unregistered_user"): "&c✕ Bạn chưa đăng ký tài khoản! Hãy dùng &e/phongdangky",
    ("misc", "logout"): "&a✔ Đã đăng xuất!",
    ("misc", "password_changed"): P + "&a✔ Đổi mật khẩu thành công!",
    ("misc", "usage_change_password"): "&c✕ Cách dùng: /phongdoimatkhau <mật khẩu cũ> <mật khẩu mới>",
    ("dialog", "login", "title"): "&6Đăng nhập PhongAuth",
    ("dialog", "login", "canceled"): "&c✕ Bạn đã huỷ đăng nhập.",
    ("dialog", "register", "title"): "&6Đăng ký PhongAuth",
    ("dialog", "register", "canceled"): "&c✕ Bạn đã huỷ đăng ký.",
}

WELCOME_TEXT = (
    "&7[&bPhong&eAuth&7] &fChào &e{PLAYER}&f! Máy chủ &6Thiếu Niên Tây Du &fđang bảo vệ bạn.\n"
    "&7[&bPhong&eAuth&7] &fVui lòng đăng nhập hoặc đăng ký để chơi.\n"
    "&8❖ &dNgười tạo mod: A_PhongVN\n"
)


def main():
    lines = io.open(SRC, encoding="utf-8").read().split("\n")
    out = []
    path = []          # stack key theo thụt lề
    changed = 0
    found = set()
    for line in lines:
        m = re.match(r"^(\s*)([A-Za-z0-9_]+):(.*)$", line)
        if m and not line.lstrip().startswith("#"):
            indent = len(m.group(1))
            key = m.group(2)
            rest = m.group(3)
            # cập nhật ngăn xếp đường dẫn theo indent (2 hoặc 4 khoảng)
            while path and path[-1][0] >= indent:
                path.pop()
            path.append((indent, key))
            p = tuple(k for _, k in path)
            if p in NEW and rest.strip():
                out.append("%s%s: '%s'" % (m.group(1), key, NEW[p]))
                changed += 1
                found.add(p)
                continue
            out.append(line)
            continue
        out.append(line)
    io.open(SRC, "w", encoding="utf-8", newline="\n").write("\n".join(out))
    print("message lines replaced =", changed)
    print("keys not found =", sorted(set(NEW) - found))

    io.open(WELCOME, "w", encoding="utf-8", newline="\n").write(WELCOME_TEXT)
    print("welcome.txt rewritten")
    return 0


if __name__ == "__main__":
    sys.exit(main())
