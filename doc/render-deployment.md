# Render 배포 방법

TravelPlanner 화면과 API를 하나의 Docker Web Service로 배포합니다. HTML을 따로 변환하거나 Netlify API 연결을 설정하지 않습니다.

## 1. GitHub에 코드 올리기

이 폴더는 현재 Git 저장소가 아닙니다. IntelliJ에서 Git 저장소를 새로 만들고 원하는 GitHub 저장소에 올리거나, 기존 저장소에 변경 파일을 반영합니다. 원하지 않는 기존 저장소에 덮어쓰지 않도록 저장소 주소를 확인합니다. `data/`, `.env`, API 키는 올리지 않습니다.

## 2. PostgreSQL 준비

Render 대시보드에서 **New > Postgres**를 선택하고 DB를 만듭니다. Web Service와 같은 Region을 선택합니다. 이미 사용하는 외부 PostgreSQL이 있다면 그것을 연결해도 됩니다.

Render DB의 Connections 화면에서 Hostname, Port, Database, Username, Password를 확인합니다. 같은 Region의 서비스에서는 내부 호스트를 사용합니다.

DB URL은 다음 형식으로 입력합니다. 아래 값은 예시이며 실제 연결 정보로 바꿉니다.

```text
jdbc:postgresql://DB_HOST:5432/DB_NAME
```

Render가 제공하는 `postgresql://사용자:비밀번호@호스트/DB` 주소를 그대로 넣지 않습니다. JDBC URL에는 사용자와 비밀번호를 넣지 않고 아래 환경변수로 분리합니다. 외부 DB가 SSL을 요구하면 해당 DB 제공자의 안내에 따라 `?sslmode=require`를 붙입니다.

무료 Render Postgres는 현재 생성 30일 후 만료됩니다. 장기 보관에는 만료되지 않는 DB 요금제 또는 외부 PostgreSQL이 필요합니다. 웹 서비스의 H2 파일에 저장하는 방식은 재배포와 재시작 시 데이터가 사라지므로 사용하지 않습니다. 로컬 H2의 기존 일정은 새 DB로 자동 이전되지 않습니다.

## 3. Web Service 만들기

Render에서 **New > Web Service**를 선택하고 GitHub 저장소를 연결합니다.

| 설정 | 값 |
| --- | --- |
| Language 또는 Runtime | Docker |
| Branch | 코드를 올린 브랜치 |
| Root Directory | 저장소 루트가 프로젝트라면 비워 둡니다 |
| Dockerfile Path | `./Dockerfile` |
| Instance Type | 시연용은 Free를 선택할 수 있습니다 |
| Health Check Path | `/` |

Docker 빌드 명령과 실행 명령은 Dockerfile에 들어 있으므로 별도의 Build Command나 Start Command가 필요하지 않습니다. 포트는 Render의 `PORT` 환경변수를 자동으로 사용합니다.

Environment에 다음 값을 등록합니다.

| 이름 | 값 |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `render` |
| `TRAVELPLANNER_DB_URL` | 위에서 만든 JDBC URL |
| `TRAVELPLANNER_DB_USER` | DB 사용자 이름 |
| `TRAVELPLANNER_DB_PASSWORD` | DB 비밀번호 |
| `KAKAO_MAP_JS_KEY` | 카카오 JavaScript 키 |
| `KAKAO_MAP_REST_API_KEY` | 카카오 REST API 키 |
| `KAKAO_MOBILITY_REST_API_KEY` | 카카오모빌리티 REST API 키 |
| `ODSAY_API_KEY` | ODsay Server 키 |

DB 연결 정보는 필수입니다. API 키가 빠진 기능은 기존 앱의 미확인 또는 대체 동작을 사용하므로 실제 조회를 확인하려면 사용하는 API의 키를 등록합니다. 키 값은 저장소나 문서에 쓰지 않습니다.

대안으로 **New > Blueprint**에서 저장소를 연결하면 루트의 `render.yaml`로 같은 웹 서비스 구성을 읽고 DB 연결 정보 입력을 요청합니다. API 키는 생성한 서비스의 Environment에 추가합니다. Blueprint는 DB를 자동 생성하지 않습니다. Web Service 수동 생성과 Blueprint 중 하나만 사용합니다.

## 4. 실제 API 연결 확인

1. 배포 완료 후 Render에 표시된 `https://서비스이름.onrender.com` 주소를 엽니다. 예시 주소를 그대로 사용하지 않습니다.
2. 카카오 개발자 설정의 JavaScript SDK 도메인에 실제 Render 주소를 등록합니다. 기존 localhost 등록은 유지해도 됩니다.
3. ODsay와 카카오 REST 키에 호출 IP 제한이 있으면 Render 서비스의 Connect 화면 등에 표시된 Outbound IP 정보를 확인하고 제공자의 허용 방식에 맞게 등록합니다. 브라우저 주소나 내 PC IP가 아니라 서버의 외부 요청 IP가 기준입니다. 허용되지 않은 키나 미승인 API는 배포만으로 사용할 수 없습니다.
4. 장소 검색, 이동 경로 조회, 지도, 일정 저장과 다시 불러오기를 확인합니다. API 키나 DB 비밀번호가 로그에 나오지 않도록 합니다.
5. 재배포 후에도 저장한 일정이 남는지 확인합니다.

무료 Web Service는 15분 동안 요청이 없으면 중지되며 다음 접속에 약 1분이 걸릴 수 있습니다.

## 5. Netlify 포트폴리오 연결

`https://yunho-portfolio.netlify.app/`의 TravelPlanner 프로젝트 링크를 실제 Render 주소로 바꿉니다. 이 저장소에는 해당 포트폴리오의 HTML이 없으므로 링크 수정은 포트폴리오 쪽에서 진행합니다. TravelPlanner 전체 기능은 Render 주소에서 동작합니다.

## 로컬 검증

```powershell
.\gradlew.bat test bootJar
```

Docker가 설치된 환경에서는 `docker build -t travelplanner .`로 컨테이너 빌드를 확인할 수 있습니다. 기본 로컬 실행은 기존 H2를 유지하고, Render 프로필에서만 PostgreSQL 설정을 함께 적용합니다.

## 공식 문서

- [Docker 배포](https://render.com/docs/docker)
- [환경변수](https://render.com/docs/configure-environment-variables)
- [무료 서비스 제한](https://render.com/docs/free)
- [Blueprint 설정](https://render.com/docs/blueprint-spec)
