package org.example.zufangzi.repository;

import org.example.zufangzi.model.Favorite;
import org.example.zufangzi.model.User;
import org.example.zufangzi.model.House;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndHouse(User user, House house);
    boolean existsByUserAndHouse(User user, House house);
    void deleteByUserAndHouse(User user, House house);
}
