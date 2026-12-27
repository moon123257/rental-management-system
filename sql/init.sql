-- ----------------------------------------------------------------------------
-- 房屋租赁全流程管理系统 数据库初始化脚本
-- 数据库名: springbootjeb55
-- 适用: MySQL 5.7 / 8.x
-- 使用方法:
--   mysql -uroot -p < springbootjeb55.sql
-- 或在 Navicat / DataGrip 中直接执行本文件
--
-- 默认演示账号（密码均为明文，与项目登录代码一致）:
--   管理员: admin / 123456
--   用户  : user1 / 123456
--   房东  : fangdong1 / 123456
-- ----------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS `springbootjeb55` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `springbootjeb55`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS business_trace;
DROP TABLE IF EXISTS ai_search_log;
DROP TABLE IF EXISTS pingjia;
DROP TABLE IF EXISTS hetongxinxi;
DROP TABLE IF EXISTS liaotianxiaoxi;
DROP TABLE IF EXISTS liaotianhuihui;
DROP TABLE IF EXISTS yuyuekanfang;

-- ----------------------------------------------------------------------------
-- 1. 管理员账号表 users
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(100) NOT NULL COMMENT '用户账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `role` varchar(100) DEFAULT '管理员' COMMENT '角色',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员账号表';

INSERT INTO `users` (`id`, `username`, `password`, `role`, `addtime`) VALUES
(1, 'admin', '123456', '管理员', NOW());

-- ----------------------------------------------------------------------------
-- 2. 系统配置表 config（前台轮播图等）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `config`;
CREATE TABLE `config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '配置参数名称',
  `value` varchar(1000) DEFAULT NULL COMMENT '配置参数值',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统配置表';

INSERT INTO `config` (`id`, `name`, `value`) VALUES
(1, 'picture1', 'http://localhost:8080/springbootjeb55/upload/picture1.jpg'),
(2, 'picture2', 'http://localhost:8080/springbootjeb55/upload/picture2.jpg'),
(3, 'picture3', 'http://localhost:8080/springbootjeb55/upload/picture3.jpg');

-- ----------------------------------------------------------------------------
-- 3. Token 表
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `token`;
CREATE TABLE `token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `userid` bigint(20) NOT NULL COMMENT '用户id',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `tablename` varchar(100) DEFAULT NULL COMMENT '表名',
  `role` varchar(100) DEFAULT NULL COMMENT '角色',
  `token` varchar(500) NOT NULL COMMENT 'token',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  `expiratedtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='token表';

-- ----------------------------------------------------------------------------
-- 4. 租客用户表 yonghu（前台租客用户）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `yonghu`;
CREATE TABLE `yonghu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `gerenzhanghao` varchar(100) NOT NULL COMMENT '个人账号',
  `mima` varchar(100) NOT NULL COMMENT '密码',
  `xingming` varchar(100) DEFAULT NULL COMMENT '姓名',
  `xingbie` varchar(10) DEFAULT NULL COMMENT '性别',
  `nianling` int(11) DEFAULT NULL COMMENT '年龄',
  `shenfenzhenghaoma` varchar(30) DEFAULT NULL COMMENT '身份证号码',
  `shoujihaoma` varchar(20) DEFAULT NULL COMMENT '手机号码',
  `xiangpian` varchar(500) DEFAULT NULL COMMENT '相片',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租客用户表';

INSERT INTO `yonghu` (`id`, `gerenzhanghao`, `mima`, `xingming`, `xingbie`, `nianling`, `shenfenzhenghaoma`, `shoujihaoma`, `xiangpian`, `addtime`) VALUES
(1, 'user1', '123456', '李娜', '女', 22, '110101200001010001', '13800000001', 'http://localhost:8080/springbootjeb55/upload/yonghu_xiangpian1.jpg', NOW());

-- ----------------------------------------------------------------------------
-- 5. 房东表 fangdong
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `fangdong`;
CREATE TABLE `fangdong` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `fangdongzhanghao` varchar(100) NOT NULL COMMENT '房东账号',
  `mima` varchar(100) NOT NULL COMMENT '密码',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `xingbie` varchar(10) DEFAULT NULL COMMENT '性别',
  `nianling` int(11) DEFAULT NULL COMMENT '年龄',
  `shenfenzhenghaoma` varchar(30) DEFAULT NULL COMMENT '身份证号码',
  `lianxidianhua` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `xiangpian` varchar(500) DEFAULT NULL COMMENT '相片',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='房东表';

