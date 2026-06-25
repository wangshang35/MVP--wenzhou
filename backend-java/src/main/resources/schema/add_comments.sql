USE wenzhou_bank;

-- ============================================================
-- sys_users 用户表
-- ============================================================
ALTER TABLE sys_users COMMENT='系统用户表';
ALTER TABLE sys_users MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_users MODIFY COLUMN user_id varchar(50) NOT NULL COMMENT '用户业务ID，唯一标识';
ALTER TABLE sys_users MODIFY COLUMN employee_no varchar(30) DEFAULT NULL COMMENT '员工编号，企业内部员工标识';
ALTER TABLE sys_users MODIFY COLUMN user_name varchar(100) NOT NULL COMMENT '用户姓名';
ALTER TABLE sys_users MODIFY COLUMN password varchar(200) NOT NULL COMMENT '密码（加密存储）';
ALTER TABLE sys_users MODIFY COLUMN salt varchar(100) DEFAULT NULL COMMENT '加密盐值';
ALTER TABLE sys_users MODIFY COLUMN email varchar(100) DEFAULT NULL COMMENT '邮箱地址';
ALTER TABLE sys_users MODIFY COLUMN phone varchar(20) DEFAULT NULL COMMENT '固定电话';
ALTER TABLE sys_users MODIFY COLUMN mobile varchar(20) DEFAULT NULL COMMENT '手机号码';
ALTER TABLE sys_users MODIFY COLUMN gender enum('male','female','unknown') DEFAULT 'unknown' COMMENT '性别：male-男，female-女，unknown-未知';
ALTER TABLE sys_users MODIFY COLUMN birth_date date DEFAULT NULL COMMENT '出生日期';
ALTER TABLE sys_users MODIFY COLUMN avatar varchar(500) DEFAULT NULL COMMENT '头像URL地址';
ALTER TABLE sys_users MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '所属机构ID，关联sys_organizations.org_id';
ALTER TABLE sys_users MODIFY COLUMN team_id varchar(50) DEFAULT NULL COMMENT '所属团队ID，关联sys_teams.team_id';
ALTER TABLE sys_users MODIFY COLUMN user_type enum('internal','external','system') DEFAULT 'internal' COMMENT '用户类型：internal-内部员工，external-外部用户，system-系统用户';
ALTER TABLE sys_users MODIFY COLUMN status enum('active','inactive','locked','expired','deleted') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，locked-锁定，expired-过期，deleted-删除';
ALTER TABLE sys_users MODIFY COLUMN lock_reason varchar(200) DEFAULT NULL COMMENT '锁定原因';
ALTER TABLE sys_users MODIFY COLUMN locked_at datetime DEFAULT NULL COMMENT '锁定时间';
ALTER TABLE sys_users MODIFY COLUMN login_attempts int DEFAULT '0' COMMENT '登录失败次数';
ALTER TABLE sys_users MODIFY COLUMN last_login_at datetime DEFAULT NULL COMMENT '最后登录时间';
ALTER TABLE sys_users MODIFY COLUMN last_login_ip varchar(50) DEFAULT NULL COMMENT '最后登录IP';
ALTER TABLE sys_users MODIFY COLUMN last_login_device varchar(200) DEFAULT NULL COMMENT '最后登录设备信息';
ALTER TABLE sys_users MODIFY COLUMN password_changed_at datetime DEFAULT NULL COMMENT '密码最后修改时间';
ALTER TABLE sys_users MODIFY COLUMN password_expire_at datetime DEFAULT NULL COMMENT '密码过期时间';
ALTER TABLE sys_users MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_users MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_users MODIFY COLUMN deleted_at datetime DEFAULT NULL COMMENT '删除时间（软删除）';
ALTER TABLE sys_users MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_users MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_roles 角色表
-- ============================================================
ALTER TABLE sys_roles COMMENT='系统角色表';
ALTER TABLE sys_roles MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_roles MODIFY COLUMN role_id varchar(50) NOT NULL COMMENT '角色业务ID，唯一标识';
ALTER TABLE sys_roles MODIFY COLUMN role_name varchar(100) NOT NULL COMMENT '角色名称';
ALTER TABLE sys_roles MODIFY COLUMN role_code varchar(50) NOT NULL COMMENT '角色编码，唯一标识';
ALTER TABLE sys_roles MODIFY COLUMN role_type enum('system','business','custom') DEFAULT 'business' COMMENT '角色类型：system-系统角色，business-业务角色，custom-自定义角色';
ALTER TABLE sys_roles MODIFY COLUMN parent_id bigint DEFAULT NULL COMMENT '父角色ID，支持角色层级';
ALTER TABLE sys_roles MODIFY COLUMN level int DEFAULT '1' COMMENT '角色层级';
ALTER TABLE sys_roles MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_roles MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '角色描述';
ALTER TABLE sys_roles MODIFY COLUMN status enum('active','inactive','deleted') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用，deleted-删除';
ALTER TABLE sys_roles MODIFY COLUMN permissions json DEFAULT NULL COMMENT '权限定义（JSON格式）';
ALTER TABLE sys_roles MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_roles MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_roles MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_roles MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_menus 菜单表
-- ============================================================
ALTER TABLE sys_menus COMMENT='系统菜单表';
ALTER TABLE sys_menus MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_menus MODIFY COLUMN menu_id varchar(50) NOT NULL COMMENT '菜单业务ID，唯一标识';
ALTER TABLE sys_menus MODIFY COLUMN menu_name varchar(100) NOT NULL COMMENT '菜单名称';
ALTER TABLE sys_menus MODIFY COLUMN menu_code varchar(100) NOT NULL COMMENT '菜单编码，唯一标识';
ALTER TABLE sys_menus MODIFY COLUMN parent_id varchar(50) DEFAULT NULL COMMENT '父菜单ID，支持多级菜单';
ALTER TABLE sys_menus MODIFY COLUMN level int DEFAULT '1' COMMENT '菜单层级';
ALTER TABLE sys_menus MODIFY COLUMN path varchar(500) DEFAULT NULL COMMENT '路由路径';
ALTER TABLE sys_menus MODIFY COLUMN component varchar(200) DEFAULT NULL COMMENT '组件路径';
ALTER TABLE sys_menus MODIFY COLUMN redirect varchar(500) DEFAULT NULL COMMENT '重定向路径';
ALTER TABLE sys_menus MODIFY COLUMN menu_type enum('directory','menu','button','link') DEFAULT 'menu' COMMENT '菜单类型：directory-目录，menu-菜单，button-按钮，link-链接';
ALTER TABLE sys_menus MODIFY COLUMN icon varchar(100) DEFAULT NULL COMMENT '菜单图标';
ALTER TABLE sys_menus MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_menus MODIFY COLUMN is_external tinyint(1) DEFAULT '0' COMMENT '是否外部链接';
ALTER TABLE sys_menus MODIFY COLUMN is_cache tinyint(1) DEFAULT '0' COMMENT '是否缓存';
ALTER TABLE sys_menus MODIFY COLUMN is_hidden tinyint(1) DEFAULT '0' COMMENT '是否隐藏';
ALTER TABLE sys_menus MODIFY COLUMN is_always_show bit(1) DEFAULT b'0' COMMENT '是否始终显示';
ALTER TABLE sys_menus MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_menus MODIFY COLUMN permissions json DEFAULT NULL COMMENT '权限定义（JSON格式）';
ALTER TABLE sys_menus MODIFY COLUMN meta json DEFAULT NULL COMMENT '菜单元数据（JSON格式）';
ALTER TABLE sys_menus MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_menus MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_menus MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_menus MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_menu_permissions 菜单权限表
-- ============================================================
ALTER TABLE sys_menu_permissions COMMENT='菜单权限表';
ALTER TABLE sys_menu_permissions MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_menu_permissions MODIFY COLUMN menu_id bigint NOT NULL COMMENT '菜单ID，关联sys_menus.id';
ALTER TABLE sys_menu_permissions MODIFY COLUMN permission_name varchar(100) NOT NULL COMMENT '权限名称';
ALTER TABLE sys_menu_permissions MODIFY COLUMN permission_code varchar(100) NOT NULL COMMENT '权限编码';
ALTER TABLE sys_menu_permissions MODIFY COLUMN permission_type varchar(30) DEFAULT NULL COMMENT '权限类型';
ALTER TABLE sys_menu_permissions MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '权限描述';
ALTER TABLE sys_menu_permissions MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- sys_user_roles 用户角色关联表
-- ============================================================
ALTER TABLE sys_user_roles COMMENT='用户角色关联表';
ALTER TABLE sys_user_roles MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_user_roles MODIFY COLUMN user_id bigint NOT NULL COMMENT '用户ID，关联sys_users.id';
ALTER TABLE sys_user_roles MODIFY COLUMN role_id bigint NOT NULL COMMENT '角色ID，关联sys_roles.id';
ALTER TABLE sys_user_roles MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '机构ID（数据权限范围）';
ALTER TABLE sys_user_roles MODIFY COLUMN assigned_by varchar(50) DEFAULT NULL COMMENT '分配人';
ALTER TABLE sys_user_roles MODIFY COLUMN assigned_at datetime(6) DEFAULT NULL COMMENT '分配时间';
ALTER TABLE sys_user_roles MODIFY COLUMN effective_start_date datetime(6) DEFAULT NULL COMMENT '生效开始时间';
ALTER TABLE sys_user_roles MODIFY COLUMN effective_end_date datetime(6) DEFAULT NULL COMMENT '生效结束时间';
ALTER TABLE sys_user_roles MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-有效，inactive-无效';
ALTER TABLE sys_user_roles MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_user_roles MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_role_permissions 角色权限关联表
-- ============================================================
ALTER TABLE sys_role_permissions COMMENT='角色权限关联表';
ALTER TABLE sys_role_permissions MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_role_permissions MODIFY COLUMN role_id bigint NOT NULL COMMENT '角色ID，关联sys_roles.id';
ALTER TABLE sys_role_permissions MODIFY COLUMN menu_id bigint NOT NULL COMMENT '菜单ID，关联sys_menus.id';
ALTER TABLE sys_role_permissions MODIFY COLUMN action_code varchar(100) NOT NULL COMMENT '操作编码';
ALTER TABLE sys_role_permissions MODIFY COLUMN action_name varchar(100) DEFAULT NULL COMMENT '操作名称';
ALTER TABLE sys_role_permissions MODIFY COLUMN allowed bit(1) DEFAULT b'1' COMMENT '是否允许';
ALTER TABLE sys_role_permissions MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- sys_organizations 组织机构表
-- ============================================================
ALTER TABLE sys_organizations COMMENT='组织机构表';
ALTER TABLE sys_organizations MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_organizations MODIFY COLUMN org_id varchar(50) NOT NULL COMMENT '机构业务ID，唯一标识';
ALTER TABLE sys_organizations MODIFY COLUMN org_code varchar(50) NOT NULL COMMENT '机构编码，唯一标识';
ALTER TABLE sys_organizations MODIFY COLUMN org_name varchar(200) NOT NULL COMMENT '机构名称';
ALTER TABLE sys_organizations MODIFY COLUMN org_type varchar(30) DEFAULT NULL COMMENT '机构类型，关联sys_organization_types.type_code';
ALTER TABLE sys_organizations MODIFY COLUMN org_level int DEFAULT '1' COMMENT '机构级别（总行/分行/支行等）';
ALTER TABLE sys_organizations MODIFY COLUMN parent_id bigint DEFAULT NULL COMMENT '父机构ID，关联sys_organizations.id';
ALTER TABLE sys_organizations MODIFY COLUMN parent_path varchar(500) DEFAULT NULL COMMENT '父机构路径，用逗号分隔';
ALTER TABLE sys_organizations MODIFY COLUMN level int DEFAULT '1' COMMENT '树层级';
ALTER TABLE sys_organizations MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_organizations MODIFY COLUMN leader_user_id varchar(50) DEFAULT NULL COMMENT '负责人用户ID，关联sys_users.user_id';
ALTER TABLE sys_organizations MODIFY COLUMN contact_phone varchar(20) DEFAULT NULL COMMENT '联系电话';
ALTER TABLE sys_organizations MODIFY COLUMN contact_email varchar(100) DEFAULT NULL COMMENT '联系邮箱';
ALTER TABLE sys_organizations MODIFY COLUMN address json DEFAULT NULL COMMENT '地址信息（JSON格式，含省市区）';
ALTER TABLE sys_organizations MODIFY COLUMN province varchar(50) DEFAULT NULL COMMENT '省份';
ALTER TABLE sys_organizations MODIFY COLUMN city varchar(50) DEFAULT NULL COMMENT '城市';
ALTER TABLE sys_organizations MODIFY COLUMN district varchar(50) DEFAULT NULL COMMENT '区县';
ALTER TABLE sys_organizations MODIFY COLUMN detail_address varchar(500) DEFAULT NULL COMMENT '详细地址';
ALTER TABLE sys_organizations MODIFY COLUMN longitude decimal(10,7) DEFAULT NULL COMMENT '经度';
ALTER TABLE sys_organizations MODIFY COLUMN latitude decimal(10,7) DEFAULT NULL COMMENT '纬度';
ALTER TABLE sys_organizations MODIFY COLUMN is_virtual tinyint(1) DEFAULT '0' COMMENT '是否虚拟机构';
ALTER TABLE sys_organizations MODIFY COLUMN status enum('active','inactive','abolished') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，abolished-撤销';
ALTER TABLE sys_organizations MODIFY COLUMN establish_date date DEFAULT NULL COMMENT '成立日期';
ALTER TABLE sys_organizations MODIFY COLUMN abolish_date date DEFAULT NULL COMMENT '撤销日期';
ALTER TABLE sys_organizations MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_organizations MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_organizations MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_organizations MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_organization_types 机构类型表
-- ============================================================
ALTER TABLE sys_organization_types COMMENT='机构类型表';
ALTER TABLE sys_organization_types MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_organization_types MODIFY COLUMN type_code varchar(30) NOT NULL COMMENT '类型编码，唯一标识';
ALTER TABLE sys_organization_types MODIFY COLUMN type_name varchar(100) NOT NULL COMMENT '类型名称';
ALTER TABLE sys_organization_types MODIFY COLUMN min_level int DEFAULT '1' COMMENT '最小层级';
ALTER TABLE sys_organization_types MODIFY COLUMN max_level int DEFAULT '10' COMMENT '最大层级';
ALTER TABLE sys_organization_types MODIFY COLUMN allowed_child_types varchar(500) DEFAULT NULL COMMENT '允许的子类型，逗号分隔';
ALTER TABLE sys_organization_types MODIFY COLUMN level_range json DEFAULT NULL COMMENT '层级范围（JSON格式）';
ALTER TABLE sys_organization_types MODIFY COLUMN attributes json DEFAULT NULL COMMENT '扩展属性（JSON格式）';
ALTER TABLE sys_organization_types MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '类型描述';
ALTER TABLE sys_organization_types MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_organization_types MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_organization_types MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_organization_types MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_organization_types MODIFY COLUMN created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE sys_organization_types MODIFY COLUMN updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- ============================================================
-- sys_teams 团队表
-- ============================================================
ALTER TABLE sys_teams COMMENT='团队表';
ALTER TABLE sys_teams MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_teams MODIFY COLUMN team_id varchar(50) NOT NULL COMMENT '团队业务ID，唯一标识';
ALTER TABLE sys_teams MODIFY COLUMN team_code varchar(50) NOT NULL COMMENT '团队编码，唯一标识';
ALTER TABLE sys_teams MODIFY COLUMN team_name varchar(200) NOT NULL COMMENT '团队名称';
ALTER TABLE sys_teams MODIFY COLUMN team_type varchar(30) DEFAULT NULL COMMENT '团队类型';
ALTER TABLE sys_teams MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '所属机构ID，关联sys_organizations.org_id';
ALTER TABLE sys_teams MODIFY COLUMN leader_id varchar(50) DEFAULT NULL COMMENT '团队负责人ID，关联sys_users.user_id';
ALTER TABLE sys_teams MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '团队描述';
ALTER TABLE sys_teams MODIFY COLUMN max_members int DEFAULT '50' COMMENT '最大成员数';
ALTER TABLE sys_teams MODIFY COLUMN status enum('active','inactive','dissolved') DEFAULT 'active' COMMENT '状态：active-正常，inactive-停用，dissolved-解散';
ALTER TABLE sys_teams MODIFY COLUMN dissolve_date datetime(6) DEFAULT NULL COMMENT '解散日期';
ALTER TABLE sys_teams MODIFY COLUMN dissolve_reason varchar(500) DEFAULT NULL COMMENT '解散原因';
ALTER TABLE sys_teams MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_teams MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_teams MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_teams MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_team_members 团队成员表
-- ============================================================
ALTER TABLE sys_team_members COMMENT='团队成员表';
ALTER TABLE sys_team_members MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_team_members MODIFY COLUMN team_id bigint NOT NULL COMMENT '团队ID，关联sys_teams.id';
ALTER TABLE sys_team_members MODIFY COLUMN user_id bigint NOT NULL COMMENT '用户ID，关联sys_users.id';
ALTER TABLE sys_team_members MODIFY COLUMN team_role_id bigint DEFAULT NULL COMMENT '团队角色ID，关联sys_team_roles.id';
ALTER TABLE sys_team_members MODIFY COLUMN is_leader bit(1) DEFAULT b'0' COMMENT '是否为负责人';
ALTER TABLE sys_team_members MODIFY COLUMN is_primary bit(1) DEFAULT b'0' COMMENT '是否为主团队';
ALTER TABLE sys_team_members MODIFY COLUMN join_date date DEFAULT NULL COMMENT '加入日期';
ALTER TABLE sys_team_members MODIFY COLUMN leave_date date DEFAULT NULL COMMENT '离开日期';
ALTER TABLE sys_team_members MODIFY COLUMN leave_reason varchar(500) DEFAULT NULL COMMENT '离开原因';
ALTER TABLE sys_team_members MODIFY COLUMN status enum('active','inactive','left') DEFAULT 'active' COMMENT '状态：active-在职，inactive-停用，left-已离开';
ALTER TABLE sys_team_members MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_team_members MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_parameters 系统参数表
-- ============================================================
ALTER TABLE sys_parameters COMMENT='系统参数表';
ALTER TABLE sys_parameters MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_parameters MODIFY COLUMN param_code varchar(100) NOT NULL COMMENT '参数编码，唯一标识';
ALTER TABLE sys_parameters MODIFY COLUMN param_name varchar(200) NOT NULL COMMENT '参数名称';
ALTER TABLE sys_parameters MODIFY COLUMN param_value text DEFAULT NULL COMMENT '参数值';
ALTER TABLE sys_parameters MODIFY COLUMN param_type enum('string','number','bool','date','json','xml') DEFAULT 'string' COMMENT '参数类型：string-字符串，number-数字，bool-布尔，date-日期，json-JSON，xml-XML';
ALTER TABLE sys_parameters MODIFY COLUMN param_category varchar(50) DEFAULT NULL COMMENT '参数分类，关联sys_parameter_categories.category_code';
ALTER TABLE sys_parameters MODIFY COLUMN default_value text DEFAULT NULL COMMENT '默认值';
ALTER TABLE sys_parameters MODIFY COLUMN is_secret bit(1) DEFAULT b'0' COMMENT '是否敏感参数（加密存储）';
ALTER TABLE sys_parameters MODIFY COLUMN is_system bit(1) DEFAULT b'0' COMMENT '是否系统参数（不可修改）';
ALTER TABLE sys_parameters MODIFY COLUMN version int DEFAULT '1' COMMENT '版本号';
ALTER TABLE sys_parameters MODIFY COLUMN effective_date datetime(6) DEFAULT NULL COMMENT '生效日期';
ALTER TABLE sys_parameters MODIFY COLUMN expire_date datetime(6) DEFAULT NULL COMMENT '过期日期';
ALTER TABLE sys_parameters MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_parameters MODIFY COLUMN valid_values text DEFAULT NULL COMMENT '有效值范围（JSON格式）';
ALTER TABLE sys_parameters MODIFY COLUMN value_min decimal(20,6) DEFAULT NULL COMMENT '数值最小值';
ALTER TABLE sys_parameters MODIFY COLUMN value_max decimal(20,6) DEFAULT NULL COMMENT '数值最大值';
ALTER TABLE sys_parameters MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_parameters MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_parameters MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_parameters MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_parameter_categories 参数分类表
-- ============================================================
ALTER TABLE sys_parameter_categories COMMENT='参数分类表';
ALTER TABLE sys_parameter_categories MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_parameter_categories MODIFY COLUMN category_code varchar(50) NOT NULL COMMENT '分类编码，唯一标识';
ALTER TABLE sys_parameter_categories MODIFY COLUMN category_name varchar(100) NOT NULL COMMENT '分类名称';
ALTER TABLE sys_parameter_categories MODIFY COLUMN parent_id bigint DEFAULT NULL COMMENT '父分类ID，支持多级分类';
ALTER TABLE sys_parameter_categories MODIFY COLUMN level int DEFAULT '1' COMMENT '分类层级';
ALTER TABLE sys_parameter_categories MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_parameter_categories MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '分类描述';
ALTER TABLE sys_parameter_categories MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_parameter_categories MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_parameter_categories MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_parameter_history 参数变更历史表
-- ============================================================
ALTER TABLE sys_parameter_history COMMENT='参数变更历史表';
ALTER TABLE sys_parameter_history MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_parameter_history MODIFY COLUMN param_id bigint NOT NULL COMMENT '参数ID，关联sys_parameters.id';
ALTER TABLE sys_parameter_history MODIFY COLUMN version int NOT NULL COMMENT '版本号';
ALTER TABLE sys_parameter_history MODIFY COLUMN old_value text DEFAULT NULL COMMENT '变更前值';
ALTER TABLE sys_parameter_history MODIFY COLUMN new_value text DEFAULT NULL COMMENT '变更后值';
ALTER TABLE sys_parameter_history MODIFY COLUMN changed_by varchar(50) DEFAULT NULL COMMENT '变更人';
ALTER TABLE sys_parameter_history MODIFY COLUMN changed_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '变更时间';
ALTER TABLE sys_parameter_history MODIFY COLUMN change_reason varchar(500) DEFAULT NULL COMMENT '变更原因';

