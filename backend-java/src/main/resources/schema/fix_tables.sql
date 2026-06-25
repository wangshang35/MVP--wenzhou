CREATE TABLE IF NOT EXISTS biz_customers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_no VARCHAR(50) NOT NULL UNIQUE,
  customer_name VARCHAR(200) NOT NULL,
  customer_type VARCHAR(30) NOT NULL DEFAULT 'bank',
  industry VARCHAR(100),
  address VARCHAR(500),
  longitude DECIMAL(10,7),
  latitude DECIMAL(10,7),
  contact_name VARCHAR(100),
  contact_phone VARCHAR(20),
  contact_position VARCHAR(100),
  manager_id VARCHAR(50),
  org_id VARCHAR(50),
  status VARCHAR(30) NOT NULL DEFAULT 'potential',
  created_by VARCHAR(50),
  updated_by VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_customer_products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  product_id VARCHAR(50),
  product_name VARCHAR(200),
  product_type VARCHAR(30) NOT NULL DEFAULT 'loan',
  amount DECIMAL(20,2),
  start_date DATE,
  end_date DATE,
  status VARCHAR(30) NOT NULL DEFAULT 'active',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_customer_relations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  related_customer_id BIGINT NOT NULL,
  relation_type VARCHAR(30) NOT NULL DEFAULT 'related_company',
  relation_desc VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_customer_tags (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  tag_name VARCHAR(100) NOT NULL,
  tag_color VARCHAR(20) DEFAULT '#1890ff',
  created_by VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_form_templates (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  template_code VARCHAR(50) NOT NULL UNIQUE,
  template_name VARCHAR(200) NOT NULL,
  category VARCHAR(50),
  description VARCHAR(500),
  fields TEXT NOT NULL,
  version INT DEFAULT 1,
  status VARCHAR(30) NOT NULL DEFAULT 'draft',
  layout VARCHAR(30) DEFAULT 'single_col',
  prefill_mapping TEXT,
  created_by VARCHAR(50),
  updated_by VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_form_template_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  template_id BIGINT NOT NULL,
  template_code VARCHAR(50),
  template_name VARCHAR(200),
  category VARCHAR(50),
  description VARCHAR(500),
  fields TEXT NOT NULL,
  version INT NOT NULL,
  layout VARCHAR(30) DEFAULT 'single_col',
  prefill_mapping TEXT,
  change_log VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_filing_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  template_id BIGINT NOT NULL,
  template_code VARCHAR(50),
  template_name VARCHAR(200),
  template_version INT DEFAULT 1,
  customer_id BIGINT,
  customer_name VARCHAR(200),
  customer_type VARCHAR(30) DEFAULT 'bank',
  form_data TEXT,
  prefill_data TEXT,
  status VARCHAR(30) NOT NULL DEFAULT 'draft',
  submitted_at DATETIME,
  reviewed_by VARCHAR(50),
  reviewed_at DATETIME,
  review_note VARCHAR(500),
  created_by VARCHAR(50),
  updated_by VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_tasks (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  task_no VARCHAR(50) NOT NULL UNIQUE,
  task_title VARCHAR(200) NOT NULL,
  task_desc TEXT,
  task_type VARCHAR(30),
  priority VARCHAR(30) NOT NULL DEFAULT 'medium',
  status VARCHAR(30) NOT NULL DEFAULT 'pending',
  assignee_id VARCHAR(50),
  assigner_id VARCHAR(50),
  org_id VARCHAR(50),
  due_date DATETIME,
  completed_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_trajectories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  manager_id VARCHAR(50) NOT NULL,
  longitude DECIMAL(10,7) NOT NULL,
  latitude DECIMAL(10,7) NOT NULL,
  accuracy DECIMAL(10,2),
  altitude DECIMAL(10,2),
  speed DECIMAL(10,2),
  heading DECIMAL(10,2),
  report_time DATETIME NOT NULL,
  is_anomaly BOOLEAN DEFAULT FALSE,
  anomaly_type VARCHAR(30),
  anomaly_level VARCHAR(30) DEFAULT 'low',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS biz_visits (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  visit_no VARCHAR(50) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL,
  manager_id VARCHAR(50) NOT NULL,
  visit_type VARCHAR(30) NOT NULL DEFAULT 'text',
  content TEXT,
  audio_url VARCHAR(500),
  audio_duration INT,
  status VARCHAR(30) NOT NULL DEFAULT 'intention',
  longitude DECIMAL(10,7),
  latitude DECIMAL(10,7),
  location_accuracy DECIMAL(10,2),
  visit_date DATE,
  visit_time DATETIME,
  next_visit_date DATE,
  reminder_note VARCHAR(500),
  reminder_time DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sys_menu_permissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  menu_id BIGINT NOT NULL,
  permission_name VARCHAR(100) NOT NULL,
  permission_code VARCHAR(100) NOT NULL,
  permission_type VARCHAR(30),
  description VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sys_parameter_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  category_code VARCHAR(50) NOT NULL UNIQUE,
  category_name VARCHAR(100) NOT NULL,
  parent_id BIGINT,
  level INT DEFAULT 1,
  sort_order INT DEFAULT 0,
  description VARCHAR(500),
  status VARCHAR(30) NOT NULL DEFAULT 'active',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sys_parameter_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  param_id BIGINT NOT NULL,
  version INT NOT NULL,
  old_value TEXT,
  new_value TEXT,
  changed_by VARCHAR(50),
  change_reason VARCHAR(500),
  changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sys_role_permissions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  action_code VARCHAR(100) NOT NULL,
  action_name VARCHAR(100),
  allowed BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sys_team_members (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  team_role_id BIGINT,
  is_leader BOOLEAN DEFAULT FALSE,
  is_primary BOOLEAN DEFAULT FALSE,
  join_date DATE,
  leave_date DATE,
  leave_reason VARCHAR(500),
  status VARCHAR(30) NOT NULL DEFAULT 'active',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

RENAME TABLE sys_system_parameters TO sys_parameters;

INSERT IGNORE INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, manager_id, org_id, status, created_by) VALUES
('CUST001', '温州科技有限公司', 'bank', 'tech', '温州市鹿城区科技园区A栋', 120.6508000, 28.0189000, '张先生', '13800138001', 'user_manager', 'org_branch1', 'active', 'user_admin'),
('CUST002', '浙江贸易集团', 'bank', 'trade', '温州市龙湾区商务中心', 120.8100000, 27.9900000, '李女士', '13900139002', 'user_manager', 'org_branch1', 'active', 'user_admin'),
('CUST003', '温州制造有限公司', 'bank', 'manufacturing', '温州市瓯海区工业园区', 120.6200000, 28.0100000, '王先生', '13700137003', 'user_staff', 'org_branch2', 'active', 'user_admin'),
('CUST004', '华东电子科技', 'bank', 'tech', '温州市乐清市电子城', 120.9800000, 28.1100000, '赵女士', '13600136004', 'user_staff', 'org_branch2', 'active', 'user_admin'),
('CUST005', '温州金融服务公司', 'external', 'service', '温州市鹿城区金融街', 120.6700000, 28.0050000, '陈先生', '13500135005', 'user_manager', 'org_branch1', 'potential', 'user_admin');

INSERT IGNORE INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status) VALUES
(1, 'LOAN001', '企业经营贷', 'loan', 5000000.00, '2026-01-01', '2027-01-01', 'active'),
(1, 'DEP001', '对公定期存款', 'deposit', 12000000.00, '2025-06-01', NULL, 'active'),
(1, 'SET001', '对公结算账户', 'settlement', 3500000.00, '2025-01-01', NULL, 'active'),
(2, 'LOAN002', '信用贷款', 'loan', 2000000.00, '2026-02-01', '2027-02-01', 'active'),
(2, 'DEP002', '活期存款', 'deposit', 8000000.00, '2025-03-01', NULL, 'active');

INSERT IGNORE INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by) VALUES
(1, '重点客户', '#f5222d', 'user_admin'),
(1, '科技行业', '#1890ff', 'user_admin'),
(1, '高净值', '#fa8c16', 'user_admin'),
(2, '贸易行业', '#1890ff', 'user_admin'),
(2, '长期合作', '#52c41a', 'user_admin'),
(3, '制造业', '#1890ff', 'user_admin'),
(4, '新客户', '#722ed1', 'user_admin');

INSERT IGNORE INTO biz_customer_relations (customer_id, related_customer_id, relation_type, relation_desc) VALUES
(1, 2, 'related_company', '母公司关系'),
(1, 3, 'equity', '控股关系'),
(2, 4, 'guarantee', '担保关系');

INSERT IGNORE INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, visit_date, visit_time) VALUES
('VIS20260428001', 1, 'user_manager', 'text', '讨论新产品合作事宜', 'completed', '2026-04-28', '2026-04-28 14:30:00'),
('VIS20260428002', 2, 'user_manager', 'text', '项目跟进', 'completed', '2026-04-28', '2026-04-28 10:15:00'),
('VIS20260429001', 3, 'user_staff', 'text', '产品演示', 'intention', '2026-04-29', '2026-04-29 09:00:00'),
('VIS20260429002', 4, 'user_staff', 'text', '合同签署', 'intention', '2026-04-29', '2026-04-29 14:00:00'),
('VIS20260430001', 5, 'user_manager', 'text', '财务审计', 'intention', '2026-04-30', '2026-04-30 10:30:00');

INSERT IGNORE INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date) VALUES
('TASK001', '拜访温州科技有限公司', '讨论新产品合作方案', 'visit', 'high', 'pending', 'user_manager', 'user_admin', 'org_branch1', '2026-05-02 18:00:00'),
('TASK002', '跟进浙江贸易集团贷款审批', '催促审批流程', 'follow_up', 'high', 'in_progress', 'user_staff', 'user_admin', 'org_branch1', '2026-04-30 18:00:00'),
('TASK003', '整理华东电子科技财务报表', '', 'document', 'medium', 'pending', 'user_staff', 'user_admin', 'org_branch2', '2026-05-05 18:00:00'),
('TASK004', '提交月度客户拜访总结', '汇总本月所有拜访记录和成果', 'report', 'medium', 'in_progress', 'user_manager', 'user_admin', 'org_branch1', '2026-04-30 18:00:00'),
('TASK005', '更新客户风险评估报告', '', 'review', 'low', 'pending', 'user_staff', 'user_admin', 'org_branch2', '2026-05-10 18:00:00');