INSERT INTO `fangdong` (`id`, `fangdongzhanghao`, `mima`, `fangdongxingming`, `xingbie`, `nianling`, `shenfenzhenghaoma`, `lianxidianhua`, `xiangpian`, `addtime`) VALUES
(1, 'fangdong1', '123456', '张伟', '男', 35, '110101200001010002', '13800000002', 'http://localhost:8080/springbootjeb55/upload/fangdong_xiangpian1.jpg', NOW());

-- ----------------------------------------------------------------------------
-- 6. 信息审批表 xinxishenpi
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `xinxishenpi`;
CREATE TABLE `xinxishenpi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `fangdongzhanghao` varchar(100) DEFAULT NULL COMMENT '房东账号',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `shenfenzhenghaoma` varchar(30) DEFAULT NULL COMMENT '身份证号码',
  `lianxidianhua` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `fangchanzheng` text COMMENT '房产证',
  `shenfenzheng` text COMMENT '身份证',
  `shenqingriqi` date DEFAULT NULL COMMENT '申请日期',
  `sfsh` varchar(10) DEFAULT '否' COMMENT '是否审核',
  `shhf` varchar(500) DEFAULT NULL COMMENT '审核回复',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息审批表';

INSERT INTO `xinxishenpi` (`id`, `fangdongzhanghao`, `fangdongxingming`, `shenfenzhenghaoma`, `lianxidianhua`, `fangchanzheng`, `shenfenzheng`, `shenqingriqi`, `sfsh`, `shhf`, `addtime`) VALUES
(1, 'fangdong1', '张伟', '110101200001010002', '13800000002',
 'http://localhost:8080/springbootjeb55/upload/xinxishenpi_shenfenzheng1.jpg',
 'http://localhost:8080/springbootjeb55/upload/xinxishenpi_shenfenzheng1.jpg,http://localhost:8080/springbootjeb55/upload/xinxishenpi_shenfenzheng2.jpg',
 '2026-01-05', '是', '审核通过', NOW());

-- ----------------------------------------------------------------------------
-- 7. 校园房源信息表 fangyuanxinxi
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `fangyuanxinxi`;
CREATE TABLE `fangyuanxinxi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `fangyuanbianhao` varchar(50) DEFAULT NULL COMMENT '房源编号',
  `fangyuanmingcheng` varchar(200) DEFAULT NULL COMMENT '房源名称',
  `huxing` varchar(50) DEFAULT NULL COMMENT '户型',
  `pingfangshu` varchar(50) DEFAULT NULL COMMENT '平方数',
  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置',
  `jianjie` text COMMENT '简介',
  `xiangguantupian` text COMMENT '相关图片',
  `chuzuleixing` varchar(50) DEFAULT NULL COMMENT '出租类型',
  `zujin` int(11) DEFAULT NULL COMMENT '租金',
  `zhuangxiuqingkuang` varchar(50) DEFAULT NULL COMMENT '装修情况',
  `qitaxinxi` text COMMENT '其它信息',
  `fangdongzhanghao` varchar(100) DEFAULT NULL COMMENT '房东账号',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `lianxidianhua` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `faburiqi` date DEFAULT NULL COMMENT '发布日期',
  `sfsh` varchar(10) DEFAULT '否' COMMENT '是否审核',
  `shhf` varchar(500) DEFAULT NULL COMMENT '审核回复',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='校园房源信息表';

INSERT INTO `fangyuanxinxi` (`id`, `fangyuanbianhao`, `fangyuanmingcheng`, `huxing`, `pingfangshu`, `weizhi`, `jianjie`, `xiangguantupian`, `chuzuleixing`, `zujin`, `zhuangxiuqingkuang`, `qitaxinxi`, `fangdongzhanghao`, `fangdongxingming`, `lianxidianhua`, `faburiqi`, `sfsh`, `shhf`, `addtime`) VALUES
(1, 'FY2026001', '大学城阳光公寓精装两居', '两室一厅', '89平方米', '大学城西门外阳光公寓3号楼', '靠近校门，精装修两居室，采光好，通勤便利，适合租客合住。', 'http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg', '整租', 4500, '精装', '家电齐全，近地铁，随时看房。', 'fangdong1', '张伟', '13800000002', '2026-01-06', '是', '审核通过', NOW()),
(2, 'FY2026002', '学府路租客公寓单间', '一室一厅', '45平方米', '学府路租客公寓', '温馨单间，适合考研和实习租客。', 'http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg', '合租', 1800, '一般', '民水民电，公共区域每周保洁。', 'fangdong1', '张伟', '13800000002', '2026-01-10', '是', '审核通过', NOW()),
(3, 'FY2026003', '滨江高校豪华三居', '三室两厅', '128平方米', '滨江高校北门外滨江公寓', '豪华装修江景房，周边配套齐全，适合结伴合租。', 'http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg', '整租', 9800, '豪华', '拎包入住，带车位，可长租。', 'fangdong1', '张伟', '13800000002', '2026-02-01', '是', '审核通过', NOW());

