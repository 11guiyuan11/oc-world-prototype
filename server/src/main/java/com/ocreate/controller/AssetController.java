package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.service.AssetService;
import com.ocreate.vo.AssetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "资产")
@RestController
@RequestMapping("/api/user/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @Operation(summary = "上传图片")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<AssetVO> upload(@RequestAttribute("userId") Long userId,
                                  @RequestParam("workspaceId") Long workspaceId,
                                  @RequestParam("bizType") String bizType,
                                  @RequestParam("file") MultipartFile file) {
        return Result.ok(assetService.upload(userId, workspaceId, bizType, file));
    }

    @Operation(summary = "删除图片")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        assetService.delete(userId, id);
        return Result.ok();
    }
}
