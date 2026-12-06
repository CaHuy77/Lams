package com.lams.repository;

import com.lams.entity.Room;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của Room - Spring Data JPA tự sinh câu lệnh SQL. */
public interface RoomRepository extends JpaRepository<Room, Long> {


    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    List<Room> findAllByOrderByCodeAsc();

    @Query("SELECT r FROM Room r WHERE :q IS NULL "
            + "OR LOWER(r.code) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(r.name) LIKE LOWER(CONCAT('%', :q, '%')) ORDER BY r.code")
    List<Room> search(@Param("q") String q);
}
