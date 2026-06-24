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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerDAO trainerDAO;

    @Mock
    private TraineeDAO traineeDAO;

    @InjectMocks
    private TrainerService service;

    @BeforeEach
    void setUp() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());
    }

    @Test
    void create_generatesCorrectUsername() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Yoga");

        assertEquals("Jane.Doe", result.getUsername());
    }

    @Test
    void create_appendsSuffixWhenUsernameExists() {
        Trainer existing = new Trainer();
        existing.setUsername("Jane.Doe");
        when(trainerDAO.findAll()).thenReturn(List.of(existing));

        Trainer result = service.create("Jane", "Doe", "Yoga");

        assertEquals("Jane.Doe1", result.getUsername());
    }

    @Test
    void create_passwordIs10CharsLong() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Yoga");

        assertEquals(10, result.getPassword().length());
    }

    @Test
    void create_savedToDAO() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        service.create("Jane", "Doe", "Yoga");

        verify(trainerDAO, times(1)).save(any(Trainer.class));
    }

    @Test
    void create_isActiveByDefault() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Yoga");

        assertTrue(result.isActive());
    }

    @Test
    void select_delegatesToDAO() {
        Trainer trainer = new Trainer();
        trainer.setUserId(1L);
        when(trainerDAO.findById(1L)).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = service.select(1L);

        assertTrue(result.isPresent());
        verify(trainerDAO).findById(1L);
    }

    @Test
    void update_delegatesToDAO() {
        Trainer trainer = new Trainer();
        trainer.setUserId(1L);
        trainer.setUsername("Jane.Doe");

        service.update(trainer);

        verify(trainerDAO).update(trainer);
    }

    @Test
    void create_usernameUniqueAcrossTrainees() {
        Trainee existingTrainee = new Trainee();
        existingTrainee.setUsername("Jane.Doe");
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());
        when(traineeDAO.findAll()).thenReturn(List.of(existingTrainee));

        Trainer result = service.create("Jane", "Doe", "Yoga");

        assertEquals("Jane.Doe1", result.getUsername());
    }
}
