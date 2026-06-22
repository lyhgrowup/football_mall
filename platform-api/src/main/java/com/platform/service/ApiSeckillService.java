package com.platform.service;

import com.platform.dao.ApiSeckillMapper;
import com.platform.entity.SeckillActivityVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ApiSeckillService {
    @Autowired private ApiSeckillMapper seckillDao;
    public List<SeckillActivityVo> queryActiveList() { return seckillDao.queryActiveList(); }
    public SeckillActivityVo queryActiveObject(Integer id) { return seckillDao.queryActiveObject(id); }

    @Transactional
    public String purchase(Integer activityId, Long userId) {
        if (seckillDao.hasPurchased(activityId, userId) > 0) return "您已参与过本场秒杀";
        SeckillActivityVo activity = seckillDao.queryActiveObject(activityId);
        if (activity == null) return "活动不存在或已结束";
        if (seckillDao.deductStock(activityId) != 1) return "商品已售罄";
        seckillDao.createOrder(activityId, userId, activity.getGoodsId(), activity.getSeckillPrice());
        return null;
    }
}
