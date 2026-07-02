package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.dao.TrainingDAO;
import ge.epam.gymcrm.dao.TrainingTypeDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.domain.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDAO trainingDAO;
    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;
    private TrainingTypeDAO trainingTypeDAO;

    @Autowired
    public void setTrainingDAO(TrainingDAO trainingDAO) { this.trainingDAO = trainingDAO; }

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }

    @Autowired
    public void setTrainingTypeDAO(TrainingTypeDAO trainingTypeDAO) { this.trainingTypeDAO = trainingTypeDAO; }

    public Optional<Training> addTraining(String trainerUsername, String trainerPassword,
                                           String traineeUsername, String trainingName,
                                           String typeName, LocalDate date, int durationMinutes) {
        Trainer trainer = trainerDAO.findByUsername(trainerUsername)
                .filter(t -> t.getUser().getPassword().equals(trainerPassword))
                .orElse(null);
        if (trainer == null) {
            log.warn("Authentication failed for trainer: {}", trainerUsername);
            return Optional.empty();
        }

        Trainee trainee = traineeDAO.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + traineeUsername));
        TrainingType type = trainingTypeDAO.findByName(typeName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + typeName));

        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName(trainingName);
        training.setTrainingType(type);
        training.setTrainingDate(date);
        training.setTrainingDuration(durationMinutes);
        trainingDAO.save(training);
        log.info("Training '{}' added by trainer {}", trainingName, trainerUsername);
        return Optional.of(training);
    }

    public List<Training> getTrainerTrainings(String username, String password,
                                               LocalDate fromDate, LocalDate toDate, String traineeName) {
        Trainer trainer = trainerDAO.findByUsername(username)
                .filter(t -> t.getUser().getPassword().equals(password))
                .orElse(null);
        if (trainer == null) return List.of();
        return trainerDAO.findTrainings(trainer.getId(), fromDate, toDate, traineeName);
    }

    public Optional<Training> findById(Long id) {
        return trainingDAO.findById(id);
    }
}
