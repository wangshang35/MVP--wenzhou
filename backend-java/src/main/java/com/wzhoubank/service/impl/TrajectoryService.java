package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.TrajectoryReportRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.entity.SysTeam;
import com.wzhoubank.entity.TeamMember;
import com.wzhoubank.entity.Trajectory;
import com.wzhoubank.entity.User;
import com.wzhoubank.repository.SysTeamRepository;
import com.wzhoubank.repository.TeamMemberRepository;
import com.wzhoubank.repository.TrajectoryRepository;
import com.wzhoubank.repository.UserRepository;
import com.wzhoubank.repository.VisitRepository;
import com.wzhoubank.entity.Visit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrajectoryService {

    private final TrajectoryRepository trajectoryRepository;
    private final SysTeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final VisitRepository visitRepository;

    private static final long ONLINE_THRESHOLD_MINUTES = 30;

    private static final List<String> MEMBER_COLORS = List.of("#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#9B59B6", "#1ABC9C");

    @Transactional
    public ApiResponse<Map<String, Object>> reportLocation(TrajectoryReportRequest request) {
        Trajectory trajectory = new Trajectory();
        trajectory.setManagerId(request.getManagerId());
        trajectory.setLongitude(request.getLongitude());
        trajectory.setLatitude(request.getLatitude());
        trajectory.setAccuracy(request.getAccuracy());
        trajectory.setAltitude(request.getAltitude());
        trajectory.setSpeed(request.getSpeed());
        trajectory.setHeading(request.getHeading());
        trajectory.setReportTime(LocalDateTime.now());

        trajectory = trajectoryRepository.save(trajectory);
        log.debug("Location reported by manager: {}", request.getManagerId());

        Map<String, Object> result = new HashMap<>();
        result.put("id", trajectory.getId());
        result.put("reportTime", trajectory.getReportTime());
        return ApiResponse.success("位置上报成功", result);
    }

    public ApiResponse<List<Map<String, Object>>> getTeamTrajectory(String teamId, String startDate, String endDate) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在: " + teamId));

        List<TeamMember> members = teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);
        List<String> managerIds = members.stream()
                .map(m -> m.getUserId().toString())
                .toList();

        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : start.plusDays(1);

        List<Trajectory> trajectories = trajectoryRepository.findByManagerIdsAndReportTimeBetween(managerIds, start, end);

        Map<String, List<Map<String, Object>>> grouped = trajectories.stream()
                .collect(Collectors.groupingBy(Trajectory::getManagerId,
                        Collectors.mapping(this::toTrajectoryMap, Collectors.toList())));

        return ApiResponse.success(grouped.entrySet().stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("managerId", e.getKey());
            map.put("points", e.getValue());
            return map;
        }).toList());
    }

    public ApiResponse<List<Map<String, Object>>> getMemberTrajectory(String managerId, String startDate, String endDate) {
        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : start.plusDays(1);

        List<Trajectory> trajectories = trajectoryRepository.findByManagerIdAndReportTimeBetween(managerId, start, end);
        return ApiResponse.success(trajectories.stream().map(this::toTrajectoryMap).toList());
    }

    public ApiResponse<List<Map<String, Object>>> getRealtimePositions(String teamId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在: " + teamId));

        List<TeamMember> members = teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);

        List<Map<String, Object>> positions = new ArrayList<>();
        for (TeamMember member : members) {
            String managerId = member.getUserId().toString();
            List<Trajectory> latest = trajectoryRepository.findLatestByManagerId(managerId);
            if (!latest.isEmpty()) {
                Map<String, Object> pos = toTrajectoryMap(latest.get(0));
                pos.put("managerId", managerId);
                positions.add(pos);
            }
        }
        return ApiResponse.success(positions);
    }

    public ApiResponse<List<Map<String, Object>>> getAnomalies() {
        List<Trajectory> anomalies = trajectoryRepository.findByIsAnomalyTrue();
        return ApiResponse.success(anomalies.stream().map(t -> {
            Map<String, Object> map = toTrajectoryMap(t);
            map.put("anomalyType", t.getAnomalyType());
            map.put("anomalyLevel", t.getAnomalyLevel());
            return map;
        }).toList());
    }

    public ApiResponse<Map<String, Object>> getTeamMembers(String teamId) {
        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在: " + teamId));

        List<TeamMember> members = teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);

        LocalDateTime onlineThreshold = LocalDateTime.now().minusMinutes(ONLINE_THRESHOLD_MINUTES);

        List<Map<String, Object>> memberList = new ArrayList<>();
        int onlineCount = 0;
        int colorIndex = 0;

        for (TeamMember member : members) {
            Long userId = member.getUserId();
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) continue;

            User user = userOpt.get();
            String managerId = userId.toString();

            List<Trajectory> latest = trajectoryRepository.findLatestByManagerId(managerId);
            boolean isOnline = false;
            if (!latest.isEmpty()) {
                Trajectory lastTrajectory = latest.get(0);
                isOnline = lastTrajectory.getReportTime().isAfter(onlineThreshold);
            }
            if (isOnline) onlineCount++;

            String color = MEMBER_COLORS.get(colorIndex % MEMBER_COLORS.size());
            colorIndex++;

            Map<String, Object> memberMap = new HashMap<>();
            memberMap.put("id", managerId);
            memberMap.put("name", user.getUserName());
            memberMap.put("role", user.getUserType() != null ? "客户经理" : "成员");
            memberMap.put("status", isOnline ? "online" : "offline");
            memberMap.put("color", color);
            memberMap.put("avatar", user.getAvatar());
            memberList.add(memberMap);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("teamId", teamId);
        result.put("teamName", team.getTeamName());
        result.put("onlineCount", onlineCount);
        result.put("totalCount", members.size());
        result.put("members", memberList);
        return ApiResponse.success(result);
    }

    public ApiResponse<Map<String, Object>> getTrajectoryStats(String teamId, String managerId, String startDate, String endDate) {
        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : start.plusDays(1);

        SysTeam team = teamRepository.findByTeamId(teamId)
                .orElseThrow(() -> new RuntimeException("团队不存在: " + teamId));

        List<TeamMember> members = teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);

        List<String> targetManagerIds;
        if (managerId != null && !managerId.isEmpty()) {
            targetManagerIds = List.of(managerId);
        } else {
            targetManagerIds = members.stream().map(m -> m.getUserId().toString()).toList();
        }

        List<Trajectory> trajectories = trajectoryRepository.findByManagerIdsAndReportTimeBetween(targetManagerIds, start, end);

        long totalVisitCount = 0;
        double totalDistance = 0.0;
        long totalStayMinutes = 0;

        Map<String, List<Trajectory>> groupedByManager = trajectories.stream()
                .collect(Collectors.groupingBy(Trajectory::getManagerId));

        for (Map.Entry<String, List<Trajectory>> entry : groupedByManager.entrySet()) {
            String mid = entry.getKey();
            List<Trajectory> points = entry.getValue();

            long visitCount = visitRepository.findByManagerId(mid, Pageable.unpaged()).stream()
                    .filter(v -> v.getVisitDate() != null
                            && !v.getVisitDate().isBefore(start.toLocalDate())
                            && !v.getVisitDate().isAfter(end.toLocalDate()))
                    .count();
            totalVisitCount += visitCount;

            List<Trajectory> sorted = points.stream()
                    .sorted(Comparator.comparing(Trajectory::getReportTime))
                    .toList();

            for (int i = 1; i < sorted.size(); i++) {
                Trajectory prev = sorted.get(i - 1);
                Trajectory curr = sorted.get(i);
                double dist = calculateDistance(
                        prev.getLatitude().doubleValue(), prev.getLongitude().doubleValue(),
                        curr.getLatitude().doubleValue(), curr.getLongitude().doubleValue());
                if (dist > 0.05) {
                    totalDistance += dist;
                } else {
                    long minutes = ChronoUnit.MINUTES.between(prev.getReportTime(), curr.getReportTime());
                    if (minutes <= 60) {
                        totalStayMinutes += minutes;
                    }
                }
            }
        }

        long stayHours = totalStayMinutes / 60;
        long stayMins = totalStayMinutes % 60;

        Map<String, Object> stats = new HashMap<>();
        stats.put("customerCount", totalVisitCount);
        stats.put("distance", String.format("%.0f km", totalDistance));
        stats.put("stayTime", String.format("%dh %dm", stayHours, stayMins));
        stats.put("distanceValue", Math.round(totalDistance));
        stats.put("stayHours", stayHours);
        stats.put("stayMinutes", stayMins);
        return ApiResponse.success(stats);
    }

    public ApiResponse<List<Map<String, Object>>> getAnomalyAlerts(String teamId) {
        List<Trajectory> anomalies = trajectoryRepository.findByIsAnomalyTrue();

        if (teamId != null) {
            SysTeam team = teamRepository.findByTeamId(teamId)
                    .orElseThrow(() -> new RuntimeException("团队不存在: " + teamId));
            List<TeamMember> members = teamMemberRepository.findByTeamIdAndStatus(team.getId(), TeamMember.TeamMemberStatus.active);
            Set<String> memberIds = members.stream().map(m -> m.getUserId().toString()).collect(Collectors.toSet());
            anomalies = anomalies.stream().filter(a -> memberIds.contains(a.getManagerId())).toList();
        }

        List<Map<String, Object>> alerts = new ArrayList<>();
        for (Trajectory t : anomalies) {
            String managerName = "未知";
            Optional<User> userOpt = userRepository.findById(Long.parseLong(t.getManagerId()));
            if (userOpt.isPresent()) {
                managerName = userOpt.get().getUserName();
            }

            String type = t.getAnomalyType() != null ? t.getAnomalyType() : "warning";
            String title;
            switch (type) {
                case "deviation": title = managerName + "偏离预定路线"; break;
                case "timeout": title = managerName + "停留时间过长"; break;
                case "restricted": title = managerName + "进入限制区域"; break;
                default: title = managerName + "轨迹异常"; break;
            }

            Map<String, Object> alert = new HashMap<>();
            alert.put("id", t.getId());
            alert.put("type", type);
            alert.put("title", title);
            alert.put("time", formatTimeAgo(t.getReportTime()));
            alert.put("managerId", t.getManagerId());
            alert.put("managerName", managerName);
            alert.put("anomalyLevel", t.getAnomalyLevel() != null ? t.getAnomalyLevel().name() : "low");
            alerts.add(alert);
        }

        alerts.sort((a, b) -> {
            int priorityA = getAlertPriority((String) a.get("anomalyLevel"));
            int priorityB = getAlertPriority((String) b.get("anomalyLevel"));
            return priorityB - priorityA;
        });

        return ApiResponse.success(alerts);
    }

    private int getAlertPriority(String level) {
        if ("high".equals(level)) return 3;
        if ("medium".equals(level)) return 2;
        return 1;
    }

    private String formatTimeAgo(LocalDateTime time) {
        if (time == null) return "";
        long minutes = ChronoUnit.MINUTES.between(time, LocalDateTime.now());
        if (minutes < 1) return "刚刚";
        if (minutes < 60) return minutes + "分钟前";
        long hours = minutes / 60;
        if (hours < 24) return hours + "小时前";
        long days = hours / 24;
        return days + "天前";
    }

    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    private Map<String, Object> toTrajectoryMap(Trajectory t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("managerId", t.getManagerId());
        map.put("longitude", t.getLongitude());
        map.put("latitude", t.getLatitude());
        map.put("accuracy", t.getAccuracy());
        map.put("reportTime", t.getReportTime());
        map.put("isAnomaly", t.getIsAnomaly());
        return map;
    }
}
