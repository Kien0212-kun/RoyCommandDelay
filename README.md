<div align="center">

<h1>⚡ RoyCommandDelay ⚡</h1>

<p>
  <img alt="Version" src="https://img.shields.io/badge/version-1.0-gold?style=for-the-badge"/>
  <img alt="Paper 1.19.4+" src="https://img.shields.io/badge/Paper-1.19.4%2B-F96854?style=for-the-badge&logo=spigotmc"/>
  <img alt="Java 17+" src="https://img.shields.io/badge/Java-17%2B-blue?style=for-the-badge&logo=openjdk"/>
  <img alt="License" src="https://img.shields.io/badge/license-MIT-green?style=for-the-badge"/>
  <a href="https://discord.gg/Gw7TtfgChC">
    <img alt="Discord" src="https://img.shields.io/badge/Discord-Join%20Server-5865F2?style=for-the-badge&logo=discord&logoColor=white"/>
</p>

</div>

**RoyCommandDelay (RCD)** là một giải pháp quản lý và lên lịch thực thi lệnh mạnh mẽ dành cho các máy chủ Minecraft (Bukkit/Spigot/Paper). Plugin này giúp bạn lưu trữ các lệnh console và tự động thực thi khi người chơi online, đồng thời sở hữu hệ thống Scheduler (lên lịch) cực kỳ thông minh và linh hoạt.

---

## ✨ Tính Năng Nổi Bật

*   **📦 Hàng Đợi Lệnh Thông Minh:** Lưu trữ lệnh khi người chơi offline và tự động thực thi ngay khi họ tham gia máy chủ.
*   **⏰ Hệ Thống Scheduler Đa Năng:** Hỗ trợ 3 định dạng thời gian khác nhau để chạy lệnh tự động.
*   **🛡️ Chống Lag Tối Ưu:** Cấu hình độ trễ (delay) giữa mỗi lệnh trong scheduler để tránh gây sốc cho server.
*   **🎨 Hỗ Trợ Hex Color:** Hiển thị màu sắc rực rỡ với định dạng Hex `&#rrggbb` và màu truyền thống `&`.
*   **🔗 Tích Hợp PlaceholderAPI:** Hỗ trợ đầy đủ các biến từ PAPI cả cho người chơi và toàn hệ thống.
*   **⚡ Hiệu Suất Cao:** Hoạt động mượt mà, tối ưu hóa tài nguyên máy chủ.

---

## 🛠️ Hướng Dẫn Cài Đặt

1.  Tải file `RoyCommandDelay.jar` về máy tính.
2.  Copy file vào thư mục `plugins/` của máy chủ.
3.  Khởi động máy chủ để plugin tạo các file cấu hình.
4.  Tùy chỉnh `config.yml`, `message.yml` và `schedulers.yml` theo ý muốn.
5.  Dùng `/rcd reload` để áp dụng thay đổi.

---

## 📅 Hệ Thống Lên Lịch (Scheduler)

Hệ thống scheduler của RCD hỗ trợ 3 kiểu cấu hình thông minh trong `schedulers.yml`:

| Kiểu | Công Thức | Ví dụ | Mô tả |
| :--- | :--- | :--- | :--- |
| **A** | `HH:mm:ss - dd/MM/yyyy` | `18:00:00 - 01/06/2026` | Chạy duy nhất **1 lần** vào thời điểm chính xác. |
| **B** | `HH:mm:ss` | `12:00:00` | Tự động lặp lại **hàng ngày** vào khung giờ đó. |
| **C** | `dd/MM/yyyy` | `01/01/2026` | Chạy vào lúc **00:00:00** của ngày được chọn. |

> **Lưu ý:** Bạn có thể cấu hình `settings.delay` trong `schedulers.yml` để giãn cách các lệnh, giúp server không bị giật lag khi chạy nhiều lệnh cùng lúc (ví dụ: phát quà toàn server).

---

## 💻 Lệnh & Quyền Hạn

| Lệnh | Mô tả | Quyền hạn |
| :--- | :--- | :--- |
| `/rcd info` | Xem thông tin chi tiết về plugin. | `roycommanddelay.admin` |
| `/rcd reload` | Tải lại toàn bộ cấu hình và tin nhắn. | `roycommanddelay.admin` |
| `/rcd command <player> <lệnh>` | Lên lịch một lệnh cho người chơi (chạy khi họ online). | `roycommanddelay.admin` |

---

## 📝 Ví Dụ Cấu Hình Lệnh Hàng Đợi

Khi bạn muốn gửi phần quà cho một người chơi nhưng họ không online, hãy dùng:
`/rcd command OreNai give %player% diamond 64`

Lệnh này sẽ được lưu vào `data.yml` và khi **OreNai** tham gia máy chủ, Console sẽ tự động thực thi lệnh `give OreNai diamond 64`.

---

## 🔌 Tích Hợp

*   **PlaceholderAPI:**
    *   Sử dụng `%player%` trong các lệnh hàng đợi để đại diện cho tên người chơi.
    *   Hỗ trợ toàn bộ các biến PAPI khác nếu server có cài đặt plugin PlaceholderAPI.

---

## 📞 Hỗ Trợ & Tác Giả

*   **Tác giả:** OreNai
*   **Phiên bản:** 1.0.0
*   **Ngôn ngữ:** Tiếng Việt (Mặc định)

---
<p align="center">Made with ❤️ for Minecraft Servers</p>
