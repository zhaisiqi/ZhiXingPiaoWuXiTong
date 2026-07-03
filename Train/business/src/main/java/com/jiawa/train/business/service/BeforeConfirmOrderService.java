package com.jiawa.train.business.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.jiawa.train.business.domain.ConfirmOrder;
import com.jiawa.train.business.dto.ConfirmOrderMQDto;
import com.jiawa.train.business.enums.ConfirmOrderStatusEnum;
import com.jiawa.train.business.enums.RocketMQTopicEnum;
import com.jiawa.train.business.enums.SkTokenEnum;
import com.jiawa.train.business.req.ConfirmOrderDoReq;
import com.jiawa.train.business.req.ConfirmOrderTicketReq;
import com.jiawa.train.common.exception.BusinessException;
import com.jiawa.train.common.exception.BusinessExceptionEnum;
import com.jiawa.train.common.util.MemberContext;
import com.jiawa.train.common.util.SnowUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.client.producer.TransactionSendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class BeforeConfirmOrderService {

   @Resource
   private SkTokenService skTokenService;

   @Resource
   private RocketMQTemplate rocketMQTemplate;

   //在执行核心业务之前，先进行获取令牌资源，进行锁资源进行订单的初始化
   public Long beforeConfirmOrder(ConfirmOrderDoReq req)  {
      //1.进行令牌校验
      validateSkToken(req);
      //2.生成订单ID
      Long orderId = SnowUtil.getSnowflakeNextId();
      //3.准备好订单数据但不插入数据库
      ConfirmOrder confirmOrder = prepareOrderData(req, orderId);
      //4.将memberId进行存储在ConfirmOrderMQDto中进行传递,构建消息内容
      ConfirmOrderMQDto confirmOrderMQDto = new ConfirmOrderMQDto();
      confirmOrderMQDto.setLogId(MDC.get("LOG_ID"));
      confirmOrderMQDto.setDate(req.getDate());
      confirmOrderMQDto.setTrainCode(req.getTrainCode());
      confirmOrderMQDto.setMemberId(MemberContext.getMember());
      confirmOrderMQDto.setOrderId(orderId);
      //5.将订单数据放入header,传给事务监听器
      Message<ConfirmOrderMQDto> message = MessageBuilder
              //给消费者用
              .withPayload(confirmOrderMQDto)
              //给事务监听器用
              .setHeader("ORDER_ID", orderId)
              .setHeader("ORDER_DATA", JSON.toJSONString(confirmOrder))
              .build();
      //6.发送消息，orderId,confirmOrder作为业务参数
      TransactionSendResult sendResult = rocketMQTemplate.sendMessageInTransaction(
               RocketMQTopicEnum.CONFIRM_ORDER.getCode(),
               message,
               //回调executeLocalTransaction执行本地事务
               Arrays.asList(orderId, confirmOrder)
      );
      log.info("发送事务消息结果：{}，订单ID：{}",
              sendResult.getSendStatus(),
              orderId);
      if(sendResult.getSendStatus() != SendStatus.SEND_OK){
         throw new BusinessException(BusinessExceptionEnum.CONFIRM_ORDER_SEND_MQ_ERROR);
      }
      //当事务消息发送成功后，同时进行发送延迟检查消息
      if(sendResult.getSendStatus() == SendStatus.SEND_OK){
         sendDelayCheckMessage(orderId);
      }
      //7.返回订单ID
      return orderId;
      //（1）同步调用
      // confirmOrderService.doConfirmOrder(confirmOrderMQDto);
      //（2）使用rocketmq,但是发送的是普通消息
      //rocketMQTemplate.convertAndSend(RocketMQTopicEnum.CONFIRM_ORDER.getCode(), confirmOrderMQDtoJson);
   }
   //发送延迟检查消息
   private void sendDelayCheckMessage(Long orderId) {
      try{
         //创建延迟检查消息
         Message<String> checkMessage = MessageBuilder
                 .withPayload(orderId.toString())
                 .setHeader("ORDER_ID", orderId)
                 .setHeader("CHECK_TYPE", "TIMEOUT_VALIDATION")
                 .setHeader("CREATE_TIME", System.currentTimeMillis())
                 .build();
         //进行异步发送此消息
         rocketMQTemplate.syncSend(
                 RocketMQTopicEnum.CONFIRM_ORDER_CHECK.getCode(),
                 checkMessage,
                 3000,
                 4
         );
         log.info("延迟检查消息发送成功，orderId：{}，延迟5分钟", orderId);
      }catch(Exception e){
         log.error("延迟检查消息发送失败，orderId：{}", orderId);
      }
   }

   //(1)进行获取令牌资源
   private void validateSkToken(ConfirmOrderDoReq req) {
      //先获取到用户购买的座位类型
      List<ConfirmOrderTicketReq> Membertickets = req.getTickets();
      //先进行令牌的校验，令牌校验通过之后在进行后续的操作，否则抛出异常
      SkTokenEnum flag = skTokenService.validSkToken(req.getDate(), req.getTrainCode(), Membertickets);
      switch (flag){
         case ERROR_NOT_FOUND:
            throw new BusinessException(BusinessExceptionEnum.CONFIRM_ORDER_SK_TOKEN_ERROR);
         case ERROR_YDZ_NOT_ENOUGH:
            throw new BusinessException(BusinessExceptionEnum.CONFIRM_ORDER_SK_TOKEN_YDZ_ERROR);
         case ERROR_EDZ_NOT_ENOUGH:
            throw new BusinessException(BusinessExceptionEnum.CONFIRM_ORDER_SK_TOKEN_EDZ_ERROR);
         case SUCCESS:
            log.info("恭喜，令牌校验成功！");
            break;
      }
   }
   //(2)进行订单的初始化
   private ConfirmOrder prepareOrderData(ConfirmOrderDoReq req,Long orderId) {
      DateTime now = DateTime.now();
      ConfirmOrder confirmOrder = BeanUtil.copyProperties(req, ConfirmOrder.class);
      confirmOrder.setId(orderId);
      confirmOrder.setUpdateTime(now);
      confirmOrder.setCreateTime(now);
      //在用户登录过后，网关使用请求头传递用户的memberId,然后使用请求拦截器进行拦截获取用户的memberId,将其存储在线程中
      Long memberId = MemberContext.getMember();
      confirmOrder.setMemberId(memberId);
      confirmOrder.setStatus(ConfirmOrderStatusEnum.INIT.getCode());
      confirmOrder.setTickets(JSON.toJSONString(req.getTickets()));
      return confirmOrder;
   }
}
