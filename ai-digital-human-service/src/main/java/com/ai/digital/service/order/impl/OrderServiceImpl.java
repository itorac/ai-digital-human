package com.ai.digital.service.order.impl;
import com.ai.digital.entity.order.Order;
import com.ai.digital.mapper.primary.OrderMapper;
import com.ai.digital.service.order.OrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}
