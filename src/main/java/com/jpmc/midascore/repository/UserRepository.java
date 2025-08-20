package com.jpmc.midascore.repository;
import java.util.Optional;
import com.jpmc.midascore.entity.UserRecord;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<UserRecord, Long> {
//    UserRecord findById(long id);
    Optional<UserRecord> findByName(String name);
}
