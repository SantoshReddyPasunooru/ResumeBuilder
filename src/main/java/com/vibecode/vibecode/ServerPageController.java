package com.vibecode.vibecode;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ServerPageController {
    @GetMapping({"/", "/server"})
    public String serverHome(Model model) {
        model.addAttribute("headline", "Hello world");
        model.addAttribute("message", "This page is rendered on the server.");
        return "home";
    }
}
