package com.bos.t24.listener;

import com.bos.t24.config.SqlFileLoader;
import com.bos.t24.model.DynamicTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.bos.t24.constants.SecurityHoldingConstants.CACHE_SQL;

@Slf4j
@Service
@RequiredArgsConstructor
public class StartupEventListener {

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, String> cache;
    private final SqlFileLoader sqlFileLoader;

    @EventListener(ApplicationReadyEvent.class)
    @Order(1)
    void loadDynamicTables() {
        log.info("Loading Dynamic Tables into cache from Via Freemarker template: sql/cache.sql");
        final String sql = sqlFileLoader.load(CACHE_SQL);
        List<DynamicTable> rows = jdbcTemplate.query(sql,(rs, rowNum) -> DynamicTable.builder()
                        .recId(rs.getString("RECID"))
                        .orcFileName(rs.getString("ORCLFILENAME"))
                        .build()
        );
        rows.forEach(v -> cache.put(v.getRecid(), v.getOrclFileName()));
        log.info("Dynamic Tables loaded: {} entries from T24 Cache size: {}", rows.size(),cache.size());
    }

    public String getTableName(String recId) {
        return cache.get(recId);
    }
}
