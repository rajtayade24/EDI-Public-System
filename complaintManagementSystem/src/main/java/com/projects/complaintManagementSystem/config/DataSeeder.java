// package com.projects.complaintManagementSystem.config;
//
// import com.projects.complaintManagementSystem.entity.*;
// import com.projects.complaintManagementSystem.enums.*;
// import com.projects.complaintManagementSystem.repository.*;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.context.annotation.Profile;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;
//
// import java.time.LocalDateTime;
// import java.util.List;
//
// @Slf4j
// @Component
// @Profile("dev")
// @RequiredArgsConstructor
// public class DataSeeder implements CommandLineRunner {
//
//     private final DepartmentRepository departmentRepository;
//     private final UserRepository userRepository;
//     private final ComplaintRepository complaintRepository;
//     private final AIAnalysisRepository aiAnalysisRepository;
//     private final ComplaintAssignmentRepository complaintAssignmentRepository;
//     private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
//     private final EscalationRepository escalationRepository;
//     private final FeedbackRepository feedbackRepository;
//     private final PasswordEncoder passwordEncoder;
//     private final ComplaintCommentRepository complaintCommentRepository;
//     private final NotificationRepository notificationRepository;
//     private final SlaPolicyRepository slaPolicyRepository;
//
//     @Override
//     @Transactional
//     public void run(String... args) {
//         try {
//             seedDepartments();
//             seedUsers();
//             seedSlaPolicies();
//             seedComplaints();
//             seedDashboardExtras();
//             seedFeedbacks();
//             seedComplaintComments();
//             seedNotifications();
//             log.info("Samplefgf data seeding completed");
//         } catch (Exception e) {
//             log.error("Seeding failed", e);
//         }
//     }
//
//     private void seedDepartments() {
//         createDepartment("Water", "Handles water supply, leakage and drainage issues.");
//         createDepartment("Road", "Handles potholes, road repair and street issues.");
//         createDepartment("Electricity", "Handles power cuts, street lights and electrical faults.");
//         createDepartment("Sanitation", "Handles garbage, cleaning and sewage issues.");
//         createDepartment("Education", "Handles school and education-related issues.");
//         createDepartment("Health", "Handles hospitals, health and medical issues.");
//         createDepartment("Other", "Fallback department for uncategorized complaints.");
//     }
//
//     private void createDepartment(String name, String description) {
//         departmentRepository.findByNameIgnoreCase(name)
//                 .orElseGet(() -> departmentRepository.save(
//                         Department.builder()
//                                 .name(name)
//                                 .description(description)
//                                 .build()
//                 ));
//     }
//
//     private void seedUsers() {
//         Department water = departmentRepository.findByNameIgnoreCase("Water").orElseThrow();
//         Department road = departmentRepository.findByNameIgnoreCase("Road").orElseThrow();
//         Department electricity = departmentRepository.findByNameIgnoreCase("Electricity").orElseThrow();
//         Department sanitation = departmentRepository.findByNameIgnoreCase("Sanitation").orElseThrow();
//         Department education = departmentRepository.findByNameIgnoreCase("Education").orElseThrow();
//         Department health = departmentRepository.findByNameIgnoreCase("Health").orElseThrow();
//
//         createSuperAdmin();
//         createDepartmentAdmin("water.admin@gmail.com", "Water", "Admin", "9999999999", water);
//         createOfficer("water.officer@gmail.com", "Ravi", "Patil", "9876543210", water);
//         createOfficer("road.officer@gmail.com", "Amit", "Sharma", "9876543211", road);
//         createOfficer("electricity.officer@gmail.com", "Neha", "Kulkarni", "9876543212", electricity);
//         createOfficer("sanitation.officer@gmail.com", "Suresh", "Deshmukh", "9876543213", sanitation);
//         createOfficer("education.officer@gmail.com", "Suresh", "Rejekh", "9876533213", education);
//         createOfficer("health.officer@gmail.com", "Naresh", "Kariya", "9876533515", health);
//
//         createCitizen(
//                 "citizen1@gmail.com",
//                 "citizen1",
//                 "Kumar",
//                 "9123456780",
//                 List.of(
//                         address("12", "MG Road", "Pune", "Maharashtra", "411001", "India"),
//                         address("45", "Baner Road", "Pune", "Maharashtra", "411045", "India")
//                 )
//         );
//
//         createCitizen(
//                 "citizen2@gmail.com",
//                 "citizen2",
//                 "Singh",
//                 "9123456781",
//                 List.of(
//                         address("88", "Aundh", "Pune", "Maharashtra", "411007", "India")
//                 )
//         );
//
//         createCitizen(
//                 "citizen3@gmail.com",
//                 "citizen3",
//                 "Jadhav",
//                 "9123456782",
//                 List.of(
//                         address("21", "Kothrud", "Pune", "Maharashtra", "411038", "India")
//                 )
//         );
//     }
//
//     private void createSuperAdmin() {
//         createUserIfNotExists(
//                 "superadmin@gmail.com",
//                 "Super",
//                 null,
//                 "Admin",
//
//                 "9000000000",
//                 RoleType.SUPER_ADMIN,
//                 AccountStatusType.ACTIVE,
//                 null,
//                 null,
//                 null
//         );
//     }
//
//     private void createDepartmentAdmin(String email, String firstName, String lastName, String mobile, Department department) {
//         createUserIfNotExists(
//                 email,
//                 firstName,
//                 null,
//                 lastName,
//                 mobile,
//                 RoleType.DEPARTMENT_ADMIN,
//                 AccountStatusType.ACTIVE,
//                 department,
//                 null,
//                 null
//         );
//     }
//
//     private void createOfficer(String email, String firstName, String lastName, String mobile, Department department) {
//         createUserIfNotExists(
//                 email,
//                 firstName,
//                 null,
//                 lastName,
//                 mobile,
//                 RoleType.OFFICER,
//                 AccountStatusType.ACTIVE,
//                 department,
//                 null,
//                 null
//         );
//     }
//
//     private void createCitizen(String email, String firstName, String lastName, String mobile, List<Address> addresses) {
//         createUserIfNotExists(
//                 email,
//                 firstName,
//                 null,
//                 lastName,
//                 mobile,
//                 RoleType.CITIZEN,
//                 AccountStatusType.ACTIVE,
//                 null,
//                 addresses,
//                 null
//         );
//     }
//
//     private User createUserIfNotExists(
//             String email,
//             String firstName,
//             String middleName,
//             String lastName,
//             String mobile,
//             RoleType role,
//             AccountStatusType status,
//             Department department,
//             List<Address> addresses,
//             String providerId
//     ) {
//         return (User) userRepository.findByEmail(email)
//                 .orElseGet(() -> {
//                     User user = User.builder()
//                             .firstName(firstName)
//                             .middleName(middleName)
//                             .lastName(lastName)
//                             .email(email)
//                             .mobile(mobile)
//                             .password(passwordEncoder.encode("Pass@123"))
//                             .role(role)
//                             .accountStatusType(status)
//                             .department(department)
//                             .providerId(providerId)
//                             .emailVerified(true)
//                             .mobileVerified(true)
//                             .build();
//
//                     if (addresses != null) {
//                         for (Address address : addresses) {
//                             address.setUser(user);
//                         }
//                         user.setAddresses(addresses);
//                     }
//
//                     return userRepository.save(user);
//                 });
//     }
//
//     private Address address(String line1, String line2, String city, String state, String pincode, String country) {
//         return Address.builder()
//                 .line1(line1)
//                 .line2(line2)
//                 .city(city)
//                 .state(state)
//                 .pincode(pincode)
//                 .country(country)
//                 .build();
//     }
//
//     private void seedComplaints() {
//         if (complaintRepository.count() > 0) {
//             return;
//         }
//
//         User citizen1 = (User) userRepository.findByEmail("citizen1@gmail.com").orElseThrow();
//         User citizen2 = (User) userRepository.findByEmail("citizen2@gmail.com").orElseThrow();
//         User citizen3 = (User) userRepository.findByEmail("citizen3@gmail.com").orElseThrow();
//
//         Department water = departmentRepository.findByNameIgnoreCase("Water").orElseThrow();
//         Department road = departmentRepository.findByNameIgnoreCase("Road").orElseThrow();
//         Department electricity = departmentRepository.findByNameIgnoreCase("Electricity").orElseThrow();
//         Department sanitation = departmentRepository.findByNameIgnoreCase("Sanitation").orElseThrow();
//
//         Complaint c1 = saveComplaintWithAnalysisAndAssignment(
//                 "CMP-" + System.currentTimeMillis(),
//                 "Water leakage near main road",
//                 "There is a major water leakage near the main road since last 3 days.",
//                 citizen1,
//                 water,
//                 ComplaintCategoryType.WATER,
//                 ComplaintStatusType.IN_PROGRESS,
//                 PriorityType.HIGH,
//                 18.5204,
//                 73.8567,
//                 "Near main road, Pune",
//                 "water.officer@gmail.com",
//                 89.0,
//                 "Matched department Water with high urgency keywords",
//                 0.92,
//                 "SAFE",
//                 AssignmentStatusType.ACCEPTED,
//                 true,
//                 LocalDateTime.now().minusHours(4),
//                 null
//         );
//
//         Complaint c2 = saveComplaintWithAnalysisAndAssignment(
//                 "CMP-" + System.currentTimeMillis(),
//                 "Potholes on internal road",
//                 "Several potholes are causing traffic issues and accidents.",
//                 citizen2,
//                 road,
//                 ComplaintCategoryType.ROAD,
//                 ComplaintStatusType.PENDING,
//                 PriorityType.HIGH,
//                 18.5300,
//                 73.8400,
//                 "Aundh internal road",
//                 "road.officer@gmail.com",
//                 86.0,
//                 "Matched department Road with accident risk",
//                 0.88,
//                 "SAFE",
//                 AssignmentStatusType.PENDING,
//                 true,
//                 null,
//                 null
//         );
//
//         Complaint c3 = saveComplaintWithAnalysisAndAssignment(
//                 "CMP-" + System.currentTimeMillis(),
//                 "Garbage not collected",
//                 "Garbage collection has not happened for five days and smell is spreading.",
//                 citizen3,
//                 sanitation,
//                 ComplaintCategoryType.SANITATION,
//                 ComplaintStatusType.IN_PROGRESS,
//                 PriorityType.HIGH,
//                 18.5074,
//                 73.8077,
//                 "Kothrud market area",
//                 "sanitation.officer@gmail.com",
//                 91.0,
//                 "Matched sanitation complaint with severe issue",
//                 0.95,
//                 "LOW_RISK",
//                 AssignmentStatusType.ACCEPTED,
//                 true,
//                 LocalDateTime.now().minusHours(7),
//                 null
//         );
//
//         Complaint c4 = saveComplaintWithAnalysisAndAssignment(
//                 "CMP-" + System.currentTimeMillis(),
//                 "Street light not working",
//                 "Street light in the lane is not working from 2 nights.",
//                 citizen1,
//                 electricity,
//                 ComplaintCategoryType.ELECTRICITY,
//                 ComplaintStatusType.RESOLVED,
//                 PriorityType.MEDIUM,
//                 18.5600,
//                 73.7800,
//                 "Baner lane",
//                 "electricity.officer@gmail.com",
//                 77.0,
//                 "Matched electricity complaint",
//                 0.86,
//                 "SAFE",
//                 AssignmentStatusType.COMPLETED,
//                 false,
//                 LocalDateTime.now().minusDays(2),
//                 LocalDateTime.now().minusHours(6)
//         );
//
//         Complaint c5 = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId("CMP-" + System.currentTimeMillis())
//                         .title("Sewage smell near market")
//                         .description("Heavy sewage smell near the market area.")
//                         .user(citizen2)
//                         .department(sanitation)
//                         .category(ComplaintCategoryType.SANITATION)
//                         .status(ComplaintStatusType.REJECTED)
//                         .priority(PriorityType.LOW)
//                         .latitude(18.5150)
//                         .longitude(73.8500)
//                         .locationHint("Market area")
//                         .complaintFiles(null)
//                        .complaintFiles(null)
//                         .build()
//         );
//
//         aiAnalysisRepository.save(
//                 AIAnalysis.builder()
//                         .complaint(c5)
//                         .predictedCategory("SANITATION")
//                         .predictedPriority("LOW")
//                         .sentimentScore(-0.4)
//                         .imageVerified(false)
//                         .confidenceScore(0.71)
//                         .fraudScore(10)
//                         .fraudLevel("SAFE")
//                         .build()
//         );
//
//         createHistory(c1, citizen1, ComplaintStatusType.PENDING, "Complaint created by citizen");
//         createHistory(c1, citizen1, ComplaintStatusType.IN_PROGRESS, "Assigned to water officer");
//
//         createHistory(c2, citizen2, ComplaintStatusType.PENDING, "Complaint created by citizen");
//
//         createHistory(c3, citizen3, ComplaintStatusType.PENDING, "Complaint created by citizen");
//         createHistory(c3, citizen3, ComplaintStatusType.IN_PROGRESS, "Assigned to sanitation officer");
//
//         createHistory(c4, citizen1, ComplaintStatusType.PENDING, "Complaint created by citizen");
//         createHistory(c4, citizen1, ComplaintStatusType.IN_PROGRESS, "Assigned to electricity officer");
//         createHistory(c4, citizen1, ComplaintStatusType.RESOLVED, "Issue resolved by officer");
//
//         createHistory(c5, citizen2, ComplaintStatusType.PENDING, "Complaint created by citizen");
//         createHistory(c5, citizen2, ComplaintStatusType.REJECTED, "Complaint rejected after review");
//
//         createEscalationIfNeeded(c2, "water.admin@gmail.com", EscalationLevel.LEVEL_1, "Complaint pending beyond SLA");
//     }
//
//     private Complaint saveComplaintWithAnalysisAndAssignment(
//             String complaintId,
//             String title,
//             String description,
//             User citizen,
//             Department department,
//             ComplaintCategoryType category,
//             ComplaintStatusType status,
//             PriorityType priority,
//             Double latitude,
//             Double longitude,
//             String locationHint,
//             String officerEmail,
//             Double matchScore,
//             String routingReason,
//             Double confidenceScore,
//             String fraudLevel,
//             AssignmentStatusType assignmentStatus,
//             boolean active,
//             LocalDateTime acceptedAt,
//             LocalDateTime closedAt
//     ) {
//         Complaint complaint = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId(complaintId)
//                         .title(title)
//                         .description(description)
//                         .user(citizen)
//                         .department(department)
//                         .category(category)
//                         .status(status)
//                         .priority(priority)
//                         .latitude(latitude)
//                         .longitude(longitude)
//                         .locationHint(locationHint)
//                        .complaintFiles(null)
//                         .build()
//         );
//
//         aiAnalysisRepository.save(
//                 AIAnalysis.builder()
//                         .complaint(complaint)
//                         .predictedCategory(category.name())
//                         .predictedPriority(priority.name())
//                         .sentimentScore(-0.72)
//                         .imageVerified(Boolean.FALSE)
//                         .confidenceScore(confidenceScore)
//                         .fraudScore(fraudLevel.equals("SAFE") ? 0 : 25)
//                         .fraudLevel(fraudLevel)
//                         .build()
//         );
//
//         User officer = (User) userRepository.findByEmail(officerEmail).orElseThrow();
//
//         complaintAssignmentRepository.save(
//                 ComplaintAssignment.builder()
//                         .complaint(complaint)
//                         .officer(officer)
//                         .assignedBy(officer.getRole() == RoleType.OFFICER ? officer : null)
//                         .active(active)
//                         .assignmentType(AssignmentType.AUTO)
//                         .assignmentStatus(assignmentStatus)
//                         .matchScore(matchScore)
//                         .routingReason(routingReason)
//                         .remarks("Seeded assignment")
//                         .dueAt(LocalDateTime.now().plusDays(3))
//                         .acceptedAt(acceptedAt)
//                         .closedAt(closedAt)
//                         .build()
//         );
//
//         return complaint;
//     }
//
//     private void seedFeedbacks() {
//         if (feedbackRepository.count() > 0) {
//             return;
//         }
//
//         Complaint resolvedComplaint = complaintRepository.findAll()
//                 .stream()
//                 .filter(c -> c.getStatus() == ComplaintStatusType.RESOLVED)
//                 .findFirst()
//                 .orElse(null);
//
//         User citizen = (User) userRepository.findByEmail("citizen1@gmail.com").orElseThrow();
//
//         if (resolvedComplaint != null) {
//             feedbackRepository.save(
//                     Feedback.builder()
//                             .complaint(resolvedComplaint)
//                             .user(citizen)
//                             .rating(5)
//                             .comment("Quick and helpful response.")
//                             .build()
//             );
//         }
//     }
//
//     private void seedComplaintComments() {
//         if (complaintCommentRepository.count() > 0) {
//             return;
//         }
//
//         User waterOfficer = (User) userRepository.findByEmail("water.officer@gmail.com").orElseThrow();
//         User roadOfficer = (User) userRepository.findByEmail("road.officer@gmail.com").orElseThrow();
//
//         Complaint complaint1 = complaintRepository.findAll()
//                 .stream()
//                 .filter(c -> "Water leakage near main road".equals(c.getTitle()))
//                 .findFirst()
//                 .orElse(null);
//
//         Complaint complaint2 = complaintRepository.findAll()
//                 .stream()
//                 .filter(c -> "Potholes on internal road".equals(c.getTitle()))
//                 .findFirst()
//                 .orElse(null);
//
//         if (complaint1 != null) {
//             complaintCommentRepository.save(
//                     ComplaintComment.builder()
//                             .complaint(complaint1)
//                             .author(waterOfficer)
//                             .message("Inspection completed. Repair work started.")
//                             .visibleToCitizen(true)
//                             .build()
//             );
//         }
//
//         if (complaint2 != null) {
//             complaintCommentRepository.save(
//                     ComplaintComment.builder()
//                             .complaint(complaint2)
//                             .author(roadOfficer)
//                             .message("Survey scheduled for tomorrow morning.")
//                             .visibleToCitizen(false)
//                             .build()
//             );
//         }
//     }
//
//     private void seedNotifications() {
//         if (notificationRepository.count() > 0) {
//             return;
//         }
//
//         User citizen1 = (User) userRepository.findByEmail("citizen1@gmail.com").orElseThrow();
//         User waterOfficer = (User) userRepository.findByEmail("water.officer@gmail.com").orElseThrow();
//
//         Complaint complaint1 = complaintRepository.findAll()
//                 .stream()
//                 .filter(c -> "Water leakage near main road".equals(c.getTitle()))
//                 .findFirst()
//                 .orElse(null);
//
//         if (complaint1 != null) {
//             notificationRepository.save(
//                     Notification.builder()
//                             .user(citizen1)
//                             .complaint(complaint1)
//                             .title("Complaint Assigned")
//                             .message("Your complaint has been assigned to the Water department officer.")
//                             .type(NotificationType.COMPLAINT_ASSIGNED)
//                             .readStatus(false)
//                             .build()
//             );
//
//             notificationRepository.save(
//                     Notification.builder()
//                             .user(citizen1)
//                             .complaint(complaint1)
//                             .title("New Complaint Assigned")
//                             .message("A new water complaint has been assigned to you.")
//                             .type(NotificationType.COMPLAINT_ASSIGNED)
//                             .readStatus(false)
//                             .build()
//             );
//         }
//     }
//
//
//     private Complaint saveComplaintWithAnalysis(
//             String complaintId,
//             String title,
//             String description,
//             User citizen,
//             Department department,
//             ComplaintCategoryType category,
//             ComplaintStatusType status,
//             PriorityType priority,
//             Double latitude,
//             Double longitude,
//             String locationHint,
//             Double confidenceScore,
//             String routingReason,
//             Double sentimentScore,
//             String fraudLevel
//     ) {
//         Complaint complaint = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId(complaintId)
//                         .title(title)
//                         .description(description)
//                         .user(citizen)
//                         .department(department)
//                         .category(category)
//                         .status(status)
//                         .priority(priority)
//                         .latitude(latitude)
//                         .longitude(longitude)
//                         .locationHint(locationHint)
//                        .complaintFiles(null)
//                         .build()
//         );
//
//         aiAnalysisRepository.save(
//                 AIAnalysis.builder()
//                         .complaint(complaint)
//                         .predictedCategory(category.name())
//                         .predictedPriority(priority.name())
//                         .sentimentScore(sentimentScore)
//                         .imageVerified(Boolean.FALSE)
//                         .confidenceScore(confidenceScore)
//                         .fraudScore(fraudLevel.equals("SAFE") ? 0 : 20)
//                         .fraudLevel(fraudLevel)
//                         .build()
//         );
//
//         return complaint;
//     }
//
//     private void createHistory(Complaint complaint, User updatedBy, ComplaintStatusType status, String remarks) {
//         complaintStatusHistoryRepository.save(
//                 ComplaintStatusHistory.builder()
//                         .complaint(complaint)
//                         .updatedBy(updatedBy)
//                         .status(status)
//                         .remarks(remarks)
//                         .build()
//         );
//     }
//
//     private void createEscalationIfNeeded(Complaint complaint, String escalatedToEmail, EscalationLevel level, String reason) {
//         User escalatedTo = (User) userRepository.findByEmail(escalatedToEmail).orElse(null);
//
//         if (escalatedTo == null) {
//             return;
//         }
//
//         escalationRepository.save(
//                 Escalation.builder()
//                         .complaint(complaint)
//                         .level(level)
//                         .escalatedTo(escalatedTo)
//                         .reason(reason)
//                         .build()
//         );
//     }
//
//     private void seedSlaPolicies() {
//         Department water = departmentRepository.findByNameIgnoreCase("Water").orElseThrow();
//         Department road = departmentRepository.findByNameIgnoreCase("Road").orElseThrow();
//         Department electricity = departmentRepository.findByNameIgnoreCase("Electricity").orElseThrow();
//         Department sanitation = departmentRepository.findByNameIgnoreCase("Sanitation").orElseThrow();
//         Department other = departmentRepository.findByNameIgnoreCase("Other").orElseThrow();
//
//         createSlaPolicyIfNotExists(water, PriorityType.HIGH, 24, 36);
//         createSlaPolicyIfNotExists(water, PriorityType.MEDIUM, 48, 72);
//         createSlaPolicyIfNotExists(water, PriorityType.LOW, 72, 96);
//
//         createSlaPolicyIfNotExists(road, PriorityType.HIGH, 24, 36);
//         createSlaPolicyIfNotExists(road, PriorityType.MEDIUM, 48, 72);
//         createSlaPolicyIfNotExists(road, PriorityType.LOW, 72, 96);
//
//         createSlaPolicyIfNotExists(electricity, PriorityType.HIGH, 12, 24);
//         createSlaPolicyIfNotExists(electricity, PriorityType.MEDIUM, 24, 48);
//         createSlaPolicyIfNotExists(electricity, PriorityType.LOW, 48, 72);
//
//         createSlaPolicyIfNotExists(sanitation, PriorityType.HIGH, 24, 48);
//         createSlaPolicyIfNotExists(sanitation, PriorityType.MEDIUM, 48, 72);
//         createSlaPolicyIfNotExists(sanitation, PriorityType.LOW, 72, 96);
//
//         createSlaPolicyIfNotExists(other, PriorityType.HIGH, 48, 72);
//         createSlaPolicyIfNotExists(other, PriorityType.MEDIUM, 72, 96);
//         createSlaPolicyIfNotExists(other, PriorityType.LOW, 96, 120);
//     }
//
//     private void createSlaPolicyIfNotExists(Department department, PriorityType priority, Integer dueHours, Integer escalationHours) {
//         boolean exists = slaPolicyRepository
//                 .findAll()
//                 .stream()
//                 .anyMatch(p -> p.getDepartment().getId().equals(department.getId())
//                         && p.getPriority() == priority);
//
//         if (exists) return;
//
//         slaPolicyRepository.save(
//                 SlaPolicy.builder()
//                         .department(department)
//                         .priority(priority)
//                         .dueHours(dueHours)
//                         .escalationHours(escalationHours)
//                         .active(true)
//                         .build()
//         );
//     }
//
//     private void seedDashboardExtras() {
//
//         if (complaintRepository.count() < 4) {
//             return;
//         }
//
//         User citizen1 = (User) userRepository.findByEmail("citizen1@gmail.com").orElseThrow();
//         User officer = (User) userRepository.findByEmail("water.officer@gmail.com").orElseThrow();
//         Department water = departmentRepository.findByNameIgnoreCase("Water").orElseThrow();
//
//         // RESOLVED Complaint
//         Complaint resolvedComplaint = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId("CMP-RES-" + System.currentTimeMillis())
//                         .title("Resolved water issue")
//                         .description("Issue was fixed.")
//                         .user(citizen1)
//                         .department(water)
//                         .category(ComplaintCategoryType.WATER)
//                         .status(ComplaintStatusType.RESOLVED)
//                         .priority(PriorityType.MEDIUM)
//                         .latitude(18.6298)
//                         .longitude(73.7997)
//                         .locationHint("Chinchwad Area")
//                         .createdAt(LocalDateTime.now().minusDays(10))
//                         .build()
//         );
//
//         createHistory(resolvedComplaint, citizen1, ComplaintStatusType.PENDING, "Created");
//         createHistory(resolvedComplaint, officer, ComplaintStatusType.IN_PROGRESS, "Working");
//         createHistory(resolvedComplaint, officer, ComplaintStatusType.RESOLVED, "Resolved");
//
//         complaintAssignmentRepository.save(
//                 ComplaintAssignment.builder()
//                         .complaint(resolvedComplaint)
//                         .officer(officer)
//                         .active(false)
//                         .assignmentStatus(AssignmentStatusType.COMPLETED)
//                         .assignmentType(AssignmentType.AUTO)
//                         .dueAt(LocalDateTime.now().minusDays(7))
//                         .acceptedAt(LocalDateTime.now().minusDays(9))
//                         .build()
//         );
//
//         feedbackRepository.save(
//                 Feedback.builder()
//                         .complaint(resolvedComplaint)
//                         .user(citizen1)
//                         .rating(5)
//                         .comment("Excellent work")
//                         .build()
//         );
//
//         // 2 REJECTED Complaint
//         Complaint rejectedComplaint = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId("CMP-" + System.currentTimeMillis())
//                         .title("Invalid complaint")
//                         .description("Duplicate complaint")
//                         .user(citizen1)
//                         .department(water)
//                         .latitude(18.6298)
//                         .longitude(73.7997)
//                         .category(ComplaintCategoryType.WATER)
//                         .status(ComplaintStatusType.REJECTED)
//                         .priority(PriorityType.LOW)
//                         .createdAt(LocalDateTime.now().minusDays(5))
//                         .build()
//         );
//
//         createHistory(rejectedComplaint, citizen1, ComplaintStatusType.PENDING, "Created");
//         createHistory(rejectedComplaint, officer, ComplaintStatusType.REJECTED, "Rejected");
//
//         // OVERDUE Assignment
//         Complaint overdueComplaint = complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId("CMP-" + System.currentTimeMillis())
//                         .title("Old pending issue")
//                         .description("This is overdue")
//                         .user(citizen1)
//                         .department(water)
//                         .latitude(18.6298)
//                         .longitude(73.7997)
//                         .category(ComplaintCategoryType.WATER)
//                         .status(ComplaintStatusType.IN_PROGRESS)
//                         .priority(PriorityType.HIGH)
//                         .createdAt(LocalDateTime.now().minusDays(15))
//                         .build()
//         );
//
//         complaintAssignmentRepository.save(
//                 ComplaintAssignment.builder()
//                         .complaint(overdueComplaint)
//                         .officer(officer)
//                         .active(true)
//                         .assignmentStatus(AssignmentStatusType.ACCEPTED)
//                         .assignmentType(AssignmentType.AUTO)
//                         .dueAt(LocalDateTime.now().minusDays(2)) // overdue
//                         .acceptedAt(LocalDateTime.now().minusDays(14))
//                         .build()
//         );
//
//         // Older month complaint (for monthly trend)
//         complaintRepository.save(
//                 Complaint.builder()
//                         .complaintId("CMP-" + System.currentTimeMillis())
//                         .title("Old month complaint")
//                         .description("For trend graph")
//                         .user(citizen1)
//                         .latitude(18.6298)
//                         .longitude(73.7997)
//                         .department(water)
//                         .category(ComplaintCategoryType.WATER)
//                         .status(ComplaintStatusType.RESOLVED)
//                         .priority(PriorityType.MEDIUM)
//                         .createdAt(LocalDateTime.now().minusMonths(2))
//                         .build()
//         );
//     }
// }