# 프로젝트 실행 방법

## 서버 실행 환경
- **Active Profile**: `local`
- **서버 주소**: `http://localhost:80`

## 실행 방법
1. 프로젝트를 로컬 환경에서 실행할 때는 `local` 프로파일을 사용합니다.
3. 프론트엔드에서는 API 호출 시 이 주소를 사용
    - 예) `http://localhost/graphql`
    - 예) `http://localhost/oauth2/authorization/google`

## 데이터베이스 실행 (Docker Compose)
현재 퍼블릭 서버 DB가 없기 때문에, 로컬 개발 환경에서는 **Docker Compose로 PostgreSQL을 실행**

### 1. Docker Desktop 설치
- Windows/Mac 환경에서는 [Docker Desktop](https://www.docker.com/products/docker-desktop/)을 먼저 설치해야 합니다.

### 2. PostgreSQL 컨테이너 실행
`docker-compose.yml`이 있는 디렉토리에서 아래 명령어 실행: