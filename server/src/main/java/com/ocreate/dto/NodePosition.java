package com.ocreate.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NodePosition {

    @NotNull(message = "x 坐标不能为空")
    private Double x;

    @NotNull(message = "y 坐标不能为空")
    private Double y;

    @NotNull(message = "z 坐标不能为空")
    private Double z;
}
