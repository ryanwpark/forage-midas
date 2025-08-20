package com.jpmc.midascore.repository;

import com.jpmc.midascore.entity.TransactionRecord;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface TransactionRepository extends CrudRepository<TransactionRecord, Long> {
    Optional<TransactionRecord> findById(Long id);
    boolean existsById(Long id);
}
