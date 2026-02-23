package com.transaction.report.export.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableJpaRepositories(basePackages = "com.transaction.report.export.repo.write", // Repository package
		entityManagerFactoryRef = "writeEntityManagerFactory", transactionManagerRef = "writeTransactionManager")
@EnableTransactionManagement
@Slf4j
public class PrimaryDatabaseConfig {

	@Autowired
	private WriteDataSourceProperties writeDataSourceProperties;

	@Primary
	@Bean(name = "writeDataSource")
	public DataSource dataSource() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setUrl(writeDataSourceProperties.getUrl());
		dataSource.setUsername(writeDataSourceProperties.getUsername());
		dataSource.setPassword(writeDataSourceProperties.getPassword());
		dataSource.setDriverClassName(writeDataSourceProperties.getDriverClassName());
		log.info("Write DataSource initialized with URL: " + dataSource.getUrl());
		return dataSource;
	}

	@Primary
	@Bean(name = "writeEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean entityManagerFactoryBean() {
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource());
		bean.setPackagesToScan("com.transaction.report.export.entity");

		HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
		bean.setJpaVendorAdapter(adapter);

		Map<String, String> props = new HashMap<>();
		props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
		props.put("hibernate.hbm2ddl.auto", "update");
		props.put("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");

		bean.setJpaPropertyMap(props);

		return bean;
	}

	@Primary
	@Bean(name = "writeTransactionManager")
	public PlatformTransactionManager transactionManager() {
		JpaTransactionManager manager = new JpaTransactionManager();
		manager.setEntityManagerFactory(entityManagerFactoryBean().getObject());
		return manager;
	}
	 @Bean(name = "primaryJdbcTemplate")
	    public JdbcTemplate primaryJdbcTemplate(@Qualifier("writeDataSource") DataSource ds) {
	        return new JdbcTemplate(ds);
	    }
}