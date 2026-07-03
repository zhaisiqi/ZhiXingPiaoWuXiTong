package com.jiawa.train.batch.req;

import lombok.Data;

@Data
public class CronJobReq {
    private String name;          // 任务名（唯一标识，不要用类名）
    private String group;         // 分组
    private String jobClass;      // 执行类的全限定名
    private String description;   // 描述
    private String cronExpression;// Cron 表达式
}