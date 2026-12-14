package com.lams.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import com.lams.dto.ReportForm;
import com.lams.entity.*;
import com.lams.exception.BusinessException;
import com.lams.repository.ErrorTypeRepository;
import com.lams.repository.IncidentRepository;
import com.lams.repository.RepairNoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock private IncidentRepository incidentRepository;
    @Mock private RepairNoteRepository repairNoteRepository;
    @Mock private ErrorTypeRepository errorTypeRepository;
    @Mock private QRCodeService qrCodeService;

    @InjectMocks private IncidentService incidentService;

    private Device activeDevice;
    private ErrorType visibleError;
    private User technician;

    @BeforeEach
    void setUp() {
        activeDevice = new Device();
        activeDevice.setId(10L);
        activeDevice.setCode("LAB-A-05");
        activeDevice.setStatus(DeviceStatus.ACTIVE);

        visibleError = new ErrorType();
        visibleError.setId(2L);
        visibleError.setName("Lỗi màn hình");
        visibleError.setVisible(true);

        technician = new User();
        technician.setId(7L);
        technician.setFullName("Ky thuat vien 1");
        technician.setRole(Role.TECHNICIAN);
    }

    @Test
    void createReport_validData_savesNewIncident() {
        ReportForm form = new ReportForm();
        form.setErrorTypeId(2L);
        form.setDescription("  Man hinh khong hien thi  ");
        form.setReporterName("  Nguyen Van A  ");
        form.setContact("  0901234567  ");

        when(qrCodeService.findDeviceByToken("valid-token")).thenReturn(activeDevice);
        when(errorTypeRepository.findById(2L)).thenReturn(Optional.of(visibleError));
        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = incidentService.createFromReport("valid-token", form);

        assertEquals(IncidentStatus.NEW, result.getStatus());
        assertEquals("Man hinh khong hien thi", result.getDescription());
        assertEquals("Nguyen Van A", result.getReporterName());
        assertEquals("0901234567", result.getContact());
        assertSame(activeDevice, result.getDevice());
        verify(incidentRepository).save(any(Incident.class));
    }

    @Test
    void createReport_inactiveDevice_throwsBusinessException() {
        activeDevice.setStatus(DeviceStatus.INACTIVE);
        ReportForm form = new ReportForm();
        form.setErrorTypeId(2L);
        form.setDescription("Thiet bi khong hoat dong");

        when(qrCodeService.findDeviceByToken("token")).thenReturn(activeDevice);

        assertThrows(BusinessException.class,
                () -> incidentService.createFromReport("token", form));

        verifyNoInteractions(errorTypeRepository);
        verify(incidentRepository, never()).save(any());
    }

    @Test
    void createReport_hiddenErrorType_throwsBusinessException() {
        visibleError.setVisible(false);
        ReportForm form = new ReportForm();
        form.setErrorTypeId(2L);
        form.setDescription("Thiet bi bi hong");

        when(qrCodeService.findDeviceByToken("token")).thenReturn(activeDevice);
        when(errorTypeRepository.findById(2L)).thenReturn(Optional.of(visibleError));

        assertThrows(BusinessException.class,
                () -> incidentService.createFromReport("token", form));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void accept_newIncident_changesStatusAndAssignsTechnician() {
        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.NEW);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        incidentService.accept(20L, technician);

        assertEquals(IncidentStatus.IN_PROGRESS, incident.getStatus());
        assertSame(technician, incident.getReceivedBy());
        assertNotNull(incident.getReceivedAt());
        verify(incidentRepository).save(incident);
    }

    @Test
    void accept_alreadyAcceptedIncident_throwsBusinessException() {
        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        assertThrows(BusinessException.class,
                () -> incidentService.accept(20L, technician));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void updateStatus_otherTechnician_throwsBusinessException() {
        User anotherTechnician = new User();
        anotherTechnician.setId(99L);
        anotherTechnician.setFullName("Ky thuat vien khac");

        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setReceivedBy(anotherTechnician);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        assertThrows(BusinessException.class,
                () -> incidentService.updateStatus(20L, technician, IncidentStatus.COMPLETED));

        verify(incidentRepository, never()).save(any());
    }

    @Test
    void updateStatus_assignedTechnician_completesIncident() {
        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setReceivedBy(technician);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        incidentService.updateStatus(20L, technician, IncidentStatus.COMPLETED);

        assertEquals(IncidentStatus.COMPLETED, incident.getStatus());
        assertNotNull(incident.getCompletedAt());
        verify(incidentRepository).save(incident);
    }

    @Test
    void addNote_blankContent_throwsBusinessException() {
        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setReceivedBy(technician);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        assertThrows(BusinessException.class,
                () -> incidentService.addNote(20L, technician, "   "));

        verify(repairNoteRepository, never()).save(any());
    }

    @Test
    void addNote_validContent_savesRepairNote() {
        Incident incident = new Incident();
        incident.setId(20L);
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setReceivedBy(technician);
        when(incidentRepository.findById(20L)).thenReturn(Optional.of(incident));

        incidentService.addNote(20L, technician, "  Da kiem tra day cap  ");

        verify(repairNoteRepository).save(argThat(note ->
                note.getIncident() == incident
                && note.getUser() == technician
                && "Da kiem tra day cap".equals(note.getContent())));
    }
}
