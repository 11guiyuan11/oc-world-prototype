package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.CreditAccount;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface CreditAccountMapper extends BaseMapper<CreditAccount> {

    @Select("SELECT * FROM oc_credit_account WHERE user_id = #{userId} FOR UPDATE")
    CreditAccount selectByUserIdForUpdate(@Param("userId") Long userId);
}
