package ge.epam.gymcrm.config;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableTransactionManagement
public class HibernateConfig {

    @Value("${db.url}")       private String dbUrl;
    @Value("${db.username}")  private String dbUsername;
    @Value("${db.password}")  private String dbPassword;
    @Value("${db.driver}")    private String dbDriver;

    @Value("${hibernate.dialect}")       private String dialect;
    @Value("${hibernate.hbm2ddl.auto}")  private String hbm2ddl;
    @Value("${hibernate.show_sql}")      private String showSql;
    @Value("${hibernate.format_sql}")    private String formatSql;

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName(dbDriver);
        ds.setUrl(dbUrl);
        ds.setUsername(dbUsername);
        ds.setPassword(dbPassword);
        return ds;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        LocalSessionFactoryBean sf = new LocalSessionFactoryBean();
        sf.setDataSource(dataSource);
        sf.setPackagesToScan("ge.epam.gymcrm.domain");
        sf.setHibernateProperties(hibernateProperties());
        return sf;
    }

    @Bean
    public PlatformTransactionManager transactionManager(SessionFactory sessionFactory) {
        return new HibernateTransactionManager(sessionFactory);
    }

    private Properties hibernateProperties() {
        Properties p = new Properties();
        p.put("hibernate.dialect", dialect);
        p.put("hibernate.hbm2ddl.auto", hbm2ddl);
        p.put("hibernate.show_sql", showSql);
        p.put("hibernate.format_sql", formatSql);
        return p;
    }
}
