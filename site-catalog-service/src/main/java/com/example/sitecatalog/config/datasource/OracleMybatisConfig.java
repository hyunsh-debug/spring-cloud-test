package com.example.sitecatalog.config.datasource;

import javax.sql.DataSource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;


@Configuration
@MapperScan(
//		value = {"com.example.sitecatalog.mapper.oracle"},
		annotationClass = Mapper.class,
		basePackages = {"com"},
		sqlSessionFactoryRef = "oracleDbcpSqlSessionFactory")
public class OracleMybatisConfig {
	
    @Value("${spring.mybatis.config}")
    private String config;

    @Value("${spring.mybatis.oracle-mapper}")
    private String mapper;

	@Value("${spring.profiles.active}")
	private String activeProfile;

    //기존 오라클 SqlSessionFactory
	@Bean(name = "oracleDbcpSqlSessionFactory")
	@Primary
	public SqlSessionFactory oraDbcpSqlSessionFactory(@Qualifier("oracleDataSource") DataSource dataSource, ApplicationContext applicationContext) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();

		// local환경에서는 RefreshableSqlSessionFactoryBean 을 사용한다. (서버 재기동없이 sql 자동 refresh.)
		if (activeProfile.contains("local")) {
			sqlSessionFactoryBean = new RefreshableSqlSessionFactoryBean();
			((RefreshableSqlSessionFactoryBean)sqlSessionFactoryBean).setInterval(500);
		}
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setConfigLocation(applicationContext.getResource(config));
        sqlSessionFactoryBean.setMapperLocations(applicationContext.getResources(mapper));
        return sqlSessionFactoryBean.getObject();
		
	}

	@Bean(name = "oracleSqlSessiontemplate")
	@Primary
	public SqlSessionTemplate oraSqlSessionTemplate(@Qualifier("oracleDbcpSqlSessionFactory") SqlSessionFactory oraDbcpSqlSessionFactory){
		return new SqlSessionTemplate(oraDbcpSqlSessionFactory);
	}
}
