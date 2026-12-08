package com.ocreate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ocreate.entity.PayOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PayOrderMapper extends BaseMapper<PayOrder> {

    @Select("SELECT * FROM oc_order WHERE order_no = #{orderNo} AND deleted = 0 LIMIT 1 FOR UPDATE")
    PayOrder selectByOrderNoForUpdate(@Param("orderNo") String orderNo);

    @Select("SELECT * FROM oc_order WHERE order_no = #{orderNo} AND deleted = 0 LIMIT 1")
    PayOrder selectByOrderNo(@Param("orderNo") String orderNo);
}
