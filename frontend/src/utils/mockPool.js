/**
 * 客户池管理 - 前端Mock数据
 */

export const mockManagers = [
  { id: 'm001', name: '张三', teamId: 't001', role: 'manager', clientCount: 45, protectedCount: 3, strongIntentionCount: 8, warningCount: 0 },
  { id: 'm002', name: '李四', teamId: 't001', role: 'manager', clientCount: 38, protectedCount: 5, strongIntentionCount: 12, warningCount: 2 },
  { id: 'm003', name: '王五', teamId: 't001', role: 'manager', clientCount: 52, protectedCount: 2, strongIntentionCount: 6, warningCount: 0 },
  { id: 'm004', name: '赵六', teamId: 't001', role: 'manager', clientCount: 30, protectedCount: 7, strongIntentionCount: 15, warningCount: 0 },
  { id: 'm005', name: '陈团队长', teamId: 't001', role: 'supervisor', clientCount: 0, protectedCount: 0, strongIntentionCount: 0, warningCount: 0 }
]

export const mockPublicPoolCustomers = [
  { id: 'c101', name: '温州AA商贸有限公司', type: 'external', industry: '批发零售', region: '鹿城区', address: '温州市鹿城区人民路128号', poolStatus: 'public', returnReason: '超30天无跟进', returnedAt: '2026-05-03', previousManager: '王五', coolingUntil: null },
  { id: 'c102', name: '温州BB制造有限公司', type: 'external', industry: '制造业', region: '瓯海区', address: '温州市瓯海区工业园1号', poolStatus: 'public', returnReason: '强制回收', returnedAt: '2026-05-04', previousManager: '赵六', coolingUntil: '2026-05-11' },
  { id: 'c103', name: '温州CC科技有限公司', type: 'external', industry: '信息技术', region: '龙湾区', address: '温州市龙湾区高新路56号', poolStatus: 'public', returnReason: '标记已流失', returnedAt: '2026-05-01', previousManager: '李四', coolingUntil: null },
  { id: 'c104', name: '浙江DD物流有限公司', type: 'external', industry: '物流运输', region: '鹿城区', address: '温州市鹿城区车站大道88号', poolStatus: 'public', returnReason: '超30天无跟进', returnedAt: '2026-05-05', previousManager: '张三', coolingUntil: null },
  { id: 'c105', name: '温州EE餐饮管理有限公司', type: 'external', industry: '餐饮服务', region: '鹿城区', address: '温州市鹿城区解放路200号', poolStatus: 'public', returnReason: '离职自动回收', returnedAt: '2026-04-28', previousManager: '已离职', coolingUntil: null },
  { id: 'c106', name: '温州FF进出口贸易公司', type: 'external', industry: '进出口贸易', region: '瓯海区', address: '温州市瓯海区商务中心3号', poolStatus: 'public', returnReason: '保护期超期无动作', returnedAt: '2026-05-02', previousManager: '王五', coolingUntil: null },
  { id: 'c107', name: '浙江GG新能源科技有限公司', type: 'external', industry: '新能源', region: '龙湾区', address: '温州市龙湾区创业路10号', poolStatus: 'public', returnReason: '超30天无跟进', returnedAt: '2026-05-06', previousManager: '李四', coolingUntil: null },
  { id: 'c108', name: '温州HH文化传媒有限公司', type: 'external', industry: '文化传媒', region: '鹿城区', address: '温州市鹿城区文化路99号', poolStatus: 'public', returnReason: '强制回收', returnedAt: '2026-04-30', previousManager: '张三', coolingUntil: '2026-05-07' }
]

export const mockMyCustomers = [
  { id: 'c201', name: '温州XX科技有限公司', type: 'bank', industry: '信息技术', region: '鹿城区', address: '温州市鹿城区XX路XX号', poolStatus: 'protected', intentionLevel: 'strong', businessTags: ['贷款意向', '对公潜力'], protectionExpireAt: '2026-05-21', lastValidVisitAt: '2026-05-06 14:30', lastStatusUpdateAt: '2026-05-06 11:00', claimedAt: '2026-05-06', managerId: 'm001', managerName: '张三', warningDays: 0, returnWarning: false },
  { id: 'c202', name: '浙江YZ电子有限公司', type: 'bank', industry: '电子制造', region: '瓯海区', address: '温州市瓯海区XX大道XX号', poolStatus: 'assigned', intentionLevel: 'cultivating', businessTags: ['理财偏好'], protectionExpireAt: null, lastValidVisitAt: '2026-05-03 10:00', lastStatusUpdateAt: '2026-05-03 10:00', claimedAt: '2026-04-20', managerId: 'm001', managerName: '张三', warningDays: 0, returnWarning: false },
  { id: 'c203', name: '温州LM贸易有限公司', type: 'external', industry: '批发零售', region: '龙湾区', address: '温州市龙湾区XX街XX号', poolStatus: 'assigned', intentionLevel: 'none', businessTags: [], protectionExpireAt: null, lastValidVisitAt: '2026-04-01 09:00', lastStatusUpdateAt: '2026-04-01 09:00', claimedAt: '2026-03-15', managerId: 'm001' }
]

