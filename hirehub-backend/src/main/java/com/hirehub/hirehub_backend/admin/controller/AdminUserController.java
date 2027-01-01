
package com.hirehub.hirehub_backend.admin.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirehub.hirehub_backend.user.dto.UserResponse;
import com.hirehub.hirehub_backend.user.service.UserService;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.hirehub.hirehub_backend.admin.dto.UpdateUserRoleRequest;


@RestController
@RequestMapping("/api/v1/admin/users")

// Only ADMIN users can access these endpoints.
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    // Constructor injection: Spring provides UserService.
    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN: Get all registered users.
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // ADMIN: Get a specific user by ID.
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    
    
 // ADMIN: Enable or disable a user's account.
 // enabled=true allows login; enabled=false blocks login.
 @PatchMapping("/{id}/status")
 public UserResponse updateUserStatus(
         @PathVariable Long id,
         @RequestParam boolean enabled) {

     return userService.updateUserStatus(id, enabled);
 }
 
//ADMIN: Change a user's role.
//@Valid checks the role using UpdateUserRoleRequest constraints.
@PatchMapping("/{id}/role")
public UserResponse updateUserRole(
      @PathVariable Long id,
      @Valid @RequestBody UpdateUserRoleRequest request) {

  return userService.updateUserRole(id, request.role());
}

//ADMIN: Soft delete a user account.
//The account is disabled, but historical records are preserved.
@DeleteMapping("/{id}")
public void deleteUser(@PathVariable Long id) {
 userService.deleteUser(id);
}
}
