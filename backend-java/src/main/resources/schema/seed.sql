USE wenzhou_bank;

INSERT INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order) VALUES
('head_office', '总行', 1, 1, 'branch', 'active', 1),
('branch', '分行', 2, 2, 'sub_branch', 'active', 2),
('sub_branch', '支行', 3, 3, 'department', 'active', 3),
('department', '部门', 4, 5, 'team', 'active', 4);

INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by) VALUES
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

INSERT INTO sys_team_roles (team_role_code, team_role_name, team_type, description, sort_order, status) VALUES
('team_leader', '团队负责人', 'business', '团队负责人角色', 1, 'active'),
('senior_manager', '高级客户经理', 'business', '高级客户经理角色', 2, 'active'),
('manager', '客户经理', 'business', '客户经理角色', 3, 'active'),
('assistant', '助理客户经理', 'business', '助理客户经理角色', 4, 'active');

INSERT INTO sys_roles (role_id, role_name, role_code, role_type, level, sort_order, description, status) VALUES
('ROLE001', '超级管理员', 'super_admin', 'system', 1, 1, '系统超级管理员', 'active'),
('ROLE002', '系统管理员', 'admin', 'system', 2, 2, '系统管理员', 'active'),
('ROLE003', '部门负责人', 'dept_head', 'business', 3, 3, '部门负责人', 'active'),
('ROLE004', '团队负责人', 'team_leader', 'business', 4, 4, '团队负责人', 'active'),
('ROLE005', '客户经理', 'manager', 'business', 5, 5, '客户经理', 'active');

INSERT INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, created_by) VALUES
('admin', 'EMP001', '系统管理员', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'admin@wzhoubank.com', '13800000001', 'male', 'ORG001', 'system', 'active', 'system'),
('USR002', 'EMP002', '张三', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'zhangsan@wzhoubank.com', '13800000002', 'male', 'ORG004', 'internal', 'active', 'admin'),
('USR003', 'EMP003', '李四', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'lisi@wzhoubank.com', '13800000003', 'female', 'ORG004', 'internal', 'active', 'admin'),
('USR004', 'EMP004', '王五', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'wangwu@wzhoubank.com', '13800000004', 'male', 'ORG005', 'internal', 'active', 'admin');

INSERT INTO sys_user_roles (user_id, role_id, assigned_by, status) VALUES
(1, 1, 'system', 'active'),
(2, 5, 'admin', 'active'),
(3, 5, 'admin', 'active'),
(4, 4, 'admin', 'active');

INSERT INTO sys_menus (menu_id, menu_name, menu_code, parent_id, level, path, component, menu_type, icon, sort_order, status) VALUES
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
('MENU019', '模板列表', 'template:list', 18, 2, '/templates/list', 'TemplateManage', 'menu', 'List', 1, 'active'),
('MENU020', '客户营销场景', 'marketing', NULL, 1, '/marketing-scene', 'MarketingScene', 'menu', 'DataAnalysis', 6, 'active');

INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type) VALUES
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

INSERT INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed) VALUES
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
(1, 8, 'dict:delete', '删除字典', TRUE),
(1, 20, 'marketing:access', '访问营销场景', TRUE);

INSERT INTO sys_parameter_categories (category_code, category_name, level, sort_order, description, status) VALUES
('system', '系统参数', 1, 1, '系统基础参数', 'active'),
('security', '安全参数', 1, 2, '安全相关参数', 'active'),
('business', '业务参数', 1, 3, '业务相关参数', 'active');

INSERT INTO sys_parameters (param_code, param_name, param_value, param_type, param_category, default_value, is_system, status) VALUES
('password_expire_days', '密码过期天数', '90', 'number', 'security', '90', TRUE, 'active'),
('login_max_attempts', '登录最大尝试次数', '5', 'number', 'security', '5', TRUE, 'active'),
('visit_distance_limit', '拜访距离限制(米)', '500', 'number', 'business', '500', FALSE, 'active'),
('trajectory_report_interval', '轨迹上报间隔(秒)', '300', 'number', 'business', '300', FALSE, 'active'),
('system_name', '系统名称', '温州银行小微客户经理展业工作台', 'string', 'system', '温州银行小微客户经理展业工作台', TRUE, 'active');

INSERT INTO sys_dictionary_types (dict_type_code, dict_type_name, is_tree, description, status) VALUES
('industry_type', '行业类型', TRUE, '行业分类字典', 'active'),
('customer_source', '客户来源', FALSE, '客户来源渠道', 'active'),
('visit_purpose', '拜访目的', FALSE, '拜访目的类型', 'active'),
('loan_product', '贷款产品', FALSE, '贷款产品类型', 'active'),
('deposit_product', '存款产品', FALSE, '存款产品类型', 'active');

INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status) VALUES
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

INSERT INTO sys_teams (team_id, team_code, team_name, team_type, org_id, leader_id, description, max_members, status) VALUES
('TEAM001', 'TM-LB-XQ1-01', '鹿城支行一小微团队', 'business', 'ORG004', 'USR004', '鹿城支行一小微业务团队', 10, 'active');

INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES
(1, 4, 1, TRUE, TRUE, '2024-01-01', 'active'),
(1, 2, 3, FALSE, TRUE, '2024-01-15', 'active'),
(1, 3, 3, FALSE, TRUE, '2024-02-01', 'active');

