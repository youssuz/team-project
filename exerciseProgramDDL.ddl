-- 생성자 Oracle SQL Developer Data Modeler 24.3.0.275.2224
--   위치:        2026-10-27 00:18:48 KST
--   사이트:      Oracle Database 12cR2
--   유형:      Oracle Database 12cR2



DROP VIEW membershipDetail CASCADE CONSTRAINTS 
;

DROP VIEW routineDetail CASCADE CONSTRAINTS 
;

DROP TABLE account CASCADE CONSTRAINTS;

DROP TABLE bodypart CASCADE CONSTRAINTS;

DROP TABLE bodyrecord CASCADE CONSTRAINTS;

DROP TABLE dietrecord CASCADE CONSTRAINTS;

DROP TABLE exercise CASCADE CONSTRAINTS;

DROP TABLE exercise_target CASCADE CONSTRAINTS;

DROP TABLE exerciserecord CASCADE CONSTRAINTS;

DROP TABLE goal CASCADE CONSTRAINTS;

DROP TABLE performedset CASCADE CONSTRAINTS;

DROP TABLE personaltraining CASCADE CONSTRAINTS;

DROP TABLE routine CASCADE CONSTRAINTS;

DROP TABLE routineitem CASCADE CONSTRAINTS;

DROP TABLE trainer CASCADE CONSTRAINTS;

DROP SEQUENCE seq_common;

-- predefined type, no DDL - MDSYS.SDO_GEOMETRY

-- predefined type, no DDL - XMLTYPE

CREATE SEQUENCE seq_common START WITH 1 INCREMENT BY 1;

CREATE TABLE account (
    userid   VARCHAR2(40) NOT NULL,
    password VARCHAR2(255) NOT NULL,
    name     VARCHAR2(50) NOT NULL,
    email    VARCHAR2(255) NOT NULL,
    phone    VARCHAR2(20) NOT NULL,
    role     VARCHAR2(20) NOT NULL,
    height   NUMBER(5, 2) NOT NULL
)
LOGGING;

CREATE UNIQUE INDEX account__uq_email ON
    account (
        email
    ASC )
        LOGGING;

ALTER TABLE account ADD CONSTRAINT account_pk PRIMARY KEY ( userid );

CREATE TABLE bodypart (
    bodypartid NUMBER(10) NOT NULL,
    name       VARCHAR2(30) NOT NULL
)
LOGGING;

CREATE UNIQUE INDEX bodypart_uq_name ON
    bodypart (
        name
    ASC )
        LOGGING;

ALTER TABLE bodypart ADD CONSTRAINT bodypart_pk PRIMARY KEY ( bodypartid );

