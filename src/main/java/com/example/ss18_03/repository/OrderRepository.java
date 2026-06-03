package com.example.ss18_03.repository;
import com.example.ss18_03.model.entity.Order;
import com.example.ss18_03.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedDateDesc(User user);
}