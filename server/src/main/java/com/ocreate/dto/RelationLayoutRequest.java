package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RelationLayoutRequest {

    @NotNull(message = "布局不能为空")
    @Size(max = 200, message = "布局节点过多")
    private Map<Long, NodePosition> positions;

    @Size(max = 200, message = "钉住节点过多")
    private List<Long> pinnedIds;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
