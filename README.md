# Chat Web - Ứng dụng Chat Real-time với AI Assistant

**Sinh viên:** Phan Quốc Viễn (MSSV: 23110362)  
**Môn học:** Phát triển ứng dụng Web  
**Mô tả:** Ứng dụng chat real-time tương tự Messenger với tích hợp AI chatbot

## Tổng quan dự án

Ứng dụng Chat Web là một hệ thống chat real-time được xây dựng bằng Spring Boot, hỗ trợ:
- Chat 1-1 giữa các người dùng
- Chat với AI Assistant
- Xác thực người dùng với JWT
- Lưu trữ lịch sử tin nhắn
- Hiển thị trạng thái online/offline
- Giao diện web hiện đại tương tự Messenger

## Công nghệ sử dụng

### Backend
- **Spring Boot 3.x** - Framework chính
- **Spring WebSocket** - Xử lý kết nối real-time
- **Spring Security** - Bảo mật và xác thực
- **Spring Data JPA** - Truy cập cơ sở dữ liệu
- **PostgreSQL** - Cơ sở dữ liệu
- **JWT** - Token xác thực
- **Lombok** - Giảm boilerplate code

### Frontend
- **HTML5/CSS3/JavaScript** - Giao diện web
- **SockJS + STOMP** - Client WebSocket
- **Thymeleaf** - Template engine

### DevOps
- **Docker Compose** - Chạy PostgreSQL
- **Maven** - Quản lý dependencies

## Cài đặt và chạy ứng dụng

### Bước 1: Chuẩn bị môi trường

1. **Cài đặt Java 11**
   ```bash
   java -version
   ```

2. **Cài đặt Docker và Docker Compose**
   ```bash
   docker --version
   docker-compose --version
   ```

3. **Cài đặt Maven** (nếu chưa có)
   ```bash
   mvn --version
   ```

### Bước 2: Khởi động PostgreSQL

```bash
# Di chuyển vào thư mục dự án
cd /path/to/chat_web

# Khởi động PostgreSQL bằng Docker Compose
docker-compose up -d

# Kiểm tra container đang chạy
docker ps
```

### Bước 3: Cấu hình ứng dụng

1. **Cập nhật API key AI** (tùy chọn)
   
   Mở file `src/main/resources/application.properties`:
   ```properties
   # Thay thế API key thật
   ai.api.key=your-actual-api-key-here
   ```

2. **Kiểm tra cấu hình database**
   
   Đảm bảo các thông số trong `application.properties` khớp với Docker Compose:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/chatdb
   spring.datasource.username=chat_user
   spring.datasource.password=chat_password
   ```

### Bước 4: Build và chạy ứng dụng

#### Cách 1: Sử dụng Maven command line
```bash
# Build project
mvn clean compile

# Chạy ứng dụng
mvn spring-boot:run
```

#### Cách 2: Sử dụng IntelliJ IDEA
1. Mở project trong IntelliJ IDEA
2. Đợi Maven sync hoàn tất
3. Tìm class `ChatWebApplication.java`
4. Click chuột phải → "Run 'ChatWebApplication'"

### Bước 5: Truy cập ứng dụng

Mở trình duyệt và truy cập: `http://localhost:8080`

## Hướng dẫn sử dụng

### 1. Đăng ký tài khoản
- Truy cập `http://localhost:8080`
- Click "Đăng ký ngay"
- Điền thông tin: tên đăng nhập, email, họ tên, mật khẩu
- Click "Đăng ký"

### 2. Đăng nhập
- Nhập tên đăng nhập và mật khẩu
- Click "Đăng nhập"
- Hệ thống sẽ chuyển đến trang chat

### 3. Sử dụng chat
- **Xem danh sách người dùng:** Bên trái hiển thị danh sách người dùng online/offline
- **Chat với người dùng:** Click vào tên người dùng để bắt đầu chat
- **Chat với AI:** Click vào "AI Assistant" để chat với bot
- **Gửi tin nhắn:** Nhập tin nhắn và nhấn Enter hoặc click "Gửi"

### 4. Test với nhiều người dùng
1. Mở 2 tab trình duyệt khác nhau
2. Đăng nhập với 2 tài khoản khác nhau
3. Chat giữa 2 tài khoản để test real-time

## Kiến trúc WebSocket

### Cách hoạt động của WebSocket

