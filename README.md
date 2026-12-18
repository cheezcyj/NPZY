# NEPALZZAYA · 오늘의 운세

MBTI와 띠, 성별을 선택하면 오늘의 **고백운 · 데이트운 · 상사운 · 퇴사운 · 투자운**을 한 번에 볼 수 있는 웹 앱입니다. 회원가입 없이 바로 이용할 수 있고, 로그인하면 날짜별로 운세를 보관하고 공유할 수 있습니다.

![NEPALZZAYA 홈 화면에서 로그인, 회원가입, 오늘의 운세 보기를 선택할 수 있습니다.](docs/images/home.jpg)

[로컬 설치](#install) · [첫 운세 보기](#first) · [관리자 설정](#admin) · [문제 해결](#troubleshooting)

## 이용 방법

| 이용자 | 할 수 있는 일 |
| --- | --- |
| 비회원 | 닉네임, MBTI, 띠, 성별을 입력하고 오늘의 운세 확인 |
| 회원 | 프로필로 오늘의 운세 확인, 마이페이지에서 이전 운세 조회, 7일간 유효한 공유 링크 생성 및 해제 |
| 관리자 | 회원 검색 및 이용 정지·해제, 운세 문구 추가·수정, 7일·30일 통계 조회 |

다섯 분야에 200개씩 총 1,000개의 문구가 들어 있습니다. 한국 시간으로 날짜가 바뀌면 각 분야에서 다음 문구를 선택합니다. 회원이 처음 확인한 결과는 그날의 기록으로 저장하므로, 나중에 문구를 편집해도 저장된 내용은 그대로 남습니다.

<a id="install"></a>
## 로컬 설치

Windows PowerShell과 로컬 Oracle XE를 기준으로 설명합니다. **운세를 조회하려면 Oracle과 Tomcat이 필요합니다.** 빌드만 할 때는 JDK와 Maven으로 충분합니다.

| 준비물 | 용도 |
| --- | --- |
| JDK 17 이상, Maven 3.9.x | Spring MVC와 MyBatis를 사용하는 웹 앱 빌드 |
| Tomcat 9.x | `javax.servlet` 기반 WAR 실행 |
| Oracle Database XE, SQL*Plus | 테이블과 운세 문구 설치 |

`JAVA_HOME`과 `CATALINA_HOME`을 각각 JDK와 Tomcat의 설치 폴더로 지정합니다. [Tomcat 실행 폴더](https://tomcat.apache.org/tomcat-9.0-doc/introduction.html)를 따로 설정했다면 아래 명령은 `CATALINA_BASE`를 사용합니다. 기본 HTTP 포트는 예시에서 `8080`으로 가정합니다.

### 1. 코드 받기와 빌드

```powershell
git clone https://github.com/cheezcyj/NPZY.git
Set-Location NPZY
mvn package
```

성공하면 `target/ehr.war`가 생성됩니다. 이후 명령도 프로젝트 루트에서 실행합니다.

### 2. 빈 Oracle 스키마에 초기 데이터 넣기

기존 회원 정보가 들어 있지 않은 빈 전용 스키마를 준비하세요. 스키마에는 `CREATE SESSION`, `CREATE TABLE`, `CREATE SEQUENCE` 권한과 테이블스페이스 할당량이 필요합니다. 한글을 저장할 수 있는 데이터베이스를 사용하세요. 설치 명령의 서비스 이름은 XE를 가정합니다.

> **새 설치에서 한 번만 실행하세요.** [설치 스크립트](db/install.sql)는 테이블이 있는 스키마에서 중단됩니다. Oracle은 구조 변경을 자동 커밋하므로 중간에 실패하면 해당 스키마에 일부 객체가 남을 수 있습니다.

```powershell
$env:NLS_LANG = 'AMERICAN_AMERICA.AL32UTF8'
$dbUser = Read-Host 'Oracle 스키마 이름'
sqlplus -L "$dbUser@//127.0.0.1:1521/XE" "@db/install.sql"
```

비밀번호는 SQL*Plus가 요청할 때 입력하세요. 서비스 이름이 `XEPDB1`이면 위 주소 끝의 `XE`를 `XEPDB1`로 바꾸세요. [운세 문구 파일](db/fortunes.sql)은 [같은 폴더에서 자동으로 불러옵니다](https://docs.oracle.com/en/database/oracle/oracle-database/19/sqpug/double-at-sign.html).

마지막 집계에서 분야 번호 `10`, `20`, `30`, `40`, `50`이 각각 **200건**이면 정상입니다. 처음에는 회원과 관리자 계정이 모두 비어 있습니다.

### 3. Tomcat에 DB 연결 설정하기

[설정 예시](db/database.properties.example)를 Tomcat의 `conf/npzy` 폴더에 복사합니다. 실제 접속 정보는 소스 코드와 WAR 외부에 둡니다.

```powershell
$tomcat = if ($env:CATALINA_BASE) { $env:CATALINA_BASE } else { $env:CATALINA_HOME }
if (-not $tomcat) { throw '먼저 CATALINA_HOME을 설정하세요.' }
$dbFile = Join-Path $tomcat 'conf/npzy/database.properties'
New-Item -ItemType Directory -Path (Split-Path -Parent $dbFile) -Force | Out-Null
if (-not (Test-Path -LiteralPath $dbFile)) {
    Copy-Item db/database.properties.example -Destination $dbFile
}
notepad $dbFile
```

`jdbc.username`과 `jdbc.password`에 2단계에서 사용한 계정 정보를 입력해 저장하세요. `jdbc.url`은 설치한 Oracle 환경에 맞춥니다.

| 환경 | `jdbc.url` 예시 |
| --- | --- |
| XE SID | `jdbc:oracle:thin:@127.0.0.1:1521:XE` |
| XEPDB1 서비스 | `jdbc:oracle:thin:@//127.0.0.1:1521/XEPDB1` |

### 4. 앱 실행하기

기존 `ehr` 배포가 없는 Tomcat 인스턴스를 사용하세요. 3단계와 같은 PowerShell 창에서 실행합니다.

```powershell
Copy-Item target/ehr.war -Destination (Join-Path $tomcat 'webapps/ehr.war')
& (Join-Path $env:CATALINA_HOME 'bin/catalina.bat') run
```

시작 로그가 나오면 [내 컴퓨터에서 홈 열기](http://127.0.0.1:8080/ehr/user/mainPage.do)를 선택하세요. 포트를 변경했다면 링크의 `8080`을 해당 번호로 바꿉니다. 실행 중인 창에서 `Ctrl+C`로 종료할 수 있습니다.

<a id="first"></a>
## 첫 운세 보기

1. 홈에서 **오늘의 운세 보기 → 비회원으로 보기**를 선택합니다.
2. 닉네임, MBTI, 띠와 성별을 입력합니다. **MBTI를 모르시나요?**를 누르면 외부 검사 페이지가 새 탭에서 열립니다.
3. **운세 보기**를 눌러 다섯 분야의 결과를 확인합니다.

기록을 남기려면 회원가입 후 로그인하세요. 상단 **마이페이지 → 이전 운세 확인**에서 날짜를 선택할 수 있습니다. 로컬 주소로 만든 공유 링크는 같은 컴퓨터에서만 열립니다.

<a id="admin"></a>
## 관리자 설정 · 선택 사항

운세를 보는 데 관리자 계정은 필요하지 않습니다. 관리 화면을 사용하려면 빌드와 DB 설정을 마친 뒤 다음 명령으로 로컬 Oracle에 첫 관리자를 만드세요. 3단계에서 설정한 `$dbFile`을 사용합니다.

```powershell
javac -encoding UTF-8 -cp target/classes -d target db/CreateFirstAdmin.java
java -cp "target;target/classes;target/ehr/WEB-INF/lib/*" CreateFirstAdmin $dbFile
```

콘솔에서 관리자 아이디와 비밀번호를 직접 정합니다. 기존 관리자가 있으면 변경 없이 종료합니다. Tomcat을 실행한 후 [관리자 로그인](http://127.0.0.1:8080/ehr/admin/login.do)에서 접속하세요.

<a id="troubleshooting"></a>
## 문제 해결

| 증상 | 확인할 곳 |
| --- | --- |
| 홈에서 404 오류가 나요 | Tomcat 포트, 배포 파일명 `ehr.war`, 경로 `/ehr/user/mainPage.do`를 확인하세요. |
| 앱 시작 중 DB 설정 파일을 찾지 못해요 | 실행 중인 Tomcat의 `conf/npzy/database.properties` 경로와 확장자를 확인하세요. |
| 운세가 나오지 않아요 | 설치한 스키마와 접속 설정이 일치하는지, 마지막 집계가 5개 분야에 200개씩인지 확인하세요. |
| 한글 문구가 깨져요 | SQL 파일을 UTF-8로 유지하고 SQL*Plus 실행 전에 `NLS_LANG` 설정을 확인하세요. |

## 라이선스

소스 코드에는 [MIT 라이선스](LICENSE)가 적용됩니다. 포함한 글꼴의 배포 조건은 [Jua](src/main/webapp/resources/fonts/Jua-OFL.txt), [Nunito](src/main/webapp/resources/fonts/Nunito-OFL.txt), [Pretendard](src/main/webapp/resources/fonts/Pretendard-OFL.txt)에서 확인할 수 있습니다.
