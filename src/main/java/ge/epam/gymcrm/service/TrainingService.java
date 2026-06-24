package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TrainingDAO;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.domain.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDAO trainingDAO;

    @Autowired
    public void setTrainingDAO(TrainingDAO trainingDAO) {
        this.trainingDAO = trainingDAO;
    }

    public Training create(Long traineeId, Long trainerId, String name,
                           String typeName, LocalDate date, int durationMinutes) {
        log.info("Creating training: {}", name);
        Training training = new Training();
        training.setId(nextId());
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName(name);
        TrainingType type = new TrainingType();
        type.setTrainingTypeName(typeName);
        training.setTrainingType(type);
        training.setTrainingDate(date);
        training.setTrainingDuration(durationMinutes);
        trainingDAO.save(training);
        return training;
    }

    public Optional<Training> select(Long id) {
        log.debug("Selecting training with id: {}", id);
        return trainingDAO.findById(id);
    }

    private Long nextId() {
        return trainingDAO.findAll().stream()
                .mapToLong(Training::getId)
                .max().orElse(0L) + 1;
    }
}
