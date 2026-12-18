package com.pcwk.ehr.admin;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminStatsService stats;
    private final AdminAuthService auth;
    private final Clock clock;

    public AdminController(AdminStatsService stats, AdminAuthService auth, Clock clock) {
        this.stats = stats;
        this.auth = auth;
        this.clock = clock.withZone(ZoneId.of("Asia/Seoul"));
    }

    @GetMapping({"/dashboard.do","/index.do"})
    public String dashboard(Model model) {
        overview(model, 7);
        model.addAttribute("categories", stats.categories());
        return "admin/dashboard";
    }

    @GetMapping("/stats.do")
    public String stats(@RequestParam(value="days", defaultValue="7") String days, Model model) {
        overview(model, "30".equals(days) ? 30 : 7);
        model.addAttribute("mbti", stats.mbti());
        model.addAttribute("animals", stats.animals());
        return "admin/stats";
    }

    private void overview(Model model, int days) {
        LocalDate today = LocalDate.now(clock);
        model.addAttribute("dateLabel", today.format(DateTimeFormatter.ofPattern("yyyy년 M월 d일")));
        model.addAttribute("summary", stats.summary());
        model.addAttribute("daily", stats.daily(days));
        model.addAttribute("days", days);
    }

    @GetMapping("/password.do")
    public String password() { return "admin/password"; }

    @PostMapping("/password.do")
    public String change(@RequestParam("current") String current, @RequestParam("replacement") String replacement,
                         @RequestParam("confirm") String confirm, HttpSession session, Model model, RedirectAttributes redirect) {
        String id = (String) session.getAttribute(AdminGuard.ADMIN);
        Long version = (Long) session.getAttribute(AdminGuard.VERSION);
        if (replacement.length() < 12 || replacement.length() > 128 || replacement.trim().isEmpty()) {
            model.addAttribute("error", "새 비밀번호를 12~128자로 입력해 주세요.");
        } else if (current.equals(replacement)) {
            model.addAttribute("error", "기존 비밀번호와 다른 비밀번호를 입력해 주세요.");
        } else if (!replacement.equals(confirm)) {
            model.addAttribute("error", "새 비밀번호가 서로 달라요.");
        } else if (!auth.change(id, version, current, replacement)) {
            model.addAttribute("error", "현재 비밀번호를 확인해 주세요. 5번 틀리면 10분간 변경이 제한돼요.");
        } else {
            session.invalidate();
            redirect.addFlashAttribute("notice", "비밀번호를 변경했어요. 새 비밀번호로 로그인해 주세요.");
            return "redirect:/admin/login.do";
        }
        return "admin/password";
    }

    @PostMapping("/logout.do")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login.do";
    }
}
