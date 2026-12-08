package com.ocreate.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TeamMemberVO {

    private Long userId;
    private String email;
    private String nickname;
    private String role;
    private LocalDateTime joinedAt;
}
