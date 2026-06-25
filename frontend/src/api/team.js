import api from '../utils/api.js'

/**
 * 团队管理API模块
 * 涵盖：团队信息管理 + 团队成员管理
 */

// ==================== 团队信息管理 ====================

/** 获取团队列表（支持按机构、状态、名称筛选） */
export function getTeams(params) {
  return api.get('/system/teams', { params })
}

/** 获取团队详情 */
export function getTeamDetail(teamId) {
  return api.get(`/system/teams/${teamId}`)
}

/** 创建团队 */
export function createTeam(data) {
  return api.post('/system/teams', data)
}

/** 更新团队信息 */
export function updateTeam(teamId, data) {
  return api.put(`/system/teams/${teamId}`, data)
}

/** 团队状态变更（启用/停用/解散） */
export function changeTeamStatus(teamId, data) {
  return api.put(`/system/teams/${teamId}/status`, data)
}

/** 解散团队 */
export function dissolveTeam(teamId, reason) {
  return api.delete(`/system/teams/${teamId}`, { data: { reason } })
}

// ==================== 团队成员管理 ====================

/** 获取团队成员列表 */
export function getTeamMembers(teamId) {
  return api.get(`/system/teams/${teamId}/members`)
}

/** 添加团队成员 */
export function addTeamMembers(teamId, data) {
  return api.post(`/system/teams/${teamId}/members`, data)
}

/** 移除团队成员 */
export function removeTeamMember(teamId, userId, customerHandleType = 'pool', targetMemberId = null) {
  const params = { customerHandleType }
  if (targetMemberId) params.targetMemberId = targetMemberId
  return api.delete(`/system/teams/${teamId}/members/${userId}`, { params })
}

/** 变更成员角色 */
export function changeMemberRole(teamId, userId, memberRole) {
  return api.put(`/system/teams/${teamId}/members/${userId}/role`, { memberRole })
}

/** 变更成员工作状态 */
export function changeMemberWorkStatus(teamId, userId, data) {
  return api.put(`/system/teams/${teamId}/members/${userId}/status`, data)
}

/** 获取成员详情（含客户分布统计） */
export function getMemberDetail(teamId, userId) {
  return api.get(`/system/teams/${teamId}/members/${userId}/detail`)
}

// ==================== 辅助接口 ====================

/** 获取机构列表（用于下拉选择） */
export function getOrganizations() {
  return api.get('/system/teams/organizations')
}

/** 获取可添加用户列表 */
export function getAvailableUsers(keyword = '') {
  return api.get('/system/teams/available-users', { params: { keyword } })
}
