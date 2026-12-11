package com.ocreate.service;

import com.ocreate.common.exception.BusinessException;
import com.ocreate.entity.Asset;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.AssetMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.vo.AssetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssetService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif");
    private static final Set<String> ALLOWED_BIZ_TYPES = Set.of("AVATAR", "COVER", "MAP", "EVENT");
    private static final long MAX_SIZE = 20L * 1024 * 1024;

    private final AssetMapper assetMapper;
    private final WorkspaceMapper workspaceMapper;
    private final WorkspaceService workspaceService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional(rollbackFor = Exception.class)
    public AssetVO upload(Long userId, Long workspaceId, String bizType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "ASSET_4001", "请选择要上传的图片");
        }
        String type = bizType == null ? "" : bizType.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_BIZ_TYPES.contains(type)) {
            throw new BusinessException(400, "ASSET_4002", "上传类型不合法");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(400, "ASSET_4003", "仅支持图片文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(400, "ASSET_4004", "图片不能超过 20MB");
        }

        String extension = resolveExtension(file);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(400, "ASSET_4003", "仅支持 jpg、png、gif 图片");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException(400, "ASSET_4005", "读取图片失败");
        }
        BufferedImage image;
        try {
            image = ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            throw new BusinessException(400, "ASSET_4005", "读取图片失败");
        }
        if (image == null) {
            throw new BusinessException(400, "ASSET_4006", "图片格式无法解析");
        }
        if (image.getWidth() > 8000 || image.getHeight() > 8000) {
            throw new BusinessException(400, "ASSET_4007", "图片尺寸不能超过 8000×8000");
        }

        Workspace workspace = workspaceService.requireWorkspace(workspaceId, userId, true);
        int updated = workspaceMapper.increaseStorage(workspace.getId(), bytes.length);
        if (updated == 0) {
            throw new BusinessException(400, "PLAN_3001", "存储空间不足，请扩容或清理图片");
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path directory = Paths.get(uploadDir, type.toLowerCase(Locale.ROOT), datePath)
                .toAbsolutePath().normalize();
        Path target = directory.resolve(filename);
        try {
            Files.createDirectories(directory);
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            workspaceMapper.decreaseStorage(workspace.getId(), bytes.length);
            throw new BusinessException(500, "ASSET_4008", "保存图片失败");
        }

        Asset asset = new Asset();
        asset.setUserId(userId);
        asset.setWorkspaceId(workspace.getId());
        asset.setBizType(type);
        asset.setUrl("/uploads/" + type.toLowerCase(Locale.ROOT) + "/" + datePath + "/" + filename);
        asset.setMime(contentType);
        asset.setSizeBytes((long) bytes.length);
        asset.setWidth(image.getWidth());
        asset.setHeight(image.getHeight());
        asset.setSha256(sha256(bytes));
        asset.setStatus(1);
        try {
            assetMapper.insert(asset);
        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // 文件清理失败不影响事务回滚
            }
            workspaceMapper.decreaseStorage(workspace.getId(), bytes.length);
            throw e;
        }
        return AssetVO.from(asset);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long assetId) {
        Asset asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException(404, "DATA_6002", "图片不存在");
        }
        if (!asset.getUserId().equals(userId)) {
            throw new BusinessException(403, "PERM_2001", "没有权限删除该图片");
        }
        assetMapper.deleteById(assetId);
        workspaceMapper.decreaseStorage(asset.getWorkspaceId(), asset.getSizeBytes() == null ? 0 : asset.getSizeBytes());
        deleteFile(asset.getUrl());
    }

    /**
     * 删除用户自己上传、且 URL 匹配的图片，用于头像/背景替换后的旧资源清理。
     */
    public void deleteByUrl(Long userId, String url) {
        if (!StringUtils.hasText(url) || !url.startsWith("/uploads/")) {
            return;
        }
        Asset asset = assetMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Asset>lambdaQuery()
                .eq(Asset::getUserId, userId)
                .eq(Asset::getUrl, url)
                .last("LIMIT 1"));
        if (asset != null) {
            delete(userId, asset.getId());
        }
    }

    /**
     * 级联删除时按工作区清理图片。工作区成员可能不是图片上传者，这里不做 userId 限制。
     */
    public void deleteByWorkspaceUrl(Long workspaceId, String url) {
        if (workspaceId == null || !StringUtils.hasText(url) || !url.startsWith("/uploads/")) {
            return;
        }
        Asset asset = assetMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Asset>lambdaQuery()
                .eq(Asset::getWorkspaceId, workspaceId)
                .eq(Asset::getUrl, url)
                .last("LIMIT 1"));
        if (asset == null) {
            return;
        }
        assetMapper.deleteById(asset.getId());
        workspaceMapper.decreaseStorage(asset.getWorkspaceId(), asset.getSizeBytes() == null ? 0 : asset.getSizeBytes());
        deleteFile(asset.getUrl());
    }

    private String resolveExtension(MultipartFile file) {
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (StringUtils.hasText(extension)) {
            return extension.toLowerCase(Locale.ROOT);
        }
        String contentType = file.getContentType();
        if ("image/jpeg".equals(contentType)) {
            return "jpg";
        }
        if ("image/png".equals(contentType)) {
            return "png";
        }
        if ("image/gif".equals(contentType)) {
            return "gif";
        }
        return "";
    }

    private void deleteFile(String url) {
        if (url == null || !url.startsWith("/uploads/")) {
            return;
        }
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = root.resolve(url.substring("/uploads/".length())).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // 文件删除失败不阻断数据库清理
        }
    }

    private String sha256(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (Exception e) {
            return null;
        }
    }
}
