-- 생성자 Oracle SQL Developer Data Modeler 24.3.0.275.2224
--   위치:        2026-11-06 01:59:30 KST
--   사이트:      Oracle Database 12cR2
--   유형:      Oracle Database 12cR2



DROP VIEW "MembershipDetail" CASCADE CONSTRAINTS 
;

DROP VIEW "RoutineDetail" CASCADE CONSTRAINTS 
;
DROP VIEW "RoutineItemDetail" CASCADE CONSTRAINTS;

DROP TABLE "Account" CASCADE CONSTRAINTS;

DROP TABLE "BodyPart" CASCADE CONSTRAINTS;

DROP TABLE "BodyRecord" CASCADE CONSTRAINTS;

DROP TABLE "DietRecord" CASCADE CONSTRAINTS;

DROP TABLE "Exercise" CASCADE CONSTRAINTS;

DROP TABLE "ExerciseRecord" CASCADE CONSTRAINTS;

DROP TABLE "ExerciseTarget" CASCADE CONSTRAINTS;

DROP TABLE "Goal" CASCADE CONSTRAINTS;

DROP TABLE "PerformedSet" CASCADE CONSTRAINTS;

DROP TABLE "PersonalTraining" CASCADE CONSTRAINTS;

DROP TABLE "Routine" CASCADE CONSTRAINTS;

DROP TABLE "RoutineItem" CASCADE CONSTRAINTS;

DROP TABLE "RoutineItemPlan" CASCADE CONSTRAINTS;

DROP TABLE "Trainer" CASCADE CONSTRAINTS;

DROP SEQUENCE "comm_seq";

-- predefined type, no DDL - "MDSYS"."SDO_GEOMETRY"

-- predefined type, no DDL - "XMLTYPE"

CREATE SEQUENCE "comm_seq" START WITH 1 INCREMENT BY 1;

CREATE TABLE "Account" (
    "userId"   VARCHAR2(40) NOT NULL,
    "password" VARCHAR2(255) NOT NULL,
    "name"     VARCHAR2(50) NOT NULL,
    "email"    VARCHAR2(255) NOT NULL,
    "phone"    VARCHAR2(20) NOT NULL,
    "role"     VARCHAR2(20) NOT NULL,
    "height"   NUMBER(5, 2)
)
LOGGING;

ALTER TABLE "Account" ADD CONSTRAINT "Account_PK" PRIMARY KEY ( "userId" );

ALTER TABLE "Account" ADD CONSTRAINT "Account_UQ_email" UNIQUE ( "email" );

ALTER TABLE "Account" ADD CONSTRAINT "Account_UQ_phone" UNIQUE ( "phone" );

CREATE TABLE "BodyPart" (
    "bodyPartId" NUMBER(10) NOT NULL,
    "name"       VARCHAR2(30) NOT NULL
)
LOGGING;

ALTER TABLE "BodyPart" ADD CONSTRAINT "BodyPart_PK" PRIMARY KEY ( "bodyPartId" );

ALTER TABLE "BodyPart" ADD CONSTRAINT "BodyPart_UQ_name" UNIQUE ( "name" );

CREATE TABLE "BodyRecord" (
    "bodyRecordId" NUMBER(10) NOT NULL,
    "measureDate"   DATE DEFAULT ON NULL sysdate,
    "muscleMass"   NUMBER(5, 1),
    "bodyFatRate"  NUMBER(4, 1),
    "weight"       NUMBER(4, 1),
    "userId"       VARCHAR2(40) NOT NULL
)
LOGGING;

CREATE INDEX "BodyRecord__IDX" ON
    "BodyRecord" (
        "userId"
    ASC )
        LOGGING;

ALTER TABLE "BodyRecord" ADD CONSTRAINT "BodyRecord_PK" PRIMARY KEY ( "bodyRecordId" );

CREATE TABLE "DietRecord" (
    "dietRecordId" NUMBER(10) NOT NULL,
    "eatTime"      DATE,
    "mealDate"     DATE DEFAULT ON NULL sysdate,
    "foodName"     VARCHAR2(100),
    "amount"       NUMBER(6, 1),
    "memo"         VARCHAR2(500),
    "userId"       VARCHAR2(40) NOT NULL
)
LOGGING;

CREATE INDEX "DietRecord__IDX" ON
    "DietRecord" (
        "userId"
    ASC )
        LOGGING;

