package com.bank.banktokensystem.controller;

import com.bank.banktokensystem.model.Token;
import com.bank.banktokensystem.service.TokenService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/counters")
public class CounterController {

    private final TokenService tokenService;
    private final SimpMessagingTemplate messagingTemplate;

    public CounterController(TokenService tokenService, SimpMessagingTemplate messagingTemplate) {
        this.tokenService = tokenService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/{counterNumber}/next")
    public Token next(@PathVariable int counterNumber) {
        validateCounter(counterNumber);
        Token token = tokenService.callNextToken(counterNumber);
        broadcast(token);
        return token;
    }

    @PostMapping("/{counterNumber}/complete")
    public Token complete(@PathVariable int counterNumber) {
        validateCounter(counterNumber);
        Token token = tokenService.completeToken(counterNumber);
        broadcast(token);
        return token;
    }

    private void broadcast(Token token) {
        messagingTemplate.convertAndSend("/topic/token-updates", token);
        messagingTemplate.convertAndSend("/topic/counter-updates", tokenService.getCurrentByCounter());
    }

    private void validateCounter(int counterNumber) {
        if (counterNumber < 1 || counterNumber > 3) {
            throw new IllegalArgumentException("Counter must be between 1 and 3.");
        }
    }
}
