package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.User;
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

    @Mock private TraineeDAO traineeDAO;
    @Mock private TrainerDAO trainerDAO;

    @InjectMocks
    private TraineeService service;

    @BeforeEach
    void setUp() {
        when(trainerDAO.findAll()).thenReturn(Collections.emptyList());
    }

    private Trainee traineeWithUsername(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("pass123456");
        Trainee t = new Trainee();
        t.setUser(user);
        return t;
    }

    @Test
    void create_generatesCorrectUsername() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith", result.getUser().getUsername());
    }

    @Test
    void create_appendsSuffixWhenUsernameExists() {
        when(traineeDAO.findAll()).thenReturn(List.of(traineeWithUsername("John.Smith")));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith1", result.getUser().getUsername());
    }

    @Test
    void create_appendsIncrementingSuffixForMultipleDuplicates() {
        when(traineeDAO.findAll()).thenReturn(List.of(
                traineeWithUsername("John.Smith"),
                traineeWithUsername("John.Smith1")));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith2", result.getUser().getUsername());
    }

    @Test
    void create_passwordIs10CharsLong() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals(10, result.getUser().getPassword().length());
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

        assertTrue(result.getUser().isActive());
    }

    @Test
    void findByUsername_returnsTraineeOnCorrectCredentials() {
        Trainee trainee = traineeWithUsername("John.Smith");
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        Optional<Trainee> result = service.findByUsername("John.Smith", "pass123456");

        assertTrue(result.isPresent());
        verify(traineeDAO, times(2)).findByUsername("John.Smith");
    }

    @Test
    void findByUsername_returnsEmptyOnWrongPassword() {
        Trainee trainee = traineeWithUsername("John.Smith");
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        Optional<Trainee> result = service.findByUsername("John.Smith", "wrongpass");

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteByUsername_delegatesToDAO() {
        Trainee trainee = traineeWithUsername("John.Smith");
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        boolean result = service.deleteByUsername("John.Smith", "pass123456");

        assertTrue(result);
        verify(traineeDAO).delete(trainee);
    }

    @Test
    void update_changesFieldsAndCallsDAO() {
        Trainee trainee = traineeWithUsername("John.Smith");
        when(traineeDAO.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        Optional<Trainee> result = service.update("John.Smith", "pass123456",
                "John", "Smith", LocalDate.of(1995, 1, 1), "Berlin", true);

        assertTrue(result.isPresent());
        verify(traineeDAO).update(trainee);
    }

    @Test
    void create_usernameUniqueAcrossTrainers() {
        when(traineeDAO.findAll()).thenReturn(Collections.emptyList());
        Trainer existingTrainer = new Trainer();
        User u = new User();
        u.setUsername("John.Smith");
        existingTrainer.setUser(u);
        when(trainerDAO.findAll()).thenReturn(List.of(existingTrainer));

        Trainee result = service.create("John", "Smith", LocalDate.of(1995, 1, 1), "NYC");

        assertEquals("John.Smith1", result.getUser().getUsername());
    }
}
