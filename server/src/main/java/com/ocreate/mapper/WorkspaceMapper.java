package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.Workspace;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface WorkspaceMapper extends BaseMapper<Workspace> {

    @Update("""
            UPDATE oc_workspace
               SET storage_used = storage_used + #{size}
             WHERE id = #{id}
               AND deleted = 0
               AND (storage_limit IS NULL OR storage_used + #{size} <= storage_limit)
            """)
    int increaseStorage(@Param("id") Long id, @Param("size") long size);

    @Update("""
            UPDATE oc_workspace
               SET storage_used = GREATEST(storage_used - #{size}, 0)
             WHERE id = #{id}
            """)
    int decreaseStorage(@Param("id") Long id, @Param("size") long size);
}
