# -*- coding: utf-8 -*-
"""
p23_4i_fix_cmd_names.py — P23.4-I:
  - Trong MESSAGE: bỏ chữ "Phong" khỏi TÊN LỆNH (không dùng /phongdangnhap ... nữa)
  - Giữ thương hiệu "PhongAuth" ở TIỀN TỐ message (đúng yêu cầu: tên mod trong mes)
  - Login/register COPY Y HỆT câu chữ của mod PhongAuth:
      §7[§bPhong§eAuth§7] §fVui lòng gõ §e/login <mật khẩu> §fđể đăng nhập!
      §7[§bPhong§eAuth§7] §fVui lòng gõ §c/register <mật khẩu> <nhập lại> §fđể đăng ký!
    (nguồn: ARCHIVE.../auth/utils/MessageUtil.java, auth/commands/AuthCommands.java)
  - § đổi thành & theo cú pháp AuthMe.
"""
import io
import re
import sys

SRC = r"C:\Users\ASUS\Desktop\TNTD_WORKSPACE\SERVER_PAPER\plugins\AuthMe\messages\messages_vn.yml"
P = "&7[&bPhong&eAuth&7] "

NEW = {
    ("registration", "register_request"): P + "&fVui lòng gõ &c/register <mật khẩu> <nhập lại> &fđể đăng ký!",
    ("registration", "command_usage"): "&c✕ Cách dùng: /register <mật khẩu> <nhập lại>",
    ("registration", "name_taken"): "&c✕ Tài khoản này đã tồn tại, vui lòng dùng /login!",
    ("login", "login_request"): P + "&fVui lòng gõ &e/login <mật khẩu> &fđể đăng nhập!",
    ("login", "command_usage"): "&c✕ Cách dùng: /login <mật khẩu>",
    ("error", "unregistered_user"): "&c✕ Bạn chưa đăng ký tài khoản! Hãy dùng /register",
    ("error", "not_logged_in"): "&c✕ Bạn chưa đăng nhập! Hãy dùng /login",
    ("misc", "usage_change_password"): "&c✕ Cách dùng: /changepassword <mật khẩu cũ> <mật khẩu mới>",
}


def main():
    lines = io.open(SRC, encoding="utf-8").read().split("\n")
    out = []
    path = []
    changed = 0
    found = set()
    for line in lines:
        m = re.match(r"^(\s*)([A-Za-z0-9_]+):(.*)$", line)
        if m and not line.lstrip().startswith("#"):
            indent = len(m.group(1))
            key = m.group(2)
            while path and path[-1][0] >= indent:
                path.pop()
            path.append((indent, key))
            p = tuple(k for _, k in path)
            if p in NEW and m.group(3).strip():
                out.append("%s%s: '%s'" % (m.group(1), key, NEW[p]))
                changed += 1
                found.add(p)
                continue
        out.append(line)
    io.open(SRC, "w", encoding="utf-8", newline="\n").write("\n".join(out))
    print("message lines fixed =", changed)
    print("keys not found =", sorted(set(NEW) - found))
    # kiem tra con /phong trong message
    rest = [l for l in out if "/phong" in l.lower()]
    print("lines still containing /phong =", len(rest))
    for l in rest[:5]:
        print("   ", l.strip()[:120])
    return 0


if __name__ == "__main__":
    sys.exit(main())
