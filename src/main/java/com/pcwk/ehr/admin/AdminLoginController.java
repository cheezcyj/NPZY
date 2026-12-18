package com.pcwk.ehr.admin;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Only the login page and login action are public in this controller. */
@Controller
public class AdminLoginController {
    private final AdminAuthService auth;

    public AdminLoginController(AdminAuthService auth) { this.auth = auth; }

    @GetMapping("/admin/login.do")
    public String form() { return "admin/login"; }

    @PostMapping("/admin/login.do")
    public String login(@RequestParam("adminId") String id, @RequestParam("password") String password,
                        HttpServletRequest request, HttpServletResponse response, Model model) {
        id = id.trim();
        Long version = auth.login(id, password);
        if (version == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            model.addAttribute("error", "아이디와 비밀번호를 확인해 주세요. 5번 틀리면 10분간 로그인이 제한돼요.");
            model.addAttribute("enteredId", id.length() <= 32 ? id : "");
            return "admin/login";
        }
        request.getSession().invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute(AdminGuard.ADMIN, id);
        session.setAttribute(AdminGuard.VERSION, version);
        session.setMaxInactiveInterval(30 * 60);
        return "redirect:/admin/dashboard.do";
    }
}