-- ----------------------------------------------------------------------------
-- 8. 租房订单表 dingdanxinxi
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `dingdanxinxi`;
CREATE TABLE `dingdanxinxi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `fangyuanbianhao` varchar(50) DEFAULT NULL COMMENT '房源编号',
  `fangyuanmingcheng` varchar(200) DEFAULT NULL COMMENT '房源名称',
  `huxing` varchar(50) DEFAULT NULL COMMENT '户型',
  `pingfangshu` varchar(50) DEFAULT NULL COMMENT '平方数',
  `weizhi` varchar(200) DEFAULT NULL COMMENT '位置',
  `xiangguantupian` text COMMENT '相关图片',
  `chuzuleixing` varchar(50) DEFAULT NULL COMMENT '出租类型',
  `zujin` int(11) DEFAULT NULL COMMENT '租金',
  `fangdongzhanghao` varchar(100) DEFAULT NULL COMMENT '房东账号',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `faburiqi` varchar(20) DEFAULT NULL COMMENT '发布日期',
  `lianxidianhua` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `gerenzhanghao` varchar(100) DEFAULT NULL COMMENT '个人账号',
  `xingming` varchar(100) DEFAULT NULL COMMENT '姓名',
  `shenqingriqi` date DEFAULT NULL COMMENT '申请日期',
  `sfsh` varchar(10) DEFAULT '否' COMMENT '是否审核',
  `shhf` varchar(500) DEFAULT NULL COMMENT '审核回复',
  `ispay` varchar(10) DEFAULT '未支付' COMMENT '是否支付',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租房订单表';

INSERT INTO `dingdanxinxi` (`id`, `fangyuanbianhao`, `fangyuanmingcheng`, `huxing`, `pingfangshu`, `weizhi`, `xiangguantupian`, `chuzuleixing`, `zujin`, `fangdongzhanghao`, `fangdongxingming`, `faburiqi`, `lianxidianhua`, `gerenzhanghao`, `xingming`, `shenqingriqi`, `sfsh`, `shhf`, `ispay`, `addtime`) VALUES
(1, 'FY2026001', '大学城阳光公寓精装两居', '两室一厅', '89平方米', '大学城西门外阳光公寓3号楼', 'http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg', '整租', 4500, 'fangdong1', '张伟', '2026-01-06', '13800000002', 'user1', '李娜', '2026-01-10', '是', '同意入住', '已支付', NOW());

-- ----------------------------------------------------------------------------
-- 9. 收藏表 storeup
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `storeup`;
CREATE TABLE `storeup` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `userid` bigint(20) DEFAULT NULL COMMENT '用户id',
  `refid` bigint(20) DEFAULT NULL COMMENT '收藏id',
  `tablename` varchar(100) DEFAULT NULL COMMENT '表名',
  `name` varchar(200) DEFAULT NULL COMMENT '收藏名称',
  `picture` varchar(500) DEFAULT NULL COMMENT '收藏图片',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新增时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏表';

INSERT INTO `storeup` (`id`, `userid`, `refid`, `tablename`, `name`, `picture`, `addtime`) VALUES
(1, 1, 1, 'fangyuanxinxi', '大学城阳光公寓精装两居', 'http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg', NOW());

SET FOREIGN_KEY_CHECKS = 1;

-- v2 structure and seed appended
-- ----------------------------------------------------------------------------
-- 房屋租赁全流程管理系统 v2 增量升级脚本（MySQL 5.7 / 8.x）
-- 使用前请先备份数据库。该脚本针对旧版 springbootjeb55.sql 创建的数据结构执行一次。
-- ----------------------------------------------------------------------------
USE `springbootjeb55`;
SET NAMES utf8mb4;

ALTER TABLE `fangyuanxinxi`
  ADD COLUMN `area_value` decimal(8,2) DEFAULT NULL COMMENT '面积数值（平方米）',
  ADD COLUMN `min_lease_months` int(11) NOT NULL DEFAULT 12 COMMENT '最短租期（月）',
  ADD COLUMN `campus_distance_m` int(11) DEFAULT NULL COMMENT '距校园距离（米）',
  ADD COLUMN `available_date` date DEFAULT NULL COMMENT '可入住日期',
  ADD COLUMN `facilities` varchar(500) DEFAULT NULL COMMENT '设施标签，逗号分隔',
  ADD COLUMN `rent_status` varchar(20) NOT NULL DEFAULT '可租' COMMENT '出租状态：可租、交易中、已租、下架',
  ADD COLUMN `average_score` decimal(3,2) NOT NULL DEFAULT 0.00 COMMENT '平均评分',
  ADD COLUMN `review_count` int(11) NOT NULL DEFAULT 0 COMMENT '评价数量',
  ADD UNIQUE KEY `uk_fangyuanbianhao` (`fangyuanbianhao`),
  ADD KEY `idx_fangyuan_rent_status` (`rent_status`),
  ADD KEY `idx_fangyuan_sfsh` (`sfsh`);

ALTER TABLE `dingdanxinxi`
  ADD COLUMN `fangyuan_id` bigint(20) DEFAULT NULL COMMENT '房源ID',
  ADD COLUMN `yuyue_id` bigint(20) DEFAULT NULL COMMENT '预约ID',
  ADD COLUMN `order_status` varchar(30) NOT NULL DEFAULT '待审核' COMMENT '订单状态',
  ADD COLUMN `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  ADD COLUMN `contract_id` bigint(20) DEFAULT NULL COMMENT '合同ID',
  ADD KEY `idx_order_fangyuan` (`fangyuan_id`),
  ADD KEY `idx_order_status` (`order_status`),
  ADD KEY `idx_order_user` (`gerenzhanghao`),
  ADD KEY `idx_order_landlord` (`fangdongzhanghao`);

