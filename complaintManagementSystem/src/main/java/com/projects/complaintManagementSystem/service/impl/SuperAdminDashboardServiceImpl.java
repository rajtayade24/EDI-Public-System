package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.complaint.listItem.OfficerComplaintItemListDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.*;
import com.projects.complaintManagementSystem.entity.*;
import com.projects.complaintManagementSystem.enums.*;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.repository.*;
import com.projects.complaintManagementSystem.service.SuperAdminDashboardService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SuperAdminDashboardServiceImpl implements SuperAdminDashboardService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final FeedbackRepository feedbackRepository;
    private final EscalationRepository escalationRepository;
    private final AIAnalysisRepository aiAnalysisRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public SuperAdminDashboardSummaryResponse getSummary() {
        User currentUser = userService.getCurrentUser();

        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can access this dashboard");
        }

        List<User> users = userRepository.findAll();
        List<Department> departments = departmentRepository.findAll();
        List<Complaint> complaints = complaintRepository.findAllByOrderByCreatedAtDesc();
        List<ComplaintAssignment> assignments = complaintAssignmentRepository.findAllByOrderByAssignedAtDesc();
        List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository.findAll();
        List<Feedback> feedbacks = feedbackRepository.findAll();
        List<Escalation> escalations = escalationRepository.findAll();
        List<AIAnalysis> analyses = aiAnalysisRepository.findAll();

        long totalUsers = users.size();
        long totalCitizens = userRepository.countByRole(RoleType.CITIZEN);
        long totalOfficers = userRepository.countByRole(RoleType.OFFICER);
        long totalDepartmentAdmins = userRepository.countByRole(RoleType.DEPARTMENT_ADMIN);
        long totalSuperAdmins = userRepository.countByRole(RoleType.SUPER_ADMIN);

        long totalDepartments = departments.size();

        long totalComplaints = complaints.size();
        long pending = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.PENDING).count();
        long inProgress = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.IN_PROGRESS).count();
        long resolved = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
        long rejected = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.REJECTED).count();

        long activeAssignments = complaintAssignmentRepository.countByActiveTrue();
        long overdueAssignments = complaintAssignmentRepository.countByActiveTrueAndDueAtBefore(LocalDateTime.now());
        long dueTodayAssignments = complaintAssignmentRepository.countByActiveTrueAndDueAtBetween(
                LocalDateTime.now().toLocalDate().atStartOfDay(),
                LocalDateTime.now().toLocalDate().plusDays(1).atStartOfDay()
        );

        Set<Long> assignedComplaintIds = assignments.stream()
                .filter(ComplaintAssignment::isActive)
                .map(a -> a.getComplaint() != null ? a.getComplaint().getId() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        long assignedComplaints = assignedComplaintIds.size();
        long unassignedComplaints = Math.max(0, totalComplaints - assignedComplaints);

        long totalEscalations = escalations.size();
        long totalFeedbacks = feedbacks.size();

        long aiAnalysedComplaints = analyses.size();
        long aiFlaggedComplaints = analyses.stream()
                .filter(a -> a.getFraudLevel() != null)
                .filter(a -> {
                    String lvl = a.getFraudLevel().toUpperCase(Locale.ROOT);
                    return !"SAFE".equals(lvl);
                })
                .count();

        Double averageFeedbackRating = feedbacks.isEmpty()
                ? 0.0
                : feedbacks.stream().mapToInt(Feedback::getRating).average().orElse(0.0);

        Double averageAiConfidence = analyses.isEmpty()
                ? 0.0
                : analyses.stream().mapToDouble(AIAnalysis::getConfidenceScore).average().orElse(0.0);

        Double averageResolutionHours = calculateAverageResolutionHours(complaints, histories);

        LocalDateTime lastComplaintAt = complaints.isEmpty() ? null : complaints.get(0).getCreatedAt();

        List<NameCountDto> complaintsByStatus = groupByComplaintStatus(complaints);
        List<NameCountDto> complaintsByPriority = groupByComplaintPriority(complaints);
        List<NameCountDto> complaintsByCategory = groupByComplaintCategory(complaints);
        List<NameCountDto> complaintsByDepartment = groupByComplaintDepartment(complaints);
        List<NameCountDto> usersByRole = groupByUserRole(users);
        List<NameCountDto> usersByStatus = groupByUserStatus(users);

        List<TopDepartmentDto> topDepartments = buildTopDepartments(complaints, 5);
        List<TopOfficerDto> topOfficers = buildTopOfficers(assignments, 5);
        List<OfficerComplaintItemListDto> recentComplaints = complaints.stream()
                .limit(5)
                .map(this::toCard)
                .toList();
        List<MonthlyCountDto> monthlyTrend = buildMonthlyTrend(complaints, 6);

        return SuperAdminDashboardSummaryResponse.builder()
                .totalUsers(totalUsers)
                .totalCitizens(totalCitizens)
                .totalOfficers(totalOfficers)
                .totalDepartmentAdmins(totalDepartmentAdmins)
                .totalSuperAdmins(totalSuperAdmins)
                .totalDepartments(totalDepartments)
                .totalComplaints(totalComplaints)
                .pendingComplaints(pending)
                .inProgressComplaints(inProgress)
                .resolvedComplaints(resolved)
                .rejectedComplaints(rejected)
                .assignedComplaints(assignedComplaints)
                .unassignedComplaints(unassignedComplaints)
                .overdueAssignments(overdueAssignments)
                .dueTodayAssignments(dueTodayAssignments)
                .totalEscalations(totalEscalations)
                .totalFeedbacks(totalFeedbacks)
                .aiAnalysedComplaints(aiAnalysedComplaints)
                .aiFlaggedComplaints(aiFlaggedComplaints)
                .averageResolutionHours(averageResolutionHours)
                .averageFeedbackRating(averageFeedbackRating)
                .averageAiConfidence(averageAiConfidence)
                .lastComplaintAt(lastComplaintAt)
                .complaintsByStatus(complaintsByStatus)
                .complaintsByPriority(complaintsByPriority)
                .complaintsByCategory(complaintsByCategory)
                .complaintsByDepartment(complaintsByDepartment)
                .usersByRole(usersByRole)
                .usersByStatus(usersByStatus)
                .topDepartments(topDepartments)
                .topOfficers(topOfficers)
                .recentComplaints(recentComplaints)
                .monthlyTrend(monthlyTrend)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CrossDepartmentAnalyticsResponseDto getCrossDepartmentAnalytics(LocalDateTime from, LocalDateTime to) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can access cross-department analytics");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'from' date-time must not be after 'to'");
        }

        List<Department> allDepartments = departmentRepository.findAll();
        List<Complaint> complaints = complaintRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(c -> withinWindow(c.getCreatedAt(), from, to))
                .toList();
        List<ComplaintAssignment> assignments = complaintAssignmentRepository.findAllByOrderByAssignedAtDesc();
        List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository.findAll();
        List<Feedback> feedbacks = feedbackRepository.findAll()
                .stream()
                .filter(f -> withinWindow(f.getCreatedAt(), from, to))
                .toList();
        List<Escalation> escalations = escalationRepository.findAll()
                .stream()
                .filter(e -> withinWindow(e.getCreatedAt(), from, to))
                .toList();

        LocalDateTime now = LocalDateTime.now();

        Map<Long, List<Complaint>> complaintsByDept = complaints.stream()
                .filter(c -> c.getDepartment() != null && c.getDepartment().getId() != null)
                .collect(Collectors.groupingBy(c -> c.getDepartment().getId()));

        Map<Long, List<ComplaintAssignment>> assignmentsByDept = assignments.stream()
                .filter(a -> a.getComplaint() != null
                        && a.getComplaint().getDepartment() != null
                        && a.getComplaint().getDepartment().getId() != null)
                .collect(Collectors.groupingBy(a -> a.getComplaint().getDepartment().getId()));

        Map<Long, List<Feedback>> feedbacksByDept = feedbacks.stream()
                .filter(f -> f.getComplaint() != null
                        && f.getComplaint().getDepartment() != null
                        && f.getComplaint().getDepartment().getId() != null)
                .collect(Collectors.groupingBy(f -> f.getComplaint().getDepartment().getId()));

        Map<Long, Long> escalationsByDept = escalations.stream()
                .filter(e -> e.getComplaint() != null
                        && e.getComplaint().getDepartment() != null
                        && e.getComplaint().getDepartment().getId() != null)
                .collect(Collectors.groupingBy(e -> e.getComplaint().getDepartment().getId(), Collectors.counting()));

        List<CrossDepartmentAnalyticsResponseDto.DepartmentAnalyticsItemDto> departmentItems = new ArrayList<>();
        for (Department dept : allDepartments) {
            Long deptId = dept.getId();
            List<Complaint> deptComplaints = complaintsByDept.getOrDefault(deptId, List.of());
            List<ComplaintAssignment> deptAssignments = assignmentsByDept.getOrDefault(deptId, List.of());
            List<Feedback> deptFeedbacks = feedbacksByDept.getOrDefault(deptId, List.of());

            long total = deptComplaints.size();
            long pending = deptComplaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.PENDING).count();
            long underReview = deptComplaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.UNDER_REVIEW).count();
            long inProgress = deptComplaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.IN_PROGRESS).count();
            long resolved = deptComplaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
            long rejected = deptComplaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.REJECTED).count();
            double resRate = total == 0 ? 0.0 : Math.round((resolved * 10000.0) / total) / 100.0;

            long overdue = deptAssignments.stream()
                    .filter(ComplaintAssignment::isActive)
                    .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(now))
                    .count();
            long activeOfficers = userRepository.countByRoleAndDepartment_IdAndAccountStatusType(
                    RoleType.OFFICER, deptId, AccountStatusType.ACTIVE
            );
            Double avgRating = deptFeedbacks.isEmpty()
                    ? 0.0
                    : deptFeedbacks.stream().mapToInt(Feedback::getRating).average().orElse(0.0);

            departmentItems.add(CrossDepartmentAnalyticsResponseDto.DepartmentAnalyticsItemDto.builder()
                    .departmentId(deptId)
                    .departmentName(dept.getName())
                    .totalComplaints(total)
                    .pendingComplaints(pending)
                    .underReviewComplaints(underReview)
                    .inProgressComplaints(inProgress)
                    .resolvedComplaints(resolved)
                    .rejectedComplaints(rejected)
                    .resolutionRatePercent(resRate)
                    .activeOfficers(activeOfficers)
                    .totalEscalations(escalationsByDept.getOrDefault(deptId, 0L))
                    .overdueAssignments(overdue)
                    .averageResolutionHours(calculateAverageResolutionHours(deptComplaints, histories))
                    .averageFeedbackRating(avgRating)
                    .feedbackCount(deptFeedbacks.size())
                    .build());
        }

        departmentItems.sort(Comparator.comparingLong(
                CrossDepartmentAnalyticsResponseDto.DepartmentAnalyticsItemDto::getTotalComplaints
        ).reversed());

        long totalComplaints = complaints.size();
        long totalResolved = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
        double overallRate = totalComplaints == 0 ? 0.0 : Math.round((totalResolved * 10000.0) / totalComplaints) / 100.0;

        return CrossDepartmentAnalyticsResponseDto.builder()
                .fromDate(from)
                .toDate(to)
                .generatedAt(now)
                .totalDepartments(allDepartments.size())
                .totalComplaints(totalComplaints)
                .totalResolved(totalResolved)
                .totalEscalations(escalations.size())
                .overallResolutionRatePercent(overallRate)
                .overallAverageResolutionHours(calculateAverageResolutionHours(complaints, histories))
                .departments(departmentItems)
                .build();
    }

    private boolean withinWindow(LocalDateTime value, LocalDateTime from, LocalDateTime to) {
        if (from == null && to == null) {
            return true;
        }
        if (value == null) {
            return false;
        }
        if (from != null && value.isBefore(from)) {
            return false;
        }
        return to == null || !value.isAfter(to);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficerComplaintItemListDto> getRecentComplaints() {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can access this endpoint");
        }

        return complaintRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toCard)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyCountDto> getTrend(int months) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can access this endpoint");
        }

        List<Complaint> complaints = complaintRepository.findAllByOrderByCreatedAtDesc();
        return buildMonthlyTrend(complaints, months);
    }

    private OfficerComplaintItemListDto toCard(Complaint complaint) {
        ComplaintAssignment activeAssignment = complaintAssignmentRepository.findAllByOrderByAssignedAtDesc()
                .stream()
                .filter(a -> a.getComplaint() != null && a.getComplaint().getId().equals(complaint.getId()))
                .findFirst()
                .orElse(null);

        return OfficerComplaintItemListDto.builder()
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                .citizenName(complaint.getUser() != null
                        ? complaint.getUser().getFirstName() + " " + complaint.getUser().getLastName()
                        : null)
                .officerName(activeAssignment != null && activeAssignment.getOfficer() != null
                        ? activeAssignment.getOfficer().getFirstName() + " " + activeAssignment.getOfficer().getLastName()
                        : "Unassigned")
                .assignmentStatus(activeAssignment != null && activeAssignment.getAssignmentStatus() != null
                        ? activeAssignment.getAssignmentStatus().name()
                        : "UNASSIGNED")
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();
    }

    private List<NameCountDto> groupByComplaintStatus(List<Complaint> complaints) {
        Map<String, Long> map = complaints.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getStatus() != null ? c.getStatus().name() : "UNKNOWN",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByComplaintPriority(List<Complaint> complaints) {
        Map<String, Long> map = complaints.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getPriority() != null ? c.getPriority().name() : "UNKNOWN",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByComplaintCategory(List<Complaint> complaints) {
        Map<String, Long> map = complaints.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getCategory() != null ? c.getCategory().name() : "UNKNOWN",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByComplaintDepartment(List<Complaint> complaints) {
        Map<String, Long> map = complaints.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getDepartment() != null ? c.getDepartment().getName() : "Unassigned",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByUserRole(List<User> users) {
        Map<String, Long> map = users.stream()
                .collect(Collectors.groupingBy(
                        u -> u.getRole() != null ? u.getRole().name() : "UNKNOWN",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByUserStatus(List<User> users) {
        Map<String, Long> map = users.stream()
                .collect(Collectors.groupingBy(
                        u -> u.getAccountStatusType() != null ? u.getAccountStatusType().name() : "UNKNOWN",
                        Collectors.counting()
                ));
        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<TopDepartmentDto> buildTopDepartments(List<Complaint> complaints, int limit) {
        Map<Long, List<Complaint>> grouped = complaints.stream()
                .filter(c -> c.getDepartment() != null)
                .collect(Collectors.groupingBy(c -> c.getDepartment().getId()));

        return grouped.entrySet().stream()
                .map(entry -> {
                    List<Complaint> deptComplaints = entry.getValue();
                    Complaint first = deptComplaints.get(0);

                    long active = deptComplaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatusType.PENDING
                                    || c.getStatus() == ComplaintStatusType.IN_PROGRESS)
                            .count();
                    long resolved = deptComplaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED)
                            .count();

                    return TopDepartmentDto.builder()
                            .departmentId(entry.getKey())
                            .departmentName(first.getDepartment().getName())
                            .complaintCount((long) deptComplaints.size())
                            .activeComplaints(active)
                            .resolvedComplaints(resolved)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getComplaintCount(), a.getComplaintCount()))
                .limit(limit)
                .toList();
    }

    private List<TopOfficerDto> buildTopOfficers(List<ComplaintAssignment> assignments, int limit) {
        Map<Long, List<ComplaintAssignment>> grouped = assignments.stream()
                .filter(a -> a.getOfficer() != null)
                .collect(Collectors.groupingBy(a -> a.getOfficer().getId()));

        return grouped.entrySet().stream()
                .map(entry -> {
                    List<ComplaintAssignment> officerAssignments = entry.getValue();
                    ComplaintAssignment first = officerAssignments.get(0);

                    long active = officerAssignments.stream().filter(ComplaintAssignment::isActive).count();
                    long completed = officerAssignments.stream()
                            .filter(a -> a.getAssignmentStatus() != null
                                    && a.getAssignmentStatus() == AssignmentStatusType.COMPLETED)
                            .count();
                    long overdue = officerAssignments.stream()
                            .filter(ComplaintAssignment::isActive)
                            .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(LocalDateTime.now()))
                            .count();

                    return TopOfficerDto.builder()
                            .officerId(entry.getKey())
                            .officerName(first.getOfficer().getFirstName() + " " + first.getOfficer().getLastName())
                            .departmentName(first.getOfficer().getDepartment() != null
                                    ? first.getOfficer().getDepartment().getName()
                                    : null)
                            .activeAssignments(active)
                            .completedAssignments(completed)
                            .overdueAssignments(overdue)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getActiveAssignments(), a.getActiveAssignments()))
                .limit(limit)
                .toList();
    }

    private Double calculateAverageResolutionHours(List<Complaint> complaints, List<ComplaintStatusHistory> histories) {
        if (complaints.isEmpty()) return 0.0;

        Map<Long, List<ComplaintStatusHistory>> grouped = histories.stream()
                .collect(Collectors.groupingBy(h -> h.getComplaint().getId()));

        List<Double> hours = new ArrayList<>();

        for (Complaint complaint : complaints) {
            if (complaint.getStatus() != ComplaintStatusType.RESOLVED) continue;

            List<ComplaintStatusHistory> complaintHistories =
                    grouped.getOrDefault(complaint.getId(), List.of());

            LocalDateTime resolvedAt = complaintHistories.stream()
                    .filter(h -> h.getStatus() == ComplaintStatusType.RESOLVED)
                    .map(ComplaintStatusHistory::getCreatedAt)
                    .findFirst()
                    .orElse(null);

            if (resolvedAt != null && complaint.getCreatedAt() != null) {
                double diff = Duration.between(complaint.getCreatedAt(), resolvedAt).toMinutes() / 60.0;
                hours.add(diff);
            }
        }

        if (hours.isEmpty()) return 0.0;
        return hours.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private List<MonthlyCountDto> buildMonthlyTrend(List<Complaint> complaints, int months) {
        YearMonth now = YearMonth.now();
        List<MonthlyCountDto> result = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            YearMonth ym = now.minusMonths(i);

            long count = complaints.stream()
                    .filter(c -> c.getCreatedAt() != null)
                    .filter(c -> YearMonth.from(c.getCreatedAt()).equals(ym))
                    .count();

            result.add(MonthlyCountDto.builder()
                    .month(ym.toString())
                    .count(count)
                    .build());
        }

        return result;
    }
}