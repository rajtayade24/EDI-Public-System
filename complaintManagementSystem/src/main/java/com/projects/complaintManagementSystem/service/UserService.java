package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.CitizenProfileUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerDepartmentTransferRequest;
import com.projects.complaintManagementSystem.dto.response.address.AddressDto;
import com.projects.complaintManagementSystem.dto.request.CreateOfficerRequest;
import com.projects.complaintManagementSystem.dto.response.user.CitizenProfileResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserDto;
import com.projects.complaintManagementSystem.dto.request.CreateUserRequestDto;
import com.projects.complaintManagementSystem.dto.request.LoginRequest;
import com.projects.complaintManagementSystem.dto.response.auth.AuthResponse;
import com.projects.complaintManagementSystem.dto.response.user.OfficerResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
// import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;

public interface UserService {

    AuthResponse createUser(CreateUserRequestDto createUserDto);

    AuthResponse login(LoginRequest dto);

    AuthResponse me(Authentication authentication);

    CitizenProfileResponseDto getCitizenProfile();

    CitizenProfileResponseDto updateCitizenProfile(CitizenProfileUpdateRequest request);

    UserDto updateMyProfile(CitizenProfileUpdateRequest request);

    AddressDto addAddresses(AddressDto request);

    List<AddressDto> getAddresses();

    User getCurrentUser();

    Long getUserCount();

    Page<UserDto> getUsers(String search, Boolean active, Pageable pageable);

    UserDto getUserById(Long id);

    Page<OfficerResponseDto> getAllOfficers(
            String search,
            Long departmentId,
            AccountStatusType accountStatus,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    Page<OfficerResponseDto> getOfficersOfCurrentAdminDepartment(
            String search,
            AccountStatusType accountStatus,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    OfficerResponseDto getOfficerById(Long officerId);

    ResponseEntity<AuthResponse> handleOAuth2LoginRequest(OAuth2User oAuth2User, String registrationId);

    OfficerResponseDto createOfficer(CreateOfficerRequest request);

    UserDto updateUserAccountStatus(Long userId, AccountStatusUpdateRequest request);

    OfficerResponseDto updateOfficerAccountStatus(Long officerId, AccountStatusUpdateRequest request);

    OfficerResponseDto transferOfficerDepartment(Long officerId, OfficerDepartmentTransferRequest request);
}
