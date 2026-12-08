package com.ocreate.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

@Data
public class MapPoint {

    @DecimalMin(value = "0", message = "x 坐标不能小于 0")
    @DecimalMax(value = "1", message = "x 坐标不能大于 1")
    private Double x;

    @DecimalMin(value = "0", message = "y 坐标不能小于 0")
    @DecimalMax(value = "1", message = "y 坐标不能大于 1")
    private Double y;

    public MapPoint() {
    }

    public MapPoint(Double x, Double y) {
        this.x = x;
        this.y = y;
    }
}
