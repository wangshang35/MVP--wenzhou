USE wenzhou_bank;

UPDATE sys_teams SET team_id = 'TEAM001', team_code = 'TM-LB-XQ1-01', team_name = '鹿城支行一小微团队', org_id = 'ORG004', leader_id = '4' WHERE id = 1;

DELETE FROM sys_team_members WHERE team_id = 1;

INSERT INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, created_by)
VALUES ('USR004', 'EMP004', '王五', '$2a$10$6eyKBjL0cerI7AOqjy6E5uRVUKz1fO3DS3gvece309Flg8gM/RPnq', 'wangwu@wzhoubank.com', '13800000004', 'male', 'ORG005', 'internal', 'active', 'admin');

INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 4, NULL, TRUE, TRUE, '2024-01-01', 'active');
INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 3, NULL, FALSE, TRUE, '2024-02-01', 'active');
INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 2, NULL, FALSE, TRUE, '2024-01-15', 'active');

UPDATE sys_users SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE user_id = 'user_admin';

DELETE FROM biz_trajectories WHERE manager_id IN ('2', '3', '4');
DELETE FROM biz_visits WHERE manager_id IN ('2', '3', '4');
DELETE FROM biz_customers WHERE manager_id IN ('2', '3', '4');