export const mockTimelineEvents = [
  { id: 't1', type: 'visit', date: '2026-05-06 14:30', content: '上门拜访，洽谈贷款产品方案', icon: 'records-o', iconColor: '#4A7CF7' },
  { id: 't2', type: 'status_change', date: '2026-05-03 10:00', content: '意向状态更新为"意向强烈"', icon: 'label-o', iconColor: '#F57C00' },
  { id: 't3', type: 'visit', date: '2026-04-28 15:00', content: '电话回访，了解企业经营情况', icon: 'phone-o', iconColor: '#4A7CF7' },
  { id: 't4', type: 'claim', date: '2026-04-25 09:00', content: '从公共池认领该客户', icon: 'add-o', iconColor: '#2E7D32' },
  { id: 't5', type: 'visit', date: '2026-04-20 16:00', content: '首次拜访，收集基本信息和需求', icon: 'records-o', iconColor: '#4A7CF7' }
]

export const mockPoolRules = {
  global: {
    enabled: true,
    noVisitDays: 30,
    noStatusUpdateDays: 30,
    logicOperator: 'AND',
    warningDays: 3,
    warningMethods: { inApp: true, sms: true },
    warningRemedial: true,
    accelerateForNoneIntention: true,
    accelerateDays: 15,
    exemptStrongIntention: true,
    immediateForLost: true,
    protectionDays: 15,
    protectionExtensionDays: 15,
    strongIntentionExtensionDays: 30,
    protectionMaxDays: 90,
    coolingDays: 7
  }
}

export const mockPoolStatistics = {
  publicPoolTotal: 128,
  todayNewInPool: 5,
  upcomingReturn: 12,
  todayClaimed: 3,
  publicPoolChange: 3,
  todayNewChange: -2,
  upcomingReturnChange: 5,
  todayClaimedChange: 1
}

export const mockPoolOperationLogs = [
  { id: 'log1', time: '2026-05-06 14:30', customerName: '温州XX科技有限公司', operationType: 'claim', operationTypeLabel: '认领', operatorName: '张三', operatorRole: '客户经理', detail: '从公共池认领，保护期至2026-05-21', fromManager: '公共池', toManager: '张三' },
  { id: 'log2', time: '2026-05-06 10:00', customerName: '温州BB制造有限公司', operationType: 'auto_return', operationTypeLabel: '自动退回', operatorName: '系统', operatorRole: '系统', detail: '连续30天无有效拜访且无状态更新', fromManager: '赵六', toManager: '公共池' },
  { id: 'log3', time: '2026-05-05 09:00', customerName: '温州CC科技有限公司', operationType: 'force_return', operationTypeLabel: '强制回收', operatorName: '陈团队长', operatorRole: '团队长', detail: '长期未跟进，强制回收至公共池', fromManager: '王五', toManager: '公共池' },
  { id: 'log4', time: '2026-05-04 16:00', customerName: '温州DD贸易有限公司', operationType: 'reassign', operationTypeLabel: '改派', operatorName: '陈团队长', operatorRole: '团队长', detail: '区域调整，改派', fromManager: '张三', toManager: '李四' },
  { id: 'log5', time: '2026-05-03 11:00', customerName: '浙江EE科技', operationType: 'status_change', operationTypeLabel: '状态变更', operatorName: '李四', operatorRole: '客户经理', detail: '意向等级从"持续培育"变更为"意向强烈"', fromManager: '李四', toManager: '李四' },
  { id: 'log6', time: '2026-05-02 08:00', customerName: '温州FF制造', operationType: 'release', operationTypeLabel: '保护期释放', operatorName: '系统', operatorRole: '系统', detail: '保护期到期，超期无动作自动释放', fromManager: '王五', toManager: '公共池' },
  { id: 'log7', time: '2026-05-01 09:30', customerName: '温州GG商贸', operationType: 'claim', operationTypeLabel: '认领', operatorName: '赵六', operatorRole: '客户经理', detail: '从公共池认领，保护期至2026-05-16', fromManager: '公共池', toManager: '赵六' },
  { id: 'log8', time: '2026-04-30 17:00', customerName: '浙江HH投资', operationType: 'resign_return', operationTypeLabel: '离职回收', operatorName: '系统', operatorRole: '系统', detail: '客户经理离职，名下客户自动回收', fromManager: '已离职员工', toManager: '公共池' }
]

