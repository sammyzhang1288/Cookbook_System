-- ========================================
-- 家庭食谱系统 - 数据库初始化
-- ========================================

CREATE DATABASE IF NOT EXISTS meal_planner DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE meal_planner;

-- 菜品表
CREATE TABLE dishes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    category ENUM('breakfast', 'meat', 'vegetable', 'soup', 'staple') NOT NULL COMMENT '分类：早餐/荤/素/汤/主食',
    health_score TINYINT NOT NULL DEFAULT 3 COMMENT '健康评分 1-5',
    skill_level TINYINT NOT NULL DEFAULT 3 COMMENT '熟练度 1-5',
    taste_score TINYINT NOT NULL DEFAULT 3 COMMENT '好吃度 1-5',
    cooking_time INT DEFAULT 30 COMMENT '烹饪时长(分钟)',
    tags VARCHAR(500) DEFAULT NULL COMMENT '标签：清淡/重油/油炸/高蛋白/高纤维/高盐/甜品等，逗号分隔',
    source ENUM('private', 'general') NOT NULL DEFAULT 'private' COMMENT '来源：私房/通用',
    is_active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用 1=启用 0=禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_health_score (health_score),
    INDEX idx_source (source),
    INDEX idx_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 周计划表
CREATE TABLE weekly_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    week_start DATE NOT NULL COMMENT '周起始日期(周一)',
    mood ENUM('casual', 'normal', 'serious') NOT NULL DEFAULT 'normal' COMMENT '本周心情：随便吃吃/正常/好好做一顿',
    status ENUM('draft', 'confirmed') NOT NULL DEFAULT 'draft' COMMENT '状态：草稿/已确认',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_week_start (week_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周计划表';

-- 每日每餐安排表
CREATE TABLE meal_plan_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT NOT NULL COMMENT '周计划ID',
    day_of_week TINYINT NOT NULL COMMENT '星期几 1=周一 .. 7=周日',
    meal_type ENUM('breakfast', 'lunch', 'dinner') NOT NULL COMMENT '餐段',
    dish_id BIGINT DEFAULT NULL COMMENT '菜品ID（外出就餐时为NULL）',
    is_eat_out TINYINT NOT NULL DEFAULT 0 COMMENT '是否外出就餐 1=是 0=否',
    sort_order TINYINT NOT NULL DEFAULT 0 COMMENT '同一餐内的排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plan (plan_id),
    INDEX idx_plan_day (plan_id, day_of_week),
    CONSTRAINT fk_plan FOREIGN KEY (plan_id) REFERENCES weekly_plans(id) ON DELETE CASCADE,
    CONSTRAINT fk_dish FOREIGN KEY (dish_id) REFERENCES dishes(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日每餐安排表';

-- 特殊日期表
CREATE TABLE special_dates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    special_date DATE NOT NULL COMMENT '日期',
    type ENUM('birthday', 'anniversary', 'other') NOT NULL COMMENT '类型',
    label VARCHAR(100) NOT NULL COMMENT '标签（如：妈妈生日、结婚纪念日）',
    importance TINYINT NOT NULL DEFAULT 1 COMMENT '重要程度 1-5',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date (special_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='特殊日期表';
