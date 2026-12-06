package com.lams.controller;

import com.lams.dto.RoomForm;
import com.lams.exception.BusinessException;
import com.lams.service.RoomService;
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

/** Quản lý phòng máy (UC004) - chỉ Quản trị viên. */
@Controller
@RequestMapping("/admin/rooms")
public class RoomController {

    private static final String FORM_VIEW = "admin/rooms/form";

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("rows", roomService.search(TextUtil.blankToNull(q)));
        model.addAttribute("q", q);
        return "admin/rooms/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new RoomForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") RoomForm form, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            roomService.create(form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã thêm phòng máy");
        return "redirect:/admin/rooms";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", roomService.toForm(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") RoomForm form,
                         BindingResult result, RedirectAttributes ra) {
        form.setId(id);
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            roomService.update(id, form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã cập nhật phòng máy");
        return "redirect:/admin/rooms";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            roomService.delete(id);
            ra.addFlashAttribute("success", "Đã xóa phòng máy");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/rooms";
    }
}
