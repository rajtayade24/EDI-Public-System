package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.*;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.ComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.CitizenDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.NameCountDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.CitizenDashboardService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CitizenDashboardServiceImpl implements CitizenDashboardService {

        private final ComplaintRepository complaintRepository;
        private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
        private final FeedbackRepository feedbackRepository;
        private final UserService userService;

        @Override
        @Transactional(readOnly = true)
        public CitizenDashboardSummaryResponse getSummary() {
                var currentUser = userService.getCurrentUser();

                if (currentUser.getRole() == null) {
                        throw new AccessDeniedException("Unauthorized");
                }

                Long userId = currentUser.getId();

                List<Complaint> complaints = complaintRepository.findByUser_IdOrderByCreatedAtDesc(userId);
                List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository
                                .findByComplaint_User_IdOrderByCreatedAtAsc(userId);
                List<Feedback> feedbacks = feedbackRepository.findByUser_Id(userId);

                long total = complaints.size();

                long pending = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.PENDING).count();
                long inProgress = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.IN_PROGRESS)
                                .count();
                long resolved = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED).count();
                long rejected = complaints.stream().filter(c -> c.getStatus() == ComplaintStatusType.REJECTED).count();

                long high = complaints.stream().filter(c -> c.getPriority() == PriorityType.HIGH).count();
                long medium = complaints.stream().filter(c -> c.getPriority() == PriorityType.MEDIUM).count();
                long low = complaints.stream().filter(c -> c.getPriority() == PriorityType.LOW).count();

                LocalDateTime lastComplaintAt = complaints.isEmpty()
                                ? null
                                : complaints.get(0).getCreatedAt();

                List<NameCountDto> byCategory = groupByCategory(complaints);
                List<NameCountDto> byStatus = groupByStatus(complaints);
                List<NameCountDto> byPriority = groupByPriority(complaints);
                List<ComplaintListItemDto> recent = complaints.stream()
                                .limit(5)
                                .map(this::toCard)
                                .toList();

                Double avgResolutionHours = calculateAverageResolutionHours(complaints, histories);
                Double avgFeedbackRating = calculateAverageFeedbackRating(feedbacks);

                List<MonthlyCountDto> monthlyTrend = buildMonthlyTrend(complaints, 6);

                return CitizenDashboardSummaryResponse.builder()
                                .totalComplaints(total)
                                .pendingComplaints(pending)
                                .inProgressComplaints(inProgress)
                                .resolvedComplaints(resolved)
                                .rejectedComplaints(rejected)
                                .highPriorityComplaints(high)
                                .mediumPriorityComplaints(medium)
                                .lowPriorityComplaints(low)
                                .averageResolutionHours(avgResolutionHours)
                                .averageFeedbackRating(avgFeedbackRating)
                                .feedbackCount((long) feedbacks.size())
                                .lastComplaintAt(lastComplaintAt)
                                .complaintsByCategory(byCategory)
                                .complaintsByStatus(byStatus)
                                .complaintsByPriority(byPriority)
                                .recentComplaints(recent)
                                .monthlyTrend(monthlyTrend)
                                .build();
        }

        @Override
        @Transactional(readOnly = true)
        public ComplaintPageSummaryResponse getComplaintSummary() {

                long totalResolvedComplaints = complaintRepository.countByStatus(ComplaintStatusType.RESOLVED);

                long pending = complaintRepository.countByStatus(ComplaintStatusType.PENDING);
                long inProgress = complaintRepository.countByStatus(ComplaintStatusType.IN_PROGRESS);

                return ComplaintPageSummaryResponse.builder()
                                .totalComplaints(complaintRepository.count())
                                .openComplaints(pending + inProgress)
                                .resolveComplaints(totalResolvedComplaints)
                                .build();
        }

        @Override
        @Transactional(readOnly = true)
        public List<ComplaintListItemDto> getRecentComplaints() {
                Long userId = userService.getCurrentUser().getId();
                return complaintRepository.findTop5ByUser_IdOrderByCreatedAtDesc(userId)
                                .stream()
                                .map(this::toCard)
                                .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public List<MonthlyCountDto> getTrend(int months) {
                Long userId = userService.getCurrentUser().getId();
                List<Complaint> complaints = complaintRepository.findByUser_IdOrderByCreatedAtDesc(userId);
                return buildMonthlyTrend(complaints, PageableSupport.clampMonths(months));
        }

        private ComplaintListItemDto toCard(Complaint complaint) {
                return ComplaintListItemDto.builder()
                                .complaintId(complaint.getComplaintId())
                                .title(complaint.getTitle())
                                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                                .department(complaint.getDepartment() != null ? complaint.getDepartment().getName()
                                                : null)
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

                Map<Long, List<ComplaintStatusHistory>> historyByComplaint = histories.stream()
                                .collect(Collectors.groupingBy(h -> h.getComplaint().getId()));

                List<Double> hours = new ArrayList<>();

                for (Complaint complaint : complaints) {
                        if (complaint.getStatus() != ComplaintStatusType.RESOLVED)
                                continue;

                        List<ComplaintStatusHistory> complaintHistories = historyByComplaint
                                        .getOrDefault(complaint.getId(), List.of());
                        LocalDateTime resolvedAt = complaintHistories.stream()
                                        .filter(h -> h.getStatus() == ComplaintStatusType.RESOLVED)
                                        .map(ComplaintStatusHistory::getCreatedAt)
                                        .findFirst()
                                        .orElse(null);

                        if (resolvedAt != null) {
                                double diff = java.time.Duration.between(complaint.getCreatedAt(), resolvedAt)
                                                .toMinutes() / 60.0;
                                hours.add(diff);
                        }
                }

                if (hours.isEmpty())
                        return 0.0;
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