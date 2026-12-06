package com.lams.repository;

import com.lams.entity.QRCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng của QRCode - Spring Data JPA tự sinh câu lệnh SQL. */
public interface QRCodeRepository extends JpaRepository<QRCode, Long> {


    Optional<QRCode> findByDeviceId(Long deviceId);

    Optional<QRCode> findByQrToken(String qrToken);

    boolean existsByDeviceId(Long deviceId);
}
