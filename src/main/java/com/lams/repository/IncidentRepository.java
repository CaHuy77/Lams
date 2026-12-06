package com.lams.repository;

import com.lams.entity.Incident;
import com.lams.dto.AlertItem;
import com.lams.dto.DeviceStat;
import com.lams.dto.NameCount;
import com.lams.dto.StatusCount;
import com.lams.entity.IncidentStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của Incident - Spring Data JPA tự sinh câu lệnh SQL. */
public interface IncidentRepository extends JpaRepository<Incident, Long> {


    boolean existsByDeviceId(Long deviceId);

    /** Thiết bị còn sự cố chưa hoàn thành? */
    boolean existsByDeviceIdAndStatusNot(Long deviceId, IncidentStatus status);

    /** Kỹ thuật viên đã từng tiếp nhận sự cố nào chưa? */
    boolean existsByReceivedByIdAndStatus(Long userId, IncidentStatus status);

    /** Xóa các sự cố do một kỹ thuật viên đã tiếp nhận (ghi chú đi kèm tự xóa nhờ ON DELETE CASCADE). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Incident i WHERE i.receivedBy.id = :userId")
    void deleteByReceivedById(@Param("userId") Long userId);

    /** Xóa mọi sự cố của một thiết bị (ghi chú sửa chữa tự xóa theo nhờ ON DELETE CASCADE trong CSDL). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Incident i WHERE i.device.id = :deviceId")
    void deleteByDeviceId(@Param("deviceId") Long deviceId);

    long countByStatus(IncidentStatus status);

    long countByErrorTypeId(Long errorTypeId);

    List<Incident> findTop5ByOrderByCreatedAtDesc();

    /** Sự cố chưa hoàn thành, Mới đứng trước Đang xử lý. */
    List<Incident> findTop5ByStatusNotOrderByStatusAscCreatedAtDesc(IncidentStatus status);

    /** Danh sách sự cố có lọc (tham số nào null thì bỏ qua điều kiện đó). */
    @Query("SELECT i FROM Incident i WHERE (:status IS NULL OR i.status = :status) "
            + "AND (:roomId IS NULL OR i.device.room.id = :roomId) "
            + "AND (:deviceCode IS NULL OR LOWER(i.device.code) LIKE LOWER(CONCAT('%', :deviceCode, '%'))) "
            + "AND (:fromTime IS NULL OR i.createdAt >= :fromTime) "
            + "AND (:toTime IS NULL OR i.createdAt < :toTime) "
            + "ORDER BY i.createdAt DESC")
    Page<Incident> search(@Param("status") IncidentStatus status, @Param("roomId") Long roomId,
                          @Param("deviceCode") String deviceCode, @Param("fromTime") LocalDateTime fromTime,
                          @Param("toTime") LocalDateTime toTime, Pageable pageable);

    /** Thiết bị có từ "threshold" sự cố trở lên kể từ thời điểm "since". */
    @Query("SELECT new com.lams.dto.AlertItem(d.code, d.name, r.name, COUNT(i), MAX(i.createdAt)) "
            + "FROM Incident i JOIN i.device d JOIN d.room r WHERE i.createdAt >= :since "
            + "GROUP BY d.id, d.code, d.name, r.name HAVING COUNT(i) >= :threshold "
            + "ORDER BY COUNT(i) DESC, MAX(i.createdAt) DESC")
    List<AlertItem> findAlerts(@Param("since") LocalDateTime since, @Param("threshold") long threshold);

    @Query("SELECT new com.lams.dto.DeviceStat(d.code, d.name, r.name, COUNT(i)) "
            + "FROM Incident i JOIN i.device d JOIN d.room r "
            + "WHERE i.createdAt >= :fromTime AND i.createdAt < :toTime AND (:roomId IS NULL OR r.id = :roomId) "
            + "GROUP BY d.id, d.code, d.name, r.name ORDER BY COUNT(i) DESC, d.code")
    List<DeviceStat> deviceCounts(@Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                                  @Param("roomId") Long roomId);

    @Query("SELECT new com.lams.dto.StatusCount(i.status, COUNT(i)) "
            + "FROM Incident i JOIN i.device d "
            + "WHERE i.createdAt >= :fromTime AND i.createdAt < :toTime AND (:roomId IS NULL OR d.room.id = :roomId) "
            + "GROUP BY i.status")
    List<StatusCount> statusCounts(@Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                                   @Param("roomId") Long roomId);

    @Query("SELECT new com.lams.dto.NameCount(r.name, COUNT(i)) "
            + "FROM Incident i JOIN i.device d JOIN d.room r "
            + "WHERE i.createdAt >= :fromTime AND i.createdAt < :toTime AND (:roomId IS NULL OR r.id = :roomId) "
            + "GROUP BY r.id, r.name ORDER BY COUNT(i) DESC")
    List<NameCount> roomCounts(@Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                               @Param("roomId") Long roomId);
}
