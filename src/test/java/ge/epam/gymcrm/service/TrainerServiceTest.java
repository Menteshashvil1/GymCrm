package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.dao.TrainingTypeDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.TrainingType;
import ge.epam.gymcrm.domain.User;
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

    @Mock private TrainerDAO trainerDAO;
    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainingTypeDAO trainingTypeDAO;

    @InjectMocks
    private TrainerService service;

    private TrainingType cardio;

    @BeforeEach
    void setUp() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());
        cardio = new TrainingType();
        cardio.setTrainingTypeName("Cardio");
        when(trainingTypeDAO.findByName("Cardio")).thenReturn(Optional.of(cardio));
    }

    private Trainer trainerWithUsername(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("pass123456");
        Trainer t = new Trainer();
        t.setUser(user);
        t.setSpecialization(cardio);
        return t;
    }

    @Test
    void create_generatesCorrectUsername() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Cardio");

        assertEquals("Jane.Doe", result.getUser().getUsername());
    }

    @Test
    void create_appendsSuffixWhenUsernameExists() {
        when(trainerDAO.findAll()).thenReturn(List.of(trainerWithUsername("Jane.Doe")));

        Trainer result = service.create("Jane", "Doe", "Cardio");

        assertEquals("Jane.Doe1", result.getUser().getUsername());
    }

    @Test
    void create_passwordIs10CharsLong() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Cardio");

        assertEquals(10, result.getUser().getPassword().length());
    }

    @Test
    void create_savedToDAO() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        service.create("Jane", "Doe", "Cardio");

        verify(trainerDAO, times(1)).save(any(Trainer.class));
    }

    @Test
    void create_isActiveByDefault() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());

        Trainer result = service.create("Jane", "Doe", "Cardio");

        assertTrue(result.getUser().isActive());
    }

    @Test
    void findByUsername_returnsTrainerOnCorrectCredentials() {
        Trainer trainer = trainerWithUsername("Jane.Doe");
        when(trainerDAO.findByUsername("Jane.Doe")).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = service.findByUsername("Jane.Doe", "pass123456");

        assertTrue(result.isPresent());
    }

    @Test
    void findByUsername_returnsEmptyOnWrongPassword() {
        Trainer trainer = trainerWithUsername("Jane.Doe");
        when(trainerDAO.findByUsername("Jane.Doe")).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = service.findByUsername("Jane.Doe", "wrongpass");

        assertTrue(result.isEmpty());
    }

    @Test
    void update_changesFieldsAndCallsDAO() {
        Trainer trainer = trainerWithUsername("Jane.Doe");
        when(trainerDAO.findByUsername("Jane.Doe")).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = service.update("Jane.Doe", "pass123456",
                "Jane", "Doe", "Cardio", true);

        assertTrue(result.isPresent());
        verify(trainerDAO).update(trainer);
    }

    @Test
    void create_usernameUniqueAcrossTrainees() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());
        Trainee existingTrainee = new Trainee();
        User u = new User();
        u.setUsername("Jane.Doe");
        existingTrainee.setUser(u);
        when(traineeDAO.findAll()).thenReturn(List.of(existingTrainee));

        Trainer result = service.create("Jane", "Doe", "Cardio");

        assertEquals("Jane.Doe1", result.getUser().getUsername());
    }
}
