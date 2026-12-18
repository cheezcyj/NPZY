package com.pcwk.ehr.MainPage;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainPageController {
    @GetMapping("/user/mainPage.do")
    public String mainPage() {
        return "user/Ne01_MainPage";
    }
}
