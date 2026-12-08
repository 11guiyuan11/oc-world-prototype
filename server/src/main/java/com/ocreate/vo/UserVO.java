package com.ocreate.vo;

import com.ocreate.entity.SysUser;
import lombok.Data;

@Data
public class UserVO {

    private Long id;
    private String email;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private String themeColor;
    private String homeBackground;
    private String role;

    public static UserVO from(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setThemeColor(user.getThemeColor());
        vo.setHomeBackground(user.getHomeBackground());
        vo.setRole(user.getRole());
        return vo;
    }
}