INSERT IGNORE INTO biz_form_templates (template_code, template_name, category, description, fields, version, status, layout, created_by) VALUES
('TPL_CUSTOMER_BASIC', '客户基本信息表', 'customer', '客户基本信息采集', '[{"key":"customerName","label":"客户名称","type":"input","required":true},{"key":"customerType","label":"客户类型","type":"select","options":["bank","external"],"required":true},{"key":"industry","label":"行业","type":"input"},{"key":"address","label":"地址","type":"textarea"},{"key":"contactName","label":"联系人","type":"input"},{"key":"contactPhone","label":"联系电话","type":"input"}]', 1, 'published', 'double_col', 'user_admin'),
('TPL_VISIT_RECORD', '拜访记录表', 'visit', '客户拜访信息记录', '[{"key":"visitDate","label":"拜访日期","type":"date","required":true},{"key":"visitType","label":"拜访类型","type":"select","options":["text","audio"]},{"key":"content","label":"拜访内容","type":"textarea","required":true},{"key":"nextVisitDate","label":"下次拜访日期","type":"date"}]', 1, 'published', 'single_col', 'user_admin'),
('TPL_CREDIT_APPLY', '授信申请表', 'loan', '客户授信申请', '[{"key":"customerName","label":"客户名称","type":"input","required":true},{"key":"applyAmount","label":"申请金额","type":"number","required":true},{"key":"loanTerm","label":"贷款期限","type":"select","options":["6个月","12个月","24个月","36个月"]},{"key":"purpose","label":"贷款用途","type":"textarea","required":true}]', 1, 'draft', 'double_col', 'user_admin');

