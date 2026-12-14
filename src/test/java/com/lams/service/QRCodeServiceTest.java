package com.lams.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import com.lams.entity.Device;
import com.lams.entity.QRCode;
import com.lams.exception.NotFoundException;
import com.lams.repository.DeviceRepository;
import com.lams.repository.QRCodeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class QRCodeServiceTest {

    @Mock private QRCodeRepository qrCodeRepository;
    @Mock private DeviceRepository deviceRepository;

    @InjectMocks private QRCodeService qrCodeService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(qrCodeService, "baseUrl", "http://localhost:8080/");
    }

    @Test
    void buildUrl_removesTrailingSlash() {
        assertEquals("http://localhost:8080/report/abc-token",
                qrCodeService.buildUrl("abc-token"));
    }

    @Test
    void getOrCreate_existingQr_returnsExistingQr() {
        Device device = new Device();
        device.setId(1L);
        QRCode existing = new QRCode();
        existing.setDevice(device);
        existing.setQrToken("old-token");

        when(qrCodeRepository.findByDeviceId(1L)).thenReturn(Optional.of(existing));

        QRCode result = qrCodeService.getOrCreate(1L);

        assertSame(existing, result);
        verify(deviceRepository, never()).findById(any());
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void getOrCreate_deviceWithoutQr_createsQr() {
        Device device = new Device();
        device.setId(1L);

        when(qrCodeRepository.findByDeviceId(1L)).thenReturn(Optional.empty());
        when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
        when(qrCodeRepository.save(any(QRCode.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        QRCode result = qrCodeService.getOrCreate(1L);

        assertSame(device, result.getDevice());
        assertNotNull(result.getQrToken());
        assertEquals(36, result.getQrToken().length());
        verify(qrCodeRepository).save(any(QRCode.class));
    }

    @Test
    void findDeviceByToken_unknownToken_throwsNotFoundException() {
        when(qrCodeRepository.findByQrToken("wrong-token")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> qrCodeService.findDeviceByToken("wrong-token"));
    }

    @Test
    void generatePng_returnsPngBytes() {
        byte[] png = qrCodeService.generatePng("test-token");

        assertNotNull(png);
        assertTrue(png.length > 0);
        assertEquals((byte) 0x89, png[0]);
        assertEquals((byte) 0x50, png[1]);
        assertEquals((byte) 0x4E, png[2]);
        assertEquals((byte) 0x47, png[3]);
    }
}
