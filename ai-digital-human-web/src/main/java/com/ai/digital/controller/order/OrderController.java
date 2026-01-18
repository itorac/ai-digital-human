package com.ai.digital.controller.order;

import com.ai.digital.entity.order.Order;
import com.ai.digital.entity.user.SysUser;
import com.ai.digital.service.order.OrderService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     *
     * @return 返回字符串
     */
    @GetMapping
    public String addOrder() {
        int max = 100000;
        List<Order> list = Lists.newArrayList();
        for (long i = 1; i <= max; i++) {
            Long id = i;
            String name = "测试" + i + "_" + new Date().getTime();
            Order order = new Order(id, name, i + 5);
            list.add(order);
        }
        List<List<Order>> partitions = Lists.partition(list, 500);
        partitions.forEach(x -> {
            orderService.saveBatch(x);
        });
        return "success,一共插入了" + max + "条记录";
    }

    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {
        return orderService.getById(id);
    }
}