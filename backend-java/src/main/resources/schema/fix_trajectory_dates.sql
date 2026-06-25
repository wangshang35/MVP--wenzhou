USE wenzhou_bank;

UPDATE biz_trajectories
SET report_time = DATE_ADD(report_time, INTERVAL DATEDIFF(CURDATE(), DATE(report_time)) DAY)
WHERE manager_id IN ('2', '3', '4');

UPDATE biz_visits
SET visit_date = CURDATE(),
    visit_time = DATE_ADD(visit_time, INTERVAL DATEDIFF(CURDATE(), DATE(visit_time)) DAY)
WHERE manager_id IN ('2', '3', '4')
  AND visit_date < CURDATE();

UPDATE biz_visits
SET visit_date = DATE_SUB(CURDATE(), INTERVAL 1 DAY),
    visit_time = DATE_ADD(visit_time, INTERVAL DATEDIFF(DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE(visit_time)) DAY)
WHERE manager_id IN ('2', '3', '4')
  AND visit_no IN ('VIS20240516', 'VIS20240517', 'VIS20240518', 'VIS20240519');

UPDATE biz_visits
SET visit_date = DATE_SUB(CURDATE(), INTERVAL 2 DAY),
    visit_time = DATE_ADD(visit_time, INTERVAL DATEDIFF(DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE(visit_time)) DAY)
WHERE manager_id IN ('2', '3', '4')
  AND visit_no IN ('VIS20240520', 'VIS20240521', 'VIS20240522');

SELECT 'Trajectory dates updated' AS status;
SELECT DATE(report_time) AS dt, COUNT(*) AS cnt FROM biz_trajectories WHERE manager_id IN ('2','3','4') GROUP BY DATE(report_time) ORDER BY dt;