-- ============================================================
-- sys_dictionary_types 字典类型表
-- ============================================================
ALTER TABLE sys_dictionary_types COMMENT='字典类型表';
ALTER TABLE sys_dictionary_types MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_dictionary_types MODIFY COLUMN dict_type_code varchar(50) NOT NULL COMMENT '字典类型编码，唯一标识';
ALTER TABLE sys_dictionary_types MODIFY COLUMN dict_type_name varchar(100) NOT NULL COMMENT '字典类型名称';
ALTER TABLE sys_dictionary_types MODIFY COLUMN is_tree bit(1) DEFAULT b'0' COMMENT '是否树形结构';
ALTER TABLE sys_dictionary_types MODIFY COLUMN parent_type_id bigint DEFAULT NULL COMMENT '父类型ID';
ALTER TABLE sys_dictionary_types MODIFY COLUMN code_prefix varchar(20) DEFAULT NULL COMMENT '编码前缀';
ALTER TABLE sys_dictionary_types MODIFY COLUMN code_length int DEFAULT '4' COMMENT '编码长度';
ALTER TABLE sys_dictionary_types MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '类型描述';
ALTER TABLE sys_dictionary_types MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_dictionary_types MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_dictionary_types MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_dictionary_data 字典数据表
-- ============================================================
ALTER TABLE sys_dictionary_data COMMENT='字典数据表';
ALTER TABLE sys_dictionary_data MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_dictionary_data MODIFY COLUMN dict_type_code varchar(50) NOT NULL COMMENT '字典类型编码，关联sys_dictionary_types.dict_type_code';
ALTER TABLE sys_dictionary_data MODIFY COLUMN dict_code varchar(100) NOT NULL COMMENT '字典项编码';
ALTER TABLE sys_dictionary_data MODIFY COLUMN dict_value varchar(500) NOT NULL COMMENT '字典项值（显示值）';
ALTER TABLE sys_dictionary_data MODIFY COLUMN parent_dict_code varchar(100) DEFAULT NULL COMMENT '父字典项编码（树形结构）';
ALTER TABLE sys_dictionary_data MODIFY COLUMN level int DEFAULT '1' COMMENT '层级';
ALTER TABLE sys_dictionary_data MODIFY COLUMN sort_order int DEFAULT '0' COMMENT '排序号';
ALTER TABLE sys_dictionary_data MODIFY COLUMN is_default bit(1) DEFAULT b'0' COMMENT '是否默认值';
ALTER TABLE sys_dictionary_data MODIFY COLUMN status enum('active','inactive') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用';
ALTER TABLE sys_dictionary_data MODIFY COLUMN attributes json DEFAULT NULL COMMENT '扩展属性（JSON格式）';
ALTER TABLE sys_dictionary_data MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE sys_dictionary_data MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- sys_operation_logs 操作日志表
-- ============================================================
ALTER TABLE sys_operation_logs COMMENT='操作日志表';
ALTER TABLE sys_operation_logs MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_operation_logs MODIFY COLUMN trace_id varchar(50) DEFAULT NULL COMMENT '追踪ID，用于链路追踪';
ALTER TABLE sys_operation_logs MODIFY COLUMN user_id varchar(50) DEFAULT NULL COMMENT '操作用户ID，关联sys_users.user_id';
ALTER TABLE sys_operation_logs MODIFY COLUMN user_name varchar(100) DEFAULT NULL COMMENT '操作用户姓名';
ALTER TABLE sys_operation_logs MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '操作人所属机构ID';
ALTER TABLE sys_operation_logs MODIFY COLUMN org_name varchar(200) DEFAULT NULL COMMENT '操作人所属机构名称';
ALTER TABLE sys_operation_logs MODIFY COLUMN session_id varchar(100) DEFAULT NULL COMMENT '会话ID';
ALTER TABLE sys_operation_logs MODIFY COLUMN request_id varchar(100) DEFAULT NULL COMMENT '请求ID';
ALTER TABLE sys_operation_logs MODIFY COLUMN operation_type varchar(30) DEFAULT NULL COMMENT '操作类型：create-新增，update-更新，delete-删除，query-查询，export-导出等';
ALTER TABLE sys_operation_logs MODIFY COLUMN operation_module varchar(50) DEFAULT NULL COMMENT '操作模块';
ALTER TABLE sys_operation_logs MODIFY COLUMN operation_desc varchar(500) DEFAULT NULL COMMENT '操作描述';
ALTER TABLE sys_operation_logs MODIFY COLUMN request_method varchar(10) DEFAULT NULL COMMENT '请求方法：GET/POST/PUT/DELETE等';
ALTER TABLE sys_operation_logs MODIFY COLUMN request_url varchar(500) DEFAULT NULL COMMENT '请求URL';
ALTER TABLE sys_operation_logs MODIFY COLUMN request_params text DEFAULT NULL COMMENT '请求参数';
ALTER TABLE sys_operation_logs MODIFY COLUMN request_body text DEFAULT NULL COMMENT '请求体';
ALTER TABLE sys_operation_logs MODIFY COLUMN response_code varchar(10) DEFAULT NULL COMMENT '响应码';
ALTER TABLE sys_operation_logs MODIFY COLUMN response_message varchar(500) DEFAULT NULL COMMENT '响应消息';
ALTER TABLE sys_operation_logs MODIFY COLUMN operation_status enum('success','failure','partial') DEFAULT 'success' COMMENT '操作状态：success-成功，failure-失败，partial-部分成功';
ALTER TABLE sys_operation_logs MODIFY COLUMN error_code varchar(50) DEFAULT NULL COMMENT '错误码';
ALTER TABLE sys_operation_logs MODIFY COLUMN error_message text DEFAULT NULL COMMENT '错误信息';
ALTER TABLE sys_operation_logs MODIFY COLUMN client_ip varchar(50) DEFAULT NULL COMMENT '客户端IP';
ALTER TABLE sys_operation_logs MODIFY COLUMN client_device varchar(200) DEFAULT NULL COMMENT '客户端设备信息';
ALTER TABLE sys_operation_logs MODIFY COLUMN client_browser varchar(200) DEFAULT NULL COMMENT '客户端浏览器';
ALTER TABLE sys_operation_logs MODIFY COLUMN client_os varchar(100) DEFAULT NULL COMMENT '客户端操作系统';
ALTER TABLE sys_operation_logs MODIFY COLUMN server_host varchar(100) DEFAULT NULL COMMENT '服务端主机';
ALTER TABLE sys_operation_logs MODIFY COLUMN execution_time int DEFAULT NULL COMMENT '执行时间（毫秒）';
ALTER TABLE sys_operation_logs MODIFY COLUMN business_key varchar(100) DEFAULT NULL COMMENT '业务主键';
ALTER TABLE sys_operation_logs MODIFY COLUMN before_data json DEFAULT NULL COMMENT '变更前数据';
ALTER TABLE sys_operation_logs MODIFY COLUMN after_data json DEFAULT NULL COMMENT '变更后数据';
ALTER TABLE sys_operation_logs MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- sys_system_parameters 系统参数配置表
-- ============================================================
ALTER TABLE sys_system_parameters COMMENT='系统参数配置表';
ALTER TABLE sys_system_parameters MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_id varchar(50) DEFAULT NULL COMMENT '参数业务ID';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_code varchar(100) DEFAULT NULL COMMENT '参数编码';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_name varchar(200) DEFAULT NULL COMMENT '参数名称';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_value text DEFAULT NULL COMMENT '参数值';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_type enum('string','number','boolean','date','json','xml') DEFAULT NULL COMMENT '参数类型：string-字符串，number-数字，boolean-布尔，date-日期，json-JSON，xml-XML';
ALTER TABLE sys_system_parameters MODIFY COLUMN param_category varchar(50) DEFAULT NULL COMMENT '参数分类';
ALTER TABLE sys_system_parameters MODIFY COLUMN valid_values json DEFAULT NULL COMMENT '有效值范围（JSON格式）';
ALTER TABLE sys_system_parameters MODIFY COLUMN value_range json DEFAULT NULL COMMENT '值范围（JSON格式）';
ALTER TABLE sys_system_parameters MODIFY COLUMN default_value text DEFAULT NULL COMMENT '默认值';
ALTER TABLE sys_system_parameters MODIFY COLUMN is_secret tinyint(1) DEFAULT '0' COMMENT '是否敏感参数';
ALTER TABLE sys_system_parameters MODIFY COLUMN is_system tinyint(1) DEFAULT '0' COMMENT '是否系统参数（不可修改）';
ALTER TABLE sys_system_parameters MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '参数描述';
ALTER TABLE sys_system_parameters MODIFY COLUMN version int DEFAULT '1' COMMENT '版本号';
ALTER TABLE sys_system_parameters MODIFY COLUMN status enum('active','inactive','draft') DEFAULT 'active' COMMENT '状态：active-启用，inactive-停用，draft-草稿';
ALTER TABLE sys_system_parameters MODIFY COLUMN change_log json DEFAULT NULL COMMENT '变更日志（JSON格式）';
ALTER TABLE sys_system_parameters MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE sys_system_parameters MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE sys_system_parameters MODIFY COLUMN createdAt datetime DEFAULT NULL COMMENT '创建时间';
ALTER TABLE sys_system_parameters MODIFY COLUMN updatedAt datetime DEFAULT NULL COMMENT '更新时间';