CREATE TABLE IF NOT EXISTS `yuyuekanfang` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `fangyuan_id` bigint(20) NOT NULL COMMENT '房源ID',
  `fangyuanbianhao` varchar(50) DEFAULT NULL COMMENT '房源编号',
  `fangyuanmingcheng` varchar(200) DEFAULT NULL COMMENT '房源名称',
  `fangdongzhanghao` varchar(100) NOT NULL COMMENT '房东账号',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `gerenzhanghao` varchar(100) NOT NULL COMMENT '租客账号',
  `xingming` varchar(100) DEFAULT NULL COMMENT '租客姓名',
  `lianxidianhua` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `yuyueriqi` datetime NOT NULL COMMENT '预约时间',
  `beizhu` varchar(500) DEFAULT NULL COMMENT '预约备注',
  `status` varchar(20) NOT NULL DEFAULT '待确认' COMMENT '待确认、已确认、已完成、已拒绝、已取消',
  `shhf` varchar(500) DEFAULT NULL COMMENT '房东回复',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatetime` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_yuyue_fangyuan` (`fangyuan_id`),
  KEY `idx_yuyue_user` (`gerenzhanghao`),
  KEY `idx_yuyue_landlord` (`fangdongzhanghao`),
  KEY `idx_yuyue_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='预约看房表';

CREATE TABLE IF NOT EXISTS `liaotianhuihui` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `huihua_no` varchar(64) NOT NULL COMMENT '会话编号',
  `fangyuan_id` bigint(20) NOT NULL COMMENT '房源ID',
  `fangyuanbianhao` varchar(50) DEFAULT NULL COMMENT '房源编号',
  `fangyuanmingcheng` varchar(200) DEFAULT NULL COMMENT '房源名称',
  `gerenzhanghao` varchar(100) NOT NULL COMMENT '租客账号',
  `fangdongzhanghao` varchar(100) NOT NULL COMMENT '房东账号',
  `last_message` varchar(500) DEFAULT NULL COMMENT '最近消息',
  `last_time` datetime DEFAULT NULL COMMENT '最近消息时间',
  `user_unread` int(11) NOT NULL DEFAULT 0 COMMENT '租客未读数',
  `landlord_unread` int(11) NOT NULL DEFAULT 0 COMMENT '房东未读数',
  `status` varchar(20) NOT NULL DEFAULT '正常' COMMENT '会话状态',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_huihua` (`fangyuan_id`,`gerenzhanghao`,`fangdongzhanghao`),
  KEY `idx_huihua_user` (`gerenzhanghao`),
  KEY `idx_huihua_landlord` (`fangdongzhanghao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='咨询会话表';

CREATE TABLE IF NOT EXISTS `liaotianxiaoxi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `huihua_id` bigint(20) NOT NULL COMMENT '会话ID',
  `sender_table` varchar(20) NOT NULL COMMENT '发送方表名',
  `sender_account` varchar(100) NOT NULL COMMENT '发送方账号',
  `receiver_account` varchar(100) NOT NULL COMMENT '接收方账号',
  `content` varchar(500) NOT NULL COMMENT '消息内容',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_message_huihua_time` (`huihua_id`,`addtime`),
  KEY `idx_message_receiver` (`receiver_account`,`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='咨询消息表';

CREATE TABLE IF NOT EXISTS `hetongxinxi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `hetongbianhao` varchar(64) NOT NULL COMMENT '合同编号',
  `dingdan_id` bigint(20) NOT NULL COMMENT '订单ID',
  `fangyuan_id` bigint(20) NOT NULL COMMENT '房源ID',
  `fangyuanbianhao` varchar(50) DEFAULT NULL COMMENT '房源编号快照',
  `fangyuanmingcheng` varchar(200) DEFAULT NULL COMMENT '房源名称快照',
  `fangdongzhanghao` varchar(100) NOT NULL COMMENT '房东账号',
  `fangdongxingming` varchar(100) DEFAULT NULL COMMENT '房东姓名',
  `gerenzhanghao` varchar(100) NOT NULL COMMENT '租客账号',
  `xingming` varchar(100) DEFAULT NULL COMMENT '租客姓名',
  `zujin` int(11) NOT NULL DEFAULT 0 COMMENT '租金',
  `yajin` int(11) NOT NULL DEFAULT 0 COMMENT '押金',
  `start_date` date NOT NULL COMMENT '起租日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `zhifuzhouqi` varchar(30) DEFAULT NULL COMMENT '支付周期',
  `tiaokuan` varchar(1000) DEFAULT NULL COMMENT '补充条款',
  `zukeconfirm` varchar(10) NOT NULL DEFAULT '否' COMMENT '租客是否确认',
  `zukeconfirmtime` datetime DEFAULT NULL COMMENT '租客确认时间',
  `fangdongconfirm` varchar(10) NOT NULL DEFAULT '否' COMMENT '房东是否确认',
  `fangdongconfirmtime` datetime DEFAULT NULL COMMENT '房东确认时间',
  `status` varchar(30) NOT NULL DEFAULT '待双方确认' COMMENT '待双方确认、待支付、已生效、已完成、已终止',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `pay_no` varchar(64) DEFAULT NULL COMMENT '模拟支付编号',
  `wanchengtime` datetime DEFAULT NULL COMMENT '完成时间',
  `zhongzhireason` varchar(500) DEFAULT NULL COMMENT '终止原因',
  `active_key` bigint(20) DEFAULT NULL COMMENT '有效合同房源占用键',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatetime` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hetongbianhao` (`hetongbianhao`),
  UNIQUE KEY `uk_active_contract_listing` (`active_key`),
  KEY `idx_contract_order` (`dingdan_id`),
  KEY `idx_contract_user` (`gerenzhanghao`),
  KEY `idx_contract_landlord` (`fangdongzhanghao`),
  KEY `idx_contract_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租赁合同表';

CREATE TABLE IF NOT EXISTS `pingjia` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `hetong_id` bigint(20) NOT NULL COMMENT '合同ID',
  `dingdan_id` bigint(20) DEFAULT NULL COMMENT '订单ID',
  `fangyuan_id` bigint(20) NOT NULL COMMENT '房源ID',
  `gerenzhanghao` varchar(100) NOT NULL COMMENT '租客账号',
  `fangdongzhanghao` varchar(100) NOT NULL COMMENT '房东账号',
  `score` tinyint(4) NOT NULL COMMENT '评分1至5',
  `content` varchar(1000) NOT NULL COMMENT '评价内容',
  `landlordreply` varchar(1000) DEFAULT NULL COMMENT '房东回复',
  `replytime` datetime DEFAULT NULL COMMENT '回复时间',
  `status` varchar(20) NOT NULL DEFAULT '待审核' COMMENT '待审核、已发布、已隐藏',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updatetime` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_contract` (`hetong_id`),
  KEY `idx_review_fangyuan` (`fangyuan_id`),
  KEY `idx_review_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租赁评价表';

CREATE TABLE IF NOT EXISTS `ai_search_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `query_text` varchar(1000) NOT NULL COMMENT '查询文本',
  `ai_used` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否使用AI',
  `fallback` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否降级',
  `success` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否成功',
  `latency_ms` int(11) NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
  `result_count` int(11) NOT NULL DEFAULT 0 COMMENT '结果数量',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '异常信息',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_ai_log_time` (`addtime`),
  KEY `idx_ai_log_fallback` (`fallback`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI找房日志表';

CREATE TABLE IF NOT EXISTS `business_trace` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `biz_type` varchar(30) NOT NULL COMMENT '业务类型',
  `biz_id` bigint(20) NOT NULL COMMENT '业务ID',
  `action` varchar(50) NOT NULL COMMENT '操作',
  `operator_role` varchar(30) DEFAULT NULL COMMENT '操作角色',
  `operator_name` varchar(100) DEFAULT NULL COMMENT '操作账号',
  `remark` varchar(500) DEFAULT NULL COMMENT '说明',
  `addtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_trace_biz` (`biz_type`,`biz_id`,`addtime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='业务操作留痕表';

UPDATE `fangyuanxinxi` SET `area_value`=89, `min_lease_months`=6, `campus_distance_m`=300, `available_date`='2026-09-20', `facilities`='近校门,家电齐全,随时看房' WHERE `id`=1;
UPDATE `fangyuanxinxi` SET `area_value`=45, `min_lease_months`=3, `campus_distance_m`=600, `available_date`='2026-09-18', `facilities`='民水民电,公共保洁' WHERE `id`=2;
UPDATE `fangyuanxinxi` SET `area_value`=128, `min_lease_months`=12, `campus_distance_m`=900, `available_date`='2026-10-01', `facilities`='拎包入住,带车位,江景' WHERE `id`=3;
UPDATE `dingdanxinxi` d JOIN `fangyuanxinxi` f ON d.`fangyuanbianhao`=f.`fangyuanbianhao` SET d.`fangyuan_id`=f.`id` WHERE d.`fangyuan_id` IS NULL;
UPDATE `dingdanxinxi` SET `order_status`='租赁中' WHERE `ispay`='已支付' AND `order_status`='待审核';

-- ----------------------------------------------------------------------------
-- v2 演示数据：第二个房东、第二个租客、额外房源及完整履约样例
-- ----------------------------------------------------------------------------
INSERT INTO `yonghu` (`id`,`gerenzhanghao`,`mima`,`xingming`,`xingbie`,`nianling`,`shenfenzhenghaoma`,`shoujihaoma`,`xiangpian`,`addtime`) VALUES
(2,'user2','123456','王晨','男',23,'110101200001010003','13800000003','http://localhost:8080/springbootjeb55/upload/yonghu_xiangpian1.jpg',NOW());
INSERT INTO `fangdong` (`id`,`fangdongzhanghao`,`mima`,`fangdongxingming`,`xingbie`,`nianling`,`shenfenzhenghaoma`,`lianxidianhua`,`xiangpian`,`addtime`) VALUES
(2,'fangdong2','123456','刘敏','女',38,'110101200001010004','13800000004','http://localhost:8080/springbootjeb55/upload/fangdong_xiangpian1.jpg',NOW());

INSERT INTO `fangyuanxinxi`
(`id`,`fangyuanbianhao`,`fangyuanmingcheng`,`huxing`,`pingfangshu`,`weizhi`,`jianjie`,`xiangguantupian`,`chuzuleixing`,`zujin`,`zhuangxiuqingkuang`,`qitaxinxi`,`fangdongzhanghao`,`fangdongxingming`,`lianxidianhua`,`faburiqi`,`sfsh`,`shhf`,`area_value`,`min_lease_months`,`campus_distance_m`,`available_date`,`facilities`,`rent_status`,`addtime`) VALUES
(4,'FY2026004','大学城东门青年公寓单间','一室一厅','38平方米','大学城东门青年公寓','离东门步行约三分钟，适合考研和短期实习。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',1300,'一般','民水民电，可短租。','fangdong2','刘敏','13800000004','2026-09-01','是','审核通过',38,2,220,'2026-09-18','近校门,独卫,民水民电','可租',NOW()),
(5,'FY2026005','学府路考研合租床位','四室一厅','20平方米','学府路考研公寓','安静楼层，室友均为备考租客。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','合租',900,'一般','公共厨房，自习区。','fangdong2','刘敏','13800000004','2026-09-02','是','审核通过',20,1,500,'2026-09-18','安静,学习区,公共厨房','可租',NOW()),
(6,'FY2026006','师范大学北门精装一居','一室一厅','52平方米','师范大学北门','独立一居，家具家电齐全。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','整租',2600,'精装','可月付。','fangdong1','张伟','13800000002','2026-09-03','是','审核通过',52,1,260,'2026-09-20','近校门,独立卫浴,家电齐全','可租',NOW()),
(7,'FY2026007','滨江大学城两居合租','两室一厅','72平方米','滨江大学城','主卧带阳台，邻地铁。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','合租',1800,'精装','押一付一。','fangdong1','张伟','13800000002','2026-09-04','是','审核通过',72,3,880,'2026-09-22','阳台,地铁,押一付一','可租',NOW()),
(8,'FY2026008','高校新区女生合租房','三室一厅','26平方米','高校新区幸福里','女生合租，门禁完善。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',1500,'精装','限女生。','fangdong2','刘敏','13800000004','2026-09-05','是','审核通过',26,3,420,'2026-09-18','女生合租,门禁,精装','可租',NOW()),
(9,'FY2026009','西门地铁口loft单间','一室一厅','48平方米','大学城西门地铁口','复式结构，交通方便。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','整租',3200,'豪华','随时看房。','fangdong1','张伟','13800000002','2026-09-06','是','审核通过',48,6,150,'2026-09-19','地铁,复式,随时看房','可租',NOW()),
(10,'FY2026010','校内家属区安静单间','一室一厅','32平方米','大学家属区','校内家属区，生活便利。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',1700,'一般','禁养宠物。','fangdong2','刘敏','13800000004','2026-09-07','是','审核通过',32,6,80,'2026-09-18','校内,安静,生活便利','可租',NOW()),
(11,'FY2026011','大学城商圈三居整租','三室两厅','118平方米','大学城商圈','适合三人合租，空间宽敞。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','整租',5600,'精装','家电齐全。','fangdong1','张伟','13800000002','2026-09-08','是','审核通过',118,12,650,'2026-09-25','三居,商圈,家电齐全','可租',NOW()),
(12,'FY2026012','青年路短租公寓','一室一厅','35平方米','青年路公寓','支持一个月起租，适合实习。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','整租',2100,'精装','短租需加服务费。','fangdong2','刘敏','13800000004','2026-09-09','是','审核通过',35,1,720,'2026-09-18','可短租,精装,独立卫浴','可租',NOW()),
(13,'FY2026013','学府路合租次卧','两室一厅','18平方米','学府路小区','次卧带书桌，合租室友安静。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',1100,'一般','民水民电。','fangdong1','张伟','13800000002','2026-09-10','是','审核通过',18,3,480,'2026-09-18','书桌,安静,民水民电','可租',NOW()),
(14,'FY2026014','东湖大学城一居','一室一厅','45平方米','东湖大学城','采光好，适合情侣或单人。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','整租',2300,'精装','押一付三。','fangdong2','刘敏','13800000004','2026-09-11','是','审核通过',45,3,780,'2026-09-20','采光好,精装,押一付三','可租',NOW()),
(15,'FY2026015','大学城青年社区床位','六室一厅','15平方米','大学城青年社区','青年社区床位，配套公共活动区。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',750,'一般','含物业费。','fangdong1','张伟','13800000002','2026-09-12','是','审核通过',15,1,950,'2026-09-18','青年社区,物业费,床位','可租',NOW()),
(16,'FY2026016','师大南门两居','两室一厅','78平方米','师大南门','南门步行十分钟，两居整租。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','整租',3900,'精装','有电梯。','fangdong2','刘敏','13800000004','2026-09-13','是','审核通过',78,6,520,'2026-09-23','电梯,近校门,整租','可租',NOW()),
(17,'FY2026017','大学城西门合租主卧','三室一厅','28平方米','大学城西门','主卧独卫，公共区域保洁。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','合租',1900,'精装','每周保洁。','fangdong1','张伟','13800000002','2026-09-14','是','审核通过',28,3,180,'2026-09-19','主卧独卫,保洁,近校门','可租',NOW()),
(18,'FY2026018','大学城湖畔一居','一室一厅','50平方米','大学城湖畔家园','环境安静，适合长租。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','整租',2800,'精装','一年起租。','fangdong2','刘敏','13800000004','2026-09-15','是','审核通过',50,12,1100,'2026-10-01','湖畔,安静,长租','可租',NOW()),
(19,'FY2026019','学府公寓情侣单间','一室一厅','40平方米','学府公寓','精装修，可入住两人。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','整租',2400,'豪华','可住两人。','fangdong1','张伟','13800000002','2026-09-16','是','审核通过',40,6,540,'2026-09-21','精装,可住两人,家电齐全','可租',NOW()),
(20,'FY2026020','高校新区合租次卧','四室一厅','16平方米','高校新区家园','价格低，适合预算有限租客。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',850,'一般','公共卫浴。','fangdong2','刘敏','13800000004','2026-09-17','是','审核通过',16,3,620,'2026-09-18','低价,公共卫浴,合租','可租',NOW()),
(21,'FY2026021','大学城地铁口两居','两室一厅','82平方米','大学城地铁站','双卧朝南，邻地铁。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','整租',4200,'精装','车位可租。','fangdong1','张伟','13800000002','2026-09-18','是','审核通过',82,12,120,'2026-10-01','地铁,朝南,车位','可租',NOW()),
(22,'FY2026022','青年社区精装床位','六室一厅','14平方米','大学城青年社区','含床品和公共保洁。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian3.jpg','合租',820,'精装','月度保洁。','fangdong2','刘敏','13800000004','2026-09-19','是','审核通过',14,1,980,'2026-09-18','短租,保洁,精装','可租',NOW()),
(23,'FY2026023','学府路整租一居','一室一厅','46平方米','学府路地铁站','近地铁，配套完善。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian1.jpg','整租',2200,'一般','押一付一。','fangdong1','张伟','13800000002','2026-09-20','是','审核通过',46,3,450,'2026-09-22','地铁,押一付一,配套完善','可租',NOW()),
(24,'FY2026024','大学城西门三居合租','三室两厅','30平方米','大学城西门','三人合租，房间宽敞。','http://localhost:8080/springbootjeb55/upload/fangyuanxinxi_xiangguantupian2.jpg','合租',1600,'精装','公共区域保洁。','fangdong2','刘敏','13800000004','2026-09-21','是','审核通过',30,6,210,'2026-09-25','合租,宽敞,保洁','可租',NOW());

UPDATE `dingdanxinxi` SET `fangyuan_id`=1,`order_status`='已完成',`yuyue_id`=1 WHERE `id`=1;

INSERT INTO `yuyuekanfang`
(`id`,`fangyuan_id`,`fangyuanbianhao`,`fangyuanmingcheng`,`fangdongzhanghao`,`fangdongxingming`,`gerenzhanghao`,`xingming`,`lianxidianhua`,`yuyueriqi`,`beizhu`,`status`,`shhf`,`addtime`,`updatetime`) VALUES
(1,1,'FY2026001','大学城阳光公寓精装两居','fangdong1','张伟','user1','李娜','13800000001','2026-01-08 10:00:00','希望了解合租和付款方式','已完成','已带看',NOW(),NOW()),
(2,4,'FY2026004','大学城东门青年公寓单间','fangdong2','刘敏','user1','李娜','13800000001','2026-09-20 15:00:00','希望确认能否短租三个月','待确认',NULL,NOW(),NULL),
(3,6,'FY2026006','师范大学北门精装一居','fangdong1','张伟','user2','王晨','13800000003','2026-09-21 10:00:00','想当天看房','待确认',NULL,NOW(),NULL);

INSERT INTO `liaotianhuihui`
(`id`,`huihua_no`,`fangyuan_id`,`fangyuanbianhao`,`fangyuanmingcheng`,`gerenzhanghao`,`fangdongzhanghao`,`last_message`,`last_time`,`user_unread`,`landlord_unread`,`status`,`addtime`) VALUES
(1,'HH202609170001',1,'FY2026001','大学城阳光公寓精装两居','user1','fangdong1','请问周末可以看房吗？',NOW(),0,1,'正常',NOW());
INSERT INTO `liaotianxiaoxi`
(`id`,`huihua_id`,`sender_table`,`sender_account`,`receiver_account`,`content`,`is_read`,`addtime`) VALUES
(1,1,'yonghu','user1','fangdong1','请问周末可以看房吗？',0,NOW());

INSERT INTO `hetongxinxi`
(`id`,`hetongbianhao`,`dingdan_id`,`fangyuan_id`,`fangyuanbianhao`,`fangyuanmingcheng`,`fangdongzhanghao`,`fangdongxingming`,`gerenzhanghao`,`xingming`,`zujin`,`yajin`,`start_date`,`end_date`,`zhifuzhouqi`,`tiaokuan`,`zukeconfirm`,`zukeconfirmtime`,`fangdongconfirm`,`fangdongconfirmtime`,`status`,`pay_time`,`pay_no`,`wanchengtime`,`active_key`,`addtime`,`updatetime`) VALUES
(1,'HT202601100001',1,1,'FY2026001','大学城阳光公寓精装两居','fangdong1','张伟','user1','李娜',4500,4500,'2026-01-15','2026-07-14','季付','租赁期间保持房屋整洁，水电费用按实际使用结算。','是',NOW(),'是',NOW(),'已完成','2026-01-12 10:00:00','PAY202601120001','2026-07-15 09:00:00',NULL,NOW(),NOW());

UPDATE `dingdanxinxi` SET `contract_id`=1 WHERE `id`=1;

INSERT INTO `pingjia`
(`id`,`hetong_id`,`dingdan_id`,`fangyuan_id`,`gerenzhanghao`,`fangdongzhanghao`,`score`,`content`,`landlordreply`,`replytime`,`status`,`addtime`,`updatetime`) VALUES
(1,1,1,1,'user1','fangdong1',5,'房东沟通及时，房屋与描述一致，入住体验很好。','感谢认可，欢迎有需要时再次联系。',NOW(),'已发布',NOW(),NOW());

UPDATE `fangyuanxinxi` SET `average_score`=5.00,`review_count`=1 WHERE `id`=1;

