# Render 배포 방법

TravelPlanner 화면과 실제 API를 하나의 Docker Web Service로 배포합니다. 별도 DB는 필요하지 않습니다.

## 저장 방식

| 자료 | 저장 위치 | 유지 범위 |
| --- | --- | --- |
| 화면에서 저장한 여행 일정 | 브라우저 localStorage의 JSON | 같은 사이트와 브라우저에서 유지합니다. 브라우저 데이터를 삭제하면 사라집니다 |
| 기본 투어 상품 | src/main/resources/catalog/domestic-tours.json | GitHub에 포함되므로 재배포 후에도 유지합니다 |
| API로 추가 등록한 투어 | data/json/registered-tours.json | 무료 Render에서는 재시작과 재배포 시 사라질 수 있습니다 |
| 기존 일정 REST API로 저장한 일정 | data/json/travel-plans.json | 서버 파일이므로 무료 Render에서는 영구 보관되지 않습니다 |

기존 H2 또는 PostgreSQL 데이터는 자동 이전하지 않습니다. 추가 상품을 영구 유지하려면 기본 카탈로그 JSON에 반영해 다시 배포하거나 영구 디스크를 사용합니다. 브라우저에 저장한 일정은 다른 PC나 다른 도메인으로 자동 동기화되지 않습니다.

## Render 생성 화면

GitHub에 변경 코드를 올린 뒤 Render에서 New > Web Service로 저장소를 연결합니다.

| 항목 | 값 |
| --- | --- |
| Language / Runtime | Docker |
| Branch | 실제 코드를 올린 브랜치 |
| Root Directory | 저장소 첫 화면에 Dockerfile이 있다면 빈칸 |
| Dockerfile Path | ./Dockerfile |
| Docker Build Context | . |
| Instance Type | 시연용 Free 선택 가능 |
| Docker Command | 빈칸 |
| Health Check Path | / |

빌드와 실행 명령은 Dockerfile이 처리합니다. 포트는 Render의 PORT 환경변수를 사용합니다.

## 환경변수

| 이름 | 값 |
| --- | --- |
| SPRING_PROFILES_ACTIVE | render |
| KAKAO_MAP_JS_KEY | 카카오 JavaScript 키 |
| KAKAO_MAP_REST_API_KEY | 카카오 REST API 키 |
| KAKAO_MOBILITY_REST_API_KEY | 카카오모빌리티 REST API 키 |
| ODSAY_API_KEY | ODsay Server 키 |

기존 SPRING_PROFILES_ACTIVE 값이 postgres 또는 render,postgres이면 render로 변경합니다. TRAVELPLANNER_DB_URL, TRAVELPLANNER_DB_USER, TRAVELPLANNER_DB_PASSWORD는 더 이상 필요하지 않습니다. 키는 GitHub에 올리지 않습니다.

대안으로 New > Blueprint에서 저장소의 render.yaml을 읽어 웹 서비스를 만들 수 있습니다. API 키는 생성된 서비스의 Environment에 추가합니다. DB 생성이나 DB 연결 정보 입력은 필요하지 않습니다.

## 배포 후 확인

1. Render의 실제 HTTPS 주소를 엽니다.
2. 카카오 JavaScript SDK 도메인에 실제 Render 주소를 등록합니다.
3. REST API에 호출 IP 제한이 있으면 Render의 Outbound IP를 제공자의 규칙에 맞게 허용합니다.
4. 장소 검색, 지도, 이동 경로, 일일투어 검색과 비교를 확인합니다.
5. 여행 일정을 저장하고 새로고침한 뒤 다시 불러옵니다. 삭제도 확인합니다.
6. Netlify 포트폴리오의 TravelPlanner 링크를 실제 Render 주소로 변경합니다.

무료 Web Service는 요청이 없으면 중지되었다가 다음 접속 때 다시 시작할 수 있습니다. JSON으로 바꿔도 Render 웹 서비스 자체의 무료 사용 제한은 적용됩니다.

## 검증

Windows PowerShell에서 실행합니다.

~~~powershell
.\gradlew.bat test bootJar
node --test src/test/js/plan-storage.test.mjs
~~~

Docker가 설치된 환경에서는 docker build -t travelplanner . 명령으로 빌드합니다.

## 공식 문서

- [Docker 배포](https://render.com/docs/docker)
- [환경변수](https://render.com/docs/configure-environment-variables)
- [무료 서비스 제한](https://render.com/docs/free)
