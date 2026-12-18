package com.pcwk.ehr.admin;

import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminFortunesController {
    private static final String LIST = "admin/fortunes";
    private static final String FORM = "admin/fortune-form";
    private static final String RETURN = "redirect:/admin/fortunes.do";
    private static final String SAVE_ERROR = "저장 결과를 확인하지 못했어요. 목록에서 문구를 확인해 주세요.";
    private final AdminFortunesService service;

    public AdminFortunesController(AdminFortunesService service) {
        this.service = service;
    }

    @ModelAttribute("fortuneTypes")
    public Map<Integer, String> types() {
        return AdminFortunesService.TYPES;
    }

    private static Integer category(String value) {
        return value.matches("[1-5]0") ? Integer.valueOf(value) : null;
    }

    private static long pageNumber(String value) {
        return value.matches("[1-9][0-9]{0,8}") ? Long.parseLong(value) : 1L;
    }

    @GetMapping("/fortunes.do")
    public String list(@RequestParam(value="q", defaultValue="") String q,
                       @RequestParam(value="type", defaultValue="") String type,
                       @RequestParam(value="page", defaultValue="1") String page, Model model) {
        String query = q.trim();
        Integer filter = category(type);
        model.addAttribute("query", query);
        model.addAttribute("filterType", filter);
        if (query.length() > 100 || (!type.isEmpty() && filter == null)) {
            model.addAttribute("listError", query.length() > 100
                ? "검색어를 100자 이내로 줄여 주세요." : "목록에서 운세 종류를 선택해 주세요.");
            return LIST;
        }
        try {
            long total = service.count(query, filter);
            long pages = Math.max(1L, (total + AdminFortunesService.PAGE_SIZE - 1) / AdminFortunesService.PAGE_SIZE);
            long current = Math.min(pages, pageNumber(page));
            long first = Math.max(1L, Math.min(current - 2, pages - 4));
            model.addAttribute("total", total);
            model.addAttribute("currentPage", current);
            model.addAttribute("pageCount", pages);
            model.addAttribute("firstPage", first);
            model.addAttribute("lastPage", Math.min(first + 4, pages));
            model.addAttribute("readings", service.list(query, filter, current));
        } catch (DataAccessException ex) {
            model.addAttribute("listError", "운세 문구를 불러오지 못했어요. 잠시 후 다시 검색해 주세요.");
        }
        return LIST;
    }

    @GetMapping("/fortuneNew.do")
    public String createForm(@RequestParam(value="type", defaultValue="") String type, Model model) {
        model.addAttribute("selectedType", category(type));
        model.addAttribute("maxBytes", AdminFortunesService.MAX_BYTES);
        return FORM;
    }

    @PostMapping("/fortuneNew.do")
    public String create(@RequestParam(value="type", defaultValue="") String type,
                         @RequestParam(value="luck", defaultValue="") String luck,
                         Model model, RedirectAttributes redirect) {
        Integer selected = category(type);
        try {
            service.create(selected, luck);
            redirect.addAttribute("type", selected);
            redirect.addFlashAttribute("fortuneNotice", "운세 문구를 추가했어요.");
            return RETURN;
        } catch (AdminFortunesService.InvalidReading ex) {
            model.addAttribute("formError", ex.getMessage());
        } catch (DataAccessException | TransactionException ex) {
            model.addAttribute("formError", SAVE_ERROR);
        }
        model.addAttribute("draft", luck);
        return createForm(type, model);
    }

    private static void editContext(String q, String filterType, String page, Model model) {
        model.addAttribute("editing", true);
        model.addAttribute("maxBytes", AdminFortunesService.MAX_BYTES);
        model.addAttribute("query", q.length() <= 100 ? q.trim() : "");
        model.addAttribute("filterType", category(filterType));
        model.addAttribute("currentPage", pageNumber(page));
    }

    private AdminFortunesRow load(String seq, Model model, HttpServletResponse response) {
        try {
            AdminFortunesRow row = seq.matches("[1-9][0-9]{0,17}") ? service.find(Long.parseLong(seq)) : null;
            if (row == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                model.addAttribute("formError", "해당 문구를 찾을 수 없어요. 목록에서 다시 선택해 주세요.");
            }
            model.addAttribute("reading", row);
            return row;
        } catch (DataAccessException ex) {
            model.addAttribute("formError", "기존 문구를 불러오지 못했어요. 잠시 후 목록에서 다시 열어 주세요.");
            return null;
        }
    }

    @GetMapping("/fortuneEdit.do")
    public String editForm(@RequestParam(value="seq", defaultValue="") String seq,
                           @RequestParam(value="q", defaultValue="") String q,
                           @RequestParam(value="filterType", defaultValue="") String filterType,
                           @RequestParam(value="page", defaultValue="1") String page,
                           Model model, HttpServletResponse response) {
        editContext(q, filterType, page, model);
        AdminFortunesRow row = load(seq, model, response);
        if (row != null) model.addAttribute("draft", row.getLuck());
        return FORM;
    }

    @PostMapping("/fortuneEdit.do")
    public String edit(@RequestParam(value="seq", defaultValue="") String seq,
                       @RequestParam(value="rowVersion", defaultValue="") String version,
                       @RequestParam(value="luck", defaultValue="") String luck,
                       @RequestParam(value="q", defaultValue="") String q,
                       @RequestParam(value="filterType", defaultValue="") String filterType,
                       @RequestParam(value="page", defaultValue="1") String page,
                       Model model, RedirectAttributes redirect, HttpServletResponse response) {
        editContext(q, filterType, page, model);
        model.addAttribute("draft", luck);
        AdminFortunesRow current = load(seq, model, response);
        if (current == null) return FORM;
        try {
            if (!version.matches("0|[1-9][0-9]{0,9}") || !version.equals(Long.toString(current.getRowVersion()))) {
                throw new OptimisticLockingFailureException("Stale version");
            }
            service.edit(current.getSeq(), current.getRowVersion(), luck);
            if (!q.trim().isEmpty() && q.length() <= 100) redirect.addAttribute("q", q.trim());
            if (category(filterType) != null) redirect.addAttribute("type", category(filterType));
            redirect.addAttribute("page", pageNumber(page));
            redirect.addFlashAttribute("fortuneNotice", "운세 문구를 수정했어요. 이미 저장된 운세 기록은 그대로예요.");
            return RETURN;
        } catch (AdminFortunesService.InvalidReading ex) {
            model.addAttribute("formError", ex.getMessage());
        } catch (OptimisticLockingFailureException ex) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            model.addAttribute("conflict", true);
            model.addAttribute("formError", "최신 문구와 일치하지 않아 저장하지 않았어요. 작성한 내용과 현재 문구를 비교해 주세요.");
            load(seq, model, response);
        } catch (DataAccessException | TransactionException ex) {
            model.addAttribute("formError", SAVE_ERROR);
        }
        return FORM;
    }
}
