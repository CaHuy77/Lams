package automation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.lams.entity.IncidentStatus;

class IncidentStatusUnitTest {
    @Test void STATUS01_newCanMoveToInProgress() {
        assertTrue(IncidentStatus.NEW.canMoveTo(IncidentStatus.IN_PROGRESS));
    }
    @Test void STATUS02_inProgressCanMoveToCompleted() {
        assertTrue(IncidentStatus.IN_PROGRESS.canMoveTo(IncidentStatus.COMPLETED));
    }
    @Test void STATUS03_newCannotSkipToCompleted() {
        assertFalse(IncidentStatus.NEW.canMoveTo(IncidentStatus.COMPLETED));
    }
    @Test void STATUS04_completedCannotMoveBack() {
        assertFalse(IncidentStatus.COMPLETED.canMoveTo(IncidentStatus.IN_PROGRESS));
        assertFalse(IncidentStatus.COMPLETED.canMoveTo(IncidentStatus.NEW));
    }
    @Test void STATUS05_sameStatusIsNotAValidTransition() {
        assertFalse(IncidentStatus.NEW.canMoveTo(IncidentStatus.NEW));
        assertFalse(IncidentStatus.IN_PROGRESS.canMoveTo(IncidentStatus.IN_PROGRESS));
    }
}
