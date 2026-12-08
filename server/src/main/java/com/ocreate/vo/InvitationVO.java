package com.ocreate.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InvitationVO {

    private String email;
    private String role;
    private String inviteToken;
    private String invitePath;
    private LocalDateTime expiresAt;
}
