-- ----------------------------
-- 1. 会员扩展信息表
-- ----------------------------
CREATE TABLE `member_user_profile` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `identity_status` tinyint NOT NULL DEFAULT 0 COMMENT '身份状态（0未开通 1已开通）',
  `identity_open_time` datetime DEFAULT NULL COMMENT '开通时间',
  `resident_city_dict_id` varchar(64) DEFAULT NULL COMMENT '常驻城市',
  `base_dict_id` varchar(64) DEFAULT NULL COMMENT 'Base',
  `mbti_dict_id` varchar(64) DEFAULT NULL COMMENT 'MBTI',
  `description` varchar(500) DEFAULT '' COMMENT '核心标签（手写简介/个人描述）',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员扩展信息表';

-- ----------------------------
-- 2. 会员院校经历表（子表）
-- ----------------------------
CREATE TABLE `member_user_education` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `school_name` varchar(128) NOT NULL COMMENT '院校名称',
  `education_dict_id` varchar(64) DEFAULT NULL COMMENT '学历字典项ID',
  `school_badge` varchar(1024) DEFAULT '' COMMENT '校徽 URL',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员院校经历表';

-- ----------------------------
-- 3. 会员工作经历表（子表）
-- ----------------------------
CREATE TABLE `member_user_career` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `company_name` varchar(128) NOT NULL COMMENT '所属公司',
  `position_status_dict_id` varchar(64) DEFAULT NULL COMMENT '职位身份字典项ID',
  `position` varchar(128) DEFAULT '' COMMENT '职位名称',
  `company_desc` varchar(500) DEFAULT '' COMMENT '公司简介',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员工作经历表';

-- ----------------------------
-- 4. 会员社交媒体账号表（子表）
-- ----------------------------
CREATE TABLE `member_user_social` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `platform` varchar(64) NOT NULL COMMENT '社交平台（自定义）',
  `account` varchar(128) NOT NULL COMMENT '账号/链接',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员社交媒体账号表';

-- ----------------------------
-- 5. 会员个人荣誉表（子表）
-- ----------------------------
CREATE TABLE `member_user_honor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `title` varchar(128) NOT NULL COMMENT '荣誉标题/名称',
  `content` varchar(500) DEFAULT '' COMMENT '荣誉描述',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员个人荣誉表';

-- ----------------------------
-- 6. 会员图册表（子表）
-- ----------------------------
CREATE TABLE `member_user_album` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '会员用户ID',
  `title` varchar(128) NOT NULL COMMENT '图册名称',
  `description` varchar(500) DEFAULT '' COMMENT '描述内容',
  `pic_urls` varchar(2048) NOT NULL COMMENT '图片URL列表（JSON数组）',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员图册表';

-- ----------------------------
-- 7. 字典数据初始化
-- ----------------------------
-- 字典类型
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `updater`, `deleted`) VALUES
('常驻城市', 'yx_resident_city', 0, '常驻城市', '1', '1', 0),
('学历', 'yx_education_level', 0, '学历', '1', '1', 0),
('爱好', 'yx_hobby', 0, '爱好（自定义中文值）', '1', '1', 0),
('MBTI内向型(I)', 'yx_mbti_i', 0, '迈尔斯-布里格斯类型指标内向', '1', '1', 0),
('MBTI外向型(E)', 'yx_mbti_e', 0, '迈尔斯-布里格斯类型指标外向', '1', '1', 0);

-- 常驻城市
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `updater`, `deleted`) VALUES
(1, '北京', '北京', 'yx_resident_city', 0, 'default', '1', '1', 0),
(2, '上海', '上海', 'yx_resident_city', 0, 'default', '1', '1', 0),
(3, '广州', '广州', 'yx_resident_city', 0, 'default', '1', '1', 0),
(4, '杭州', '杭州', 'yx_resident_city', 0, 'default', '1', '1', 0);

-- 学历
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `updater`, `deleted`) VALUES
(1, '本科', '本科', 'yx_education_level', 0, 'default', '1', '1', 0),
(2, '硕士研究生', '硕士研究生', 'yx_education_level', 0, 'default', '1', '1', 0),
(3, '博士研究生', '博士研究生', 'yx_education_level', 0, 'default', '1', '1', 0);

-- 爱好 (key和value都存中文)
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `updater`, `deleted`) VALUES
(1, '高尔夫', '高尔夫', 'yx_hobby', 0, 'default', '1', '1', 0),
(2, '滑雪', '滑雪', 'yx_hobby', 0, 'default', '1', '1', 0),
(3, '旅行', '旅行', 'yx_hobby', 0, 'default', '1', '1', 0),
(4, '插花', '插花', 'yx_hobby', 0, 'default', '1', '1', 0);


-- MBTI 内向型(I)
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `updater`, `deleted`) VALUES
(1, 'INTJ', 'INTJ', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(2, 'INTP', 'INTP', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(3, 'INFJ', 'INFJ', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(4, 'INFP', 'INFP', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(5, 'ISTJ', 'ISTJ', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(6, 'ISTP', 'ISTP', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(7, 'ISFJ', 'ISFJ', 'yx_mbti_i', 0, 'default', '1', '1', 0),
(8, 'ISFP', 'ISFP', 'yx_mbti_i', 0, 'default', '1', '1', 0);

-- MBTI 外向型(E)
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `creator`, `updater`, `deleted`) VALUES
(1, 'ENTJ', 'ENTJ', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(2, 'ENTP', 'ENTP', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(3, 'ENFJ', 'ENFJ', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(4, 'ENFP', 'ENFP', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(5, 'ESTJ', 'ESTJ', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(6, 'ESTP', 'ESTP', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(7, 'ESFJ', 'ESFJ', 'yx_mbti_e', 0, 'default', '1', '1', 0),
(8, 'ESFP', 'ESFP', 'yx_mbti_e', 0, 'default', '1', '1', 0);


-- ----------------------------
-- 8. 爱好字段
-- ----------------------------
ALTER TABLE `member_user_profile` ADD COLUMN `hobbies` varchar(500) COMMENT '爱好（数组格式）';

-- ----------------------------
-- 9. 社交媒体字段更改
-- ----------------------------
ALTER TABLE `member_user_social` CHANGE COLUMN `platform_dict_id` `platform` varchar(64) NOT NULL COMMENT '社交平台（自定义）';

-- ----------------------------
-- 10. 字典字段类型调整（bigint改varchar）
-- ----------------------------
ALTER TABLE `member_user_profile` MODIFY COLUMN `resident_city_dict_id` varchar(64) DEFAULT NULL COMMENT '常驻城市', MODIFY COLUMN `base_dict_id` varchar(64) DEFAULT NULL COMMENT 'Base', MODIFY COLUMN `mbti_dict_id` varchar(64) DEFAULT NULL COMMENT 'MBTI';
ALTER TABLE `member_user_education` MODIFY COLUMN `education_dict_id` varchar(64) NOT NULL COMMENT '学历';



