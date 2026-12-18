package com.pcwk.ehr.result;

import com.pcwk.ehr.admin.AdminStatsService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/ELCARO")
public class ResultController {
    private static final String MEMBER = "user/Ne05_MemberResultPage";
    private final ResultService service;

    private final AdminStatsService stats;

    public ResultController(ResultService service, AdminStatsService stats) {
        this.service = service;
        this.stats = stats;
    }

    @GetMapping({"/result.do", "/getLuck.do"})
    public String today(Model model, HttpSession session) {
        String id = (String) session.getAttribute("user");
        if (id != null && !id.isEmpty()) showToday(model, service.today(id), false);
        return MEMBER;
    }

    @GetMapping("/history.do")
    public String history(@RequestParam("historyId") long historyId, Model model, HttpSession session) {
        model.addAttribute("historical", true);
        String id = (String) session.getAttribute("user");
        if (id != null && !id.isEmpty()) bind(model, service.history(id, historyId));
        return MEMBER;
    }

    @GetMapping("/getNick.do")
    public String guest(@RequestParam(value="mbti", defaultValue="") String mbti,
                        @RequestParam(value="gender", defaultValue="") String gender,
                        @RequestParam(value="ani", defaultValue="") String ani, Model model) {
        if (!mbti.matches("[1-9]|1[0-6]") || !ani.matches("[1-9]|1[0-2]")
                || !gender.matches("남자|여자|M|F")) {
            return "redirect:/ELCARO/notMemberInsert.do";
        }
        String normalized = "M".equals(gender) || "남자".equals(gender) ? "M" : "F";
        showToday(model, service.guest(Integer.parseInt(mbti), normalized, Integer.parseInt(ani)), true);
        return "user/Ne06_NotMemberResultPage";
    }

    private void showToday(Model model, ResultVO reading, boolean guest) {
        bind(model, reading);
        if (reading != null) stats.recordView(reading.getFortuneDate(), guest);
    }

    // Older callers can no longer submit arbitrary user IDs or URLs into a member's history.
    @RequestMapping("/pushData.do")
    @ResponseBody
    public String saveToday(HttpSession session) {
        String id = (String) session.getAttribute("user");
        return id != null && !id.isEmpty() && service.today(id) != null ? "1" : "0";
    }

    private static void bind(Model model, ResultVO reading) {
        if (reading == null) {
            model.addAttribute("unavailable", true);
            return;
        }
        model.addAttribute("outVO", reading);
        model.addAttribute("list", reading.getLines());
        model.addAttribute("historyId", reading.getHistoryId());
        model.addAttribute("fortuneDate", reading.getFortuneDate());
    }
}
