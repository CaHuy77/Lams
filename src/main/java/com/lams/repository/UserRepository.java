package com.lams.repository;

import com.lams.entity.User;
import com.lams.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của User - Spring Data JPA tự sinh câu lệnh SQL. */
public interface UserRepository extends JpaRepository<User, Long> {


    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("SELECT u FROM User u WHERE u.role = :role AND (:q IS NULL "
            + "OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY u.username")
    List<User> searchByRole(@Param("role") Role role, @Param("q") String q);
}
