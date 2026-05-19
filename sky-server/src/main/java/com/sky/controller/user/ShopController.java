package com.sky.controller.user;

import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Api(tags = "店铺相关接口")
@RestController("useShopController")
@RequestMapping("/user/shop")
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;

    public static final String SHOP_STATUS = "SHOP_STATUS";

    /**
     * 获取营业状态
     * @return
     */
    @ApiOperation("获取营业状态")
    @GetMapping("/status")
    public Result<Integer> getStatus(){

        Integer status = (Integer) redisTemplate.opsForValue().get(SHOP_STATUS);
        log.info("获取营业状态 {}",status==1?"营业中":"打烊");
        return Result.success(status);
    }




}
