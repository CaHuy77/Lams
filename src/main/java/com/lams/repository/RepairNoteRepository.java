package com.lams.repository;

import com.lams.entity.RepairNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Truy cập bảng của RepairNote - Spring Data JPA tự sinh câu lệnh SQL. */
public interface RepairNoteRepository extends JpaRepository<RepairNote, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM RepairNote n WHERE n.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

}
