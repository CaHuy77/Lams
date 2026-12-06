package com.lams.controller;

import com.lams.dto.TechnicianForm;
import com.lams.exception.BusinessException;
import com.lams.service.UserService;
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

/** Quản lý tài khoản kỹ thuật viên (UC007) - chỉ Quản trị viên. Không có chức năng tự đăng ký. */
@Controller
@RequestMapping("/admin/technicians")
public class TechnicianAccountController {

    private static final String FORM_VIEW = "admin/technicians/form";

    private final UserService userService;

    public TechnicianAccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("users", userService.searchTechnicians(TextUtil.blankToNull(q)));
        model.addAttribute("q", q);
        return "admin/technicians/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TechnicianForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TechnicianForm form, BindingResult result,
                         RedirectAttributes ra) {
        checkPassword(form, result, true);
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            userService.createTechnician(form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã tạo tài khoản kỹ thuật viên");
        return "redirect:/admin/technicians";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", userService.toForm(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") TechnicianForm form,
                         BindingResult result, RedirectAttributes ra) {
        form.setId(id);
        checkPassword(form, result, false);
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            userService.updateTechnician(id, form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã cập nhật tài khoản");
        return "redirect:/admin/technicians";
    }

    /** Khóa hoặc mở khóa tài khoản. */
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        boolean enabled = userService.toggleEnabled(id);
        ra.addFlashAttribute("success", enabled ? "Đã mở khóa tài khoản" : "Đã khóa tài khoản");
        return "redirect:/admin/technicians";
    }

    /** Xóa tài khoản chưa có lịch sử xử lý sự cố. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.deleteTechnician(id);
            ra.addFlashAttribute("success", "Đã xóa tài khoản");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/technicians";
    }

    /** Mật khẩu: bắt buộc khi tạo mới, tối thiểu 6 ký tự, phải khớp ô xác nhận. */
    private void checkPassword(TechnicianForm form, BindingResult result, boolean required) {
        String password = TextUtil.blankToNull(form.getPassword());
        if (password == null) {
            if (required) {
                result.rejectValue("password", "required", "Vui lòng nhập mật khẩu");
            }
            return;
        }
        if (password.length() < 6) {
            result.rejectValue("password", "size", "Mật khẩu tối thiểu 6 ký tự");
        } else if (!password.equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "match", "Mật khẩu xác nhận không khớp");
        }
    }
}
