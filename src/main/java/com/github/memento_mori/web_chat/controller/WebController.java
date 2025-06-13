package com.github.memento_mori.web_chat.controller;

import com.github.memento_mori.web_chat.dto.UserDto;
import com.github.memento_mori.web_chat.model.User;
import com.github.memento_mori.web_chat.repository.UserRepository;
import com.github.memento_mori.web_chat.service.MessageService;
import com.github.memento_mori.web_chat.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

@Controller
@AllArgsConstructor
public class WebController {

    private final MessageService messageService;
    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping("/registration")
    public String registration(@RequestParam(name = "error", required = false) String error,
                               Model model) {
        if (Objects.equals(error, "already_exists")) {
            model.addAttribute("error", "This username is already taken");
        }
        return "registration";
    }

    @PostMapping("/registration")
    public String registerUser(@ModelAttribute UserDto userDto,
                                 RedirectAttributes redirectAttributes) {
        String username = userDto.getUsername();
        String password = userDto.getPassword();
        if (userRepository.findByUsername(username).isEmpty()) {
            User newUser = new User(username, password);
            userRepository.save(newUser);
            redirectAttributes.addAttribute("username", username);
            return "redirect:/home";
        }
        return "redirect:/registration?error=already_exists";
    }

    @GetMapping("/login")
    public String login(@RequestParam(name = "error", required = false) String error,
                        Model model) {
        if (Objects.equals(error, "wrong_data")) {
            model.addAttribute("error", "Wrong username or password");
        }
        else if (Objects.equals(error, "invalid_username")) {
            model.addAttribute("error", "User doesn't exist");
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute UserDto userDto,
                            RedirectAttributes redirectAttributes) {
        String username = userDto.getUsername();
        String password = userDto.getPassword();
        if (userRepository.findByUsername(username).isPresent()) {
            if(!userRepository.findByUsername(username).get().getPassword().equals(password)) {
                return "redirect:/login?error=wrong_data";
            }
            redirectAttributes.addAttribute("username", username);
            return "redirect:/home";
        }
        return "redirect:/login?error=invalid_username";
    }

    @GetMapping("/home")
    public String goToHomePage(@RequestParam(name = "chatWith", required = false) String chatWith,
                               @ModelAttribute("username") String username,
                               Model model) {
        model.addAttribute("chats", messageService.getCurrentUserChats(username)); // List<String>
        model.addAttribute("otherUsers", userService.getOtherUsersNames(username)); // List<String>
        if (chatWith != null  && !messageService.getExistingMessages(username, chatWith).isEmpty()) {
            model.addAttribute("existingMessages", messageService.getExistingStompMessages(username, chatWith));
        }
        if (chatWith != null) {
            model.addAttribute("chatWith", chatWith);
            System.out.println("Added chatWith: " + chatWith);
        }
        return "home";
    }
}
