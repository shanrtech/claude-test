package com.bos.t24.scheduler;

import lombok.extern.slf4j.Slf4j;
import oracle.ucp.UniversalConnectionPool;
import oracle.ucp.UniversalConnectionPoolException;
import oracle.ucp.UniversalConnectionPoolStatistics;
import oracle.ucp.admin.UniversalConnectionPoolManager;
import oracle.ucp.admin.UniversalConnectionPoolManagerImpl;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Slf4j
@Component
public class UcpPoolStatusLoggerScheduler {

    private final UniversalConnectionPoolManager mgr;

    public UcpPoolStatusLoggerScheduler() throws UniversalConnectionPoolException {
        this.mgr = UniversalConnectionPoolManagerImpl.getUniversalConnectionPoolManager();
    }

    @Scheduled(fixedDelayString = "${ucp.monitor.fixed-delay}")
    public void scheduleLogs() {
        try {
            logPools();
        } catch (UniversalConnectionPoolException e) {
            log.error("Failed to retrieve UCP pool statistics", e);
        } catch (Exception e) {
            log.error("Unexpected error during UCP monitoring", e);
        }
    }

    private void logPools() throws UniversalConnectionPoolException {

        Optional<String> poolNames =
                Arrays.stream(mgr.getConnectionPoolNames()).findFirst();

        if (poolNames.isPresent()) {

            UniversalConnectionPool pool = mgr.getConnectionPool(poolNames.get());
            UniversalConnectionPoolStatistics stats = pool.getStatistics();
            int total = stats.getTotalConnectionsCount();
            int borrowed = stats.getBorrowedConnectionsCount();
            int available = stats.getAvailableConnectionsCount();

            log.info("UCP [{}] pool='{}': total={}, borrowed={}, available={}", "periodic", pool.getName(), total, borrowed, available);
        }
    }
}
