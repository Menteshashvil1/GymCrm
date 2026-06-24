package ge.epam.gymcrm.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "ge.epam.gymcrm")
@PropertySource("classpath:application.properties")
public class AppConfig {

}