-- ============================================================
-- biz_customers 客户表
-- ============================================================
ALTER TABLE biz_customers COMMENT='客户表';
ALTER TABLE biz_customers MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_customers MODIFY COLUMN customer_no varchar(50) NOT NULL COMMENT '客户编号，唯一标识';
ALTER TABLE biz_customers MODIFY COLUMN customer_name varchar(200) NOT NULL COMMENT '客户名称';
ALTER TABLE biz_customers MODIFY COLUMN customer_type enum('bank','external') DEFAULT 'external' COMMENT '客户类型：bank-银行内部，external-外部客户';
ALTER TABLE biz_customers MODIFY COLUMN industry varchar(100) DEFAULT NULL COMMENT '所属行业';
ALTER TABLE biz_customers MODIFY COLUMN address varchar(500) DEFAULT NULL COMMENT '客户地址';
ALTER TABLE biz_customers MODIFY COLUMN longitude decimal(10,7) DEFAULT NULL COMMENT '经度';
ALTER TABLE biz_customers MODIFY COLUMN latitude decimal(10,7) DEFAULT NULL COMMENT '纬度';
ALTER TABLE biz_customers MODIFY COLUMN contact_name varchar(100) DEFAULT NULL COMMENT '联系人姓名';
ALTER TABLE biz_customers MODIFY COLUMN contact_phone varchar(20) DEFAULT NULL COMMENT '联系人电话';
ALTER TABLE biz_customers MODIFY COLUMN contact_position varchar(100) DEFAULT NULL COMMENT '联系人职位';
ALTER TABLE biz_customers MODIFY COLUMN manager_id varchar(50) DEFAULT NULL COMMENT '客户经理ID，关联sys_users.user_id';
ALTER TABLE biz_customers MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '所属机构ID，关联sys_organizations.org_id';
ALTER TABLE biz_customers MODIFY COLUMN status enum('potential','active','inactive') DEFAULT 'potential' COMMENT '状态：potential-潜在客户，active-活跃客户，inactive-停用';
ALTER TABLE biz_customers MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE biz_customers MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE biz_customers MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_customers MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_customer_products 客户产品表
-- ============================================================
ALTER TABLE biz_customer_products COMMENT='客户产品表';
ALTER TABLE biz_customer_products MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_customer_products MODIFY COLUMN customer_id bigint NOT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_customer_products MODIFY COLUMN product_id varchar(50) DEFAULT NULL COMMENT '产品ID';
ALTER TABLE biz_customer_products MODIFY COLUMN product_name varchar(200) DEFAULT NULL COMMENT '产品名称';
ALTER TABLE biz_customer_products MODIFY COLUMN product_type enum('loan','deposit','settlement') NOT NULL COMMENT '产品类型：loan-贷款，deposit-存款，settlement-结算';
ALTER TABLE biz_customer_products MODIFY COLUMN amount decimal(20,2) DEFAULT NULL COMMENT '产品金额';
ALTER TABLE biz_customer_products MODIFY COLUMN start_date date DEFAULT NULL COMMENT '生效日期';
ALTER TABLE biz_customer_products MODIFY COLUMN end_date date DEFAULT NULL COMMENT '到期日期';
ALTER TABLE biz_customer_products MODIFY COLUMN status enum('active','expired','cancelled') DEFAULT 'active' COMMENT '状态：active-有效，expired-过期，cancelled-已取消';
ALTER TABLE biz_customer_products MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_customer_products MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_customer_tags 客户标签表
-- ============================================================
ALTER TABLE biz_customer_tags COMMENT='客户标签表';
ALTER TABLE biz_customer_tags MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_customer_tags MODIFY COLUMN customer_id bigint NOT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_customer_tags MODIFY COLUMN tag_name varchar(100) NOT NULL COMMENT '标签名称';
ALTER TABLE biz_customer_tags MODIFY COLUMN tag_color varchar(20) DEFAULT '#1890ff' COMMENT '标签颜色';
ALTER TABLE biz_customer_tags MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE biz_customer_tags MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- biz_customer_relations 客户关系表
-- ============================================================
ALTER TABLE biz_customer_relations COMMENT='客户关系表';
ALTER TABLE biz_customer_relations MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_customer_relations MODIFY COLUMN customer_id bigint NOT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_customer_relations MODIFY COLUMN related_customer_id bigint NOT NULL COMMENT '关联客户ID，关联biz_customers.id';
ALTER TABLE biz_customer_relations MODIFY COLUMN relation_type enum('related_company','guarantee','equity') NOT NULL COMMENT '关系类型：related_company-关联企业，guarantee-担保关系，equity-股权关系';
ALTER TABLE biz_customer_relations MODIFY COLUMN relation_desc varchar(500) DEFAULT NULL COMMENT '关系描述';
ALTER TABLE biz_customer_relations MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- biz_visits 拜访记录表
-- ============================================================
ALTER TABLE biz_visits COMMENT='拜访记录表';
ALTER TABLE biz_visits MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_visits MODIFY COLUMN visit_no varchar(50) NOT NULL COMMENT '拜访编号，唯一标识';
ALTER TABLE biz_visits MODIFY COLUMN customer_id bigint NOT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_visits MODIFY COLUMN manager_id varchar(50) NOT NULL COMMENT '客户经理ID，关联sys_users.user_id';
ALTER TABLE biz_visits MODIFY COLUMN visit_type enum('text','audio') DEFAULT 'text' COMMENT '拜访类型：text-文字记录，audio-语音记录';
ALTER TABLE biz_visits MODIFY COLUMN content text DEFAULT NULL COMMENT '拜访内容';
ALTER TABLE biz_visits MODIFY COLUMN audio_url varchar(500) DEFAULT NULL COMMENT '语音文件URL';
ALTER TABLE biz_visits MODIFY COLUMN audio_duration int DEFAULT NULL COMMENT '语音时长（秒）';
ALTER TABLE biz_visits MODIFY COLUMN status enum('intention','follow_up','completed','cancelled') DEFAULT 'intention' COMMENT '状态：intention-有意向，follow_up-跟进中，completed-已完成，cancelled-已取消';
ALTER TABLE biz_visits MODIFY COLUMN longitude decimal(10,7) DEFAULT NULL COMMENT '拜访地点经度';
ALTER TABLE biz_visits MODIFY COLUMN latitude decimal(10,7) DEFAULT NULL COMMENT '拜访地点纬度';
ALTER TABLE biz_visits MODIFY COLUMN location_accuracy decimal(10,2) DEFAULT NULL COMMENT '定位精度（米）';
ALTER TABLE biz_visits MODIFY COLUMN visit_date date DEFAULT NULL COMMENT '拜访日期';
ALTER TABLE biz_visits MODIFY COLUMN visit_time datetime(6) DEFAULT NULL COMMENT '拜访时间';
ALTER TABLE biz_visits MODIFY COLUMN next_visit_date date DEFAULT NULL COMMENT '下次拜访日期';
ALTER TABLE biz_visits MODIFY COLUMN reminder_note varchar(500) DEFAULT NULL COMMENT '提醒备注';
ALTER TABLE biz_visits MODIFY COLUMN reminder_time datetime(6) DEFAULT NULL COMMENT '提醒时间';
ALTER TABLE biz_visits MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_visits MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_trajectories 轨迹表
-- ============================================================
ALTER TABLE biz_trajectories COMMENT='轨迹表';
ALTER TABLE biz_trajectories MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_trajectories MODIFY COLUMN manager_id varchar(50) NOT NULL COMMENT '客户经理ID，关联sys_users.user_id';
ALTER TABLE biz_trajectories MODIFY COLUMN longitude decimal(10,7) NOT NULL COMMENT '经度';
ALTER TABLE biz_trajectories MODIFY COLUMN latitude decimal(10,7) NOT NULL COMMENT '纬度';
ALTER TABLE biz_trajectories MODIFY COLUMN accuracy decimal(10,2) DEFAULT NULL COMMENT '定位精度（米）';
ALTER TABLE biz_trajectories MODIFY COLUMN altitude decimal(10,2) DEFAULT NULL COMMENT '海拔高度（米）';
ALTER TABLE biz_trajectories MODIFY COLUMN speed decimal(10,2) DEFAULT NULL COMMENT '速度（km/h）';
ALTER TABLE biz_trajectories MODIFY COLUMN heading decimal(10,2) DEFAULT NULL COMMENT '方向角度（度）';
ALTER TABLE biz_trajectories MODIFY COLUMN report_time datetime(6) NOT NULL COMMENT '上报时间';
ALTER TABLE biz_trajectories MODIFY COLUMN is_anomaly bit(1) DEFAULT b'0' COMMENT '是否异常';
ALTER TABLE biz_trajectories MODIFY COLUMN anomaly_type varchar(30) DEFAULT NULL COMMENT '异常类型';
ALTER TABLE biz_trajectories MODIFY COLUMN anomaly_level enum('low','medium','high') DEFAULT NULL COMMENT '异常级别：low-低，medium-中，high-高';
ALTER TABLE biz_trajectories MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- biz_tasks 任务表
-- ============================================================
ALTER TABLE biz_tasks COMMENT='任务表';
ALTER TABLE biz_tasks MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_tasks MODIFY COLUMN task_no varchar(50) NOT NULL COMMENT '任务编号，唯一标识';
ALTER TABLE biz_tasks MODIFY COLUMN task_title varchar(200) NOT NULL COMMENT '任务标题';
ALTER TABLE biz_tasks MODIFY COLUMN task_desc text DEFAULT NULL COMMENT '任务描述';
ALTER TABLE biz_tasks MODIFY COLUMN task_type varchar(30) DEFAULT NULL COMMENT '任务类型';
ALTER TABLE biz_tasks MODIFY COLUMN priority enum('high','medium','low') DEFAULT 'medium' COMMENT '优先级：high-高，medium-中，low-低';
ALTER TABLE biz_tasks MODIFY COLUMN status enum('pending','in_progress','completed','cancelled') DEFAULT 'pending' COMMENT '状态：pending-待处理，in_progress-进行中，completed-已完成，cancelled-已取消';
ALTER TABLE biz_tasks MODIFY COLUMN assignee_id varchar(50) DEFAULT NULL COMMENT '经办人ID，关联sys_users.user_id';
ALTER TABLE biz_tasks MODIFY COLUMN assigner_id varchar(50) DEFAULT NULL COMMENT '指派人工号';
ALTER TABLE biz_tasks MODIFY COLUMN org_id varchar(50) DEFAULT NULL COMMENT '所属机构ID';
ALTER TABLE biz_tasks MODIFY COLUMN due_date datetime(6) DEFAULT NULL COMMENT '截止日期';
ALTER TABLE biz_tasks MODIFY COLUMN completed_at datetime(6) DEFAULT NULL COMMENT '完成时间';
ALTER TABLE biz_tasks MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_tasks MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_form_templates 表单模板表
-- ============================================================
ALTER TABLE biz_form_templates COMMENT='表单模板表';
ALTER TABLE biz_form_templates MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_form_templates MODIFY COLUMN template_code varchar(50) NOT NULL COMMENT '模板编码，唯一标识';
ALTER TABLE biz_form_templates MODIFY COLUMN template_name varchar(200) NOT NULL COMMENT '模板名称';
ALTER TABLE biz_form_templates MODIFY COLUMN category varchar(50) DEFAULT NULL COMMENT '模板分类';
ALTER TABLE biz_form_templates MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '模板描述';
ALTER TABLE biz_form_templates MODIFY COLUMN fields json NOT NULL COMMENT '字段定义（JSON格式）';
ALTER TABLE biz_form_templates MODIFY COLUMN version int DEFAULT '1' COMMENT '版本号';
ALTER TABLE biz_form_templates MODIFY COLUMN status enum('draft','published','archived') DEFAULT 'draft' COMMENT '状态：draft-草稿，published-已发布，archived-已归档';
ALTER TABLE biz_form_templates MODIFY COLUMN layout enum('single_col','double_col') DEFAULT 'single_col' COMMENT '布局：single_col-单列，double_col-双列';
ALTER TABLE biz_form_templates MODIFY COLUMN prefill_mapping json DEFAULT NULL COMMENT '预填充字段映射（JSON格式）';
ALTER TABLE biz_form_templates MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE biz_form_templates MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE biz_form_templates MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_form_templates MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_form_template_versions 表单模板版本表
-- ============================================================
ALTER TABLE biz_form_template_versions COMMENT='表单模板版本表';
ALTER TABLE biz_form_template_versions MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_form_template_versions MODIFY COLUMN template_id bigint NOT NULL COMMENT '模板ID，关联biz_form_templates.id';
ALTER TABLE biz_form_template_versions MODIFY COLUMN template_code varchar(50) DEFAULT NULL COMMENT '模板编码';
ALTER TABLE biz_form_template_versions MODIFY COLUMN template_name varchar(200) DEFAULT NULL COMMENT '模板名称';
ALTER TABLE biz_form_template_versions MODIFY COLUMN category varchar(50) DEFAULT NULL COMMENT '模板分类';
ALTER TABLE biz_form_template_versions MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '模板描述';
ALTER TABLE biz_form_template_versions MODIFY COLUMN fields json NOT NULL COMMENT '字段定义（JSON格式）';
ALTER TABLE biz_form_template_versions MODIFY COLUMN version int NOT NULL COMMENT '版本号';
ALTER TABLE biz_form_template_versions MODIFY COLUMN layout enum('single_col','double_col') DEFAULT 'single_col' COMMENT '布局类型';
ALTER TABLE biz_form_template_versions MODIFY COLUMN prefill_mapping json DEFAULT NULL COMMENT '预填充字段映射';
ALTER TABLE biz_form_template_versions MODIFY COLUMN change_log varchar(500) DEFAULT NULL COMMENT '变更日志';
ALTER TABLE biz_form_template_versions MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- biz_filing_records 报备记录表
-- ============================================================
ALTER TABLE biz_filing_records COMMENT='报备记录表';
ALTER TABLE biz_filing_records MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_filing_records MODIFY COLUMN template_id bigint NOT NULL COMMENT '模板ID，关联biz_form_templates.id';
ALTER TABLE biz_filing_records MODIFY COLUMN template_code varchar(50) DEFAULT NULL COMMENT '模板编码';
ALTER TABLE biz_filing_records MODIFY COLUMN template_name varchar(200) DEFAULT NULL COMMENT '模板名称';
ALTER TABLE biz_filing_records MODIFY COLUMN template_version int DEFAULT '1' COMMENT '模板版本';
ALTER TABLE biz_filing_records MODIFY COLUMN customer_id bigint DEFAULT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_filing_records MODIFY COLUMN customer_name varchar(200) DEFAULT NULL COMMENT '客户名称';
ALTER TABLE biz_filing_records MODIFY COLUMN customer_type enum('bank','external') DEFAULT 'external' COMMENT '客户类型';
ALTER TABLE biz_filing_records MODIFY COLUMN form_data json DEFAULT NULL COMMENT '表单数据（JSON格式）';
ALTER TABLE biz_filing_records MODIFY COLUMN prefill_data json DEFAULT NULL COMMENT '预填充数据（JSON格式）';
ALTER TABLE biz_filing_records MODIFY COLUMN status enum('draft','submitted','approved','rejected') DEFAULT 'draft' COMMENT '状态：draft-草稿，submitted-已提交，approved-已审批，rejected-已驳回';
ALTER TABLE biz_filing_records MODIFY COLUMN submitted_at datetime(6) DEFAULT NULL COMMENT '提交时间';
ALTER TABLE biz_filing_records MODIFY COLUMN reviewed_by varchar(50) DEFAULT NULL COMMENT '审批人';
ALTER TABLE biz_filing_records MODIFY COLUMN reviewed_at datetime(6) DEFAULT NULL COMMENT '审批时间';
ALTER TABLE biz_filing_records MODIFY COLUMN review_note varchar(500) DEFAULT NULL COMMENT '审批意见';
ALTER TABLE biz_filing_records MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE biz_filing_records MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE biz_filing_records MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_filing_records MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';

