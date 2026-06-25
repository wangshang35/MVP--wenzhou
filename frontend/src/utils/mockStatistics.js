export const dashboardStats = {
  myCustomers: 32,
  todayVisits: 5,
  pendingTasks: 3,
  protectionCustomers: 8,
  visitTrendWeekOnWeek: '+15%',
  targetCompletion: '78%'
}

export const visitTrendData = {
  week: {
    labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    current: [8, 10, 12, 9, 6, 3, 2],
    previous: [6, 8, 9, 7, 5, 2, 1]
  },
  month: {
    labels: ['第1周', '第2周', '第3周', '第4周'],
    current: [35, 42, 38, 45],
    previous: [30, 38, 35, 40]
  }
}

export const customerIntentionDistribution = [
  { name: '意向强烈', value: 8, color: '#4A7CF7' },
  { name: '持续培育', value: 15, color: '#67C23A' },
  { name: '暂无意向', value: 6, color: '#E6A23C' },
  { name: '已流失', value: 3, color: '#F56C6C' }
]

export const pendingTasks = [
  { id: 't1', title: '拜访温州XX科技有限公司', priority: 'high', dueDate: '2026-05-10' },
  { id: 't2', title: '提交本周工作报告', priority: 'medium', dueDate: '2026-05-09' },
  { id: 't3', title: '更新客户状态标记', priority: 'low', dueDate: '2026-05-11' },
  { id: 't4', title: '跟进浙江YZ电子有限公司', priority: 'medium', dueDate: '2026-05-12' }
]

export const poolStats = {
  totalPool: 128,
  todayNewEntry: 15,
  todayClaimed: 8,
  coolingCustomers: 23
}

export const poolEntryReasonDistribution = [
  { name: '超30天无跟进', value: 45, color: '#4A7CF7' },
  { name: '超30天无状态更新', value: 38, color: '#67C23A' },
  { name: '暂无意向加速', value: 25, color: '#E6A23C' },
  { name: '已流失', value: 12, color: '#F56C6C' },
  { name: '强制回收', value: 8, color: '#909399' }
]

export const claimRanking = [
  { rank: 1, name: '张三', count: 12 },
  { rank: 2, name: '李四', count: 10 },
  { rank: 3, name: '王五', count: 8 },
  { rank: 4, name: '赵六', count: 6 },
  { rank: 5, name: '钱七', count: 5 }
]

export const poolFlowTrend = {
  week: {
    labels: ['05-01', '05-02', '05-03', '05-04', '05-05', '05-06', '05-07'],
    entry: [18, 25, 22, 30, 15, 20, 28],
    claim: [12, 18, 15, 22, 10, 14, 20]
  },
  month: {
    labels: ['第1周', '第2周', '第3周', '第4周'],
    entry: [85, 110, 95, 120],
    claim: [60, 80, 70, 90]
  }
}

export const teamOverview = {
  memberCount: 6,
  totalCustomers: 156,
  todayVisits: 28,
  taskCompletionRate: 85,
  customerBalance: 88
}

export const teamRanking = [
  { rank: 1, name: '张三', visits: 32, newCustomers: 5, totalCustomers: 32, completionRate: 95 },
  { rank: 2, name: '李四', visits: 28, newCustomers: 4, totalCustomers: 28, completionRate: 88 },
  { rank: 3, name: '王五', visits: 24, newCustomers: 3, totalCustomers: 24, completionRate: 92 },
  { rank: 4, name: '赵六', visits: 22, newCustomers: 3, totalCustomers: 22, completionRate: 85 },
  { rank: 5, name: '钱七', visits: 20, newCustomers: 2, totalCustomers: 30, completionRate: 80 },
  { rank: 6, name: '孙八', visits: 18, newCustomers: 2, totalCustomers: 20, completionRate: 75 }
]

export const teamPoolFlow = {
  todayEntry: 5,
  todayClaim: 3,
  todayReturn: 2,
  reassignCount: 1,
  forceReturnCount: 0
}

export const orgOverview = {
  totalCustomers: 2856,
  totalVisits: 8423,
  newCustomers: 156,
  taskCompletionRate: 82,
  publicPoolCount: 128
}

export const orgCustomerDistribution = [
  { name: '鹿城支行', value: 915, color: '#4A7CF7' },
  { name: '瓯海支行', value: 685, color: '#67C23A' },
  { name: '龙湾支行', value: 628, color: '#E6A23C' },
  { name: '乐清支行', value: 343, color: '#F56C6C' },
  { name: '瑞安支行', value: 285, color: '#909399' }
]

export const teamCompletionRanking = [
  { name: '第一团队', rate: 92, color: '#4A7CF7' },
  { name: '第二团队', rate: 78, color: '#67C23A' },
  { name: '第三团队', rate: 65, color: '#E6A23C' },
  { name: '第四团队', rate: 58, color: '#F56C6C' }
]

