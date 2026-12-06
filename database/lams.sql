-- ===================== FILE: schema.sql =====================

-- =====================================================================
-- LAMS - Lab Alert Management System
-- schema.sql : tạo cơ sở dữ liệu, bảng, ràng buộc, chỉ mục, trigger, view
-- Môi trường: MySQL 8.0.16 trở lên (cần hỗ trợ CHECK), engine InnoDB, utf8mb4
-- =====================================================================

DROP DATABASE IF EXISTS lams;
CREATE DATABASE lams CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lams;

-- ---------------------------------------------------------------------
-- 1. users : tài khoản Quản trị viên và Kỹ thuật viên
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'TECHNICIAN') NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE (username),
    UNIQUE (email),

    CHECK (CHAR_LENGTH(username) >= 4),
    CHECK (username NOT LIKE '% %'),
    CHECK (CHAR_LENGTH(TRIM(full_name)) >= 1),
    CHECK (email LIKE '_%@_%._%'),
    CHECK (enabled IN (0, 1))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. rooms : phòng thực hành máy tính
-- ---------------------------------------------------------------------
CREATE TABLE rooms (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  code      VARCHAR(20)  NOT NULL,
  name      VARCHAR(100) NOT NULL,
  location  VARCHAR(255) NULL,
  note      TEXT         NULL,
  CONSTRAINT pk_rooms      PRIMARY KEY (id),
  CONSTRAINT uq_rooms_code UNIQUE (code),
  CONSTRAINT ck_rooms_code CHECK (CHAR_LENGTH(TRIM(code)) >= 1),
  CONSTRAINT ck_rooms_name CHECK (CHAR_LENGTH(TRIM(name)) >= 1)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. devices : thiết bị trong phòng máy
-- ---------------------------------------------------------------------
CREATE TABLE devices (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  code         VARCHAR(30)  NOT NULL,
  name         VARCHAR(100) NOT NULL,
  type         ENUM('COMPUTER','MONITOR','PROJECTOR','OTHER') NOT NULL,
  description  TEXT         NULL,
  status       ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  room_id      BIGINT       NOT NULL,
  CONSTRAINT pk_devices      PRIMARY KEY (id),
  CONSTRAINT uq_devices_code UNIQUE (code),
  CONSTRAINT ck_devices_code CHECK (CHAR_LENGTH(TRIM(code)) >= 1),
  CONSTRAINT ck_devices_name CHECK (CHAR_LENGTH(TRIM(name)) >= 1),
  CONSTRAINT fk_devices_room FOREIGN KEY (room_id) REFERENCES rooms (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_devices_room (room_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. qr_codes : mã QR của thiết bị (mỗi thiết bị tối đa một mã)
-- ---------------------------------------------------------------------
CREATE TABLE qr_codes (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  device_id   BIGINT   NOT NULL,
  qr_token    CHAR(36) NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_qr_codes        PRIMARY KEY (id),
  CONSTRAINT uq_qr_codes_device UNIQUE (device_id),
  CONSTRAINT uq_qr_codes_token  UNIQUE (qr_token),
  CONSTRAINT ck_qr_codes_token  CHECK (qr_token REGEXP '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$'),
  CONSTRAINT fk_qr_codes_device FOREIGN KEY (device_id) REFERENCES devices (id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. error_types : bảng loại lỗi (Admin và Kỹ thuật viên quản lý)
-- ---------------------------------------------------------------------
CREATE TABLE error_types (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  name         VARCHAR(100) NOT NULL,
  description  TEXT         NULL,
  visible      TINYINT(1)   NOT NULL DEFAULT 1,
  CONSTRAINT pk_error_types      PRIMARY KEY (id),
  CONSTRAINT uq_error_types_name UNIQUE (name),
  CONSTRAINT ck_error_types_name    CHECK (CHAR_LENGTH(TRIM(name)) >= 1),
  CONSTRAINT ck_error_types_visible CHECK (visible IN (0, 1))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6. incidents : báo cáo sự cố
--    Trạng thái: NEW (Mới) -> IN_PROGRESS (Đang xử lý) -> COMPLETED (Đã hoàn thành)
-- ---------------------------------------------------------------------
CREATE TABLE incidents (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  device_id      BIGINT        NOT NULL,
  error_type_id  BIGINT        NOT NULL,
  description    VARCHAR(1000) NOT NULL,
  reporter_name  VARCHAR(100)  NULL,
  contact        VARCHAR(100)  NULL,
  status         ENUM('NEW','IN_PROGRESS','COMPLETED') NOT NULL DEFAULT 'NEW',
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  received_by    BIGINT        NULL,
  received_at    DATETIME      NULL,
  completed_at   DATETIME      NULL,
  CONSTRAINT pk_incidents PRIMARY KEY (id),
  CONSTRAINT ck_incidents_description CHECK (CHAR_LENGTH(TRIM(description)) BETWEEN 10 AND 1000),
  CONSTRAINT ck_incidents_status_data CHECK (
       (status = 'NEW'         AND received_by IS NULL     AND received_at IS NULL     AND completed_at IS NULL)
    OR (status = 'IN_PROGRESS' AND received_by IS NOT NULL AND received_at IS NOT NULL AND completed_at IS NULL)
    OR (status = 'COMPLETED'   AND received_by IS NOT NULL AND received_at IS NOT NULL AND completed_at IS NOT NULL)),
  CONSTRAINT ck_incidents_time_received  CHECK (received_at  IS NULL OR received_at  >= created_at),
  CONSTRAINT ck_incidents_time_completed CHECK (completed_at IS NULL OR completed_at >= received_at),
  CONSTRAINT fk_incidents_device     FOREIGN KEY (device_id)     REFERENCES devices (id)     ON DELETE RESTRICT,
  CONSTRAINT fk_incidents_error_type FOREIGN KEY (error_type_id) REFERENCES error_types (id) ON DELETE RESTRICT,
  CONSTRAINT fk_incidents_received_by FOREIGN KEY (received_by)  REFERENCES users (id)       ON DELETE RESTRICT,
  INDEX idx_incidents_device_created (device_id, created_at),
  INDEX idx_incidents_status_created (status, created_at),
  INDEX idx_incidents_created        (created_at),
  INDEX idx_incidents_error_type     (error_type_id),
  INDEX idx_incidents_received_by    (received_by)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 7. repair_notes : ghi chú xử lý / kết quả sửa chữa
-- ---------------------------------------------------------------------
CREATE TABLE repair_notes (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  incident_id  BIGINT        NOT NULL,
  user_id      BIGINT        NOT NULL,
  content      VARCHAR(1000) NOT NULL,
  created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_repair_notes PRIMARY KEY (id),
  CONSTRAINT ck_repair_notes_content CHECK (CHAR_LENGTH(TRIM(content)) >= 1),
  CONSTRAINT fk_repair_notes_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
  CONSTRAINT fk_repair_notes_user     FOREIGN KEY (user_id)     REFERENCES users (id)     ON DELETE RESTRICT,
  INDEX idx_repair_notes_incident_created (incident_id, created_at),
  INDEX idx_repair_notes_user (user_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 8. Trigger : các quy tắc nghiệp vụ liên quan nhiều bảng
-- ---------------------------------------------------------------------
DELIMITER $$

-- Người tiếp nhận sự cố phải là Kỹ thuật viên đang hoạt động
CREATE TRIGGER trg_incidents_bi BEFORE INSERT ON incidents
FOR EACH ROW
BEGIN
  IF NEW.received_by IS NOT NULL
     AND NOT EXISTS (SELECT 1 FROM users u WHERE u.id = NEW.received_by AND u.role = 'TECHNICIAN' AND u.enabled = 1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Người tiếp nhận phải là kỹ thuật viên đang hoạt động';
  END IF;
END$$

-- Chuyển trạng thái đúng thứ tự; sự cố đã hoàn thành không đổi trạng thái nữa
CREATE TRIGGER trg_incidents_bu BEFORE UPDATE ON incidents
FOR EACH ROW
BEGIN
  IF NEW.status <> OLD.status THEN
    IF NOT ((OLD.status = 'NEW' AND NEW.status = 'IN_PROGRESS')
         OR (OLD.status = 'IN_PROGRESS' AND NEW.status = 'COMPLETED')) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Chuyển trạng thái không hợp lệ: phải theo thứ tự Mới, Đang xử lý, Đã hoàn thành';
    END IF;
  END IF;
  IF NEW.received_by IS NOT NULL AND NOT (NEW.received_by <=> OLD.received_by)
     AND NOT EXISTS (SELECT 1 FROM users u WHERE u.id = NEW.received_by AND u.role = 'TECHNICIAN' AND u.enabled = 1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Người tiếp nhận phải là kỹ thuật viên đang hoạt động';
  END IF;
END$$

-- Chỉ Kỹ thuật viên đang hoạt động được ghi chú sửa chữa
CREATE TRIGGER trg_repair_notes_bi BEFORE INSERT ON repair_notes
FOR EACH ROW
BEGIN
  IF NOT EXISTS (SELECT 1 FROM users u WHERE u.id = NEW.user_id AND u.role = 'TECHNICIAN' AND u.enabled = 1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Chỉ kỹ thuật viên đang hoạt động mới được ghi chú sửa chữa';
  END IF;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 9. View : thông tin sự cố đầy đủ (dùng cho danh sách và chi tiết sự cố)
-- ---------------------------------------------------------------------
CREATE VIEW v_incident_detail AS
SELECT i.id            AS incident_id,
       i.created_at,
       i.status,
       d.code          AS device_code,
       d.name          AS device_name,
       r.code          AS room_code,
       r.name          AS room_name,
       e.name          AS error_type,
       i.description,
       i.reporter_name,
       i.contact,
       u.full_name     AS received_by_name,
       i.received_at,
       i.completed_at
FROM incidents i
JOIN devices d      ON d.id = i.device_id
JOIN rooms r        ON r.id = d.room_id
JOIN error_types e  ON e.id = i.error_type_id
LEFT JOIN users u   ON u.id = i.received_by;

-- ---------------------------------------------------------------------
-- 10. Tài khoản MySQL riêng cho ứng dụng (đổi mật khẩu khi triển khai thật)
-- ---------------------------------------------------------------------
-- CREATE USER 'lams_user'@'localhost' IDENTIFIED BY '<mat_khau_manh>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON lams.* TO 'lams_user'@'localhost';


-- ===================== FILE: data.sql =====================

-- =====================================================================
-- LAMS - data.sql : dữ liệu mẫu để kiểm thử (chạy sau schema.sql)
-- Thời gian dùng NOW() - INTERVAL n DAY nên cảnh báo luôn đúng ở thời điểm chạy.
-- Tài khoản mẫu: admin01 / Admin@123 ; ktv01, ktv02 / Ktv@12345 (mật khẩu đã băm BCrypt)
-- =====================================================================
USE lams;
SET NAMES utf8mb4;

-- 1. Tài khoản (id 1..4)
INSERT INTO users (username, password_hash, full_name, email, role, enabled) VALUES
('admin01', '$2a$10$zA65CSetKr.XVPNQYOhjJOPN1CHGRJ.DR3t6xVgi6SHb.qaSauLoS', 'Quản trị hệ thống', 'admin@lams.local', 'ADMIN',      1),
('ktv01',   '$2a$10$GF68mPnq5iyqj4Lgv9bFW.uN8SIfuBRAHg7b6hhOofbwy.OnGqigG', 'Nguyễn Văn An',     'ktv01@lams.local', 'TECHNICIAN', 1),
('ktv02',   '$2a$10$02iaqpR.KXFEIsrqbXLoD..6e22i29KNHd9Jys2ueVaOAP1Or6wr.', 'Trần Thị Bình',     'ktv02@lams.local', 'TECHNICIAN', 1),
('ktv03',   '$2a$10$02iaqpR.KXFEIsrqbXLoD..6e22i29KNHd9Jys2ueVaOAP1Or6wr.', 'Lê Minh Cường',     'ktv03@lams.local', 'TECHNICIAN', 0);

-- 2. Phòng máy (id 1..3)
INSERT INTO rooms (code, name, location, note) VALUES
('A101', 'Phòng thực hành A101', 'Tòa A, tầng 1', 'Phòng thực hành lập trình'),
('A102', 'Phòng thực hành A102', 'Tòa A, tầng 1', NULL),
('B201', 'Phòng thực hành B201', 'Tòa B, tầng 2', 'Phòng thực hành mạng máy tính');

-- 3. Thiết bị (id 1..12)
INSERT INTO devices (code, name, type, description, status, room_id) VALUES
('PC-A101-01',  'Máy tính số 01',   'COMPUTER',  'Core i5, RAM 8GB, SSD 256GB', 'ACTIVE', 1),
('PC-A101-02',  'Máy tính số 02',   'COMPUTER',  'Core i5, RAM 8GB, SSD 256GB', 'ACTIVE', 1),
('PC-A101-03',  'Máy tính số 03',   'COMPUTER',  'Core i5, RAM 8GB, SSD 256GB', 'ACTIVE', 1),
('PC-A101-04',  'Máy tính số 04',   'COMPUTER',  'Core i5, RAM 8GB, SSD 256GB', 'ACTIVE', 1),
('PC-A101-05',  'Máy tính số 05',   'COMPUTER',  'Core i5, RAM 8GB, SSD 256GB', 'ACTIVE', 1),
('PRJ-A101',    'Máy chiếu phòng A101', 'PROJECTOR', NULL,                      'ACTIVE', 1),
('PC-A102-01',  'Máy tính số 01',   'COMPUTER',  'Core i3, RAM 4GB, HDD 500GB', 'ACTIVE', 2),
('PC-A102-02',  'Máy tính số 02',   'COMPUTER',  'Core i3, RAM 4GB, HDD 500GB', 'ACTIVE', 2),
('PC-A102-03',  'Máy tính số 03',   'COMPUTER',  'Core i3, RAM 4GB, HDD 500GB', 'ACTIVE', 2),
('PC-B201-01',  'Máy tính số 01',   'COMPUTER',  'Core i5, RAM 16GB, SSD 512GB', 'ACTIVE', 3),
('PC-B201-02',  'Máy tính số 02',   'COMPUTER',  'Core i5, RAM 16GB, SSD 512GB', 'ACTIVE', 3),
('MON-B201-01', 'Màn hình số 01',   'MONITOR',   'Màn hình 24 inch',            'ACTIVE', 3);

-- 4. Mã QR: mỗi thiết bị một mã, riêng máy chiếu PRJ-A101 chưa tạo mã (quan hệ 0..1)
INSERT INTO qr_codes (device_id, qr_token)
SELECT id, UUID() FROM devices WHERE code <> 'PRJ-A101';

-- 5. Loại lỗi (id 1..7); loại 7 đã bị ẩn nhưng vẫn được báo cáo cũ sử dụng
INSERT INTO error_types (name, description, visible) VALUES
('Không khởi động được',        'Máy không lên nguồn hoặc không vào được hệ điều hành', 1),
('Màn hình không hiển thị',     'Màn hình đen, nhấp nháy hoặc không có tín hiệu',       1),
('Bàn phím hoặc chuột hỏng',    'Bàn phím, chuột không hoạt động hoặc hoạt động sai',   1),
('Mất kết nối mạng',            'Máy không truy cập được mạng nội bộ hoặc Internet',    1),
('Phần mềm bị lỗi',             'Phần mềm không mở được hoặc báo lỗi khi chạy',         1),
('Máy chạy chậm hoặc bị treo',  'Máy phản hồi chậm, đơ hoặc tự khởi động lại',          1),
('Lỗi âm thanh',                'Đã ẩn: phòng máy không còn trang bị loa',              0);

-- 6. Báo cáo sự cố (id 1..16)
INSERT INTO incidents (device_id, error_type_id, description, reporter_name, contact, status, created_at, received_by, received_at, completed_at) VALUES
-- Máy PC-A101-05: 4 sự cố trong 30 ngày  => thiết bị bị cảnh báo
(5, 1, 'Máy bật không lên, đèn nguồn không sáng.',                       'Sinh viên lớp CNTT1', '0912345678',          'COMPLETED',   NOW() - INTERVAL 25 DAY, 2, NOW() - INTERVAL 25 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 24 DAY),
(5, 6, 'Máy chạy rất chậm và thường xuyên bị treo khi mở phần mềm.',      NULL,                  NULL,                  'COMPLETED',   NOW() - INTERVAL 18 DAY, 3, NOW() - INTERVAL 18 DAY + INTERVAL 3 HOUR, NOW() - INTERVAL 16 DAY),
(5, 2, 'Màn hình bị nhấp nháy rồi tắt hẳn sau vài phút sử dụng.',         'Trần Văn B',          'tranvanb@example.com','COMPLETED',   NOW() - INTERVAL 9 DAY,  2, NOW() - INTERVAL 9 DAY + INTERVAL 1 HOUR,  NOW() - INTERVAL 8 DAY),
(5, 1, 'Máy không khởi động được, quạt quay nhưng không lên hình.',       NULL,                  NULL,                  'NEW',         NOW() - INTERVAL 2 DAY,  NULL, NULL, NULL),
-- Máy PC-A102-02: đúng 3 sự cố trong 30 ngày => thiết bị bị cảnh báo (sát ngưỡng)
(8, 4, 'Máy mất kết nối mạng, biểu tượng mạng báo lỗi.',                  'Lê Thị C',            '0987654321',          'COMPLETED',   NOW() - INTERVAL 28 DAY, 3, NOW() - INTERVAL 28 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 25 DAY),
(8, 5, 'Phần mềm lập trình không mở được, báo lỗi thiếu thư viện.',       NULL,                  NULL,                  'COMPLETED',   NOW() - INTERVAL 12 DAY, 2, NOW() - INTERVAL 12 DAY + INTERVAL 4 HOUR, NOW() - INTERVAL 11 DAY),
(8, 3, 'Bàn phím bị liệt một số phím, không gõ được chữ.',                'Phạm Văn D',          NULL,                  'IN_PROGRESS', NOW() - INTERVAL 4 DAY,  3, NOW() - INTERVAL 4 DAY + INTERVAL 2 HOUR, NULL),
-- Máy PC-A101-03: 2 sự cố trong 30 ngày + 1 sự cố cũ (45 ngày) => KHÔNG bị cảnh báo
(3, 3, 'Chuột bị đơ, không di chuyển được con trỏ trên màn hình.',        NULL,                  NULL,                  'COMPLETED',   NOW() - INTERVAL 45 DAY, 2, NOW() - INTERVAL 45 DAY + INTERVAL 1 HOUR, NOW() - INTERVAL 44 DAY),
(3, 4, 'Máy không vào được mạng của trường, các máy khác vẫn bình thường.','Nguyễn Văn E',      '0909123456',          'COMPLETED',   NOW() - INTERVAL 10 DAY, 3, NOW() - INTERVAL 10 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 8 DAY),
(3, 6, 'Máy treo liên tục khi mở trình duyệt và phần mềm cùng lúc.',      NULL,                  NULL,                  'NEW',         NOW() - INTERVAL 3 DAY,  NULL, NULL, NULL),
-- Các thiết bị khác
(1, 2,  'Màn hình không hiển thị, đèn báo nguồn màu cam.',                NULL,                  NULL,                  'NEW',         NOW() - INTERVAL 6 DAY,  NULL, NULL, NULL),
(2, 5,  'Hệ điều hành báo lỗi khi đăng nhập tài khoản sinh viên.',        'Hoàng Thị F',         'hoangf@example.com',  'COMPLETED',   NOW() - INTERVAL 15 DAY, 2, NOW() - INTERVAL 15 DAY + INTERVAL 3 HOUR, NOW() - INTERVAL 14 DAY),
(7, 1,  'Bấm nút nguồn nhưng máy không có phản ứng gì.',                  'Sinh viên lớp CNTT2', NULL,                  'NEW',         NOW() - INTERVAL 1 DAY,  NULL, NULL, NULL),
(10, 4, 'Máy mất mạng, đã thử cắm lại dây nhưng vẫn không được.',         NULL,                  NULL,                  'IN_PROGRESS', NOW() - INTERVAL 7 DAY,  2, NOW() - INTERVAL 7 DAY + INTERVAL 5 HOUR, NULL),
(12, 2, 'Màn hình bị sọc ngang, khó nhìn nội dung hiển thị.',             NULL,                  NULL,                  'COMPLETED',   NOW() - INTERVAL 20 DAY, 3, NOW() - INTERVAL 20 DAY + INTERVAL 2 HOUR, NOW() - INTERVAL 16 DAY),
(11, 7, 'Loa không phát ra âm thanh khi mở video bài giảng.',             NULL,                  NULL,                  'COMPLETED',   NOW() - INTERVAL 60 DAY, 2, NOW() - INTERVAL 60 DAY + INTERVAL 1 HOUR, NOW() - INTERVAL 59 DAY);

-- 7. Ghi chú sửa chữa: ghi chú đầu sau khi tiếp nhận, ghi chú kết quả trước khi hoàn thành
INSERT INTO repair_notes (incident_id, user_id, content, created_at)
SELECT id, received_by, 'Kiểm tra nguồn điện, phát hiện bộ nguồn bị hỏng.',            received_at + INTERVAL 1 HOUR  FROM incidents WHERE id = 1 UNION ALL
SELECT id, received_by, 'Đã thay bộ nguồn mới, máy khởi động bình thường.',             completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 1 UNION ALL
SELECT id, received_by, 'Dọn bộ nhớ và quét virus nhưng máy vẫn chậm.',                 received_at + INTERVAL 1 HOUR  FROM incidents WHERE id = 2 UNION ALL
SELECT id, received_by, 'Đã nâng cấp RAM từ 4GB lên 8GB, máy chạy ổn định.',            completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 2 UNION ALL
SELECT id, received_by, 'Đã thay cáp tín hiệu màn hình, hiển thị bình thường.',         completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 3 UNION ALL
SELECT id, received_by, 'Kiểm tra dây mạng và cổng switch.',                            received_at + INTERVAL 1 HOUR  FROM incidents WHERE id = 5 UNION ALL
SELECT id, received_by, 'Đã thay dây mạng mới, kết nối lại bình thường.',               completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 5 UNION ALL
SELECT id, received_by, 'Cài lại thư viện còn thiếu, phần mềm chạy bình thường.',       completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 6 UNION ALL
SELECT id, received_by, 'Đã nhận bàn phím thay thế, đang chờ kiểm tra trước khi lắp.',  received_at + INTERVAL 1 HOUR  FROM incidents WHERE id = 7 UNION ALL
SELECT id, received_by, 'Đã thay chuột mới.',                                           completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 8 UNION ALL
SELECT id, received_by, 'Đặt lại địa chỉ IP, máy vào mạng bình thường.',                completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 9 UNION ALL
SELECT id, received_by, 'Đã cập nhật lại hồ sơ người dùng, đăng nhập được.',            completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 12 UNION ALL
SELECT id, received_by, 'Đang kiểm tra card mạng của máy.',                             received_at + INTERVAL 1 HOUR  FROM incidents WHERE id = 14 UNION ALL
SELECT id, received_by, 'Đã thay màn hình mới.',                                        completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 15 UNION ALL
SELECT id, received_by, 'Phòng B201 không còn trang bị loa, đóng sự cố.',               completed_at - INTERVAL 30 MINUTE FROM incidents WHERE id = 16;
