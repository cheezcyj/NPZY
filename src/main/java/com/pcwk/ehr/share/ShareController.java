package com.pcwk.ehr.share;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/ELCARO")
public class ShareController {
    private static final String PAGE = "user/Ne11_SharePage";
    private static final String BACK = "redirect:/ELCARO/shareDesiredURL.do?historyId=";
    private static final String SESSION_PREFIX = "fortune.share.";
    private final ShareService service;

    public ShareController(ShareService service) { this.service = service; }

    @GetMapping("/shareDesiredURL.do")
    public String manage(@RequestParam(value="historyId", required=false) Long historyId,
                         HttpSession session, Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "private, no-store");
        String member = (String) session.getAttribute("user");
        if (member == null) return PAGE;
        ShareVO share = service.findOwned(member, historyId);
        if (share == null) {
            model.addAttribute("unavailable", true);
            return PAGE;
        }
        if (session.getAttribute("shareCsrf") == null) {
            session.setAttribute("shareCsrf", ShareServiceImpl.randomToken());
        }
        model.addAttribute("csrfToken", session.getAttribute("shareCsrf"));
        model.addAttribute("historyId", share.getHistoryId());
        model.addAttribute("fortuneDate", share.getFortuneDate());
        model.addAttribute("activeShare", share.getTokenHash() != null);
        if (share.getTokenHash() != null) {
            model.addAttribute("expiresAt", share.getExpiresAt() + " (한국 시간)");
            String token = (String) session.getAttribute(SESSION_PREFIX + share.getHistoryId());
            if (token != null && ShareServiceImpl.digest(token).equals(share.getTokenHash())) {
                model.addAttribute("shareToken", token);
            }
        }
        return PAGE;
    }

    @PostMapping("/createShare.do")
    public String create(@RequestParam("historyId") long historyId, @RequestParam("csrfToken") String csrf,
                         HttpSession session) {
        String token = service.create(requireOwnerSession(session, csrf), historyId);
        if (token != null) session.setAttribute(SESSION_PREFIX + historyId, token);
        return BACK + historyId;
    }

    @PostMapping("/revokeShare.do")
    public String revoke(@RequestParam("historyId") long historyId, @RequestParam("csrfToken") String csrf,
                         HttpSession session) {
        service.revoke(requireOwnerSession(session, csrf), historyId);
        session.removeAttribute(SESSION_PREFIX + historyId);
        return BACK + historyId;
    }

    private String requireOwnerSession(HttpSession session, String csrf) {
        String member = (String) session.getAttribute("user");
        String expected = (String) session.getAttribute("shareCsrf");
        if (member == null || expected == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), csrf.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return member;
    }

    @GetMapping("/shared.do")
    public String shared(@RequestParam(value="token", required=false) String token,
                         Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
        model.addAttribute("publicShare", true);
        ShareVO share = service.shared(token);
        if (share == null || share.getLines() == null || share.getLines().size() != 5) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("unavailable", true);
        } else {
            model.addAttribute("fortuneDate", share.getFortuneDate());
            model.addAttribute("list", share.getLines());
        }
        return "user/Ne05_MemberResultPage";
    }
}
