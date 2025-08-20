package com.jpmc.midascore.rest;

import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


// Annotation
@RestController
@RequestMapping(path = "/balance", produces = "application/json")
@CrossOrigin(origins = "*")
public class BalanceClient {
    private final UserRepository userRepository;
    public BalanceClient(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public Balance getBalance(@RequestParam("userId") Long userId){
        float amount = userRepository.findById(userId)
                .map(UserRecord::getBalance)
                .orElse(0.0f);
        return new Balance(amount);
    }
}