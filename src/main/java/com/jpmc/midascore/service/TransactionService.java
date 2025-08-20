package com.jpmc.midascore.service;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.rest.IncentivePostRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final IncentivePostRequest incentivePostRequest;


    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository, IncentivePostRequest incentivePostRequest){
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.incentivePostRequest = incentivePostRequest;
    }

    @Transactional
    public boolean process(Transaction tx) {
        UserRecord sender = userRepository.findById(tx.getSenderId()).orElse(null);
        UserRecord recipient = userRepository.findById(tx.getRecipientId()).orElse(null);
        if (sender == null || recipient == null) {
            log.warn("Rejecting: missing user(s) sender={}, recipient={}", tx.getSenderId(), tx.getRecipientId());
            return false;
        }
        float amount = tx.getAmount();
        if (sender.getBalance() < amount) {
            log.warn("Rejecting: insufficient funds senderId={}, balance={}, amount={}", sender.getId(), sender.getBalance(), amount);
            return false;
        }

        float incentiveAmount = 0.0f;
        try {
            ResponseEntity<Transaction> resp = incentivePostRequest.post(tx);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                incentiveAmount = Math.max(0.0f, resp.getBody().getAmount());
            } else {
                log.warn("Incentive API non-2xx or empty body; using incentive=0");
            }
        } catch (Exception e) {
            log.warn("Incentive API failed; using incentive=0. Reason: {}", e.getMessage());
        }

        sender.setBalance(sender.getBalance() - amount);
        recipient.setBalance(recipient.getBalance() + amount + incentiveAmount);

        userRepository.save(sender);
        userRepository.save(recipient);
        transactionRepository.save(new TransactionRecord(sender, recipient, amount, incentiveAmount));

        log.info("Processed tx: sender={}, recipient={}, amount={}, incentive={}", tx.getSenderId(), tx.getRecipientId(), amount, incentiveAmount);
        return true;
    }
}
