--------------------------TIMEZONE 변경------------------
ALTER DATABASE trauma_local SET TIMEZONE TO 'Asia/Seoul';
--------------------------사용자-------------------------
CREATE TABLE USERS
(
    SEQ                 INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    PROVIDER            VARCHAR(20),
    PROVIDER_ID         VARCHAR(128),
    EMAIL               VARCHAR(128),
    PW                  VARCHAR(255),
    LAST_LOGIN_DATE     TIMESTAMP(0),
    CREATE_DATE         TIMESTAMP(0),
    UPDATE_DATE         TIMESTAMP(0)
);

-- 인덱스 결정 필요

COMMENT ON TABLE  USERS                 IS '서비스 사용자 계정';
COMMENT ON COLUMN USERS.SEQ             IS '일련번호';
COMMENT ON COLUMN USERS.PROVIDER        IS '사용자 인증 제공자 (google/kakao/naver/local)';
COMMENT ON COLUMN USERS.PROVIDER_ID     IS '사용자 고유 식별자 (oauth/uuid)';
COMMENT ON COLUMN USERS.EMAIL           IS '사용자 이메일';
COMMENT ON COLUMN USERS.PW              IS '사용자 비밀번호';
COMMENT ON COLUMN USERS.LAST_LOGIN_DATE IS '최근 로그인 일자';
COMMENT ON COLUMN USERS.CREATE_DATE     IS '계정 최초 생성일';
COMMENT ON COLUMN USERS.UPDATE_DATE     IS '계정 최종 수정일';

--------------------------글쓰기 주제-------------------------
CREATE TABLE WRITING_TOPIC
(
    SEQ INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ROW_NO          INTEGER         NOT NULL,
    TOPIC           VARCHAR(255)    NOT NULL,
    START_DATE      DATE            NOT NULL,
    END_DATE        DATE            NOT NULL,
    CREATE_DATE     TIMESTAMP(0),
    UPDATE_DATE     TIMESTAMP(0)
);

-- 인덱스 결정 필요

COMMENT ON TABLE  WRITING_TOPIC             IS '글쓰기 일정';
COMMENT ON COLUMN WRITING_TOPIC.SEQ         IS '일련번호';
COMMENT ON COLUMN WRITING_TOPIC.ROW_NO      IS '시트에서 행번호';
COMMENT ON COLUMN WRITING_TOPIC.TOPIC       IS '주제';
COMMENT ON COLUMN WRITING_TOPIC.START_DATE  IS '시작일';
COMMENT ON COLUMN WRITING_TOPIC.END_DATE    IS '종료일';
COMMENT ON COLUMN WRITING_TOPIC.CREATE_DATE IS '최초 생성일';
COMMENT ON COLUMN WRITING_TOPIC.UPDATE_DATE IS '최종 수정일';
