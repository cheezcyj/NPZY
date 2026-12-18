-- SQL*Plus, UTF-8. Run once in an empty, dedicated Oracle schema.
-- Oracle commits DDL automatically. Stop immediately on errors.
WHENEVER OSERROR EXIT FAILURE ROLLBACK
WHENEVER SQLERROR EXIT FAILURE ROLLBACK
SET DEFINE OFF
SET SQLBLANKLINES ON
SET FEEDBACK OFF

DECLARE
    existing_tables NUMBER;
BEGIN
    SELECT COUNT(*) INTO existing_tables FROM user_tables;
    IF existing_tables > 0 THEN
        RAISE_APPLICATION_ERROR(-20001, 'NPZY requires an empty application schema.');
    END IF;
END;
/

CREATE TABLE mbti_tb (
    mbti NUMBER CONSTRAINT pk_mbti_tb PRIMARY KEY,
    mbti_type VARCHAR2(4 BYTE) NOT NULL,
    img_src VARCHAR2(200 BYTE) NOT NULL
);

CREATE TABLE ani_tb (
    ani NUMBER CONSTRAINT pk_ani_tb PRIMARY KEY,
    ani_name VARCHAR2(10 BYTE) NOT NULL,
    img_src VARCHAR2(200 BYTE) NOT NULL
);

CREATE TABLE account_tb (
    id VARCHAR2(20 BYTE) CONSTRAINT pk_account_tb PRIMARY KEY,
    password VARCHAR2(500 BYTE) NOT NULL,
    nickname VARCHAR2(30 CHAR) NOT NULL,
    ani NUMBER NOT NULL,
    mbti NUMBER NOT NULL,
    gender CHAR(1 BYTE) NOT NULL,
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP,
    account_status VARCHAR2(12 BYTE) DEFAULT 'ACTIVE' NOT NULL,
    session_version NUMBER(10) DEFAULT 0 NOT NULL,
    CONSTRAINT ck_account_status CHECK (account_status IN ('ACTIVE','SUSPENDED')),
    CONSTRAINT fk_account_ani FOREIGN KEY (ani) REFERENCES ani_tb (ani),
    CONSTRAINT fk_account_mbti FOREIGN KEY (mbti) REFERENCES mbti_tb (mbti),
    CONSTRAINT ck_account_gender CHECK (gender IN ('M', 'F'))
);

CREATE TABLE luck_text_tb (
    seq NUMBER CONSTRAINT pk_luck_text_tb PRIMARY KEY,
    luck_ty NUMBER NOT NULL,
    luck VARCHAR2(4000 BYTE) NOT NULL,
    row_version NUMBER(10) DEFAULT 0 NOT NULL
);

-- The history and deletion queries still reference these legacy tables.
-- Keep only the date lookup, row identifier and account references.
CREATE TABLE url_tb (
    seq NUMBER CONSTRAINT pk_url_tb PRIMARY KEY,
    result_date DATE,
    id VARCHAR2(20 BYTE),
    CONSTRAINT fk_url_account FOREIGN KEY (id) REFERENCES account_tb (id)
);

CREATE TABLE result_tb (
    id VARCHAR2(20 BYTE),
    CONSTRAINT fk_result_account FOREIGN KEY (id) REFERENCES account_tb (id)
);

INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (1, 'ISTJ', '../resources/images/mbti/istj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (2, 'ISTP', '../resources/images/mbti/istp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (3, 'ISFJ', '../resources/images/mbti/isfj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (4, 'ISFP', '../resources/images/mbti/isfp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (5, 'INTJ', '../resources/images/mbti/intj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (6, 'INTP', '../resources/images/mbti/intp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (7, 'INFJ', '../resources/images/mbti/infj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (8, 'INFP', '../resources/images/mbti/infp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (9, 'ESTJ', '../resources/images/mbti/estj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (10, 'ESTP', '../resources/images/mbti/estp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (11, 'ESFJ', '../resources/images/mbti/esfj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (12, 'ESFP', '../resources/images/mbti/esfp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (13, 'ENTJ', '../resources/images/mbti/entj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (14, 'ENTP', '../resources/images/mbti/entp.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (15, 'ENFJ', '../resources/images/mbti/enfj.png');
INSERT INTO mbti_tb (mbti, mbti_type, img_src) VALUES (16, 'ENFP', '../resources/images/mbti/enfp.png');

INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (1, 'mouse', '../resources/images/ani/mouse.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (2, 'cow', '../resources/images/ani/cow.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (3, 'tiger', '../resources/images/ani/tiger.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (4, 'rabbit', '../resources/images/ani/rabbit.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (5, 'dragon', '../resources/images/ani/dragon.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (6, 'snake', '../resources/images/ani/snake.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (7, 'horse', '../resources/images/ani/horse.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (8, 'sheep', '../resources/images/ani/sheep.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (9, 'monkey', '../resources/images/ani/monkey.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (10, 'rooster', '../resources/images/ani/rooster.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (11, 'dog', '../resources/images/ani/dog.png');
INSERT INTO ani_tb (ani, ani_name, img_src) VALUES (12, 'pig', '../resources/images/ani/pig.png');

CREATE SEQUENCE fortune_history_seq START WITH 1 INCREMENT BY 1 NOCYCLE CACHE 20;
CREATE SEQUENCE fortune_detail_seq START WITH 1 INCREMENT BY 1 NOCYCLE CACHE 50;
CREATE SEQUENCE fortune_share_seq START WITH 1 INCREMENT BY 1 NOCYCLE CACHE 20;

CREATE TABLE fortune_history (
    history_id NUMBER(18) CONSTRAINT pk_fortune_history PRIMARY KEY,
    id VARCHAR2(20 BYTE) NOT NULL,
    fortune_date DATE NOT NULL,
    mbti NUMBER NOT NULL,
    gender CHAR(1) NOT NULL,
    ani NUMBER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT uq_fortune_member_day UNIQUE (id, fortune_date),
    CONSTRAINT ck_fortune_day CHECK (fortune_date = TRUNC(fortune_date)),
    CONSTRAINT ck_fortune_gender CHECK (gender IN ('M', 'F')),
    CONSTRAINT fk_fh_account FOREIGN KEY (id) REFERENCES account_tb(id) ON DELETE CASCADE,
    CONSTRAINT fk_fh_mbti FOREIGN KEY (mbti) REFERENCES mbti_tb(mbti),
    CONSTRAINT fk_fh_ani FOREIGN KEY (ani) REFERENCES ani_tb(ani)
);

CREATE TABLE fortune_detail (
    detail_id NUMBER(18) CONSTRAINT pk_fortune_detail PRIMARY KEY,
    history_id NUMBER(18) NOT NULL,
    luck_type NUMBER(2) NOT NULL,
    luck_seq NUMBER,
    result_text VARCHAR2(4000 BYTE) NOT NULL,
    CONSTRAINT uq_fortune_category UNIQUE (history_id, luck_type),
    CONSTRAINT ck_fortune_type CHECK (luck_type IN (10,20,30,40,50)),
    CONSTRAINT fk_fd_history FOREIGN KEY (history_id) REFERENCES fortune_history(history_id) ON DELETE CASCADE,
    CONSTRAINT fk_fd_text FOREIGN KEY (luck_seq) REFERENCES luck_text_tb(seq) ON DELETE SET NULL
);
CREATE INDEX ix_fortune_text ON fortune_detail(luck_seq);

CREATE TABLE fortune_share (
    share_id NUMBER(18) CONSTRAINT pk_fortune_share PRIMARY KEY,
    history_id NUMBER(18) NOT NULL,
    token_hash CHAR(64 BYTE) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_fs_history UNIQUE (history_id),
    CONSTRAINT uq_fs_digest UNIQUE (token_hash),
    CONSTRAINT fk_fs_history FOREIGN KEY (history_id) REFERENCES fortune_history(history_id) ON DELETE CASCADE
);

CREATE TABLE npzy_admin (
    admin_id VARCHAR2(32 BYTE) CONSTRAINT pk_npzy_admin PRIMARY KEY,
    password_hash VARCHAR2(500 BYTE) NOT NULL,
    enabled CHAR(1) DEFAULT 'Y' NOT NULL,
    auth_version NUMBER(10) DEFAULT 1 NOT NULL,
    failed_attempts NUMBER(2) DEFAULT 0 NOT NULL,
    locked_until TIMESTAMP WITH TIME ZONE,
    password_changed_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT ck_admin_enabled CHECK (enabled IN ('Y','N'))
);

@@fortunes.sql

DECLARE
    total_rows NUMBER;
    unique_texts NUMBER;
    valid_pools NUMBER;
BEGIN
    SELECT COUNT(*), COUNT(DISTINCT TRIM(luck)) INTO total_rows, unique_texts FROM luck_text_tb;
    SELECT COUNT(*) INTO valid_pools FROM (
        SELECT luck_ty FROM luck_text_tb WHERE luck_ty IN (10,20,30,40,50)
        GROUP BY luck_ty HAVING COUNT(*) = 200
    );
    IF total_rows <> 1000 OR unique_texts <> 1000 OR valid_pools <> 5 THEN
        RAISE_APPLICATION_ERROR(-20044, 'Fortune count or uniqueness check failed');
    END IF;
END;
/

DECLARE
    first_id NUMBER;
BEGIN
    SELECT NVL(MAX(seq),0) + 1 INTO first_id FROM luck_text_tb;
    EXECUTE IMMEDIATE 'CREATE SEQUENCE admin_luck_text_seq START WITH ' || TO_CHAR(first_id,'FM999999999999999999') || ' INCREMENT BY 1 NOCYCLE CACHE 20';
END;
/

CREATE TABLE fortune_daily_stats (
    stat_day DATE CONSTRAINT pk_fortune_daily_stats PRIMARY KEY,
    member_views NUMBER DEFAULT 0 NOT NULL,
    guest_views NUMBER DEFAULT 0 NOT NULL,
    CONSTRAINT ck_stats_date CHECK (stat_day = TRUNC(stat_day)),
    CONSTRAINT ck_stats_nonnegative CHECK (member_views >= 0 AND guest_views >= 0)
);
INSERT INTO fortune_daily_stats (stat_day)
VALUES (TRUNC(CAST(SYSTIMESTAMP AT TIME ZONE 'Asia/Seoul' AS DATE)));

COMMIT;
SET DEFINE ON
SET FEEDBACK ON
PROMPT NPZY installed. Expect 200 messages per category.
SELECT luck_ty, COUNT(*) AS messages FROM luck_text_tb GROUP BY luck_ty ORDER BY luck_ty;
EXIT SUCCESS
