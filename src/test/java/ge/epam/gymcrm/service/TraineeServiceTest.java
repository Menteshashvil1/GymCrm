package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeDAO traineeDAO;

    @Mock
    private TrainerDAO trainerDAO;

    @InjectMocks
    private TraineeService service;

    @BeforeEach
    void setUp() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());
    }

    @Test
    void create_generatesCorrectUsername() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith", result.getUsername());
    }

    @Test
    void create_appendsSuffixWhenUsernameExists() {
        Trainee existing = new Trainee();
        existing.setUsername("John.Smith");
        when(traineeDAO.findAll()).thenReturn(List.of(existing));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith1", result.getUsername());
    }

    @Test
    void create_appendsIncrementingSuffixForMultipleDuplicates() {
        Trainee e1 = new Trainee(); e1.setUsername("John.Smith");
        Trainee e2 = new Trainee(); e2.setUsername("John.Smith1");
        when(traineeDAO.findAll()).thenReturn(List.of(e1, e2));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith2", result.getUsername());
    }

    @Test
    void create_passwordIs10CharsLong() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals(10, result.getPassword().length());
    }

    @Test
    void create_savedToDAO() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        verify(traineeDAO, times(1)).save(any(Trainee.class));
    }

    @Test
    void create_isActiveByDefault() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertTrue(result.isActive());
    }

    @Test
    void select_delegatesToDAO() {
        Trainee trainee = new Trainee();
        trainee.setUserId(1L);
        when(traineeDAO.findById(1L)).thenReturn(Optional.of(trainee));

        Optional<Trainee> result = service.select(1L);

        assertTrue(result.isPresent());
        verify(traineeDAO).findById(1L);
    }

    @Test
    void select_returnsEmptyWhenNotFound() {
        when(traineeDAO.findById(99L)).thenReturn(Optional.empty());

        Optional<Trainee> result = service.select(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void delete_delegatesToDAO() {
        service.delete(1L);

        verify(traineeDAO).delete(1L);
    }

    @Test
    void update_delegatesToDAO() {
        Trainee trainee = new Trainee();
        trainee.setUserId(1L);
        trainee.setUsername("John.Smith");

        service.update(trainee);

        verify(traineeDAO).update(trainee);
    }

    @Test
    void create_usernameUniqueAcrossTrainers() {
        Trainer existingTrainer = new Trainer();
        existingTrainer.setUsername("John.Smith");
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());
        when(trainerDAO.findAll()).thenReturn(List.of(existingTrainer));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith1", result.getUsername());
    }
}
