package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AccountVO {

    private UserVO user;
    private String planCode;
    private EntitlementVO entitlement;
    private CreditVO credits;
    private Long storageUsed;
    private Long storageLimit;
    private Long workspaceCount;
    private Long worldCount;
    private Long characterCount;
    private List<WorkspaceVO> workspaces;
}
