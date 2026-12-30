package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.CitizenFeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.request.FeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;

import java.util.List;

public interface FeedbackService {

    FeedbackResponseDto submitFeedback(FeedbackRequestDto request);

    FeedbackResponseDto submitCitizenFeedback(String complaintId, CitizenFeedbackRequestDto request);

    FeedbackResponseDto getFeedbackByComplaint(Long complaintId);

    FeedbackResponseDto getCitizenFeedback(String complaintId);

    List<FeedbackResponseDto> getAllFeedbacks();
}