ALTER TABLE "DietRecord" ADD CONSTRAINT "DietRecord_PK" PRIMARY KEY ( "dietRecordId" );

CREATE TABLE "Exercise" (
    "exerciseId"  NUMBER(10) NOT NULL,
    "eName"       VARCHAR2(50) NOT NULL,
    "description" VARCHAR2(500)
)
LOGGING;

ALTER TABLE "Exercise" ADD CONSTRAINT "Exercise_PK" PRIMARY KEY ( "exerciseId" );

ALTER TABLE "Exercise" ADD CONSTRAINT "Exercise_UQ_eName" UNIQUE ( "eName" );

CREATE TABLE "ExerciseRecord" (
    "exerciseRecordId" NUMBER(10) NOT NULL,
    "routineType"      VARCHAR2(5),
    "exerciseDate"     DATE DEFAULT ON NULL sysdate,
    "duration"         NUMBER(5, 1),
    "amount"           VARCHAR2(100),
    "memo"             VARCHAR2(500),
    "userId"           VARCHAR2(40) NOT NULL
)
LOGGING;

CREATE INDEX "ExerciseRecord__IDX" ON
    "ExerciseRecord" (
        "userId"
    ASC )
        LOGGING;

ALTER TABLE "ExerciseRecord" ADD CONSTRAINT "ExerciseRecord_PK" PRIMARY KEY ( "exerciseRecordId" );

CREATE TABLE "ExerciseTarget" (
    "bodyPartId" NUMBER(10) NOT NULL,
    "exerciseId" NUMBER(10) NOT NULL
)
LOGGING;

ALTER TABLE "ExerciseTarget" ADD CONSTRAINT "ExerciseTarget_PK" PRIMARY KEY ( "bodyPartId",
                                                                              "exerciseId" );

CREATE TABLE "Goal" (
    "goalId"        NUMBER(10) NOT NULL,
    "targetWeight"  NUMBER(4, 1),
    "targetBodyFat" NUMBER(4, 1),
    "startDate"     DATE DEFAULT ON NULL sysdate,
    "endDate"       DATE,
    "userId"        VARCHAR2(40) NOT NULL
)
LOGGING;

CREATE INDEX "Goal__IDX" ON
    "Goal" (
        "userId"
    ASC )
        LOGGING;

ALTER TABLE "Goal" ADD CONSTRAINT "Goal_PK" PRIMARY KEY ( "goalId" );

CREATE TABLE "PerformedSet" (
    "setIdx"           NUMBER(3) NOT NULL,
    "exerciseRecordId" NUMBER(10) NOT NULL,
    "routineItemId"    NUMBER(10) NOT NULL,
    "weight"           NUMBER(4, 1),
    "reps"             NUMBER(3)
)
LOGGING;

ALTER TABLE "PerformedSet" ADD CHECK ( "weight" BETWEEN 1 AND 500 );

ALTER TABLE "PerformedSet" ADD CHECK ( "reps" BETWEEN 1 AND 200 );

ALTER TABLE "PerformedSet"
    ADD CONSTRAINT "ExerciseRoutineSet_PK" PRIMARY KEY ( "setIdx",
                                                         "exerciseRecordId",
                                                         "routineItemId" );

CREATE TABLE "PersonalTraining" (
    "personalTrainingId"  NUMBER(10) NOT NULL,
    "membershipStartDate" DATE DEFAULT ON NULL sysdate,
    "membershipEndDate"   DATE,
    "dayOfTheWeek"        VARCHAR2(10) DEFAULT ON NULL 'MON',
    "trainingTime"        DATE,
    "note"                VARCHAR2(1000),
    "trainerId"           VARCHAR2(40) NOT NULL,
    "memberId"            VARCHAR2(40) NOT NULL
)
LOGGING;

ALTER TABLE "PersonalTraining"
    ADD
        CHECK ( "dayOfTheWeek" IN ( 'FRI', 'MON', 'SAT', 'SUN', 'THU',
                                    'TUE', 'WED' ) );

CREATE INDEX "PersonalTraining_trainerId_IDX" ON
    "PersonalTraining" (
        "trainerId"
    ASC )
        LOGGING;

CREATE INDEX "PersonalTraining_memberId_IDX" ON
    "PersonalTraining" (
        "memberId"
    ASC )
        LOGGING;

ALTER TABLE "PersonalTraining" ADD CONSTRAINT "PersonalTraining_PK" PRIMARY KEY ( "personalTrainingId" );

