package com.jiawa.train.batch.job;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.jiawa.train.batch.feign.BusinessFeign;
import com.jiawa.train.common.resp.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.MDC;

import java.util.Date;


@Slf4j
public class DailyTrainJob implements Job {
    @Resource
    BusinessFeign businessFeign;
    @Override
    public void execute(JobExecutionContext context) {
        // 增加日志流水号
        MDC.put("LOG_ID", System.currentTimeMillis() + RandomUtil.randomString(3));
        log.info("生成15天后的车次数据开始");
        Date date = new Date();
        DateTime dateTime = DateUtil.offsetDay(date, 15);
        Date offsetDate = dateTime.toJdkDate();
        log.info("生成的日期为，日期：{}", offsetDate);
        Result result = businessFeign.genDaily(offsetDate);
        log.info("生成15天后的车次数据结束，结果：{}", result);
    }
}
