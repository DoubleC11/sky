package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.ShoppingCardMapper;
import com.sky.service.ShoppingCardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCardServiceImpl implements ShoppingCardService {

    @Autowired
    private ShoppingCardMapper shoppingCardMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealMapper setmealMapper;

    /**
     * 添加购物车
     *
     * @param shoppingCartDTO
     */
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {

        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        Long currentId = BaseContext.getCurrentId();
        shoppingCart.setUserId(currentId);

        //判断当前商品是否在购物车中
        List<ShoppingCart> list = shoppingCardMapper.list(shoppingCart);


        //判断当前商品是否在购物车中
        // 如果存在，数量+1
        if (list != null && list.size() > 0) {
            ShoppingCart cartService = list.get(0);
            cartService.setNumber(cartService.getNumber() + 1);
            shoppingCardMapper.update(cartService);
        } else {
            Long dishId = shoppingCart.getDishId();
            if (dishId != null) {
                //判断是否为菜品
                Dish getbyid = dishMapper.getbyid(dishId);
                shoppingCart.setName(getbyid.getName());
                shoppingCart.setImage(getbyid.getImage());
                shoppingCart.setAmount(getbyid.getPrice());
            } else {
                //判断是否为套餐
                Setmeal setmeal = setmealMapper.getById(shoppingCart.getSetmealId());
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setAmount(setmeal.getPrice());
            }
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCardMapper.insert(shoppingCart);

        }


    }

    /**
     * 获取当前用户的购物车数据
     *
     * @return
     */

    @Override
    public List<ShoppingCart> showAllShoppingCard() {
        //  获取当前用户id
        Long currentId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(currentId);
        List<ShoppingCart> list = shoppingCardMapper.list(shoppingCart);
        return list;
    }

    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        Long currentId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        List<ShoppingCart> list = shoppingCardMapper.list(shoppingCart);

        ShoppingCart shoppingCart1 = list.get(0);
        if (shoppingCart1.getNumber() == 1) {
            shoppingCardMapper.deteteById(shoppingCart1);
        } else {
            shoppingCart1.setNumber(shoppingCart1.getNumber() - 1);
            shoppingCardMapper.update(shoppingCart1);
        }



    }

    @Override
    public void clean() {
        log.info("清空购物车");
        ShoppingCart shoppingCart =ShoppingCart.
                builder().
                userId(BaseContext.getCurrentId()).build();
        shoppingCardMapper.deteteById(shoppingCart);
    }
}