CREATE TABLE "Routine" (
    "routineId"   NUMBER(10) NOT NULL,
    "routineName" VARCHAR2(50),
    "createdDate" DATE DEFAULT ON NULL sysdate,
    "note"        VARCHAR2(1000),
    "creatorId"   VARCHAR2(40) NOT NULL
)
LOGGING;

CREATE INDEX "Routine__IDX" ON
    "Routine" (
        "creatorId"
    ASC )
        LOGGING;

ALTER TABLE "Routine" ADD CONSTRAINT "Routine_PK" PRIMARY KEY ( "routineId" );

CREATE TABLE "RoutineItem" (
    "routineItemId" NUMBER(10) NOT NULL,
    "sequence"      NUMBER(2) NOT NULL,
    "routineId"     NUMBER(10) NOT NULL,
    "exerciseId"    NUMBER(10) NOT NULL
)
LOGGING;

CREATE INDEX "RoutineItem__IDX" ON
    "RoutineItem" (
        "routineId"
    ASC,
        "exerciseId"
    ASC )
        LOGGING;

ALTER TABLE "RoutineItem" ADD CONSTRAINT "ExerciseRoutine_PK" PRIMARY KEY ( "routineItemId" );

CREATE TABLE "RoutineItemPlan" (
    "routineItemId"      NUMBER(10) NOT NULL,
    "targetWeight"       NUMBER(4, 1),
    "targetReps"         NUMBER(3),
    "targetSets"         NUMBER(2),
    "personalTrainingId" NUMBER(10) NOT NULL
)
LOGGING;

CREATE INDEX "RoutineItemPlan__IDX" ON
    "RoutineItemPlan" (
        "personalTrainingId"
    ASC )
        LOGGING;

ALTER TABLE "RoutineItemPlan" ADD CONSTRAINT "RoutinePlan_PK" PRIMARY KEY ( "routineItemId" );

CREATE TABLE "Trainer" (
    "Account_userId" VARCHAR2(40) NOT NULL,
    "introduction"   CLOB,
    "careerYear"     NUMBER(2)
)
LOGGING;

ALTER TABLE "Trainer" ADD CONSTRAINT "Trainer_PK" PRIMARY KEY ( "Account_userId" );

