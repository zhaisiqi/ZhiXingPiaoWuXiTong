package com.jiawa.train.business.controller.admin;

import com.jiawa.train.common.resp.PageResult;
import com.jiawa.train.common.resp.Result;
import com.jiawa.train.business.req.DailyTrainTicketQueryReq;
import com.jiawa.train.business.req.DailyTrainTicketSaveReq;
import com.jiawa.train.business.service.DailyTrainTicketService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/dailyTrainTicket")
@Slf4j
public class DailyTrainTicketAdminController {

    @Resource
    private DailyTrainTicketService dailyTrainTicketService;
    @PostMapping("/save")
    public Result save(@RequestBody @Valid DailyTrainTicketSaveReq req) {
        dailyTrainTicketService.save(req);
        return Result.success();
    }
    @GetMapping("/page")
    public Result<PageResult> queryDailyTrainTicketList(DailyTrainTicketQueryReq  req) {
        PageResult pageResult = dailyTrainTicketService.queryCacheDailyTrainTicketList(req);
        return Result.success(pageResult);
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        dailyTrainTicketService.delete(id);
        return Result.success();
    }
}

