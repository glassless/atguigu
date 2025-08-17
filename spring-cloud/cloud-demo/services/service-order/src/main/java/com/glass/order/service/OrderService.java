package com.glass.order.service;

import com.atguigu.bean.Order;

public interface OrderService {

    Order createOrder(Long productId, Long userId);
}
