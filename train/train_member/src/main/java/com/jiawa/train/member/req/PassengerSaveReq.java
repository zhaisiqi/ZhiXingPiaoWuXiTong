package com.jiawa.train.member.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PassengerSaveReq {

    /**
    * id
    */
    private Long id;

    /**
    * 会员id
    */
    private Long memberId;

    /**
    * 姓名
    */
    private String name;

    /**
    * 身份证
    */
   @NotBlank(message = "【身份证】不能为空")
   @Size(min=18,max=18,message = "【身份证】长度必须为18")
    private String idCard;

    /**
    * 旅客类型|枚举[PassengerTypeEnum]
    */
   @NotBlank(message = "【旅客类型】不能为空")
    private String type;

    /**
    * 新增时间
    */
    private Date createTime;

    /**
    * 修改时间
    */
    private Date updateTime;

}