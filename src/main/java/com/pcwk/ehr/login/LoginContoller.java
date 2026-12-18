package com.pcwk.ehr.login;

import java.sql.SQLException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.google.gson.Gson;
import com.pcwk.ehr.cmn.MessageVO;

@Controller("LoginContoller")
@RequestMapping("ELCARO")
public class LoginContoller {
    private static final Gson JSON = new Gson();
    private final LoginService loginService;

    public LoginContoller(LoginService loginService) {
        this.loginService = loginService;
    }

    @InitBinder
    public void loginFields(WebDataBinder binder) {
        binder.setAllowedFields("userId", "passwd");
    }

    @RequestMapping(value = "/loginView.do")
    public String loginView() {
        return "user/Ne07_Login";
    }

    @RequestMapping(value = "/logout.do")
    public String logout(HttpSession session) {
        session.invalidate();
        return "user/Ne07_Login";
    }

    @RequestMapping(value = "/deleteAccount.do", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String deleteAccount(HttpSession session) throws SQLException {
        String userId = (String) session.getAttribute("user");
        if (userId == null || userId.isEmpty()) {
            return message("10", "로그인 후 이용해주세요.");
        }
        if (loginService.deleteUserData(userId) != 1) {
            return message("20", "회원 탈퇴에 실패했습니다.");
        }
        session.invalidate();
        return message("30", "회원 탈퇴가 완료되었습니다.");
    }

    @RequestMapping(value = "/doLogin.do", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String doLogin(LoginVO user, HttpServletRequest request) throws SQLException {
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            return message("1", "아이디를 입력하세요.");
        }
        if (user.getPasswd() == null || user.getPasswd().isEmpty()) {
            return message("2", "비밀번호를 입력하세요.");
        }

        int status = loginService.doLogin(user);
        if (status != 30) {
            return message(String.valueOf(status), "아이디와 비밀번호를 확인하세요.");
        }

        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user.getUserId());
        session.setAttribute("memberVersion", user.getSessionVersion());
        session.setAttribute("niName", user.getNickName());
        session.setAttribute("mbti", user.getMbti());
        session.setAttribute("ani", user.getAni());
        return message("30", "로그인되었습니다.");
    }

    private static String message(String code, String text) {
        return JSON.toJson(new MessageVO(code, text));
    }
}
