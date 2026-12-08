package com.ocreate.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateMemberRoleRequest {

    @Pattern(regexp = "ADMIN|EDITOR|VIEWER", message = "角色不合法")
    private String role;
}
