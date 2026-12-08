package ru.itmo.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itmo.web.service.PointService;

@Controller
public class PointController {

    private final PointService pointService;

    public PointController(PointService pointService) {
        this.pointService = pointService;
    }

    @GetMapping("/")
    public String statsPage(Model model) {
        model.addAttribute("total", pointService.getTotalCount());
        model.addAttribute("hits", pointService.getHitCount());
        model.addAttribute("misses", pointService.getMissCount());
        model.addAttribute("lastCleared", pointService.getLastClearedAt());
        return "stats";
    }

    @PostMapping("/clear")
    public String clearAll() {
        pointService.clear();
        return "redirect:/";
    }

    @GetMapping("/main")
    public String mainPage(Model model) {
        model.addAttribute("results", pointService.getResults());
        return "main";
    }

    @GetMapping("/check")
    public String checkPoint(@RequestParam(name = "x", required = false) String x,
                             @RequestParam(name = "y", required = false) String y,
                             @RequestParam(name = "r", required = false) String r,
                             RedirectAttributes redirectAttributes) {
        try {
            pointService.checkAndSave(x, y, r);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("serverError", e.getMessage());
        }
        return "redirect:/main";
    }
}
