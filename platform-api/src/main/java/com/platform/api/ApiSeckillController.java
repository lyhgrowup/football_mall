package com.platform.api;

import com.platform.annotation.IgnoreAuth;
import com.platform.annotation.LoginUser;
import com.platform.entity.UserVo;
import com.platform.service.ApiSeckillService;
import com.platform.util.ApiBaseAction;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "秒杀接口")
@RestController
@RequestMapping("/api/seckill")
public class ApiSeckillController extends ApiBaseAction {
    @Autowired private ApiSeckillService seckillService;
    @IgnoreAuth @PostMapping("list")
    public Object list() { return toResponseSuccess(seckillService.queryActiveList()); }
    @IgnoreAuth @PostMapping("detail")
    public Object detail(@RequestParam("activityId") Integer activityId) { return toResponseSuccess(seckillService.queryActiveObject(activityId)); }
    @PostMapping("submit")
    public Object submit(@LoginUser UserVo user, @RequestParam("activityId") Integer activityId) {
        String message = seckillService.purchase(activityId, user.getUserId());
        return message == null ? toResponseSuccess("抢购成功") : toResponseFail(message);
    }
}
