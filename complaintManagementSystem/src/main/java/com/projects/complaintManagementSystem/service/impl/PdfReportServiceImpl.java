package com.projects.complaintManagementSystem.service.impl;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.projects.complaintManagementSystem.entity.*;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.repository.*;
import com.projects.complaintManagementSystem.service.PdfReportService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PdfReportServiceImpl implements PdfReportService {

    private final ComplaintRepository complaintRepository;
    private final AIAnalysisRepository aiAnalysisRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public ByteArrayOutputStream generateComplaintReport(String complaintId) {

        User viewer = userService.getCurrentUser();

        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        AIAnalysis analysis = aiAnalysisRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        ComplaintAssignment assignment = complaintAssignmentRepository.findByComplaint_Id(complaint.getId()).orElse(null);
        List<ComplaintStatusHistory> history = complaintStatusHistoryRepository
                .findByComplaint_IdOrderByCreatedAtAsc(complaint.getId());

        RoleType role = viewer.getRole();
        validateAccess(role, viewer, complaint, assignment);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);

        try {
            document.setMargins(28, 28, 28, 28);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            addCoverHeader(document, complaint, role, titleFont, regularFont);

            addSummaryCards(document, complaint, assignment, analysis, role, boldFont);

            addSectionTitle(document, "Complaint Details", titleFont);
            addComplaintDetailsTable(document, complaint, regularFont, role);

            addSectionTitle(document, "AI Analysis", titleFont);
            addAiAnalysisTable(document, analysis, regularFont, role);

            addSectionTitle(document, "Assignment Details", titleFont);
            addAssignmentTable(document, assignment, regularFont, role);

            addSectionTitle(document, "Status Timeline", titleFont);
            addStatusHistoryTable(document, history, regularFont, role);

            addRoleSpecificNotes(document, complaint, assignment, analysis, role, regularFont);

            addFooter(document, titleFont);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate complaint PDF", e);
        } finally {
            document.close();
        }

        return out;
    }

    @Override
    public ByteArrayOutputStream generateAuditSummaryReport() {
        throw new UnsupportedOperationException("Implement audit summary PDF separately");
    }

    private void addCoverHeader(Document document, Complaint complaint, RoleType role, PdfFont titleFont, PdfFont regularFont) {
        Table header = new Table(UnitValue.createPercentArray(new float[]{75, 25})).useAllAvailableWidth();

        Cell left = new Cell()
                .setBorder(new SolidBorder(ColorConstants.BLACK, 1))
                .setPadding(14)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY);

        left.add(new Paragraph("Complaint Report")
                .setFont(titleFont)
                .setFontSize(20)
                .setMarginBottom(4));

        left.add(new Paragraph("Complaint ID: " + complaint.getComplaintId())
                .setFont(regularFont)
                .setFontSize(11)
                .setMarginBottom(2));

        left.add(new Paragraph("Generated For: " + role.name().replace("_", " "))
                .setFont(regularFont)
                .setFontSize(10));

        Cell right = new Cell()
                .setBorder(new SolidBorder(ColorConstants.BLACK, 1))
                .setPadding(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(ColorConstants.BLACK);

        right.add(new Paragraph("STATUS")
                .setFont(titleFont)
                .setFontSize(12)
                .setFontColor(ColorConstants.WHITE));
        right.add(new Paragraph(complaint.getStatus() != null ? complaint.getStatus().name() : "-")
                .setFont(titleFont)
                .setFontSize(16)
                .setFontColor(ColorConstants.WHITE));

        header.addCell(left);
        header.addCell(right);

        document.add(header);
        document.add(new Paragraph(" ").setMarginBottom(6));
    }

    private void addSummaryCards(Document document, Complaint complaint, ComplaintAssignment assignment, AIAnalysis analysis, RoleType role, PdfFont boldFont) {
        Table cards = new Table(UnitValue.createPercentArray(new float[]{25, 25, 25, 25}))
                .useAllAvailableWidth();

        addCard(cards, "Priority", complaint.getPriority() != null ? complaint.getPriority().name() : "-", boldFont);
        addCard(cards, "Department", complaint.getDepartment() != null ? complaint.getDepartment().getName() : "-", boldFont);
        addCard(cards, "Assigned Officer", assignment != null && assignment.getOfficer() != null
                ? assignment.getOfficer().getFirstName() + " " + assignment.getOfficer().getLastName()
                : "Not Assigned", boldFont);
        addCard(cards, "AI Fraud", analysis != null && analysis.getFraudLevel() != null ? analysis.getFraudLevel() : "-", boldFont);

        document.add(cards);
        document.add(new Paragraph(" ").setMarginBottom(4));
    }

    private void addCard(Table cards, String label, String value, PdfFont boldFont) {
        Cell cell = new Cell()
                .setPadding(12)
                .setBorder(new SolidBorder(ColorConstants.BLACK, 1))
                .setBackgroundColor(ColorConstants.WHITE);

        cell.add(new Paragraph(label)
                .setFont(boldFont)
                .setFontSize(9)
                .setFontColor(ColorConstants.GRAY)
                .setMarginBottom(4));

        cell.add(new Paragraph(value)
                .setFont(boldFont)
                .setFontSize(12)
                .setFontColor(ColorConstants.BLACK));

        cards.addCell(cell);
    }

    private void addSectionTitle(Document document, String title, PdfFont titleFont) {
        document.add(new Paragraph(title)
                .setFont(titleFont)
                .setFontSize(14)
                .setMarginTop(8)
                .setMarginBottom(6));
    }

    private void addComplaintDetailsTable(Document document, Complaint complaint, PdfFont regularFont, RoleType role) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{34, 66}))
                .useAllAvailableWidth();

        addRow(table, "Title", complaint.getTitle(), regularFont);
        addRow(table, "Description", complaint.getDescription(), regularFont);
        addRow(table, "OCR Text", complaint.getOcrText(), regularFont);
        addRow(table, "Category", complaint.getCategory() != null ? complaint.getCategory().name() : "-", regularFont);
        addRow(table, "Status", complaint.getStatus() != null ? complaint.getStatus().name() : "-", regularFont);
        addRow(table, "Priority", complaint.getPriority() != null ? complaint.getPriority().name() : "-", regularFont);
        addRow(table, "Citizen", complaint.getUser() != null
                ? complaint.getUser().getFirstName() + " " + complaint.getUser().getLastName()
                : "-", regularFont);
        addRow(table, "Location Hint", complaint.getLocationHint(), regularFont);
        addRow(table, "Latitude", complaint.getLatitude() != null ? complaint.getLatitude().toString() : "-", regularFont);
        addRow(table, "Longitude", complaint.getLongitude() != null ? complaint.getLongitude().toString() : "-", regularFont);
        addRow(table, "Attachments Count",
                complaint.getComplaintFiles() != null ? String.valueOf(complaint.getComplaintFiles().size()) : "0",
                regularFont);

        if (role == RoleType.SUPER_ADMIN || role == RoleType.DEPARTMENT_ADMIN) {
            addRow(table, "Created At", complaint.getCreatedAt() != null ? complaint.getCreatedAt().toString() : "-", regularFont);
            addRow(table, "Updated At", complaint.getUpdatedAt() != null ? complaint.getUpdatedAt().toString() : "-", regularFont);
        }

        document.add(table);
    }

    private void addAiAnalysisTable(Document document, AIAnalysis analysis, PdfFont regularFont, RoleType role) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{34, 66}))
                .useAllAvailableWidth();

        addRow(table, "Predicted Category", analysis != null ? analysis.getPredictedCategory() : "-", regularFont);
        addRow(table, "Predicted Priority", analysis != null ? analysis.getPredictedPriority() : "-", regularFont);
        addRow(table, "Sentiment Score",
                analysis != null && analysis.getSentimentScore() != null ? analysis.getSentimentScore().toString() : "-",
                regularFont);
        addRow(table, "Image Verified",
                analysis != null && analysis.getImageVerified() != null ? analysis.getImageVerified().toString() : "-",
                regularFont);
        addRow(table, "Confidence Score",
                analysis != null && analysis.getConfidenceScore() != null ? analysis.getConfidenceScore().toString() : "-",
                regularFont);

        if (role == RoleType.OFFICER || role == RoleType.DEPARTMENT_ADMIN || role == RoleType.SUPER_ADMIN) {
            addRow(table, "Fraud Score",
                    analysis != null && analysis.getFraudScore() != null ? analysis.getFraudScore().toString() : "-",
                    regularFont);
            addRow(table, "Fraud Level", analysis != null ? safe(analysis.getFraudLevel()) : "-", regularFont);
        }

        document.add(table);
    }

    private void addAssignmentTable(Document document, ComplaintAssignment assignment, PdfFont regularFont, RoleType role) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{34, 66}))
                .useAllAvailableWidth();

        addRow(table, "Assignment Type",
                assignment != null && assignment.getAssignmentType() != null ? assignment.getAssignmentType().name() : "-",
                regularFont);

        addRow(table, "Assignment Status",
                assignment != null && assignment.getAssignmentStatus() != null ? assignment.getAssignmentStatus().name() : "-",
                regularFont);

        addRow(table, "Officer",
                assignment != null && assignment.getOfficer() != null
                        ? assignment.getOfficer().getFirstName() + " " + assignment.getOfficer().getLastName()
                        : "-",
                regularFont);

        if (role == RoleType.OFFICER || role == RoleType.DEPARTMENT_ADMIN || role == RoleType.SUPER_ADMIN) {
            addRow(table, "Assigned By",
                    assignment != null && assignment.getAssignedBy() != null
                            ? assignment.getAssignedBy().getFirstName() + " " + assignment.getAssignedBy().getLastName()
                            : "-",
                    regularFont);
            addRow(table, "Match Score",
                    assignment != null && assignment.getMatchScore() != null ? assignment.getMatchScore().toString() : "-",
                    regularFont);
            addRow(table, "Routing Reason",
                    assignment != null ? safe(assignment.getRoutingReason()) : "-",
                    regularFont);
            addRow(table, "Remarks",
                    assignment != null ? safe(assignment.getRemarks()) : "-",
                    regularFont);
            addRow(table, "Due At",
                    assignment != null && assignment.getDueAt() != null ? assignment.getDueAt().toString() : "-",
                    regularFont);
            addRow(table, "Accepted At",
                    assignment != null && assignment.getAcceptedAt() != null ? assignment.getAcceptedAt().toString() : "-",
                    regularFont);
            addRow(table, "Closed At",
                    assignment != null && assignment.getClosedAt() != null ? assignment.getClosedAt().toString() : "-",
                    regularFont);
        }

        document.add(table);
    }

    private void addStatusHistoryTable(Document document, List<ComplaintStatusHistory> history, PdfFont regularFont, RoleType role) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{18, 18, 24, 40}))
                .useAllAvailableWidth();

        table.addHeaderCell(headerCell("Date"));
        table.addHeaderCell(headerCell("Status"));
        table.addHeaderCell(headerCell("Updated By"));
        table.addHeaderCell(headerCell("Remarks / Proof"));

        if (history == null || history.isEmpty()) {
            table.addCell(bodyCell("-", regularFont));
            table.addCell(bodyCell("-", regularFont));
            table.addCell(bodyCell("-", regularFont));
            table.addCell(bodyCell("No history available", regularFont));
            document.add(table);
            return;
        }

        List<ComplaintStatusHistory> ordered = history.stream()
                .sorted(Comparator.comparing(ComplaintStatusHistory::getCreatedAt))
                .toList();

        for (ComplaintStatusHistory item : ordered) {
            table.addCell(bodyCell(item.getCreatedAt() != null ? item.getCreatedAt().toString() : "-", regularFont));
            table.addCell(bodyCell(item.getStatus() != null ? item.getStatus().name() : "-", regularFont));
            table.addCell(bodyCell(item.getUpdatedBy() != null
                    ? item.getUpdatedBy().getFirstName() + " " + item.getUpdatedBy().getLastName()
                    : "-", regularFont));

            String proof = safe(item.getRemarks());
            if (item.getImageUrl() != null && !item.getImageUrl().isBlank()) {
                proof += "\nImage: " + item.getImageUrl();
            }
            if (item.getImagePublicId() != null && !item.getImagePublicId().isBlank()) {
                proof += "\nPublic ID: " + item.getImagePublicId();
            }
            table.addCell(bodyCell(proof.trim(), regularFont));
        }

        document.add(table);
    }

    private void addRoleSpecificNotes(Document document, Complaint complaint, ComplaintAssignment assignment, AIAnalysis analysis, RoleType role, PdfFont regularFont) {
        document.add(new Paragraph(" ").setMarginTop(8));

        String note;
        switch (role) {
            case CITIZEN -> note = "This report shows your complaint progress, AI summary, and status timeline.";
            case OFFICER -> note = "This report includes assignment and workflow details for field action.";
            case DEPARTMENT_ADMIN -> note = "This report includes department-level routing and operational details.";
            case SUPER_ADMIN ->
                    note = "This report contains full complaint intelligence, assignment, and analytics data.";
            default -> note = "Complaint report generated by the system.";
        }

        document.add(new Paragraph("Report Notes")
                .setFontSize(12)
                .setBold()
                .setMarginBottom(4));

        document.add(new Paragraph(note)
                .setFont(regularFont)
                .setFontSize(10)
                .setFontColor(ColorConstants.DARK_GRAY));

        document.add(new Paragraph("Generated by Complaint Management System")
                .setFontSize(9)
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontColor(ColorConstants.GRAY));
    }

    private void addFooter(Document document, PdfFont titleFont) {
        document.add(new Paragraph(" ")
                .setMarginTop(8));
    }

    private Cell headerCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold().setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(ColorConstants.BLACK)
                .setPadding(6);
    }

    private Cell bodyCell(String text, PdfFont regularFont) {
        return new Cell()
                .add(new Paragraph(safe(text)).setFont(regularFont).setFontSize(9))
                .setPadding(6);
    }

    private void addRow(Table table, String label, String value, PdfFont regularFont) {
        table.addCell(new Cell()
                .add(new Paragraph(label).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setPadding(6));

        table.addCell(new Cell()
                .add(new Paragraph(safe(value)).setFont(regularFont).setFontSize(9))
                .setPadding(6));
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

//    private RoleType resolvePrimaryRole(User user) {
//        Set<RoleType> roles = user.getRole();
//        if (roles == null || roles.isEmpty()) {
//            return RoleType.USER;
//        }
//        if (roles.contains(RoleType.SUPER_ADMIN)) return RoleType.SUPER_ADMIN;
//        if (roles.contains(RoleType.DEPARTMENT_ADMIN)) return RoleType.DEPARTMENT_ADMIN;
//        if (roles.contains(RoleType.OFFICER)) return RoleType.OFFICER;
//        if (roles.contains(RoleType.CITIZEN)) return RoleType.CITIZEN;
//        return roles.iterator().next();
//    }

    private void validateAccess(RoleType role, User viewer, Complaint complaint, ComplaintAssignment assignment) {
        if (role == RoleType.SUPER_ADMIN) {
            return;
        }

        if (role == RoleType.CITIZEN) {
            if (complaint.getUser() == null || !complaint.getUser().getId().equals(viewer.getId())) {
                throw new RuntimeException("You are not allowed to access this complaint report");
            }
            return;
        }

        if (role == RoleType.OFFICER) {
            if (assignment == null || assignment.getOfficer() == null || !assignment.getOfficer().getId().equals(viewer.getId())) {
                throw new RuntimeException("You are not allowed to access this complaint report");
            }
            return;
        }

        if (role == RoleType.DEPARTMENT_ADMIN) {
            if (viewer.getDepartment() == null || complaint.getDepartment() == null) {
                throw new RuntimeException("Department access denied");
            }
            if (!viewer.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                throw new RuntimeException("You are not allowed to access this complaint report");
            }
        }
    }
}