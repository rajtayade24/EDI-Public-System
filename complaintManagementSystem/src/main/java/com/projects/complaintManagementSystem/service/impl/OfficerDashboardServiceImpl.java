package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.NameCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerAssignedComplaintDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadSummaryDto;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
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
public class OfficerDashboardServiceImpl implements OfficerDashboardService {

    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public OfficerDashboardSummaryResponse getSummary() {
        var currentUser = userService.getCurrentUser();

        if (currentUser.getRole() == null) {
            throw new AccessDeniedException("Unauthorized");
        }

        Long officerId = currentUser.getId();

        List<ComplaintAssignment> assignments = complaintAssignmentRepository
                .findByOfficer_IdOrderByAssignedAtDesc(officerId);

        long totalAssigned = assignments.size();
        long activeAssignments = assignments.stream().filter(ComplaintAssignment::isActive).count();

        long pending = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.PENDING)
                .count();

        long accepted = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.ACCEPTED)
                .count();

        long rejected = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.REJECTED)
                .count();

        long completed = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.COMPLETED)
                .count();

        LocalDateTime now = LocalDateTime.now();
        long overdue = assignments.stream()
                .filter(ComplaintAssignment::isActive)
                .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(now))
                .count();

        long dueToday = assignments.stream()
                .filter(ComplaintAssignment::isActive)
                .filter(a -> a.getDueAt() != null && a.getDueAt().toLocalDate().equals(now.toLocalDate()))
                .count();

        Double acceptanceRate = totalAssigned == 0 ? 0.0 : (accepted * 100.0 / totalAssigned);
        Double completionRate = totalAssigned == 0 ? 0.0 : (completed * 100.0 / totalAssigned);

        Double averageAcceptanceHours = calculateAverageAcceptanceHours(assignments);
        Double averageResolutionHours = calculateAverageResolutionHours(assignments);

        List<NameCountDto> byStatus = groupByAssignmentStatus(assignments);
        List<NameCountDto> byPriority = groupByComplaintPriority(assignments);
        List<NameCountDto> byCategory = groupByComplaintCategory(assignments);

        List<OfficerAssignedComplaintDto> recentAssignments = assignments.stream()
                .limit(5)
                .map(this::toAssignedCard)
                .toList();

        List<MonthlyCountDto> monthlyTrend = buildMonthlyTrend(assignments, 6);

        List<Feedback> feedbacks = loadFeedbacksForOfficer(assignments);
        Double avgFeedbackRating = calculateAverageFeedbackRating(feedbacks);

        LocalDateTime lastAssignmentAt = assignments.isEmpty()
                ? null
                : assignments.get(0).getAssignedAt();

        return OfficerDashboardSummaryResponse.builder()
                .totalAssigned(totalAssigned)
                .activeAssignments(activeAssignments)
                .pendingAssignments(pending)
                .acceptedAssignments(accepted)
                .rejectedAssignments(rejected)
                .completedAssignments(completed)
                .overdueAssignments(overdue)
                .dueTodayAssignments(dueToday)
                
                .acceptanceRate(acceptanceRate)
                .completionRate(completionRate)
                .averageAcceptanceHours(averageAcceptanceHours)
                .averageResolutionHours(averageResolutionHours)

                .averageFeedbackRating(avgFeedbackRating)
                .feedbackCount((long) feedbacks.size())
                
                .lastAssignmentAt(lastAssignmentAt)

                .assignmentsByStatus(byStatus)
                .complaintsByPriority(byPriority)
                .complaintsByCategory(byCategory)
              
                .recentAssignments(recentAssignments)
                .monthlyTrend(monthlyTrend)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public OfficerWorkloadSummaryDto getWorkloadSummary() {
        var currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.OFFICER) {
            throw new AccessDeniedException("Only officers can access officer workload summary");
        }

        List<ComplaintAssignment> assignments = complaintAssignmentRepository
                .findByOfficer_IdOrderByAssignedAtDesc(currentUser.getId());

        long active = assignments.stream().filter(ComplaintAssignment::isActive).count();
        long pending = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.PENDING)
                .count();
        long accepted = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.ACCEPTED)
                .count();
        long completed = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.COMPLETED)
                .count();
        long rejected = assignments.stream()
                .filter(a -> a.getAssignmentStatus() == AssignmentStatusType.REJECTED)
                .count();

        LocalDateTime now = LocalDateTime.now();
        long overdue = assignments.stream()
                .filter(ComplaintAssignment::isActive)
                .filter(a -> a.getDueAt() != null && a.getDueAt().isBefore(now))
                .count();
        long dueToday = assignments.stream()
                .filter(ComplaintAssignment::isActive)
                .filter(a -> a.getDueAt() != null && a.getDueAt().toLocalDate().equals(now.toLocalDate()))
                .count();

        String first = currentUser.getFirstName() != null ? currentUser.getFirstName().trim() : "";
        String last = currentUser.getLastName() != null ? currentUser.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();

        return OfficerWorkloadSummaryDto.builder()
                .officerId(currentUser.getId())
                .officerName(fullName.isEmpty() ? null : fullName)
                .departmentName(currentUser.getDepartment() != null ? currentUser.getDepartment().getName() : null)
                .totalAssigned(assignments.size())
                .activeAssignments(active)
                .pendingAssignments(pending)
                .acceptedAssignments(accepted)
                .completedAssignments(completed)
                .rejectedAssignments(rejected)
                .overdueAssignments(overdue)
                .dueTodayAssignments(dueToday)
                .averageResolutionHours(calculateAverageResolutionHours(assignments))
                .lastAssignmentAt(assignments.isEmpty() ? null : assignments.get(0).getAssignedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfficerAssignedComplaintDto> getRecentAssignments() {
        Long officerId = userService.getCurrentUser().getId();
        return complaintAssignmentRepository.findTop5ByOfficer_IdOrderByAssignedAtDesc(officerId)
                .stream()
                .map(this::toAssignedCard)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyCountDto> getTrend(int months) {
        Long officerId = userService.getCurrentUser().getId();
        List<ComplaintAssignment> assignments = complaintAssignmentRepository
                .findByOfficer_IdOrderByAssignedAtDesc(officerId);
        return buildMonthlyTrend(assignments, PageableSupport.clampMonths(months));
    }

    private OfficerAssignedComplaintDto toAssignedCard(ComplaintAssignment assignment) {
        var complaint = assignment.getComplaint();

        return OfficerAssignedComplaintDto.builder()
                .complaintId(complaint != null ? complaint.getComplaintId() : null)
                .title(complaint != null ? complaint.getTitle() : null)
                .status(complaint != null && complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .priority(complaint != null && complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .category(complaint != null && complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .department(complaint != null && complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                .assignmentStatus(assignment.getAssignmentStatus() != null ? assignment.getAssignmentStatus().name() : null)
                .assignmentType(assignment.getAssignmentType() != null ? assignment.getAssignmentType().name() : null)
                .matchScore(assignment.getMatchScore())
                .build();
    }

    private List<NameCountDto> groupByAssignmentStatus(List<ComplaintAssignment> assignments) {
        Map<String, Long> map = assignments.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getAssignmentStatus() != null ? a.getAssignmentStatus().name() : "UNKNOWN",
                        Collectors.counting()
                ));

        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByComplaintPriority(List<ComplaintAssignment> assignments) {
        Map<String, Long> map = assignments.stream()
                .filter(a -> a.getComplaint() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getComplaint().getPriority() != null ? a.getComplaint().getPriority().name() : "UNKNOWN",
                        Collectors.counting()
                ));

        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private List<NameCountDto> groupByComplaintCategory(List<ComplaintAssignment> assignments) {
        Map<String, Long> map = assignments.stream()
                .filter(a -> a.getComplaint() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getComplaint().getCategory() != null ? a.getComplaint().getCategory().name() : "UNKNOWN",
                        Collectors.counting()
                ));

        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private Double calculateAverageAcceptanceHours(List<ComplaintAssignment> assignments) {
        List<Double> hours = assignments.stream()
                .filter(a -> a.getAcceptedAt() != null)
                .map(a -> Duration.between(a.getAssignedAt(), a.getAcceptedAt()).toMinutes() / 60.0)
                .toList();

        if (hours.isEmpty()) return 0.0;
        return hours.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private Double calculateAverageResolutionHours(List<ComplaintAssignment> assignments) {
        List<Double> hours = assignments.stream()
                .filter(a -> a.getClosedAt() != null)
                .map(a -> Duration.between(a.getAssignedAt(), a.getClosedAt()).toMinutes() / 60.0)
                .toList();

        if (hours.isEmpty()) return 0.0;
        return hours.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private Double calculateAverageFeedbackRating(List<Feedback> feedbacks) {
        if (feedbacks == null || feedbacks.isEmpty()) return 0.0;

        return feedbacks.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);
    }

    private List<Feedback> loadFeedbacksForOfficer(List<ComplaintAssignment> assignments) {
        // Safe implementation without requiring a tricky derived query.
        List<Long> complaintIds = assignments.stream()
                .map(a -> a.getComplaint() != null ? a.getComplaint().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (complaintIds.isEmpty()) {
            return List.of();
        }

        // Add this repository method:
        // List<Feedback> findByComplaint_IdIn(List<Long> complaintIds);
        return feedbackRepository.findByComplaint_IdIn(complaintIds);
    }

    private List<MonthlyCountDto> buildMonthlyTrend(List<ComplaintAssignment> assignments, int months) {
        YearMonth now = YearMonth.now();
        List<MonthlyCountDto> result = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            YearMonth ym = now.minusMonths(i);
            long count = assignments.stream()
                    .filter(a -> a.getAssignedAt() != null)
                    .filter(a -> YearMonth.from(a.getAssignedAt()).equals(ym))
                    .count();

            result.add(MonthlyCountDto.builder()
                    .month(ym.toString())
                    .count(count)
                    .build());
        }
        return result;
    }
}