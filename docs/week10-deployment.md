# 10주차 배포

Spring Boot 3.5 / Java 21 / JdbcTemplate / RDS MySQL을 사용합니다.
JPA를 사용하지 않으므로 ddl-auto는 적용 대상이 아닙니다.
운영은 spring.sql.init.mode=never로 자동 스키마 실행을 끄고 SQL을 직접 적용합니다.

## AWS 구성

- EC2와 RDS는 같은 리전과 VPC를 사용합니다.
- EC2: Amazon Linux 2023, SSH 22는 내 IP만, API TCP 8080은 호출할 범위에 허용합니다.
- RDS: MySQL, 단일 AZ, 소형 인스턴스, 퍼블릭 액세스 아니요.
- DB 3306 인바운드는 EC2 보안 그룹을 소스로 허용합니다. 인터넷 전체에 열지 않습니다.
- RDS 초기 DB 이름은 movie_db입니다. sql/week10/01_schema.sql을 적용합니다.
- 이 스키마는 회원/평점/즐겨찾기용입니다. 기존 도서/대여 API는 배포 확인 대상이 아닙니다.

## 로컬 빌드와 업로드

프로젝트 루트에서 실행합니다. 예시 IP는 실제 현재 IP로 바꿉니다.

```bash
./gradlew clean build
chmod 400 ~/Downloads/movielog-key.pem
scp -i ~/Downloads/movielog-key.pem build/libs/study-0.0.1-SNAPSHOT.jar ec2-user@EC2_PUBLIC_IP:~/movie-app.jar
ssh -i ~/Downloads/movielog-key.pem ec2-user@EC2_PUBLIC_IP
```

## EC2 초기 준비

```bash
sudo dnf install -y java-21-amazon-corretto-headless mariadb105
java -version
mysql --version
curl -o ~/global-bundle.pem https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem
mysql -h RDS_ENDPOINT -P 3306 -u admin -p --ssl-ca="$HOME/global-bundle.pem" --ssl-verify-server-cert movie_db
```

mysql 접속 후 스키마 SQL을 실행합니다. 이미 테이블을 만들었다면 다시 만들 필요 없습니다.
비밀번호는 -p 뒤에 적지 않고 프롬프트에서 입력합니다.

## 환경변수와 실행

EC2 셸에서 설정합니다. 아래 비밀번호 입력 명령은 따로 실행하고 비밀번호를 입력한 뒤 다음 명령으로 진행합니다.

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL='jdbc:mysql://RDS_ENDPOINT:3306/movie_db?sslMode=REQUIRED'
export DB_USER=admin
export FRONTEND_ORIGIN='http://localhost:5173'
```

```bash
read -s -p 'RDS password: ' DB_PW; echo
```

```bash
export DB_PW
read -s -p 'JWT signing key: ' JWT_SECRET; echo
```

```bash
export JWT_SECRET
nohup java -Xmx384m -jar ~/movie-app.jar > ~/movie-app.log 2>&1 &
echo $! > ~/movie-app.pid
tail -n 40 ~/movie-app.log
```

JWT_SECRET에는 최초에 openssl rand -hex 32 등으로 만든 키를 사용합니다.
재배포할 때 같은 키를 유지해야 기존 토큰이 유지됩니다. 새 키를 만들면 다시 로그인해야 합니다.
비밀 값은 Git과 제출 캡처에 넣지 않습니다. SSH 세션이 바뀌면 환경변수를 다시 설정해야 합니다.
실행 중인 앱은 셸 종료 후에도 유지되지만 EC2 재부팅 후 자동 실행은 구성하지 않았습니다.

FRONTEND_ORIGIN은 실제 프론트 Origin으로 변경합니다. 여러 값은 쉼표로 구분합니다.
예: http://localhost:5173,https://frontend.example.com
Origin에 URL 경로나 끝의 /를 넣지 않습니다.
HTTPS 프론트는 HTTP API를 혼합 콘텐츠로 차단할 수 있으므로 실제 연결에는 API HTTPS가 필요합니다.

## 재배포

새 JAR 업로드 후 기존 프로세스를 확인하고 그 PID만 종료합니다.

```bash
pgrep -af 'java.*movie-app.jar'
```

확인한 PID를 사용해 kill PID를 실행하고, 필요한 환경변수를 설정한 상태에서 위 nohup 명령으로 재실행합니다.
무관한 Java 프로세스를 종료하지 않습니다.

## 점검과 인증

- 빌드 성공과 전체 테스트 통과 결과.
- 운영 prod / Tomcat 8080 / Started StudyApplication 로그.
- 외부 http://EC2_PUBLIC_IP:8080/swagger-ui/index.html 접속.
- 회원가입 201, 로그인 200, 토큰 없는 내 정보 401, 토큰 있는 내 정보 200.
- 평점 등록 201 후 GET /members/{memberId}/ratings 조회.
- 즐겨찾기 등록 201 / 중복 409 FAVORITE409_1 / 목록과 여부 조회 / 해제 후 빈 배열.
- SSH exit 후 API를 다시 호출해 200 응답 확인.
- 로그인 비밀번호와 응답 토큰, Curl Authorization, DB 주소는 제출 이미지에서 제외하거나 가립니다.

로컬 5173 프론트 Origin에 대한 CORS 사전 요청은 맥 터미널에서 확인합니다.

```bash
curl -i -X OPTIONS 'http://EC2_PUBLIC_IP:8080/ratings' -H 'Origin: http://localhost:5173' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: authorization,content-type'
```

200과 Access-Control-Allow-Origin: http://localhost:5173을 확인합니다.
이것은 CORS 사전 요청 확인이며 실제 프론트 화면의 기능 동작 확인과는 구분합니다.

## 비용과 정리 계획

콘솔의 크레딧/비용 화면을 확인하고 AWS Budgets 예산 알림을 설정합니다.
현재 크레딧이 있더라도 자원별 비용은 발생할 수 있으므로 남은 금액을 확인합니다.
과제 검토가 끝난 뒤 EC2 종료(terminate), RDS 삭제와 남은 EBS 볼륨, 스냅샷, 백업, 공인 IP 자원을 확인합니다.
단순 중지만으로 스토리지 등 모든 비용이 사라지는 것은 아닙니다.
리소스를 정리하면 제출한 API 주소는 더 이상 응답하지 않으므로 검토 일정에 맞춰 정리합니다.
