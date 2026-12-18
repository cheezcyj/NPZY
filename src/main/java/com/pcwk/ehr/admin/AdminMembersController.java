package com.pcwk.ehr.admin;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminMembersController {
    private static final int PAGE_SIZE = 15;
    private final AdminMembersDao members;

    public AdminMembersController(AdminMembersDao members) {
        this.members = members;
    }

    @GetMapping("/members.do")
    public String list(@RequestParam(value = "q", defaultValue = "") String query,
                       @RequestParam(value = "status", defaultValue = "") String status,
                       @RequestParam(value = "page", defaultValue = "1") String page, Model model) {
        query = query.trim();
        if (query.length() > 60 || (!status.isEmpty() && !validStatus(status))) {
            model.addAttribute("memberError", "검색어는 60자 이내로 입력하고 목록에 있는 상태를 선택해 주세요.");
            return "admin/members";
        }
        model.addAttribute("q", query);
        model.addAttribute("status", status);
        try {
            long total = members.count(query, status);
            long pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            long current = Math.min(pageNumber(page), pages);
            model.addAttribute("members", members.list(query, status, (current - 1) * PAGE_SIZE, PAGE_SIZE));
            model.addAttribute("total", total);
            model.addAttribute("pageNo", current);
            model.addAttribute("pages", pages);
        } catch (DataAccessException unavailable) {
            model.addAttribute("memberError", "회원 목록을 불러오지 못했어요. 잠시 후 다시 검색해 주세요.");
        }
        return "admin/members";
    }

    @GetMapping("/member.do")
    public String detail(@RequestParam(value = "id", defaultValue = "") String id,
                         @RequestParam(value = "q", defaultValue = "") String query,
                         @RequestParam(value = "status", defaultValue = "") String status,
                         @RequestParam(value = "page", defaultValue = "1") String page, Model model) {
        model.addAttribute("q", query.length() <= 60 ? query : "");
        model.addAttribute("status", validStatus(status) ? status : "");
        model.addAttribute("pageNo", pageNumber(page));
        try {
            AdminMembersRow member = validId(id) ? members.find(id) : null;
            if (member == null) {
                model.addAttribute("memberError", "회원을 찾을 수 없어요. 회원 목록에서 다시 확인해 주세요.");
            } else {
                model.addAttribute("recentDates", members.recentDates(id));
                model.addAttribute("member", member);
            }
        } catch (DataAccessException unavailable) {
            model.addAttribute("memberError", "회원 정보를 불러오지 못했어요. 잠시 후 다시 확인해 주세요.");
        }
        return "admin/member";
    }

    @PostMapping("/memberStatus.do")
    public String changeStatus(@RequestParam(value = "id", defaultValue = "") String id,
                               @RequestParam(value = "status", defaultValue = "") String target,
                               @RequestParam(value = "version", defaultValue = "") String version,
                               @RequestParam(value = "q", defaultValue = "") String query,
                               @RequestParam(value = "filterStatus", defaultValue = "") String filter,
                               @RequestParam(value = "page", defaultValue = "1") String page,
                               RedirectAttributes redirect) {
        if (!validId(id) || !validStatus(target) || !version.matches("[0-9]{1,10}")) {
            redirect.addFlashAttribute("memberError", "변경 요청이 올바르지 않아요. 목록에서 회원을 다시 선택해 주세요.");
            return "redirect:/admin/members.do";
        }
        redirect.addAttribute("id", id);
        if (validStatus(filter)) redirect.addAttribute("status", filter);
        if (!query.isEmpty() && query.length() <= 60) redirect.addAttribute("q", query);
        redirect.addAttribute("page", pageNumber(page));

        try {
            if (members.changeStatus(id, target, Long.parseLong(version))) {
                redirect.addFlashAttribute("memberNotice", "ACTIVE".equals(target)
                        ? "이용 정지를 해제했어요. 회원이 다시 로그인할 수 있어요."
                        : "회원 이용을 정지했어요. 기존 로그인도 다음 요청부터 만료돼요.");
            } else {
                redirect.addFlashAttribute("memberError", "이미 상태가 바뀌었어요. 현재 상태를 확인한 뒤 다시 선택해 주세요.");
            }
        } catch (DataAccessException unavailable) {
            redirect.addFlashAttribute("memberError", "처리 결과를 확인하지 못했어요. 현재 회원 상태를 다시 확인해 주세요.");
        }
        return "redirect:/admin/member.do";
    }

    private static boolean validId(String id) {
        return !id.isEmpty() && id.length() <= 20;
    }

    private static boolean validStatus(String status) {
        return "ACTIVE".equals(status) || "SUSPENDED".equals(status);
    }

    private static int pageNumber(String value) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException invalid) {
            return 1;
        }
    }
}
