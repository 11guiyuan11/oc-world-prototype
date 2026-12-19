package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 以用户行作为支付领域的串行锁，避免并发创建多笔买断订单。
     */
    @Select("SELECT id FROM sys_user WHERE id = #{userId} FOR UPDATE")
    Long lockById(@Param("userId") Long userId);
}
