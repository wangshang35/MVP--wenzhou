USE wenzhou_bank;

INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 4, NULL, TRUE, TRUE, '2024-01-01', 'active');
INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 3, NULL, FALSE, TRUE, '2024-02-01', 'active');
INSERT INTO sys_team_members (team_id, user_id, team_role_id, is_leader, is_primary, join_date, status) VALUES (1, 2, NULL, FALSE, TRUE, '2024-01-15', 'active');

UPDATE sys_users SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE user_id = 'user_admin';
