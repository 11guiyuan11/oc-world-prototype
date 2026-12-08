package com.ocreate.vo;

import com.ocreate.entity.Asset;
import lombok.Data;

@Data
public class AssetVO {

    private Long id;
    private String url;
    private String mime;
    private Long sizeBytes;
    private Integer width;
    private Integer height;

    public static AssetVO from(Asset asset) {
        AssetVO vo = new AssetVO();
        vo.setId(asset.getId());
        vo.setUrl(asset.getUrl());
        vo.setMime(asset.getMime());
        vo.setSizeBytes(asset.getSizeBytes());
        vo.setWidth(asset.getWidth());
        vo.setHeight(asset.getHeight());
        return vo;
    }
}
