package com.jiawa.train.member.controller.admin;

import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.resp.Result;
import com.jiawa.train.member.req.TicketQueryReq;
import com.jiawa.train.member.service.TicketService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/ticket")
@Slf4j
public class TicketAdminController {

    @Resource
    private TicketService ticketService;
    @GetMapping("/page")
    public Result<PageResult> queryTicketList(TicketQueryReq  req) {
       PageResult pageResult = ticketService.queryTicketList(req);
       return Result.success(pageResult);
    }

}

