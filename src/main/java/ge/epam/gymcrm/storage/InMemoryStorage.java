package ge.epam.gymcrm.storage;

import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.domain.TrainingType;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.Map;

@Component
public class InMemoryStorage {

    private static final Logger log = LoggerFactory.getLogger(InMemoryStorage.class);

    private Map<Long, Object> traineeStorage;
    private Map<Long, Object> trainerStorage;
    private Map<Long, Object> trainingStorage;

    @Value("${storage.filepath}")
    private String filePath;

    @Autowired
    public void setTraineeStorage(@Qualifier("traineeStorage") Map<Long, Object> traineeStorage) {
        this.traineeStorage = traineeStorage;
    }

    @Autowired
    public void setTrainerStorage(@Qualifier("trainerStorage") Map<Long, Object> trainerStorage) {
        this.trainerStorage = trainerStorage;
    }

    @Autowired
    public void setTrainingStorage(@Qualifier("trainingStorage") Map<Long, Object> trainingStorage) {
        this.trainingStorage = trainingStorage;
    }

    @PostConstruct
    public void init() {
        log.info("Initializing storage from file: {}", filePath);

        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            reader.lines()
                  .filter(line -> !line.isBlank())
                  .forEach(this::parseLine);

        } catch (Exception e) {
            log.warn("Could not load initial data: {}", e.getMessage());
        }

        log.info("Storage initialized. Trainers: {}, Trainees: {}, Trainings: {}",
                trainerStorage.size(), traineeStorage.size(), trainingStorage.size());
    }

    private void parseLine(String line) {
        String[] parts = line.split("\\|");
        switch (parts[0]) {
            case "TRAINER" -> {
                Trainer t = new Trainer();
                t.setUserId(Long.parseLong(parts[1]));
                t.setFirstName(parts[2]);
                t.setLastName(parts[3]);
                t.setUsername(parts[2] + "." + parts[3]);
                t.setSpecialization(parts[4]);
                t.setActive(true);
                trainerStorage.put(t.getUserId(), t);
            }
            case "TRAINEE" -> {
                Trainee t = new Trainee();
                t.setUserId(Long.parseLong(parts[1]));
                t.setFirstName(parts[2]);
                t.setLastName(parts[3]);
                t.setUsername(parts[2] + "." + parts[3]);
                t.setDateOfBirth(LocalDate.parse(parts[4]));
                t.setAddress(parts[5]);
                t.setActive(true);
                traineeStorage.put(t.getUserId(), t);
            }
            case "TRAINING" -> {
                Training t = new Training();
                t.setId(Long.parseLong(parts[1]));
                t.setTraineeId(Long.parseLong(parts[2]));
                t.setTrainerId(Long.parseLong(parts[3]));
                t.setTrainingName(parts[4]);
                TrainingType tt = new TrainingType();
                tt.setTrainingTypeName(parts[5]);
                t.setTrainingType(tt);
                t.setTrainingDate(LocalDate.parse(parts[6]));
                t.setTrainingDuration(Integer.parseInt(parts[7]));
                trainingStorage.put(t.getId(), t);
            }
            default -> log.warn("Unknown record type: {}", parts[0]);
        }
    }
}
