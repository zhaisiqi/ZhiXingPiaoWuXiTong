package com.jiawa.train.business.mq;

import cn.hutool.core.date.DateTime;
import com.jiawa.train.business.domain.ConfirmOrder;
import com.jiawa.train.business.dto.ConfirmOrderMQDto;
import com.jiawa.train.business.enums.ConfirmOrderStatusEnum;
import com.jiawa.train.business.enums.RocketMQTopicEnum;
import com.jiawa.train.business.mapper.ConfirmOrderMapper;
import com.jiawa.train.business.service.ConfirmOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RocketMQMessageListener(
        topic = "CONFIRM_ORDER_CHECK",
        consumerGroup = "CONFIRM_ORDER_CHECK_GROUP",
        consumeMode = ConsumeMode.ORDERLY,
        maxReconsumeTimes = 2
)
public class OrderCheckConsumer implements RocketMQListener<String> {

    @Resource
    private ConfirmOrderMapper confirmOrderMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;


    @Resource
    private RedissonClient redissonClient;

    @Override
    public void onMessage(String orderIdStr){
        log.info("收到延迟检查消息，orderId：{}", orderIdStr);
        Long orderId = null;
        RLock lock = null;
        try{
            orderId = Long.valueOf(orderIdStr);
            //1、获取分布锁，避免并发
            lock = redissonClient.getLock(getLockKey(orderId));
            boolean locked = lock.tryLock(2, 10, TimeUnit.SECONDS);
            if(!locked){
                log.warn("获取分布式锁失败，orderId：{}", orderId);
                return;
            }
            //2、检查订单状态
            ConfirmOrder order = confirmOrderMapper.selectByPrimaryKey(orderId);
            if(order == null){
                log.error("订单不存在，orderId：{}", orderId);
                return;
            }
            String status = order.getStatus();
           //根据订单的状态进行不同的处理
            switch( status){
                case "I":
                    //当状态为初始态时，则说明还没有被处理过，可能是消息丢失，进行重新发送消息
                    handleUnconsumedOrder(order);
                    break;
                case "P":
                    //当状态在处理中，说明可能被卡住了，需要济宁判断是否超时
                    handlePendingOrder(order);
                    break;
                case "S":
                case "F":
                    //当状态为成功或者失败时，说明已经处理完毕，跳过
                    log.debug("订单已完成，无需检查，orderId：{}，状态：{}", orderId, status);
                    break;
                default:
                    log.warn("未知订单状态，orderId：{}，状态：{}", orderId, status);
            }
        }catch (Exception e){
            log.error("处理延迟检查消息异常，orderId：{}", orderIdStr, e);
        }finally {
            if(lock.isHeldByCurrentThread() && lock.isLocked()){
                lock.unlock();
            }
        }
    }
    //处理未被消费的订单（消息可能丢失）
    public void handleUnconsumedOrder(ConfirmOrder order){
        log.warn("订单可能未被消费，触发补偿，orderId：{}", order.getId());

        // 重新发送业务消息
        resendBusinessMessage(order);

        // 再发送一个延迟检查消息（10分钟后）
        sendSecondDelayCheck(order.getId());
    }
    //处理处理中的订单（可能被卡住）
    public void handlePendingOrder(ConfirmOrder order){
        log.warn("订单处理超时，orderId：{}，创建时间：{}",
                order.getId(), order.getCreateTime());

        // 检查是否真的超时（创建时间超过10分钟）
        long duration = System.currentTimeMillis() - order.getCreateTime().getTime();
        if (duration > 10 * 60 * 1000) { // 10分钟
            // 强制失败或重试
            handleTimeoutOrder(order);
        } else {
            // 还没到最终超时，再发一个延迟消息
            sendSecondDelayCheck(order.getId());
        }
    }

    private String getLockKey(Long orderId) {
        return "cache:lock:confirm-check-order:" + orderId;
    }
    /**
     * 重新发送业务消息
     */
    private void resendBusinessMessage(ConfirmOrder order) {
        try {
            ConfirmOrderMQDto dto = new ConfirmOrderMQDto();
            dto.setOrderId(order.getId());
            dto.setDate(order.getDate());
            dto.setTrainCode(order.getTrainCode());
            dto.setMemberId(order.getMemberId());
            dto.setLogId("RECONCILIATION-" + System.currentTimeMillis());

            Message<ConfirmOrderMQDto> message = MessageBuilder
                    .withPayload(dto)
                    .setHeader("ORDER_ID", order.getId())
                    .setHeader("RECONCILIATION", "true")
                    .build();

            rocketMQTemplate.syncSend(
                    RocketMQTopicEnum.CONFIRM_ORDER.getCode(),
                    message,
                    3000
            );

            log.info("补偿消息发送成功，orderId：{}", order.getId());

        } catch (Exception e) {
            log.error("重新发送业务消息失败，orderId：{}", order.getId(), e);
        }
    }

    /**
     * 发送第二次延迟检查（10分钟后）
     */
    private void sendSecondDelayCheck(Long orderId) {
        try {
            Message<String> checkMessage = MessageBuilder
                    .withPayload(orderId.toString())
                    .setHeader("ORDER_ID", orderId)
                    .setHeader("CHECK_TYPE", "SECOND_TIMEOUT_VALIDATION")
                    .build();

            // 延迟等级10（10分钟）
            rocketMQTemplate.syncSend(
                    RocketMQTopicEnum.CONFIRM_ORDER_CHECK.getCode(),
                    checkMessage,
                    3000,
                    10  // 延迟等级10=10分钟
            );

            log.info("第二次延迟检查消息发送成功，orderId：{}，延迟10分钟", orderId);

        } catch (Exception e) {
            log.error("发送第二次延迟检查消息失败，orderId：{}", orderId, e);
        }
    }
    /**
     * 处理真正超时的订单
     */
    private void handleTimeoutOrder(ConfirmOrder order) {
        // 可以标记为失败，或者重试
        log.error("订单最终超时，需要人工干预，orderId：{}", order.getId());

        // 更新为失败状态
        DateTime now = DateTime.now();
        ConfirmOrder update = new ConfirmOrder();
        update.setId(order.getId());
        update.setStatus(ConfirmOrderStatusEnum.FAILURE.getCode());
        update.setUpdateTime(now);
        confirmOrderMapper.updateByPrimaryKeySelective(update);

        // 发送告警通知
        sendAlertNotification(order);
    }

    private void sendAlertNotification(ConfirmOrder order) {
        // 发送邮件、短信、钉钉等告警
        log.error("【告警】订单处理超时需要人工干预，orderId：{}", order.getId());
    }
}
