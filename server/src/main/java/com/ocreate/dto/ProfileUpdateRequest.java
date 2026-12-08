package com.ocreate.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @Size(max = 32, message = "昵称最长 32 个字符")
    private String nickname;

    @Size(max = 255, message = "头像地址过长")
    private String avatarUrl;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "主题色需为 #RRGGBB 格式")
    private String themeColor;

    @Size(max = 255, message = "主页背景地址过长")
    private String homeBackground;
}
