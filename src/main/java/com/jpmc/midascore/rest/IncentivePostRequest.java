package com.jpmc.midascore.rest;

import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.http.HttpStatus;

@Service
public class IncentivePostRequest {
    private static final Logger log = LoggerFactory.getLogger(IncentivePostRequest.class);

    private final RestTemplate rest;

    public IncentivePostRequest(RestTemplate rest){
        this.rest = rest;
    }

    public ResponseEntity<Transaction> post(Transaction transaction) {
        try {
            ResponseEntity<Transaction> response =
                    rest.postForEntity("http://localhost:8080/incentive",
                            transaction, Transaction.class);
//            if (!response.getStatusCode().is2xxSuccessful()) {
//                log.error("Incentive POST failed: status={}, body={}",
//                        response.getStatusCode(), response.getBody());
//            } else {
//                log.info("Incentive POST success: status={}, body={}",
//                        response.getStatusCode(), response.getBody());
//            }
            return response;
        } catch (RestClientException e) {
            log.error("Error posting data: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}