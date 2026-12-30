package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.CitizenCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintCreateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintEscalationRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintPriorityUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.UpdateComplaintStatusRequest;
import com.projects.complaintManagementSystem.dto.response.*;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.DepartmentAdminComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.OfficerComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.SuperAdminComplaintResponse;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ComplaintService {

    CitizenComplaintResponse analyzeComplaint(
            ComplaintCreateRequest request,
            MultipartFile image) throws IOException;

    CitizenComplaintResponse analyzeComplaint(
            String complaintText,
            MultipartFile image,
            Double latitude,
            Double longitude,
            String locationHint) throws IOException;

    Page<SuperAdminComplaintResponse> getAllComplaints(
            String search,
            PriorityType priority,
            ComplaintStatusType status,
            AssignmentStatusType assignmentStatus,
            int page,
            int size,
            String sortBy,
            String sortDir);

    List<CitizenComplaintResponse> getMyComplaints();

    PagedResponse<CitizenComplaintResponse> getMyComplaintsPaged(
            String search,
            ComplaintStatusType status,
            PriorityType priority,
            ComplaintCategoryType category,
            int page,
            int size,
            String sortBy,
            String sortDir);

    List<CitizenTimelineEventDto> getCitizenTimeline(String complaintId);

    List<ComplaintCommentResponseDto> getCitizenComments(String complaintId);

    ComplaintCommentResponseDto addCitizenComment(String complaintId, CitizenCommentCreateRequest request);

    List<ComplaintFileResponseDto> getCitizenAttachments(String complaintId);

    ComplaintFileResponseDto addCitizenAttachment(String complaintId, MultipartFile file);

    Page<SuperAdminComplaintResponse> getComplaintsAssignedToSuperAdmin(String search,
                                                                        PriorityType priority,
                                                                        ComplaintStatusType complaintStatus,
                                                                        AssignmentStatusType assignmentStatus,
                                                                        int page,
                                                                        int size,
                                                                        String sortBy,
                                                                        String sortDir);

    List<ComplaintStatusHistoryResponse> getComplaintHistory(String complaintId);

    OfficerComplaintResponse updateComplaintStatusForOfficer(String complaintId, UpdateComplaintStatusRequest request);

    OfficerComplaintResponse updateComplaintStatusForOfficer(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile image);

    DepartmentAdminComplaintResponse updateComplaintStatusForAdmin(String complaintId, UpdateComplaintStatusRequest request);

    DepartmentAdminComplaintResponse updateComplaintStatusForAdmin(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile image);

    Page<DepartmentAdminComplaintResponse> getComplaintsOfCurrentUserDepartment(String search, PriorityType priority,
                                                                                ComplaintStatusType status, int page, int size, String sortBy, String sortDir);

    Page<DepartmentAdminComplaintResponse> getComplaintsOfCurrentUserDepartment(
            String search,
            PriorityType priority,
            ComplaintStatusType status,
            ComplaintCategoryType category,
            Long officerId,
            Boolean assigned,
            Boolean overdue,
            int page,
            int size,
            String sortBy,
            String sortDir);

    DepartmentAdminComplaintResponse updateComplaintPriority(
            String complaintId,
            ComplaintPriorityUpdateRequest request);

    EscalationResponseDto escalateComplaint(
            String complaintId,
            ComplaintEscalationRequest request);

    List<ComplaintCommentResponseDto> getOfficerComments(String complaintId);

    ComplaintCommentResponseDto addOfficerComment(
            String complaintId,
            OfficerCommentCreateRequest request);

    Page<DepartmentAdminComplaintResponse> getComplaintsAssignedToDepartmentAdmin(String search, PriorityType priority, ComplaintStatusType status, AssignmentStatusType assignmentStatus, int page, int size, String sortBy, String sortDir);

    Page<OfficerComplaintResponse> getComplaintsAssignedToOfficer(String search, PriorityType priority, ComplaintStatusType status, AssignmentStatusType assignmentStatus, int page, int size, String sortBy, String sortDir);

    SuperAdminComplaintResponse getComplaintByComplaintIdForSuperAdmin(String complaintId);

    DepartmentAdminComplaintResponse getComplaintByComplaintIdForDepartmentAdmin(String complaintId);

    CitizenComplaintResponse getComplaintByComplaintIdForCitizen(String complaintId);

    List<SuperAdminComplaintResponse> getComplaintsByDepartment(Long departmentId);

    List<SuperAdminComplaintResponse> getComplaintsByStatus(String status);

    SuperAdminComplaintResponse updateComplaintStatusForSuperAdmin(
            String complaintId,
            UpdateComplaintStatusRequest request);


    void deleteComplaintByComplaintId(String complaintId);

    OfficerComplaintResponse getComplaintsAssignedToOfficerById(String complaintId);

    ComplaintTrackingResponse getComplaintTrackingDetailsForCitizen(String complaintId);

}