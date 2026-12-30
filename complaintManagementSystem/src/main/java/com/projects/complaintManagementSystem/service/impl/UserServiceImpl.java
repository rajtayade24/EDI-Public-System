package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.CitizenAddressUpdateDto;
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
import com.projects.complaintManagementSystem.entity.Address;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.OfficerProfile;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.*;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.AddressRepository;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.specification.UserSpecification;
import com.projects.complaintManagementSystem.util.PageableSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final AuthUtil authUtil;
    private final AppConfig appConfig;
    private final AddressRepository addressRepository;
    private final DepartmentRepository departmentRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final AuditLogService auditLogService;

    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse createUser(CreateUserRequestDto createUserDto) {
        if (userRepository.existsByEmail(createUserDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (userRepository.existsByMobile(createUserDto.getMobile())) {
            throw new RuntimeException("Mobile number already exists");
        }

        User user = modelMapper.map(createUserDto, User.class);
        user.setRole(RoleType.CITIZEN); // default role
//        user.setAccountStatusType(AccountStatusType.PENDING);
        user.setAccountStatusType(AccountStatusType.ACTIVE);

        user.setMobile(normalizeMobile(createUserDto.getMobile()));

        // Encrypt password
        user.setPassword(appConfig.passwordEncoder().encode(createUserDto.getPassword()));

        List<Address> addresses = new ArrayList<>();

        if (createUserDto.getAddresses() != null) {
            for (AddressDto aDto : createUserDto.getAddresses()) {
                Address addr = modelMapper.map(aDto, Address.class);
                addr.setUser(user);
                addresses.add(addr);
            }
        }

        user.setAddresses(addresses);

        // TODO: Save the user in DB using service/repo
        userRepository.save(user);

        auditLogService.logAudit(
                user,
                ActionType.CREATE,
                EntityNameType.USER,
                user.getId(),
                null,
                user.getEmail(),
                "User registered"
        );

        // Convert User to UserDto (response)
        UserDto responseUser = modelMapper.map(user, UserDto.class);

        String token = authUtil.generateToken(user);

        return AuthResponse.builder()
                .user(responseUser)
                .token(token)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest dto) {
        String identifier;
        if (dto.getIdentifier().contains("@")) {
            identifier = dto.getIdentifier().trim();
        } else {
            identifier = normalizeMobile(dto.getIdentifier());
        }


        User user = userRepository
                .findByEmailOrMobile(identifier, identifier)
                .orElseThrow(
                        () -> new UsernameNotFoundException("User not found with identifier: " + identifier));

//        if (user.getAccountStatusType() != AccountStatusType.ACTIVE) {
//            throw new RuntimeException("Account not verified. Please verify mobile/email.");
//        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, dto.getPassword()));

            // Step 3: Retrieve authenticated principal
            User authenticatedUser = (User) authentication.getPrincipal();

            UserDto userDto = modelMapper.map(authenticatedUser, UserDto.class);

            String token = authUtil.generateToken(authenticatedUser);

            auditLogService.logAudit(
                    user,
                    ActionType.LOGIN,
                    EntityNameType.USER,
                    user.getId(),
                    null,
                    "SUCCESS",
                    "User logged in"
            );

            return AuthResponse.builder()
                    .user(userDto)
                    .token(token)
                    .build();

        } catch (AuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("An unexpected error occurred during login", ex);
        }
    }

    @Transactional
    @Override
    public AuthResponse me(Authentication authentication) {

        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }

        User principalUser = (User) authentication.getPrincipal();
        Long userId = principalUser.getId();

        User user = userRepository.findByIdWithAddresses(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        auditLogService.logAudit(
                user,
                ActionType.LOGIN,
                EntityNameType.USER,
                user.getId(),
                null,
                "SUCCESS",
                "User session verified"
        );

        UserDto userDto = modelMapper.map(user, UserDto.class);

        return AuthResponse.builder()
                .user(userDto)
                .token(null)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CitizenProfileResponseDto getCitizenProfile() {
        User currentUser = getCurrentUser();
        User hydrated = userRepository.findByIdWithAddresses(currentUser.getId())
                .orElse(currentUser);
        return toCitizenProfileResponse(hydrated);
    }

    @Override
    @Transactional
    public CitizenProfileResponseDto updateCitizenProfile(CitizenProfileUpdateRequest request) {
        User saved = applyProfileAllowlist(getCurrentUser(), request);
        return toCitizenProfileResponse(saved);
    }

    @Override
    @Transactional
    public UserDto updateMyProfile(CitizenProfileUpdateRequest request) {
        User saved = applyProfileAllowlist(getCurrentUser(), request);
        return modelMapper.map(saved, UserDto.class);
    }

    private User applyProfileAllowlist(User currentUser, CitizenProfileUpdateRequest request) {
        if (request == null) {
            throw new BadRequestException("Profile update payload is required");
        }
        User user = userRepository.findByIdWithAddresses(currentUser.getId())
                .orElse(currentUser);

        String normalizedMobile = request.getMobile().trim();
        if (!normalizedMobile.equals(user.getMobile())) {
            if (userRepository.existsByMobileAndIdNot(normalizedMobile, user.getId())) {
                throw new IllegalStateException("Mobile number is already registered to another account");
            }
            user.setMobile(normalizedMobile);
            user.setMobileVerified(false);
        }

        user.setFirstName(request.getFirstName().trim());
        user.setMiddleName(request.getMiddleName() != null && !request.getMiddleName().isBlank()
                ? request.getMiddleName().trim()
                : null);
        user.setLastName(request.getLastName().trim());

        if (request.getAddresses() != null) {
            if (user.getAddresses() == null) {
                user.setAddresses(new ArrayList<>());
            } else {
                user.getAddresses().clear();
            }
            for (CitizenAddressUpdateDto addrDto : request.getAddresses()) {
                if (addrDto == null || addrDto.isAllBlank()) {
                    continue;
                }
                Address address = Address.builder()
                        .line1(addrDto.getLine1().trim())
                        .line2(addrDto.getLine2() != null && !addrDto.getLine2().isBlank()
                                ? addrDto.getLine2().trim()
                                : null)
                        .city(addrDto.getCity().trim())
                        .state(addrDto.getState().trim())
                        .pincode(addrDto.getPincode().trim())
                        .country(addrDto.getCountry() != null && !addrDto.getCountry().isBlank()
                                ? addrDto.getCountry().trim()
                                : "INDIA")
                        .user(user)
                        .build();
                user.getAddresses().add(address);
            }
        }

        User saved = userRepository.save(user);
        auditLogService.logAudit(
                saved,
                ActionType.UPDATE,
                EntityNameType.USER,
                saved.getId(),
                null,
                "PROFILE_UPDATED",
                "User updated allowlisted profile fields"
        );
        return saved;
    }

    private CitizenProfileResponseDto toCitizenProfileResponse(User user) {
        List<AddressDto> addresses = user.getAddresses() == null
                ? List.of()
                : user.getAddresses().stream()
                .map(addr -> AddressDto.builder()
                        .line1(addr.getLine1())
                        .line2(addr.getLine2())
                        .city(addr.getCity())
                        .state(addr.getState())
                        .pincode(addr.getPincode())
                        .country(addr.getCountry())
                        .build())
                .toList();

        return CitizenProfileResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .accountStatusType(user.getAccountStatusType())
                .emailVerified(user.isEmailVerified())
                .mobileVerified(user.isMobileVerified())
                .addresses(addresses)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }


//    auditLogService.logAction(
//    user,
//    ActionType.LOGOUT,
//    EntityNameType.USER,
//            user.getId(),
//            null,
//            null,
//            "User logged out",
//            request.getRemoteAddr(),
//            request.getHeader("User-Agent")
//            );


    @Override
    @Transactional
    public ResponseEntity<AuthResponse> handleOAuth2LoginRequest(OAuth2User oAuth2User, String registrationId) {
        /// fetch providerType and providerId
        /// find user with above providerType and providerId
        /// if the user has an account -> LOGIN
        /// otherwise, first signup and then login

        AuthProviderType providerType = authUtil.getProviderTypeFromRegistrationId(registrationId);
        String providerId = authUtil.determineProviderIdFromOAuth2User(oAuth2User, registrationId);

        String email = oAuth2User.getAttribute("email");
        String firstName = oAuth2User.getAttribute("given_name");
        String lastName = oAuth2User.getAttribute("family_name");
        String fullName = oAuth2User.getAttribute("name");

        User user = userRepository.findByProviderIdAndProviderType(providerId, providerType)
                .orElseGet(() -> {
                    if (email != null) {
                        return (User) userRepository.findByEmail(email).orElse(null);
                    }
                    return null;
                });

        if (user == null) {
            user = new User();
            user.setProviderId(providerId);
            user.setProviderType(providerType);
            user.setEmail(email != null ? email : providerId + "@oauth.local");
            user.setFirstName(firstName != null ? firstName : (fullName != null ? fullName.split(" ")[0] : "User"));
            user.setLastName(lastName != null ? lastName : (fullName != null && fullName.contains(" ") ? fullName.split(" ", 2)[1] : "Google"));
            user.setRole(RoleType.CITIZEN);
            user.setAccountStatusType(AccountStatusType.ACTIVE);
            user.setEmailVerified(email != null);
            user.setMobileVerified(false);

            // Best fix: make password/mobile nullable for OAuth users.
            // Temporary workaround only if you keep NOT NULL constraints:
            user.setMobile(UUID.randomUUID().toString().replace("-", "").substring(0, 10));
            user.setPassword(appConfig.passwordEncoder().encode(UUID.randomUUID().toString()));
            user = userRepository.save(user);
        } else {
            user.setProviderId(providerId);
            user.setProviderType(providerType);
            if (email != null && !email.isBlank()) {
                user.setEmail(email);
                user.setEmailVerified(true);
            }
            user.setAccountStatusType(AccountStatusType.ACTIVE);
            user = userRepository.save(user);
        }
        UserDto userDto = modelMapper.map(user, UserDto.class);
        String token = authUtil.generateToken(user);

        AuthResponse authResponse = AuthResponse.builder()
                .user(userDto)
                .token(token)
                .build();

        return ResponseEntity.ok(authResponse);
    }


    public OfficerResponseDto createOfficer(CreateOfficerRequest request) {
        return null;
    }

    @Override
    @Transactional
    public AddressDto addAddresses(AddressDto request) {
        User user = getCurrentUser();

        try {
            Address address = modelMapper.map(request, Address.class);
            address.setUser(user);

            Address saved = addressRepository.save(address);
            return modelMapper.map(saved, AddressDto.class);
        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occur during adding the address" + e);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<AddressDto> getAddresses() {
        User user = getCurrentUser();

        return user.getAddresses()
                .stream().map(address -> {
                    return modelMapper.map(address, AddressDto.class);
                }).toList();
    }

    @Override
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }
        if (auth.getPrincipal() instanceof User principalUser && principalUser.getId() != null) {
            return userRepository.findById(principalUser.getId())
                    .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));
        }
        String identifier = auth.getName();
        return userRepository.findByEmailOrMobile(identifier, identifier)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));
    }

    @Override
    public Long getUserCount() {
        return userRepository.count();
    }

    public Page<UserDto> getUsers(String search, Boolean active, Pageable pageable) {
        try {
            Page<User> usersPage = userRepository.findAll(
                    UserSpecification.combine(search, active),
                    pageable);
            return usersPage.map(user -> modelMapper.map(user, UserDto.class));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public Page<OfficerResponseDto> getAllOfficers(String search,
                                                   Long departmentId,
                                                   AccountStatusType accountStatus,
                                                   int page,
                                                   int size,
                                                   String sortBy,
                                                   String sortDir
    ) {
        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.OFFICER_SORT_FIELDS, "createdAt"
        );

        Specification<User> spec = (root, query, cb) -> cb.equal(root.get("role"), RoleType.OFFICER);

        if (search != null && !search.isBlank()) {
            String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), like),
                    cb.like(cb.lower(root.get("lastName")), like),
                    cb.like(cb.lower(root.get("email")), like),
                    cb.like(cb.lower(root.get("mobile")), like)
            ));
        }

        if (departmentId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId));
        }

        if (accountStatus != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("accountStatusType"), accountStatus));
        }

        return userRepository.findAll(spec, pageable)
                .map(this::buildOfficerResponse);
    }

    @Override
    @Transactional
    public Page<OfficerResponseDto> getOfficersOfCurrentAdminDepartment(String search,
                                                                        AccountStatusType accountStatus,
                                                                        int page,
                                                                        int size,
                                                                        String sortBy,
                                                                        String sortDir
    ) {
        User currentUser = getCurrentUser();

//        if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN) {
//            throw new AccessDeniedException("Only department admin can access this API");
//        }

        if (currentUser.getDepartment() == null || currentUser.getDepartment().getId() == null) {
            throw new RuntimeException("Department not found for current user");
        }

        Long departmentId = currentUser.getDepartment().getId();

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.OFFICER_SORT_FIELDS, "createdAt"
        );

        Specification<User> spec = (root, query, cb) -> cb.equal(root.get("role"), RoleType.OFFICER);
        spec = spec.and((root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId));
        spec = spec.and((root, query, cb) -> cb.isNotNull(root.get("officerProfile")));

        if (search != null && !search.isBlank()) {
            String like = "%" + search.toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), like),
                    cb.like(cb.lower(root.get("lastName")), like),
                    cb.like(cb.lower(root.get("email")), like),
                    cb.like(cb.lower(root.get("mobile")), like)
            ));
        }

        if (accountStatus != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("accountStatusType"), accountStatus));
        }

        return userRepository.findAll(spec, pageable)
                .map(this::buildOfficerResponse);
    }

    public OfficerResponseDto getOfficerById(Long officerId) {
        User currentUser = getCurrentUser();
        User officer = loadValidatedOfficer(officerId);

        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null
                    || officer.getDepartment() == null
                    || !currentUser.getDepartment().getId().equals(officer.getDepartment().getId())) {
                throw new AccessDeniedException("You can only view officers in your department");
            }
        } else if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Insufficient permissions to view officer details");
        }

        return buildOfficerResponse(officer);
    }

    @Override
    @Transactional
    public UserDto updateUserAccountStatus(Long userId, AccountStatusUpdateRequest request) {
        if (request == null || request.getStatus() == null) {
            throw new BadRequestException("status and reason are required");
        }
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can update user account status");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getId().equals(currentUser.getId()) && request.getStatus() != AccountStatusType.ACTIVE) {
            throw new IllegalStateException("Super admin cannot deactivate or block their own account");
        }

        AccountStatusType oldStatus = user.getAccountStatusType();
        if (oldStatus == request.getStatus()) {
            throw new IllegalStateException("User already has status " + request.getStatus().name());
        }

        user.setAccountStatusType(request.getStatus());
        User saved = userRepository.save(user);

        auditLogService.logAudit(
                currentUser,
                ActionType.UPDATE,
                EntityNameType.USER,
                saved.getId(),
                oldStatus != null ? oldStatus.name() : null,
                request.getStatus().name(),
                request.getReason().trim()
        );

        return modelMapper.map(saved, UserDto.class);
    }

    @Override
    @Transactional
    public OfficerResponseDto updateOfficerAccountStatus(Long officerId, AccountStatusUpdateRequest request) {
        if (request == null || request.getStatus() == null) {
            throw new BadRequestException("status and reason are required");
        }
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN && currentUser.getRole() != RoleType.DEPARTMENT_ADMIN) {
            throw new AccessDeniedException("Only super admin or department admin can update officer status");
        }

        User officer = loadValidatedOfficer(officerId);
        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null
                    || officer.getDepartment() == null
                    || !currentUser.getDepartment().getId().equals(officer.getDepartment().getId())) {
                throw new AccessDeniedException("Department admin can only update officers in their own department");
            }
        }

        AccountStatusType oldStatus = officer.getAccountStatusType();
        if (oldStatus == request.getStatus()) {
            throw new IllegalStateException("Officer already has status " + request.getStatus().name());
        }

        officer.setAccountStatusType(request.getStatus());
        User saved = userRepository.save(officer);

        auditLogService.logAudit(
                currentUser,
                ActionType.UPDATE,
                EntityNameType.USER,
                saved.getId(),
                oldStatus != null ? oldStatus.name() : null,
                request.getStatus().name(),
                request.getReason().trim()
        );

        return buildOfficerResponse(saved);
    }

    @Override
    @Transactional
    public OfficerResponseDto transferOfficerDepartment(Long officerId, OfficerDepartmentTransferRequest request) {
        if (request == null || request.getTargetDepartmentId() == null) {
            throw new BadRequestException("targetDepartmentId and reason are required");
        }
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can transfer officers across departments");
        }

        User officer = loadValidatedOfficer(officerId);
        Department targetDepartment = departmentRepository.findById(request.getTargetDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Target department not found"));

        Department oldDepartment = officer.getDepartment();
        if (oldDepartment != null && oldDepartment.getId().equals(targetDepartment.getId())) {
            throw new IllegalStateException("Officer is already assigned to the target department");
        }

        long activeAssignments = complaintAssignmentRepository.countByOfficer_IdAndActiveTrue(officer.getId());
        if (activeAssignments > 0) {
            throw new IllegalStateException(
                    "Cannot transfer officer while active complaint assignments exist; reassign active complaints first"
            );
        }

        officer.setDepartment(targetDepartment);
        User saved = userRepository.save(officer);

        auditLogService.logAudit(
                currentUser,
                ActionType.UPDATE,
                EntityNameType.USER,
                saved.getId(),
                oldDepartment != null ? oldDepartment.getName() : null,
                targetDepartment.getName(),
                request.getReason().trim()
        );

        return buildOfficerResponse(saved);
    }

    private User loadValidatedOfficer(Long officerId) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));
        if (officer.getRole() != RoleType.OFFICER || officer.getOfficerProfile() == null) {
            throw new ResourceNotFoundException("Officer not found");
        }
        return officer;
    }

    private OfficerResponseDto buildOfficerResponse(User user) {

        OfficerProfile officer = user.getOfficerProfile();

//        if (officer == null) {
//            throw new RuntimeException("Officer profile not found for user id: " + user.getId());
//        }

        return OfficerResponseDto.builder()
                .id(officer.getId())
                .name(officer.getName())
                .employeeId(officer.getEmployeeId())
                .officeMobile(officer.getOfficeMobile())
                .officialEmail(officer.getOfficialEmail())
                .officeAddress(officer.getOfficeAddress())
                .accessScope(officer.getAccessScope())
                .designation(officer.getDesignation())

                .joiningDate(officer.getJoiningDate())
                .lastLoginAt(officer.getLastLoginAt())

                .accountStatus(user.getAccountStatusType() != null ? user.getAccountStatusType().name() : null)
                .departmentName(user.getDepartment() != null ? user.getDepartment().getName() : null)
                .build();
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return modelMapper.map(user, UserDto.class);
    }

    private void add(Set<String> target, List<String> source, int limit) {
        if (source == null)
            return;

        for (String s : source) {
            if (s == null || s.isBlank())
                continue;

            target.add(s.trim());
            if (target.size() >= limit)
                break;
        }
    }

    public String normalizeMobile(String mobile) {
        if (mobile == null || mobile.isBlank()) return null;

        mobile = mobile.trim().replaceAll("\\s+", "");

        // remove +
        if (mobile.startsWith("+")) {
            mobile = mobile.substring(1);
        }

        // remove leading 0
        if (mobile.startsWith("0")) {
            mobile = mobile.substring(1);
        }

        // remove 91 if present
        if (mobile.startsWith("91") && mobile.length() == 12) {
            mobile = mobile.substring(2);
        }

        // validate Indian number
        if (!mobile.matches("^[6-9]\\d{9}$")) {
            throw new IllegalArgumentException("Invalid mobile number");
        }

        return "+91" + mobile;
    }

//    public String uploadImage(@Valid MultipartFile image) {
//        CloudUploadResult result = cloudService.upload(image);
//        return result.getImage();
//    }
}
