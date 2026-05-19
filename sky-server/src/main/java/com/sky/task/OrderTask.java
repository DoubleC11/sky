package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务
 */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;
    /**
     * 订单超时取消，可动态配置
     */
    @Scheduled(cron = "0 * * * * ?")//每分钟执行一次
    public void orderTimeOutCancelTask() {
        log.info("定时取消订单任务 {}" , LocalDateTime.now());
        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(Orders.PENDING_PAYMENT, LocalDateTime.now().plusMinutes(-15));

        if(byStatusAndOrderTime != null && !byStatusAndOrderTime.isEmpty()){
            for (Orders orders : byStatusAndOrderTime) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单超时取消");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }
    }

    /**
     * 订单派送成功，可动态配置
     */
    @Scheduled(cron = "0 0 1 * * ?")//每日1点执行一次
    public void reminderTask() {
        log.info("定时提醒订单支付任务 {}" , LocalDateTime.now());
        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(Orders.DELIVERY_IN_PROGRESS, LocalDateTime.now().plusMinutes(-60));

        if(byStatusAndOrderTime != null && byStatusAndOrderTime.size() > 0){
            for (Orders orders : byStatusAndOrderTime) {
                //TODO 发送邮件或者短信提醒
                orders.setStatus(Orders.COMPLETED);
                orderMapper.update(orders);
            }
        }
    }


}
