package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.dao.TrainingTypeDAO;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.domain.TrainingType;
import ge.epam.gymcrm.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TrainerDAO trainerDAO;
    private TraineeDAO traineeDAO;
    private TrainingTypeDAO trainingTypeDAO;

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }

    @Autowired
    public void setTrainingTypeDAO(TrainingTypeDAO trainingTypeDAO) { this.trainingTypeDAO = trainingTypeDAO; }

    public Trainer create(String firstName, String lastName, String specializationName) {
        log.info("Creating trainer: {} {}", firstName, lastName);
        TrainingType type = trainingTypeDAO.findByName(specializationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown specialization: " + specializationName));

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(generateUsername(firstName, lastName));
        user.setPassword(generatePassword());
        user.setActive(true);

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(type);
        trainerDAO.save(trainer);
        log.debug("Trainer created with username: {}", user.getUsername());
        return trainer;
    }

    public Optional<Trainer> findByUsername(String username, String password) {
        if (!authenticate(username, password)) return Optional.empty();
        return trainerDAO.findByUsername(username);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (!authenticate(username, oldPassword)) return false;
        Trainer trainer = trainerDAO.findByUsername(username).orElseThrow();
        trainer.getUser().setPassword(newPassword);
        trainerDAO.update(trainer);
        log.info("Password changed for trainer: {}", username);
        return true;
    }

    public Optional<Trainer> update(String username, String password,
                                     String firstName, String lastName,
                                     String specializationName, boolean isActive) {
        if (!authenticate(username, password)) return Optional.empty();
        TrainingType type = trainingTypeDAO.findByName(specializationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown specialization: " + specializationName));
        Trainer trainer = trainerDAO.findByUsername(username).orElseThrow();
        trainer.getUser().setFirstName(firstName);
        trainer.getUser().setLastName(lastName);
        trainer.getUser().setActive(isActive);
        trainer.setSpecialization(type);
        trainerDAO.update(trainer);
        log.info("Updated trainer: {}", username);
        return Optional.of(trainer);
    }

    public boolean activateDeactivate(String username, String password, boolean isActive) {
        if (!authenticate(username, password)) return false;
        Trainer trainer = trainerDAO.findByUsername(username).orElseThrow();
        trainer.getUser().setActive(isActive);
        trainerDAO.update(trainer);
        log.info("Trainer {} isActive={}", username, isActive);
        return true;
    }

    public List<Training> getTrainings(String username, String password,
                                        LocalDate fromDate, LocalDate toDate, String traineeName) {
        if (!authenticate(username, password)) return List.of();
        Trainer trainer = trainerDAO.findByUsername(username).orElseThrow();
        return trainerDAO.findTrainings(trainer.getId(), fromDate, toDate, traineeName);
    }

    private boolean authenticate(String username, String password) {
        return trainerDAO.findByUsername(username)
                .map(t -> t.getUser().getPassword().equals(password))
                .orElse(false);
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
        Set<String> names = trainerDAO.findAll().stream()
                .map(t -> t.getUser().getUsername())
                .collect(Collectors.toSet());
        traineeDAO.findAll().stream()
                .map(t -> t.getUser().getUsername())
                .forEach(names::add);
        return names;
    }

    private String generatePassword() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        return sb.toString();
    }
}
