USE wenzhou_bank;

SELECT '=== 校验报告 ===' AS report_title;

SELECT '1. 机构总数统计' AS check_item;
SELECT COUNT(*) AS total_organizations FROM sys_organizations;

SELECT '2. 按机构类型统计' AS check_item;
SELECT org_type, COUNT(*) AS count FROM sys_organizations GROUP BY org_type ORDER BY count DESC;

SELECT '3. 按层级统计' AS check_item;
SELECT org_level, COUNT(*) AS count FROM sys_organizations GROUP BY org_level ORDER BY org_level;

SELECT '4. 检查重复机构编码' AS check_item;
SELECT org_code, COUNT(*) AS duplicate_count 
FROM sys_organizations 
GROUP BY org_code 
HAVING COUNT(*) > 1;

SELECT '5. 检查重复机构业务ID' AS check_item;
SELECT org_id, COUNT(*) AS duplicate_count 
FROM sys_organizations 
GROUP BY org_id 
HAVING COUNT(*) > 1;

SELECT '6. 检查缺失必填字段的记录' AS check_item;
SELECT id, org_id, org_code, org_name 
FROM sys_organizations 
WHERE org_id IS NULL OR org_code IS NULL OR org_name IS NULL;

SELECT '7. 检查无效的上级机构引用' AS check_item;
SELECT o.id, o.org_id, o.org_name, o.parent_id 
FROM sys_organizations o 
LEFT JOIN sys_organizations p ON o.parent_id = p.id 
WHERE o.parent_id IS NOT NULL AND p.id IS NULL;

SELECT '8. 各分支行完整信息列表' AS check_item;
SELECT 
    org_id, 
    org_code, 
    org_name, 
    org_type, 
    org_level, 
    province, 
    city, 
    district, 
    detail_address, 
    contact_phone, 
    establish_date, 
    status 
FROM sys_organizations 
ORDER BY org_level, sort_order;

SELECT '9. 查询总行及其所有下属机构' AS check_item;
WITH RECURSIVE org_tree AS (
    SELECT id, org_id, org_name, org_level, parent_id, CAST(org_name AS CHAR(200)) AS path
    FROM sys_organizations WHERE parent_id IS NULL
    UNION ALL
    SELECT o.id, o.org_id, o.org_name, o.org_level, o.parent_id, CONCAT(ot.path, ' > ', o.org_name) AS path
    FROM sys_organizations o
    JOIN org_tree ot ON o.parent_id = ot.id
)
SELECT id, org_id, org_name, org_level, path FROM org_tree ORDER BY path;

SELECT '=== 校验完成 ===' AS report_footer;
