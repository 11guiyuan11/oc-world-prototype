package com.ocreate.dto;

import com.ocreate.entity.AttributeItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CharacterRequest {

    @NotBlank(message = "角色名不能为空")
    @Size(max = 80, message = "角色名最长 80 个字符")
    private String name;

    @Size(max = 10, message = "别名最多 10 个")
    private List<String> aliases;

    @Size(max = 80, message = "身份最长 80 个字符")
    private String identity;

    @Size(max = 32, message = "年龄最长 32 个字符")
    private String age;

    @Size(max = 80, message = "阵营最长 80 个字符")
    private String faction;

    @Size(max = 255, message = "头像地址过长")
    private String avatarUrl;

    @Size(max = 16, message = "主题色过长")
    private String themeColor;

    private String intro;

    private String longBio;

    @Size(max = 20, message = "性格标签最多 20 个")
    private List<String> personalityTags;

    private String appearance;

    private List<AttributeItem> attributes;

    @Size(max = 20, message = "禁忌点最多 20 个")
    private List<String> taboos;

    private Boolean pinned;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