ALTER TABLE "BodyRecord"
    ADD CONSTRAINT "BodyRecord_Account_FK"
        FOREIGN KEY ( "userId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "DietRecord"
    ADD CONSTRAINT "Dietrecord_Account_FK"
        FOREIGN KEY ( "userId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "ExerciseRecord"
    ADD CONSTRAINT "ExerciseRecord_Account_FK"
        FOREIGN KEY ( "userId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "ExerciseTarget"
    ADD CONSTRAINT "ExerciseTarget_BodyPart_FK"
        FOREIGN KEY ( "bodyPartId" )
            REFERENCES "BodyPart" ( "bodyPartId" )
            NOT DEFERRABLE;

ALTER TABLE "ExerciseTarget"
    ADD CONSTRAINT "ExerciseTarget_Exercise_FK"
        FOREIGN KEY ( "exerciseId" )
            REFERENCES "Exercise" ( "exerciseId" )
            NOT DEFERRABLE;

ALTER TABLE "Goal"
    ADD CONSTRAINT "Goal_Account_FK"
        FOREIGN KEY ( "userId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "PerformedSet"
    ADD CONSTRAINT "PerformedSet_ExerciseRecord_FK"
        FOREIGN KEY ( "exerciseRecordId" )
            REFERENCES "ExerciseRecord" ( "exerciseRecordId" )
            NOT DEFERRABLE;

ALTER TABLE "PerformedSet"
    ADD CONSTRAINT "PerformedSet_RoutineItem_FK"
        FOREIGN KEY ( "routineItemId" )
            REFERENCES "RoutineItem" ( "routineItemId" )
            NOT DEFERRABLE;

ALTER TABLE "PersonalTraining"
    ADD CONSTRAINT "PT_Member_FK"
        FOREIGN KEY ( "memberId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "PersonalTraining"
    ADD CONSTRAINT "PT_Trainer_FK"
        FOREIGN KEY ( "trainerId" )
            REFERENCES "Trainer" ( "Account_userId" )
            NOT DEFERRABLE;

ALTER TABLE "Routine"
    ADD CONSTRAINT "Routine_Account_FK"
        FOREIGN KEY ( "creatorId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

ALTER TABLE "RoutineItem"
    ADD CONSTRAINT "RoutineItem_Exercise_FK"
        FOREIGN KEY ( "exerciseId" )
            REFERENCES "Exercise" ( "exerciseId" )
            NOT DEFERRABLE;

ALTER TABLE "RoutineItem"
    ADD CONSTRAINT "RoutineItem_Routine_FK"
        FOREIGN KEY ( "routineId" )
            REFERENCES "Routine" ( "routineId" )
            NOT DEFERRABLE;

ALTER TABLE "RoutineItemPlan"
    ADD CONSTRAINT "RoutineItemPlan_PT_FK"
        FOREIGN KEY ( "personalTrainingId" )
            REFERENCES "PersonalTraining" ( "personalTrainingId" )
            NOT DEFERRABLE;

ALTER TABLE "RoutineItemPlan"
    ADD CONSTRAINT "RoutineItemPlan_RoutineItem_FK"
        FOREIGN KEY ( "routineItemId" )
            REFERENCES "RoutineItem" ( "routineItemId" )
            NOT DEFERRABLE;

ALTER TABLE "Trainer"
    ADD CONSTRAINT "Trainer_Account_FK"
        FOREIGN KEY ( "Account_userId" )
            REFERENCES "Account" ( "userId" )
            NOT DEFERRABLE;

CREATE OR REPLACE VIEW "MembershipDetail" ( "personalTrainingId", "dayOfTheWeek", "trainingTime", "note", "status", "trainerId", "trainerName", "trainerPhone", "memberId", "memberName", "memberPhone", "memberHeight" ) AS
SELECT
    pt."personalTrainingId",
    pt."dayOfTheWeek",
    pt."trainingTime",
    pt."note",
    CASE
        WHEN sysdate BETWEEN pt."membershipStartDate" AND pt."membershipEndDate" THEN
            'ACTIVE'
        ELSE
            'EXPIRED'
    END       AS "status",
    ta."userId" AS "trainerId",
    ta."name"   AS "trainerName",
    ta."phone"  AS "trainerPhone",
    ma."userId" AS "memberId",
    ma."name"   AS "memberName",
    ma."phone"  AS "memberPhone",
    ma."height" AS "memberHeight"
FROM
         "PersonalTraining" pt
    INNER JOIN "Account" ta ON ta."userId" = pt."trainerId"
    INNER JOIN "Account" ma ON ma."userId" = pt."memberId"
;

CREATE OR REPLACE VIEW "RoutineDetail" ("routineId", "routineName", "createdDate", "note", 
    "creatorId", "personalTrainingId", "memberId"
) AS
    SELECT
        r."routineId",
        r."routineName",
        r."createdDate",
        r."note",
        r."creatorId",
        pt."personalTrainingId",
        pt."memberId"
    FROM
             "Routine" r
        INNER JOIN "RoutineItem" ri ON r."routineId" = ri."routineId"
        INNER JOIN "RoutineItemPlan" rip ON ri."routineItemId" = rip."routineItemId"
        INNER JOIN "PersonalTraining" pt ON pt."personalTrainingId" = rip."personalTrainingId";
        
CREATE OR REPLACE VIEW "RoutineItemDetail" (
    "routineId", "routineName", "routineItemId", "sequence", "eName", "targetWeight", "targetReps", "targetSets", "name"
) AS
    SELECT
        r."routineId",
        r."routineName",
        ri."routineItemId",
        ri."sequence",
        e."eName",
        rip."targetWeight",
        rip."targetReps",
        rip."targetSets",
        bp."name" AS "bpName"
    FROM
             "Routine" r
        INNER JOIN "RoutineItem" ri ON r."routineId" = ri."routineId"
        INNER JOIN "RoutineItemPlan" rip ON ri."routineItemId" = rip."routineItemId"
        INNER JOIN "Exercise" e ON e."exerciseId" = ri."exerciseId"
        INNER JOIN "ExerciseTarget" et ON e."exerciseId" = et."exerciseId"
        INNER JOIN "BodyPart" bp ON bp."bodyPartId" = et."bodyPartId";

-- Oracle SQL Developer Data Modeler 요약 보고서: 
-- 
-- CREATE TABLE                            14
-- CREATE INDEX                             9
-- ALTER TABLE                             37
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
