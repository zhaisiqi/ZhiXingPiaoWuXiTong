package com.jiawa.train.business.mq;

import com.alibaba.fastjson.JSON;
import com.jiawa.train.business.domain.ConfirmOrder;
import com.jiawa.train.business.dto.ConfirmOrderMQDto;
import com.jiawa.train.business.enums.ConfirmOrderStatusEnum;
import com.jiawa.train.business.mapper.ConfirmOrderMapper;
import com.jiawa.train.business.service.ConfirmOrderService;
import com.jiawa.train.common.exception.BusinessException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
@RocketMQMessageListener(
        topic = "CONFIRM_ORDER",
        consumerGroup = "confirm-order-consumer-group",
        consumeMode = ConsumeMode.ORDERLY,
        maxReconsumeTimes = 3,
        consumeThreadNumber = 5)
public class ConfirmOrderConsumer implements RocketMQListener<String> {

    @Resource
    private ConfirmOrderService  confirmOrderService;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private ConfirmOrderMapper confirmOrderMapper;
    @Override
    public void onMessage(String msg) {
        log.info("接收消息：{}", msg);

        ConfirmOrderMQDto dto = null;
        Long orderId = null;

        try {
            // 1. 安全解析消息
            try {
                dto = JSON.parseObject(msg, ConfirmOrderMQDto.class);
                orderId = dto.getOrderId();
            } catch (Exception e) {
                log.error("消息解析失败：{}", msg, e);
                return; // 格式错误的消息直接丢弃
            }

            if (orderId == null) {
                log.error("消息中orderId为空");
                return;
            }

            // 2. 设置日志
            MDC.put("LOG_ID", dto.getLogId());

            // 3. 获取分布式锁（非阻塞）
            RLock lock = redissonClient.getLock(getLockKey(orderId));
            boolean locked = lock.tryLock(3, 30, TimeUnit.SECONDS);

            if (!locked) {
                log.warn("获取分布式锁失败，orderId：{}", orderId);
                // 抛出异常让RocketMQ重试
                throw new RuntimeException("获取锁失败，稍后重试");
            }

            try {
                // 4. 幂等性检查 + 状态转换（原子操作）
                ConfirmOrder order = confirmOrderMapper.selectByPrimaryKey(orderId);
                if (order == null) {
                    log.error("订单不存在，orderId：{}", orderId);
                    return;
                }
                log.info("订单状态：{}", order.getStatus());
                // 如果已经是最终状态，直接返回
                if (ConfirmOrderStatusEnum.SUCCESS.getCode().equals(order.getStatus()) ||
                        ConfirmOrderStatusEnum.FAILURE.getCode().equals(order.getStatus())) {
                    log.info("订单已是最终状态，跳过，orderId：{}", orderId);
                    return;
                }

                // 如果正在处理中，检查是否超时
                if (ConfirmOrderStatusEnum.PENDING.getCode().equals(order.getStatus())) {
                    if (isProcessingTimeout(order)) {
                        log.warn("订单处理超时，重新处理，orderId：{}", orderId);
                    } else {
                        log.info("订单正在处理中，跳过，orderId：{}", orderId);
                        return;
                    }
                }
                // 5. 核心业务处理
                confirmOrderService.doConfirmOrder(dto);
            } finally {
                // 8. 确保释放锁
                if (lock.isHeldByCurrentThread() && lock.isLocked()) {
                    lock.unlock();
                }
            }

        } catch (Exception e) {
            log.error("处理消息异常，orderId：{}", orderId, e);

            // 9. 根据异常类型决定是否重试
            if (shouldRetry(e)) {
                throw new RuntimeException("处理失败，需要重试", e);
            }

        } finally {
            MDC.remove("LOG_ID");
        }
    }

    private boolean isProcessingTimeout(ConfirmOrder order) {
        // 处理中超时检查，比如超过5分钟
        long timeout = System.currentTimeMillis() - order.getUpdateTime().getTime();
        return timeout > 5 * 60 * 1000;
    }

    private boolean shouldRetry(Exception e) {
        // 网络异常、数据库异常等可以重试
        // 业务逻辑异常（如库存不足）不需要重试
        return !(e instanceof BusinessException);
    }

    private String getLockKey(Long orderId) {
        return "cache:lock:confirm-order:" + orderId;
    }
}
