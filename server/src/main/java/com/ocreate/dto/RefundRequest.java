package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RefundRequest {

    @NotBlank(message = "退款原因不能为空")
    @Size(max = 200, message = "退款原因过长")
    private String reason;
}
