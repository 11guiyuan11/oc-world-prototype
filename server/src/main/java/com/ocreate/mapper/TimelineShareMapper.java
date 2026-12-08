package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.TimelineShare;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TimelineShareMapper extends BaseMapper<TimelineShare> {

    @Update("UPDATE oc_timeline_share SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementView(@Param("id") Long id);
}
