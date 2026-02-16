SELECT /*+ PARALLEL(st,4) */
    ST.RECID AS TRANSACTION_REF,
    Y.C1 AS TRANSACTION_TYPE,
    NULL AS OMS_REF,
    Y.C11 AS TRANS_NOMINALS,
    NULL AS BLOCKED_NOMINAL,
    Y.C169 AS TRANS_STATUS
FROM
    T24.%s ST
    CROSS JOIN XMLTABLE(
        '/row'
        PASSING ST.XMLRECORD
        COLUMNS
            C1   VARCHAR2(100) PATH 'c1',
            C2   VARCHAR2(100) PATH 'c2',
            C9   VARCHAR2(100) PATH 'c9',
            C11  VARCHAR2(100) PATH 'c11',
            C169 VARCHAR2(100) PATH 'c169'
    ) Y
WHERE
    Y.C9 = :portfolioNumber
    AND Y.C2 = :securityNumber
