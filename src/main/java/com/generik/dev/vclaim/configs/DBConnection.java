package com.generik.dev.vclaim.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import io.r2dbc.mssql.MssqlConnectionConfiguration;
import io.r2dbc.mssql.MssqlConnectionFactory;
import io.r2dbc.spi.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableR2dbcRepositories
@PropertySource("classpath:db.properties")
@Slf4j
public class DBConnection extends AbstractR2dbcConfiguration {

    @Value("${db_host}")
    private String host;
    @Value("${db_port}")
    private Integer port;
    @Value("${db_name}")
    private String database;
    @Value("${db_username}")
    private String username;
    @Value("${db_password}")
    private String password;

    @Bean
    @Override
    public ConnectionFactory connectionFactory() {
        log.info("Connecting to database '{}'...", database);
        return new MssqlConnectionFactory(MssqlConnectionConfiguration.builder()
                .host(host)
                .port(port)
                .database(database)
                .username(username)
                .password(password)
                .build());
    }
}

