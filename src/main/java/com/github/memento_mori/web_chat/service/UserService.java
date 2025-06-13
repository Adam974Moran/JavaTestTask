package com.github.memento_mori.web_chat.service;

import com.github.memento_mori.web_chat.model.User;
import com.github.memento_mori.web_chat.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<String> getOtherUsersNames(String username) {
        List<User> allUsers = userRepository.findAll();
        List<String> otherUsersNames = new ArrayList<>();
        for (User user : allUsers) {
            if (!user.getUsername().equals(username)) {
                otherUsersNames.add(user.getUsername());
            }
        }
        return otherUsersNames;
    }

    public List<User> getOtherUsers(String username) {
        List<User> allUsers = userRepository.findAll();
        User user = userRepository.findByUsername(username).orElseThrow(() ->
                new IllegalArgumentException("Пользователь с именем " + username + " не найден!"));
        allUsers.remove(user);
        return allUsers;
    }
}
