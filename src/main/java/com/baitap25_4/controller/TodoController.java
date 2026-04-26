package com.baitap25_4.controller;

import com.baitap25_4.entity.Todo;
import com.baitap25_4.repository.TodoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("todos", todoRepository.findAll());

        if (!model.containsAttribute("todo")) {
            model.addAttribute("todo", new Todo());
        }

        return "index";
    }

    @PostMapping("/add")
    public String save(@Valid @ModelAttribute("todo") Todo todo,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("todos", todoRepository.findAll());
            return "index";
        }

        todoRepository.save(todo);

        if (todo.getId() == null) {
            redirectAttributes.addFlashAttribute("message", "Thêm công việc thành công!");
        } else {
            redirectAttributes.addFlashAttribute("message", "Cập nhật công việc thành công!");
        }

        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        return todoRepository.findById(id)
                .map(todo -> {
                    model.addAttribute("todo", todo);
                    model.addAttribute("todos", todoRepository.findAll());
                    return "index";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("message", "Không tìm thấy công việc!");
                    return "redirect:/";
                });
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         RedirectAttributes redirectAttributes) {

        try {
            if (todoRepository.existsById(id)) {
                todoRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("message",
                        "Xóa công việc thành công!");
            } else {
                redirectAttributes.addFlashAttribute("message",
                        "Công việc không tồn tại!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message",
                    "Không thể xóa công việc này!");
        }

        return "redirect:/";
    }
}