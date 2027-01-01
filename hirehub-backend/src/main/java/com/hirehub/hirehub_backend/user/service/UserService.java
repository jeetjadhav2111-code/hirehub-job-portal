
package com.hirehub.hirehub_backend.user.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.exception.DuplicateResourceException;
import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.user.dto.RegisterUserRequest;
import com.hirehub.hirehub_backend.user.dto.UserResponse;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;



@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection: Spring provides these dependencies.
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new user.
    @Transactional
    public UserResponse createUser(RegisterUserRequest request) {

        // Prevent duplicate email registration.
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User();

        user.setFullName(request.fullName());
        user.setEmail(request.email());

        // Store the password securely using BCrypt.
        user.setPassword(passwordEncoder.encode(request.password()));

        // Never allow public registration with ADMIN privileges.
        user.setRole("JOB_SEEKER");
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // Get a user by ID.
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User not found with ID: " + id));

        return mapToResponse(user);
    }

    // Get all registered users.
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
 // ADMIN: Enable or disable a user account.
 // Disabled users should not be allowed to log in.
 @Transactional
 public UserResponse updateUserStatus(Long id, boolean enabled) {

     User user = userRepository.findById(id)
             .orElseThrow(() ->
                 new ResourceNotFoundException("User not found with ID: " + id));

     user.setEnabled(enabled);

     User updatedUser = userRepository.save(user);

     return mapToResponse(updatedUser);
 }
 
 
 
//ADMIN: Change a user's role.
//Only the three supported roles are allowed.
@Transactional
public UserResponse updateUserRole(Long id, String role) {

  // Validate the requested role.
  if (!role.equals("JOB_SEEKER")
          && !role.equals("RECRUITER")
          && !role.equals("ADMIN")) {
      throw new IllegalArgumentException("Invalid user role");
  }

  // Find the user by ID.
  User user = userRepository.findById(id)
          .orElseThrow(() ->
              new ResourceNotFoundException(
                  "User not found with ID: " + id));

  // Update the user's role.
  user.setRole(role);

  // Save changes.
  User updatedUser = userRepository.save(user);

  return mapToResponse(updatedUser);
}


//ADMIN: Soft delete a user account.
//Preserve database records but prevent the user from logging in.
@Transactional
public void deleteUser(Long id) {

 User user = userRepository.findById(id)
         .orElseThrow(() ->
             new ResourceNotFoundException(
                 "User not found with ID: " + id));

 // Disable the account instead of permanently deleting it.
 user.setEnabled(false);

 userRepository.save(user);
}
 
 

    // Convert User entity into response DTO.
    // This prevents the password hash from being exposed in API responses.
    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