INSERT IGNORE INTO sys_parameter_categories (category_code, category_name, description, status) VALUES
('system', '系统参数', '系统基础参数', 'active'),
('security', '安全参数', '安全相关参数', 'active'),
('business', '业务参数', '业务相关参数', 'active');

INSERT IGNORE INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description) VALUES
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '创建用户', 'user:create', 'button', '创建新用户'),
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '删除用户', 'user:delete', 'button', '删除用户'),
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '重置密码', 'user:reset_pwd', 'button', '重置用户密码'),
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '分配角色', 'user:assign_role', 'button', '分配用户角色'),
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '锁定用户', 'user:lock', 'button', '锁定用户'),
((SELECT id FROM sys_menus WHERE menu_id='menu_users'), '解锁用户', 'user:unlock', 'button', '解锁用户'),
((SELECT id FROM sys_menus WHERE menu_id='menu_roles'), '创建角色', 'role:create', 'button', '创建新角色'),
((SELECT id FROM sys_menus WHERE menu_id='menu_roles'), '更新角色', 'role:update', 'button', '更新角色'),
((SELECT id FROM sys_menus WHERE menu_id='menu_roles'), '删除角色', 'role:delete', 'button', '删除角色'),
((SELECT id FROM sys_menus WHERE menu_id='menu_roles'), '分配权限', 'role:assign_perm', 'button', '分配角色权限'),
((SELECT id FROM sys_menus WHERE menu_id='menu_menus'), '创建菜单', 'menu:create', 'button', '创建新菜单'),
((SELECT id FROM sys_menus WHERE menu_id='menu_menus'), '更新菜单', 'menu:update', 'button', '更新菜单'),
((SELECT id FROM sys_menus WHERE menu_id='menu_menus'), '删除菜单', 'menu:delete', 'button', '删除菜单'),
((SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), '创建组织', 'org:create', 'button', '创建新组织'),
((SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), '更新组织', 'org:update', 'button', '更新组织'),
((SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), '删除组织', 'org:delete', 'button', '删除组织'),
((SELECT id FROM sys_menus WHERE menu_id='menu_teams'), '创建团队', 'team:create', 'button', '创建新团队'),
((SELECT id FROM sys_menus WHERE menu_id='menu_teams'), '更新团队', 'team:update', 'button', '更新团队'),
((SELECT id FROM sys_menus WHERE menu_id='menu_teams'), '删除团队', 'team:delete', 'button', '删除团队'),
((SELECT id FROM sys_menus WHERE menu_id='menu_teams'), '添加成员', 'team:add_member', 'button', '添加团队成员'),
((SELECT id FROM sys_menus WHERE menu_id='menu_teams'), '移除成员', 'team:remove_member', 'button', '移除团队成员'),
((SELECT id FROM sys_menus WHERE menu_id='menu_params'), '创建参数', 'param:create', 'button', '创建系统参数'),
((SELECT id FROM sys_menus WHERE menu_id='menu_params'), '更新参数', 'param:update', 'button', '更新系统参数'),
((SELECT id FROM sys_menus WHERE menu_id='menu_params'), '删除参数', 'param:delete', 'button', '删除系统参数'),
((SELECT id FROM sys_menus WHERE menu_id='menu_params'), '回滚参数', 'param:rollback', 'button', '回滚参数版本'),
((SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), '创建字典', 'dict:create', 'button', '创建字典'),
((SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), '更新字典', 'dict:update', 'button', '更新字典'),
((SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), '删除字典', 'dict:delete', 'button', '删除字典');

