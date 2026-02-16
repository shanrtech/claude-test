package com.bos.t24.repository;

import com.bos.t24.entity.MetadataEntity;
import com.bos.t24.entity.SectionEntity;
import com.bos.t24.entity.TransactionEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.bos.t24.constants.SecurityHoldingConstants.*;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TransactionRepository {
    public static final RowMapper<TransactionEntity> TRANSACTION_ENTITY_ROW_MAPPER =(rs, rowNum) -> new TransactionEntity(
                    rs.getString("TRANSACTION_REF"),
                    rs.getString("TRANSACTION_TYPE"),
                    rs.getString("OMS_REF"),
                    rs.getBigDecimal("TRANS_NOMINALS"),
                    rs.getBigDecimal("BLOCKED_NOMINAL"),
                    rs.getString("TRANS_STATUS")
            );
    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public SectionEntity getSectionBySqlQuery(String baseSql, Map<String, Object> paramMap) {
        long startMillis = System.currentTimeMillis();
        LocalDateTime startTime = LocalDateTime.now();

        MapSqlParameterSource parameterSource = new MapSqlParameterSource();
        paramMap.forEach(parameterSource::addValue);

        List<@Nullable TransactionEntity> records = jdbcTemplate.query(baseSql, parameterSource, TRANSACTION_ENTITY_ROW_MAPPER);
        long endMillis = System.currentTimeMillis();
        LocalDateTime endTime = LocalDateTime.now();
        MetadataEntity metadata = new MetadataEntity(startTime, endTime, endMillis - startMillis);
        return new SectionEntity(records, metadata);
    }
}
