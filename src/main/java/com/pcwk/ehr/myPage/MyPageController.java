package com.pcwk.ehr.myPage;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MyPageController {
    @GetMapping("/ELCARO/myPage.do")
    public String myPage() {
        return "user/Ne09_MyPage";
    }

    @GetMapping("/ELCARO/accountPage.do")
    public String accountPage() {
        return "user/Ne12_AccountPage";
    }
}
