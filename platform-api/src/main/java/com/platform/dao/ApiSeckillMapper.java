package com.platform.dao;

import com.platform.entity.SeckillActivityVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ApiSeckillMapper {
    List<SeckillActivityVo> queryActiveList();
    SeckillActivityVo queryActiveObject(@Param("id") Integer id);
    int deductStock(@Param("id") Integer id);
    int hasPurchased(@Param("activityId") Integer activityId, @Param("userId") Long userId);
    int createOrder(@Param("activityId") Integer activityId, @Param("userId") Long userId,
                    @Param("goodsId") Integer goodsId, @Param("price") java.math.BigDecimal price);
}
