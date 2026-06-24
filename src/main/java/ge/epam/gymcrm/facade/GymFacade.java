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

    public Trainee createTrainee(String firstName, String lastName, LocalDate dob, String address) {
        return traineeService.create(firstName, lastName, dob, address);
    }

    public Optional<Trainee> getTrainee(Long id) {
        return traineeService.select(id);
    }

    public void updateTrainee(Trainee trainee) {
        traineeService.update(trainee);
    }

    public void deleteTrainee(Long id) {
        traineeService.delete(id);
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Optional<Trainer> getTrainer(Long id) {
        return trainerService.select(id);
    }

    public void updateTrainer(Trainer trainer) {
        trainerService.update(trainer);
    }

    public Training createTraining(Long traineeId, Long trainerId, String name,
                                   String typeName, LocalDate date, int durationMinutes) {
        return trainingService.create(traineeId, trainerId, name, typeName, date, durationMinutes);
    }

    public Optional<Training> getTraining(Long id) {
        return trainingService.select(id);
    }
}
