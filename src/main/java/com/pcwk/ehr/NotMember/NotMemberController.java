package com.pcwk.ehr.NotMember;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NotMemberController {
    @GetMapping("/ELCARO/notMemberInsert.do")
    public String notMemberInsert() {
        return "user/Ne03_NotMember";
    }
}
