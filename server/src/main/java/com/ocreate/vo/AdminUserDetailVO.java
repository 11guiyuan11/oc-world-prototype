package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AdminUserDetailVO {

    private AdminUserVO user;

    private List<WorkspaceVO> workspaces;
}
