package ge.epam.gymcrm.facade;

import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.service.TraineeService;
import ge.epam.gymcrm.service.TrainerService;
import ge.epam.gymcrm.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class GymFacade {

    private static final Logger log = LoggerFactory.getLogger(GymFacade.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        log.info("GymFacade initialized");
    }

    // ── Trainee operations ──────────────────────────────────────────────────

    public Trainee createTrainee(String firstName, String lastName, LocalDate dob, String address) {
        return traineeService.create(firstName, lastName, dob, address);
    }

    public Optional<Trainee> getTraineeByUsername(String username, String password) {
        return traineeService.findByUsername(username, password);
    }

    public boolean changeTraineePassword(String username, String oldPassword, String newPassword) {
        return traineeService.changePassword(username, oldPassword, newPassword);
    }

    public Optional<Trainee> updateTrainee(String username, String password,
                                            String firstName, String lastName,
                                            LocalDate dob, String address, boolean isActive) {
        return traineeService.update(username, password, firstName, lastName, dob, address, isActive);
    }

    public boolean activateDeactivateTrainee(String username, String password, boolean isActive) {
        return traineeService.activateDeactivate(username, password, isActive);
    }

    public boolean deleteTraineeByUsername(String username, String password) {
        return traineeService.deleteByUsername(username, password);
    }

    public List<Training> getTraineeTrainings(String username, String password,
                                               LocalDate fromDate, LocalDate toDate,
                                               String trainerName, String trainingType) {
        return traineeService.getTrainings(username, password, fromDate, toDate, trainerName, trainingType);
    }

    public List<Trainer> updateTraineeTrainers(String username, String password, List<String> trainerUsernames) {
        return traineeService.updateTrainers(username, password, trainerUsernames);
    }

    public List<Trainer> getNotAssignedActiveTrainers(String username, String password) {
        return traineeService.getNotAssignedActiveTrainers(username, password);
    }

    // ── Trainer operations ──────────────────────────────────────────────────

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Optional<Trainer> getTrainerByUsername(String username, String password) {
        return trainerService.findByUsername(username, password);
    }

    public boolean changeTrainerPassword(String username, String oldPassword, String newPassword) {
        return trainerService.changePassword(username, oldPassword, newPassword);
    }

    public Optional<Trainer> updateTrainer(String username, String password,
                                            String firstName, String lastName,
                                            String specialization, boolean isActive) {
        return trainerService.update(username, password, firstName, lastName, specialization, isActive);
    }

    public boolean activateDeactivateTrainer(String username, String password, boolean isActive) {
        return trainerService.activateDeactivate(username, password, isActive);
    }

    public List<Training> getTrainerTrainings(String username, String password,
                                               LocalDate fromDate, LocalDate toDate, String traineeName) {
        return trainingService.getTrainerTrainings(username, password, fromDate, toDate, traineeName);
    }

    // ── Training operations ─────────────────────────────────────────────────

    public Optional<Training> addTraining(String trainerUsername, String trainerPassword,
                                           String traineeUsername, String trainingName,
                                           String typeName, LocalDate date, int durationMinutes) {
        return trainingService.addTraining(trainerUsername, trainerPassword, traineeUsername,
                trainingName, typeName, date, durationMinutes);
    }

    public Optional<Training> getTraining(Long id) {
        return trainingService.findById(id);
    }
}
