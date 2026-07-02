package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.dao.TrainingDAO;
import ge.epam.gymcrm.dao.TrainingTypeDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.domain.TrainingType;
import ge.epam.gymcrm.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock private TrainingDAO trainingDAO;
    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;
    @Mock private TrainingTypeDAO trainingTypeDAO;

    @InjectMocks
    private TrainingService service;

    private Trainer trainer;
    private Trainee trainee;
    private TrainingType cardio;

    @BeforeEach
    void setUp() {
        User trainerUser = new User();
        trainerUser.setUsername("Mike.Ross");
        trainerUser.setPassword("trainerPass");
        trainerUser.setActive(true);
        trainer = new Trainer();
        trainer.setUser(trainerUser);

        User traineeUser = new User();
        traineeUser.setUsername("John.Smith");
        traineeUser.setPassword("traineePass");
        traineeUser.setActive(true);
        trainee = new Trainee();
        trainee.setUser(traineeUser);

        cardio = new TrainingType();
        cardio.setTrainingTypeName("Cardio");
    }

    @Test
    void addTraining_setsAllFields() {
        when(trainerDAO.findByUsername("Mike.Ross")).thenReturn(Optional.of(trainer));
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));
        when(trainingTypeDAO.findByName("Cardio")).thenReturn(Optional.of(cardio));

        Optional<Training> result = service.addTraining(
                "Mike.Ross", "trainerPass", "John.Smith",
                "Morning Run", "Cardio", LocalDate.of(2026, 7, 1), 45);

        assertTrue(result.isPresent());
        assertEquals("Morning Run", result.get().getTrainingName());
        assertEquals(45, result.get().getTrainingDuration());
        assertEquals("Cardio", result.get().getTrainingType().getTrainingTypeName());
    }

    @Test
    void addTraining_savedToDAO() {
        when(trainerDAO.findByUsername("Mike.Ross")).thenReturn(Optional.of(trainer));
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));
        when(trainingTypeDAO.findByName("Cardio")).thenReturn(Optional.of(cardio));

        service.addTraining("Mike.Ross", "trainerPass", "John.Smith",
                "Morning Run", "Cardio", LocalDate.now(), 45);

        verify(trainingDAO, times(1)).save(any(Training.class));
    }

    @Test
    void addTraining_returnsEmptyOnWrongTrainerPassword() {
        when(trainerDAO.findByUsername("Mike.Ross")).thenReturn(Optional.of(trainer));

        Optional<Training> result = service.addTraining(
                "Mike.Ross", "wrongPass", "John.Smith",
                "Morning Run", "Cardio", LocalDate.now(), 45);

        assertTrue(result.isEmpty());
        verifyNoInteractions(trainingDAO);
    }

    @Test
    void findById_delegatesToDAO() {
        Training training = new Training();
        training.setId(1L);
        when(trainingDAO.findById(1L)).thenReturn(Optional.of(training));

        Optional<Training> result = service.findById(1L);

        assertTrue(result.isPresent());
        verify(trainingDAO).findById(1L);
    }

    @Test
    void findById_returnsEmptyWhenNotFound() {
        when(trainingDAO.findById(99L)).thenReturn(Optional.empty());

        Optional<Training> result = service.findById(99L);

        assertTrue(result.isEmpty());
    }
}