export const operationTypeOptions = [
  { value: '', label: '全部类型' },
  { value: 'claim', label: '认领' },
  { value: 'release', label: '保护期释放' },
  { value: 'auto_return', label: '自动退回' },
  { value: 'force_return', label: '强制回收' },
  { value: 'reassign', label: '改派' },
  { value: 'status_change', label: '状态变更' },
  { value: 'resign_return', label: '离职回收' }
]

export const intentionLevelOptions = [
  { label: '意向强烈', value: 'strong', color: '#E34D59', bgColor: '#FFF0F0' },
  { label: '持续培育', value: 'cultivating', color: '#4A7CF7', bgColor: '#EBF0FF' },
  { label: '暂无意向', value: 'none', color: '#9CA3AF', bgColor: '#F3F4F6' },
  { label: '已流失', value: 'lost', color: '#6B7280', bgColor: '#F3F4F6' }
]

export const poolStatusOptions = {
  'public': { label: '公共池', color: '#9CA3AF', bgColor: '#F3F4F6' },
  'assigned': { label: '已分配', color: '#4A7CF7', bgColor: '#EBF0FF' },
  'protected': { label: '保护期', color: '#2E7D32', bgColor: '#E8F5E9' }
}

export const mockPublicPoolStatistics = {
  available: 105,
  cooling: 8,
  todayNew: 15,
  todayClaimed: 6
}

export const mockPublicPoolCustomerDetail = {
  id: 'c101',
  name: '温州AA商贸有限公司',
  type: 'external',
  industry: '批发零售',
  region: '鹿城区',
  address: '温州市鹿城区人民路128号',
  creditCode: '91330300MAXXXXXXXXX',
  registeredCapital: '5000万元',
  establishedDate: '2018-03-15',
  legalPerson: '陈XX',
  phone: '0577-88XXXXXX',
  poolStatus: 'public',
  returnReason: '超30天无有效拜访',
  returnedAt: '2026-05-03 08:00',
  previousManager: '王五',
  lastVisitAt: '2026-04-01',
  coolingUntil: null,
  businessStatus: '正常经营',
  createdAt: '2025-08-15',
  claimHistory: [
    { date: '2026-05-03', type: 'auto_return', typeLabel: '系统自动退回', reason: '连续30天无有效拜访', from: '王五', to: '公共池' },
    { date: '2025-12-01', type: 'claim', typeLabel: '客户经理认领', reason: '', from: '公共池', to: '王五' },
    { date: '2025-08-20', type: 'auto_return', typeLabel: '系统自动退回', reason: '保护期超期无动作', from: '李四', to: '公共池' },
    { date: '2025-08-15', type: 'init', typeLabel: '系统初始化', reason: '客户首次进入公共池', from: '-', to: '公共池' }
  ],
  relatedCompanies: [
    { id: 'rc1', name: '浙江AA集团控股有限公司', relationType: '母公司' },
    { id: 'rc2', name: '温州AA供应链管理有限公司', relationType: '子公司' },
    { id: 'rc3', name: '温州AA电子商务有限公司', relationType: '子公司' }
  ]
}

export const returnReasonOptions = [
  { value: '', label: '全部原因' },
  { value: '超30天无跟进', label: '超30天无跟进' },
  { value: '强制回收', label: '强制回收' },
  { value: '标记已流失', label: '标记已流失' },
  { value: '保护期超期无动作', label: '保护期超期无动作' },
  { value: '离职自动回收', label: '离职自动回收' }
]

export const industryFilterOptions = [
  { value: '', label: '全部行业' },
  { value: '批发零售', label: '批发零售' },
  { value: '制造业', label: '制造业' },
  { value: '信息技术', label: '信息技术' },
  { value: '物流运输', label: '物流运输' },
  { value: '餐饮服务', label: '餐饮服务' },
  { value: '进出口贸易', label: '进出口贸易' },
  { value: '新能源', label: '新能源' },
  { value: '文化传媒', label: '文化传媒' }
]

export const regionFilterOptions = [
  { value: '', label: '全部区域' },
  { value: '鹿城区', label: '鹿城区' },
  { value: '瓯海区', label: '瓯海区' },
  { value: '龙湾区', label: '龙湾区' }
]
