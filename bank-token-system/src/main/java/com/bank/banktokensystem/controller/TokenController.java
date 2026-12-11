package com.bank.banktokensystem.controller;

import com.bank.banktokensystem.model.Customer;
import com.bank.banktokensystem.model.Token;
import com.bank.banktokensystem.service.TokenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("/")
    public String home() {
        return "customer";
    }

    @GetMapping("/customer")
    public String customer() {
        return "customer";
    }

    @GetMapping("/counter")
    public String counter() {
        return "counter";
    }

    @GetMapping("/display")
    public String display() {
        return "display";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("tokens", tokenService.getAllTokens());
        return "admin";
    }

    @PostMapping("/api/tokens")
    @ResponseBody
    public Token generateToken(@RequestBody Customer customer) {
        if (customer.getName() == null || customer.getName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (customer.getService() == null || customer.getService().isBlank()) {
            throw new IllegalArgumentException("Please select a service.");
        }
        return tokenService.generateToken(customer.getName(), customer.getService());
    }

    @GetMapping("/api/tokens")
    @ResponseBody
    public Object allTokens() {
        return tokenService.getAllTokens();
    }

    @GetMapping("/api/tokens/{id}")
    @ResponseBody
    public Token getToken(@PathVariable int id) {
        return tokenService.getToken(id);
    }

    @GetMapping("/api/queue")
    @ResponseBody
    public Object queue() {
        return tokenService.getWaitingTokens();
    }

    @GetMapping("/api/counters")
    @ResponseBody
    public Object counters() {
        return tokenService.getCurrentByCounter();
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public Object stats() {
        return java.util.Map.of(
                "waiting", tokenService.getWaitingCount(),
                "completed", tokenService.getCompletedCount(),
                "total", tokenService.getAllTokens().size()
        );
    }
}
