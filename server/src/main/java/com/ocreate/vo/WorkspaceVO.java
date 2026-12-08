package com.ocreate.vo;

import com.ocreate.entity.Workspace;
import lombok.Data;

@Data
public class WorkspaceVO {

    private Long id;
    private String name;
    private String type;
    private String planCode;
    private String role;
    private Long storageUsed;
    private Long storageLimit;
    private Long worldCount;

    public static WorkspaceVO from(Workspace workspace, String role, long worldCount) {
        WorkspaceVO vo = new WorkspaceVO();
        vo.setId(workspace.getId());
        vo.setName(workspace.getName());
        vo.setType(workspace.getType());
        vo.setPlanCode(workspace.getPlanCode());
        vo.setRole(role);
        vo.setStorageUsed(workspace.getStorageUsed());
        vo.setStorageLimit(workspace.getStorageLimit());
        vo.setWorldCount(worldCount);
        return vo;
    }
}
