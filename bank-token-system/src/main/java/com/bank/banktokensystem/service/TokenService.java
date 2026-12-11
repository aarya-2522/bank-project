package com.bank.banktokensystem.service;

import com.bank.banktokensystem.model.Token;
import com.bank.banktokensystem.model.TokenStatus;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class TokenService {

    private final Queue<Token> waitingQueue = new LinkedList<>();
    private final Map<Integer, Token> tokens = new ConcurrentHashMap<>();
    private final Map<Integer, Token> currentByCounter = new ConcurrentHashMap<>();
    private int nextTokenNumber = 101;

    private final Path filePath = Paths.get("tokens.txt");

    public TokenService() {
        loadFromFile();
    }

    public synchronized Token generateToken(String customerName, String service) {
        Token token = new Token(nextTokenNumber++, customerName.trim(), service.trim());
        waitingQueue.offer(token);
        tokens.put(token.getTokenId(), token);
        saveToFile();
        return token;
    }

    public synchronized Token callNextToken(int counterNumber) {
        Token old = currentByCounter.get(counterNumber);
        if (old != null && old.getStatus() == TokenStatus.PROCESSING) {
            throw new IllegalStateException("Complete the current token before calling another token.");
        }

        Token token = waitingQueue.poll();
        if (token == null) {
            throw new IllegalStateException("No waiting customers in the queue.");
        }

        token.setStatus(TokenStatus.PROCESSING);
        token.setCounterNumber(counterNumber);
        currentByCounter.put(counterNumber, token);
        saveToFile();
        return token;
    }

    public synchronized Token completeToken(int counterNumber) {
        Token token = currentByCounter.get(counterNumber);
        if (token == null) {
            throw new IllegalStateException("No active token at Counter " + counterNumber + ".");
        }

        token.setStatus(TokenStatus.COMPLETED);
        currentByCounter.remove(counterNumber);
        saveToFile();
        return token;
    }

    public synchronized Token cancelToken(int tokenId) {
        Token token = tokens.get(tokenId);
        if (token == null) {
            throw new NoSuchElementException("Token " + tokenId + " not found.");
        }
        token.setStatus(TokenStatus.CANCELLED);
        waitingQueue.remove(token);
        currentByCounter.values().removeIf(t -> t.getTokenId() == tokenId);
        saveToFile();
        return token;
    }

    public Token getToken(int tokenId) {
        Token token = tokens.get(tokenId);
        if (token == null) {
            throw new NoSuchElementException("Token " + tokenId + " not found.");
        }
        return token;
    }

    public List<Token> getAllTokens() {
        return tokens.values().stream()
                .sorted(Comparator.comparingInt(Token::getTokenId))
                .collect(Collectors.toList());
    }

    public List<Token> getWaitingTokens() {
        return tokens.values().stream()
                .filter(t -> t.getStatus() == TokenStatus.WAITING)
                .sorted(Comparator.comparingInt(Token::getTokenId))
                .collect(Collectors.toList());
    }

    public List<Token> getCompletedTokens() {
        return tokens.values().stream()
                .filter(t -> t.getStatus() == TokenStatus.COMPLETED)
                .sorted(Comparator.comparingInt(Token::getTokenId))
                .collect(Collectors.toList());
    }

    public Map<Integer, Token> getCurrentByCounter() {
        return new TreeMap<>(currentByCounter);
    }

    public int getWaitingCount() {
        return (int) tokens.values().stream().filter(t -> t.getStatus() == TokenStatus.WAITING).count();
    }

    public int getCompletedCount() {
        return (int) tokens.values().stream().filter(t -> t.getStatus() == TokenStatus.COMPLETED).count();
    }

    private void saveToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (Token t : getAllTokens()) {
                writer.write(t.getTokenId() + "|" +
                        clean(t.getCustomerName()) + "|" +
                        clean(t.getService()) + "|" +
                        t.getStatus() + "|" +
                        t.getCounterNumber());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to save token data.", e);
        }
    }

    private void loadFromFile() {
        if (!Files.exists(filePath)) return;

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] data = line.split("\\|", -1);
                if (data.length < 5) continue;

                Token token = new Token(Integer.parseInt(data[0]), data[1], data[2]);
                token.setStatus(TokenStatus.valueOf(data[3]));
                token.setCounterNumber(Integer.parseInt(data[4]));

                tokens.put(token.getTokenId(), token);
                nextTokenNumber = Math.max(nextTokenNumber, token.getTokenId() + 1);

                if (token.getStatus() == TokenStatus.WAITING) {
                    waitingQueue.offer(token);
                } else if (token.getStatus() == TokenStatus.PROCESSING) {
                    currentByCounter.put(token.getCounterNumber(), token);
                }
            }
        } catch (Exception e) {
            System.err.println("Could not load tokens.txt: " + e.getMessage());
        }
    }

    private String clean(String value) {
        return value.replace("|", " ");
    }
}
