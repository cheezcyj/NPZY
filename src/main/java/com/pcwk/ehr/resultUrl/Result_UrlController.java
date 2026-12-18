package com.pcwk.ehr.resultUrl;

import java.sql.SQLException;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Result_UrlController {
    private final Result_UrlService service;

    public Result_UrlController(Result_UrlService service) { this.service = service; }

    @GetMapping("/ELCARO/resultSelect.do")
    public String resultSelect(Model model, HttpSession session) throws SQLException {
        String userId = (String) session.getAttribute("user");
        if (userId != null && !userId.isEmpty()) {
            Result_UrlVO search = new Result_UrlVO();
            search.setId(userId);
            model.addAttribute("list", service.resultSelect(search));
        }
        return "user/Ne10_ResultUrl";
    }
}
