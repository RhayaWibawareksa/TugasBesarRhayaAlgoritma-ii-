package com.seatradar;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
public class HomeController {

    private final PasswordEncoder passwordEncoder;

    public HomeController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/welcome")
    public String home(Model model) {
        // keep an alternate entrypoint if needed
        return "index";
    }

    @GetMapping("/hash-test")
    @ResponseBody
    public String hashTest() {
        return passwordEncoder.encode("superpass");
    }

}
