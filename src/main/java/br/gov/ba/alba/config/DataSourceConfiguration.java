package br.gov.ba.alba.config;


import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@Configuration
@PropertySource("classpath:application-job.properties") 
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "entityManagerFactory",
		transactionManagerRef = "transactionManager", 
		basePackages = {"br.gov.ba.alba.repository"})
public class DataSourceConfiguration {
	
	@Autowired
	private Environment environment;	
	
	@Primary
	@Bean(name = "dataSource")
	public DataSource dataSource() {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName(environment.getProperty("database.driver"));
		dataSource.setUrl(environment.getProperty("database.url"));
		dataSource.setUsername(environment.getProperty("database.username"));
		dataSource.setPassword(environment.getProperty("database.password"));
		return dataSource;
	}
	
	@Primary
	@Bean(name = "entityManagerFactory")
	public LocalContainerEntityManagerFactoryBean 
	       entityManagerFactory(EntityManagerFactoryBuilder builder,
	    		   @Qualifier("dataSource") DataSource dataSource) {
		return builder.dataSource(dataSource)
				      .packages("br.gov.ba.al.albamodel")
				      .persistenceUnit("producao")
				      .build();
	}
	
	@Bean
	public JpaVendorAdapter jpaVendorAdapter() {
		HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
		adapter.setDatabase(Database.SQL_SERVER);
		adapter.setShowSql(false);
		adapter.setDatabasePlatform("org.hibernate.dialect.SQLServer2012Dialect");
		return adapter;		
	}
	
	@Bean
	public SessionFactory sessionFactory(EntityManagerFactory entityManagerFactory){
		return entityManagerFactory.unwrap(SessionFactory.class);
	}	
	
	
	
//	@Bean
//	public SessionFactory sessionFactory(DataSource datasource) {
//	    Properties properties = new Properties();
//	    properties.setProperty("spring.jpa.properties.hibernate.format_sql", "true");
//	    properties.setProperty("spring.jpa.properties.hibernate.dialect", "org.hibernate.dialect.SQLServer2012Dialect");
//	    return new LocalSessionFactoryBuilder(datasource)
//	    		 .scanPackages("hello")
//	             .addProperties(properties)
//	             .buildSessionFactory();
//	}
	
//	
//	@Bean
//	public PlatformTransactionManager transactionManager() {
//	    HibernateTransactionManager transactionManager = new HibernateTransactionManager();
//	    transactionManager.setSessionFactory(sessionFactory(null));
//	    return transactionManager;
//	}


}