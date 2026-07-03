package com.jiawa.train.member.controller.feign;

import com.jiawa.train.member.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feign/mobile")
public class FeignMobileController {
    @Resource
    private MemberService memberService;

    @GetMapping("/get")
    public String getMobile(String memberId) {
        return memberService.getMobile(memberId);
    }
}
