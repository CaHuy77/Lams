package com.lams.repository;

import com.lams.entity.ErrorType;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của ErrorType - Spring Data JPA tự sinh câu lệnh SQL. */
public interface ErrorTypeRepository extends JpaRepository<ErrorType, Long> {


    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    /** Các loại lỗi đang hiển thị trên biểu mẫu báo cáo. */
    List<ErrorType> findByVisibleTrueOrderByName();

    @Query("SELECT e FROM ErrorType e WHERE :q IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%')) ORDER BY e.name")
    List<ErrorType> search(@Param("q") String q);
}
