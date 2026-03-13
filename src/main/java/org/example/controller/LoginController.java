package org.example.controller;

import org.example.service.AuthenticationService;
import org.example.session.ConnectedUsersRegistry;
import org.example.session.UserSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private UserSession userSession;

    @Autowired
    private ConnectedUsersRegistry connectedUsersRegistry;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        Model model) {
        if (authenticationService.authenticate(username, password)) {
            userSession.login(username);
            connectedUsersRegistry.userLoggedIn(username);
            return "redirect:/home";
        }
        model.addAttribute("error", "Identifiants incorrects");
        return "login";
    }

    @GetMapping("/home")
    public String home(Model model) {
        if (!userSession.isLoggedIn()) {
            return "redirect:/login";
        }
        model.addAttribute("username", userSession.getUsername());
        return "home";
    }

    @GetMapping("/logout")
    public String logout() {
        connectedUsersRegistry.userLoggedOut(userSession.getUsername());
        userSession.logout();
        return "redirect:/login";
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        if (!userSession.isLoggedIn()) {
            return "redirect:/login";
        }
        model.addAttribute("users", connectedUsersRegistry.getConnectedUsers());
        return "admin-users";
    }
}