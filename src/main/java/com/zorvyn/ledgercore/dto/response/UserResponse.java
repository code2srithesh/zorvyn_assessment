package com.zorvyn.ledgercore.dto.response;

import com.zorvyn.ledgercore.entity.Role;
import com.zorvyn.ledgercore.entity.UserStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}