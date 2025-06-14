package com.github.memento_mori.web_chat.controller;

import com.github.memento_mori.web_chat.model.User;
import com.github.memento_mori.web_chat.repository.UserRepository;
import com.github.memento_mori.web_chat.service.MessageService;
import com.github.memento_mori.web_chat.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class WebController {

    private final MessageService messageService;
    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping("/registration")
    public String registrationPage() {
        return "registration";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/registration")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           RedirectAttributes ra) {

        if (userRepository.findByUsername(username).isPresent()) {
            return "redirect:/registration?error";
        }
        userRepository.save(new User(username, password));
        return "redirect:/login?registered";
    }

    @GetMapping("/home")
    public String goToHomePage(@RequestParam(name = "chatWith", required = false) String chatWith,
                               @ModelAttribute("username") String username,
                               Model model) {
        model.addAttribute("otherUsers", userService.getOtherUsersNames(username)); // List<String>
        model.addAttribute("unreadMessages", messageService.getNumberOfUnreadMessages(username));
        if (chatWith != null  && !messageService.getExistingMessages(username, chatWith).isEmpty()) {
            model.addAttribute("existingMessages", messageService.getExistingStompMessages(username, chatWith));
        }
        if (chatWith != null) {
            model.addAttribute("chatWith", chatWith);
            System.out.println("Added chatWith: " + chatWith);
        }
        return "home";
    }

    @GetMapping("/ai_chat")
    public String openAiChat(@RequestParam(name = "username") String username, Model model) {
        model.addAttribute("username", username);
        return "aiChat";
    }
}
