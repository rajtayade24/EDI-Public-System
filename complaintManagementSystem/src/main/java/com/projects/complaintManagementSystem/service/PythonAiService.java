package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.AiAnalyzeRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiAnalysisResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiRetrainJobResponse;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.exceptions.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PythonAiService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    private final RestTemplate restTemplate;

    @Value("${python.ai.base-url}")
    private String pythonBaseUrl;

    @Value("${python.ai.internal-token:}")
    private String internalToken;

    public AiAnalysisResponse analyzeComplaint(
            String complaintText,
            MultipartFile image,
            Double latitude,
            Double longitude,
            String locationHint
    ) throws IOException {
        AiAnalyzeRequest req = AiAnalyzeRequest.builder()
                .requestId(UUID.randomUUID().toString())
                .complaintText(complaintText)
                .latitude(latitude)
                .longitude(longitude)
                .locationHint(locationHint)
                .build();
        return analyzeComplaint(req, image);
    }

    public AiAnalysisResponse analyzeComplaint(
            AiAnalyzeRequest request,
            MultipartFile image
    ) throws IOException {
        if (request == null || request.getComplaintText() == null || request.getComplaintText().isBlank()) {
            throw new BadRequestException("complaint_text is required");
        }

        String requestId = (request.getRequestId() != null && !request.getRequestId().isBlank())
                ? request.getRequestId()
                : UUID.randomUUID().toString();

        String url = pythonBaseUrl + "/api/complaints/analyze";

        try {
            HttpHeaders headers = createInternalHeaders(requestId);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("request_id", requestId);
            body.add("complaint_text", request.getComplaintText());

            if (request.getLatitude() != null) {
                body.add("latitude", request.getLatitude());
            }
            if (request.getLongitude() != null) {
                body.add("longitude", request.getLongitude());
            }
            if (request.getLocationHint() != null && !request.getLocationHint().isBlank()) {
                body.add("location_hint", request.getLocationHint());
            }

            if (image != null && !image.isEmpty()) {
                if (image.getSize() > MAX_IMAGE_BYTES) {
                    throw new BadRequestException("File size must be less than 5MB");
                }

                String contentType = image.getContentType();
                if (contentType == null ||
                        !(contentType.equals("image/png")
                                || contentType.equals("image/jpeg")
                                || contentType.equals("image/jpg")
                                || contentType.equals("image/webp"))) {
                    throw new BadRequestException("Only PNG, JPG, JPEG, WEBP allowed");
                }

                ByteArrayResource resource = new ByteArrayResource(image.getBytes()) {
                    @Override
                    public String getFilename() {
                        return image.getOriginalFilename();
                    }
                };
                body.add("image", resource);
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<AiAnalysisResponse> response =
                    restTemplate.postForEntity(url, requestEntity, AiAnalysisResponse.class);

            AiAnalysisResponse payload = response.getBody();
            if (payload == null) {
                throw new ServiceUnavailableException("AI service returned an empty analysis response");
            }
            return payload;

        } catch (BadRequestException e) {
            throw e;
        } catch (ResourceAccessException e) {
            log.warn("AI service unreachable requestId={} errorType={}", requestId, e.getClass().getSimpleName());
            throw new ServiceUnavailableException("AI service is currently unavailable");
        } catch (HttpClientErrorException e) {
            int status = e.getStatusCode().value();
            if (status == 400 || status == 413) {
                log.warn("AI validation error requestId={} status={}", requestId, status);
                throw new BadRequestException("Complaint input could not be validated by AI service");
            }
            log.warn("AI service client error requestId={} status={}", requestId, status);
            throw new ServiceUnavailableException("AI service failed to analyze complaint");
        } catch (HttpServerErrorException e) {
            log.warn("AI service HTTP error requestId={} status={}", requestId, e.getStatusCode().value());
            throw new ServiceUnavailableException("AI service failed to analyze complaint");
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected AI client failure requestId={} errorType={}", requestId, e.getClass().getSimpleName());
            throw new ServiceUnavailableException("AI service is currently unavailable");
        }
    }

    public AiRetrainJobResponse triggerRetrainJob() {
        String requestId = UUID.randomUUID().toString();
        String url = pythonBaseUrl + "/api/train";
        try {
            HttpHeaders headers = createInternalHeaders(requestId);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<AiRetrainJobResponse> response =
                    restTemplate.exchange(url, HttpMethod.POST, entity, AiRetrainJobResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException.Forbidden e) {
            log.warn("AI retrain rejected as disabled requestId={}", requestId);
            throw new AccessDeniedException("Model retraining is disabled on the AI service");
        } catch (HttpClientErrorException.Conflict e) {
            log.warn("AI retrain conflict requestId={}", requestId);
            throw new IllegalStateException("Model retraining job is already in progress");
        } catch (ResourceAccessException | HttpServerErrorException | HttpClientErrorException e) {
            log.warn("AI retrain request failed requestId={} errorType={}", requestId, e.getClass().getSimpleName());
            throw new ServiceUnavailableException("AI service is currently unavailable");
        }
    }

    public AiRetrainJobResponse getRetrainJobStatus(String jobId) {
        if (jobId == null || jobId.isBlank() || !jobId.matches("^[A-Za-z0-9_-]{1,64}$")) {
            throw new BadRequestException("Invalid jobId");
        }
        String requestId = UUID.randomUUID().toString();
        String url = pythonBaseUrl + "/api/train/status/" + jobId;
        try {
            HttpHeaders headers = createInternalHeaders(requestId);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<AiRetrainJobResponse> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, AiRetrainJobResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Retrain job not found");
        } catch (HttpClientErrorException.Forbidden e) {
            throw new AccessDeniedException("Model retraining is disabled on the AI service");
        } catch (ResourceAccessException | HttpServerErrorException | HttpClientErrorException e) {
            log.warn("AI retrain status lookup failed requestId={} errorType={}", requestId, e.getClass().getSimpleName());
            throw new ServiceUnavailableException("AI service is currently unavailable");
        }
    }

    /**
     * Checks Python AI service readiness without exposing base URLs, hostnames, tokens, or internal errors.
     */
    public boolean checkHealth() {
        String requestId = UUID.randomUUID().toString();
        String url = pythonBaseUrl + "/ready";
        try {
            HttpHeaders headers = createInternalHeaders(requestId);
            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception ex) {
            log.debug("AI health check returned non-ready status requestId={} errorType={}",
                    requestId, ex.getClass().getSimpleName());
            return false;
        }
    }

    private HttpHeaders createInternalHeaders(String requestId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Request-Id", requestId);
        if (internalToken != null && !internalToken.isBlank()) {
            headers.set("X-Internal-Token", internalToken);
        }
        return headers;
    }
}
