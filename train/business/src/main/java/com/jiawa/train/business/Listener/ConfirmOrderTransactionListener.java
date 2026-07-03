package com.jiawa.train.business.Listener;

import com.esotericsoftware.minlog.Log;
import com.jiawa.train.business.domain.ConfirmOrder;
import com.jiawa.train.business.feign.MemberFeign;
import com.jiawa.train.business.mapper.ConfirmOrderMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RocketMQTransactionListener
public class ConfirmOrderTransactionListener implements RocketMQLocalTransactionListener {

    @Resource
    private ConfirmOrderMapper confirmOrderMapper;

    @Resource
    private MemberFeign memberFeign;

    /**
     * 在这里执行本地事务！
     * 这是真正的"本地事务+消息发送"的原子性保证
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {
        List<Object> args = (List<Object>) arg;
        Long orderId = (Long) args.get(0);
        ConfirmOrder confirmOrder = (ConfirmOrder) args.get(1);
        log.info("开始执行本地事务，订单ID：{}", orderId);
        try{
            //根据传递的memberId进行查询，获取手机号
            String mobile = memberFeign.getMobile(String.valueOf(confirmOrder.getMemberId()));
            confirmOrder.setMobile(mobile);
            //执行数据库的插入操作
            confirmOrderMapper.insert(confirmOrder);
            log.info("本地事务执行成功，订单ID：{}", orderId);
            return RocketMQLocalTransactionState.COMMIT;
        }catch (Exception e){
            log.error("本地事务执行失败，订单ID：{}", orderId, e);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }
    /**
     * 事务回查方法
     */
    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {
        //获取订单ID
        Long orderId = (Long) msg.getHeaders().get("ORDER_ID");
        if(orderId == null){
            log.warn("回查事务状态失败，ORDER_ID为空");
            return RocketMQLocalTransactionState.ROLLBACK;
        }
        try{
            //查询数据库，检查订单是否存在
            ConfirmOrder confirmOrder = confirmOrderMapper.selectByPrimaryKey(orderId);
            if(confirmOrder == null){
                log.warn("事务回查失败，订单不存在，orderId：{}", orderId);
                return RocketMQLocalTransactionState.ROLLBACK;
            }else{
                log.info("事务回查成功，订单存在，orderId：{}", orderId);
                return RocketMQLocalTransactionState.COMMIT;
            }
        }catch (Exception e){
            log.error("事务回查异常，orderId：{}", orderId, e);
            // 返回UNKNOWN，Broker会继续回查
            return RocketMQLocalTransactionState.UNKNOWN;
        }
    }
}
