package ge.epam.gymcrm;

import ge.epam.gymcrm.config.AppConfig;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.facade.GymFacade;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        GymFacade facade = context.getBean(GymFacade.class);

        Trainer trainer = facade.createTrainer("Mike", "Ross", "Cardio");
        String trainerPass = trainer.getUser().getPassword();
        System.out.println("Created trainer: " + trainer.getUser().getUsername() + " / " + trainerPass);

        Trainee trainee = facade.createTrainee("John", "Smith", LocalDate.of(1995, 5, 10), "Tbilisi");
        String traineePass = trainee.getUser().getPassword();
        System.out.println("Created trainee: " + trainee.getUser().getUsername() + " / " + traineePass);

        Trainee trainee2 = facade.createTrainee("John", "Smith", LocalDate.of(1998, 3, 20), "Batumi");
        System.out.println("Duplicate trainee gets suffix: " + trainee2.getUser().getUsername());

        Optional<Training> training = facade.addTraining(
                trainer.getUser().getUsername(), trainerPass,
                trainee.getUser().getUsername(),
                "Morning Cardio", "Cardio", LocalDate.now(), 60);
        training.ifPresent(t -> System.out.println("Training created: " + t.getTrainingName()));

        facade.getTraineeByUsername(trainee.getUser().getUsername(), traineePass)
              .ifPresent(t -> System.out.println("Found trainee: " + t.getUser().getUsername()));

        List<Trainer> free = facade.getNotAssignedActiveTrainers(
                trainee.getUser().getUsername(), traineePass);
        System.out.println("Unassigned active trainers: " + free.size());

        facade.deleteTraineeByUsername(trainee.getUser().getUsername(), traineePass);
        System.out.println("Deleted trainee: " + trainee.getUser().getUsername());
    }
}
