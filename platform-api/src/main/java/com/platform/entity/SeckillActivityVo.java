package com.platform.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class SeckillActivityVo {
    private Integer id;
    private Integer goodsId;
    private String title;
    private BigDecimal seckillPrice;
    private Integer stock;
    private Date startTime;
    private Date endTime;
    private String goodsName;
    private String listPicUrl;
}
