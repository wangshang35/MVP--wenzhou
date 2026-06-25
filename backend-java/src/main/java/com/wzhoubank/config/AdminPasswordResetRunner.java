package com.wzhoubank.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminPasswordResetRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            initSeedData();
            resetAdminPassword();
        } catch (Exception e) {
            log.warn("Init runner failed: {}", e.getMessage());
        }
    }

    private void initSeedData() {
        log.info("Starting to initialize seed data...");

        safeInit("OrganizationTypes", this::initOrganizationTypes);
        safeInit("Organizations", this::initOrganizations);
        safeInit("Users", this::initUsers);
        safeInit("Roles", this::initRoles);
        safeInit("UserRoles", this::initUserRoles);
        safeInit("Menus", this::initMenus);
        safeInit("MenuPermissions", this::initMenuPermissions);
        safeInit("RolePermissions", this::initRolePermissions);
        safeInit("Teams", this::initTeams);
        safeInit("TeamMembers", this::initTeamMembers);
        safeInit("DictionaryTypes", this::initDictionaryTypes);
        safeInit("DictionaryData", this::initDictionaryData);
        safeInit("Parameters", this::initParameters);
        safeInit("ParameterCategories", this::initParameterCategories);
        safeInit("Customers", this::initCustomers);
        safeInit("CustomerProducts", this::initCustomerProducts);
        safeInit("CustomerTags", this::initCustomerTags);
        safeInit("CustomerRelations", this::initCustomerRelations);
        safeInit("Visits", this::initVisits);
        safeInit("Tasks", this::initTasks);
        safeInit("FormTemplates", this::initFormTemplates);

        log.info("Seed data initialization completed successfully!");
    }

    private void safeInit(String name, Runnable init) {
        try {
            init.run();
            log.info("Init [{}] completed", name);
        } catch (Exception e) {
            log.error("Init [{}] failed: {}", name, e.getMessage(), e);
        }
    }

    private void initOrganizationTypes() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_organization_types", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order, created_at, updated_at) VALUES ('head_office', '总行', 1, 1, 'branch,sub_branch,department', 'active', 1, NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order, created_at, updated_at) VALUES ('branch', '分行', 2, 2, 'sub_branch,department', 'active', 2, NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order, created_at, updated_at) VALUES ('sub_branch', '支行', 3, 3, 'department', 'active', 3, NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_organization_types (type_code, type_name, min_level, max_level, allowed_child_types, status, sort_order, created_at, updated_at) VALUES ('department', '部门', 4, 5, 'team', 'active', 4, NOW(), NOW())");
    }

    private void initOrganizations() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_organizations", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG001', 'WZ-HEAD', '温州银行总行', 'head_office', 1, NULL, NULL, 1, 1, '0577-88998888', '浙江省', '温州市', '鹿城区', '温州市鹿城区市府路525号', '1998-01-01', 'active', 'system', NOW(), NOW())");

        Long hqId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG001'", Long.class);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG002', 'WZ-LB', '鹿城分行', 'branch', 2, ?, '1', 2, 1, '0577-88818888', '浙江省', '温州市', '鹿城区', '温州市鹿城区车站大道198号', '2001-01-01', 'active', 'system', NOW(), NOW())", hqId);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG003', 'WZ-OU', '瓯海分行', 'branch', 2, ?, '1', 2, 2, '0577-86078888', '浙江省', '温州市', '瓯海区', '温州市瓯海区娄桥街道瓯海大道999号', '2003-05-15', 'active', 'system', NOW(), NOW())", hqId);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG006', 'WZ-LONG', '龙湾分行', 'branch', 2, ?, '1', 2, 3, '0577-86968888', '浙江省', '温州市', '龙湾区', '温州市龙湾区永中街道永宁西路588号', '2008-06-18', 'active', 'system', NOW(), NOW())", hqId);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG007', 'WZ-RUI', '瑞安分行', 'branch', 2, ?, '1', 2, 4, '0577-65818888', '浙江省', '温州市', '瑞安市', '瑞安市安阳街道万松东路158号', '2010-03-22', 'active', 'system', NOW(), NOW())", hqId);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG008', 'WZ-LEQ', '乐清分行', 'branch', 2, ?, '1', 2, 5, '0577-62588888', '浙江省', '温州市', '乐清市', '乐清市乐成街道宁康东路288号', '2011-08-15', 'active', 'system', NOW(), NOW())", hqId);

        Long lbId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG002'", Long.class);
        Long ouId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG003'", Long.class);
        Long longId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG006'", Long.class);
        Long ruiId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG007'", Long.class);
        Long leqId = jdbcTemplate.queryForObject("SELECT id FROM sys_organizations WHERE org_id = 'ORG008'", Long.class);

        String lbPath = "1," + lbId;
        String ouPath = "1," + ouId;
        String longPath = "1," + longId;
        String ruiPath = "1," + ruiId;
        String leqPath = "1," + leqId;

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG004', 'WZ-LB-XQ1', '鹿城支行一', 'sub_branch', 3, ?, ?, 3, 1, '0577-88811111', '浙江省', '温州市', '鹿城区', '温州市鹿城区黎明西路307号', '2002-03-15', 'active', 'system', NOW(), NOW())", lbId, lbPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG013', 'WZ-LB-XQ2', '鹿城支行二', 'sub_branch', 3, ?, ?, 3, 2, '0577-88828888', '浙江省', '温州市', '鹿城区', '温州市鹿城区人民路352号', '2005-05-10', 'active', 'system', NOW(), NOW())", lbId, lbPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG014', 'WZ-LB-XQ3', '鹿城支行三', 'sub_branch', 3, ?, ?, 3, 3, '0577-88838888', '浙江省', '温州市', '鹿城区', '温州市鹿城区江滨西路488号', '2007-09-25', 'active', 'system', NOW(), NOW())", lbId, lbPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG023', 'WZ-LB-DPT1', '鹿城分行营业部', 'department', 4, ?, ?, 4, 1, '0577-88818888', '浙江省', '温州市', '鹿城区', '温州市鹿城区车站大道198号1层', '2001-01-01', 'active', 'system', NOW(), NOW())", lbId, lbPath);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG005', 'WZ-OU-XQ1', '瓯海支行一', 'sub_branch', 3, ?, ?, 3, 1, '0577-86071111', '浙江省', '温州市', '瓯海区', '温州市瓯海区景山街道兴海路288号', '2004-08-20', 'active', 'system', NOW(), NOW())", ouId, ouPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG015', 'WZ-OU-XQ2', '瓯海支行二', 'sub_branch', 3, ?, ?, 3, 2, '0577-86088888', '浙江省', '温州市', '瓯海区', '温州市瓯海区新桥街道国鼎路288号', '2009-02-18', 'active', 'system', NOW(), NOW())", ouId, ouPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG016', 'WZ-OU-XQ3', '瓯海支行三', 'sub_branch', 3, ?, ?, 3, 3, '0577-86098888', '浙江省', '温州市', '瓯海区', '温州市瓯海区梧田街道龙霞路168号', '2012-07-12', 'active', 'system', NOW(), NOW())", ouId, ouPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG024', 'WZ-OU-DPT1', '瓯海分行营业部', 'department', 4, ?, ?, 4, 1, '0577-86078888', '浙江省', '温州市', '瓯海区', '温州市瓯海区娄桥街道瓯海大道999号1层', '2003-05-15', 'active', 'system', NOW(), NOW())", ouId, ouPath);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG017', 'WZ-LONG-XQ1', '龙湾支行一', 'sub_branch', 3, ?, ?, 3, 1, '0577-86988888', '浙江省', '温州市', '龙湾区', '温州市龙湾区海滨街道沙前街288号', '2010-05-20', 'active', 'system', NOW(), NOW())", longId, longPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG018', 'WZ-LONG-XQ2', '龙湾支行二', 'sub_branch', 3, ?, ?, 3, 2, '0577-86998888', '浙江省', '温州市', '龙湾区', '温州市龙湾区蒲州街道温州大道588号', '2013-03-10', 'active', 'system', NOW(), NOW())", longId, longPath);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG019', 'WZ-RUI-XQ1', '瑞安支行一', 'sub_branch', 3, ?, ?, 3, 1, '0577-65828888', '浙江省', '温州市', '瑞安市', '瑞安市塘下镇中心路168号', '2011-10-25', 'active', 'system', NOW(), NOW())", ruiId, ruiPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG020', 'WZ-RUI-XQ2', '瑞安支行二', 'sub_branch', 3, ?, ?, 3, 2, '0577-65838888', '浙江省', '温州市', '瑞安市', '瑞安市莘塍街道民莘东路388号', '2014-06-18', 'active', 'system', NOW(), NOW())", ruiId, ruiPath);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG021', 'WZ-LEQ-XQ1', '乐清支行一', 'sub_branch', 3, ?, ?, 3, 1, '0577-62598888', '浙江省', '温州市', '乐清市', '乐清市柳市镇柳青南路588号', '2012-12-10', 'active', 'system', NOW(), NOW())", leqId, leqPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG022', 'WZ-LEQ-XQ2', '乐清支行二', 'sub_branch', 3, ?, ?, 3, 2, '0577-62608888', '浙江省', '温州市', '乐清市', '乐清市虹桥镇飞虹南路288号', '2015-08-22', 'active', 'system', NOW(), NOW())", leqId, leqPath);

        String hqPath = "1";
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG009', 'WZ-TAISH', '泰顺支行', 'sub_branch', 3, ?, ?, 3, 1, '0577-67588888', '浙江省', '温州市', '泰顺县', '泰顺县罗阳镇东大街188号', '2015-01-12', 'active', 'system', NOW(), NOW())", hqId, hqPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG010', 'WZ-CANGN', '苍南支行', 'sub_branch', 3, ?, ?, 3, 2, '0577-64788888', '浙江省', '温州市', '苍南县', '苍南县灵溪镇人民大道588号', '2014-09-08', 'active', 'system', NOW(), NOW())", hqId, hqPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG011', 'WZ-WENCH', '文成支行', 'sub_branch', 3, ?, ?, 3, 3, '0577-67868888', '浙江省', '温州市', '文成县', '文成县大峃镇建设路168号', '2016-04-20', 'active', 'system', NOW(), NOW())", hqId, hqPath);
        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG012', 'WZ-PINGY', '平阳支行', 'sub_branch', 3, ?, ?, 3, 4, '0577-63638888', '浙江省', '温州市', '平阳县', '平阳县昆阳镇人民路388号', '2013-11-15', 'active', 'system', NOW(), NOW())", hqId, hqPath);

        jdbcTemplate.update("INSERT INTO sys_organizations (org_id, org_code, org_name, org_type, org_level, parent_id, parent_path, level, sort_order, contact_phone, province, city, district, detail_address, establish_date, status, created_by, created_at, updated_at) VALUES ('ORG025', 'WZ-HEAD-DPT1', '总行营业部', 'department', 4, ?, ?, 4, 1, '0577-88998888', '浙江省', '温州市', '鹿城区', '温州市鹿城区市府路525号1层', '1998-01-01', 'active', 'system', NOW(), NOW())", hqId, hqPath);
    }

    private void initUsers() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_users", Integer.class);
        if (count > 0) return;

        String adminPwd = passwordEncoder.encode("admin123");
        String managerPwd = passwordEncoder.encode("manager123");
        String staffPwd = passwordEncoder.encode("staff123");

        jdbcTemplate.update("INSERT INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, login_attempts, created_at, updated_at) VALUES ('user_admin', 'EMP001', '系统管理员', ?, 'admin@wzhoubank.com', '13800000001', 'unknown', 'ORG001', 'system', 'active', 0, NOW(), NOW())", adminPwd);
        jdbcTemplate.update("INSERT INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, login_attempts, created_at, updated_at) VALUES ('user_manager', 'EMP002', '张三', ?, 'manager@wzhoubank.com', '13800000002', 'unknown', 'ORG004', 'internal', 'active', 0, NOW(), NOW())", managerPwd);
        jdbcTemplate.update("INSERT INTO sys_users (user_id, employee_no, user_name, password, email, mobile, gender, org_id, user_type, status, login_attempts, created_at, updated_at) VALUES ('user_staff', 'EMP003', '李四', ?, 'staff@wzhoubank.com', '13800000003', 'unknown', 'ORG005', 'internal', 'active', 0, NOW(), NOW())", staffPwd);
    }

    private void initRoles() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_roles", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_roles (role_id, role_code, role_name, role_type, parent_id, level, sort_order, status, created_at, updated_at) VALUES ('role_super_admin', 'super_admin', '超级管理员', 'system', NULL, 1, 0, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_roles (role_id, role_code, role_name, role_type, parent_id, level, sort_order, status, created_at, updated_at) VALUES ('role_admin', 'admin', '管理员', 'system', 1, 2, 0, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_roles (role_id, role_code, role_name, role_type, parent_id, level, sort_order, status, created_at, updated_at) VALUES ('role_manager', 'manager', '经理', 'business', NULL, 2, 0, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_roles (role_id, role_code, role_name, role_type, parent_id, level, sort_order, status, created_at, updated_at) VALUES ('role_staff', 'staff', '员工', 'business', 3, 3, 0, 'active', NOW(), NOW())");
    }

    private void initUserRoles() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user_roles", Integer.class);
        if (count > 0) return;

        Long adminUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_admin'", Long.class);
        Long managerUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_manager'", Long.class);
        Long staffUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_staff'", Long.class);
        Long superAdminRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_super_admin'", Long.class);
        Long adminRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_admin'", Long.class);
        Long managerRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_manager'", Long.class);
        Long staffRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_staff'", Long.class);

        jdbcTemplate.update("INSERT INTO sys_user_roles (user_id, role_id, org_id, assigned_by, assigned_at, status, created_at, updated_at) VALUES (?, ?, 'ORG001', 'system', NOW(), 'active', NOW(), NOW())", adminUserId, superAdminRoleId);
        jdbcTemplate.update("INSERT INTO sys_user_roles (user_id, role_id, org_id, assigned_by, assigned_at, status, created_at, updated_at) VALUES (?, ?, 'ORG004', 'user_admin', NOW(), 'active', NOW(), NOW())", managerUserId, managerRoleId);
        jdbcTemplate.update("INSERT INTO sys_user_roles (user_id, role_id, org_id, assigned_by, assigned_at, status, created_at, updated_at) VALUES (?, ?, 'ORG005', 'user_admin', NOW(), 'active', NOW(), NOW())", staffUserId, staffRoleId);
    }

    private void initMenus() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_menus", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_home', 'home', '首页', NULL, 1, '/', 'Home', NULL, 'menu', 'HomeFilled', 0, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_map', 'map', '周边客户', NULL, 1, '/map', 'Map', NULL, 'menu', 'MapLocation', 1, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_visits', 'visits', '拜访记录', NULL, 1, '/visits', 'Visits', NULL, 'menu', 'Calendar', 2, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_team', 'team', '团队管理', NULL, 1, '/team', 'Team', NULL, 'menu', 'UserFilled', 3, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_trajectory', 'trajectory', '团队轨迹', NULL, 1, '/trajectory', 'Trajectory', NULL, 'menu', 'Position', 4, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_tasks', 'tasks', '任务管理', NULL, 1, '/tasks', 'Tasks', NULL, 'menu', 'Notebook', 5, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_statistics', 'statistics', '数据统计', NULL, 1, '/statistics', 'Statistics', NULL, 'menu', 'DataAnalysis', 6, false, false, false, false, 'active', NOW(), NOW())");

        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_pool', 'pool', '客户池管理', NULL, 1, '/pool', NULL, '/pool/public', 'directory', 'Coin', 7, false, false, false, true, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_pool_public', 'pool:public', '公共客户池', 'menu_pool', 2, '/pool/public', 'PoolPublicList', NULL, 'menu', 'Collection', 1, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_pool_rules', 'pool:rules', '退回规则配置', 'menu_pool', 2, '/pool/rules', 'PoolRules', NULL, 'menu', 'Setting', 2, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_pool_monitor', 'pool:monitor', '池流转监控', 'menu_pool', 2, '/pool/monitor', 'PoolMonitor', NULL, 'menu', 'Monitor', 3, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_pool_intervention', 'pool:intervention', '管理干预', 'menu_pool', 2, '/pool/intervention', 'PoolIntervention', NULL, 'menu', 'Operation', 4, false, false, false, false, 'active', NOW(), NOW())");

        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_templates', 'templates', '模板管理', NULL, 1, '/templates', NULL, '/templates/list', 'directory', 'DocumentAdd', 8, false, false, false, true, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_template_list', 'templates:list', '模板列表', 'menu_templates', 2, '/templates', 'TemplateManage', NULL, 'menu', 'Notebook', 1, false, false, false, false, 'active', NOW(), NOW())");

        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_system', 'system', '系统管理', NULL, 1, '/system', NULL, '/system/users', 'directory', 'Tools', 9, false, false, false, true, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_users', 'system:users', '用户管理', 'menu_system', 2, '/system/users', 'system/UserManage', NULL, 'menu', 'Avatar', 1, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_roles', 'system:roles', '角色管理', 'menu_system', 2, '/system/roles', 'system/RoleManage', NULL, 'menu', 'Stamp', 2, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_menus', 'system:menus', '菜单管理', 'menu_system', 2, '/system/menus', 'system/MenuManage', NULL, 'menu', 'Menu', 3, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_orgs', 'system:orgs', '组织管理', 'menu_system', 2, '/system/orgs', 'system/OrgManage', NULL, 'menu', 'OfficeBuilding', 4, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_teams', 'system:teams', '团队管理', 'menu_system', 2, '/system/teams', 'system/TeamManage', NULL, 'menu', 'Avatar', 5, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_params', 'system:parameters', '参数管理', 'menu_system', 2, '/system/params', 'system/ParamManage', NULL, 'menu', 'Setting', 6, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_dicts', 'system:dictionaries', '字典管理', 'menu_system', 2, '/system/dicts', 'system/DictManage', NULL, 'menu', 'Collection', 7, false, false, false, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_menus (menu_id, menu_code, menu_name, parent_id, level, path, component, redirect, menu_type, icon, sort_order, is_external, is_cache, is_hidden, is_always_show, status, created_at, updated_at) VALUES ('menu_logs', 'system:logs', '日志管理', 'menu_system', 2, '/system/logs', 'system/LogManage', NULL, 'menu', 'Document', 8, false, false, false, false, 'active', NOW(), NOW())");
    }

    private void initMenuPermissions() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_menu_permissions", Integer.class);
        if (count > 0) return;

        Long menuHomeId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_home'", Long.class);
        Long menuMapId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_map'", Long.class);
        Long menuVisitsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_visits'", Long.class);
        Long menuTeamId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_team'", Long.class);
        Long menuTrajectoryId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_trajectory'", Long.class);
        Long menuTasksId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_tasks'", Long.class);
        Long menuStatisticsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_statistics'", Long.class);
        Long menuPoolId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool'", Long.class);
        Long menuPoolPublicId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_public'", Long.class);
        Long menuPoolRulesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_rules'", Long.class);
        Long menuPoolMonitorId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_monitor'", Long.class);
        Long menuPoolInterventionId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_intervention'", Long.class);
        Long menuTemplatesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_templates'", Long.class);
        Long menuTemplateListId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_template_list'", Long.class);
        Long menuUsersId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_users'", Long.class);
        Long menuRolesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_roles'", Long.class);
        Long menuMenusId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_menus'", Long.class);
        Long menuOrgsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_orgs'", Long.class);
        Long menuTeamsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_teams'", Long.class);
        Long menuParamsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_params'", Long.class);
        Long menuDictsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_dicts'", Long.class);
        Long menuLogsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_logs'", Long.class);
        Long menuSystemId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_system'", Long.class);

        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问首页', 'home:access', 'menu', '访问首页', NOW())", menuHomeId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问周边客户', 'map:access', 'menu', '访问周边客户地图', NOW())", menuMapId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问拜访记录', 'visits:access', 'menu', '访问拜访记录', NOW())", menuVisitsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问团队管理', 'team:access', 'menu', '访问团队管理', NOW())", menuTeamId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问团队轨迹', 'trajectory:access', 'menu', '访问团队轨迹', NOW())", menuTrajectoryId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问任务管理', 'tasks:access', 'menu', '访问任务管理', NOW())", menuTasksId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问数据统计', 'statistics:access', 'menu', '访问数据统计', NOW())", menuStatisticsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问客户池', 'pool:access', 'menu', '访问客户池', NOW())", menuPoolId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问模板管理', 'templates:access', 'menu', '访问模板管理', NOW())", menuTemplatesId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '访问系统管理', 'system:access', 'menu', '访问系统管理', NOW())", menuSystemId);

        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建用户', 'user:create', 'button', '创建新用户', NOW())", menuUsersId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除用户', 'user:delete', 'button', '删除用户', NOW())", menuUsersId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '重置密码', 'user:reset_pwd', 'button', '重置用户密码', NOW())", menuUsersId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '分配角色', 'user:assign_role', 'button', '分配用户角色', NOW())", menuUsersId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建角色', 'role:create', 'button', '创建新角色', NOW())", menuRolesId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新角色', 'role:update', 'button', '更新角色', NOW())", menuRolesId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除角色', 'role:delete', 'button', '删除角色', NOW())", menuRolesId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建菜单', 'menu:create', 'button', '创建新菜单', NOW())", menuMenusId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新菜单', 'menu:update', 'button', '更新菜单', NOW())", menuMenusId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除菜单', 'menu:delete', 'button', '删除菜单', NOW())", menuMenusId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建组织', 'org:create', 'button', '创建新组织', NOW())", menuOrgsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新组织', 'org:update', 'button', '更新组织', NOW())", menuOrgsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除组织', 'org:delete', 'button', '删除组织', NOW())", menuOrgsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建团队', 'team:create', 'button', '创建新团队', NOW())", menuTeamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新团队', 'team:update', 'button', '更新团队', NOW())", menuTeamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除团队', 'team:delete', 'button', '删除团队', NOW())", menuTeamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建参数', 'param:create', 'button', '创建系统参数', NOW())", menuParamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新参数', 'param:update', 'button', '更新系统参数', NOW())", menuParamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除参数', 'param:delete', 'button', '删除系统参数', NOW())", menuParamsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '创建字典', 'dict:create', 'button', '创建字典', NOW())", menuDictsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '更新字典', 'dict:update', 'button', '更新字典', NOW())", menuDictsId);
        jdbcTemplate.update("INSERT INTO sys_menu_permissions (menu_id, permission_name, permission_code, permission_type, description, created_at) VALUES (?, '删除字典', 'dict:delete', 'button', '删除字典', NOW())", menuDictsId);
    }

    private void initRolePermissions() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_role_permissions", Integer.class);
        if (count > 0) return;

        Long superAdminRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_super_admin'", Long.class);
        Long managerRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_manager'", Long.class);
        Long staffRoleId = jdbcTemplate.queryForObject("SELECT id FROM sys_roles WHERE role_id = 'role_staff'", Long.class);

        Long menuHomeId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_home'", Long.class);
        Long menuMapId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_map'", Long.class);
        Long menuVisitsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_visits'", Long.class);
        Long menuTeamId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_team'", Long.class);
        Long menuTrajectoryId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_trajectory'", Long.class);
        Long menuTasksId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_tasks'", Long.class);
        Long menuStatisticsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_statistics'", Long.class);
        Long menuPoolId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool'", Long.class);
        Long menuPoolPublicId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_public'", Long.class);
        Long menuPoolRulesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_rules'", Long.class);
        Long menuPoolMonitorId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_monitor'", Long.class);
        Long menuPoolInterventionId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_pool_intervention'", Long.class);
        Long menuTemplatesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_templates'", Long.class);
        Long menuTemplateListId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_template_list'", Long.class);
        Long menuSystemId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_system'", Long.class);
        Long menuUsersId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_users'", Long.class);
        Long menuRolesId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_roles'", Long.class);
        Long menuMenusId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_menus'", Long.class);
        Long menuOrgsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_orgs'", Long.class);
        Long menuTeamsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_teams'", Long.class);
        Long menuParamsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_params'", Long.class);
        Long menuDictsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_dicts'", Long.class);
        Long menuLogsId = jdbcTemplate.queryForObject("SELECT id FROM sys_menus WHERE menu_id = 'menu_logs'", Long.class);

        Object[][] superAdminPerms = {
            {menuHomeId, "home:access", "访问首页"},
            {menuMapId, "map:access", "访问周边客户"},
            {menuVisitsId, "visits:access", "访问拜访记录"},
            {menuTeamId, "team:access", "访问团队管理"},
            {menuTrajectoryId, "trajectory:access", "访问团队轨迹"},
            {menuTasksId, "tasks:access", "访问任务管理"},
            {menuStatisticsId, "statistics:access", "访问数据统计"},
            {menuPoolId, "pool:access", "访问客户池"},
            {menuPoolPublicId, "pool:public:access", "访问公共客户池"},
            {menuPoolRulesId, "pool:rules:access", "访问认领规则"},
            {menuPoolMonitorId, "pool:monitor:access", "访问认领监控"},
            {menuPoolInterventionId, "pool:intervention:access", "访问人工干预"},
            {menuTemplatesId, "templates:access", "访问模板管理"},
            {menuTemplateListId, "templates:list:access", "访问模板列表"},
            {menuSystemId, "system:access", "访问系统管理"},
            {menuUsersId, "user:create", "创建用户"},
            {menuUsersId, "user:delete", "删除用户"},
            {menuUsersId, "user:reset_pwd", "重置密码"},
            {menuUsersId, "user:assign_role", "分配角色"},
            {menuRolesId, "role:create", "创建角色"},
            {menuRolesId, "role:update", "更新角色"},
            {menuRolesId, "role:delete", "删除角色"},
            {menuMenusId, "menu:create", "创建菜单"},
            {menuMenusId, "menu:update", "更新菜单"},
            {menuMenusId, "menu:delete", "删除菜单"},
            {menuOrgsId, "org:create", "创建组织"},
            {menuOrgsId, "org:update", "更新组织"},
            {menuOrgsId, "org:delete", "删除组织"},
            {menuTeamsId, "team:create", "创建团队"},
            {menuTeamsId, "team:update", "更新团队"},
            {menuTeamsId, "team:delete", "删除团队"},
            {menuParamsId, "param:create", "创建参数"},
            {menuParamsId, "param:update", "更新参数"},
            {menuParamsId, "param:delete", "删除参数"},
            {menuDictsId, "dict:create", "创建字典"},
            {menuDictsId, "dict:update", "更新字典"},
            {menuDictsId, "dict:delete", "删除字典"},
            {menuLogsId, "log:export", "导出日志"},
        };

        for (Object[] perm : superAdminPerms) {
            jdbcTemplate.update("INSERT INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed, created_at) VALUES (?, ?, ?, ?, true, NOW())",
                    superAdminRoleId, perm[0], perm[1], perm[2]);
        }

        Object[][] managerPerms = {
            {menuHomeId, "home:access", "访问首页"},
            {menuMapId, "map:access", "访问周边客户"},
            {menuVisitsId, "visits:access", "访问拜访记录"},
            {menuTeamId, "team:access", "访问团队管理"},
            {menuTrajectoryId, "trajectory:access", "访问团队轨迹"},
            {menuTasksId, "tasks:access", "访问任务管理"},
            {menuStatisticsId, "statistics:access", "访问数据统计"},
            {menuPoolId, "pool:access", "访问客户池"},
            {menuPoolPublicId, "pool:public:access", "访问公共客户池"},
            {menuPoolRulesId, "pool:rules:access", "访问认领规则"},
            {menuPoolMonitorId, "pool:monitor:access", "访问认领监控"},
            {menuTemplatesId, "templates:access", "访问模板管理"},
            {menuTemplateListId, "templates:list:access", "访问模板列表"},
        };

        for (Object[] perm : managerPerms) {
            jdbcTemplate.update("INSERT INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed, created_at) VALUES (?, ?, ?, ?, true, NOW())",
                    managerRoleId, perm[0], perm[1], perm[2]);
        }

        Object[][] staffPerms = {
            {menuHomeId, "home:access", "访问首页"},
            {menuMapId, "map:access", "访问周边客户"},
            {menuVisitsId, "visits:access", "访问拜访记录"},
            {menuTasksId, "tasks:access", "访问任务管理"},
            {menuTemplatesId, "templates:access", "访问模板管理"},
            {menuTemplateListId, "templates:list:access", "访问模板列表"},
        };

        for (Object[] perm : staffPerms) {
            jdbcTemplate.update("INSERT INTO sys_role_permissions (role_id, menu_id, action_code, action_name, allowed, created_at) VALUES (?, ?, ?, ?, true, NOW())",
                    staffRoleId, perm[0], perm[1], perm[2]);
        }
    }

    private void initTeams() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_teams", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_teams (team_id, team_code, team_name, team_type, org_id, leader_id, description, max_members, status, created_at, updated_at) VALUES ('team_001', 'TM001', '营业部客户经理组', 'customer', 'ORG004', 'user_manager', '负责营业部区域客户营销与维护', 10, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_teams (team_id, team_code, team_name, team_type, org_id, leader_id, description, max_members, status, created_at, updated_at) VALUES ('team_002', 'TM002', '开发区支行客户经理组', 'customer', 'ORG017', 'user_staff', '负责开发区区域客户营销与维护', 8, 'active', NOW(), NOW())");
    }

    private void initTeamMembers() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_team_members", Integer.class);
        if (count > 0) return;

        Long team1Id = jdbcTemplate.queryForObject("SELECT id FROM sys_teams WHERE team_id = 'team_001'", Long.class);
        Long team2Id = jdbcTemplate.queryForObject("SELECT id FROM sys_teams WHERE team_id = 'team_002'", Long.class);
        Long adminUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_admin'", Long.class);
        Long managerUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_manager'", Long.class);
        Long staffUserId = jdbcTemplate.queryForObject("SELECT id FROM sys_users WHERE user_id = 'user_staff'", Long.class);

        jdbcTemplate.update("INSERT INTO sys_team_members (team_id, user_id, is_leader, is_primary, join_date, status, created_at, updated_at) VALUES (?, ?, true, true, '2025-01-01', 'active', NOW(), NOW())", team1Id, adminUserId);
        jdbcTemplate.update("INSERT INTO sys_team_members (team_id, user_id, is_leader, is_primary, join_date, status, created_at, updated_at) VALUES (?, ?, false, true, '2025-02-01', 'active', NOW(), NOW())", team1Id, managerUserId);
        jdbcTemplate.update("INSERT INTO sys_team_members (team_id, user_id, is_leader, is_primary, join_date, status, created_at, updated_at) VALUES (?, ?, true, true, '2025-01-01', 'active', NOW(), NOW())", team2Id, staffUserId);
    }

    private void initDictionaryTypes() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_dictionary_types", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_dictionary_types (dict_type_code, dict_type_name, is_tree, parent_type_id, code_prefix, code_length, description, status, created_at, updated_at) VALUES ('gender', '性别', false, NULL, 'G', 4, '性别类型', 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_types (dict_type_code, dict_type_name, is_tree, parent_type_id, code_prefix, code_length, description, status, created_at, updated_at) VALUES ('status', '状态', false, NULL, 'S', 4, '通用状态', 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_types (dict_type_code, dict_type_name, is_tree, parent_type_id, code_prefix, code_length, description, status, created_at, updated_at) VALUES ('org_type', '组织类型', false, NULL, 'O', 4, '组织机构类型', 'active', NOW(), NOW())");
    }

    private void initDictionaryData() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_dictionary_data", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('gender', 'male', '男', NULL, 1, 1, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('gender', 'female', '女', NULL, 1, 2, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('status', 'active', '启用', NULL, 1, 1, true, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('status', 'inactive', '禁用', NULL, 1, 2, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('org_type', 'head_office', '总行', NULL, 1, 1, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('org_type', 'branch', '支行', NULL, 1, 2, false, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_dictionary_data (dict_type_code, dict_code, dict_value, parent_dict_code, level, sort_order, is_default, status, created_at, updated_at) VALUES ('org_type', 'department', '部门', NULL, 1, 3, false, 'active', NOW(), NOW())");
    }

    private void initParameters() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_parameters", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_parameters (param_code, param_name, param_value, param_type, param_category, default_value, is_secret, is_system, version, status, created_at, updated_at) VALUES ('sys.login.maxAttempts', '登录最大尝试次数', '5', 'number', 'security', '5', false, true, 1, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_parameters (param_code, param_name, param_value, param_type, param_category, default_value, is_secret, is_system, version, status, created_at, updated_at) VALUES ('sys.session.timeout', '会话超时时间(分钟)', '30', 'number', 'security', '30', false, true, 1, 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_parameters (param_code, param_name, param_value, param_type, param_category, default_value, is_secret, is_system, version, status, created_at, updated_at) VALUES ('sys.default.password', '默认密码', 'Wz@123456', 'string', 'security', 'Wz@123456', true, true, 1, 'active', NOW(), NOW())");
    }

    private void initParameterCategories() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_parameter_categories", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO sys_parameter_categories (category_code, category_name, parent_id, level, sort_order, description, status, created_at, updated_at) VALUES ('system', '系统参数', NULL, 1, 0, '系统基础参数', 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_parameter_categories (category_code, category_name, parent_id, level, sort_order, description, status, created_at, updated_at) VALUES ('security', '安全参数', NULL, 1, 1, '安全相关参数', 'active', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO sys_parameter_categories (category_code, category_name, parent_id, level, sort_order, description, status, created_at, updated_at) VALUES ('business', '业务参数', NULL, 1, 2, '业务相关参数', 'active', NOW(), NOW())");
    }

    private void initCustomers() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_customers", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, contact_position, manager_id, org_id, status, created_by, created_at, updated_at) VALUES ('CUST001', '温州科技有限公司', 'bank', 'tech', '温州市鹿城区科技园区A栋', 120.6508000, 28.0189000, '张先生', '13800138001', '总经理', 'user_manager', 'ORG004', 'active', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, contact_position, manager_id, org_id, status, created_by, created_at, updated_at) VALUES ('CUST002', '浙江贸易集团', 'bank', 'trade', '温州市龙湾区商务中心', 120.8100000, 27.9900000, '李女士', '13900139002', '董事长', 'user_manager', 'ORG004', 'active', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, contact_position, manager_id, org_id, status, created_by, created_at, updated_at) VALUES ('CUST003', '温州制造有限公司', 'bank', 'manufacturing', '温州市瓯海区工业园区', 120.6200000, 28.0100000, '王先生', '13700137003', '厂长', 'user_staff', 'ORG017', 'active', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, contact_position, manager_id, org_id, status, created_by, created_at, updated_at) VALUES ('CUST004', '华东电子科技', 'bank', 'tech', '温州市乐清市电子城', 120.9800000, 28.1100000, '赵女士', '13600136004', '总监', 'user_staff', 'ORG017', 'active', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_customers (customer_no, customer_name, customer_type, industry, address, longitude, latitude, contact_name, contact_phone, contact_position, manager_id, org_id, status, created_by, created_at, updated_at) VALUES ('CUST005', '温州金融服务公司', 'external', 'service', '温州市鹿城区金融街', 120.6700000, 28.0050000, '陈先生', '13500135005', '经理', 'user_manager', 'ORG004', 'potential', 'user_admin', NOW(), NOW())");
    }

    private void initCustomerProducts() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_customer_products", Integer.class);
        if (count > 0) return;

        Long cust1 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST001'", Long.class);
        Long cust2 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST002'", Long.class);

        jdbcTemplate.update("INSERT INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status, created_at, updated_at) VALUES (?, 'LOAN001', '企业经营贷', 'loan', 5000000.00, '2026-01-01', '2027-01-01', 'active', NOW(), NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status, created_at, updated_at) VALUES (?, 'DEP001', '对公定期存款', 'deposit', 12000000.00, '2025-06-01', NULL, 'active', NOW(), NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status, created_at, updated_at) VALUES (?, 'SET001', '对公结算账户', 'settlement', 3500000.00, '2025-01-01', NULL, 'active', NOW(), NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status, created_at, updated_at) VALUES (?, 'LOAN002', '信用贷款', 'loan', 2000000.00, '2026-02-01', '2027-02-01', 'active', NOW(), NOW())", cust2);
        jdbcTemplate.update("INSERT INTO biz_customer_products (customer_id, product_id, product_name, product_type, amount, start_date, end_date, status, created_at, updated_at) VALUES (?, 'DEP002', '活期存款', 'deposit', 8000000.00, '2025-03-01', NULL, 'active', NOW(), NOW())", cust2);
    }

    private void initCustomerTags() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_customer_tags", Integer.class);
        if (count > 0) return;

        Long cust1 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST001'", Long.class);
        Long cust2 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST002'", Long.class);
        Long cust3 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST003'", Long.class);
        Long cust4 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST004'", Long.class);

        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '重点客户', '#f5222d', 'user_admin', NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '科技行业', '#1890ff', 'user_admin', NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '高净值', '#fa8c16', 'user_admin', NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '贸易行业', '#1890ff', 'user_admin', NOW())", cust2);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '长期合作', '#52c41a', 'user_admin', NOW())", cust2);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '制造业', '#1890ff', 'user_admin', NOW())", cust3);
        jdbcTemplate.update("INSERT INTO biz_customer_tags (customer_id, tag_name, tag_color, created_by, created_at) VALUES (?, '新客户', '#722ed1', 'user_admin', NOW())", cust4);
    }

    private void initCustomerRelations() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_customer_relations", Integer.class);
        if (count > 0) return;

        Long cust1 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST001'", Long.class);
        Long cust2 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST002'", Long.class);
        Long cust3 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST003'", Long.class);
        Long cust4 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST004'", Long.class);

        jdbcTemplate.update("INSERT INTO biz_customer_relations (customer_id, related_customer_id, relation_type, relation_desc, created_at) VALUES (?, ?, 'related_company', '母公司关系', NOW())", cust1, cust2);
        jdbcTemplate.update("INSERT INTO biz_customer_relations (customer_id, related_customer_id, relation_type, relation_desc, created_at) VALUES (?, ?, 'equity', '控股关系', NOW())", cust1, cust3);
        jdbcTemplate.update("INSERT INTO biz_customer_relations (customer_id, related_customer_id, relation_type, relation_desc, created_at) VALUES (?, ?, 'guarantee', '担保关系', NOW())", cust2, cust4);
    }

    private void initVisits() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_visits", Integer.class);
        if (count > 0) return;

        Long cust1 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST001'", Long.class);
        Long cust2 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST002'", Long.class);
        Long cust3 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST003'", Long.class);
        Long cust4 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST004'", Long.class);
        Long cust5 = jdbcTemplate.queryForObject("SELECT id FROM biz_customers WHERE customer_no = 'CUST005'", Long.class);

        jdbcTemplate.update("INSERT INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, longitude, latitude, visit_date, visit_time, created_at, updated_at) VALUES ('VIS20260428001', ?, 'user_manager', 'text', '讨论新产品合作事宜', 'completed', 120.6508000, 28.0189000, '2026-04-28', '2026-04-28 14:30:00', NOW(), NOW())", cust1);
        jdbcTemplate.update("INSERT INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, longitude, latitude, visit_date, visit_time, created_at, updated_at) VALUES ('VIS20260428002', ?, 'user_manager', 'text', '项目跟进', 'completed', 120.8100000, 27.9900000, '2026-04-28', '2026-04-28 10:15:00', NOW(), NOW())", cust2);
        jdbcTemplate.update("INSERT INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, longitude, latitude, visit_date, visit_time, created_at, updated_at) VALUES ('VIS20260429001', ?, 'user_staff', 'text', '产品演示', 'intention', 120.6200000, 28.0100000, '2026-04-29', '2026-04-29 09:00:00', NOW(), NOW())", cust3);
        jdbcTemplate.update("INSERT INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, longitude, latitude, visit_date, visit_time, created_at, updated_at) VALUES ('VIS20260429002', ?, 'user_staff', 'text', '合同签署', 'intention', 120.9800000, 28.1100000, '2026-04-29', '2026-04-29 14:00:00', NOW(), NOW())", cust4);
        jdbcTemplate.update("INSERT INTO biz_visits (visit_no, customer_id, manager_id, visit_type, content, status, longitude, latitude, visit_date, visit_time, created_at, updated_at) VALUES ('VIS20260430001', ?, 'user_manager', 'text', '财务审计', 'intention', 120.6700000, 28.0050000, '2026-04-30', '2026-04-30 10:30:00', NOW(), NOW())", cust5);
    }

    private void initTasks() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_tasks", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date, created_at, updated_at) VALUES ('TASK001', '拜访温州科技有限公司', '讨论新产品合作方案', 'visit', 'high', 'pending', 'user_manager', 'user_admin', 'ORG004', '2026-05-02 18:00:00', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date, created_at, updated_at) VALUES ('TASK002', '跟进浙江贸易集团贷款审批', '催促审批流程', 'follow_up', 'high', 'in_progress', 'user_staff', 'user_admin', 'ORG004', '2026-04-30 18:00:00', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date, created_at, updated_at) VALUES ('TASK003', '整理华东电子科技财务报表', '', 'document', 'medium', 'pending', 'user_staff', 'user_admin', 'ORG017', '2026-05-05 18:00:00', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date, created_at, updated_at) VALUES ('TASK004', '提交月度客户拜访总结', '汇总本月所有拜访记录和成果', 'report', 'medium', 'in_progress', 'user_manager', 'user_admin', 'ORG004', '2026-04-30 18:00:00', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_tasks (task_no, task_title, task_desc, task_type, priority, status, assignee_id, assigner_id, org_id, due_date, created_at, updated_at) VALUES ('TASK005', '更新客户风险评估报告', '', 'review', 'low', 'pending', 'user_staff', 'user_admin', 'ORG017', '2026-05-10 18:00:00', NOW(), NOW())");
    }

    private void initFormTemplates() {
        int count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM biz_form_templates", Integer.class);
        if (count > 0) return;

        jdbcTemplate.update("INSERT INTO biz_form_templates (template_code, template_name, category, description, fields, version, status, layout, created_by, created_at, updated_at) VALUES ('TPL_CUSTOMER_BASIC', '客户基本信息表', 'customer', '客户基本信息采集', '[{\"key\":\"customerName\",\"label\":\"客户名称\",\"type\":\"input\",\"required\":true},{\"key\":\"customerType\",\"label\":\"客户类型\",\"type\":\"select\",\"options\":[\"bank\",\"external\"],\"required\":true},{\"key\":\"industry\",\"label\":\"行业\",\"type\":\"input\"},{\"key\":\"address\",\"label\":\"地址\",\"type\":\"textarea\"},{\"key\":\"contactName\",\"label\":\"联系人\",\"type\":\"input\"},{\"key\":\"contactPhone\",\"label\":\"联系电话\",\"type\":\"input\"}]', 1, 'published', 'double_col', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_form_templates (template_code, template_name, category, description, fields, version, status, layout, created_by, created_at, updated_at) VALUES ('TPL_VISIT_RECORD', '拜访记录表', 'visit', '客户拜访信息记录', '[{\"key\":\"visitDate\",\"label\":\"拜访日期\",\"type\":\"date\",\"required\":true},{\"key\":\"visitType\",\"label\":\"拜访类型\",\"type\":\"select\",\"options\":[\"text\",\"audio\"]},{\"key\":\"content\",\"label\":\"拜访内容\",\"type\":\"textarea\",\"required\":true},{\"key\":\"nextVisitDate\",\"label\":\"下次拜访日期\",\"type\":\"date\"}]', 1, 'published', 'single_col', 'user_admin', NOW(), NOW())");
        jdbcTemplate.update("INSERT INTO biz_form_templates (template_code, template_name, category, description, fields, version, status, layout, created_by, created_at, updated_at) VALUES ('TPL_CREDIT_APPLY', '授信申请表', 'loan', '客户授信申请', '[{\"key\":\"customerName\",\"label\":\"客户名称\",\"type\":\"input\",\"required\":true},{\"key\":\"applyAmount\",\"label\":\"申请金额\",\"type\":\"number\",\"required\":true},{\"key\":\"loanTerm\",\"label\":\"贷款期限\",\"type\":\"select\",\"options\":[\"6个月\",\"12个月\",\"24个月\",\"36个月\"]},{\"key\":\"purpose\",\"label\":\"贷款用途\",\"type\":\"textarea\",\"required\":true}]', 1, 'draft', 'double_col', 'user_admin', NOW(), NOW())");
    }

    private void resetAdminPassword() {
        try {
            String adminPwd = passwordEncoder.encode("admin123");
            String managerPwd = passwordEncoder.encode("manager123");
            String staffPwd = passwordEncoder.encode("staff123");

            jdbcTemplate.update(
                "UPDATE sys_users SET password = ?, login_attempts = 0, status = 'active' WHERE user_id = 'user_admin'",
                adminPwd
            );
            jdbcTemplate.update(
                "UPDATE sys_users SET password = ?, login_attempts = 0, status = 'active' WHERE user_id = 'user_manager'",
                managerPwd
            );
            jdbcTemplate.update(
                "UPDATE sys_users SET password = ?, login_attempts = 0, status = 'active' WHERE user_id = 'user_staff'",
                staffPwd
            );
        } catch (Exception e) {
            log.warn("Password reset failed: {}", e.getMessage());
        }
    }
}
