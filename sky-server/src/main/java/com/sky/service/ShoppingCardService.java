package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCardService {
    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void add(ShoppingCartDTO shoppingCartDTO);

    List<ShoppingCart> showAllShoppingCard();

    void sub(ShoppingCartDTO shoppingCartDTO);

    void clean();
}
