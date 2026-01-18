package com.ai.digital.service.order;

import com.ai.digital.entity.order.Order;
import com.ai.digital.mapper.primary.OrderMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {
}