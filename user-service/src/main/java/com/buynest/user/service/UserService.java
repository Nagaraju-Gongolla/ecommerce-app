package com.buynest.user.service;

import com.buynest.user.entity.User;
import com.buynest.user.entity.Address;
import com.buynest.user.repository.UserRepository;
import com.buynest.user.repository.AddressRepository;
import com.buynest.dto.user.UserRegistrationRequest;
import com.buynest.dto.user.UserResponse;
import com.buynest.dto.user.AddressRequest;
import com.buynest.dto.user.AddressResponse;
import com.buynest.dto.user.JwtResponse;
import com.buynest.dto.user.UserLoginRequest;
import com.buynest.exception.BadRequestException;
import com.buynest.exception.ResourceNotFoundException;
import com.buynest.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    /**
     * Register a new user
     */
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    /**
     * Authenticate user and generate JWT token
     */
    public JwtResponse login(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new BadRequestException("User account is disabled");
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getUserId());

        return JwtResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .expiresIn(3600)
                .build();
    }

    /**
     * Authenticate user and generate JWT token (alias for login)
     */
    public JwtResponse loginUser(UserLoginRequest request) {
        return login(request);
    }

    /**
     * Get user by ID
     */
    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return mapToUserResponse(user);
    }

    /**
     * Get user by email
     */
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return mapToUserResponse(user);
    }

    /**
     * Update user profile
     */
    @Transactional
    public UserResponse updateUser(String userId, UserRegistrationRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Check if email is being changed and if it's already taken
        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use: " + request.getEmail());
        }

        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getPhoneNumber());

        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    /**
     * Deactivate user account
     */
    @Transactional
    public void deactivateUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        user.setActive(false);
        userRepository.save(user);
    }

    /**
     * Activate user account
     */
    @Transactional
    public void activateUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        user.setActive(true);
        userRepository.save(user);
    }

    /**
     * Add address to user
     */
    @Transactional
    public AddressResponse addAddress(String userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Address address = Address.builder()
                .user(user)
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .addressType(request.getAddressType())
                .isDefault(request.isDefault())
                .build();

        // If this is set as default, unset other default addresses
        if (request.isDefault()) {
            List<Address> existingAddresses = addressRepository.findByUserUserId(userId);
            existingAddresses.forEach(addr -> {
                addr.setDefault(false);
                addressRepository.save(addr);
            });
        }

        Address savedAddress = addressRepository.save(address);
        return mapToAddressResponse(savedAddress);
    }

    /**
     * Get all addresses for a user
     */
    public List<AddressResponse> getUserAddresses(String userId) {
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        return addressRepository.findByUserUserId(userId).stream()
                .map(this::mapToAddressResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all addresses for a user (alias for getUserAddresses)
     */
    public List<AddressResponse> getAddresses(String userId) {
        return getUserAddresses(userId);
    }

    /**
     * Get address by ID
     */
    public AddressResponse getAddressById(String addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));
        return mapToAddressResponse(address);
    }

    /**
     * Update address
     */
    @Transactional
    public AddressResponse updateAddress(String addressId, AddressRequest request) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setAddressType(request.getAddressType());

        // If this is set as default, unset other default addresses
        if (request.isDefault()) {
            List<Address> existingAddresses = addressRepository.findByUserUserId(address.getUser().getUserId());
            existingAddresses.forEach(addr -> {
                if (!addr.getAddressId().equals(address.getAddressId())) {
                    addr.setDefault(false);
                    addressRepository.save(addr);
                }
            });
            address.setDefault(true);
        }

        Address updatedAddress = addressRepository.save(address);
        return mapToAddressResponse(updatedAddress);
    }

    /**
     * Delete address
     */
    @Transactional
    public void deleteAddress(String addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));
        addressRepository.delete(address);
    }

    /**
     * Delete address (with user validation)
     */
    @Transactional
    public void deleteAddress(String userId, String addressId) {
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        deleteAddress(addressId);
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String userId) {
        return userRepository.existsById(userId);
    }

    /**
     * Get User entity by ID (for internal use)
     */
    public User getUserEntityById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    // Helper methods for mapping entities to DTOs
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private AddressResponse mapToAddressResponse(Address address) {
        return AddressResponse.builder()
                .addressId(address.getAddressId())
                .userId(address.getUser().getUserId())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .addressType(address.getAddressType())
                .isDefault(address.isDefault())
                .build();
    }
}
