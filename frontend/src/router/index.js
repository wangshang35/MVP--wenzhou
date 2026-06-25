import { createRouter, createWebHistory } from 'vue-router'
import { usePermission } from '../composables/usePermission.js'

const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { noLayout: true }
  },
  {
    path: '/redirect/:path(.*)',
    name: 'Redirect',
    component: () => import('../views/Redirect.vue'),
    meta: { noLayout: true }
  },
  {
    path: '/',
    component: () => import('../components/layout/SystemLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'map', name: 'Map', component: () => import('../views/NearbyCustomers.vue') },
      { path: 'customer/:id', name: 'CustomerDetail', component: () => import('../views/CustomerDetail.vue') },
      { path: 'customer-identify', name: 'CustomerIdentify', component: () => import('../views/CustomerIdentify.vue') },
      { path: 'visits', name: 'Visits', component: () => import('../views/Visits.vue') },
      { path: 'team', name: 'Team', component: () => import('../views/Team.vue') },
      { path: 'trajectory', name: 'Trajectory', component: () => import('../views/Trajectory.vue') },
      { path: 'statistics', name: 'Statistics', component: () => import('../views/Statistics.vue') },
      { path: 'tasks', name: 'Tasks', component: () => import('../views/Tasks.vue') },
      { path: 'pool/public', name: 'PoolPublicList', component: () => import('../views/PoolPublicList.vue') },
      { path: 'pool/public/customer/:id', name: 'PoolPublicCustomerDetail', component: () => import('../views/PoolPublicCustomerDetail.vue') },
      { path: 'pool/rules', name: 'PoolRules', component: () => import('../views/PoolRules.vue') },
      { path: 'pool/monitor', name: 'PoolMonitor', component: () => import('../views/PoolMonitor.vue') },
      { path: 'pool/intervention', name: 'PoolIntervention', component: () => import('../views/PoolIntervention.vue') },
      { path: 'system/roles', name: 'RoleManage', component: () => import('../views/system/RoleManage.vue') },
      { path: 'system/users', name: 'UserManage', component: () => import('../views/system/UserManage.vue') },
      { path: 'system/menus', name: 'MenuManage', component: () => import('../views/system/MenuManage.vue') },
      { path: 'system/orgs', name: 'OrgManage', component: () => import('../views/system/OrgManage.vue') },
      { path: 'system/teams', name: 'TeamManage', component: () => import('../views/system/TeamManage.vue') },
      { path: 'system/team-members', name: 'TeamMemberManage', component: () => import('../views/system/TeamMemberManage.vue') },
      { path: 'system/params', name: 'ParamManage', component: () => import('../views/system/ParamManage.vue') },
      { path: 'system/dicts', name: 'DictManage', component: () => import('../views/system/DictManage.vue') },
      { path: 'system/logs', name: 'LogManage', component: () => import('../views/system/LogManage.vue') },
      { path: 'templates', name: 'TemplateManage', component: () => import('../views/TemplateManage.vue') },
      { path: 'templates/designer/:id', name: 'TemplateDesigner', component: () => import('../views/TemplateDesigner.vue') },
      { path: 'templates/preview/:id', name: 'TemplatePreview', component: () => import('../views/TemplatePreview.vue') },
      { path: 'templates/filing/:id', name: 'TemplateFiling', component: () => import('../views/TemplateFiling.vue') },
      { path: 'marketing-scene', name: 'MarketingScene', component: () => import('../views/MarketingScene.vue') }
    ]
  },
  {
    path: '/m/login',
    name: 'MobileLogin',
    component: () => import('../mobile/views/MobileLogin.vue'),
    meta: { isMobile: true, noLayout: true }
  },
  {
    path: '/m',
    name: 'MobileRoot',
    component: () => import('../mobile/MobileLayout.vue'),
    meta: { isMobile: true },
    children: [
      { path: 'home', name: 'MobileHome', component: () => import('../mobile/views/MobileHome.vue'), meta: { isMobile: true } },
      { path: 'map', name: 'MobileMap', component: () => import('../mobile/views/MobileMap.vue'), meta: { isMobile: true } },
      { path: 'customer-profile', name: 'MobileCustomerProfile', component: () => import('../mobile/views/MobileCustomerProfile.vue'), meta: { isMobile: true } },
      { path: 'visits', name: 'MobileVisits', component: () => import('../mobile/views/MobileVisits.vue'), meta: { isMobile: true } },
      { path: 'trajectory', name: 'MobileTrajectory', component: () => import('../mobile/views/MobileTrajectory.vue'), meta: { isMobile: true } },
      { path: 'team', name: 'MobileTeam', component: () => import('../mobile/views/MobileTeam.vue'), meta: { isMobile: true } },
      { path: 'statistics', name: 'MobileStatistics', component: () => import('../mobile/views/MobileStatistics.vue'), meta: { isMobile: true } },
      { path: 'tasks', name: 'MobileTasks', component: () => import('../mobile/views/MobileTasks.vue'), meta: { isMobile: true } },
      { path: 'customer/:id', name: 'MobileCustomerDetail', component: () => import('../mobile/views/MobileCustomerDetail.vue'), meta: { isMobile: true } },
      { path: 'pool/public', name: 'MobilePublicPool', component: () => import('../mobile/views/MobilePublicPool.vue'), meta: { isMobile: true } },
      { path: 'pool/public/customer/:id', name: 'MobilePoolCustomerDetail', component: () => import('../mobile/views/MobilePoolCustomerDetail.vue'), meta: { isMobile: true } },
      { path: 'pool/rules', name: 'MobilePoolRules', component: () => import('../mobile/views/MobilePoolRules.vue'), meta: { isMobile: true } },
      { path: 'pool/monitor', name: 'MobilePoolMonitor', component: () => import('../mobile/views/MobilePoolMonitor.vue'), meta: { isMobile: true } },
      { path: 'pool/intervention', name: 'MobilePoolIntervention', component: () => import('../mobile/views/MobilePoolIntervention.vue'), meta: { isMobile: true } },
      { path: 'templates', name: 'MobileTemplateManage', component: () => import('../mobile/views/MobileTemplateManage.vue'), meta: { isMobile: true } },
      { path: 'templates/designer/:id', name: 'MobileTemplateDesigner', component: () => import('../mobile/views/MobileTemplateDesigner.vue'), meta: { isMobile: true } },
      { path: 'templates/preview/:id', name: 'MobileTemplatePreview', component: () => import('../mobile/views/MobileTemplatePreview.vue'), meta: { isMobile: true } },
      { path: 'templates/filing/:id', name: 'MobileTemplateFiling', component: () => import('../mobile/views/MobileTemplateFiling.vue'), meta: { isMobile: true } },
      { path: 'system/users', name: 'MobileUserManage', component: () => import('../mobile/views/system/MobileUserManage.vue'), meta: { isMobile: true } },
      { path: 'system/roles', name: 'MobileRoleManage', component: () => import('../mobile/views/system/MobileRoleManage.vue'), meta: { isMobile: true } },
      { path: 'system/menus', name: 'MobileMenuManage', component: () => import('../mobile/views/system/MobileMenuManage.vue'), meta: { isMobile: true } },
      { path: 'system/orgs', name: 'MobileOrgManage', component: () => import('../mobile/views/system/MobileOrgManage.vue'), meta: { isMobile: true } },
      { path: 'system/teams', name: 'MobileTeamManage', component: () => import('../mobile/views/system/MobileTeamManage.vue'), meta: { isMobile: true } },
      { path: 'system/team-members', name: 'MobileTeamMemberManage', component: () => import('../mobile/views/system/MobileTeamMemberManage.vue'), meta: { isMobile: true } },
      { path: 'system/dicts', name: 'MobileDictManage', component: () => import('../mobile/views/system/MobileDictManage.vue'), meta: { isMobile: true } },
      { path: 'system/params', name: 'MobileParamManage', component: () => import('../mobile/views/system/MobileParamManage.vue'), meta: { isMobile: true } },
      { path: 'system/logs', name: 'MobileLogManage', component: () => import('../mobile/views/system/MobileLogManage.vue'), meta: { isMobile: true } },
      { path: 'marketing-scene', name: 'MobileMarketingScene', component: () => import('../mobile/views/MobileMarketingScene.vue'), meta: { isMobile: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const pcToMobilePath = {
  '/': '/m/home', '/map': '/m/map', '/visits': '/m/visits',
  '/customer-identify': '/m/customer-profile',
  '/team': '/m/team', '/trajectory': '/m/trajectory',
  '/statistics': '/m/statistics',
  '/tasks': '/m/tasks', '/login': '/m/login',
  '/pool/public': '/m/pool/public',
  '/pool/rules': '/m/pool/rules',
  '/pool/monitor': '/m/pool/monitor',
  '/pool/intervention': '/m/pool/intervention',
  '/templates': '/m/templates',
  '/system/users': '/m/system/users',
  '/system/roles': '/m/system/roles',
  '/system/menus': '/m/system/menus',
  '/system/orgs': '/m/system/orgs',
  '/system/teams': '/m/system/teams',
  '/system/team-members': '/m/system/team-members',
  '/system/dicts': '/m/system/dicts',
  '/system/params': '/m/system/params',
  '/system/logs': '/m/system/logs',
  '/marketing-scene': '/m/marketing-scene'
}

const mobileToPcPath = {
  '/m/home': '/', '/m/map': '/map', '/m/visits': '/visits',
  '/m/customer-profile': '/customer-identify',
  '/m/team': '/team', '/m/trajectory': '/trajectory',
  '/m/statistics': '/statistics',
  '/m/tasks': '/tasks', '/m/login': '/login',
  '/m/pool/public': '/pool/public',
  '/m/pool/rules': '/pool/rules',
  '/m/pool/monitor': '/pool/monitor',
  '/m/pool/intervention': '/pool/intervention',
  '/m/templates': '/templates',
  '/m/system/users': '/system/users',
  '/m/system/roles': '/system/roles',
  '/m/system/menus': '/system/menus',
  '/m/system/orgs': '/system/orgs',
  '/m/system/teams': '/system/teams',
  '/m/system/team-members': '/system/team-members',
  '/m/system/dicts': '/system/dicts',
  '/m/system/params': '/system/params',
  '/m/system/logs': '/system/logs',
  '/m/marketing-scene': '/marketing-scene'
}

router.beforeEach(async (to, from, next) => {
  const isLoggedIn = localStorage.getItem('token')
  const isMobileRoute = to.path.startsWith('/m/')
  const isLoginPage = to.path === '/login' || to.path === '/m/login'

  if (isMobile && !isMobileRoute && !isLoginPage) {
    const mobilePath = pcToMobilePath[to.path]
    if (mobilePath) { next(mobilePath); return }
    if (to.path.startsWith('/customer/')) { next('/m' + to.path); return }
    if (to.path.startsWith('/pool/public/customer/')) { next('/m' + to.path); return }
    if (to.path.startsWith('/pool/')) { next('/m' + to.path); return }
    if (to.path.startsWith('/templates/')) { next('/m' + to.path); return }
    if (to.path.startsWith('/system/')) { next('/m' + to.path); return }
    next('/m/home'); return
  }

  if (!isMobile && isMobileRoute) {
    const pcPath = mobileToPcPath[to.path]
    if (pcPath) { next(pcPath); return }
    if (to.path.startsWith('/m/customer/')) { next(to.path.replace('/m', '')); return }
    if (to.path.startsWith('/m/pool/')) { next(to.path.replace('/m', '')); return }
    if (to.path.startsWith('/m/templates/')) { next(to.path.replace('/m', '')); return }
    if (to.path.startsWith('/m/system/')) { next(to.path.replace('/m', '')); return }
    next('/'); return
  }

  if (!isLoggedIn && !isLoginPage) {
    next(isMobile ? '/m/login' : '/login'); return
  }

  if (isLoggedIn && isLoginPage) {
    next(isMobile ? '/m/home' : '/'); return
  }

  if (isMobile && to.path === '/m') { next('/m/home'); return }

  if (isLoggedIn && !isMobileRoute && !isLoginPage) {
    const { loadUserPermissions, hasPermission, loaded } = usePermission()
    if (!loaded.value) {
      await loadUserPermissions()
    }
    const routePermissionMap = {
      '/map': 'map:access',
      '/visits': 'visits:access',
      '/team': 'team:access',
      '/trajectory': 'trajectory:access',
      '/tasks': 'tasks:access',
      '/statistics': 'statistics:access'
    }
    const path = to.path
    let requiredPerm = routePermissionMap[path]
    if (!requiredPerm) {
      if (path.startsWith('/pool')) requiredPerm = 'pool:access'
      else if (path.startsWith('/system')) requiredPerm = 'system:access'
      else if (path.startsWith('/templates')) requiredPerm = 'templates:access'
    }
    if (requiredPerm && !hasPermission(requiredPerm)) {
      next('/'); return
    }
  }

  next()
})

export default router
