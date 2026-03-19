-- ============================================================
-- 基于SpringBoot的智慧停车场管理系统 - 数据库表结构
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 使用说明: 先执行 init_database.sql 创建数据库，再执行本文件
-- ============================================================

SET NAMES utf8mb4;

-- 若已通过 init_database.sql 创建并选中数据库，可注释下一行
USE `parking_management`;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户与权限模块
-- ----------------------------

-- 系统用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称/姓名',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID(小程序/H5登录)',
    `unionid` VARCHAR(64) DEFAULT NULL COMMENT '微信UnionID',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1正常',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码(如: SUPER_ADMIN, ADMIN, USER)',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 用户绑定车牌表(车主可绑定多块车牌)
DROP TABLE IF EXISTS `user_vehicle`;
CREATE TABLE `user_vehicle` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认: 0否 1是',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_plate_number` (`plate_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户绑定车牌表';

-- ----------------------------
-- 2. 车位分区与车位模块
-- ----------------------------

-- 车位分区表(A区、B区、负一层等)
DROP TABLE IF EXISTS `parking_zone`;
CREATE TABLE `parking_zone` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `zone_name` VARCHAR(50) NOT NULL COMMENT '分区名称',
    `zone_code` VARCHAR(20) NOT NULL COMMENT '分区编码(如A,B,F1)',
    `total_spaces` INT NOT NULL DEFAULT 0 COMMENT '总车位数',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_zone_code` (`zone_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位分区表';

