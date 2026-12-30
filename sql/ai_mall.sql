-- ============================================================
-- AI 智选电商商城数据库初始化脚本（MySQL 8.0+）
-- 说明：基于苍穹外卖数据模型全面升级为电商领域模型，并新增 RAG 知识库表
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ai_mall` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ai_mall`;

-- 1. 商家后台运营人员表（原 employee）
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(32) NOT NULL COMMENT '运营人员姓名',
  `username` VARCHAR(32) NOT NULL COMMENT '登录用户名（唯一）',
  `password` VARCHAR(64) NOT NULL COMMENT 'MD5 加密密码',
  `phone` VARCHAR(16) NOT NULL COMMENT '联系手机号',
  `sex` VARCHAR(2) DEFAULT '1' COMMENT '性别：1男 0女',
  `id_number` VARCHAR(32) DEFAULT NULL COMMENT '证件号码',
  `status` INT NOT NULL DEFAULT 1 COMMENT '账号状态：1启用 0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `update_user` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家后台运营人员表';

-- 2. 商品类目表（原 category）
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` INT NOT NULL COMMENT '类目类型：1普通商品类目 2组合套装类目',
  `name` VARCHAR(32) NOT NULL COMMENT '类目名称',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '排序权重（越小越靠前）',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `update_user` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城商品类目表';

-- 3. 电商商品 SPU 表（原 dish，扩展品牌、副标题、库存与销量）
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(64) NOT NULL COMMENT '商品名称',
  `category_id` BIGINT NOT NULL COMMENT '所属类目ID',
  `brand` VARCHAR(32) DEFAULT NULL COMMENT '品牌名称',
  `subtitle` VARCHAR(128) DEFAULT NULL COMMENT '商品副标题/卖点摘要',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '销售价格（元）',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '可售库存数量',
  `sales` INT NOT NULL DEFAULT 0 COMMENT '累计销量',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '商品主图URL',
  `description` TEXT COMMENT '商品详细描述（同时用于构建 Spring AI RAG 商品知识）',
  `status` INT NOT NULL DEFAULT 1 COMMENT '上架状态：1在售 0下架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `update_user` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_name` (`name`),
  KEY `idx_product_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电商商品SPU表';

-- 4. 商品可选规格属性表（原 dish_flavor）
DROP TABLE IF EXISTS `product_spec`;
CREATE TABLE `product_spec` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规格ID',
  `product_id` BIGINT NOT NULL COMMENT '关联商品ID',
  `name` VARCHAR(32) NOT NULL COMMENT '规格名称（如颜色、内存、轴体）',
  `value` VARCHAR(255) NOT NULL COMMENT '规格可选值 JSON 数组',
  PRIMARY KEY (`id`),
  KEY `idx_spec_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格属性表';

-- 5. 组合套装表（原 setmeal，扩展库存与销量）
DROP TABLE IF EXISTS `bundle`;
CREATE TABLE `bundle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '套装ID',
  `category_id` BIGINT NOT NULL COMMENT '所属套装类目ID',
  `name` VARCHAR(64) NOT NULL COMMENT '组合套装名称',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '套装优惠价（元）',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '套装库存',
  `sales` INT NOT NULL DEFAULT 0 COMMENT '累计销量',
  `status` INT NOT NULL DEFAULT 1 COMMENT '上架状态：1在售 0下架',
  `description` VARCHAR(512) DEFAULT NULL COMMENT '套装说明',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '套装主图URL',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `update_user` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bundle_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电商组合套装表';

-- 6. 组合套装-商品关联表（原 setmeal_dish）
DROP TABLE IF EXISTS `bundle_product`;
CREATE TABLE `bundle_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `bundle_id` BIGINT NOT NULL COMMENT '套装ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `name` VARCHAR(64) NOT NULL COMMENT '商品名称快照',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '商品原价快照',
  `copies` INT NOT NULL DEFAULT 1 COMMENT '套装包含件数',
  PRIMARY KEY (`id`),
  KEY `idx_bp_bundle` (`bundle_id`),
  KEY `idx_bp_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组合套装商品关联表';

-- 7. 客户端会员表（原 user）
DROP TABLE IF EXISTS `mall_user`;
CREATE TABLE `mall_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会员ID',
  `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID或手机号标识',
  `name` VARCHAR(32) DEFAULT NULL COMMENT '会员昵称',
  `phone` VARCHAR(16) DEFAULT NULL COMMENT '绑定手机号',
  `sex` VARCHAR(2) DEFAULT NULL COMMENT '性别',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户端会员表';

-- 8. 会员收货地址簿表（复用 address_book）
DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` BIGINT NOT NULL COMMENT '会员ID',
  `consignee` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `sex` VARCHAR(2) DEFAULT '1' COMMENT '性别：1先生 0女士',
  `phone` VARCHAR(16) NOT NULL COMMENT '收货手机号',
  `province_code` VARCHAR(12) DEFAULT NULL COMMENT '省级编码',
  `province_name` VARCHAR(32) DEFAULT NULL COMMENT '省级名称',
  `city_code` VARCHAR(12) DEFAULT NULL COMMENT '市级编码',
  `city_name` VARCHAR(32) DEFAULT NULL COMMENT '市级名称',
  `district_code` VARCHAR(12) DEFAULT NULL COMMENT '区县编码',
  `district_name` VARCHAR(32) DEFAULT NULL COMMENT '区县名称',
  `detail` VARCHAR(200) NOT NULL COMMENT '详细街道地址',
  `label` VARCHAR(32) DEFAULT NULL COMMENT '标签（家/公司/学校）',
  `is_default` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认地址：1是 0否',
  PRIMARY KEY (`id`),
  KEY `idx_addr_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址簿表';

-- 9. 购物车表（原 shopping_cart）
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(64) NOT NULL COMMENT '商品或套装名称',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片URL',
  `user_id` BIGINT NOT NULL COMMENT '会员ID',
  `product_id` BIGINT DEFAULT NULL COMMENT '商品ID',
  `bundle_id` BIGINT DEFAULT NULL COMMENT '组合套装ID',
  `product_spec` VARCHAR(100) DEFAULT NULL COMMENT '所选规格',
  `number` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `amount` DECIMAL(10, 2) NOT NULL COMMENT '单价快照',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加购时间',
  PRIMARY KEY (`id`),
  KEY `idx_cart_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城购物车表';

