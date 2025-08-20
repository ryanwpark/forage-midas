package com.jpmc.midascore.consumer;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumer.class);

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public KafkaConsumer(TransactionService transactionservice, UserRepository userRepository){
        this.transactionService = transactionservice;
        this.userRepository = userRepository;
    }

    @KafkaListener(
            topics = "${general.kafka-topic:transactions}",
            groupId = "testingpurpose",
            containerFactory = "transactionKafkaListenerContainerFactory"
    )
    public void consumer(Transaction tx) {
        Boolean process = transactionService.process(tx);
        if (transactionService.process(tx)){
            logger.info("Transaction applied successfully: {}", tx);
        }else {
            logger.error("Transaction failed to apply: {}", tx);
        }
//        if tx.getRecipientId() ==
    } //breakpoint here, this.userRepository.findByName("waldorf").orElseThrow().getBalance()


}