-- 车位表
DROP TABLE IF EXISTS `parking_space`;
CREATE TABLE `parking_space` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `zone_id` BIGINT NOT NULL COMMENT '分区ID',
    `space_code` VARCHAR(30) NOT NULL COMMENT '车位编号(如A-001)',
    `space_number` INT NOT NULL COMMENT '车位序号(分区内)',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0空闲 1占用 2维护 3预约锁定',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_zone_space` (`zone_id`, `space_code`),
    KEY `idx_zone_id` (`zone_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位表';

-- ----------------------------
-- 3. 计费规则模块
-- ----------------------------

-- 计费规则表(按小时/按次/分段等)
DROP TABLE IF EXISTS `billing_rule`;
CREATE TABLE `billing_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `rule_type` TINYINT NOT NULL COMMENT '类型: 1按小时 2按次 3日夜不同价 4高峰期分段',
    `base_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '基础价格/首小时价格(元)',
    `unit_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单位价格(元/小时或元/次)',
    `free_minutes` INT NOT NULL DEFAULT 0 COMMENT '免费时长(分钟)',
    `max_daily_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '单日封顶金额(元),NULL表示不封顶',
    `peak_start_time` TIME DEFAULT NULL COMMENT '高峰期开始时间(分段计费用)',
    `peak_end_time` TIME DEFAULT NULL COMMENT '高峰期结束时间',
    `peak_unit_price` DECIMAL(10,2) DEFAULT NULL COMMENT '高峰期单价(元)',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认规则: 0否 1是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_rule_type` (`rule_type`),
    KEY `idx_is_default` (`is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计费规则表';

-- ----------------------------
-- 4. 预约与月卡模块
-- ----------------------------

-- 车位预约表
DROP TABLE IF EXISTS `parking_reservation`;
CREATE TABLE `parking_reservation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '预约车牌号',
    `zone_id` BIGINT NOT NULL COMMENT '分区ID',
    `space_id` BIGINT DEFAULT NULL COMMENT '分配的车位ID(可为空,入场时分配)',
    `reserved_start_time` DATETIME NOT NULL COMMENT '预约入场时间',
    `reserved_end_time` DATETIME NOT NULL COMMENT '预约结束时间',
    `deposit_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '预约保证金(元)',
    `deposit_paid` TINYINT NOT NULL DEFAULT 0 COMMENT '保证金是否已支付: 0未支付 1已支付',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0待入场 1已入场 2已取消 3已过期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_zone_id` (`zone_id`),
    KEY `idx_space_id` (`space_id`),
    KEY `idx_reserved_time` (`reserved_start_time`, `reserved_end_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位预约表';

-- 月卡套餐表
DROP TABLE IF EXISTS `monthly_card_type`;
CREATE TABLE `monthly_card_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `card_name` VARCHAR(50) NOT NULL COMMENT '套餐名称(如包月、包年)',
    `card_type` TINYINT NOT NULL COMMENT '类型: 1月卡 2季卡 3年卡',
    `duration_days` INT NOT NULL COMMENT '有效天数',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格(元)',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0下架 1上架',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='月卡套餐表';

-- 用户月卡表(用户购买的月卡,绑定车牌)
DROP TABLE IF EXISTS `user_monthly_card`;
CREATE TABLE `user_monthly_card` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `card_type_id` BIGINT NOT NULL COMMENT '月卡套餐ID',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '绑定车牌号',
    `start_time` DATETIME NOT NULL COMMENT '生效开始时间',
    `end_time` DATETIME NOT NULL COMMENT '生效结束时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0已过期 1有效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_plate_number` (`plate_number`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户月卡表';

-- ----------------------------
-- 5. 车辆进出场与订单模块
-- ----------------------------

-- 车辆入场记录表
DROP TABLE IF EXISTS `parking_entry_record`;
CREATE TABLE `parking_entry_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `zone_id` BIGINT NOT NULL COMMENT '分区ID',
    `space_id` BIGINT NOT NULL COMMENT '车位ID',
    `entry_time` DATETIME NOT NULL COMMENT '入场时间',
    `entry_type` TINYINT NOT NULL COMMENT '入场类型: 0临时车 1预约车 2月卡',
    `reservation_id` BIGINT DEFAULT NULL COMMENT '预约ID(预约车时关联)',
    `monthly_card_id` BIGINT DEFAULT NULL COMMENT '月卡ID(月卡车时关联)',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(已登录用户)',
    `exit_time` DATETIME DEFAULT NULL COMMENT '出场时间(NULL表示未出场)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_plate_number` (`plate_number`),
    KEY `idx_zone_id` (`zone_id`),
    KEY `idx_space_id` (`space_id`),
    KEY `idx_entry_time` (`entry_time`),
    KEY `idx_exit_time` (`exit_time`),
    KEY `idx_entry_type` (`entry_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆入场记录表';

-- 停车订单表(出场时生成计费订单)
DROP TABLE IF EXISTS `parking_order`;
CREATE TABLE `parking_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `entry_record_id` BIGINT NOT NULL COMMENT '入场记录ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(临时车可能为空)',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `zone_id` BIGINT NOT NULL COMMENT '分区ID',
    `space_id` BIGINT NOT NULL COMMENT '车位ID',
    `entry_time` DATETIME NOT NULL COMMENT '入场时间',
    `exit_time` DATETIME NOT NULL COMMENT '出场时间',
    `duration_minutes` INT NOT NULL COMMENT '停车时长(分钟)',
    `billing_rule_id` BIGINT DEFAULT NULL COMMENT '计费规则ID',
    `original_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '原价(元)',
    `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额(元)',
    `coupon_id` BIGINT DEFAULT NULL COMMENT '使用的优惠券ID',
    `final_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额(元)',
    `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态: 0未支付 1已支付 2已退款 3已取消',
    `pay_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式: CASH/WECHAT/ALIPAY',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方支付流水号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    UNIQUE KEY `uk_entry_record_id` (`entry_record_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_plate_number` (`plate_number`),
    KEY `idx_pay_status` (`pay_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='停车订单表';

-- ----------------------------
-- 6. 优惠券模块
-- ----------------------------

-- 优惠券表
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `coupon_name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `coupon_type` TINYINT NOT NULL COMMENT '类型: 1满减 2折扣',
    `min_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '最低消费金额(元,满减用)',
    `discount_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '减免金额(元,满减)',
    `discount_rate` DECIMAL(5,2) DEFAULT NULL COMMENT '折扣率(如8.5表示85折)',
    `total_count` INT NOT NULL DEFAULT 0 COMMENT '发放总量',
    `received_count` INT NOT NULL DEFAULT 0 COMMENT '已领取数量',
    `used_count` INT NOT NULL DEFAULT 0 COMMENT '已使用数量',
    `start_time` DATETIME NOT NULL COMMENT '有效开始时间',
    `end_time` DATETIME NOT NULL COMMENT '有效结束时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 用户优惠券表
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '使用的订单ID',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0未使用 1已使用 2已过期',
    `receive_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- ----------------------------
-- 7. 黑名单与支付流水
-- ----------------------------

-- 黑名单表(恶意占用/欠费车辆禁止入场)
DROP TABLE IF EXISTS `blacklist`;
CREATE TABLE `blacklist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `reason` VARCHAR(200) DEFAULT NULL COMMENT '加入原因',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0已解除 1生效中',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_plate_number` (`plate_number`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='黑名单表';

-- 支付流水表(记录支付回调等)
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额(元)',
    `pay_type` VARCHAR(20) NOT NULL COMMENT '支付方式: WECHAT/ALIPAY/CASH',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方交易号',
    `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0处理中 1成功 2失败',
    `callback_content` TEXT COMMENT '支付回调原始内容(JSON)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_transaction_id` (`transaction_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

-- ----------------------------
-- 8. 操作日志(关键操作记录)
-- ----------------------------

DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '模块(如入场/出场/收费规则)',
    `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `request_param` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 初始化数据(可选)
-- ============================================================

-- 初始化角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('超级管理员', 'SUPER_ADMIN', '系统管理员，负责基础数据配置、人员管理、财务报表、系统运维', 1),
('停车场管理员', 'ADMIN', '岗亭值班员，负责现场车辆放行、异常订单、实时车位', 2),
('普通用户', 'USER', '车主，小程序/H5端预约、缴费、查看记录', 3);

-- 初始化默认计费规则(示例: 首小时5元，后续2元/小时，免费15分钟)
INSERT INTO `billing_rule` (`rule_name`, `rule_type`, `base_price`, `unit_price`, `free_minutes`, `is_default`, `status`) VALUES
('默认按小时计费', 1, 5.00, 2.00, 15, 1, 1);
