package com.ocreate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {

    /**
     * 邮箱或手机号。用户端使用；管理端仍使用 email 字段。
     */
    @Size(max = 128, message = "账号过长")
    private String account;

    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱过长")
    private String email;

    @NotBlank(message = "密码不能为空")
    private String password;
}
