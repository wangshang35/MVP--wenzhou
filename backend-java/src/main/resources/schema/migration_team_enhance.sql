-- 团队管理功能增强迁移脚本
-- 对应需求：团队信息管理 + 团队成员管理

-- 1. sys_teams 表新增字段
ALTER TABLE sys_teams MODIFY COLUMN description VARCHAR(2000) COMMENT '团队描述';

ALTER TABLE sys_teams ADD COLUMN duty_description VARCHAR(2000) COMMENT '团队职责描述' AFTER description;
ALTER TABLE sys_teams ADD COLUMN business_scope VARCHAR(500) COMMENT '业务范围，权限ID列表逗号分隔' AFTER duty_description;
ALTER TABLE sys_teams ADD COLUMN work_goal VARCHAR(1000) COMMENT '工作目标' AFTER business_scope;

-- 2. sys_team_members 表新增字段
ALTER TABLE sys_team_members ADD COLUMN member_role VARCHAR(20) DEFAULT 'manager' COMMENT '成员角色：supervisor(主管)/manager(客户经理)/assistant(助理)' AFTER team_role_id;
ALTER TABLE sys_team_members ADD COLUMN work_status VARCHAR(15) DEFAULT 'active' COMMENT '工作状态：active(在职)/vacation(休假)/resigned(离职)' AFTER leave_reason;

-- 3. 更新已有数据：将isLeader=true的成员角色设为supervisor
UPDATE sys_team_members SET member_role = 'supervisor' WHERE is_leader = 1 AND status = 'active';

-- 4. 更新已有数据：将status=active的成员工作状态设为active
UPDATE sys_team_members SET work_status = 'active' WHERE status = 'active';

-- 5. 为新字段添加索引
CREATE INDEX idx_team_member_role ON sys_team_members(member_role);
CREATE INDEX idx_team_member_work_status ON sys_team_members(work_status);
CREATE INDEX idx_team_org_status ON sys_teams(org_id, status);
