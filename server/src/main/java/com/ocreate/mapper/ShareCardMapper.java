package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.ShareCard;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ShareCardMapper extends BaseMapper<ShareCard> {

    @Update("UPDATE oc_share_card SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementView(@Param("id") Long id);
}
