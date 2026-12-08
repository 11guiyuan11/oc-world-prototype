package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateOrderRequest {

    @NotBlank(message = "商品类型不能为空")
    @Pattern(regexp = "PLAN|CREDIT_PACK", message = "商品类型不合法")
    private String itemType;

    @NotBlank(message = "商品编码不能为空")
    @Size(max = 40, message = "商品编码过长")
    private String itemCode;
}
