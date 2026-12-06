package com.lams.repository;

import com.lams.entity.Device;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của Device - Spring Data JPA tự sinh câu lệnh SQL. */
public interface DeviceRepository extends JpaRepository<Device, Long> {


    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    boolean existsByRoomId(Long roomId);

    long countByRoomId(Long roomId);

    @Query("SELECT d FROM Device d WHERE (:roomId IS NULL OR d.room.id = :roomId) AND (:q IS NULL "
            + "OR LOWER(d.code) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY d.code")
    List<Device> search(@Param("roomId") Long roomId, @Param("q") String q);
}
