package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.domain.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TrainerDAO trainerDAO;
    private TraineeDAO traineeDAO;

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) {
        this.trainerDAO = trainerDAO;
    }

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) {
        this.traineeDAO = traineeDAO;
    }

    public Trainer create(String firstName, String lastName, String specialization) {
        log.info("Creating trainer: {} {}", firstName, lastName);
        Trainer trainer = new Trainer();
        trainer.setUserId(nextId());
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setUsername(generateUsername(firstName, lastName));
        trainer.setPassword(generatePassword());
        trainer.setActive(true);
        trainer.setSpecialization(specialization);
        trainerDAO.save(trainer);
        log.debug("Trainer created with username: {}", trainer.getUsername());
        return trainer;
    }

    public Optional<Trainer> select(Long id) {
        log.debug("Selecting trainer with id: {}", id);
        return trainerDAO.findById(id);
    }

    public void update(Trainer trainer) {
        log.info("Updating trainer: {}", trainer.getUsername());
        trainerDAO.update(trainer);
    }

    private String generateUsername(String firstName, String lastName) {
        String base = firstName + "." + lastName;
        Set<String> existing = allUsernames();
        if (!existing.contains(base)) return base;
        int i = 1;
        while (existing.contains(base + i)) i++;
        return base + i;
    }

    private Set<String> allUsernames() {
        Set<String> usernames = trainerDAO.findAll().stream()
                .map(Trainer::getUsername)
                .collect(Collectors.toSet());
        traineeDAO.findAll().stream()
                .map(t -> t.getUsername())
                .forEach(usernames::add);
        return usernames;
    }

    private String generatePassword() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        return sb.toString();
    }

    private Long nextId() {
        return trainerDAO.findAll().stream()
                .mapToLong(Trainer::getUserId)
                .max().orElse(0L) + 1;
    }
}
