package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.complaint.listItem.DepartmentComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentAdminDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentPerformanceReportDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.NameCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadDto;
import com.projects.complaintManagementSystem.entity.*;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.*;
import com.projects.complaintManagementSystem.service.DepartmentAdminDashboardService;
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
public class DepartmentAdminDashboardServiceImpl implements DepartmentAdminDashboardService {

        private final ComplaintRepository complaintRepository;
        private final ComplaintAssignmentRepository complaintAssignmentRepository;
        private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
        private final FeedbackRepository feedbackRepository;
        private final UserRepository userRepository;
        private final DepartmentRepository departmentRepository;
        private final UserService userService;

        @Override
        @Transactional(readOnly = true)
        public DepartmentAdminDashboardSummaryResponse getSummary() {
                User currentUser = userService.getCurrentUser();
                Long departmentId = requireDepartmentId(currentUser);

                List<Complaint> complaints = complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(departmentId);
                List<ComplaintAssignment> assignments = complaintAssignmentRepository
                                .findByComplaint_Department_IdOrderByAssignedAtDesc(departmentId);
                List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository
                                .findByComplaint_Department_IdOrderByCreatedAtAsc(departmentId);
                List<Feedback> feedbacks = feedbackRepository.findByComplaint_Department_Id(departmentId);

                long totalComplaints = complaints.size();
                long pending = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.PENDING).count();
                long inProgress = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.IN_PROGRESS)
                                .count();
                long resolved = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
                long rejected = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.REJECTED).count();

                long totalOfficers = userRepository.countByRoleAndDepartment_Id(RoleType.OFFICER, departmentId);
                long activeOfficers = userRepository.countByRoleAndDepartment_IdAndAccountStatusType(
                                RoleType.OFFICER, departmentId, AccountStatusType.ACTIVE);

                Set<Long> assignedComplaintIds = assignments.stream()
                                .filter(ComplaintAssignment::isActive)
                                .map(a -> a.getComplaint() != null ? a.getComplaint().getId() : null)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toSet());

                long assignedComplaints = assignedComplaintIds.size();
                long unassignedComplaints = Math.max(0, totalComplaints - assignedComplaints);

                LocalDateTime now = LocalDateTime.now();

                long overdueAssignments = assignments.stream()
                                .filter(ComplaintAssignment::isActive)
                                .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(now))
                                .count();

                long dueTodayAssignments = assignments.stream()
                                .filter(ComplaintAssignment::isActive)
                                .filter(a -> a.getDueAt() != null
                                                && a.getDueAt().toLocalDate().equals(now.toLocalDate()))
                                .count();

                Double averageResolutionHours = calculateAverageResolutionHours(complaints, histories);
                Double averageFeedbackRating = calculateAverageFeedbackRating(feedbacks);

                List<NameCountDto> complaintsByStatus = groupByStatus(complaints);
                List<NameCountDto> complaintsByPriority = groupByPriority(complaints);
                List<NameCountDto> complaintsByCategory = groupByCategory(complaints);

                List<OfficerWorkloadDto> topOfficers = buildTopOfficers(assignments, 5);
                List<DepartmentComplaintListItemDto> recentComplaints = complaints.stream()
                                .limit(5)
                                .map(this::toCard)
                                .toList();

                List<MonthlyCountDto> monthlyTrend = buildMonthlyTrend(complaints, 6);

                LocalDateTime lastComplaintAt = complaints.stream()
                                .map(Complaint::getCreatedAt)
                                .filter(Objects::nonNull)
                                .findFirst()
                                .orElse(null);

                return DepartmentAdminDashboardSummaryResponse.builder()
                                .totalComplaints(totalComplaints)
                                .pendingComplaints(pending)
                                .inProgressComplaints(inProgress)
                                .resolvedComplaints(resolved)
                                .rejectedComplaints(rejected)
                                .totalOfficers(totalOfficers)
                                .activeOfficers(activeOfficers)
                                .assignedComplaints(assignedComplaints)
                                .unassignedComplaints(unassignedComplaints)
                                .overdueAssignments(overdueAssignments)
                                .dueTodayAssignments(dueTodayAssignments)
                                .averageResolutionHours(averageResolutionHours)
                                .averageFeedbackRating(averageFeedbackRating)
                                .feedbackCount((long) feedbacks.size())
                                .lastComplaintAt(lastComplaintAt)
                                .complaintsByStatus(complaintsByStatus)
                                .complaintsByPriority(complaintsByPriority)
                                .complaintsByCategory(complaintsByCategory)
                                .topOfficers(topOfficers)
                                .recentComplaints(recentComplaints)
                                .monthlyTrend(monthlyTrend)
                                .build();
        }

        @Override
        @Transactional(readOnly = true)
        public DepartmentPerformanceReportDto getPerformanceReport(
                        Long requestedDepartmentId,
                        LocalDateTime from,
                        LocalDateTime to) {
                if (from != null && to != null && from.isAfter(to)) {
                        throw new BadRequestException("'from' date-time must not be after 'to'");
                }

                User currentUser = userService.getCurrentUser();
                Long targetDepartmentId;
                String departmentName = null;

                if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
                        if (currentUser.getDepartment() == null || currentUser.getDepartment().getId() == null) {
                                throw new AccessDeniedException("Current admin is not associated with any department");
                        }
                        targetDepartmentId = currentUser.getDepartment().getId();
                        if (requestedDepartmentId != null && !requestedDepartmentId.equals(targetDepartmentId)) {
                                throw new AccessDeniedException("Department admin can only access reports for their own department");
                        }
                        departmentName = currentUser.getDepartment().getName();
                } else if (currentUser.getRole() == RoleType.SUPER_ADMIN) {
                        if (requestedDepartmentId == null) {
                                throw new BadRequestException("departmentId is required for super admin performance report");
                        }
                        Department department = departmentRepository.findById(requestedDepartmentId)
                                        .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
                        targetDepartmentId = department.getId();
                        departmentName = department.getName();
                } else {
                        throw new AccessDeniedException("Only department admin or super admin can access department performance reports");
                }

                List<Complaint> complaints = complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(targetDepartmentId)
                                .stream()
                                .filter(c -> withinWindow(c.getCreatedAt(), from, to))
                                .toList();

                List<ComplaintAssignment> assignments = complaintAssignmentRepository
                                .findByComplaint_Department_IdOrderByAssignedAtDesc(targetDepartmentId)
                                .stream()
                                .filter(a -> withinWindow(a.getAssignedAt(), from, to))
                                .toList();

                List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository
                                .findByComplaint_Department_IdOrderByCreatedAtAsc(targetDepartmentId);

                List<Feedback> feedbacks = feedbackRepository.findByComplaint_Department_Id(targetDepartmentId)
                                .stream()
                                .filter(f -> withinWindow(f.getCreatedAt(), from, to))
                                .toList();

                long totalComplaints = complaints.size();
                long pending = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.PENDING).count();
                long underReview = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.UNDER_REVIEW).count();
                long inProgress = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.IN_PROGRESS).count();
                long resolved = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
                long rejected = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.REJECTED).count();

                LocalDateTime now = LocalDateTime.now();
                long overdueAssignments = assignments.stream()
                                .filter(ComplaintAssignment::isActive)
                                .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(now))
                                .count();
                long activeAssignmentsCount = assignments.stream().filter(ComplaintAssignment::isActive).count();

                double resolutionRatePercent = totalComplaints == 0
                                ? 0.0
                                : Math.round((resolved * 10000.0) / totalComplaints) / 100.0;
                double overdueRatePercent = activeAssignmentsCount == 0
                                ? 0.0
                                : Math.round((overdueAssignments * 10000.0) / activeAssignmentsCount) / 100.0;

                long totalOfficers = userRepository.countByRoleAndDepartment_Id(RoleType.OFFICER, targetDepartmentId);
                long activeOfficers = userRepository.countByRoleAndDepartment_IdAndAccountStatusType(
                                RoleType.OFFICER, targetDepartmentId, AccountStatusType.ACTIVE);

                return DepartmentPerformanceReportDto.builder()
                                .departmentId(targetDepartmentId)
                                .departmentName(departmentName)
                                .fromDate(from)
                                .toDate(to)
                                .generatedAt(now)
                                .totalComplaints(totalComplaints)
                                .pendingComplaints(pending)
                                .underReviewComplaints(underReview)
                                .inProgressComplaints(inProgress)
                                .resolvedComplaints(resolved)
                                .rejectedComplaints(rejected)
                                .resolutionRatePercent(resolutionRatePercent)
                                .overdueAssignments(overdueAssignments)
                                .overdueRatePercent(overdueRatePercent)
                                .averageResolutionHours(calculateAverageResolutionHours(complaints, histories))
                                .averageFeedbackRating(calculateAverageFeedbackRating(feedbacks))
                                .feedbackCount(feedbacks.size())
                                .totalOfficers(totalOfficers)
                                .activeOfficers(activeOfficers)
                                .officerWorkloads(buildTopOfficers(assignments, Integer.MAX_VALUE))
                                .complaintsByCategory(groupByCategory(complaints))
                                .complaintsByPriority(groupByPriority(complaints))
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
        public List<DepartmentComplaintListItemDto> getRecentComplaints() {
                User currentUser = userService.getCurrentUser();
                Long departmentId = requireDepartmentId(currentUser);

                return complaintRepository.findTop5ByDepartment_IdOrderByCreatedAtDesc(departmentId)
                                .stream()
                                .map(this::toCard)
                                .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public List<MonthlyCountDto> getTrend(int months) {
                User currentUser = userService.getCurrentUser();
                Long departmentId = requireDepartmentId(currentUser);

                List<Complaint> complaints = complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(departmentId);
                return buildMonthlyTrend(complaints, months);
        }

        private Long requireDepartmentId(User currentUser) {
                if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN) {
                        throw new AccessDeniedException("Only department admin can access this dashboard");
                }

                if (currentUser.getDepartment() == null || currentUser.getDepartment().getId() == null) {
                        throw new RuntimeException("Department not found for current user");
                }

                return currentUser.getDepartment().getId();
        }

        private DepartmentComplaintListItemDto toCard(Complaint complaint) {
                ComplaintAssignment activeAssignment = complaintAssignmentRepository
                                .findFirstByComplaint_IdAndActiveTrueOrderByAssignedAtDesc(complaint.getId())
                                .orElse(null);

                return DepartmentComplaintListItemDto.builder()
                                .complaintId(complaint.getComplaintId())
                                .title(complaint.getTitle())
                                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                                .citizenName(complaint.getUser() != null
                                                ? complaint.getUser().getFirstName() + " "
                                                                + complaint.getUser().getLastName()
                                                : null)
                                .officerName(activeAssignment != null && activeAssignment.getOfficer() != null
                                                ? activeAssignment.getOfficer().getFirstName() + " "
                                                                + activeAssignment.getOfficer().getLastName()
                                                : "Unassigned")
                                .assignmentStatus(activeAssignment != null
                                                && activeAssignment.getAssignmentStatus() != null
                                                                ? activeAssignment.getAssignmentStatus().name()
                                                                : "UNASSIGNED")
                                .createdAt(complaint.getCreatedAt())
                                .updatedAt(complaint.getUpdatedAt())
                                .build();
        }

        private List<NameCountDto> groupByStatus(List<Complaint> complaints) {
                Map<String, Long> map = complaints.stream()
                                .collect(Collectors.groupingBy(
                                                c -> c.getStatus() != null ? c.getStatus().name() : "UNKNOWN",
                                                Collectors.counting()));

                return map.entrySet().stream()
                                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                                .toList();
        }

        private List<NameCountDto> groupByPriority(List<Complaint> complaints) {
                Map<String, Long> map = complaints.stream()
                                .collect(Collectors.groupingBy(
                                                c -> c.getPriority() != null ? c.getPriority().name() : "UNKNOWN",
                                                Collectors.counting()));

                return map.entrySet().stream()
                                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                                .toList();
        }

        private List<NameCountDto> groupByCategory(List<Complaint> complaints) {
                Map<String, Long> map = complaints.stream()
                                .collect(Collectors.groupingBy(
                                                c -> c.getCategory() != null ? c.getCategory().name() : "UNKNOWN",
                                                Collectors.counting()));

                return map.entrySet().stream()
                                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                                .toList();
        }

        private Double calculateAverageFeedbackRating(List<Feedback> feedbacks) {
                if (feedbacks == null || feedbacks.isEmpty())
                        return 0.0;

                return feedbacks.stream()
                                .mapToInt(Feedback::getRating)
                                .average()
                                .orElse(0.0);
        }

        private Double calculateAverageResolutionHours(List<Complaint> complaints,
                        List<ComplaintStatusHistory> histories) {
                if (complaints.isEmpty())
                        return 0.0;

                Map<Long, List<ComplaintStatusHistory>> grouped = histories.stream()
                                .collect(Collectors.groupingBy(h -> h.getComplaint().getId()));

                List<Double> hours = new ArrayList<>();

                for (Complaint complaint : complaints) {
                        if (complaint.getStatus() != ComplaintStatusType.RESOLVED)
                                continue;

                        List<ComplaintStatusHistory> complaintHistories = grouped.getOrDefault(complaint.getId(),
                                        List.of());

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

                if (hours.isEmpty())
                        return 0.0;
                return hours.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        }

        private List<OfficerWorkloadDto> buildTopOfficers(List<ComplaintAssignment> assignments, int limit) {
                Map<Long, List<ComplaintAssignment>> grouped = assignments.stream()
                                .filter(a -> a.getOfficer() != null)
                                .collect(Collectors.groupingBy(a -> a.getOfficer().getId()));

                return grouped.entrySet().stream()
                                .map(entry -> {
                                        List<ComplaintAssignment> officerAssignments = entry.getValue();

                                        long active = officerAssignments.stream().filter(ComplaintAssignment::isActive)
                                                        .count();
                                        long completed = officerAssignments.stream()
                                                        .filter(a -> a.getAssignmentStatus() != null
                                                                        && a.getAssignmentStatus().name()
                                                                                        .equals("COMPLETED"))
                                                        .count();
                                        long overdue = officerAssignments.stream()
                                                        .filter(ComplaintAssignment::isActive)
                                                        .filter(a -> a.getDueAt() != null
                                                                        && a.getDueAt().isBefore(LocalDateTime.now()))
                                                        .count();

                                        ComplaintAssignment first = officerAssignments.isEmpty() ? null
                                                        : officerAssignments.get(0);

                                        String officerName = first != null && first.getOfficer() != null
                                                        ? first.getOfficer().getFirstName() + " "
                                                                        + first.getOfficer().getLastName()
                                                        : null;

                                        return OfficerWorkloadDto.builder()
                                                        .officerId(entry.getKey())
                                                        .officerName(officerName)
                                                        .activeAssignments(active)
                                                        .completedAssignments(completed)
                                                        .overdueAssignments(overdue)
                                                        .build();
                                })
                                .sorted((a, b) -> Long.compare(b.getActiveAssignments(), a.getActiveAssignments()))
                                .limit(limit)
                                .toList();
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