-- ============================================================
-- biz_pool_operation_log 客户池操作日志表
-- ============================================================
ALTER TABLE biz_pool_operation_log COMMENT='客户池操作日志表';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN customer_id bigint DEFAULT NULL COMMENT '客户ID，关联biz_customers.id';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN customer_no varchar(50) DEFAULT NULL COMMENT '客户编号';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN customer_name varchar(200) DEFAULT NULL COMMENT '客户名称';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN operation_type enum('CLAIM','FORCE_RETURN','REASSIGN','AUTO_RETURN') DEFAULT NULL COMMENT '操作类型：CLAIM-认领，FORCE_RETURN-强制退回，REASSIGN-重新分配，AUTO_RETURN-自动退回';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN original_manager_id varchar(50) DEFAULT NULL COMMENT '原客户经理ID';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN original_manager_name varchar(100) DEFAULT NULL COMMENT '原客户经理姓名';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN target_manager_id varchar(50) DEFAULT NULL COMMENT '目标客户经理ID';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN target_manager_name varchar(100) DEFAULT NULL COMMENT '目标客户经理姓名';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN operator_id varchar(50) DEFAULT NULL COMMENT '操作人ID';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN operator_name varchar(100) DEFAULT NULL COMMENT '操作人姓名';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN remark varchar(500) DEFAULT NULL COMMENT '备注';
ALTER TABLE biz_pool_operation_log MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';

