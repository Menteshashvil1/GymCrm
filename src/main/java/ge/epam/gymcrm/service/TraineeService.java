package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.domain.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) {
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) {
        this.trainerDAO = trainerDAO;
    }

    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating trainee: {} {}", firstName, lastName);
        Trainee trainee = new Trainee();
        trainee.setUserId(nextId());
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setUsername(generateUsername(firstName, lastName));
        trainee.setPassword(generatePassword());
        trainee.setActive(true);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        traineeDAO.save(trainee);
        log.debug("Trainee created with username: {}", trainee.getUsername());
        return trainee;
    }

    public Optional<Trainee> select(Long id) {
        log.debug("Selecting trainee with id: {}", id);
        return traineeDAO.findById(id);
    }

    public void update(Trainee trainee) {
        log.info("Updating trainee: {}", trainee.getUsername());
        traineeDAO.update(trainee);
    }

    public void delete(Long id) {
        log.info("Deleting trainee with id: {}", id);
        traineeDAO.delete(id);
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
        Set<String> usernames = traineeDAO.findAll().stream()
                .map(Trainee::getUsername)
                .collect(Collectors.toSet());
        trainerDAO.findAll().stream()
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
        return traineeDAO.findAll().stream()
                .mapToLong(Trainee::getUserId)
                .max().orElse(0L) + 1;
    }
}
