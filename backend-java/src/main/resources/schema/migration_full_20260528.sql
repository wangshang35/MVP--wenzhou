/*
================================================================================
温州银行小微客户经理展业工作台 - 数据库迁移脚本
================================================================================
版本: V1.0.0
创建日期: 2026-05-28
适用环境: 开发/测试/生产环境迁移
数据库版本: MySQL 8.0+
字符集: utf8mb4_unicode_ci
================================================================================
执行说明:
1. 确保MySQL服务已启动且运行正常
2. 使用具有CREATE DATABASE权限的用户执行此脚本
3. 建议在执行前备份现有数据库
4. 脚本执行顺序:
   - 先执行表结构创建部分
   - 再执行基础数据初始化部分
5. 脚本包含IF NOT EXISTS子句，可安全重复执行
================================================================================
兼容性要求:
- MySQL 8.0.23+
- InnoDB存储引擎
- innodb_file_per_table = ON
- innodb_buffer_pool_size >= 2GB (建议)
================================================================================
*/

-- ============================================================
-- 第1部分: 创建数据库
-- ============================================================
CREATE DATABASE IF NOT EXISTS wenzhou_bank 
  DEFAULT CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;

USE wenzhou_bank;

-- ============================================================
-- 第2部分: 系统管理模块表结构
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    user_id VARCHAR(50) NOT NULL UNIQUE COMMENT '用户业务ID，唯一标识',
    employee_no VARCHAR(30) UNIQUE COMMENT '员工编号，企业内部员工标识',
    user_name VARCHAR(100) NOT NULL COMMENT '用户姓名',
    password VARCHAR(200) NOT NULL COMMENT '密码（加密存储）',
    salt VARCHAR(50) COMMENT '加密盐值',
    email VARCHAR(100) COMMENT '邮箱地址',
    phone VARCHAR(20) COMMENT '固定电话',
    mobile VARCHAR(20) COMMENT '手机号码',
    gender ENUM('male','female','unknown') DEFAULT 'unknown' COMMENT '性别：male-男，female-女，unknown-未知',
    birth_date DATE COMMENT '出生日期',
    avatar VARCHAR(500) COMMENT '头像URL地址',
    org_id VARCHAR(50) COMMENT '所属机构ID，关联sys_organizations.org_id',
    team_id VARCHAR(50) COMMENT '所属团队ID，关联sys_teams.team_id',
    user_type ENUM('internal','external','system') DEFAULT 'internal' COMMENT '用户类型：internal-内部员工，external-外部用户，system-系统用户',
    status ENUM('active','inactive','locked','expired','deleted') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，locked-锁定，expired-过期，deleted-删除',
    lock_reason VARCHAR(500) COMMENT '锁定原因',
    locked_at DATETIME COMMENT '锁定时间',
    login_attempts INT DEFAULT 0 COMMENT '登录失败次数',
    last_login_at DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    last_login_device VARCHAR(200) COMMENT '最后登录设备信息',
    password_changed_at DATETIME COMMENT '密码最后修改时间',
    password_expire_at DATETIME COMMENT '密码过期时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    deleted_at DATETIME COMMENT '删除时间（软删除）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_org_id (org_id),
    INDEX idx_team_id (team_id),
    INDEX idx_status (status),
    INDEX idx_employee_no (employee_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    role_id VARCHAR(50) NOT NULL UNIQUE COMMENT '角色业务ID，唯一标识',
    role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码，唯一标识',
    role_type ENUM('system','business','custom') DEFAULT 'business' COMMENT '角色类型：system-系统角色，business-业务角色，custom-自定义角色',
    parent_id BIGINT COMMENT '父角色ID，支持角色层级',
    level INT DEFAULT 1 COMMENT '角色层级',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    description VARCHAR(500) COMMENT '角色描述',
    status ENUM('active','inactive','deleted') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用，deleted-删除',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role_code (role_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menus (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    menu_id VARCHAR(50) NOT NULL UNIQUE COMMENT '菜单业务ID，唯一标识',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_code VARCHAR(100) NOT NULL UNIQUE COMMENT '菜单编码，唯一标识',
    parent_id BIGINT COMMENT '父菜单ID，支持多级菜单',
    level INT DEFAULT 1 COMMENT '菜单层级',
    path VARCHAR(500) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    redirect VARCHAR(500) COMMENT '重定向路径',
    menu_type ENUM('directory','menu','button','link') DEFAULT 'menu' COMMENT '菜单类型：directory-目录，menu-菜单，button-按钮，link-链接',
    icon VARCHAR(100) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    is_external BOOLEAN DEFAULT FALSE COMMENT '是否外部链接',
    is_cache BOOLEAN DEFAULT FALSE COMMENT '是否缓存',
    is_hidden BOOLEAN DEFAULT FALSE COMMENT '是否隐藏',
    is_always_show BOOLEAN DEFAULT FALSE COMMENT '是否始终显示',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_menu_code (menu_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统菜单表';

-- 菜单权限表
CREATE TABLE IF NOT EXISTS sys_menu_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    menu_id BIGINT NOT NULL COMMENT '菜单ID，关联sys_menus.id',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    permission_type VARCHAR(30) COMMENT '权限类型',
    description VARCHAR(500) COMMENT '权限描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_menu_id (menu_id),
    INDEX idx_permission_code (permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    user_id BIGINT NOT NULL COMMENT '用户ID，关联sys_users.id',
    role_id BIGINT NOT NULL COMMENT '角色ID，关联sys_roles.id',
    org_id VARCHAR(50) COMMENT '机构ID（数据权限范围）',
    assigned_by VARCHAR(50) COMMENT '分配人',
    assigned_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
    effective_start_date DATETIME COMMENT '生效开始时间',
    effective_end_date DATETIME COMMENT '生效结束时间',
    status ENUM('active','expired','revoked') DEFAULT 'active' COMMENT '状态：active-有效，expired-过期，revoked-撤销',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    role_id BIGINT NOT NULL COMMENT '角色ID，关联sys_roles.id',
    menu_id BIGINT NOT NULL COMMENT '菜单ID，关联sys_menus.id',
    action_code VARCHAR(100) NOT NULL COMMENT '操作编码',
    action_name VARCHAR(100) COMMENT '操作名称',
    allowed BOOLEAN DEFAULT TRUE COMMENT '是否允许',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- 组织机构表
CREATE TABLE IF NOT EXISTS sys_organizations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    org_id VARCHAR(50) NOT NULL UNIQUE COMMENT '机构业务ID，唯一标识',
    org_code VARCHAR(50) NOT NULL UNIQUE COMMENT '机构编码，唯一标识',
    org_name VARCHAR(200) NOT NULL COMMENT '机构名称',
    org_type VARCHAR(30) COMMENT '机构类型，关联sys_organization_types.type_code',
    org_level INT DEFAULT 1 COMMENT '机构级别（总行/分行/支行等）',
    parent_id BIGINT COMMENT '父机构ID，关联sys_organizations.id',
    parent_path VARCHAR(500) COMMENT '父机构路径，用逗号分隔',
    level INT DEFAULT 1 COMMENT '树层级',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    leader_user_id VARCHAR(50) COMMENT '负责人用户ID，关联sys_users.user_id',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    district VARCHAR(50) COMMENT '区县',
    detail_address VARCHAR(500) COMMENT '详细地址',
    longitude DECIMAL(10,7) COMMENT '经度',
    latitude DECIMAL(10,7) COMMENT '纬度',
    is_virtual BOOLEAN DEFAULT FALSE COMMENT '是否虚拟机构',
    status ENUM('active','inactive','abolished') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，abolished-撤销',
    establish_date DATE COMMENT '成立日期',
    abolish_date DATE COMMENT '撤销日期',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_org_code (org_code),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='组织机构表';

-- 机构类型表
CREATE TABLE IF NOT EXISTS sys_organization_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    type_code VARCHAR(30) NOT NULL UNIQUE COMMENT '类型编码，唯一标识',
    type_name VARCHAR(100) NOT NULL COMMENT '类型名称',
    min_level INT DEFAULT 1 COMMENT '最小层级',
    max_level INT DEFAULT 10 COMMENT '最大层级',
    allowed_child_types VARCHAR(500) COMMENT '允许的子类型，逗号分隔',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='机构类型表';

-- 团队表
CREATE TABLE IF NOT EXISTS sys_teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    team_id VARCHAR(50) NOT NULL UNIQUE COMMENT '团队业务ID，唯一标识',
    team_code VARCHAR(50) NOT NULL UNIQUE COMMENT '团队编码，唯一标识',
    team_name VARCHAR(200) NOT NULL COMMENT '团队名称',
    team_type VARCHAR(30) COMMENT '团队类型',
    org_id VARCHAR(50) COMMENT '所属机构ID，关联sys_organizations.org_id',
    leader_id VARCHAR(50) COMMENT '团队负责人ID，关联sys_users.user_id',
    description VARCHAR(500) COMMENT '团队描述',
    max_members INT DEFAULT 50 COMMENT '最大成员数',
    status ENUM('active','inactive','dissolved') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，dissolved-解散',
    dissolve_date DATETIME COMMENT '解散日期',
    dissolve_reason VARCHAR(500) COMMENT '解散原因',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_team_code (team_code),
    INDEX idx_org_id (org_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团队表';

-- 团队成员表
CREATE TABLE IF NOT EXISTS sys_team_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    team_id BIGINT NOT NULL COMMENT '团队ID，关联sys_teams.id',
    user_id BIGINT NOT NULL COMMENT '用户ID，关联sys_users.id',
    team_role_id BIGINT COMMENT '团队角色ID，关联sys_team_roles.id',
    is_leader BOOLEAN DEFAULT FALSE COMMENT '是否为负责人',
    is_primary BOOLEAN DEFAULT FALSE COMMENT '是否为主团队',
    join_date DATE COMMENT '加入日期',
    leave_date DATE COMMENT '离开日期',
    leave_reason VARCHAR(500) COMMENT '离开原因',
    status ENUM('active','inactive','left') DEFAULT 'active' COMMENT '状态：active-在职，inactive-停用，left-已离开',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_team_user (team_id, user_id),
    INDEX idx_team_id (team_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团队成员表';

-- 团队角色表
CREATE TABLE IF NOT EXISTS sys_team_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    team_role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码，唯一标识',
    team_role_name VARCHAR(100) NOT NULL COMMENT '角色名称',
    team_type VARCHAR(30) COMMENT '适用团队类型',
    description VARCHAR(500) COMMENT '角色描述',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团队角色表';

-- 团队角色权限表
CREATE TABLE IF NOT EXISTS sys_team_role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    team_role_id BIGINT NOT NULL COMMENT '团队角色ID，关联sys_team_roles.id',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    permission_name VARCHAR(100) COMMENT '权限名称',
    allowed BOOLEAN DEFAULT TRUE COMMENT '是否允许',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_team_role_id (team_role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='团队角色权限表';

-- 系统参数表
CREATE TABLE IF NOT EXISTS sys_parameters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    param_code VARCHAR(100) NOT NULL UNIQUE COMMENT '参数编码，唯一标识',
    param_name VARCHAR(200) NOT NULL COMMENT '参数名称',
    param_value TEXT COMMENT '参数值',
    param_type ENUM('string','number','bool','date','json','xml') DEFAULT 'string' COMMENT '参数类型：string-字符串，number-数字，bool-布尔，date-日期，json-JSON，xml-XML',
    param_category VARCHAR(50) COMMENT '参数分类，关联sys_parameter_categories.category_code',
    default_value TEXT COMMENT '默认值',
    is_secret BOOLEAN DEFAULT FALSE COMMENT '是否敏感参数（加密存储）',
    is_system BOOLEAN DEFAULT FALSE COMMENT '是否系统参数（不可修改）',
    version INT DEFAULT 1 COMMENT '版本号',
    effective_date DATETIME COMMENT '生效日期',
    expire_date DATETIME COMMENT '过期日期',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    valid_values TEXT COMMENT '有效值范围（JSON格式）',
    value_min DECIMAL(20,6) COMMENT '数值最小值',
    value_max DECIMAL(20,6) COMMENT '数值最大值',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_param_category (param_category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数表';

-- 参数分类表
CREATE TABLE IF NOT EXISTS sys_parameter_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    category_code VARCHAR(50) NOT NULL UNIQUE COMMENT '分类编码，唯一标识',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT COMMENT '父分类ID，支持多级分类',
    level INT DEFAULT 1 COMMENT '分类层级',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    description VARCHAR(500) COMMENT '分类描述',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='参数分类表';

-- 参数变更历史表
CREATE TABLE IF NOT EXISTS sys_parameter_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    param_id BIGINT NOT NULL COMMENT '参数ID，关联sys_parameters.id',
    version INT NOT NULL COMMENT '版本号',
    old_value TEXT COMMENT '变更前值',
    new_value TEXT COMMENT '变更后值',
    changed_by VARCHAR(50) COMMENT '变更人',
    changed_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    change_reason VARCHAR(500) COMMENT '变更原因',
    INDEX idx_param_id (param_id),
    INDEX idx_version (param_id, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='参数变更历史表';

-- 字典类型表
CREATE TABLE IF NOT EXISTS sys_dictionary_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    dict_type_code VARCHAR(50) NOT NULL UNIQUE COMMENT '字典类型编码，唯一标识',
    dict_type_name VARCHAR(100) NOT NULL COMMENT '字典类型名称',
    is_tree BOOLEAN DEFAULT FALSE COMMENT '是否树形结构',
    parent_type_id BIGINT COMMENT '父类型ID',
    code_prefix VARCHAR(20) COMMENT '编码前缀',
    code_length INT DEFAULT 4 COMMENT '编码长度',
    description VARCHAR(500) COMMENT '类型描述',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_type_id (parent_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典类型表';

-- 字典数据表
CREATE TABLE IF NOT EXISTS sys_dictionary_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    dict_type_code VARCHAR(50) NOT NULL COMMENT '字典类型编码，关联sys_dictionary_types.dict_type_code',
    dict_code VARCHAR(100) NOT NULL COMMENT '字典项编码',
    dict_value VARCHAR(500) NOT NULL COMMENT '字典项值（显示值）',
    parent_dict_code VARCHAR(100) COMMENT '父字典项编码（树形结构）',
    level INT DEFAULT 1 COMMENT '层级',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    is_default BOOLEAN DEFAULT FALSE COMMENT '是否默认值',
    status ENUM('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用',
    attributes JSON COMMENT '扩展属性（JSON格式）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX uk_type_code (dict_type_code, dict_code),
    INDEX idx_dict_type_code (dict_type_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典数据表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    trace_id VARCHAR(50) COMMENT '追踪ID，用于链路追踪',
    user_id VARCHAR(50) COMMENT '操作用户ID，关联sys_users.user_id',
    user_name VARCHAR(100) COMMENT '操作用户姓名',
    org_id VARCHAR(50) COMMENT '操作人所属机构ID',
    org_name VARCHAR(200) COMMENT '操作人所属机构名称',
    session_id VARCHAR(100) COMMENT '会话ID',
    request_id VARCHAR(100) COMMENT '请求ID',
    operation_type VARCHAR(30) COMMENT '操作类型：create-新增，update-更新，delete-删除，query-查询，export-导出等',
    operation_module VARCHAR(50) COMMENT '操作模块',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    request_method VARCHAR(10) COMMENT '请求方法：GET/POST/PUT/DELETE等',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    request_body TEXT COMMENT '请求体',
    response_code VARCHAR(10) COMMENT '响应码',
    response_message VARCHAR(500) COMMENT '响应消息',
    operation_status ENUM('success','failure','partial') DEFAULT 'success' COMMENT '操作状态：success-成功，failure-失败，partial-部分成功',
    error_code VARCHAR(50) COMMENT '错误码',
    error_message TEXT COMMENT '错误信息',
    client_ip VARCHAR(50) COMMENT '客户端IP',
    client_device VARCHAR(200) COMMENT '客户端设备信息',
    client_browser VARCHAR(200) COMMENT '客户端浏览器',
    client_os VARCHAR(100) COMMENT '客户端操作系统',
    server_host VARCHAR(100) COMMENT '服务端主机',
    execution_time INT COMMENT '执行时间（毫秒）',
    business_key VARCHAR(100) COMMENT '业务主键',
    before_data JSON COMMENT '变更前数据',
    after_data JSON COMMENT '变更后数据',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operation_module (operation_module),
    INDEX idx_created_at (created_at),
    INDEX idx_trace_id (trace_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 第3部分: 业务功能模块表结构
-- ============================================================

-- 客户表
CREATE TABLE IF NOT EXISTS biz_customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    customer_no VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编号，唯一标识',
    customer_name VARCHAR(200) NOT NULL COMMENT '客户名称',
    customer_type ENUM('bank','external') DEFAULT 'external' COMMENT '客户类型：bank-银行内部，external-外部客户',
    industry VARCHAR(100) COMMENT '所属行业',
    address VARCHAR(500) COMMENT '客户地址',
    longitude DECIMAL(10,7) COMMENT '经度',
    latitude DECIMAL(10,7) COMMENT '纬度',
    contact_name VARCHAR(100) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系人电话',
    contact_position VARCHAR(100) COMMENT '联系人职位',
    manager_id VARCHAR(50) COMMENT '客户经理ID，关联sys_users.user_id',
    org_id VARCHAR(50) COMMENT '所属机构ID，关联sys_organizations.org_id',
    status ENUM('potential','active','inactive') DEFAULT 'potential' COMMENT '状态：potential-潜在客户，active-活跃客户，inactive-停用',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_no (customer_no),
    INDEX idx_manager_id (manager_id),
    INDEX idx_customer_type (customer_type),
    INDEX idx_org_id (org_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户表';

-- 客户产品表
CREATE TABLE IF NOT EXISTS biz_customer_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    customer_id BIGINT NOT NULL COMMENT '客户ID，关联biz_customers.id',
    product_id VARCHAR(50) COMMENT '产品ID',
    product_name VARCHAR(200) COMMENT '产品名称',
    product_type ENUM('loan','deposit','settlement') NOT NULL COMMENT '产品类型：loan-贷款，deposit-存款，settlement-结算',
    amount DECIMAL(20,2) COMMENT '产品金额',
    start_date DATE COMMENT '生效日期',
    end_date DATE COMMENT '到期日期',
    status ENUM('active','expired','cancelled') DEFAULT 'active' COMMENT '状态：active-有效，expired-过期，cancelled-已取消',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_product_type (product_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户产品表';

-- 客户标签表
CREATE TABLE IF NOT EXISTS biz_customer_tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    customer_id BIGINT NOT NULL COMMENT '客户ID，关联biz_customers.id',
    tag_name VARCHAR(100) NOT NULL COMMENT '标签名称',
    tag_color VARCHAR(20) DEFAULT '#1890ff' COMMENT '标签颜色',
    created_by VARCHAR(50) COMMENT '创建人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户标签表';

-- 客户关系表
CREATE TABLE IF NOT EXISTS biz_customer_relations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    customer_id BIGINT NOT NULL COMMENT '客户ID，关联biz_customers.id',
    related_customer_id BIGINT NOT NULL COMMENT '关联客户ID，关联biz_customers.id',
    relation_type ENUM('related_company','guarantee','equity') NOT NULL COMMENT '关系类型：related_company-关联企业，guarantee-担保关系，equity-股权关系',
    relation_desc VARCHAR(500) COMMENT '关系描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_related_customer_id (related_customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户关系表';

-- 拜访记录表
CREATE TABLE IF NOT EXISTS biz_visits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    visit_no VARCHAR(50) NOT NULL UNIQUE COMMENT '拜访编号，唯一标识',
    customer_id BIGINT NOT NULL COMMENT '客户ID，关联biz_customers.id',
    manager_id VARCHAR(50) NOT NULL COMMENT '客户经理ID，关联sys_users.user_id',
    visit_type ENUM('text','audio') DEFAULT 'text' COMMENT '拜访类型：text-文字记录，audio-语音记录',
    content TEXT COMMENT '拜访内容',
    audio_url VARCHAR(500) COMMENT '语音文件URL',
    audio_duration INT COMMENT '语音时长（秒）',
    status ENUM('intention','follow_up','completed','cancelled') DEFAULT 'intention' COMMENT '状态：intention-有意向，follow_up-跟进中，completed-已完成，cancelled-已取消',
    longitude DECIMAL(10,7) COMMENT '拜访地点经度',
    latitude DECIMAL(10,7) COMMENT '拜访地点纬度',
    location_accuracy DECIMAL(10,2) COMMENT '定位精度（米）',
    visit_date DATE COMMENT '拜访日期',
    visit_time DATETIME COMMENT '拜访时间',
    next_visit_date DATE COMMENT '下次拜访日期',
    reminder_note VARCHAR(500) COMMENT '提醒备注',
    reminder_time DATETIME COMMENT '提醒时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_manager_id (manager_id),
    INDEX idx_visit_date (visit_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拜访记录表';

-- 轨迹表
CREATE TABLE IF NOT EXISTS biz_trajectories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    manager_id VARCHAR(50) NOT NULL COMMENT '客户经理ID，关联sys_users.user_id',
    longitude DECIMAL(10,7) NOT NULL COMMENT '经度',
    latitude DECIMAL(10,7) NOT NULL COMMENT '纬度',
    accuracy DECIMAL(10,2) COMMENT '定位精度（米）',
    altitude DECIMAL(10,2) COMMENT '海拔高度（米）',
    speed DECIMAL(10,2) COMMENT '速度（km/h）',
    heading DECIMAL(10,2) COMMENT '方向角度（度）',
    report_time DATETIME NOT NULL COMMENT '上报时间',
    is_anomaly BOOLEAN DEFAULT FALSE COMMENT '是否异常',
    anomaly_type VARCHAR(30) COMMENT '异常类型',
    anomaly_level ENUM('low','medium','high') COMMENT '异常级别：low-低，medium-中，high-高',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_manager_id (manager_id),
    INDEX idx_report_time (report_time),
    INDEX idx_is_anomaly (is_anomaly)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轨迹表';

-- 任务表
CREATE TABLE IF NOT EXISTS biz_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    task_no VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号，唯一标识',
    task_title VARCHAR(200) NOT NULL COMMENT '任务标题',
    task_desc TEXT COMMENT '任务描述',
    task_type VARCHAR(30) COMMENT '任务类型',
    priority ENUM('high','medium','low') DEFAULT 'medium' COMMENT '优先级：high-高，medium-中，low-低',
    status ENUM('pending','in_progress','completed','cancelled') DEFAULT 'pending' COMMENT '状态：pending-待处理，in_progress-进行中，completed-已完成，cancelled-已取消',
    assignee_id VARCHAR(50) COMMENT '经办人ID，关联sys_users.user_id',
    assigner_id VARCHAR(50) COMMENT '指派人工号',
    org_id VARCHAR(50) COMMENT '所属机构ID',
    due_date DATETIME COMMENT '截止日期',
    completed_at DATETIME COMMENT '完成时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_assignee_id (assignee_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务表';

-- 表单模板表
CREATE TABLE IF NOT EXISTS biz_form_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    template_code VARCHAR(50) NOT NULL UNIQUE COMMENT '模板编码，唯一标识',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    category VARCHAR(50) COMMENT '模板分类',
    description VARCHAR(500) COMMENT '模板描述',
    fields JSON NOT NULL COMMENT '字段定义（JSON格式）',
    version INT DEFAULT 1 COMMENT '版本号',
    status ENUM('draft','published','archived') DEFAULT 'draft' COMMENT '状态：draft-草稿，published-已发布，archived-已归档',
    layout ENUM('single_col','double_col') DEFAULT 'single_col' COMMENT '布局：single_col-单列，double_col-双列',
    prefill_mapping JSON COMMENT '预填充字段映射（JSON格式）',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_template_code (template_code),
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表单模板表';

-- 表单模板版本表
CREATE TABLE IF NOT EXISTS biz_form_template_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    template_id BIGINT NOT NULL COMMENT '模板ID，关联biz_form_templates.id',
    template_code VARCHAR(50) COMMENT '模板编码',
    template_name VARCHAR(200) COMMENT '模板名称',
    category VARCHAR(50) COMMENT '模板分类',
    description VARCHAR(500) COMMENT '模板描述',
    fields JSON NOT NULL COMMENT '字段定义（JSON格式）',
    version INT NOT NULL COMMENT '版本号',
    layout ENUM('single_col','double_col') DEFAULT 'single_col' COMMENT '布局类型',
    prefill_mapping JSON COMMENT '预填充字段映射',
    change_log VARCHAR(500) COMMENT '变更日志',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_template_id (template_id),
    INDEX idx_version (template_id, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表单模板版本表';

-- 报备记录表
CREATE TABLE IF NOT EXISTS biz_filing_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID，自增',
    template_id BIGINT NOT NULL COMMENT '模板ID，关联biz_form_templates.id',
    template_code VARCHAR(50) COMMENT '模板编码',
    template_name VARCHAR(200) COMMENT '模板名称',
    template_version INT DEFAULT 1 COMMENT '模板版本',
    customer_id BIGINT COMMENT '客户ID，关联biz_customers.id',
    customer_name VARCHAR(200) COMMENT '客户名称',
    customer_type ENUM('bank','external') DEFAULT 'external' COMMENT '客户类型',
    form_data JSON COMMENT '表单数据（JSON格式）',
    prefill_data JSON COMMENT '预填充数据（JSON格式）',
    status ENUM('draft','submitted','approved','rejected') DEFAULT 'draft' COMMENT '状态：draft-草稿，submitted-已提交，approved-已审批，rejected-已驳回',
    submitted_at DATETIME COMMENT '提交时间',
    reviewed_by VARCHAR(50) COMMENT '审批人',
    reviewed_at DATETIME COMMENT '审批时间',
    review_note VARCHAR(500) COMMENT '审批意见',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_template_id (template_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报备记录表';

-- ============================================================
-- 第4部分: 基础数据初始化
-- ============================================================

-- 机构类型数据
INSERT IGNORE INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order) VALUES
('head_office', '总行', 1, 1, 'branch', 'active', 1),
('branch', '分行', 2, 2, 'sub_branch', 'active', 2),
('sub_branch', '支行', 3, 3, 'department', 'active', 3),
('department', '部门', 4, 5, 'team', 'active', 4);

-- 组织机构数据
INSERT IGNORE INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by) VALUES
('ORG001', 'WZ-HEAD', '温州银行总行', 'head_office', 1, NULL, NULL, 1, 1, '0577-88998888', '浙江省', '温州市', '鹿城区', '温州市鹿城区市府路525号', '1998-01-01', 'active', 'system'),
('ORG002', 'WZ-LB', '鹿城分行', 'branch', 2, 1, '1', 2, 1, '0577-88818888', '浙江省', '温州市', '鹿城区', '温州市鹿城区车站大道198号', '2001-01-01', 'active', 'system'),
('ORG003', 'WZ-OU', '瓯海分行', 'branch', 2, 1, '1', 2, 2, '0577-86078888', '浙江省', '温州市', '瓯海区', '温州市瓯海区娄桥街道瓯海大道999号', '2003-05-15', 'active', 'system'),
('ORG004', 'WZ-LB-XQ1', '鹿城支行一', 'sub_branch', 3, 2, '1,2', 3, 1, '0577-88811111', '浙江省', '温州市', '鹿城区', '温州市鹿城区黎明西路307号', '2002-03-15', 'active', 'system'),
('ORG005', 'WZ-OU-XQ1', '瓯海支行一', 'sub_branch', 3, 3, '1,3', 3, 1, '0577-86071111', '浙江省', '温州市', '瓯海区', '温州市瓯海区景山街道兴海路288号', '2004-08-20', 'active', 'system'),
('ORG006', 'WZ-LONG', '龙湾分行', 'branch', 2, 1, '1', 2, 3, '0577-86968888', '浙江省', '温州市', '龙湾区', '温州市龙湾区永中街道永宁西路588号', '2008-06-18', 'active', 'system'),
('ORG007', 'WZ-RUI', '瑞安分行', 'branch', 2, 1, '1', 2, 4, '0577-65818888', '浙江省', '温州市', '瑞安市', '瑞安市安阳街道万松东路158号', '2010-03-22', 'active', 'system'),
('ORG008', 'WZ-LEQ', '乐清分行', 'branch', 2, 1, '1', 2, 5, '0577-62588888', '浙江省', '温州市', '乐清市', '乐清市乐成街道宁康东路288号', '2011-08-15', 'active', 'system'),
('ORG009', 'WZ-TAISH', '泰顺支行', 'sub_branch', 3, 1, '1', 3, 1, '0577-67588888', '浙江省', '温州市', '泰顺县', '泰顺县罗阳镇东大街188号', '2015-01-12', 'active', 'system'),
('ORG010', 'WZ-CANGN', '苍南支行', 'sub_branch', 3, 1, '1', 3, 2, '0577-64788888', '浙江省', '温州市', '苍南县', '苍南县灵溪镇人民大道588号', '2014-09-08', 'active', 'system'),
('ORG011', 'WZ-WENCH', '文成支行', 'sub_branch', 3, 1, '1', 3, 3, '0577-67868888', '浙江省', '温州市', '文成县', '文成县大峃镇建设路168号', '2016-04-20', 'active', 'system'),
('ORG012', 'WZ-PINGY', '平阳支行', 'sub_branch', 3, 1, '1', 3, 4, '0577-63638888', '浙江省', '温州市', '平阳县', '平阳县昆阳镇人民路388号', '2013-11-15', 'active', 'system'),
('ORG013', 'WZ-LB-XQ2', '鹿城支行二', 'sub_branch', 3, 2, '1,2', 3, 2, '0577-88828888', '浙江省', '温州市', '鹿城区', '温州市鹿城区人民路352号', '2005-05-10', 'active', 'system'),
('ORG014', 'WZ-LB-XQ3', '鹿城支行三', 'sub_branch', 3, 2, '1,2', 3, 3, '0577-88838888', '浙江省', '温州市', '鹿城区', '温州市鹿城区江滨西路488号', '2007-09-25', 'active', 'system'),
('ORG015', 'WZ-OU-XQ2', '瓯海支行二', 'sub_branch', 3, 3, '1,3', 3, 2, '0577-86088888', '浙江省', '温州市', '瓯海区', '温州市瓯海区新桥街道国鼎路288号', '2009-02-18', 'active', 'system'),
('ORG016', 'WZ-OU-XQ3', '瓯海支行三', 'sub_branch', 3, 3, '1,3', 3, 3, '0577-86098888', '浙江省', '温州市', '瓯海区', '温州市瓯海区梧田街道龙霞路168号', '2012-07-12', 'active', 'system'),
('ORG017', 'WZ-LONG-XQ1', '龙湾支行一', 'sub_branch', 3, 6, '1,6', 3, 1, '0577-86988888', '浙江省', '温州市', '龙湾区', '温州市龙湾区海滨街道沙前街288号', '2010-05-20', 'active', 'system'),
('ORG018', 'WZ-LONG-XQ2', '龙湾支行二', 'sub_branch', 3, 6, '1,6', 3, 2, '0577-86998888', '浙江省', '温州市', '龙湾区', '温州市龙湾区蒲州街道温州大道588号', '2013-03-10', 'active', 'system'),
('ORG019', 'WZ-RUI-XQ1', '瑞安支行一', 'sub_branch', 3, 7, '1,7', 3, 1, '0577-65828888', '浙江省', '温州市', '瑞安市', '瑞安市塘下镇中心路168号', '2011-10-25', 'active', 'system'),
('ORG020', 'WZ-RUI-XQ2', '瑞安支行二', 'sub_branch', 3, 7, '1,7', 3, 2, '0577-65838888', '浙江省', '温州市', '瑞安市', '瑞安市莘塍街道民莘东路388号', '2014-06-18', 'active', 'system'),
('ORG021', 'WZ-LEQ-XQ1', '乐清支行一', 'sub_branch', 3, 8, '1,8', 3, 1, '0577-62598888', '浙江省', '温州市', '乐清市', '乐清市柳市镇柳青南路588号', '2012-12-10', 'active', 'system'),
('ORG022', 'WZ-LEQ-XQ2', '乐清支行二', 'sub_branch', 3, 8, '1,8', 3, 2, '0577-62608888', '浙江省', '温州市', '乐清市', '乐清市虹桥镇飞虹南路288号', '2015-08-22', 'active', 'system'),
('ORG023', 'WZ-LB-DPT1', '鹿城分行营业部', 'department', 4, 2, '1,2', 4, 1, '0577-88818888', '浙江省', '温州市', '鹿城区', '温州市鹿城区车站大道198号1层', '2001-01-01', 'active', 'system'),
('ORG024', 'WZ-OU-DPT1', '瓯海分行营业部', 'department', 4, 3, '1,3', 4, 1, '0577-86078888', '浙江省', '温州市', '瓯海区', '温州市瓯海区娄桥街道瓯海大道999号1层', '2003-05-15', 'active', 'system'),
('ORG025', 'WZ-HEAD-DPT1', '总行营业部', 'department', 4, 1, '1', 4, 1, '0577-88998888', '浙江省', '温州市', '鹿城区', '温州市鹿城区市府路525号1层', '1998-01-01', 'active', 'system');

-- 团队角色数据
INSERT IGNORE INTO sys_team_roles (team_role_code, team_role_name, team_type, description, sort_order, status) VALUES
('team_leader', '团队负责人', 'business', '团队负责人角色', 1, 'active'),
('senior_manager', '高级客户经理', 'business', '高级客户经理角色', 2, 'active'),
('manager', '客户经理', 'business', '客户经理角色', 3, 'active'),
('assistant', '助理客户经理', 'business', '助理客户经理角色', 4, 'active');

-- 系统角色数据
INSERT IGNORE INTO sys_roles (role_id, role_name, role_code, role_type, level, sort_order, description, status) VALUES
('ROLE001', '超级管理员', 'super_admin', 'system', 1, 1, '系统超级管理员', 'active'),
('ROLE002', '系统管理员', 'admin', 'system', 2, 2, '系统管理员', 'active'),
('ROLE003', '部门负责人', 'dept_head', 'business', 3, 3, '部门负责人', 'active'),
('ROLE004', '团队负责人', 'team_leader', 'business', 4, 4, '团队负责人', 'active'),
('ROLE005', '客户经理', 'manager', 'business', 5, 5, '客户经理', 'active');

-- 系统用户数据
INSERT IGNORE INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, created_by) VALUES
('admin', 'EMP001', '系统管理员', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'admin@wzhoubank.com', '13800000001', 'male', 'ORG001', 'system', 'active', 'system'),
('USR002', 'EMP002', '张三', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'zhangsan@wzhoubank.com', '13800000002', 'male', 'ORG004', 'internal', 'active', 'admin'),
('USR003', 'EMP003', '李四', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'lisi@wzhoubank.com', '13800000003', 'female', 'ORG004', 'internal', 'active', 'admin'),
('USR004', 'EMP004', '王五', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'wangwu@wzhoubank.com', '13800000004', 'male', 'ORG005', 'internal', 'active', 'admin');

-- 用户角色关联数据
INSERT IGNORE INTO sys_user_roles (user_id, role_id, assigned_by, status) VALUES
(1, 1, 'system', 'active'),
(2, 5, 'admin', 'active'),
(3, 5, 'admin', 'active'),
(4, 4, 'admin', 'active');

-- 菜单数据
INSERT IGNORE INTO sys_menus (menu_id, menu_name, menu_code, parent_id, level, path, component, menu_type, icon, sort_order, status) VALUES
('MENU001', '系统管理', 'system', NULL, 1, '/system', NULL, 'directory', 'Setting', 99, 'active'),
('MENU002', '用户管理', 'system:user', 1, 2, '/system/users', 'system/UserManage', 'menu', 'User', 1, 'active'),
('MENU003', '角色管理', 'system:role', 1, 2, '/system/roles', 'system/RoleManage', 'menu', 'Lock', 2, 'active'),
('MENU004', '菜单管理', 'system:menu', 1, 2, '/system/menus', 'system/MenuManage', 'menu', 'Menu', 3, 'active'),
('MENU005', '组织管理', 'system:org', 1, 2, '/system/orgs', 'system/OrgManage', 'menu', 'Office', 4, 'active'),
('MENU006', '团队管理', 'system:team', 1, 2, '/system/teams', 'system/TeamManage', 'menu', 'Group', 5, 'active'),
('MENU007', '参数管理', 'system:param', 1, 2, '/system/parameters', 'system/ParamManage', 'menu', 'Tool', 6, 'active'),
('MENU008', '字典管理', 'system:dict', 1, 2, '/system/dictionaries', 'system/DictManage', 'menu', 'Collection', 7, 'active'),
('MENU009', '日志管理', 'system:log', 1, 2, '/system/logs', 'system/LogManage', 'menu', 'Document', 8, 'active'),
('MENU010', '客户管理', 'customer', NULL, 1, '/customers', NULL, 'directory', 'UserFilled', 1, 'active'),
('MENU011', '客户列表', 'customer:list', 10, 2, '/customers/list', 'CustomerList', 'menu', 'List', 1, 'active'),
('MENU012', '拜访管理', 'visit', NULL, 1, '/visits', NULL, 'directory', 'ChatDotRound', 2, 'active'),
('MENU013', '拜访记录', 'visit:list', 12, 2, '/visits/list', 'Visits', 'menu', 'List', 1, 'active'),
('MENU014', '轨迹管理', 'trajectory', NULL, 1, '/trajectory', NULL, 'directory', 'Location', 3, 'active'),
('MENU015', '轨迹查看', 'trajectory:view', 14, 2, '/trajectory/view', 'Trajectory', 'menu', 'MapLocation', 1, 'active'),
('MENU016', '任务管理', 'task', NULL, 1, '/tasks', NULL, 'directory', 'Tickets', 4, 'active'),
('MENU017', '任务列表', 'task:list', 16, 2, '/tasks/list', 'Tasks', 'menu', 'List', 1, 'active'),
('MENU018', '模板管理', 'template', NULL, 1, '/templates', NULL, 'directory', 'Document', 5, 'active'),
('MENU019', '模板列表', 'template:list', 18, 2, '/templates/list', 'TemplateManage', 'menu', 'List', 1, 'active');

-- 菜单权限数据
INSERT IGNORE INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type) VALUES
(2, '创建用户', 'user:create', 'button'),
(2, '删除用户', 'user:delete', 'button'),
(2, '重置密码', 'user:reset_pwd', 'button'),
(2, '分配角色', 'user:assign_role', 'button'),
(2, '锁定用户', 'user:lock', 'button'),
(2, '解锁用户', 'user:unlock', 'button'),
(3, '创建角色', 'role:create', 'button'),
(3, '更新角色', 'role:update', 'button'),
(3, '删除角色', 'role:delete', 'button'),
(3, '分配权限', 'role:assign_perm', 'button'),
(4, '创建菜单', 'menu:create', 'button'),
(4, '更新菜单', 'menu:update', 'button'),
(4, '删除菜单', 'menu:delete', 'button'),
(4, '分配菜单权限', 'menu:assign_perm', 'button'),
(5, '创建组织', 'org:create', 'button'),
(5, '更新组织', 'org:update', 'button'),
(5, '删除组织', 'org:delete', 'button'),
(6, '创建团队', 'team:create', 'button'),
(6, '更新团队', 'team:update', 'button'),
(6, '删除团队', 'team:delete', 'button'),
(6, '添加成员', 'team:add_member', 'button'),
(6, '移除成员', 'team:remove_member', 'button'),
(6, '分配团队角色', 'team:assign_role', 'button'),
(7, '创建参数', 'param:create', 'button'),
(7, '更新参数', 'param:update', 'button'),
(7, '删除参数', 'param:delete', 'button'),
(7, '回滚参数', 'param:rollback', 'button'),
(8, '创建字典', 'dict:create', 'button'),
(8, '更新字典', 'dict:update', 'button'),
(8, '删除字典', 'dict:delete', 'button'),
(8, '导入字典', 'dict:import', 'button');

-- 角色权限关联数据
INSERT IGNORE INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed) VALUES
(1, 2, 'user:create', '创建用户', TRUE),
(1, 2, 'user:delete', '删除用户', TRUE),
(1, 2, 'user:reset_pwd', '重置密码', TRUE),
(1, 2, 'user:assign_role', '分配角色', TRUE),
(1, 2, 'user:lock', '锁定用户', TRUE),
(1, 2, 'user:unlock', '解锁用户', TRUE),
(1, 3, 'role:create', '创建角色', TRUE),
(1, 3, 'role:update', '更新角色', TRUE),
(1, 3, 'role:delete', '删除角色', TRUE),
(1, 3, 'role:assign_perm', '分配权限', TRUE),
(1, 4, 'menu:create', '创建菜单', TRUE),
(1, 4, 'menu:update', '更新菜单', TRUE),
(1, 4, 'menu:delete', '删除菜单', TRUE),
(1, 5, 'org:create', '创建组织', TRUE),
(1, 5, 'org:update', '更新组织', TRUE),
(1, 5, 'org:delete', '删除组织', TRUE),
(1, 6, 'team:create', '创建团队', TRUE),
(1, 6, 'team:update', '更新团队', TRUE),
(1, 6, 'team:delete', '删除团队', TRUE),
(1, 7, 'param:create', '创建参数', TRUE),
(1, 7, 'param:update', '更新参数', TRUE),
(1, 7, 'param:delete', '删除参数', TRUE),
(1, 8, 'dict:create', '创建字典', TRUE),
(1, 8, 'dict:update', '更新字典', TRUE),
(1, 8, 'dict:delete', '删除字典', TRUE);

-- 参数分类数据
INSERT IGNORE INTO sys_parameter_categories (category_code, category_name, level, sort_order, description, status) VALUES
('system', '系统参数', 1, 1, '系统基础参数', 'active'),
('security', '安全参数', 1, 2, '安全相关参数', 'active'),
('business', '业务参数', 1, 3, '业务相关参数', 'active');

-- 系统参数数据
INSERT IGNORE INTO sys_parameters (param_code, param_name, param_value, param_type, param_category, default_value, is_system, status) VALUES
('password_expire_days', '密码过期天数', '90', 'number', 'security', '90', TRUE, 'active'),
('login_max_attempts', '登录最大尝试次数', '5', 'number', 'security', '5', TRUE, 'active'),
('visit_distance_limit', '拜访距离限制(米)', '500', 'number', 'business', '500', FALSE, 'active'),
('trajectory_report_interval', '轨迹上报间隔(秒)', '300', 'number', 'business', '300', FALSE, 'active'),
('system_name', '系统名称', '温州银行小微客户经理展业工作台', 'string', 'system', '温州银行小微客户经理展业工作台', TRUE, 'active');

-- 字典类型数据
INSERT IGNORE INTO sys_dictionary_types (dict_type_code, dict_type_name, is_tree, description, status) VALUES
('industry_type', '行业类型', TRUE, '行业分类字典', 'active'),
('customer_source', '客户来源', FALSE, '客户来源渠道', 'active'),
('visit_purpose', '拜访目的', FALSE, '拜访目的类型', 'active'),
('loan_product', '贷款产品', FALSE, '贷款产品类型', 'active'),
('deposit_product', '存款产品', FALSE, '存款产品类型', 'active');

-- 字典数据
INSERT IGNORE INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status) VALUES
('industry_type', 'manufacturing', '制造业', NULL, 1, 1, FALSE, 'active'),
('industry_type', 'trade', '贸易业', NULL, 1, 2, FALSE, 'active'),
('industry_type', 'service', '服务业', NULL, 1, 3, FALSE, 'active'),
('industry_type', 'agriculture', '农业', NULL, 1, 4, FALSE, 'active'),
('industry_type', 'tech', '科技业', NULL, 1, 5, FALSE, 'active'),
('industry_type', 'food_manufacturing', '食品制造', 'manufacturing', 2, 1, FALSE, 'active'),
('industry_type', 'textile_manufacturing', '纺织制造', 'manufacturing', 2, 2, FALSE, 'active'),
('industry_type', 'wholesale_trade', '批发贸易', 'trade', 2, 1, FALSE, 'active'),
('industry_type', 'retail_trade', '零售贸易', 'trade', 2, 2, FALSE, 'active'),
('customer_source', 'referral', '客户转介', NULL, 1, 1, FALSE, 'active'),
('customer_source', 'outreach', '主动拓展', NULL, 1, 2, TRUE, 'active'),
('customer_source', 'online', '线上渠道', NULL, 1, 3, FALSE, 'active'),
('customer_source', 'event', '活动营销', NULL, 1, 4, FALSE, 'active'),
('visit_purpose', 'pre_loan', '贷前调查', NULL, 1, 1, FALSE, 'active'),
('visit_purpose', 'post_loan', '贷后检查', NULL, 1, 2, FALSE, 'active'),
('visit_purpose', 'daily', '日常拜访', NULL, 1, 3, TRUE, 'active'),
('visit_purpose', 'new_customer', '新客户拓展', NULL, 1, 4, FALSE, 'active'),
('loan_product', 'small_enterprise', '小微企业贷款', NULL, 1, 1, FALSE, 'active'),
('loan_product', 'personal_business', '个人经营性贷款', NULL, 1, 2, FALSE, 'active'),
('loan_product', 'working_capital', '流动资金贷款', NULL, 1, 3, FALSE, 'active'),
('deposit_product', 'current', '活期存款', NULL, 1, 1, FALSE, 'active'),
('deposit_product', 'fixed', '定期存款', NULL, 1, 2, FALSE, 'active'),
('deposit_product', 'large_certificate', '大额存单', NULL, 1, 3, FALSE, 'active');

-- 团队数据
INSERT IGNORE INTO sys_teams (team_id, team_code, team_name, team_type, org_id, leader_id, description, max_members, status) VALUES
('TEAM001', 'TM-LB-XQ1-01', '鹿城支行一小微团队', 'business', 'ORG004', 'USR004', '鹿城支行一小微业务团队', 10, 'active');

-- 团队成员数据
INSERT IGNORE INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES
(1, 4, 1, TRUE, TRUE, '2024-01-01', 'active'),
(1, 2, 3, FALSE, TRUE, '2024-01-15', 'active'),
(1, 3, 3, FALSE, TRUE, '2024-02-01', 'active');

-- ============================================================
-- 第5部分: 脚本执行完成标识
-- ============================================================

SELECT '数据库迁移脚本执行完成' AS result, 'V1.0.0' AS version, NOW() AS execute_time;

/*
================================================================================
脚本执行完成说明:
1. 数据库 'wenzhou_bank' 已创建（如不存在）
2. 所有表结构已创建（含索引和约束）
3. 基础数据已初始化
4. 系统管理员账号: admin / password
5. 测试用户账号: USR002/USR003/USR004 / password
================================================================================
版本历史:
V1.0.0 (2026-05-28) - 初始版本
  - 创建所有系统管理模块表
  - 创建所有业务功能模块表
  - 初始化基础数据
================================================================================
*/