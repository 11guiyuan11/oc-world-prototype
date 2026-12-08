package com.ocreate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class AiTimelineDraftRequest {

    @NotNull(message = "世界观不能为空")
    private Long worldId;

    @Size(max = 1000, message = "创作提示最长 1000 个字符")
    private String prompt;

    private Long eraId;

    @Min(value = 0, message = "起始年份不能小于 0")
    private Integer fromYear;

    @Min(value = 0, message = "结束年份不能小于 0")
    private Integer toYear;

    private List<Long> characterIds;

    @Size(max = 24, message = "语气类型过长")
    private String tone;

    @Min(value = 1, message = "至少生成 1 条")
    @Max(value = 3, message = "最多生成 3 条")
    private Integer count;
}
