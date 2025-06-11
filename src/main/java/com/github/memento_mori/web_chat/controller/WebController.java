package com.github.memento_mori.web_chat.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/home")
    public String goToHomePage(Model model) {
        return "home";
    }
}
