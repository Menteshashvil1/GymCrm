package ge.epam.gymcrm;

import ge.epam.gymcrm.config.AppConfig;
import ge.epam.gymcrm.domain.Trainee;
import ge.epam.gymcrm.domain.Trainer;
import ge.epam.gymcrm.domain.Training;
import ge.epam.gymcrm.facade.GymFacade;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        GymFacade facade = context.getBean(GymFacade.class);

        Trainer trainer = facade.createTrainer("Mike", "Ross", "Strength");
        System.out.println("Created trainer: " + trainer.getUsername() + " / " + trainer.getPassword());

        Trainee trainee = facade.createTrainee("John", "Smith", LocalDate.of(1995, 5, 10), "Tbilisi");
        System.out.println("Created trainee: " + trainee.getUsername() + " / " + trainee.getPassword());

        Trainee trainee2 = facade.createTrainee("John", "Smith", LocalDate.of(1998, 3, 20), "Batumi");
        System.out.println("Created trainee (duplicate): " + trainee2.getUsername());

        Training training = facade.createTraining(trainee.getUserId(), trainer.getUserId(),
                "Morning Session", "Strength", LocalDate.now(), 60);
        System.out.println("Created training: " + training.getTrainingName());

        facade.getTrainee(trainee.getUserId())
              .ifPresent(t -> System.out.println("Found trainee: " + t.getUsername()));

        facade.deleteTrainee(trainee.getUserId());
        System.out.println("Deleted trainee: " + trainee.getUsername());
    }
}
