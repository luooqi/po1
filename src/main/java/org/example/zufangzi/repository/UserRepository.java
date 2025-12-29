package org.example.zufangzi.repository;


import org.example.zufangzi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    Optional<User> findByQrCodeToken(String token);
    Optional<User> findByWeChatOpenId(String weChatOpenId);
    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(u) FROM User u WHERE u.createTime >= :start")
    long countCreatedSince(@org.springframework.data.repository.query.Param("start") java.util.Date start);
}
