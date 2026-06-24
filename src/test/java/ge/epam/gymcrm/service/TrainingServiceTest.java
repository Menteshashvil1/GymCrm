package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TrainingDAO;
import ge.epam.gymcrm.domain.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingDAO trainingDAO;

    @InjectMocks
    private TrainingService service;

    @Test
    void create_setsAllFields() {
        when(trainingDAO.findAll()).thenReturn(Collections.emptyList());

        Training result = service.create(1L, 2L, "Morning Run", "Cardio",
                LocalDate.of(2026, 7, 1), 45);

        assertEquals(1L, result.getTraineeId());
        assertEquals(2L, result.getTrainerId());
        assertEquals("Morning Run", result.getTrainingName());
        assertEquals("Cardio", result.getTrainingType().getTrainingTypeName());
        assertEquals(45, result.getTrainingDuration());
    }

    @Test
    void create_savedToDAO() {
        when(trainingDAO.findAll()).thenReturn(Collections.emptyList());

        service.create(1L, 2L, "Morning Run", "Cardio", LocalDate.now(), 45);

        verify(trainingDAO, times(1)).save(any(Training.class));
    }

    @Test
    void select_delegatesToDAO() {
        Training training = new Training();
        training.setId(1L);
        when(trainingDAO.findById(1L)).thenReturn(Optional.of(training));

        Optional<Training> result = service.select(1L);

        assertTrue(result.isPresent());
        verify(trainingDAO).findById(1L);
    }

    @Test
    void select_returnsEmptyWhenNotFound() {
        when(trainingDAO.findById(99L)).thenReturn(Optional.empty());

        Optional<Training> result = service.select(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void create_idStartsAt1WhenStorageEmpty() {
        when(trainingDAO.findAll()).thenReturn(Collections.emptyList());

        Training result = service.create(1L, 1L, "Test", "Yoga", LocalDate.now(), 30);

        assertEquals(1L, result.getId());
    }
}