-- 10. 电商订单主表（改造自 orders，支持物流单号与运费）
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `number` VARCHAR(50) NOT NULL COMMENT '唯一业务订单号',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1待付款 2待发货 3已发货 4已完成 5已取消 6售后退款',
  `user_id` BIGINT NOT NULL COMMENT '下单会员ID',
  `address_book_id` BIGINT NOT NULL COMMENT '收货地址ID',
  `order_time` DATETIME NOT NULL COMMENT '下单时间',
  `checkout_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `pay_method` INT NOT NULL DEFAULT 1 COMMENT '支付方式：1微信 2支付宝 3余额模拟',
  `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0未支付 1已支付 2已退款',
  `amount` DECIMAL(10, 2) NOT NULL COMMENT '实付总金额（元）',
  `freight_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '运费金额（元）',
  `remark` VARCHAR(200) DEFAULT NULL COMMENT '买家备注',
  `phone` VARCHAR(16) DEFAULT NULL COMMENT '收货人手机号',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '完整收货地址快照',
  `user_name` VARCHAR(32) DEFAULT NULL COMMENT '下单会员昵称',
  `consignee` VARCHAR(32) DEFAULT NULL COMMENT '收货人姓名',
  `shipping_company` VARCHAR(64) DEFAULT NULL COMMENT '快递公司名称',
  `shipping_no` VARCHAR(64) DEFAULT NULL COMMENT '物流运单号',
  `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
  `complete_time` DATETIME DEFAULT NULL COMMENT '确认收货/完成时间',
  `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消或退款原因',
  `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_number` (`number`),
  KEY `idx_order_user` (`user_id`),
  KEY `idx_order_status_time` (`status`, `order_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电商订单主表';

