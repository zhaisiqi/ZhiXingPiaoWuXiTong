package com.jiawa.train.business.feign;

import com.jiawa.train.common.req.MemberTicketReq;
import com.jiawa.train.common.resp.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("member")
public interface MemberFeign {

    @PostMapping("/member/feign/ticket/save")
    Result save(@RequestBody MemberTicketReq req);
    @GetMapping("/member/feign/mobile/get")
    String getMobile(@RequestParam("memberId") String memberId);

}
