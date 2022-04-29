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
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@Configuration
@PropertySource("classpath:application-job.properties") 
@EnableTransactionManagement
@EnableJpaRepositories(entityManagerFactoryRef = "catracaEntityManagerFactory",
		transactionManagerRef = "catracaTransactionManager", 
		basePackages = {"br.gov.ba.alba.repositorycatraca"})
public class CatracaDataSourceConfiguration {
	
	@Autowired
	private Environment environment;	
	

	@Bean(name = "dataSourceCatraca")
	public DataSource dataSource() {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName(environment.getProperty("catraca.database.driver"));
		dataSource.setUrl(environment.getProperty("catraca.datasource.url"));
		dataSource.setUsername(environment.getProperty("catraca.datasource.username"));
		dataSource.setPassword(environment.getProperty("catraca.datasource.password"));
		return dataSource;
	}
	
	@Bean(name = "catracaEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder, @Qualifier("dataSourceCatraca") DataSource dataSource) {
		return builder.dataSource(dataSource)
				      .packages("br.gov.ba.al.catraca")
				      .persistenceUnit("catraca")
				      .build();
	}
	
	@Bean(name = "catracaTransactionManager")
	public PlatformTransactionManager transactionManager(@Qualifier("catracaEntityManagerFactory") EntityManagerFactory catracaEntityManagerFactory) {
		return new JpaTransactionManager(catracaEntityManagerFactory);
	}
	
	
//	@Bean
//	public JpaVendorAdapter jpaVendorAdapter() {
//		HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
//		adapter.setDatabase(Database.SQL_SERVER);
//		adapter.setShowSql(true);
//		adapter.setDatabasePlatform("org.hibernate.dialect.SQLServer2012Dialect");
//		return adapter;		
//	}
//
//	@Bean
//	public SessionFactory sessionFactory(EntityManagerFactory entityManagerFactory){
//		return entityManagerFactory.unwrap(SessionFactory.class);
//	}
	
////	@Bean
////	public SessionFactory sessionFactory(DataSource datasource) {
////	    Properties properties = new Properties();
////	    properties.setProperty("spring.jpa.properties.hibernate.format_sql", "true");
////	    properties.setProperty("spring.jpa.properties.hibernate.dialect", "org.hibernate.dialect.SQLServer2012Dialect");
////	    return new LocalSessionFactoryBuilder(datasource)
////	    		 .scanPackages("hello")
////	             .addProperties(properties)
////	             .buildSessionFactory();
////	}
//	
//	
//	@Bean
//	public PlatformTransactionManager transactionManager() {
//	    HibernateTransactionManager transactionManager = new HibernateTransactionManager();
//	    transactionManager.setSessionFactory(sessionFactory(null));
//	    return transactionManager;
//	}


}