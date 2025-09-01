package com.ecommerce.wallet_service.controller;


import com.ecommerce.wallet_service.model.Wallet;
import com.ecommerce.wallet_service.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    @Autowired
    private WalletRepository walletRepository;


    // 🟢 Get wallet by userId
    @GetMapping("/{userId}")
    public ResponseEntity<Wallet> getWallet(@PathVariable("userId") Long userId) {
        return walletRepository.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🟢 Create wallet
    @PostMapping
    public Wallet createWallet(@RequestBody Wallet wallet) {
        return walletRepository.save(wallet);
    }

    // 🟢 Deposit money
    @PostMapping("/{userId}/deposit")
    public ResponseEntity<Wallet> deposit(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, Double> request) {
        Double amount = request.get("amount");
        return walletRepository.findByUserId(userId)
                .map(wallet -> {
                    wallet.setBalance(wallet.getBalance() + amount);
                    return ResponseEntity.ok(walletRepository.save(wallet));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 🟢 Withdraw money
    @PostMapping("/{userId}/withdraw")
    public ResponseEntity<?> withdraw(
            @PathVariable("userId") Long userId,
            @RequestBody Map<String, Double> request) {
        Double amount = request.get("amount");
        return walletRepository.findByUserId(userId)
                .map(wallet -> {
                    if (wallet.getBalance() >= amount) {
                        wallet.setBalance(wallet.getBalance() - amount);
                        return ResponseEntity.ok(walletRepository.save(wallet));
                    } else {
                        return ResponseEntity.badRequest().body("رصيد غير كافي");
                    }
                })
                .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/{userId}/deduct")
    public void deduct(@PathVariable Long userId, @RequestParam Double amount) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance() >= amount) {
            wallet.setBalance(wallet.getBalance() - amount);
            walletRepository.save(wallet);
        } else {
            throw new RuntimeException("Insufficient balance");
        }
    }

    @PostMapping("/deduct")
    public ResponseEntity<Map<String,Object>> deduct(@RequestBody Map<String,Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        Double amount = Double.valueOf(body.get("amount").toString());
        Wallet w = walletRepository.findByUserId(userId).orElseThrow();
        if (w.getBalance() >= amount) {
            w.setBalance(w.getBalance() - amount);
            walletRepository.save(w);
            return ResponseEntity.ok(Map.of("success", true));
        } else {
            return ResponseEntity.ok(Map.of("success", false, "message", "Insufficient balance"));
        }
    }

}