1. **Kết nối (Connection)**
   - Client gửi HTTP request với header `Upgrade: websocket`
   - Server chấp nhận và nâng cấp kết nối thành WebSocket
   - Thiết lập kênh full-duplex (2 chiều)

2. **STOMP Protocol**
   - Sử dụng STOMP (Simple Text Oriented Messaging Protocol) trên WebSocket
   - Cung cấp các destination patterns:
     - `/app/*` - Application destinations
     - `/topic/*` - Broadcasting messages
     - `/queue/*` - Point-to-point messages
     - `/user/*` - User-specific messages

3. **Message Flow**
   ```
   Client → /app/chat.private → Server
   Server → /user/{username}/queue/messages → Client
   ```

### Ưu điểm của WebSocket so với Polling

- **Hiệu suất cao:** Không cần gửi request liên tục
- **Độ trễ thấp:** Tin nhắn được gửi ngay lập tức
- **Tiết kiệm băng thông:** Chỉ gửi dữ liệu khi cần
- **Kết nối ổn định:** Duy trì kết nối lâu dài

## Cấu trúc Database

### Bảng Users
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(255),
    online_status BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### Bảng Messages
```sql
CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    sender_id BIGINT REFERENCES users(id),
    receiver_id BIGINT REFERENCES users(id),
    content TEXT NOT NULL,
    message_type VARCHAR(50) DEFAULT 'TEXT',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Đăng ký tài khoản
- `POST /api/auth/login` - Đăng nhập
- `POST /api/auth/logout` - Đăng xuất

### Chat
- `GET /api/users` - Lấy danh sách người dùng
- `GET /api/users/online` - Lấy danh sách người dùng online
- `GET /api/chat/history` - Lấy lịch sử chat
- `POST /api/chat/mark-read` - Đánh dấu tin nhắn đã đọc

### WebSocket Endpoints
- `/ws` - WebSocket endpoint
- `/app/chat.sendMessage` - Gửi tin nhắn public
- `/app/chat.private` - Gửi tin nhắn private
- `/app/chat.ai` - Chat với AI
- `/app/chat.addUser` - Thêm người dùng online

## Troubleshooting

### Lỗi thường gặp

1. **Database connection failed**
   ```bash
   # Kiểm tra PostgreSQL đang chạy
   docker ps
   
   # Khởi động lại nếu cần
   docker-compose restart
   ```

2. **Port 8080 đã được sử dụng**
   ```bash
   # Tìm process đang sử dụng port 8080
   lsof -i :8080
   
   # Kill process hoặc đổi port trong application.properties
   server.port=8081
   ```

3. **WebSocket connection failed**
   - Kiểm tra firewall
   - Đảm bảo CORS được cấu hình đúng
   - Kiểm tra browser console để xem lỗi chi tiết

4. **JWT token expired**
   - Đăng nhập lại
   - Tăng thời gian hết hạn trong `application.properties`

### Debug WebSocket

1. **Mở Browser Developer Tools**
2. **Tab Network → WS (WebSocket)**
3. **Xem frames được gửi/nhận**
4. **Tab Console để xem logs**

## Mở rộng tính năng

### Tính năng có thể thêm
- [ ] Gửi file/ảnh
- [ ] Emoji reactions
- [ ] Typing indicators
- [ ] Message seen status
- [ ] Group chat
- [ ] Voice messages
- [ ] Video call
- [ ] Push notifications

### Tích hợp AI thật
1. Đăng ký tài khoản tại [Groq](https://console.groq.com/)
2. Lấy API key
3. Cập nhật trong `application.properties`
4. Uncomment code trong `AiService.java`

## Kết luận

Dự án này đã thành công triển khai:
- ✅ WebSocket real-time communication
- ✅ JWT authentication
- ✅ Database persistence
- ✅ AI chatbot integration
- ✅ Modern web UI
- ✅ User management
- ✅ Message history

### Những gì đã học được
- **WebSocket mechanism:** Hiểu cách WebSocket hoạt động và ưu điểm so với polling
- **Spring Boot WebSocket:** Cách cấu hình và sử dụng STOMP
- **Real-time applications:** Xây dựng ứng dụng real-time với Spring Boot
- **Security:** JWT authentication và Spring Security
- **Database design:** Thiết kế schema cho chat application
- **Frontend integration:** Kết nối JavaScript với WebSocket

### Hướng phát triển
- Tối ưu hóa performance cho nhiều người dùng đồng thời
- Thêm tính năng group chat
- Tích hợp với các AI service khác
- Deploy lên cloud platform

---
