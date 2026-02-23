package com.transaction.report.export.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import lombok.extern.slf4j.Slf4j;

//Secondary(read) database configuration file
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.transaction.report.export.repo.read", // Repository package
		entityManagerFactoryRef = "readEntityManagerFactory", transactionManagerRef = "readTransactionManager")
@Slf4j
public class SecondaryDatabaseConfig {

	@Autowired
	private ReadDataSourceProperties readDataSourceProperties;

	@Bean(name = "readDataSource")
	@ConfigurationProperties(prefix = "spring.datasource.read")
	public DataSource dataSource() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setUrl(readDataSourceProperties.getUrl());
		dataSource.setUsername(readDataSourceProperties.getUsername());
		dataSource.setPassword(readDataSourceProperties.getPassword());
		dataSource.setDriverClassName(readDataSourceProperties.getDriverClassName());
		log.info("Write DataSource initialized with URL: " + dataSource.getUrl());
		return dataSource;
	}

	@Bean(name = "readEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource());
		bean.setPackagesToScan("com.transaction.report.export.entity");

		HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
		bean.setJpaVendorAdapter(adapter);

		Map<String, String> props = new HashMap<>();
		props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
		props.put("hibernate.hbm2ddl.auto", "none");
		props.put("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");

		bean.setJpaPropertyMap(props);

		return bean;
	}

	@Bean(name = "readTransactionManager")
	public PlatformTransactionManager transactionManager() {
		JpaTransactionManager manager = new JpaTransactionManager();
		manager.setEntityManagerFactory(entityManagerFactory().getObject());
		return manager;
	}
	 @Bean(name = "readJdbcTemplate")
	    public JdbcTemplate secondaryJdbcTemplate(@Qualifier("readDataSource") DataSource ds) {
	        return new JdbcTemplate(ds);
	    }
}
