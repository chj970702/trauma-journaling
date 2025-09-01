# 프로젝트 실행 방법

# 환경
- **JDK**: 17
- **Kotlin**: 1.9
- **Spring Boot**: 3.5
## 서버 실행 환경
- **Active Profile**: `local`
- **서버 주소**: `http://localhost:80`

## 실행 방법
1. 프로젝트를 로컬 환경에서 실행할 때는 `local` 프로파일을 사용합니다.
3. 프론트엔드에서는 API 호출 시 이 주소를 사용
    - 예) `http://localhost/graphql`
    - 예) `http://localhost/oauth2/authorization/google`
    - 예) `http://localhost/oauth2/authorization/naver`
    - 예) `http://localhost/oauth2/authorization/kakao`

## API 문서
GraphQL API 문서는 서버 실행 시 자동으로 생성됩니다.  
아래 주소로 접속하면 스키마 및 쿼리를 확인할 수 있습니다  
`http://localhost/graphiql`

## 데이터베이스 실행 (Docker Compose)
현재 퍼블릭 서버 DB가 없기 때문에, 로컬 개발 환경에서는 **Docker Compose로 PostgreSQL을 실행**

### 1. Docker Desktop 설치
- Windows/Mac 환경에서는 [Docker Desktop](https://www.docker.com/products/docker-desktop/)을 먼저 설치해야 합니다.

### 2. PostgreSQL 컨테이너 실행
`docker-compose.yml`이 있는 디렉토리에서 아래 명령어 실행:

```bash
docker-compose up -d