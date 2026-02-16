package com.bos.t24.config;

import com.bos.t24.properties.OracleUcpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Properties;

@Slf4j
@Configuration
@RequiredArgsConstructor
@Profile("test")
public class UcpDataSourceConfig {

    public static final String CACHE_SIZE = "oracle.jdbc.implicitStatementCacheSize";
    public static final String DISABLE_OOB = "oracle.net.disableOob";
    public static final String READ_TIMEOUT = "oracle.jdbc.ReadTimeout";
    public static final String CONNECT_TIMEOUT = "oracle.net.CONNECT_TIMEOUT";

    private final OracleUcpProperties props;

    @Bean
    @Primary
    public DataSource dataSource() throws SQLException {

        log.info("Initializing Oracle UCP DataSource for pool: {}", props.getConnectionPoolName());

        PoolDataSource pds = PoolDataSourceFactory.getPoolDataSource();

        pds.setURL(props.getUrl());
        pds.setUser(props.getUser());
        pds.setPassword(props.getPassword());
        pds.setConnectionFactoryClassName(props.getConnectionFactoryClassName());
        pds.setConnectionPoolName(props.getConnectionPoolName());

        pds.setInactiveConnectionTimeout(props.getInactiveConnectionTimeout());
        pds.setTimeToLiveConnectionTimeout(props.getTimeToLiveConnectionTimeout());
        pds.setAbandonedConnectionTimeout(props.getAbandonedConnectionTimeout());

        pds.setInitialPoolSize(props.getInitialPoolSize());
        pds.setMinPoolSize(props.getMinPoolSize());
        pds.setMaxPoolSize(props.getMaxPoolSize());

        pds.setFastConnectionFailoverEnabled(props.isFastConnectionFailoverEnabled());

        if (props.getOnsConfiguration() != null && !props.getOnsConfiguration().isBlank()) {
            pds.setONSConfiguration(props.getOnsConfiguration());
        }

        pds.setValidateConnectionOnBorrow(props.isValidateConnectionOnBorrow());

        if (props.getSqlForValidateConnection() != null) {
            pds.setSQLForValidateConnection(props.getSqlForValidateConnection());
        }

        Properties properties = new Properties();
        properties.setProperty(CONNECT_TIMEOUT, props.getConnectionTimeoutMs());
        properties.setProperty(READ_TIMEOUT, props.getReadTimeoutMs());
        properties.setProperty(CACHE_SIZE, props.getImplicitStatementCacheSize());
        properties.setProperty(DISABLE_OOB, props.getDisableOob());

        pds.setConnectionProperties(properties);

        log.info(
                "Oracle UCP DataSource initialized successfully - Pool: {}, Min: {}, Max: {}",
                props.getConnectionPoolName(),
                props.getMinPoolSize(),
                props.getMaxPoolSize()
        );

        return pds;
    }
}
