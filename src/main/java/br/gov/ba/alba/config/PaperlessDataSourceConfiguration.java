package br.gov.ba.alba.config;

import java.util.HashMap;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@PropertySource("classpath:application-job.properties") 
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "paperlessEntityManagerFactory",
		transactionManagerRef = "paperlessTransactionManager", 
		basePackages = {"br.gov.ba.alba.repositorypaperless"})
public class PaperlessDataSourceConfiguration {
	
	@Autowired
	private Environment environment;
	
	@Bean(name = "paperlessDataSource")
	public DataSource dataSource() {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName(environment.getProperty("paperless.database.driver"));
		dataSource.setUrl(environment.getProperty("paperless.datasource.url"));
		dataSource.setUsername(environment.getProperty("paperless.datasource.username"));
		dataSource.setPassword(environment.getProperty("paperless.datasource.password"));
		return dataSource;
	}

	@Bean(name = "paperlessEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean paperlessEntityManagerFactory(EntityManagerFactoryBuilder builder,
			@Qualifier("paperlessDataSource") DataSource dataSource) {

		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(dataSource);
		em.setPackagesToScan(new String[] { "br.gov.ba.al.paperless" });		

		HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		em.setJpaVendorAdapter(vendorAdapter);
		HashMap<String, Object> properties = new HashMap<>();
		properties.put("hibernate.dialect", "org.hibernate.dialect.MySQL57Dialect");
		em.setJpaPropertyMap(properties);

		return em;			
	}

	@Bean(name = "paperlessTransactionManager")
	public PlatformTransactionManager paperlessTransactionManager(@Qualifier("paperlessEntityManagerFactory") EntityManagerFactory paperlessEntityManagerFactory) {
		return new JpaTransactionManager(paperlessEntityManagerFactory);
	}
	
//	 @Bean
//     public PlatformTransactionManager paperlessTransactionManager(@Qualifier("paperlessEntityManagerFactory") EntityManagerFactory paperlessEntityManagerFactory) {
//         JpaTransactionManager transactionManager
//                 = new JpaTransactionManager();
//         transactionManager.setEntityManagerFactory(
//        		 (EntityManagerFactory) new JpaTransactionManager(paperlessEntityManagerFactory));
//         return transactionManager;
//     }		
}