CREATE TABLE bodyrecord (
    bodyrecordid   NUMBER(10) NOT NULL,
    measuredate     DATE DEFAULT ON NULL sysdate,
    musclemass     NUMBER(5, 1),
    bodyfatrate    NUMBER(4, 1),
    weight         NUMBER(4, 1),
    account_userid VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE bodyrecord ADD CONSTRAINT bodyrecord_pk PRIMARY KEY ( bodyrecordid );

CREATE TABLE dietrecord (
    dietrecordid   NUMBER(10) NOT NULL,
    eattime        VARCHAR2(10) NOT NULL,
    mealdate       DATE DEFAULT ON NULL sysdate NOT NULL,
    foodname       VARCHAR2(100) NOT NULL,
    amount         NUMBER(6, 1),
    memo           VARCHAR2(500),
    account_userid VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE dietrecord ADD CONSTRAINT dietrecord_pk PRIMARY KEY ( dietrecordid );

CREATE TABLE exercise (
    exerciseid  NUMBER(10) NOT NULL,
    ename       VARCHAR2(60) NOT NULL,
    description VARCHAR2(1000)
)
LOGGING;

CREATE UNIQUE INDEX exercise_uq_ename ON
    exercise (
        ename
    ASC )
        LOGGING;

ALTER TABLE exercise ADD CONSTRAINT exercise_pk PRIMARY KEY ( exerciseid );

CREATE TABLE exercise_target (
    exercise_exerciseid NUMBER(10) NOT NULL,
    bodypart_bodypartid NUMBER(10) NOT NULL,
    bodypart_name       VARCHAR2(30) NOT NULL
)
LOGGING;

ALTER TABLE exercise_target ADD CONSTRAINT exercise_target_pk PRIMARY KEY ( exercise_exerciseid,
                                                                            bodypart_bodypartid );

CREATE TABLE exerciserecord (
    exerciserecordid NUMBER(10) NOT NULL,
    routinetype      VARCHAR2(50) NOT NULL,
    exercisedate     DATE DEFAULT sysdate NOT NULL,
    duration         NUMBER(5, 1),
    amount           VARCHAR2(100),
    memo             VARCHAR2(500),
    account_userid   VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE exerciserecord ADD CONSTRAINT exerciserecord_pk PRIMARY KEY ( exerciserecordid );

CREATE TABLE goal (
    goalid         NUMBER(10) NOT NULL,
    targetweight   NUMBER(4, 1),
    targetbodyfat  NUMBER(4, 1),
    startdate      DATE DEFAULT ON NULL sysdate,
    enddate        DATE,
    account_userid VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE goal ADD CONSTRAINT goal_pk PRIMARY KEY ( goalid );

CREATE TABLE performedset (
    setidx                  NUMBER(3) NOT NULL,
    routineitem_itemid      NUMBER(10) NOT NULL,
    exerciserecord_recordid NUMBER(10) NOT NULL,
    weight                  NUMBER(4, 1),
    reps                    NUMBER(3)
)
LOGGING;

ALTER TABLE performedset ADD CHECK ( setidx BETWEEN 1 AND 50 );

ALTER TABLE performedset ADD CHECK ( weight BETWEEN 1 AND 300 );

ALTER TABLE performedset ADD CHECK ( reps BETWEEN 1 AND 100 );

ALTER TABLE performedset
    ADD CONSTRAINT performedset_pk PRIMARY KEY ( setidx,
                                                 routineitem_itemid,
                                                 exerciserecord_recordid );

CREATE TABLE personaltraining (
    personaltrainingid     NUMBER(10) NOT NULL,
    membershipstartdate    DATE DEFAULT ON NULL sysdate,
    membershipenddate      DATE,
    dayoftheweek           VARCHAR2(10),
    trainingtime           VARCHAR2(10),
    notes                  VARCHAR2(1000),
    trainer_account_userid VARCHAR2(40) NOT NULL,
    account_userid         VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE personaltraining ADD CONSTRAINT personaltraining_pk PRIMARY KEY ( personaltrainingid );

CREATE TABLE routine (
    routineid                     NUMBER(10) NOT NULL,
    routinename                   VARCHAR2(40) NOT NULL,
    createddate                   DATE DEFAULT sysdate,
    notes                         VARCHAR2(1000),
    personaltraining_membershipid NUMBER(10) NOT NULL
)
LOGGING;

ALTER TABLE routine ADD CONSTRAINT routine_pk PRIMARY KEY ( routineid );

CREATE TABLE routineitem (
    itemid              NUMBER(10) NOT NULL,
    itemsequence        NUMBER(3) NOT NULL,
    defaultweight       NUMBER(4, 1),
    defaultreps         NUMBER(3),
    defaultsets         NUMBER(3),
    routine_routineid   NUMBER(10) NOT NULL,
    exercise_exerciseid NUMBER NOT NULL
)
LOGGING;

ALTER TABLE routineitem ADD CHECK ( defaultweight BETWEEN 1 AND 300 );

ALTER TABLE routineitem ADD CHECK ( defaultreps BETWEEN 1 AND 100 );

ALTER TABLE routineitem ADD CHECK ( defaultsets BETWEEN 1 AND 50 );

ALTER TABLE routineitem ADD CONSTRAINT routineitem_pk PRIMARY KEY ( itemid );

ALTER TABLE routineitem ADD CONSTRAINT uq_routineitem UNIQUE ( routine_routineid,
                                                               itemsequence );

CREATE TABLE trainer (
    account_userid VARCHAR2(40) NOT NULL,
    introduction   CLOB,
    career_year    NUMBER(2)
)
LOGGING;

ALTER TABLE trainer ADD CONSTRAINT trainer_pk PRIMARY KEY ( account_userid );

ALTER TABLE bodyrecord
    ADD CONSTRAINT bodyrecord_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

ALTER TABLE dietrecord
    ADD CONSTRAINT dietrecord_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

ALTER TABLE exercise_target
    ADD CONSTRAINT exercise_target_bodypart_fk
        FOREIGN KEY ( bodypart_bodypartid )
            REFERENCES bodypart ( bodypartid )
            NOT DEFERRABLE;

ALTER TABLE exercise_target
    ADD CONSTRAINT exercise_target_exercise_fk
        FOREIGN KEY ( exercise_exerciseid )
            REFERENCES exercise ( exerciseid )
            NOT DEFERRABLE;

ALTER TABLE exerciserecord
    ADD CONSTRAINT exerciserecord_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

ALTER TABLE goal
    ADD CONSTRAINT goal_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

ALTER TABLE performedset
    ADD CONSTRAINT performedset_exerciserecord_fk
        FOREIGN KEY ( routineitem_itemid )
            REFERENCES exerciserecord ( exerciserecordid )
            NOT DEFERRABLE;

ALTER TABLE performedset
    ADD CONSTRAINT performedset_routineitem_fk
        FOREIGN KEY ( exerciserecord_recordid )
            REFERENCES routineitem ( itemid )
            NOT DEFERRABLE;

ALTER TABLE personaltraining
    ADD CONSTRAINT personaltraining_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

ALTER TABLE personaltraining
    ADD CONSTRAINT personaltraining_trainer_fk
        FOREIGN KEY ( trainer_account_userid )
            REFERENCES trainer ( account_userid )
            NOT DEFERRABLE;

ALTER TABLE routine
    ADD CONSTRAINT routine_personaltraining_fk
        FOREIGN KEY ( personaltraining_membershipid )
            REFERENCES personaltraining ( personaltrainingid )
            NOT DEFERRABLE;

ALTER TABLE routineitem
    ADD CONSTRAINT routineitem_exercise_fk
        FOREIGN KEY ( exercise_exerciseid )
            REFERENCES exercise ( exerciseid )
            NOT DEFERRABLE;

ALTER TABLE routineitem
    ADD CONSTRAINT routineitem_routine_fk
        FOREIGN KEY ( routine_routineid )
            REFERENCES routine ( routineid )
            NOT DEFERRABLE;

ALTER TABLE trainer
    ADD CONSTRAINT trainer_account_fk
        FOREIGN KEY ( account_userid )
            REFERENCES account ( userid )
            NOT DEFERRABLE;

CREATE OR REPLACE VIEW membershipDetail ( personaltrainingid, membershipstartdate, membershipenddate, dayoftheweek, trainingtime, notes, "status", trainerId, trainerName, trainerPhone, memberId, memberName, memberPhone ) AS
SELECT
    personaltraining.personaltrainingid,
    personaltraining.membershipstartdate,
    personaltraining.membershipenddate,
    personaltraining.dayoftheweek,
    personaltraining.trainingtime,
    personaltraining.notes,
    CASE
        WHEN sysdate BETWEEN personaltraining.membershipstartdate AND personaltraining.membershipenddate THEN
            'ACTIVE'
        ELSE
            'EXPIRED'
    END                     AS "status",
    trainer.account_userid  AS "trainerId",
    ta.name                 AS "trainerName",
    ta.phone                AS "trainerPhone",
    ptmember.account_userid AS "memberId",
    ma.name                 AS "memberName",
    ma.phone                AS "memberPhone"
FROM
         personaltraining
    INNER JOIN ptmember ON ptmember.account_userid = personaltraining.ptmember_account_userid
    INNER JOIN account ma ON ma.userid = ptmember.account_userid
    INNER JOIN trainer ON trainer.account_userid = personaltraining.trainer_account_userid
    INNER JOIN account ta ON ta.userid = trainer.account_userid 
;

CREATE OR REPLACE VIEW routineDetail ( routineid, routinename, createddate, itemsequence, defaultweight, defaultreps, defaultsets, exerciseName, bodypartName ) AS
SELECT
    r.routineid,
    r.routinename,
    r.createddate,
    ri.itemsequence,
    ri.defaultweight,
    ri.defaultreps,
    ri.defaultsets,
    e.ename AS "exerciseName",
    bp.name AS "bodypartName"
FROM
         routine r
    INNER JOIN routineitem     ri ON r.routineid = ri.routine_routineid
    INNER JOIN exercise        e ON ri.exercise_exerciseid = e.exerciseid
    INNER JOIN exercise_target et ON e.exerciseid = et.exercise_exerciseid
    INNER JOIN bodypart        bp ON et.bodypart_bodypartid = bp.bodypartid 
;



-- Oracle SQL Developer Data Modeler 요약 보고서: 
-- 
-- CREATE TABLE                            13
-- CREATE INDEX                             3
-- ALTER TABLE                             34
-- CREATE VIEW                              2
-- ALTER VIEW                               0
-- CREATE PACKAGE                           0
-- CREATE PACKAGE BODY                      0
-- CREATE PROCEDURE                         0
-- CREATE FUNCTION                          0
-- CREATE TRIGGER                           0
-- ALTER TRIGGER                            0
-- CREATE COLLECTION TYPE                   0
-- CREATE STRUCTURED TYPE                   0
-- CREATE STRUCTURED TYPE BODY              0
-- CREATE CLUSTER                           0
-- CREATE CONTEXT                           0
-- CREATE DATABASE                          0
-- CREATE DIMENSION                         0
-- CREATE DIRECTORY                         0
-- CREATE DISK GROUP                        0
-- CREATE ROLE                              0
-- CREATE ROLLBACK SEGMENT                  0
-- CREATE SEQUENCE                          1
-- CREATE MATERIALIZED VIEW                 0
-- CREATE MATERIALIZED VIEW LOG             0
-- CREATE SYNONYM                           0
-- CREATE TABLESPACE                        0
-- CREATE USER                              0
-- 
-- DROP TABLESPACE                          0
-- DROP DATABASE                            0
-- 
-- REDACTION POLICY                         0
-- 
-- ORDS DROP SCHEMA                         0
-- ORDS ENABLE SCHEMA                       0
-- ORDS ENABLE OBJECT                       0
-- 
-- ERRORS                                   0
-- WARNINGS                                 0