INSERT IGNORE INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed) VALUES
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:create', '创建用户', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:delete', '删除用户', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:reset_pwd', '重置密码', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:assign_role', '分配角色', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:lock', '锁定用户', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_users'), 'user:unlock', '解锁用户', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_roles'), 'role:create', '创建角色', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_roles'), 'role:update', '更新角色', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_roles'), 'role:delete', '删除角色', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_roles'), 'role:assign_perm', '分配权限', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_menus'), 'menu:create', '创建菜单', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_menus'), 'menu:update', '更新菜单', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_menus'), 'menu:delete', '删除菜单', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), 'org:create', '创建组织', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), 'org:update', '更新组织', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_orgs'), 'org:delete', '删除组织', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_teams'), 'team:create', '创建团队', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_teams'), 'team:update', '更新团队', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_teams'), 'team:delete', '删除团队', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_params'), 'param:create', '创建参数', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_params'), 'param:update', '更新参数', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_params'), 'param:delete', '删除参数', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), 'dict:create', '创建字典', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), 'dict:update', '更新字典', TRUE),
((SELECT id FROM sys_roles WHERE role_id='role_super_admin'), (SELECT id FROM sys_menus WHERE menu_id='menu_dicts'), 'dict:delete', '删除字典', TRUE);

INSERT IGNORE INTO sys_team_members (team_id, user_id, is_leader, is_primary, join_date, status) VALUES
((SELECT id FROM sys_teams WHERE team_id='team_001'), (SELECT id FROM sys_users WHERE user_id='user_admin'), TRUE, TRUE, '2025-01-01', 'active'),
((SELECT id FROM sys_teams WHERE team_id='team_001'), (SELECT id FROM sys_users WHERE user_id='user_manager'), FALSE, TRUE, '2025-02-01', 'active'),
((SELECT id FROM sys_teams WHERE team_id='team_001'), (SELECT id FROM sys_users WHERE user_id='user_staff'), FALSE, TRUE, '2025-03-01', 'active');
