package com.bos.t24.service;

import com.bos.t24.config.SqlFileLoader;
import com.bos.t24.constants.ErrorCode;
import com.bos.t24.dto.MetadataDto;
import com.bos.t24.dto.SectionDto;
import com.bos.t24.dto.TransactionDto;
import com.bos.t24.entity.MetadataEntity;
import com.bos.t24.entity.SectionEntity;
import com.bos.t24.exception.BusinessException;
import com.bos.t24.listener.StartupEventListener;
import com.bos.t24.payload.HoldingRequest;
import com.bos.t24.payload.HoldingResponse;
import com.bos.t24.repository.TransactionRepository;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;

import static com.bos.t24.constants.SecurityHoldingConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientHoldingsService {

    private final AsyncTaskExecutor executor;
    private final SqlFileLoader sqlFileLoader;
    private final TimeLimiterRegistry timelimiterRegistry;
    private final StartupEventListener startupEventListener;
    private final TransactionRepository transactionRepository;

    @TimeLimiter(name = "holdingService", fallbackMethod ="fallbackOnTimeout")
    @CircuitBreaker(name = "holdingService", fallbackMethod = "fallbackOnCircuitopen")
    public CompletableFuture<HoldingResponse> getClientHoldings(HoldingRequest holdingRequest) {

        String portfolioNumber = holdingRequest.portfolioNumber();
        String securityNumber = holdingRequest.securityNumber();
        List<String> orderReferences = Optional.ofNullable(holdingRequest.orderReferences()).orElse(Collections.emptyList());

        Map<String, Object> base = new HashMap<>();
        base.put(PORTFOLIO_NUMBER, portfolioNumber);
        base.put(SECURITY_NUMBER, securityNumber);
        CompletableFuture<SectionEntity> securityFuture = getEntityCompletableFuture("SECURITY", TABLE_NAME_FBSS_SECURITY_TRANSFER$NAU, SECURITY_SQL, base, null);

        Map<String, Object> openHoldMap = new HashMap<>();
        openHoldMap.put(REC_ID, portfolioNumber + ASTRICK_SYMBOL + securityNumber + PERCENTILE_SYMBOL);
        String conditionalSql = null;
        if (orderReferences.isEmpty()) {
            conditionalSql" = AND Z.C3 IS NULL";
        } else {
            openHoldMap.put(ORDER_REFERENCES, orderReferences);
            conditionalSql = "AND (Z.C3 IN (:orderReferences) OR Z.C3 IS NULL)";
        }

        CompletableFuture<SectionEntity> openHoldFuture = getEntityCompletableFuture("OPEN-HOLD", TABLE_NAME_FBSS_BOS_SC_OPEN_HOLD_DETS, OPEN_HOLD_DATA_SQL, openHoldMap, conditionalsql);

        Map<String, Object> positionsMap = new HashMap<>();
        positionsMap.put(REC_ID, portfolioNumber + DOT_SYMBOL + securityNumber + PERCENTILE_SYMBOL);
        CompletableFuture<SectionEntity> positionsFuture = getEntityCompletableFuture("POSITION", TABLE_NAME_FBNK_SECURITY_POSITION, POSITIONS_SQL, positionsMap, null);

        CompletableFuture<HoldingResponse> finalResult = openHold Future
                .then CombineAsync(securityFuture, this::convertData, executor)
                .thenCombineAsync(positionsFuture, (transactionSection, positions) -> {
                    List<TransactionDto> records = positions.records().stream().map(item ->
                            new TransactionDto(
                                    item.transactionReference(),
                                    item.transactionType(),
                                    item.orderReference(),
                                    item.nominal(),
                                    item.blockedPosition(),
                                    item.status())).toList();

                    MetadataEntity entity = positions.metadata();
                    MetadataDto metadata = new MetadataDto( entity.requestParseTime(), entity.responseParseTime(), entity.t24Time());
                    return new HoldingResponse(new SectionDto(records, metadata), transactionSection);
                }, executor
               );

        finalResult.whenComplete((result, ex) -> {
            if (ex != null) {
                Throwable cause = ex instanceof CompletionException ? ex.getCause() : ex;
                if (cause instanceof CancellationException) {
                    log.warn("ClientHoldings parent future cancelled. Cancelling child futures...");
                    openHoldFuture.cancel(true);
                    securityFuture.cancel(true);
                    positionsFuture.cancel(true);
                }
            }
        });
        return finalResult;
    }


    private CompletableFuture<SectionEntity> queryAsync(String label, String sql, Map<String, Object> params) {
      long startMillis = System.currentTimeMillis();
      return CompletableFuture.supplyAsync(
            () -> transactionRepository.getSectionBySqlQuery(sql, params),
            executor
      ).whenComplete((res, ex) -> {
        Throwable cause = (ex instanceof CompletionException) ? ex.getCause() : ex;
        long tookMillis = System.currentTimeMillis() - startMillis;
        if (ex != null) {
            log.info("[{}] FAILED tookMs={} reason={}", label, tookMillis, cause.toString(), cause);
        } else {
            int rows = (res != null && res.records() != null) ? res.records().size() : 0;
            log.info("[HOLDINGS][{}] OK tookMs={} rows={}", label, tookMillis, rows);
        }
     });
    }


    private CompletableFuture<SectionEntity> getEntityCompletableFuture(String label, String t24TableName, String queryFileName, Map<String, Object> param, String conditionalSql) {

    String oracleTableName = startupEventListener.getTableName(t24TableName);
    String finalSql = sqlFileLoader.load(queryFileName).formatted(oracleTableName);
    if (conditionalSql != null)
        finalSql = finalSql + conditionalSql;
    return queryAsync(label, finalSql, param);
    }


    private SectionDto convertData(SectionEntity transactionsOpenHoldData, SectionEntity transactionsSecurityData) {
       List<TransactionDto> records = collectRecords(transactionsOpenHoldData, transactionsSecurityData);

       MetadataEntity transactionsOpenHoldMetadata = transactionsOpenHoldData.metadata();
       MetadataEntity transactionsSecurityMetadata = transactionsSecurityData.metadata();


      TreeSet<LocalDateTime> localDateTimes = collectLocalDateTimes(transactionsOpenHoldMetadata, transactionsSecurityMetadata);

      LocalDateTime requestMin = localDateTimes.isEmpty() ? LocalDateTime.now() : localDateTimes.first();
      LocalDateTime responseMax = localDateTimes.isEmpty() ? requestMin : localDateTimes.last();

    long time = Math.max(
    transactionsOpenHoldMetadata != null ? transactionsOpenHoldMetadata.t24Time() : 0L,
    transactionsSecurityMetadata != null ? transactionsSecurityMetadata.t24Time() : 0L
    );

    MetadataDto metadata = new MetadataDto(requestMin, responseMax, time);
    return new SectionDto(records, metadata);
    }


   private List<TransactionDto> collectRecords(SectionEntity data1, SectionEntity data2) {
      List<TransactionDto> records = new ArrayList<>();
    if (data1.records() != null) {
          List<TransactionDto> list = data1.records().stream().map(item -> new TransactionDto(
                            item.transactionReference(),
                            item.transactionType(),
                            item.orderReference(),
                            item.nominal(),
                            item.blockedPosition(),
                            item.status())).toList();
    records.addAll(list);
    }
    if (data2.records() != null) {
        List<TransactionDto> list = data2.records().stream().map(item -> new TransactionDto(
                                item.transactionReference(),
                                item.transactionType(),
                                item.orderReference(),
                                item.nominal(),
                                item.blockedPosition(),
                                item.status())).toList();
        records.addAll(list);
    }
    return records;
   }


   private TreeSet<LocalDateTime> collectLocalDateTimes(MetadataEntity metadata1, MetadataEntity metadata2) {
    TreeSet<LocalDateTime> localDateTimes = new TreeSet<>();
    addParseTimes(localDateTimes, metadata1);
    addParseTimes(localDateTimes, metadata2);
    return localDateTimes;
   }

   
   private void addParseTimes(TreeSet<LocalDateTime> localDateTimes, MetadataEntity metadata) {
    if (metadata != null) {
        if (metadata.requestParseTime() != null) {
            localDateTimes.add(metadata.requestParseTime());
        }
        if (metadata.responseParseTime() != null) {
            localDateTimes.add(metadata.responseParseTime());
        }

    }

   }

  
   public CompletableFuture<HoldingResponse> fallbackOnTimeout(HoldingRequest request, TimeoutException ex) {
     Duration timeout = timelimiterRegistry.timelimiter("holdingService").getTimeLimiterConfig().getTimeoutDuration();
     log.error("Timelimiter TIMEOUT in getClientHoldings for portfolio {} after configured () ms", request.portfolioNumber(), timeout.toMillis(), ex );

     return CompletableFuture.failedFuture(new BusinessException(ErrorCode.OPERATION_TIMED_OUT, ex));
   }


   public CompletableFuture<HoldingResponse> fallbackOnCircuitOpen(HoldingRequest request, CallNotPermittedException ex) {
     log.error("CircuitBreaker OPEN in getClientHoldings for portfolio {} (calls blocked)", request.portfolioNumber(), ex);
     return CompletableFuture.failedFuture(new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, ex));
   }

}