-- ============================================================
-- biz_pool_return_rule 客户池退回规则表
-- ============================================================
ALTER TABLE biz_pool_return_rule COMMENT='客户池退回规则表';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN rule_code varchar(50) DEFAULT NULL COMMENT '规则编码';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN rule_name varchar(100) DEFAULT NULL COMMENT '规则名称';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN description varchar(500) DEFAULT NULL COMMENT '规则描述';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN condition_type enum('NO_VISIT','NO_STATUS_UPDATE','INTENTION_LOST','PROTECTION_EXPIRED','COMPOUND') DEFAULT NULL COMMENT '条件类型：NO_VISIT-未拜访，NO_STATUS_UPDATE-无状态更新，INTENTION_LOST-意向丢失，PROTECTION_EXPIRED-保护期过期，COMPOUND-复合条件';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN condition_value int DEFAULT NULL COMMENT '条件值（天数）';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN condition_operator varchar(10) DEFAULT NULL COMMENT '条件运算符';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN logic_operator enum('AND','OR') DEFAULT NULL COMMENT '逻辑运算符：AND-与，OR-或';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN priority int DEFAULT NULL COMMENT '优先级';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN enabled bit(1) DEFAULT b'1' COMMENT '是否启用';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN protection_days int DEFAULT NULL COMMENT '保护期天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN protection_max_days int DEFAULT NULL COMMENT '保护期最大天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN protection_extension_days int DEFAULT NULL COMMENT '保护期延展天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN strong_intention_extension_days int DEFAULT NULL COMMENT '强意向延展天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN exempt_strong_intention bit(1) DEFAULT b'0' COMMENT '是否豁免强意向客户';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN immediate_for_lost bit(1) DEFAULT b'0' COMMENT '意向丢失是否立即退回';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN accelerate_days int DEFAULT NULL COMMENT '加速退回天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN accelerate_for_none_intention bit(1) DEFAULT b'0' COMMENT '无意向是否加速退回';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN warning_days int DEFAULT NULL COMMENT '预警天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN warning_sms bit(1) DEFAULT b'0' COMMENT '是否短信预警';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN warning_in_app bit(1) DEFAULT b'0' COMMENT '是否应用内预警';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN warning_remedial bit(1) DEFAULT b'0' COMMENT '是否补救预警';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN cooling_days int DEFAULT NULL COMMENT '冷却期天数';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN created_by varchar(50) DEFAULT NULL COMMENT '创建人';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN updated_by varchar(50) DEFAULT NULL COMMENT '更新人';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN created_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '创建时间';
ALTER TABLE biz_pool_return_rule MODIFY COLUMN updated_at datetime(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '更新时间';
