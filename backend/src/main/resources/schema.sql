-- ============================================
-- 物流系统数据库初始化脚本
-- 注意:需先确保 logistics_db 库已存在,或由 DBA 创建
-- ============================================
-- CREATE DATABASE IF NOT EXISTS logistics_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logistics_db;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 仓库表
CREATE TABLE IF NOT EXISTS warehouse (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    manager VARCHAR(50),
    phone VARCHAR(20),
    capacity INT DEFAULT 0,
    used INT DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 车辆表
CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_no VARCHAR(20) NOT NULL UNIQUE,
    type VARCHAR(30) NOT NULL,
    load_capacity DECIMAL(10,2),
    volume DECIMAL(10,2),
    driver_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'IDLE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 司机表
CREATE TABLE IF NOT EXISTS driver (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    id_card VARCHAR(30),
    license_no VARCHAR(50),
    license_type VARCHAR(10),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    sender_name VARCHAR(50) NOT NULL,
    sender_phone VARCHAR(20),
    sender_address VARCHAR(255),
    receiver_name VARCHAR(50) NOT NULL,
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(255),
    goods_name VARCHAR(100),
    goods_weight DECIMAL(10,2),
    goods_volume DECIMAL(10,2),
    quantity INT DEFAULT 1,
    freight DECIMAL(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    warehouse_id BIGINT,
    vehicle_id BIGINT,
    driver_id BIGINT,
    remark VARCHAR(500),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 物流轨迹表
CREATE TABLE IF NOT EXISTS tracking_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    location VARCHAR(255),
    description VARCHAR(500),
    operator VARCHAR(50),
    event_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- 初始数据
-- ============================================
-- 密码 admin/123456、user/123456 (BCrypt 加密)
INSERT INTO sys_user (username, password, real_name, phone, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', '13800000000', 'ADMIN'),
('user',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '操作员', '13800000001', 'USER');

INSERT INTO warehouse (code, name, address, manager, phone, capacity, used, status) VALUES
('WH001', '上海中心仓', '上海市浦东新区张江高科技园区科苑路88号', '张经理', '021-58888888', 10000, 3500, 'ACTIVE'),
('WH002', '北京分仓', '北京市朝阳区望京科技园A座', '李经理', '010-66666666', 8000, 1200, 'ACTIVE'),
('WH003', '广州南仓', '广州市黄埔区科学城开源大道11号', '王经理', '020-87777777', 12000, 9000, 'ACTIVE');

INSERT INTO driver (name, phone, id_card, license_no, license_type, status) VALUES
('赵刚', '13911111111', '110101198501010001', 'B12345001', 'B2', 'AVAILABLE'),
('钱伟', '13922222222', '110101198601010002', 'B12345002', 'B1', 'AVAILABLE'),
('孙磊', '13933333333', '110101198701010003', 'B12345003', 'A1', 'BUSY'),
('李强', '13944444444', '110101198801010004', 'B12345004', 'B2', 'AVAILABLE');

INSERT INTO vehicle (plate_no, type, load_capacity, volume, driver_id, status) VALUES
('沪A12345', '厢式货车', 5.00, 20.00, 1, 'IDLE'),
('京B23456', '平板车', 10.00, 0.00, 2, 'IDLE'),
('粤C34567', '冷藏车', 8.00, 25.00, 3, 'IN_TRANSIT'),
('沪D45678', '厢式货车', 3.00, 12.00, 4, 'IDLE');

INSERT INTO orders (order_no, sender_name, sender_phone, sender_address, receiver_name, receiver_phone, receiver_address, goods_name, goods_weight, goods_volume, quantity, freight, status, warehouse_id, vehicle_id, driver_id, remark) VALUES
('LG202607010001', '上海贸易公司', '13800100001', '上海市浦东新区张江路100号', '北京科技有限公司', '13800100002', '北京市海淀区中关村大街1号', '电子产品', 200.50, 1.20, 5, 850.00, 'IN_TRANSIT', 1, 1, 1, '小心轻放'),
('LG202607010002', '广州食品厂', '13800100003', '广州市天河区珠江路50号', '深圳商超', '13800100004', '深圳市南山区科技园南区', '休闲食品', 500.00, 3.00, 100, 1200.00, 'PENDING', 3, NULL, NULL, '常温运输'),
('LG202607010003', '北京建材市场', '13800100005', '北京市丰台区西三环南路', '上海装修公司', '13800100006', '上海市徐汇区虹桥路200号', '建材配件', 1500.00, 8.00, 20, 2500.00, 'DELIVERED', 2, 2, 2, '已签收');
