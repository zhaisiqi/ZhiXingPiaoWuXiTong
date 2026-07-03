package com.jiawa.train.business.req;

import com.jiawa.train.common.req.PageReq;
import lombok.Data;

@Data
public class ConfirmOrderQueryReq extends PageReq {
    private Long memberId;
    private String mobile;

}
