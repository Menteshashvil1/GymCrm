package ge.epam.gymcrm.service;

import ge.epam.gymcrm.dao.TraineeDAO;
import ge.epam.gymcrm.dao.TrainerDAO;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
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
public class TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) { this.traineeDAO = traineeDAO; }

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) { this.trainerDAO = trainerDAO; }

    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating trainee: {} {}", firstName, lastName);
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(generateUsername(firstName, lastName));
        user.setPassword(generatePassword());
        user.setActive(true);

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        traineeDAO.save(trainee);
        log.debug("Trainee created with username: {}", user.getUsername());
        return trainee;
    }

    public Optional<Trainee> findByUsername(String username, String password) {
        if (!authenticate(username, password)) return Optional.empty();
        return traineeDAO.findByUsername(username);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (!authenticate(username, oldPassword)) return false;
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        trainee.getUser().setPassword(newPassword);
        traineeDAO.update(trainee);
        log.info("Password changed for trainee: {}", username);
        return true;
    }

    public Optional<Trainee> update(String username, String password,
                                     String firstName, String lastName,
                                     LocalDate dateOfBirth, String address, boolean isActive) {
        if (!authenticate(username, password)) return Optional.empty();
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        trainee.getUser().setFirstName(firstName);
        trainee.getUser().setLastName(lastName);
        trainee.getUser().setActive(isActive);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        traineeDAO.update(trainee);
        log.info("Updated trainee: {}", username);
        return Optional.of(trainee);
    }

    public boolean activateDeactivate(String username, String password, boolean isActive) {
        if (!authenticate(username, password)) return false;
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        trainee.getUser().setActive(isActive);
        traineeDAO.update(trainee);
        log.info("Trainee {} isActive={}", username, isActive);
        return true;
    }

    public boolean deleteByUsername(String username, String password) {
        if (!authenticate(username, password)) return false;
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        traineeDAO.delete(trainee);
        log.info("Deleted trainee: {}", username);
        return true;
    }

    public List<Training> getTrainings(String username, String password,
                                        LocalDate fromDate, LocalDate toDate,
                                        String trainerName, String trainingType) {
        if (!authenticate(username, password)) return List.of();
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        return traineeDAO.findTrainings(trainee.getId(), fromDate, toDate, trainerName, trainingType);
    }

    public List<Trainer> updateTrainers(String username, String password, List<String> trainerUsernames) {
        if (!authenticate(username, password)) return List.of();
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        List<Trainer> newTrainers = trainerUsernames.stream()
                .map(u -> trainerDAO.findByUsername(u).orElseThrow())
                .collect(Collectors.toList());
        trainee.setTrainers(newTrainers);
        traineeDAO.update(trainee);
        log.info("Updated trainer list for trainee: {}", username);
        return trainee.getTrainers();
    }

    public List<Trainer> getNotAssignedActiveTrainers(String username, String password) {
        if (!authenticate(username, password)) return List.of();
        Trainee trainee = traineeDAO.findByUsername(username).orElseThrow();
        return traineeDAO.findNotAssignedActiveTrainers(trainee.getId());
    }

    private boolean authenticate(String username, String password) {
        return traineeDAO.findByUsername(username)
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
        Set<String> names = traineeDAO.findAll().stream()
                .map(t -> t.getUser().getUsername())
                .collect(Collectors.toSet());
        trainerDAO.findAll().stream()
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