INSERT INTO sys_operation_logs (trace_id, user_id, user_name, org_id, org_name, request_id, operation_type, operation_module, operation_desc, request_method, request_url, request_params, request_body, response_code, operation_status, client_ip, client_device, server_host, execution_time, created_at) VALUES
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'login', 'auth', '用户登录', 'POST', '/api/auth/login', '{}', '{"username":"admin"}', '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 120, NOW() - INTERVAL 2 HOUR),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'query', 'system/users', '查询用户列表', 'GET', '/api/system/users', '{}', NULL, '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 45, NOW() - INTERVAL 1 HOUR 55 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'create', 'system/users', '创建用户', 'POST', '/api/system/users', '{}', '{"userName":"testuser"}', '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 230, NOW() - INTERVAL 1 HOUR 50 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'update', 'system/roles', '更新角色权限', 'PUT', '/api/system/roles/1', '{"id":"1"}', '{"roleName":"超级管理员"}', '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 88, NOW() - INTERVAL 1 HOUR 40 MINUTE),
(UUID(), 'USR002', '张三', 'ORG004', '鹿城支行一', UUID(), 'query', 'customers', '查询客户列表', 'GET', '/api/customers', '{}', NULL, '200', 'success', '192.168.1.101', 'Mozilla/5.0 Chrome/120.0', 'localhost', 67, NOW() - INTERVAL 1 HOUR 30 MINUTE),
(UUID(), 'USR002', '张三', 'ORG004', '鹿城支行一', UUID(), 'create', 'customers', '新增客户', 'POST', '/api/customers', '{}', '{"customerName":"温州某公司"}', '200', 'success', '192.168.1.101', 'Mozilla/5.0 Chrome/120.0', 'localhost', 156, NOW() - INTERVAL 1 HOUR 20 MINUTE),
(UUID(), 'USR003', '李四', 'ORG004', '鹿城支行一', UUID(), 'create', 'visits', '创建拜访记录', 'POST', '/api/visits', '{}', '{"customerName":"测试客户"}', '200', 'success', '192.168.1.102', 'Mozilla/5.0 Chrome/120.0', 'localhost', 98, NOW() - INTERVAL 1 HOUR 10 MINUTE),
(UUID(), 'USR003', '李四', 'ORG004', '鹿城支行一', UUID(), 'update', 'customers', '更新客户信息', 'PUT', '/api/customers/1', '{"id":"1"}', '{"customerName":"温州某公司更新"}', '200', 'success', '192.168.1.102', 'Mozilla/5.0 Chrome/120.0', 'localhost', 76, NOW() - INTERVAL 1 HOUR),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'delete', 'system/users', '删除用户', 'DELETE', '/api/system/users/999', '{"id":"999"}', NULL, '404', 'failure', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 34, NOW() - INTERVAL 50 MINUTE),
(UUID(), 'USR002', '张三', 'ORG004', '鹿城支行一', UUID(), 'query', 'tasks', '查询任务列表', 'GET', '/api/tasks', '{}', NULL, '200', 'success', '192.168.1.101', 'Mozilla/5.0 Chrome/120.0', 'localhost', 55, NOW() - INTERVAL 45 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'update', 'system/parameters', '更新系统参数', 'PUT', '/api/system/parameters/1', '{"id":"1"}', '{"paramValue":"120"}', '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 42, NOW() - INTERVAL 40 MINUTE),
(UUID(), 'USR004', '王五', 'ORG005', '瓯海支行一', UUID(), 'create', 'visits', '创建拜访记录', 'POST', '/api/visits', '{}', '{"customerName":"新客户"}', '200', 'success', '192.168.1.103', 'Mozilla/5.0 Chrome/120.0', 'localhost', 112, NOW() - INTERVAL 35 MINUTE),
(UUID(), 'USR004', '王五', 'ORG005', '瓯海支行一', UUID(), 'query', 'trajectory', '查询轨迹数据', 'GET', '/api/trajectory/report', '{}', NULL, '200', 'success', '192.168.1.103', 'Mozilla/5.0 Chrome/120.0', 'localhost', 200, NOW() - INTERVAL 30 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'export', 'system/users', '导出用户数据', 'GET', '/api/system/users/export', '{}', NULL, '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 350, NOW() - INTERVAL 25 MINUTE),
(UUID(), 'USR002', '张三', 'ORG004', '鹿城支行一', UUID(), 'create', 'customers', '新增客户失败-重复编号', 'POST', '/api/customers', '{}', '{"customerNo":"DUPLICATE"}', '409', 'failure', '192.168.1.101', 'Mozilla/5.0 Chrome/120.0', 'localhost', 28, NOW() - INTERVAL 20 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'login', 'auth', '用户登录', 'POST', '/api/auth/login', '{}', '{"username":"admin"}', '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 95, NOW() - INTERVAL 15 MINUTE),
(UUID(), 'USR003', '李四', 'ORG004', '鹿城支行一', UUID(), 'update', 'visits', '更新拜访记录', 'PUT', '/api/visits/1', '{"id":"1"}', '{"visitResult":"已完成"}', '200', 'success', '192.168.1.102', 'Mozilla/5.0 Chrome/120.0', 'localhost', 63, NOW() - INTERVAL 10 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'query', 'system/dictionaries', '查询字典数据', 'GET', '/api/system/dictionaries', '{}', NULL, '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 38, NOW() - INTERVAL 5 MINUTE),
(UUID(), 'USR002', '张三', 'ORG004', '鹿城支行一', UUID(), 'delete', 'tasks', '删除任务', 'DELETE', '/api/tasks/5', '{"id":"5"}', NULL, '200', 'success', '192.168.1.101', 'Mozilla/5.0 Chrome/120.0', 'localhost', 29, NOW() - INTERVAL 3 MINUTE),
(UUID(), 'admin', '系统管理员', 'ORG001', '温州银行总行', UUID(), 'query', 'system/logs', '查询操作日志', 'GET', '/api/system/logs', '{}', NULL, '200', 'success', '192.168.1.100', 'Mozilla/5.0 Chrome/120.0', 'localhost', 52, NOW());