export const orgPoolFlowTrend = {
  labels: ['第1周', '第2周', '第3周', '第4周', '第5周'],
  entry: [45, 62, 55, 70, 48],
  claim: [35, 48, 42, 55, 38]
}

export const orgWarnings = [
  { type: 'distribution', message: '有 12 位客户经理客户数超出团队平均 30%', count: 12 },
  { type: 'return', message: '有 28 个客户将在3天内触发退回规则', count: 28 }
]

export const warningOverview = {
  returningSoon: 12,
  overdueVisit: 8,
  protectionExpiring: 5,
  distributionImbalance: 3
}

export const returningSoonList = [
  { id: 'w1', customerName: '温州AA商贸有限公司', manager: '李四', lastVisit: '2026-04-01', warningDate: '2026-05-09' },
  { id: 'w2', customerName: '温州BB制造有限公司', manager: '张三', lastVisit: '2026-04-03', warningDate: '2026-05-10' },
  { id: 'w3', customerName: '温州CC科技有限公司', manager: '王五', lastVisit: '2026-04-05', warningDate: '2026-05-11' },
  { id: 'w4', customerName: '浙江DD物流有限公司', manager: '赵六', lastVisit: '2026-04-02', warningDate: '2026-05-09' },
  { id: 'w5', customerName: '温州EE餐饮管理有限公司', manager: '钱七', lastVisit: '2026-04-08', warningDate: '2026-05-12' }
]

export const overdueVisitList = [
  { id: 'v1', customerName: '温州FF进出口贸易公司', manager: '张三', lastVisit: '2026-03-25', overdueDays: 42 },
  { id: 'v2', customerName: '浙江GG新能源科技有限公司', manager: '李四', lastVisit: '2026-03-28', overdueDays: 39 },
  { id: 'v3', customerName: '温州HH文化传媒有限公司', manager: '王五', lastVisit: '2026-04-01', overdueDays: 35 }
]

export const protectionExpiringList = [
  { id: 'p1', customerName: '温州XX科技有限公司', manager: '张三', expireDate: '2026-05-09', daysLeft: 2 },
  { id: 'p2', customerName: '浙江YZ电子有限公司', manager: '李四', expireDate: '2026-05-10', daysLeft: 3 },
  { id: 'p3', customerName: '温州LM贸易有限公司', manager: '王五', expireDate: '2026-05-11', daysLeft: 4 }
]

export const distributionImbalanceList = [
  { id: 'd1', manager: '张三', customerCount: 32, teamAverage: 26, deviation: '+23%' },
  { id: 'd2', manager: '钱七', customerCount: 30, teamAverage: 26, deviation: '+15%' },
  { id: 'd3', manager: '孙八', customerCount: 20, teamAverage: 26, deviation: '-23%' }
]

export const customerStats = {
  total: 2856,
  newThisMonth: 156,
  publicPool: 128,
  personalPool: 2728,
  protection: 245,
  cooling: 67,
  returningSoon: 42
}

export const customerIndustryDistribution = [
  { name: '批发零售', value: 856, color: '#4A7CF7' },
  { name: '制造业', value: 685, color: '#67C23A' },
  { name: '信息技术', value: 513, color: '#E6A23C' },
  { name: '物流运输', value: 342, color: '#F56C6C' },
  { name: '餐饮服务', value: 228, color: '#909399' },
  { name: '其他', value: 232, color: '#C0C4CC' }
]

export const customerRegionDistribution = [
  { name: '鹿城区', value: 1028, color: '#4A7CF7' },
  { name: '瓯海区', value: 770, color: '#67C23A' },
  { name: '龙湾区', value: 571, color: '#E6A23C' },
  { name: '乐清市', value: 286, color: '#F56C6C' },
  { name: '瑞安市', value: 201, color: '#909399' }
]

export const visitStats = {
  total: 8423,
  today: 28,
  planned: 35,
  completionRate: 80,
  coverageRate: 72,
  avgDuration: '45分钟'
}

export const taskStats = {
  total: 256,
  completed: 210,
  completionRate: 82,
  overdue: 12,
  typeDistribution: [
    { name: '拜访任务', value: 98, color: '#4A7CF7' },
    { name: '跟进任务', value: 72, color: '#67C23A' },
    { name: '报告任务', value: 45, color: '#E6A23C' },
    { name: '会议任务', value: 28, color: '#F56C6C' },
    { name: '其他', value: 13, color: '#909399' }
  ],
  statusDistribution: [
    { name: '待办', value: 22, color: '#909399' },
    { name: '进行中', value: 24, color: '#E6A23C' },
    { name: '已完成', value: 210, color: '#67C23A' },
    { name: '已取消', value: 0, color: '#F56C6C' }
  ],
  priorityDistribution: [
    { name: '高', value: 45, color: '#F56C6C' },
    { name: '中', value: 128, color: '#E6A23C' },
    { name: '低', value: 83, color: '#67C23A' }
  ]
}
