import api from '@/utils/api'

const DEFAULT_TEAM_ID = 'TEAM001'

export function getTeamMembers(teamId = DEFAULT_TEAM_ID) {
  return api.get(`/trajectory/team-members/${teamId}`)
}

export function getTeamTrajectory(teamId, startDate, endDate) {
  const params = {}
  if (startDate) params.startDate = startDate
  if (endDate) params.endDate = endDate
  return api.get(`/trajectory/team/${teamId}`, { params })
}

export function getMemberTrajectory(managerId, startDate, endDate) {
  const params = {}
  if (startDate) params.startDate = startDate
  if (endDate) params.endDate = endDate
  return api.get(`/trajectory/member/${managerId}`, { params })
}

export function getTrajectoryStats(teamId, managerId, startDate, endDate) {
  const params = { teamId }
  if (managerId) params.managerId = managerId
  if (startDate) params.startDate = startDate
  if (endDate) params.endDate = endDate
  return api.get('/trajectory/stats', { params })
}

export function getAnomalyAlerts(teamId = DEFAULT_TEAM_ID) {
  return api.get(`/trajectory/alerts/${teamId}`)
}

export function getRealtimePositions(teamId = DEFAULT_TEAM_ID) {
  return api.get('/trajectory/realtime', { params: { teamId } })
}

export function reportLocation(data) {
  return api.post('/trajectory/report', data)
}

export function getManagerVisits(managerId, startDate, endDate) {
  const params = { managerId, page: 1, pageSize: 50 }
  if (startDate) params.startDate = startDate
  if (endDate) params.endDate = endDate
  return api.get('/visits', { params })
}
