--------------------------TIMEZONE 변경------------------
ALTER DATABASE trauma_local SET TIMEZONE TO 'Asia/Seoul';
--------------------------사용자-------------------------
CREATE TABLE USERS
(
    SEQ                 INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    PROVIDER            VARCHAR(20),
    PROVIDER_ID         VARCHAR(128),
    EMAIL               VARCHAR(128)    NOT NULL,
    PW                  VARCHAR(255),
    PW_SALT             VARCHAR(255),
    LAST_LOGIN_DATE     TIMESTAMP,
    CREATE_DATE         TIMESTAMP,
    UPDATE_DATE         TIMESTAMP
);

-- 인덱스 결정 필요

COMMENT ON TABLE  USERS                 IS '서비스 사용자 계정';
COMMENT ON COLUMN USERS.SEQ             IS '일련번호';
COMMENT ON COLUMN USERS.PROVIDER        IS '사용자 인증 제공자 (GOOGLE/KAKAO/NAVER/LOCAL)';
COMMENT ON COLUMN USERS.PROVIDER_ID     IS '사용자 고유 식별자 (oauth/uuid)';
COMMENT ON COLUMN USERS.EMAIL           IS '사용자 이메일';
COMMENT ON COLUMN USERS.PW              IS '사용자 비밀번호';
COMMENT ON COLUMN USERS.PW_SALT         IS '사용자 비밀번호 솔트값';
COMMENT ON COLUMN USERS.LAST_LOGIN_DATE IS '최근 로그인 일자';
COMMENT ON COLUMN USERS.CREATE_DATE     IS '계정 최초 생성일';
COMMENT ON COLUMN USERS.UPDATE_DATE     IS '계정 최종 수정일';

DROP TABLE USERS;
