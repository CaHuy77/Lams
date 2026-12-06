package com.lams.controller;

import com.lams.dto.ErrorTypeForm;
import com.lams.exception.BusinessException;
import com.lams.service.ErrorTypeService;
import com.lams.util.FormUtil;
import com.lams.util.TextUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản lý bảng loại lỗi (UC008) - Quản trị viên và Kỹ thuật viên đều dùng được. */
@Controller
@RequestMapping("/error-types")
public class ErrorTypeController {

    private static final String FORM_VIEW = "error-types/form";

    private final ErrorTypeService errorTypeService;

    public ErrorTypeController(ErrorTypeService errorTypeService) {
        this.errorTypeService = errorTypeService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("rows", errorTypeService.search(TextUtil.blankToNull(q)));
        model.addAttribute("q", q);
        return "error-types/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ErrorTypeForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ErrorTypeForm form, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            errorTypeService.create(form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã thêm loại lỗi");
        return "redirect:/error-types";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", errorTypeService.toForm(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ErrorTypeForm form,
                         BindingResult result, RedirectAttributes ra) {
        form.setId(id);
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            errorTypeService.update(id, form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã cập nhật loại lỗi");
        return "redirect:/error-types";
    }

    /** Ẩn hoặc hiện lại loại lỗi (không xóa để giữ lịch sử báo cáo). */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        boolean visible = errorTypeService.toggleVisible(id);
        ra.addFlashAttribute("success", visible ? "Loại lỗi đã hiển thị lại" : "Đã ẩn loại lỗi");
        return "redirect:/error-types";
    }
}
