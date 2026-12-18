package com.pcwk.ehr.signUp;

import java.sql.SQLException;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class SignUpController {
    private final SignUpService signUpService;

    public SignUpController(SignUpService signUpService) {
        this.signUpService = signUpService;
    }

    @RequestMapping(value = "/ELCARO/SignUp.do", method = RequestMethod.GET)
    public String goLogin() {
        return "user/Ne08_SignUp";
    }

    @RequestMapping(value = "/ELCARO/save.do", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String saveUserInfo(SignUpVO user) throws SQLException {
        try {
            return signUpService.add(user) == 1 ? "1" : "0";
        } catch (DuplicateKeyException alreadyRegistered) {
            // 중복 확인 후 동시에 같은 아이디로 가입한 경우
            return "0";
        }
    }

    @RequestMapping(value = "/ELCARO/idCheck.do", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public int idCheck(@RequestParam("id") String userId) throws SQLException {
        return signUpService.idCheck(userId);
    }
}
