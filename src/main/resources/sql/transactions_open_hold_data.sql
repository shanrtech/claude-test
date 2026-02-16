SELECT /*+ PARALLEL(t,4) */
    z.c1 AS TRANSACTION_REF,
    z.c2 AS TRANSACTION_TYPE,
    z.c3 AS OMS_REF,
    z.c4 AS TRANS_NOMINALS,
    NULL AS BLOCKED_NOMINAL,
    z.c5 AS TRANS_STATUS
FROM
    T24.%s T
    CROSS JOIN XMLTABLE(
        '/row'
        PASSING t.XMLRECORD
        COLUMNS
            c1 VARCHAR2(100) PATH 'c1',
            c2 VARCHAR2(100) PATH 'c2',
            c3 VARCHAR2(100) PATH 'c3',
            c4 VARCHAR2(100) PATH 'c4',
            c5 VARCHAR2(100) PATH 'c5'
    ) z
WHERE
    T.RECID LIKE :recId
