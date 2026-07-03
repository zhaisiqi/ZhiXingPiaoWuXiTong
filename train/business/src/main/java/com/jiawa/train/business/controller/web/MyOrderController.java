package com.jiawa.train.business.controller.web;

import com.jiawa.train.business.req.ConfirmOrderQueryReq;
import com.jiawa.train.business.service.ConfirmOrderService;
import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.resp.Result;
import com.jiawa.train.common.util.MemberContext;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/web/myOrder")
public class MyOrderController {
    @Resource
    private ConfirmOrderService confirmOrderService;
    @GetMapping("/page")
    public Result<PageResult> queryConfirmOrderList(ConfirmOrderQueryReq req) {
        req.setMemberId(MemberContext.getMember());
        PageResult pageResult = confirmOrderService.queryConfirmOrderList(req);
        return Result.success(pageResult);
    }

}
