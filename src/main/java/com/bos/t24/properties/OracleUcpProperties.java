package com.bos.t24.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "oracle.ucp")
public class OracleUcpProperties {

    private String url;
    private String user;
    private String password;
    private String connectionPoolName;

    private int initialPoolSize;
    private int minPoolSize;
    private int maxPoolSize;

    private boolean fastConnectionFailoverEnabled;
    private boolean validateConnectionOnBorrow;

    private String sqlForValidateConnection;
    private String connectionFactoryClassName;

    private int inactiveConnectionTimeout;
    private int timeToLiveConnectionTimeout;
    private int abandonedConnectionTimeout;

    private String onsConfiguration;
    private String connectTimeoutMs;
    private String readTimeoutMs;

    private String implicitStatementCacheSize;
    private String disableOob;

}