-- 11. 电商订单商品明细表（原 order_detail）
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(64) NOT NULL COMMENT '商品或套装名称',
  `image` VARCHAR(255) DEFAULT NULL COMMENT '商品主图',
  `order_id` BIGINT NOT NULL COMMENT '关联订单ID',
  `product_id` BIGINT DEFAULT NULL COMMENT '商品ID',
  `bundle_id` BIGINT DEFAULT NULL COMMENT '组合套装ID',
  `product_spec` VARCHAR(100) DEFAULT NULL COMMENT '规格快照',
  `number` INT NOT NULL DEFAULT 1 COMMENT '购买件数',
  `amount` DECIMAL(10, 2) NOT NULL COMMENT '成交单价',
  PRIMARY KEY (`id`),
  KEY `idx_detail_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电商订单明细表';

-- 12. Spring AI RAG 商城知识库文档表（新增）
DROP TABLE IF EXISTS `knowledge_doc`;
CREATE TABLE `knowledge_doc` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '知识ID',
  `doc_type` VARCHAR(32) NOT NULL COMMENT '分类：AFTER_SALE/SHIPPING/MEMBER/GUIDE',
  `title` VARCHAR(128) NOT NULL COMMENT '知识标题',
  `content` TEXT NOT NULL COMMENT '知识正文',
  `status` INT NOT NULL DEFAULT 1 COMMENT '是否纳入RAG检索：1启用 0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `update_user` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Spring AI RAG 商城知识库表';

-- ============================================================
-- 初始化测试数据
-- ============================================================

-- 默认超级管理员：admin / 123456（MD5: e10adc3949ba59abbe56e057f20f883e）
INSERT INTO `merchant` (`id`, `name`, `username`, `password`, `phone`, `sex`, `status`) VALUES
(1, '超级管理员', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '13800138000', '1', 1);

-- 初始商品类目与组合套装类目
INSERT INTO `category` (`id`, `type`, `name`, `sort`, `status`, `create_user`, `update_user`) VALUES
(1, 1, '数码音频', 1, 1, 1, 1),
(2, 1, '外设键鼠', 2, 1, 1, 1),
(3, 1, '快充配件', 3, 1, 1, 1),
(4, 2, '办公效率套装', 4, 1, 1, 1);

-- 初始在售商品
INSERT INTO `product` (`id`, `name`, `category_id`, `brand`, `subtitle`, `price`, `stock`, `sales`, `image`, `description`, `status`, `create_user`, `update_user`) VALUES
(1, '星云 Pro 主动降噪蓝牙耳机', 1, 'NebulaAudio', '48dB 深度降噪 / 36小时长续航 / LDAC无损音质', 399.00, 120, 358, 'https://mock-oss.ai-mall.local/mall/earbuds-pro.png', '采用双馈主动降噪技术，最高支持48dB降噪深度，搭配11mm动圈单元与蓝牙5.4芯片，支持双设备无缝切换与IPX5级防水，适合通勤、办公与运动场景。', 1, 1, 1),
(2, '极客 K87 三模客制化机械键盘', 2, 'KeyCraft', 'Gasket软弹结构 / 全键热插拔 / RGB背光', 299.00, 85, 241, 'https://mock-oss.ai-mall.local/mall/keyboard-k87.png', '87键紧凑布局，支持有线/2.4G/蓝牙5.3三模连接，标配五层消音填充与出厂精润线性轴体，4000mAh大电池持久续航，兼容Windows与macOS系统。', 1, 1, 1),
(3, '氮化镓 100W 四口快充头', 3, 'VoltMax', '三C一A四口盲插 / 笔记本手机同时快充', 149.00, 200, 512, 'https://mock-oss.ai-mall.local/mall/gan-100w.png', '采用新一代GaN氮化镓芯片，单C口最高输出100W可为MacBook Pro满速供电，内置智能温控保护，折叠插脚便携易收纳，附赠1.5米100W双C快充线。', 1, 1, 1),
(4, '轻羽 M3 无线静音人体工学鼠标', 2, 'KeyCraft', '仅重59g / 静音微动 / 26000 DPI', 169.00, 150, 189, 'https://mock-oss.ai-mall.local/mall/mouse-m3.png', '轻量化对称人体工学造型，搭载PAW3395旗舰传感器，静音微动点击不打扰同事，支持蓝牙与2.4G双模切换。', 1, 1, 1);

-- 商品规格
INSERT INTO `product_spec` (`product_id`, `name`, `value`) VALUES
(1, '颜色', '["星耀黑","月光白","冰川蓝"]'),
(2, '轴体', '["静音红轴","茶轴","青轴"]'),
(2, '配色', '["复古灰白","暗夜黑"]'),
(3, '配色', '["钛空银","曜石黑"]'),
(4, '颜色', '["霜雪白","石墨黑"]');

-- 组合套装
INSERT INTO `bundle` (`id`, `category_id`, `name`, `price`, `stock`, `sales`, `status`, `description`, `image`, `create_user`, `update_user`) VALUES
(1, 4, '程序员桌面效率三件套', 568.00, 50, 96, 1, '包含极客K87三模机械键盘 + 轻羽M3无线静音鼠标 + 氮化镓100W快充头，比单买立省49元，适合居家办公与开学装备升级。', 'https://mock-oss.ai-mall.local/mall/desk-bundle.png', 1, 1);

INSERT INTO `bundle_product` (`bundle_id`, `product_id`, `name`, `price`, `copies`) VALUES
(1, 2, '极客 K87 三模客制化机械键盘', 299.00, 1),
(1, 4, '轻羽 M3 无线静音人体工学鼠标', 169.00, 1),
(1, 3, '氮化镓 100W 四口快充头', 149.00, 1);

-- Spring AI RAG 商城售后、物流与政策知识库初始化数据
INSERT INTO `knowledge_doc` (`doc_type`, `title`, `content`, `status`, `create_user`, `update_user`) VALUES
('AFTER_SALE', '7天无理由退换货与质保政策', 'AI智选商城所有自营数码及外设商品均支持签收次日起7天无理由退换货（商品完好、配件齐全即可）；15天内出现非人为质量问题免费换新；整机享1年官方质保（音频类与快充配件支持以换代修）。退货验收通过后1-3个工作日原路退款。', 1, 1, 1),
('SHIPPING', '运费标准与发货时效说明', '单笔订单商品实付满99元全国包邮（偏远地区除外），未满99元统一收取8元基础运费。每日16:00前付款的现货订单当日发出，16:00后付款次日发出，默认合作顺丰速运或京东物流，发货后可在订单详情或AI助手中实时查询快递单号。', 1, 1, 1),
('MEMBER', '订单自动取消与发票开具规则', '提交订单后系统将锁定商品库存15分钟，若超时未完成支付订单将自动关闭并释放库存。确认收货后支持申请电子增值税普通发票，开具周期为1个工作日内发送至预留邮箱。', 1, 1, 1),
('GUIDE', '高性价比数码选购指南', '预算400元以内看重降噪通勤推荐「星云 Pro 主动降噪蓝牙耳机」（399元）；需要居家办公全套外设升级推荐「程序员桌面效率三件套」（568元，直降49元）；差旅多设备充电首选「氮化镓 100W 四口快充头」（149元）。', 1, 1, 1);
