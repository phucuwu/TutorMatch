## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/pom.xml

````xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-parent</artifactId><version>3.4.5</version>
        <relativePath/>
    </parent>
    <groupId>com.example</groupId><artifactId>tutormatch</artifactId><version>0.0.1-SNAPSHOT</version>
    <properties>
        <java.version>17</java.version>
        <lombok.version>1.18.46</lombok.version>
    </properties>
    <dependencies>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-thymeleaf</artifactId></dependency>
        <dependency><groupId>org.thymeleaf.extras</groupId><artifactId>thymeleaf-extras-springsecurity6</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-security</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
        <dependency><groupId>com.mysql</groupId><artifactId>mysql-connector-j</artifactId><scope>runtime</scope></dependency>
        <dependency><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><optional>true</optional></dependency>
        <dependency><groupId>com.h2database</groupId><artifactId>h2</artifactId><scope>test</scope></dependency>
        <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
        <dependency><groupId>org.springframework.security</groupId><artifactId>spring-security-test</artifactId><scope>test</scope></dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${lombok.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/docker-compose.yml

````yml
services:
  mysql:
    image: mysql:8.4
    environment:
      MYSQL_DATABASE: tutormatch
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD:-}
      MYSQL_ALLOW_EMPTY_PASSWORD: "yes"
      MYSQL_ROOT_HOST: "%"
    ports:
      - "127.0.0.1:3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
volumes:
  mysql_data:
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/README.md

````md
# TutorMatch

Ứng dụng tìm gia sư dành cho đồ án đại học. Học viên tìm gia sư theo môn và cấp học, gửi yêu cầu học thử và theo dõi phản hồi. Gia sư nộp hồ sơ để quản trị viên xét duyệt trước khi xuất hiện trong kết quả tìm kiếm.

## Chạy trên máy cá nhân

Cài JDK 17, Maven 3.6.3 trở lên và MySQL 8. Nếu dùng Docker Compose, bạn có thể khởi động MySQL ngay trong thư mục chứa `pom.xml`:

```sh
docker compose up -d
```

Chờ MySQL sẵn sàng. Ứng dụng mặc định kết nối tới cổng 3306 trên localhost bằng tài khoản `root`, mật khẩu trống. Nếu dùng mật khẩu riêng, đặt biến môi trường `DB_PASSWORD` trước khi khởi tạo MySQL và chạy ứng dụng. Với MySQL cài sẵn, tài khoản cần quyền tạo cơ sở dữ liệu `tutormatch` và các bảng trong đó.

Tr?n Windows PowerShell

```powershell
.\mvnw.cmd spring-boot:run
```

Tr?n Linux ho?c macOS

```sh
sh mvnw spring-boot:run
```

N?u ?? c?i Maven, b?n c?ng c? th? ch?y `mvn spring-boot:run`.

Mở http://localhost:8080. Tệp PDF được lưu trong thư mục `uploads/` của thư mục chạy ứng dụng. Chạy `mvn test` để kiểm tra các quy tắc nghiệp vụ và truy vấn tìm kiếm bằng H2.

## Tài khoản mẫu

Hệ thống tạo dữ liệu mẫu khi chưa có tài khoản. Tất cả dùng mật khẩu `password123`.

| Email | Vai trò | Trạng thái hồ sơ |
| --- | --- | --- |
| admin@tutormatch.vn | Quản trị viên | |
| tutor1@tutormatch.vn | Gia sư | Đã duyệt |
| tutor2@tutormatch.vn | Gia sư | Đã duyệt |
| tutor3@tutormatch.vn | Gia sư | Đã duyệt |
| tutor4@tutormatch.vn | Gia sư | Đã duyệt |
| tutor5@tutormatch.vn | Gia sư | Chờ duyệt |
| student1@tutormatch.vn | Học viên | |
| student2@tutormatch.vn | Học viên | |

## Thử một lượt đặt lịch

Đăng nhập bằng tài khoản học viên, chọn **Math** và **THPT** để tìm Nguyễn Minh Anh. Trên hồ sơ, chọn môn và cấp học, nhập lịch mong muốn rồi gửi yêu cầu. Đăng nhập bằng `tutor1@tutormatch.vn` để phản hồi. Khi gia sư chấp nhận, hai bên xem được email của nhau trong danh sách yêu cầu.

## Cách tìm gia sư

Truy vấn JPQL chỉ lấy hồ sơ đã duyệt thuộc tài khoản đang hoạt động. Môn và cấp học phải thuộc cùng một cặp mà gia sư đã đăng ký. Hai giới hạn học phí đều tính cả giá trị biên. Gia sư dạy cả hai hình thức đáp ứng được cả tìm kiếm trực tuyến và trực tiếp. Thành phố chỉ áp dụng cho hình thức trực tiếp và được so sánh không phân biệt chữ hoa, chữ thường. Kết quả xếp theo học phí tăng dần.

## Sơ đồ dữ liệu

```text
User (gia sư)    1 ----- 0..1 TutorProfile
TutorProfile     1 ----- N    TutorSubject
Subject          1 ----- N    TutorSubject
User (học viên)  1 ----- N    BookingRequest
TutorProfile     1 ----- N    BookingRequest
Subject          1 ----- N    BookingRequest
```

Mỗi TutorSubject ghi một cấp học. Bộ ba hồ sơ, môn và cấp học là duy nhất. BookingRequest lưu cấp học đã chọn, lịch mong muốn, lời nhắn và trạng thái.
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/.gitignore

````
target/
uploads/
.idea/
*.iml
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/mvnw

````
#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup batch script, version 3.3.2
#
# Optional ENV vars
# -----------------
#   JAVA_HOME - location of a JDK home dir, required when download maven via java source
#   MVNW_REPOURL - repo url base for downloading maven distribution
#   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
#   MVNW_VERBOSE - true: enable verbose log; debug: trace the mvnw script; others: silence the output
# ----------------------------------------------------------------------------

set -euf
[ "${MVNW_VERBOSE-}" != debug ] || set -x

# OS specific support.
native_path() { printf %s\\n "$1"; }
case "$(uname)" in
CYGWIN* | MINGW*)
  [ -z "${JAVA_HOME-}" ] || JAVA_HOME="$(cygpath --unix "$JAVA_HOME")"
  native_path() { cygpath --path --windows "$1"; }
  ;;
esac

# set JAVACMD and JAVACCMD
set_java_home() {
  # For Cygwin and MinGW, ensure paths are in Unix format before anything is touched
  if [ -n "${JAVA_HOME-}" ]; then
    if [ -x "$JAVA_HOME/jre/sh/java" ]; then
      # IBM's JDK on AIX uses strange locations for the executables
      JAVACMD="$JAVA_HOME/jre/sh/java"
      JAVACCMD="$JAVA_HOME/jre/sh/javac"
    else
      JAVACMD="$JAVA_HOME/bin/java"
      JAVACCMD="$JAVA_HOME/bin/javac"

      if [ ! -x "$JAVACMD" ] || [ ! -x "$JAVACCMD" ]; then
        echo "The JAVA_HOME environment variable is not defined correctly, so mvnw cannot run." >&2
        echo "JAVA_HOME is set to \"$JAVA_HOME\", but \"\$JAVA_HOME/bin/java\" or \"\$JAVA_HOME/bin/javac\" does not exist." >&2
        return 1
      fi
    fi
  else
    JAVACMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v java
    )" || :
    JAVACCMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v javac
    )" || :

    if [ ! -x "${JAVACMD-}" ] || [ ! -x "${JAVACCMD-}" ]; then
      echo "The java/javac command does not exist in PATH nor is JAVA_HOME set, so mvnw cannot run." >&2
      return 1
    fi
  fi
}

# hash string like Java String::hashCode
hash_string() {
  str="${1:-}" h=0
  while [ -n "$str" ]; do
    char="${str%"${str#?}"}"
    h=$(((h * 31 + $(LC_CTYPE=C printf %d "'$char")) % 4294967296))
    str="${str#?}"
  done
  printf %x\\n $h
}

verbose() { :; }
[ "${MVNW_VERBOSE-}" != true ] || verbose() { printf %s\\n "${1-}"; }

die() {
  printf %s\\n "$1" >&2
  exit 1
}

trim() {
  # MWRAPPER-139:
  #   Trims trailing and leading whitespace, carriage returns, tabs, and linefeeds.
  #   Needed for removing poorly interpreted newline sequences when running in more
  #   exotic environments such as mingw bash on Windows.
  printf "%s" "${1}" | tr -d '[:space:]'
}

# parse distributionUrl and optional distributionSha256Sum, requires .mvn/wrapper/maven-wrapper.properties
while IFS="=" read -r key value; do
  case "${key-}" in
  distributionUrl) distributionUrl=$(trim "${value-}") ;;
  distributionSha256Sum) distributionSha256Sum=$(trim "${value-}") ;;
  esac
done <"${0%/*}/.mvn/wrapper/maven-wrapper.properties"
[ -n "${distributionUrl-}" ] || die "cannot read distributionUrl property in ${0%/*}/.mvn/wrapper/maven-wrapper.properties"

case "${distributionUrl##*/}" in
maven-mvnd-*bin.*)
  MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/
  case "${PROCESSOR_ARCHITECTURE-}${PROCESSOR_ARCHITEW6432-}:$(uname -a)" in
  *AMD64:CYGWIN* | *AMD64:MINGW*) distributionPlatform=windows-amd64 ;;
  :Darwin*x86_64) distributionPlatform=darwin-amd64 ;;
  :Darwin*arm64) distributionPlatform=darwin-aarch64 ;;
  :Linux*x86_64*) distributionPlatform=linux-amd64 ;;
  *)
    echo "Cannot detect native platform for mvnd on $(uname)-$(uname -m), use pure java version" >&2
    distributionPlatform=linux-amd64
    ;;
  esac
  distributionUrl="${distributionUrl%-bin.*}-$distributionPlatform.zip"
  ;;
maven-mvnd-*) MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/ ;;
*) MVN_CMD="mvn${0##*/mvnw}" _MVNW_REPO_PATTERN=/org/apache/maven/ ;;
esac

# apply MVNW_REPOURL and calculate MAVEN_HOME
# maven home pattern: ~/.m2/wrapper/dists/{apache-maven-<version>,maven-mvnd-<version>-<platform>}/<hash>
[ -z "${MVNW_REPOURL-}" ] || distributionUrl="$MVNW_REPOURL$_MVNW_REPO_PATTERN${distributionUrl#*"$_MVNW_REPO_PATTERN"}"
distributionUrlName="${distributionUrl##*/}"
distributionUrlNameMain="${distributionUrlName%.*}"
distributionUrlNameMain="${distributionUrlNameMain%-bin}"
MAVEN_USER_HOME="${MAVEN_USER_HOME:-${HOME}/.m2}"
MAVEN_HOME="${MAVEN_USER_HOME}/wrapper/dists/${distributionUrlNameMain-}/$(hash_string "$distributionUrl")"

exec_maven() {
  unset MVNW_VERBOSE MVNW_USERNAME MVNW_PASSWORD MVNW_REPOURL || :
  exec "$MAVEN_HOME/bin/$MVN_CMD" "$@" || die "cannot exec $MAVEN_HOME/bin/$MVN_CMD"
}

if [ -d "$MAVEN_HOME" ]; then
  verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  exec_maven "$@"
fi

case "${distributionUrl-}" in
*?-bin.zip | *?maven-mvnd-?*-?*.zip) ;;
*) die "distributionUrl is not valid, must match *-bin.zip or maven-mvnd-*.zip, but found '${distributionUrl-}'" ;;
esac

# prepare tmp dir
if TMP_DOWNLOAD_DIR="$(mktemp -d)" && [ -d "$TMP_DOWNLOAD_DIR" ]; then
  clean() { rm -rf -- "$TMP_DOWNLOAD_DIR"; }
  trap clean HUP INT TERM EXIT
else
  die "cannot create temp dir"
fi

mkdir -p -- "${MAVEN_HOME%/*}"

# Download and Install Apache Maven
verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
verbose "Downloading from: $distributionUrl"
verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

# select .zip or .tar.gz
if ! command -v unzip >/dev/null; then
  distributionUrl="${distributionUrl%.zip}.tar.gz"
  distributionUrlName="${distributionUrl##*/}"
fi

# verbose opt
__MVNW_QUIET_WGET=--quiet __MVNW_QUIET_CURL=--silent __MVNW_QUIET_UNZIP=-q __MVNW_QUIET_TAR=''
[ "${MVNW_VERBOSE-}" != true ] || __MVNW_QUIET_WGET='' __MVNW_QUIET_CURL='' __MVNW_QUIET_UNZIP='' __MVNW_QUIET_TAR=v

# normalize http auth
case "${MVNW_PASSWORD:+has-password}" in
'') MVNW_USERNAME='' MVNW_PASSWORD='' ;;
has-password) [ -n "${MVNW_USERNAME-}" ] || MVNW_USERNAME='' MVNW_PASSWORD='' ;;
esac

if [ -z "${MVNW_USERNAME-}" ] && command -v wget >/dev/null; then
  verbose "Found wget ... using wget"
  wget ${__MVNW_QUIET_WGET:+"$__MVNW_QUIET_WGET"} "$distributionUrl" -O "$TMP_DOWNLOAD_DIR/$distributionUrlName" || die "wget: Failed to fetch $distributionUrl"
elif [ -z "${MVNW_USERNAME-}" ] && command -v curl >/dev/null; then
  verbose "Found curl ... using curl"
  curl ${__MVNW_QUIET_CURL:+"$__MVNW_QUIET_CURL"} -f -L -o "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "curl: Failed to fetch $distributionUrl"
elif set_java_home; then
  verbose "Falling back to use Java to download"
  javaSource="$TMP_DOWNLOAD_DIR/Downloader.java"
  targetZip="$TMP_DOWNLOAD_DIR/$distributionUrlName"
  cat >"$javaSource" <<-END
	public class Downloader extends java.net.Authenticator
	{
	  protected java.net.PasswordAuthentication getPasswordAuthentication()
	  {
	    return new java.net.PasswordAuthentication( System.getenv( "MVNW_USERNAME" ), System.getenv( "MVNW_PASSWORD" ).toCharArray() );
	  }
	  public static void main( String[] args ) throws Exception
	  {
	    setDefault( new Downloader() );
	    java.nio.file.Files.copy( java.net.URI.create( args[0] ).toURL().openStream(), java.nio.file.Paths.get( args[1] ).toAbsolutePath().normalize() );
	  }
	}
	END
  # For Cygwin/MinGW, switch paths to Windows format before running javac and java
  verbose " - Compiling Downloader.java ..."
  "$(native_path "$JAVACCMD")" "$(native_path "$javaSource")" || die "Failed to compile Downloader.java"
  verbose " - Running Downloader.java ..."
  "$(native_path "$JAVACMD")" -cp "$(native_path "$TMP_DOWNLOAD_DIR")" Downloader "$distributionUrl" "$(native_path "$targetZip")"
fi

# If specified, validate the SHA-256 sum of the Maven distribution zip file
if [ -n "${distributionSha256Sum-}" ]; then
  distributionSha256Result=false
  if [ "$MVN_CMD" = mvnd.sh ]; then
    echo "Checksum validation is not supported for maven-mvnd." >&2
    echo "Please disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  elif command -v sha256sum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | sha256sum -c >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  elif command -v shasum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | shasum -a 256 -c >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  else
    echo "Checksum validation was requested but neither 'sha256sum' or 'shasum' are available." >&2
    echo "Please install either command, or disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  fi
  if [ $distributionSha256Result = false ]; then
    echo "Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised." >&2
    echo "If you updated your Maven version, you need to update the specified distributionSha256Sum property." >&2
    exit 1
  fi
fi

# unzip and move
if command -v unzip >/dev/null; then
  unzip ${__MVNW_QUIET_UNZIP:+"$__MVNW_QUIET_UNZIP"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -d "$TMP_DOWNLOAD_DIR" || die "failed to unzip"
else
  tar xzf${__MVNW_QUIET_TAR:+"$__MVNW_QUIET_TAR"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -C "$TMP_DOWNLOAD_DIR" || die "failed to untar"
fi
printf %s\\n "$distributionUrl" >"$TMP_DOWNLOAD_DIR/$distributionUrlNameMain/mvnw.url"
mv -- "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain" "$MAVEN_HOME" || [ -d "$MAVEN_HOME" ] || die "fail to move MAVEN_HOME"

clean || :
exec_maven "$@"
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/mvnw.cmd

````cmd
<# : batch portion
@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.2
@REM
@REM Optional ENV vars
@REM   MVNW_REPOURL - repo url base for downloading maven distribution
@REM   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
@REM   MVNW_VERBOSE - true: enable verbose log; others: silence the output
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET __MVNW_CMD__=
@SET __MVNW_ERROR__=
@SET __MVNW_PSMODULEP_SAVE=%PSModulePath%
@SET PSModulePath=
@FOR /F "usebackq tokens=1* delims==" %%A IN (`powershell -noprofile "& {$scriptDir='%~dp0'; $script='%__MVNW_ARG0_NAME__%'; icm -ScriptBlock ([Scriptblock]::Create((Get-Content -Raw '%~f0'))) -NoNewScope}"`) DO @(
  IF "%%A"=="MVN_CMD" (set __MVNW_CMD__=%%B) ELSE IF "%%B"=="" (echo %%A) ELSE (echo %%A=%%B)
)
@SET PSModulePath=%__MVNW_PSMODULEP_SAVE%
@SET __MVNW_PSMODULEP_SAVE=
@SET __MVNW_ARG0_NAME__=
@SET MVNW_USERNAME=
@SET MVNW_PASSWORD=
@IF NOT "%__MVNW_CMD__%"=="" (%__MVNW_CMD__% %*)
@echo Cannot start maven from wrapper >&2 && exit /b 1
@GOTO :EOF
: end batch / begin powershell #>

$ErrorActionPreference = "Stop"
if ($env:MVNW_VERBOSE -eq "true") {
  $VerbosePreference = "Continue"
}

# calculate distributionUrl, requires .mvn/wrapper/maven-wrapper.properties
$distributionUrl = (Get-Content -Raw "$scriptDir/.mvn/wrapper/maven-wrapper.properties" | ConvertFrom-StringData).distributionUrl
if (!$distributionUrl) {
  Write-Error "cannot read distributionUrl property in $scriptDir/.mvn/wrapper/maven-wrapper.properties"
}

switch -wildcard -casesensitive ( $($distributionUrl -replace '^.*/','') ) {
  "maven-mvnd-*" {
    $USE_MVND = $true
    $distributionUrl = $distributionUrl -replace '-bin\.[^.]*$',"-windows-amd64.zip"
    $MVN_CMD = "mvnd.cmd"
    break
  }
  default {
    $USE_MVND = $false
    $MVN_CMD = $script -replace '^mvnw','mvn'
    break
  }
}

# apply MVNW_REPOURL and calculate MAVEN_HOME
# maven home pattern: ~/.m2/wrapper/dists/{apache-maven-<version>,maven-mvnd-<version>-<platform>}/<hash>
if ($env:MVNW_REPOURL) {
  $MVNW_REPO_PATTERN = if ($USE_MVND) { "/org/apache/maven/" } else { "/maven/mvnd/" }
  $distributionUrl = "$env:MVNW_REPOURL$MVNW_REPO_PATTERN$($distributionUrl -replace '^.*'+$MVNW_REPO_PATTERN,'')"
}
$distributionUrlName = $distributionUrl -replace '^.*/',''
$distributionUrlNameMain = $distributionUrlName -replace '\.[^.]*$','' -replace '-bin$',''
$MAVEN_HOME_PARENT = "$HOME/.m2/wrapper/dists/$distributionUrlNameMain"
if ($env:MAVEN_USER_HOME) {
  $MAVEN_HOME_PARENT = "$env:MAVEN_USER_HOME/wrapper/dists/$distributionUrlNameMain"
}
$MAVEN_HOME_NAME = ([System.Security.Cryptography.MD5]::Create().ComputeHash([byte[]][char[]]$distributionUrl) | ForEach-Object {$_.ToString("x2")}) -join ''
$MAVEN_HOME = "$MAVEN_HOME_PARENT/$MAVEN_HOME_NAME"

if (Test-Path -Path "$MAVEN_HOME" -PathType Container) {
  Write-Verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  Write-Output "MVN_CMD=$MAVEN_HOME/bin/$MVN_CMD"
  exit $?
}

if (! $distributionUrlNameMain -or ($distributionUrlName -eq $distributionUrlNameMain)) {
  Write-Error "distributionUrl is not valid, must end with *-bin.zip, but found $distributionUrl"
}

# prepare tmp dir
$TMP_DOWNLOAD_DIR_HOLDER = New-TemporaryFile
$TMP_DOWNLOAD_DIR = New-Item -Itemtype Directory -Path "$TMP_DOWNLOAD_DIR_HOLDER.dir"
$TMP_DOWNLOAD_DIR_HOLDER.Delete() | Out-Null
trap {
  if ($TMP_DOWNLOAD_DIR.Exists) {
    try { Remove-Item $TMP_DOWNLOAD_DIR -Recurse -Force | Out-Null }
    catch { Write-Warning "Cannot remove $TMP_DOWNLOAD_DIR" }
  }
}

New-Item -Itemtype Directory -Path "$MAVEN_HOME_PARENT" -Force | Out-Null

# Download and Install Apache Maven
Write-Verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
Write-Verbose "Downloading from: $distributionUrl"
Write-Verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

$webclient = New-Object System.Net.WebClient
if ($env:MVNW_USERNAME -and $env:MVNW_PASSWORD) {
  $webclient.Credentials = New-Object System.Net.NetworkCredential($env:MVNW_USERNAME, $env:MVNW_PASSWORD)
}
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$webclient.DownloadFile($distributionUrl, "$TMP_DOWNLOAD_DIR/$distributionUrlName") | Out-Null

# If specified, validate the SHA-256 sum of the Maven distribution zip file
$distributionSha256Sum = (Get-Content -Raw "$scriptDir/.mvn/wrapper/maven-wrapper.properties" | ConvertFrom-StringData).distributionSha256Sum
if ($distributionSha256Sum) {
  if ($USE_MVND) {
    Write-Error "Checksum validation is not supported for maven-mvnd. `nPlease disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties."
  }
  Import-Module $PSHOME\Modules\Microsoft.PowerShell.Utility -Function Get-FileHash
  if ((Get-FileHash "$TMP_DOWNLOAD_DIR/$distributionUrlName" -Algorithm SHA256).Hash.ToLower() -ne $distributionSha256Sum) {
    Write-Error "Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised. If you updated your Maven version, you need to update the specified distributionSha256Sum property."
  }
}

# unzip and move
Expand-Archive "$TMP_DOWNLOAD_DIR/$distributionUrlName" -DestinationPath "$TMP_DOWNLOAD_DIR" | Out-Null
Rename-Item -Path "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain" -NewName $MAVEN_HOME_NAME | Out-Null
try {
  Move-Item -Path "$TMP_DOWNLOAD_DIR/$MAVEN_HOME_NAME" -Destination $MAVEN_HOME_PARENT | Out-Null
} catch {
  if (! (Test-Path -Path "$MAVEN_HOME" -PathType Container)) {
    Write-Error "fail to move MAVEN_HOME"
  }
} finally {
  try { Remove-Item $TMP_DOWNLOAD_DIR -Recurse -Force | Out-Null }
  catch { Write-Warning "Cannot remove $TMP_DOWNLOAD_DIR" }
}

Write-Output "MVN_CMD=$MAVEN_HOME/bin/$MVN_CMD"
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/.mvn/wrapper/maven-wrapper.properties

````properties
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#   http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
wrapperVersion=3.3.2
distributionType=only-script
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/config/DemoData.java

````java
package com.example.tutormatch.config;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.TutorSubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private static final List<String> SUBJECT_NAMES = List.of(
            "Math", "Physics", "Chemistry", "Biology", "English", "Literature", "History", "Computer Science");
    private static final List<DemoTutor> TUTORS = List.of(
            new DemoTutor("Nguyễn Minh Anh", "Hà Nội", TeachingMode.BOTH, 4, 220000, 0, 1),
            new DemoTutor("Trần Quốc Bảo", "TP. Hồ Chí Minh", TeachingMode.ONLINE, 3, 180000, 4, 5),
            new DemoTutor("Lê Thu Hà", "Đà Nẵng", TeachingMode.IN_PERSON, 5, 250000, 2, 3),
            new DemoTutor("Phạm Đức Huy", "Hà Nội", TeachingMode.ONLINE, 2, 160000, 7, 0),
            new DemoTutor("Vũ Khánh Linh", "TP. Hồ Chí Minh", TeachingMode.BOTH, 3, 200000, 6, 5));

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TutorProfileRepository profiles;
    private final TutorSubjectRepository tutorSubjects;
    private final PasswordEncoder encoder;

    public DemoData(UserRepository users, SubjectRepository subjects, TutorProfileRepository profiles,
                    TutorSubjectRepository tutorSubjects, PasswordEncoder encoder) {
        this.users = users;
        this.subjects = subjects;
        this.profiles = profiles;
        this.tutorSubjects = tutorSubjects;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() != 0) {
            return;
        }
        var catalog = SUBJECT_NAMES.stream().map(this::findOrCreateSubject).toList();
        createAccount("Quản trị viên", "admin", Role.ADMIN);
        createAccount("Nguyễn Gia Hân", "student1", Role.STUDENT);
        createAccount("Đỗ Minh Khang", "student2", Role.STUDENT);
        for (int index = 0; index < TUTORS.size(); index++) {
            var tutor = TUTORS.get(index);
            var profile = createProfile(tutor, index + 1, index < 4);
            addSubject(profile, catalog.get(tutor.firstSubject()), Level.HIGH_SCHOOL);
            addSubject(profile, catalog.get(tutor.secondSubject()), Level.SECONDARY);
        }
    }

    private Subject findOrCreateSubject(String name) {
        return subjects.findByName(name).orElseGet(() -> {
            Subject subject = new Subject();
            subject.setName(name);
            return subjects.save(subject);
        });
    }

    private User createAccount(String name, String emailPrefix, Role role) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(emailPrefix + "@tutormatch.vn");
        user.setPasswordHash(encoder.encode("password123"));
        user.setRole(role);
        return users.save(user);
    }

    private TutorProfile createProfile(DemoTutor tutor, int number, boolean approved) {
        TutorProfile profile = new TutorProfile();
        profile.setUser(createAccount(tutor.name(), "tutor" + number, Role.TUTOR));
        profile.setCity(tutor.city());
        profile.setTeachingMode(tutor.mode());
        profile.setYearsExperience(tutor.years());
        profile.setHourlyRate(BigDecimal.valueOf(tutor.rate()));
        profile.setEducation("Tốt nghiệp đại học");
        profile.setExperience("Dạy kèm học sinh trung học và ôn thi theo mục tiêu của học sinh.");
        profile.setBio("Buổi đầu dành để xem lại kiến thức và thống nhất kế hoạch học.");
        if (approved) {
            profile.setApprovalStatus(ApprovalStatus.APPROVED);
            profile.setReviewedAt(LocalDateTime.now());
        }
        return profiles.save(profile);
    }

    private void addSubject(TutorProfile profile, Subject subject, Level level) {
        TutorSubject tutorSubject = new TutorSubject();
        tutorSubject.setTutorProfile(profile);
        tutorSubject.setSubject(subject);
        tutorSubject.setLevel(level);
        tutorSubjects.save(tutorSubject);
    }

    private record DemoTutor(String name, String city, TeachingMode mode, int years, int rate,
                             int firstSubject, int secondSubject) {
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/config/SecurityConfig.java

````java
package com.example.tutormatch.config;

import com.example.tutormatch.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(account -> User.withUsername(account.getEmail())
                        .password(account.getPasswordHash())
                        .roles(account.getRole().name())
                        .disabled(!account.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository users) throws Exception {
        http.authorizeHttpRequests(rules -> rules
                        .requestMatchers("/", "/login", "/register", "/register/**", "/css/**", "/js/**",
                                "/images/**", "/error", "/tutors", "/tutors/*", "/tutors/*/cv").permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/tutor", "/tutor/**").hasRole("TUTOR")
                        .requestMatchers("/student", "/student/**").hasRole("STUDENT")
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            String destination = authentication.getAuthorities().stream()
                                    .map(authority -> switch (authority.getAuthority()) {
                                        case "ROLE_ADMIN" -> "/admin";
                                        case "ROLE_TUTOR" -> "/tutor/dashboard";
                                        case "ROLE_STUDENT" -> "/student/search";
                                        default -> "/";
                                    })
                                    .findFirst()
                                    .orElse("/");
                            response.sendRedirect(request.getContextPath() + destination);
                        })
                        .failureHandler((request, response, exception) -> response.sendRedirect(
                                request.getContextPath() + (exception instanceof DisabledException
                                        ? "/login?disabled" : "/login?error"))))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .addFilterBefore(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                                    FilterChain chain) throws ServletException, IOException {
                        var authentication = SecurityContextHolder.getContext().getAuthentication();
                        if (authentication != null && authentication.isAuthenticated()
                                && !(authentication instanceof AnonymousAuthenticationToken)
                                && users.findByEmail(authentication.getName()).filter(account -> account.isEnabled()).isEmpty()) {
                            new SecurityContextLogoutHandler().logout(request, response, authentication);
                            response.sendRedirect(request.getContextPath() + "/login?disabled");
                            return;
                        }
                        chain.doFilter(request, response);
                    }
                }, AuthorizationFilter.class);
        return http.build();
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/AdminController.java

````java
package com.example.tutormatch.controller;
import com.example.tutormatch.service.AdminService;
import com.example.tutormatch.exception.AdminRuleException;

import java.security.Principal;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Role;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("overview", service.overview());
        model.addAttribute("bookingStatuses", BookingStatus.values());
        return "admin/dashboard";
    }

    @GetMapping("/tutors")
    public String tutors(@RequestParam(required = false) ApprovalStatus status, Model model) {
        model.addAttribute("tutors", service.tutors(status));
        model.addAttribute("statuses", ApprovalStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/tutors";
    }

    @GetMapping("/tutors/{id}")
    public String tutorReview(@PathVariable Long id, Model model) {
        AdminService.TutorReview review = service.tutorReview(id);
        if (review == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ gia sư.");
        }
        model.addAttribute("tutor", review.profile());
        model.addAttribute("subjects", review.subjects());
        return "admin/tutor-review";
    }

    @PostMapping("/tutors/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes flash) {
        return submit("tutors", "Đã duyệt hồ sơ.", flash, () -> service.approve(id));
    }

    @PostMapping("/tutors/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam String reason, RedirectAttributes flash) {
        return submit("tutors", "Đã từ chối hồ sơ.", flash, () -> service.reject(id, reason));
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String q,
                        @RequestParam(required = false) Role role,
                        @RequestParam(defaultValue = "0") int page,
                        Principal principal, Model model) {
        model.addAttribute("users", service.users(q, role, page));
        model.addAttribute("roles", Role.values());
        model.addAttribute("q", q);
        model.addAttribute("selectedRole", role);
        model.addAttribute("currentEmail", principal.getName());
        return "admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String setEnabled(@PathVariable Long id, @RequestParam boolean enabled, Principal principal,
                             RedirectAttributes flash) {
        String message = enabled ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.";
        return submit("users", message, flash, () -> service.setEnabled(id, enabled, principal.getName()));
    }

    @GetMapping("/subjects")
    public String subjects(Model model) {
        model.addAttribute("subjects", service.subjects());
        return "admin/subjects";
    }

    @PostMapping("/subjects")
    public String addSubject(@RequestParam String name, RedirectAttributes flash) {
        return submit("subjects", "Đã thêm môn học.", flash, () -> service.addSubject(name));
    }

    @PostMapping("/subjects/{id}")
    public String renameSubject(@PathVariable Long id, @RequestParam String name, RedirectAttributes flash) {
        return submit("subjects", "Đã đổi tên môn học.", flash, () -> service.renameSubject(id, name));
    }

    @PostMapping("/subjects/{id}/delete")
    public String deleteSubject(@PathVariable Long id, RedirectAttributes flash) {
        return submit("subjects", "Đã xóa môn học.", flash, () -> service.deleteSubject(id));
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) BookingStatus status,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("bookings", service.bookings(status, page));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/bookings";
    }

    private String submit(String section, String message, RedirectAttributes flash, Runnable action) {
        try {
            action.run();
            flash.addFlashAttribute("success", message);
        } catch (AdminRuleException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            flash.addFlashAttribute("error", "Dữ liệu bị trùng hoặc đang được sử dụng.");
        }
        return "redirect:/admin/" + section;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/AuthController.java

````java
package com.example.tutormatch.controller;
import com.example.tutormatch.service.RegistrationService;
import com.example.tutormatch.dto.RegistrationForm;

import com.example.tutormatch.entity.Role;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
public class AuthController {
    private final RegistrationService registration;

    public AuthController(RegistrationService registration) {
        this.registration = registration;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registrationForm(@RequestParam(defaultValue = "STUDENT") String role, Model model) {
        RegistrationForm form = new RegistrationForm();
        form.setRole("TUTOR".equals(role) ? "TUTOR" : "STUDENT");
        model.addAttribute("form", form);
        return "auth/register";
    }

    @GetMapping("/register/{type}")
    public String registrationShortcut(@PathVariable String type) {
        return switch (type) {
            case "student" -> "redirect:/register";
            case "tutor" -> "redirect:/register?role=TUTOR";
            default -> throw new ResponseStatusException(NOT_FOUND);
        };
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors) {
        if (!errors.hasFieldErrors("role") && !"TUTOR".equals(form.getRole()) && !"STUDENT".equals(form.getRole())) {
            errors.rejectValue("role", "invalid", "Chọn học viên hoặc gia sư.");
        }
        if (!errors.hasFieldErrors("password") && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "length", "Mật khẩu tối đa 72 byte.");
        }
        if (errors.hasErrors()) {
            return "auth/register";
        }
        try {
            registration.register(form, Role.valueOf(form.getRole()));
        } catch (DataIntegrityViolationException exception) {
            errors.rejectValue("email", "duplicate", "Email này đã được đăng ký.");
            return "auth/register";
        }
        return "redirect:/login?registered";
    }

}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/BookingController.java

````java
package com.example.tutormatch.controller;
import com.example.tutormatch.service.BookingService;

import com.example.tutormatch.entity.Level;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class BookingController {
    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping("/student/requests")
    String studentRequests(Principal principal, Model model) {
        model.addAttribute("bookings", bookings.forStudent(principal.getName()));
        return "student/requests";
    }

    @PostMapping("/student/requests")
    String request(@RequestParam Long tutorId, @RequestParam String offering, @RequestParam String preferredSchedule,
                   @RequestParam(defaultValue = "") String message, Principal principal, RedirectAttributes flash) {
        try {
            String[] parts = offering.split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Hãy chọn môn học và cấp học.");
            }
            Long subjectId;
            Level level;
            try {
                subjectId = Long.valueOf(parts[0]);
                level = Level.valueOf(parts[1]);
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Hãy chọn môn học và cấp học.");
            }
            bookings.create(principal.getName(), tutorId, subjectId, level, preferredSchedule, message);
            flash.addFlashAttribute("success", "Đã gửi yêu cầu học.");
            return "redirect:/student/requests";
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
            return "redirect:/tutors/" + tutorId;
        }
    }

    @PostMapping("/student/requests/{id}/cancel")
    String cancel(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            bookings.cancel(principal.getName(), id);
            flash.addFlashAttribute("success", "Đã hủy yêu cầu.");
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/student/requests";
    }

    @PostMapping("/tutor/requests/{id}/accept")
    String accept(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return respond(id, principal, flash, true, "Đã chấp nhận yêu cầu.");
    }

    @PostMapping("/tutor/requests/{id}/decline")
    String decline(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return respond(id, principal, flash, false, "Đã từ chối yêu cầu.");
    }

    private String respond(Long id, Principal principal, RedirectAttributes flash, boolean accept, String message) {
        try {
            bookings.respond(principal.getName(), id, accept);
            flash.addFlashAttribute("success", message);
        } catch (IllegalArgumentException error) {
            flash.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/tutor/dashboard";
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/HomeController.java

````java
package com.example.tutormatch.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class HomeController {
    @GetMapping("/") public String home() { return "home"; }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/SearchController.java

````java
package com.example.tutormatch.controller;

import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.service.MatchingService;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class SearchController {
    private final MatchingService matching;
    private final SubjectRepository subjects;
    private final Validator validator;

    @GetMapping("/student/search")
    public String search(@ModelAttribute("form") SearchForm form, BindingResult errors,
                         @RequestParam(defaultValue="false") boolean submitted, Model model) {
        model.addAttribute("subjects", subjects.findAll(Sort.by("name")));
        if (submitted) {
            validator.validate(form).forEach(v -> errors.rejectValue(v.getPropertyPath().toString(), "invalid", v.getMessage()));
            if (form.getMinRate() != null && form.getMaxRate() != null && form.getMinRate().compareTo(form.getMaxRate()) > 0)
                errors.rejectValue("maxRate", "range", "Học phí tối đa phải bằng hoặc cao hơn mức tối thiểu.");
            if (!errors.hasErrors()) model.addAttribute("results", matching.search(form));
        }
        return "student/search";
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/controller/TutorController.java

````java
package com.example.tutormatch.controller;
import com.example.tutormatch.service.TutorProfileService;
import com.example.tutormatch.dto.TutorProfileForm;
import com.example.tutormatch.service.CvStorage;
import com.example.tutormatch.service.BookingService;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorProfile;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class TutorController {
    private final TutorProfileService profiles;
    private final BookingService bookings;
    private final CvStorage cvStorage;

    public TutorController(TutorProfileService profiles, BookingService bookings, CvStorage cvStorage) {
        this.profiles = profiles;
        this.bookings = bookings;
        this.cvStorage = cvStorage;
    }

    @GetMapping("/tutor/dashboard")
    String dashboard(Principal principal, Model model) {
        model.addAttribute("profile", profiles.ownProfile(principal.getName()));
        model.addAttribute("bookings", bookings.forTutor(principal.getName()));
        return "tutor/dashboard";
    }

    @GetMapping("/tutor/profile")
    String edit(Principal principal, Model model) {
        TutorProfile profile = profiles.ownProfile(principal.getName());
        TutorProfileForm form = new TutorProfileForm();
        if (profile != null) {
            form.setBio(profile.getBio());
            form.setEducation(profile.getEducation());
            form.setExperience(profile.getExperience());
            form.setYearsExperience(profile.getYearsExperience());
            form.setHourlyRate(profile.getHourlyRate());
            form.setTeachingMode(profile.getTeachingMode());
            form.setCity(profile.getCity());
            profiles.offerings(profile.getId()).forEach(offering -> {
                TutorProfileForm.OfferingRow row = new TutorProfileForm.OfferingRow();
                row.setSubjectId(offering.getSubject().getId());
                row.setLevel(offering.getLevel());
                form.getOfferings().add(row);
            });
        }
        model.addAttribute("profileForm", form);
        return editPage(form, model);
    }

    @PostMapping("/tutor/profile")
    String save(@Valid @ModelAttribute("profileForm") TutorProfileForm form, BindingResult validation,
                @RequestParam(required = false) MultipartFile cv, Principal principal,
                Model model, RedirectAttributes flash) {
        if (validation.hasErrors()) {
            return editPage(form, model);
        }
        try {
            profiles.save(principal.getName(), form, cv);
        } catch (IllegalArgumentException error) {
            validation.reject("profile.invalid", error.getMessage());
            return editPage(form, model);
        }
        flash.addFlashAttribute("success", "Đã gửi hồ sơ để quản trị viên duyệt.");
        return "redirect:/tutor/dashboard";
    }

    @GetMapping("/tutors/{id}")
    String show(@PathVariable Long id, Model model) {
        TutorProfile profile = profiles.viewProfile(id, false);
        model.addAttribute("profile", profile);
        model.addAttribute("offerings", profiles.offerings(id));
        return "tutor/public-profile";
    }

    @GetMapping("/tutors/{id}/cv")
    ResponseEntity<Resource> download(@PathVariable Long id, HttpServletRequest request) {
        TutorProfile profile = profiles.viewProfile(id, request.isUserInRole("ADMIN"));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("cv.pdf").build().toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.APPLICATION_PDF)
                .body(cvStorage.load(profile.getCvFilePath()));
    }

    private String editPage(TutorProfileForm form, Model model) {
        if (form.getOfferings().isEmpty()) {
            form.getOfferings().add(new TutorProfileForm.OfferingRow());
        }
        model.addAttribute("subjects", profiles.catalog());
        model.addAttribute("levels", Level.values());
        model.addAttribute("modes", TeachingMode.values());
        return "tutor/profile-form";
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/dto/RegistrationForm.java

````java
package com.example.tutormatch.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationForm {
    @NotBlank(message = "Nhập họ và tên.")
    @Size(max = 120, message = "Họ và tên tối đa 120 ký tự.")
    private String fullName;

    @NotBlank(message = "Nhập email.")
    @Email(message = "Email không hợp lệ.")
    @Size(max = 254, message = "Email tối đa 254 ký tự.")
    private String email;

    @NotBlank(message = "Nhập mật khẩu.")
    @Size(min = 8, max = 72, message = "Mật khẩu phải có từ 8 đến 72 ký tự.")
    private String password;

    @NotBlank(message = "Chọn loại tài khoản.")
    private String role = "STUDENT";
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/dto/SearchForm.java

````java
package com.example.tutormatch.dto;
import com.example.tutormatch.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SearchForm {
    @NotNull(message="Chọn môn học.") private Long subjectId;
    @NotNull(message="Chọn cấp học.") private Level level;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal minRate;
    @PositiveOrZero(message="Học phí phải từ 0 trở lên.") private BigDecimal maxRate;
    private TeachingMode mode;
    private String city;
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/dto/TutorProfileForm.java

````java
package com.example.tutormatch.dto;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TutorProfileForm {
    @NotBlank(message = "Hãy nhập giới thiệu.")
    @Size(max = 3000)
    private String bio;

    @Size(max = 1500)
    private String education;

    @Size(max = 2000)
    private String experience;

    @Min(0)
    @Max(80)
    private Integer yearsExperience;

    @NotNull(message = "Hãy nhập học phí.")
    @DecimalMin(value = "0", inclusive = false, message = "Học phí phải lớn hơn 0.")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal hourlyRate;

    @NotNull(message = "Hãy chọn hình thức dạy.")
    private TeachingMode teachingMode;

    @Size(max = 255)
    private String city;

    @NotEmpty(message = "Hãy thêm ít nhất một dòng môn học và cấp học.")
    private List<@NotNull @Valid OfferingRow> offerings = new ArrayList<>();

    @Getter
    @Setter
    public static class OfferingRow {
        @NotNull(message = "Hãy chọn môn học cho mỗi dòng.")
        private Long subjectId;

        @NotNull(message = "Hãy chọn cấp học cho mỗi dòng.")
        private Level level;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/ApprovalStatus.java

````java
package com.example.tutormatch.entity;

public enum ApprovalStatus {
    PENDING, APPROVED, REJECTED
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/BookingRequest.java

````java
package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class BookingRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private User student;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private TutorProfile tutor;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Level level;

    @Column(nullable = false, length = 500)
    private String preferredSchedule;

    @Column(length = 2000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    void touch() {
        updatedAt = LocalDateTime.now();
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/BookingStatus.java

````java
package com.example.tutormatch.entity;

public enum BookingStatus {
    PENDING, ACCEPTED, DECLINED, CANCELLED
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/Level.java

````java
package com.example.tutormatch.entity;

public enum Level {
    PRIMARY, SECONDARY, HIGH_SCHOOL, UNIVERSITY
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/Role.java

````java
package com.example.tutormatch.entity;

public enum Role {
    ADMIN, TUTOR, STUDENT
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/Subject.java

````java
package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/TeachingMode.java

````java
package com.example.tutormatch.entity;

public enum TeachingMode {
    ONLINE, IN_PERSON, BOTH
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/TutorProfile.java

````java
package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class TutorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(nullable = false, unique = true)
    private User user;

    @Column(length = 3000)
    private String bio;

    @Column(length = 1500)
    private String education;

    @Column(length = 2000)
    private String experience;

    private Integer yearsExperience;

    @Column(precision = 12, scale = 2)
    private BigDecimal hourlyRate;

    @Enumerated(EnumType.STRING)
    private TeachingMode teachingMode;

    private String city;
    private String cvFilePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    @Column(length = 2000)
    private String rejectionReason;

    private LocalDateTime reviewedAt;
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/TutorSubject.java

````java
package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"tutor_profile_id", "subject_id", "level"}))
@Getter
@Setter
public class TutorSubject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private TutorProfile tutorProfile;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Level level;
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/entity/User.java

````java
package com.example.tutormatch.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/exception/AdminRuleException.java

````java
package com.example.tutormatch.exception;

public final class AdminRuleException extends RuntimeException {
    public AdminRuleException(String message) {
        super(message);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/exception/GlobalExceptionHandler.java

````java
package com.example.tutormatch.exception;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(Exception.class)
    public ModelAndView handle(Exception error) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "Không thể xử lý yêu cầu. Vui lòng thử lại.";
        if (error instanceof ResponseStatusException e) {
            status = HttpStatus.valueOf(e.getStatusCode().value());
            message = e.getReason();
        } else if (error instanceof AccessDeniedException) {
            status = HttpStatus.FORBIDDEN;
            message = "Bạn không có quyền thực hiện thao tác này.";
        } else if (error instanceof MaxUploadSizeExceededException) {
            status = HttpStatus.PAYLOAD_TOO_LARGE;
            message = "Tệp PDF phải nhỏ hơn hoặc bằng 5 MB.";
        } else {
            log.error("Lỗi khi xử lý yêu cầu", error);
        }
        ModelAndView view = new ModelAndView("error", "detail", message);
        view.setStatus(status);
        return view;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/AdminBookingQueries.java

````java
package com.example.tutormatch.repository;

import java.util.List;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminBookingQueries extends Repository<BookingRequest, Long> {
    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    @Query("select b from BookingRequest b where (:status is null or b.status = :status)")
    Page<BookingRequest> list(@Param("status") BookingStatus status, Pageable pageable);

    @Query("select b.status as status, count(b) as total from BookingRequest b group by b.status")
    List<StatusCount> countByStatus();

    interface StatusCount {
        BookingStatus getStatus();
        long getTotal();
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/AdminSubjectQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Subject;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminSubjectQueries extends Repository<Subject, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            select case when exists (select ts.id from TutorSubject ts where ts.subject.id = :id)
                         or exists (select b.id from BookingRequest b where b.subject.id = :id)
                   then true else false end
            from Subject s where s.id = :id
            """)
    boolean isUsed(@Param("id") Long id);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/AdminTutorQueries.java

````java
package com.example.tutormatch.repository;

import java.util.List;
import java.util.Optional;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.TutorProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminTutorQueries extends Repository<TutorProfile, Long> {
    long countByApprovalStatus(ApprovalStatus status);

    @EntityGraph(attributePaths = "user")
    @Query("""
            select t from TutorProfile t
            where (:status is null or t.approvalStatus = :status)
            order by case when t.approvalStatus = :pending then 0 else 1 end, t.id desc
            """)
    List<TutorProfile> list(@Param("status") ApprovalStatus status, @Param("pending") ApprovalStatus pending);

    @EntityGraph(attributePaths = "user")
    Optional<TutorProfile> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TutorProfile t where t.id = :id")
    Optional<TutorProfile> findForReview(@Param("id") Long id);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/AdminUserQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminUserQueries extends Repository<User, Long> {
    long countByRole(Role role);

    @Query("""
            select u from User u
            where (:role is null or u.role = :role)
            and (lower(u.fullName) like :pattern escape '!' or lower(u.email) like :pattern escape '!')
            """)
    Page<User> search(@Param("pattern") String pattern, @Param("role") Role role, Pageable pageable);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/BookingQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface BookingQueries extends Repository<BookingRequest, Long> {
    boolean existsByStudentIdAndTutorIdAndStatus(Long studentId, Long tutorId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.id = :id")
    Optional<BookingRequest> lockById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByTutorUserIdOrderByCreatedAtDesc(Long tutorUserId);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/BookingRequestRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.BookingRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, Long> {
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/MatchRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.math.BigDecimal;
import java.util.List;

public interface MatchRepository extends Repository<TutorSubject, Long> {
    @Query("""
        select t from TutorSubject pair join pair.tutorProfile t join fetch t.user
        where pair.subject.id = :subjectId and pair.level = :level
          and t.approvalStatus = com.example.tutormatch.entity.ApprovalStatus.APPROVED
          and t.user.enabled = true
          and (:minRate is null or t.hourlyRate >= :minRate)
          and (:maxRate is null or t.hourlyRate <= :maxRate)
          and (:mode is null or t.teachingMode = :mode or t.teachingMode = com.example.tutormatch.entity.TeachingMode.BOTH)
          and (:city is null or lower(t.city) = lower(:city))
        order by t.hourlyRate, t.id
        """)
    List<TutorProfile> search(Long subjectId, Level level, BigDecimal minRate, BigDecimal maxRate, TeachingMode mode, String city);

    @Query("select p from TutorSubject p join fetch p.subject where p.tutorProfile in :profiles order by p.subject.name, p.level")
    List<TutorSubject> subjectsFor(List<TutorProfile> profiles);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/SubjectRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByName(String name);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/TutorAccountQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.User;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface TutorAccountQueries extends Repository<User, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email = :email")
    Optional<User> lockByEmail(@Param("email") String email);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/TutorProfileQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface TutorProfileQueries extends Repository<TutorProfile, Long> {
    Optional<TutorProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<TutorProfile> findWithUserById(Long id);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/TutorProfileRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/TutorSubjectQueries.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TutorSubject;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import java.util.List;
import java.util.Optional;

public interface TutorSubjectQueries extends Repository<TutorSubject, Long> {
    @EntityGraph(attributePaths = "subject")
    List<TutorSubject> findByTutorProfileIdOrderBySubjectNameAscLevelAsc(Long tutorProfileId);

    @EntityGraph(attributePaths = "subject")
    Optional<TutorSubject> findByTutorProfileIdAndSubjectIdAndLevel(Long tutorProfileId, Long subjectId, Level level);

    void deleteByTutorProfileId(Long tutorProfileId);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/TutorSubjectRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorSubject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorSubjectRepository extends JpaRepository<TutorSubject, Long> {
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/repository/UserRepository.java

````java
package com.example.tutormatch.repository;

import com.example.tutormatch.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/AdminService.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.AdminUserQueries;
import com.example.tutormatch.repository.AdminTutorQueries;
import com.example.tutormatch.repository.AdminSubjectQueries;
import com.example.tutormatch.exception.AdminRuleException;
import com.example.tutormatch.repository.AdminBookingQueries;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.repository.TutorSubjectQueries;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private static final int PAGE_SIZE = 15;
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final AdminUserQueries userQueries;
    private final AdminTutorQueries tutorQueries;
    private final AdminSubjectQueries subjectQueries;
    private final AdminBookingQueries bookingQueries;
    private final TutorSubjectQueries tutorSubjects;

    AdminService(UserRepository users, SubjectRepository subjects, AdminUserQueries userQueries,
                 AdminTutorQueries tutorQueries, AdminSubjectQueries subjectQueries,
                 AdminBookingQueries bookingQueries, TutorSubjectQueries tutorSubjects) {
        this.users = users;
        this.subjects = subjects;
        this.userQueries = userQueries;
        this.tutorQueries = tutorQueries;
        this.subjectQueries = subjectQueries;
        this.bookingQueries = bookingQueries;
        this.tutorSubjects = tutorSubjects;
    }

    public Overview overview() {
        Map<BookingStatus, Long> counts = new EnumMap<>(BookingStatus.class);
        for (BookingStatus status : BookingStatus.values()) {
            counts.put(status, 0L);
        }
        bookingQueries.countByStatus().forEach(row -> counts.put(row.getStatus(), row.getTotal()));
        return new Overview(userQueries.countByRole(Role.STUDENT), userQueries.countByRole(Role.TUTOR),
                tutorQueries.countByApprovalStatus(ApprovalStatus.PENDING), counts);
    }

    public List<TutorProfile> tutors(ApprovalStatus status) {
        return tutorQueries.list(status, ApprovalStatus.PENDING);
    }

    public TutorReview tutorReview(Long id) {
        TutorProfile profile = tutorQueries.findById(id).orElse(null);
        return profile == null ? null
                : new TutorReview(profile, tutorSubjects.findByTutorProfileIdOrderBySubjectNameAscLevelAsc(id));
    }

    @Transactional
    public void approve(Long id) {
        review(id, ApprovalStatus.APPROVED, null);
    }

    @Transactional
    public void reject(Long id, String reason) {
        review(id, ApprovalStatus.REJECTED,
                validatedText(reason, 2000, "Lý do từ chối phải có từ 1 đến 2000 ký tự."));
    }

    private void review(Long id, ApprovalStatus status, String reason) {
        TutorProfile profile = tutorQueries.findForReview(id)
                .orElseThrow(() -> new AdminRuleException("Không tìm thấy hồ sơ gia sư."));
        if (profile.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new AdminRuleException("Chỉ có thể xử lý hồ sơ đang chờ duyệt.");
        }
        profile.setApprovalStatus(status);
        profile.setRejectionReason(reason);
        profile.setReviewedAt(LocalDateTime.now());
    }

    public Page<User> users(String query, Role role, int page) {
        String pattern = "%" + query.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return userQueries.search(pattern, role, pageRequest(page));
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled, String actorEmail) {
        User user = users.findById(id)
                .orElseThrow(() -> new AdminRuleException("Không tìm thấy tài khoản."));
        if (!enabled && user.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new AdminRuleException("Bạn không thể khóa tài khoản đang đăng nhập.");
        }
        user.setEnabled(enabled);
    }

    public List<Subject> subjects() {
        return subjects.findAll(Sort.by("name", "id"));
    }

    @Transactional
    public void addSubject(String name) {
        String normalized = subjectName(name);
        if (subjectQueries.existsByNameIgnoreCase(normalized)) {
            throw new AdminRuleException("Tên môn học đã tồn tại.");
        }
        Subject subject = new Subject();
        subject.setName(normalized);
        subjects.save(subject);
    }

    @Transactional
    public void renameSubject(Long id, String name) {
        String normalized = subjectName(name);
        Subject subject = findSubject(id);
        if (subjectQueries.existsByNameIgnoreCaseAndIdNot(normalized, id)) {
            throw new AdminRuleException("Tên môn học đã tồn tại.");
        }
        subject.setName(normalized);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = findSubject(id);
        if (subjectQueries.isUsed(id)) {
            throw new AdminRuleException("Môn học đang được sử dụng.");
        }
        subjects.delete(subject);
    }

    public Page<BookingRequest> bookings(BookingStatus status, int page) {
        return bookingQueries.list(status, pageRequest(page));
    }

    private Subject findSubject(Long id) {
        return subjects.findById(id).orElseThrow(() -> new AdminRuleException("Không tìm thấy môn học."));
    }

    private String subjectName(String name) {
        return validatedText(name, 255, "Tên môn học phải có từ 1 đến 255 ký tự.");
    }

    private String validatedText(String text, int maxLength, String error) {
        String value = text == null ? "" : text.strip();
        if (value.isEmpty() || value.length() > maxLength) {
            throw new AdminRuleException(error);
        }
        return value;
    }

    private PageRequest pageRequest(int page) {
        return PageRequest.of(Math.max(0, page), PAGE_SIZE, NEWEST_FIRST);
    }

    public record Overview(long students, long tutors, long pendingTutors, Map<BookingStatus, Long> bookings) {
    }

    public record TutorReview(TutorProfile profile, List<TutorSubject> subjects) {
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/BookingService.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.BookingQueries;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookingService {
    private final BookingRequestRepository bookings;
    private final BookingQueries bookingQueries;
    private final TutorAccountQueries accounts;
    private final UserRepository users;
    private final TutorProfileQueries profiles;
    private final TutorSubjectQueries subjects;

    public BookingService(BookingRequestRepository bookings, BookingQueries bookingQueries,
                          TutorAccountQueries accounts, UserRepository users,
                          TutorProfileQueries profiles, TutorSubjectQueries subjects) {
        this.bookings = bookings;
        this.bookingQueries = bookingQueries;
        this.accounts = accounts;
        this.users = users;
        this.profiles = profiles;
        this.subjects = subjects;
    }

    @Transactional
    public void create(String email, Long tutorId, Long subjectId, Level level,
                       String preferredSchedule, String message) {
        User student = accounts.lockByEmail(email).orElseThrow(BookingService::forbidden);
        requireRole(student, Role.STUDENT);
        String schedule = preferredSchedule.strip();
        String note = message.strip();
        if (schedule.isEmpty() || schedule.length() > 255 || note.length() > 1000) {
            throw new IllegalArgumentException("Nhập lịch học tối đa 255 ký tự và lời nhắn tối đa 1.000 ký tự.");
        }

        TutorProfile tutor = profiles.findWithUserById(tutorId)
                .filter(BookingService::isPublic)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        TutorSubject offering = subjects.findByTutorProfileIdAndSubjectIdAndLevel(tutorId, subjectId, level)
                .orElseThrow(() -> new IllegalArgumentException("Hãy chọn môn học và cấp học mà gia sư đang dạy."));
        if (bookingQueries.existsByStudentIdAndTutorIdAndStatus(student.getId(), tutorId, BookingStatus.PENDING)) {
            throw new IllegalArgumentException("Bạn đã gửi một yêu cầu đang chờ gia sư trả lời.");
        }

        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(offering.getSubject());
        booking.setLevel(offering.getLevel());
        booking.setPreferredSchedule(schedule);
        booking.setMessage(note);
        booking.setStatus(BookingStatus.PENDING);
        bookings.save(booking);
    }

    @Transactional
    public void respond(String email, Long id, boolean accept) {
        User tutor = account(email, Role.TUTOR);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getTutor().getUser().getId().equals(tutor.getId())) {
            throw forbidden();
        }
        transition(booking, accept ? BookingStatus.ACCEPTED : BookingStatus.DECLINED);
    }

    @Transactional
    public void cancel(String email, Long id) {
        User student = account(email, Role.STUDENT);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getStudent().getId().equals(student.getId())) {
            throw forbidden();
        }
        transition(booking, BookingStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<BookingRequest> forStudent(String email) {
        return bookingQueries.findByStudentIdOrderByCreatedAtDesc(account(email, Role.STUDENT).getId());
    }

    @Transactional(readOnly = true)
    public List<BookingRequest> forTutor(String email) {
        return bookingQueries.findByTutorUserIdOrderByCreatedAtDesc(account(email, Role.TUTOR).getId());
    }

    private BookingRequest findForUpdate(Long id) {
        return bookingQueries.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void transition(BookingRequest booking, BookingStatus status) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Yêu cầu này đã được xử lý.");
        }
        booking.setStatus(status);
        bookings.save(booking);
    }

    private User account(String email, Role role) {
        User user = users.findByEmail(email).orElseThrow(BookingService::forbidden);
        requireRole(user, role);
        return user;
    }

    private static void requireRole(User user, Role role) {
        if (user.getRole() != role || !user.isEnabled()) {
            throw forbidden();
        }
    }

    static boolean isPublic(TutorProfile tutor) {
        return tutor.getApprovalStatus() == ApprovalStatus.APPROVED && tutor.getUser().isEnabled();
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/CvStorage.java

````java
package com.example.tutormatch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

@Component
public class CvStorage {
    private static final Logger log = LoggerFactory.getLogger(CvStorage.class);
    private static final long SIZE_LIMIT = 5 * 1024 * 1024;
    private static final byte[] PDF_SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private final Path directory;

    CvStorage(@Value("${app.upload.dir:uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    String store(MultipartFile upload) {
        String filename = upload.getOriginalFilename();
        if (upload.getSize() > SIZE_LIMIT || filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Chỉ tải lên tệp PDF dung lượng tối đa 5 MB.");
        }

        String storedName = UUID.randomUUID() + ".pdf";
        Path target = resolve(storedName);
        try (InputStream input = upload.getInputStream()) {
            if (!Arrays.equals(input.readNBytes(PDF_SIGNATURE.length), PDF_SIGNATURE)) {
                throw new IllegalArgumentException("Tệp tải lên phải là PDF.");
            }
            Files.createDirectories(directory);
            try (var output = Files.newOutputStream(target)) {
                output.write(PDF_SIGNATURE);
                input.transferTo(output);
            }
            return storedName;
        } catch (IOException failure) {
            delete(storedName);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lưu tệp CV.", failure);
        }
    }

    public Resource load(String storedName) {
        if (storedName == null || !storedName.matches("[a-f0-9-]{36}\\.pdf")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Path target = resolve(storedName);
        if (Files.isSymbolicLink(target) || !Files.isRegularFile(target) || !Files.isReadable(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new FileSystemResource(target);
    }

    void delete(String storedName) {
        if (storedName == null || !storedName.matches("[a-f0-9-]{36}\\.pdf")) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(storedName));
        } catch (IOException failure) {
            log.warn("Could not remove stored CV {}", storedName, failure);
        }
    }

    private Path resolve(String storedName) {
        return directory.resolve(storedName);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/MatchingService.java

````java
package com.example.tutormatch.service;

import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatchingService {
    private final MatchRepository matches;

    public Map<TutorProfile,List<TutorSubject>> search(SearchForm form) {
        String city = form.getMode() == TeachingMode.IN_PERSON ? form.getCity() : null;
        List<TutorProfile> profiles = matches.search(form.getSubjectId(), form.getLevel(),
                form.getMinRate(), form.getMaxRate(), form.getMode(),
                city == null || city.isBlank() ? null : city.strip());
        Map<TutorProfile,List<TutorSubject>> results = new LinkedHashMap<>();
        for (TutorProfile profile : profiles) results.put(profile, new ArrayList<>());
        if (!profiles.isEmpty()) {
            for (TutorSubject pair : matches.subjectsFor(profiles)) {
                results.get(pair.getTutorProfile()).add(pair);
            }
        }
        return results;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/RegistrationService.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.dto.RegistrationForm;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public RegistrationService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public void register(RegistrationForm form, Role role) {
        String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
        User user = new User();
        user.setEmail(email);
        user.setFullName(form.getFullName().strip());
        user.setPasswordHash(encoder.encode(form.getPassword()));
        user.setRole(role);
        users.saveAndFlush(user);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/service/TutorProfileService.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.dto.TutorProfileForm;
import com.example.tutormatch.repository.TutorAccountQueries;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.TutorSubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TutorProfileService {
    private final TutorProfileRepository profiles;
    private final TutorSubjectRepository subjects;
    private final TutorProfileQueries profileQueries;
    private final TutorSubjectQueries subjectQueries;
    private final TutorAccountQueries accounts;
    private final UserRepository users;
    private final SubjectRepository catalog;
    private final CvStorage cvStorage;

    public TutorProfileService(TutorProfileRepository profiles, TutorSubjectRepository subjects,
                               TutorProfileQueries profileQueries, TutorSubjectQueries subjectQueries,
                               TutorAccountQueries accounts, UserRepository users, SubjectRepository catalog,
                               CvStorage cvStorage) {
        this.profiles = profiles;
        this.subjects = subjects;
        this.profileQueries = profileQueries;
        this.subjectQueries = subjectQueries;
        this.accounts = accounts;
        this.users = users;
        this.catalog = catalog;
        this.cvStorage = cvStorage;
    }

    public TutorProfile ownProfile(String email) {
        User user = users.findByEmail(email).orElseThrow(TutorProfileService::forbidden);
        requireTutor(user);
        return profileQueries.findByUserId(user.getId()).orElse(null);
    }

    public TutorProfile viewProfile(Long id, boolean administrator) {
        return profileQueries.findWithUserById(id)
                .filter(profile -> administrator || BookingService.isPublic(profile))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<TutorSubject> offerings(Long profileId) {
        return subjectQueries.findByTutorProfileIdOrderBySubjectNameAscLevelAsc(profileId);
    }

    public List<Subject> catalog() {
        return catalog.findAll(Sort.by("name"));
    }

    @Transactional
    public void save(String email, TutorProfileForm form, MultipartFile cv) {
        User user = accounts.lockByEmail(email).orElseThrow(TutorProfileService::forbidden);
        requireTutor(user);
        if (form.getTeachingMode() != TeachingMode.ONLINE && clean(form.getCity()).isEmpty()) {
            throw new IllegalArgumentException("Hãy nhập tỉnh hoặc thành phố nếu bạn dạy trực tiếp.");
        }
        List<TutorSubject> selected = selectedOfferings(form.getOfferings());
        TutorProfile profile = profileQueries.findByUserId(user.getId()).orElseGet(TutorProfile::new);
        profile.setUser(user);
        profile.setBio(form.getBio().strip());
        profile.setEducation(clean(form.getEducation()));
        profile.setExperience(clean(form.getExperience()));
        profile.setYearsExperience(form.getYearsExperience());
        profile.setHourlyRate(form.getHourlyRate());
        profile.setTeachingMode(form.getTeachingMode());
        profile.setCity(clean(form.getCity()));
        profile.setApprovalStatus(ApprovalStatus.PENDING);
        profile.setRejectionReason(null);
        profile.setReviewedAt(null);

        if (cv != null && !cv.isEmpty()) {
            replaceCv(profile, cv);
        }
        profiles.save(profile);
        subjectQueries.deleteByTutorProfileId(profile.getId());
        subjects.flush();
        selected.forEach(offering -> offering.setTutorProfile(profile));
        subjects.saveAll(selected);
    }

    private List<TutorSubject> selectedOfferings(List<TutorProfileForm.OfferingRow> rows) {
        Map<Long, Subject> available = catalog().stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
        Set<SubjectLevel> seen = new HashSet<>();
        return rows.stream().map(row -> {
            Subject subject = available.get(row.getSubjectId());
            if (subject == null) {
                throw new IllegalArgumentException("Hãy chọn môn học có trong danh sách.");
            }
            if (!seen.add(new SubjectLevel(row.getSubjectId(), row.getLevel()))) {
                throw new IllegalArgumentException("Mỗi cặp môn học và cấp học chỉ xuất hiện một lần.");
            }
            TutorSubject offering = new TutorSubject();
            offering.setSubject(subject);
            offering.setLevel(row.getLevel());
            return offering;
        }).toList();
    }

    private record SubjectLevel(Long subjectId, Level level) {
    }

    private void replaceCv(TutorProfile profile, MultipartFile cv) {
        String oldFile = profile.getCvFilePath();
        String newFile = cvStorage.store(cv);
        profile.setCvFilePath(newFile);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    cvStorage.delete(oldFile);
                } else if (status == STATUS_ROLLED_BACK) {
                    cvStorage.delete(newFile);
                }
            }
        });
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static void requireTutor(User user) {
        if (user.getRole() != Role.TUTOR || !user.isEnabled()) {
            throw forbidden();
        }
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/java/com/example/tutormatch/TutorMatchApplication.java

````java
package com.example.tutormatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TutorMatchApplication {
    public static void main(String[] args) {
        SpringApplication.run(TutorMatchApplication.class, args);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/application.properties

````properties
spring.application.name=TutorMatch
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/tutormatch?createDatabaseIfNotExist=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=6MB
app.seed.enabled=${SEED_DATA:true}
app.upload.dir=${UPLOAD_DIR:uploads}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/messages.properties

````properties
tutor.level.PRIMARY=Tiểu học
tutor.level.SECONDARY=THCS
tutor.level.HIGH_SCHOOL=THPT
tutor.level.UNIVERSITY=Đại học
tutor.mode.ONLINE=Trực tuyến
tutor.mode.IN_PERSON=Trực tiếp
tutor.mode.BOTH=Trực tuyến và trực tiếp
tutor.approval.PENDING=Chờ duyệt
tutor.approval.APPROVED=Đã duyệt
tutor.approval.REJECTED=Từ chối duyệt
tutor.booking.PENDING=Chờ phản hồi
tutor.booking.ACCEPTED=Đã chấp nhận
tutor.booking.DECLINED=Đã từ chối
tutor.booking.CANCELLED=Đã hủy
admin.role.ADMIN=Quản trị viên
admin.role.TUTOR=Gia sư
admin.role.STUDENT=Học viên
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/static/js/tutor-profile.js

````js
const rows = document.querySelector("#offering-rows");
const add = document.querySelector("#add-offering");
const prototypeRow = rows.firstElementChild.cloneNode(true);

function renumberRows() {
    Array.from(rows.children).forEach((row, index) => {
        row.querySelectorAll("select").forEach((select) => {
            select.name = `offerings[${index}].${select.dataset.field}`;
            select.id = `offering-${index}-${select.dataset.field}`;
        });
    });
}

add.hidden = false;
rows.querySelectorAll("[data-remove-offering]").forEach((button) => {
    button.hidden = false;
});

add.addEventListener("click", () => {
    const row = prototypeRow.cloneNode(true);
    row.querySelectorAll("select").forEach((select) => {
        select.value = "";
    });
    row.querySelector("[data-remove-offering]").hidden = false;
    rows.append(row);
    renumberRows();
    row.querySelector("select").focus();
});

rows.addEventListener("click", (event) => {
    const button = event.target.closest("[data-remove-offering]");
    if (button) {
        const row = button.closest("[data-offering-row]");
        const neighbor = row.nextElementSibling || row.previousElementSibling;
        row.remove();
        renumberRows();
        (neighbor?.querySelector("select") || add).focus();
    }
});
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/bookings.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý yêu cầu học | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <h1 class="mb-4">Quản lý yêu cầu học</h1>
    <form th:action="@{/admin/bookings}" method="get" class="row gy-2 gx-3 align-items-end mb-4">
        <div class="col-auto">
            <label for="status" class="form-label">Trạng thái yêu cầu</label>
            <select id="status" name="status" class="form-select">
                <option value="">Tất cả</option>
                <option th:each="status : ${statuses}" th:value="${status}" th:selected="${status == selectedStatus}"
                        th:text="#{${'tutor.booking.' + status.name()}}"></option>
            </select>
        </div>
        <div class="col-auto"><button type="submit" class="btn btn-primary">Lọc</button></div>
    </form>
    <p th:if="${bookings.isEmpty()}" class="text-body-secondary">Không có yêu cầu phù hợp.</p>
    <div th:unless="${bookings.isEmpty()}" class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th scope="col">Học viên</th>
                    <th scope="col">Gia sư</th>
                    <th scope="col">Môn học</th>
                    <th scope="col">Lịch đề xuất</th>
                    <th scope="col">Ngày gửi</th>
                    <th scope="col">Trạng thái</th>
                </tr>
            </thead>
            <tbody>
                <tr th:each="booking : ${bookings.content}">
                    <td th:text="${booking.student.fullName}"></td>
                    <td th:text="${booking.tutor.user.fullName}"></td>
                    <td th:text="${booking.subject.name}"></td>
                    <td class="text-break" th:text="${booking.preferredSchedule}"></td>
                    <td th:text="${#temporals.format(booking.createdAt, 'dd/MM/yyyy HH:mm')}"></td>
                    <td th:text="#{${'tutor.booking.' + booking.status.name()}}"></td>
                </tr>
            </tbody>
        </table>
    </div>
    <nav th:replace="~{admin/fragments :: pagination(${bookings},
        @{/admin/bookings(status=${selectedStatus},page=${bookings.number - 1})},
        @{/admin/bookings(status=${selectedStatus},page=${bookings.number + 1})})}"></nav>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/dashboard.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tổng quan quản trị | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <h1 class="mb-4">Tổng quan quản trị</h1>
    <div class="row row-cols-1 row-cols-sm-3 g-3 mb-4">
        <div class="col">
            <a class="card h-100 text-decoration-none" th:href="@{/admin/users(role='STUDENT')}">
                <div class="card-body">
                    <h2 class="h6">Học viên</h2>
                    <div class="fs-2" th:text="${overview.students}"></div>
                </div>
            </a>
        </div>
        <div class="col">
            <a class="card h-100 text-decoration-none" th:href="@{/admin/users(role='TUTOR')}">
                <div class="card-body">
                    <h2 class="h6">Gia sư</h2>
                    <div class="fs-2" th:text="${overview.tutors}"></div>
                </div>
            </a>
        </div>
        <div class="col">
            <a class="card h-100 text-decoration-none" th:href="@{/admin/tutors(status='PENDING')}">
                <div class="card-body">
                    <h2 class="h6">Hồ sơ chờ duyệt</h2>
                    <div class="fs-2" th:text="${overview.pendingTutors}"></div>
                </div>
            </a>
        </div>
    </div>
    <h2 class="h4 mb-3">Yêu cầu học theo trạng thái</h2>
    <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-4 g-3">
        <div class="col" th:each="status : ${bookingStatuses}">
            <a class="card h-100 text-decoration-none" th:href="@{/admin/bookings(status=${status})}">
                <div class="card-body">
                    <h3 class="h6" th:text="#{${'tutor.booking.' + status.name()}}"></h3>
                    <div class="fs-2" th:text="${overview.bookings.get(status)}"></div>
                </div>
            </a>
        </div>
    </div>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/fragments.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<body>
<div th:fragment="alerts">
    <div class="alert alert-success" role="status" th:if="${success}" th:text="${success}"></div>
    <div class="alert alert-danger" role="alert" th:if="${error}" th:text="${error}"></div>
</div>
<nav th:fragment="pagination(page, previous, next)" th:if="${page.totalPages > 1}"
     aria-label="Phân trang" class="d-flex align-items-center gap-3">
    <a th:if="${page.hasPrevious()}" class="btn btn-outline-secondary" th:href="${previous}">Trang trước</a>
    <span class="text-body-secondary" th:text="|Trang ${page.number + 1} / ${page.totalPages}|"></span>
    <a th:if="${page.hasNext()}" class="btn btn-outline-secondary" th:href="${next}">Trang sau</a>
</nav>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/subjects.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý môn học | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <h1 class="mb-4">Quản lý môn học</h1>
    <div th:replace="~{admin/fragments :: alerts}"></div>
    <form th:action="@{/admin/subjects}" method="post" class="row gy-2 gx-3 align-items-end mb-4">
        <div class="col-sm-auto">
            <label for="new-name" class="form-label">Tên môn học mới</label>
            <input id="new-name" name="name" class="form-control" required maxlength="255">
        </div>
        <div class="col-auto"><button type="submit" class="btn btn-primary">Thêm môn học</button></div>
    </form>
    <p th:if="${#lists.isEmpty(subjects)}" class="text-body-secondary">Chưa có môn học.</p>
    <ul th:unless="${#lists.isEmpty(subjects)}" class="list-group">
        <li th:each="subject : ${subjects}" class="list-group-item d-flex flex-wrap gap-2 align-items-center">
            <form th:action="@{/admin/subjects/{id}(id=${subject.id})}" method="post" class="d-flex gap-2">
                <label class="visually-hidden" th:for="|subject-${subject.id}|"
                       th:text="|Tên môn ${subject.name}|"></label>
                <input th:id="|subject-${subject.id}|" name="name" class="form-control" th:value="${subject.name}"
                       required maxlength="255">
                <button type="submit" class="btn btn-outline-primary text-nowrap">Đổi tên</button>
            </form>
            <form th:action="@{/admin/subjects/{id}/delete(id=${subject.id})}" method="post">
                <button type="submit" class="btn btn-outline-danger" th:attr="aria-label=|Xóa môn ${subject.name}|">Xóa</button>
            </form>
        </li>
    </ul>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/tutor-review.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hồ sơ gia sư | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <a th:href="@{/admin/tutors}">Quay lại danh sách hồ sơ</a>
    <div class="d-flex flex-wrap align-items-center gap-3 mt-3">
        <h1 class="mb-0" th:text="${tutor.user.fullName}"></h1>
        <span class="badge text-bg-secondary" th:text="#{${'tutor.approval.' + tutor.approvalStatus.name()}}"></span>
    </div>
    <p class="text-body-secondary mb-4" th:text="${tutor.user.email}"></p>
    <dl class="row">
        <th:block th:if="${tutor.education}">
            <dt class="col-sm-3">Học vấn</dt>
            <dd class="col-sm-9 text-break" th:text="${tutor.education}"></dd>
        </th:block>
        <th:block th:if="${tutor.experience}">
            <dt class="col-sm-3">Kinh nghiệm</dt>
            <dd class="col-sm-9 text-break" th:text="${tutor.experience}"></dd>
        </th:block>
        <th:block th:if="${tutor.yearsExperience != null}">
            <dt class="col-sm-3">Số năm kinh nghiệm</dt>
            <dd class="col-sm-9" th:text="${tutor.yearsExperience}"></dd>
        </th:block>
        <th:block th:if="${tutor.bio}">
            <dt class="col-sm-3">Giới thiệu</dt>
            <dd class="col-sm-9 text-break" th:text="${tutor.bio}"></dd>
        </th:block>
        <th:block th:if="${tutor.city}">
            <dt class="col-sm-3">Thành phố</dt>
            <dd class="col-sm-9" th:text="${tutor.city}"></dd>
        </th:block>
        <th:block th:if="${tutor.hourlyRate != null}">
            <dt class="col-sm-3">Học phí</dt>
            <dd class="col-sm-9" th:text="|${#numbers.formatDecimal(tutor.hourlyRate, 1, 'POINT', 0, 'COMMA')} đ/giờ|"></dd>
        </th:block>
        <th:block th:if="${tutor.teachingMode != null}">
            <dt class="col-sm-3">Hình thức dạy</dt>
            <dd class="col-sm-9" th:text="#{${'tutor.mode.' + tutor.teachingMode.name()}}"></dd>
        </th:block>
        <th:block th:unless="${#lists.isEmpty(subjects)}">
            <dt class="col-sm-3">Môn dạy</dt>
            <dd class="col-sm-9">
                <ul class="mb-0">
                    <li th:each="offering : ${subjects}"
                        th:text="|${offering.subject.name} · ${#messages.msg('tutor.level.' + offering.level.name())}|"></li>
                </ul>
            </dd>
        </th:block>
        <th:block th:if="${tutor.reviewedAt}">
            <dt class="col-sm-3">Ngày xét duyệt</dt>
            <dd class="col-sm-9" th:text="${#temporals.format(tutor.reviewedAt, 'dd/MM/yyyy HH:mm')}"></dd>
        </th:block>
        <th:block th:if="${tutor.rejectionReason}">
            <dt class="col-sm-3">Lý do từ chối</dt>
            <dd class="col-sm-9 text-break" th:text="${tutor.rejectionReason}"></dd>
        </th:block>
        <dt class="col-sm-3">CV</dt>
        <dd class="col-sm-9">
            <a th:if="${!#strings.isEmpty(tutor.cvFilePath)}"
               th:href="@{/tutors/{id}/cv(id=${tutor.id})}">Xem CV (PDF)</a>
            <span th:if="${#strings.isEmpty(tutor.cvFilePath)}" class="text-body-secondary">Chưa tải CV lên.</span>
        </dd>
    </dl>
    <div th:if="${tutor.approvalStatus.name() == 'PENDING'}" class="border-top mt-4 pt-4">
        <form th:action="@{/admin/tutors/{id}/approve(id=${tutor.id})}" method="post" class="mb-4">
            <button class="btn btn-success" type="submit">Duyệt hồ sơ</button>
        </form>
        <form th:action="@{/admin/tutors/{id}/reject(id=${tutor.id})}" method="post">
            <label for="reason" class="form-label">Lý do từ chối</label>
            <textarea id="reason" name="reason" class="form-control mb-2" required maxlength="2000" rows="3"></textarea>
            <button class="btn btn-outline-danger" type="submit">Từ chối hồ sơ</button>
        </form>
    </div>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/tutors.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Duyệt hồ sơ gia sư | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <h1 class="mb-4">Duyệt hồ sơ gia sư</h1>
    <div th:replace="~{admin/fragments :: alerts}"></div>
    <form th:action="@{/admin/tutors}" method="get" class="row gy-2 gx-3 align-items-end mb-4">
        <div class="col-auto">
            <label for="status" class="form-label">Trạng thái hồ sơ</label>
            <select id="status" name="status" class="form-select">
                <option value="">Tất cả</option>
                <option th:each="status : ${statuses}" th:value="${status}" th:selected="${status == selectedStatus}"
                        th:text="#{${'tutor.approval.' + status.name()}}"></option>
            </select>
        </div>
        <div class="col-auto"><button type="submit" class="btn btn-primary">Lọc</button></div>
    </form>
    <p th:if="${#lists.isEmpty(tutors)}" class="text-body-secondary">Không có hồ sơ phù hợp.</p>
    <article th:each="tutor : ${tutors}" class="card mb-3">
        <div class="card-body">
            <div class="d-flex flex-wrap gap-3 align-items-start justify-content-between">
                <div>
                    <h2 class="h5 mb-1" th:text="${tutor.user.fullName}"></h2>
                    <p class="text-body-secondary" th:text="${tutor.user.email}"></p>
                </div>
                <span class="badge text-bg-secondary"
                      th:text="#{${'tutor.approval.' + tutor.approvalStatus.name()}}"></span>
            </div>
            <a th:href="@{/admin/tutors/{id}(id=${tutor.id})}" class="btn btn-primary btn-sm">Xem hồ sơ</a>
            <a th:if="${!#strings.isEmpty(tutor.cvFilePath)}" th:href="@{/tutors/{id}/cv(id=${tutor.id})}"
               class="btn btn-outline-primary btn-sm">Xem CV (PDF)</a>
        </div>
    </article>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/admin/users.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý tài khoản | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-4">
    <h1 class="mb-4">Quản lý tài khoản</h1>
    <div th:replace="~{admin/fragments :: alerts}"></div>
    <form th:action="@{/admin/users}" method="get" class="row gy-2 gx-3 align-items-end mb-4">
        <div class="col-sm-auto">
            <label for="q" class="form-label">Tên hoặc email</label>
            <input id="q" type="search" name="q" th:value="${q}" class="form-control">
        </div>
        <div class="col-auto">
            <label for="role" class="form-label">Vai trò</label>
            <select id="role" name="role" class="form-select">
                <option value="">Tất cả</option>
                <option th:each="role : ${roles}" th:value="${role}" th:selected="${role == selectedRole}"
                        th:text="#{${'admin.role.' + role.name()}}"></option>
            </select>
        </div>
        <div class="col-auto"><button type="submit" class="btn btn-primary">Tìm tài khoản</button></div>
    </form>
    <p th:if="${users.isEmpty()}" class="text-body-secondary">Không tìm thấy tài khoản.</p>
    <div th:unless="${users.isEmpty()}" class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th scope="col">Họ tên</th>
                    <th scope="col">Email</th>
                    <th scope="col">Vai trò</th>
                    <th scope="col">Trạng thái</th>
                    <th scope="col">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <tr th:each="user : ${users.content}">
                    <th scope="row" th:text="${user.fullName}"></th>
                    <td th:text="${user.email}"></td>
                    <td th:text="#{${'admin.role.' + user.role.name()}}"></td>
                    <td th:text="${user.enabled ? 'Đang hoạt động' : 'Đã khóa'}"></td>
                    <td>
                        <span th:if="${user.email.equalsIgnoreCase(currentEmail)}"
                              class="text-body-secondary">Đang đăng nhập</span>
                        <form th:unless="${user.email.equalsIgnoreCase(currentEmail)}"
                              th:action="@{/admin/users/{id}/enabled(id=${user.id})}" method="post">
                            <input type="hidden" name="enabled" th:value="${!user.enabled}">
                            <button type="submit" class="btn btn-sm"
                                    th:classappend="${user.enabled ? 'btn-outline-danger' : 'btn-outline-success'}"
                                    th:text="${user.enabled ? 'Khóa' : 'Mở khóa'}"></button>
                        </form>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
    <nav th:replace="~{admin/fragments :: pagination(${users},
        @{/admin/users(q=${q},role=${selectedRole},page=${users.number - 1})},
        @{/admin/users(q=${q},role=${selectedRole},page=${users.number + 1})})}"></nav>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/auth/login.html

````html
<!DOCTYPE html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<div th:replace="~{fragments/layout :: nav}"></div>
<main class="container py-5">
    <section class="card card-body mx-auto" style="max-width:32rem">
        <h1>Đăng nhập</h1>
        <p th:if="${param.registered}" role="status">Đã tạo tài khoản. Bạn có thể đăng nhập ngay.</p>
        <p th:if="${param.logout}" role="status">Bạn đã đăng xuất.</p>
        <p th:if="${param.error}" role="alert">Email hoặc mật khẩu không đúng.</p>
        <p th:if="${param.disabled}" role="alert" lang="en">Your account has been disabled</p>
        <form th:action="@{/login}" method="post">
            <div>
                <label class="form-label mt-2" for="email">Email</label>
                <input class="form-control" id="email" name="email" type="email" autocomplete="username" required>
            </div>
            <div>
                <label class="form-label mt-2" for="password">Mật khẩu</label>
                <input class="form-control" id="password" name="password" type="password" autocomplete="current-password" required>
            </div>
            <button class="btn btn-primary my-3" type="submit">Đăng nhập</button>
        </form>
        <p>Chưa có tài khoản? <a th:href="@{/register/student}">Đăng ký học viên</a> hoặc
            <a th:href="@{/register/tutor}">đăng ký gia sư</a>.</p>
    </section>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/auth/register.html

````html
<!DOCTYPE html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng ký | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<div th:replace="~{fragments/layout :: nav}"></div>
<main class="container py-5">
    <section class="card card-body mx-auto" style="max-width:32rem">
        <h1>Đăng ký</h1>
        <form th:action="@{/register}" th:object="${form}" method="post">
            <div>
                <label class="form-label mt-2" for="role">Loại tài khoản</label>
                <select class="form-select" id="role" th:field="*{role}" required>
                    <option value="STUDENT">Học viên</option>
                    <option value="TUTOR">Gia sư</option>
                </select>
                <p class="text-danger" th:errors="*{role}" role="alert"></p>
            </div>
            <div>
                <label class="form-label mt-2" for="fullName">Họ và tên</label>
                <input class="form-control" id="fullName" th:field="*{fullName}" autocomplete="name" maxlength="120" required>
                <p class="text-danger" th:errors="*{fullName}" role="alert"></p>
            </div>
            <div>
                <label class="form-label mt-2" for="email">Email</label>
                <input class="form-control" id="email" th:field="*{email}" type="email" autocomplete="email" maxlength="254" required>
                <p class="text-danger" th:errors="*{email}" role="alert"></p>
            </div>
            <div>
                <label class="form-label mt-2" for="password">Mật khẩu</label>
                <input class="form-control" id="password" name="password" type="password" autocomplete="new-password" minlength="8" maxlength="72" required>
                <p class="text-danger" th:errors="*{password}" role="alert"></p>
            </div>
            <button class="btn btn-primary my-3" type="submit">Tạo tài khoản</button>
        </form>
        <p>Đã có tài khoản? <a th:href="@{/login}">Đăng nhập</a>.</p>
    </section>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/error.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Lỗi | TutorMatch</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"></head>
<body><nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5"><h1>Không thể mở trang</h1><p th:text="${detail ?: 'Vui lòng kiểm tra đường dẫn hoặc quay về trang chủ.'}"></p><a th:href="@{/}">Về trang chủ</a></main></body></html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/fragments/layout.html

````html
<!doctype html><html lang="vi" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security"><body>
<nav th:fragment="nav" class="navbar bg-dark navbar-dark sticky-top"><div class="container d-flex flex-wrap gap-3 justify-content-start">
<a class="navbar-brand" th:href="@{/}">TutorMatch</a>
<a class="link-light" sec:authorize="hasRole('ADMIN')" th:href="@{/admin}">Tổng quan</a>
<a class="link-light" sec:authorize="hasRole('ADMIN')" th:href="@{/admin/tutors}">Duyệt hồ sơ</a>
<a class="link-light" sec:authorize="hasRole('ADMIN')" th:href="@{/admin/users}">Tài khoản</a>
<a class="link-light" sec:authorize="hasRole('ADMIN')" th:href="@{/admin/subjects}">Môn học</a>
<a class="link-light" sec:authorize="hasRole('ADMIN')" th:href="@{/admin/bookings}">Lịch hẹn</a>
<a class="link-light" sec:authorize="hasRole('TUTOR')" th:href="@{/tutor/dashboard}">Bảng gia sư</a>
<a class="link-light" sec:authorize="hasRole('STUDENT')" th:href="@{/student/search}">Tìm gia sư</a>
<a class="link-light" sec:authorize="hasRole('STUDENT')" th:href="@{/student/requests}">Yêu cầu của tôi</a>
<a class="link-light" sec:authorize="isAnonymous()" th:href="@{/login}">Đăng nhập</a>
<a class="link-light" sec:authorize="isAnonymous()" th:href="@{/register}">Đăng ký</a>
<form sec:authorize="isAuthenticated()" th:action="@{/logout}" method="post" class="ms-auto"><button class="btn btn-outline-light btn-sm">Đăng xuất</button></form>
</div></nav></body></html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/home.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Trang chủ | TutorMatch</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"></head>
<body><nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5"><div class="bg-body-tertiary border rounded p-5"><h1>Tìm gia sư cho môn bạn đang học</h1><p class="lead">Chọn môn học, cấp học và học phí để tìm gia sư dạy trực tuyến hoặc tại thành phố của bạn.</p><a class="btn btn-primary" sec:authorize="isAnonymous()" th:href="@{/register}">Tạo tài khoản</a></div></main></body></html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/student/requests.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Yêu cầu của tôi | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5">
    <h1>Yêu cầu của tôi</h1>
    <div class="alert alert-success" role="status" th:if="${success}" th:text="${success}"></div>
    <div class="alert alert-danger" role="alert" th:if="${error}" th:text="${error}"></div>

    <p th:if="${bookings.empty}">Bạn chưa gửi yêu cầu học nào.</p>
    <a th:href="@{/student/search}">Tìm gia sư</a>
    <article class="card card-body my-3" th:each="booking : ${bookings}">
        <h2 class="h5" th:text="${booking.tutor.user.fullName}"></h2>
        <div th:replace="~{tutor/booking-details :: details(${booking})}"></div>
        <p th:if="${booking.status.name() == 'ACCEPTED'}">
            <b>Email gia sư</b> <a th:href="|mailto:${booking.tutor.user.email}|" th:text="${booking.tutor.user.email}"></a>
        </p>
        <form method="post" th:action="@{/student/requests/{id}/cancel(id=${booking.id})}" th:if="${booking.status.name() == 'PENDING'}">
            <button class="btn btn-outline-danger">Hủy yêu cầu</button>
        </form>
    </article>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/student/search.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Tìm gia sư | TutorMatch</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"></head>
<body><nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5"><h1>Tìm gia sư</h1><form th:action="@{/student/search}" th:object="${form}" class="row g-3 my-3"><input type="hidden" name="submitted" value="true">
<div class="col-md-4"><label for="subjectId" class="form-label">Môn học</label><select class="form-select" th:field="*{subjectId}" required><option value="">Chọn môn</option><option th:each="s : ${subjects}" th:value="${s.id}" th:text="${s.name}"></option></select><div class="text-danger" th:errors="*{subjectId}"></div></div>
<div class="col-md-4"><label for="level" class="form-label">Cấp học</label><select class="form-select" th:field="*{level}" required><option value="">Chọn cấp học</option><option value="PRIMARY">Tiểu học</option><option value="SECONDARY">THCS</option><option value="HIGH_SCHOOL">THPT</option><option value="UNIVERSITY">Đại học</option></select><div class="text-danger" th:errors="*{level}"></div></div>
<div class="col-md-4"><label for="mode" class="form-label">Hình thức</label><select class="form-select" th:field="*{mode}"><option value="">Tất cả</option><option value="ONLINE">Trực tuyến</option><option value="IN_PERSON">Trực tiếp</option></select><div class="text-danger" th:errors="*{mode}"></div></div>
<div class="col-md-4"><label for="minRate" class="form-label">Học phí tối thiểu (đ/giờ)</label><input class="form-control" th:field="*{minRate}" type="number" min="0" step="0.01"><div class="text-danger" th:errors="*{minRate}"></div></div>
<div class="col-md-4"><label for="maxRate" class="form-label">Học phí tối đa (đ/giờ)</label><input class="form-control" th:field="*{maxRate}" type="number" min="0" step="0.01"><div class="text-danger" th:errors="*{maxRate}"></div></div>
<div class="col-md-4"><label for="city" class="form-label">Thành phố (học trực tiếp)</label><input class="form-control" th:field="*{city}" ><div class="text-danger" th:errors="*{city}"></div></div>
<div><button class="btn btn-primary">Tìm gia sư</button></div></form>
<section th:if="${results != null}"><h2>Kết quả</h2><p th:if="${results.empty}">Không tìm thấy gia sư (No tutors found).</p>
<article class="card card-body my-3" th:each="entry : ${results}" th:with="t=${entry.key}">
<h3 th:text="${t.user.fullName}"></h3><ul><li th:each="pair : ${entry.value}" th:text="|${pair.subject.name} · ${#messages.msg('tutor.level.' + pair.level.name())}|"></li></ul>
<p th:text="|${t.hourlyRate} đ/giờ · ${#messages.msg('tutor.mode.' + t.teachingMode.name())} · ${t.city ?: ''}|"></p><p th:text="|${t.yearsExperience ?: 0} năm kinh nghiệm|"></p>
<a th:href="@{/tutors/{id}(id=${t.id})}">Xem hồ sơ</a></article></section></main></body></html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/tutor/booking-details.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<body>
<dl th:fragment="details(booking)" class="row mb-2">
    <dt class="col-sm-3">Môn học</dt>
    <dd class="col-sm-9" th:text="|${booking.subject.name} · ${#messages.msg('tutor.level.' + booking.level.name())}|"></dd>
    <dt class="col-sm-3">Lịch học mong muốn</dt>
    <dd class="col-sm-9 text-break" th:text="${booking.preferredSchedule}"></dd>
    <dt class="col-sm-3" th:unless="${#strings.isEmpty(booking.message)}">Lời nhắn</dt>
    <dd class="col-sm-9 text-break" style="white-space: pre-wrap" th:unless="${#strings.isEmpty(booking.message)}" th:text="${booking.message}"></dd>
    <dt class="col-sm-3">Trạng thái</dt>
    <dd class="col-sm-9" th:text="${#messages.msg('tutor.booking.' + booking.status.name())}"></dd>
    <dt class="col-sm-3">Đã gửi lúc</dt>
    <dd class="col-sm-9" th:text="${#temporals.format(booking.createdAt, 'HH:mm dd/MM/yyyy')}"></dd>
</dl>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/tutor/dashboard.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bảng gia sư | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5">
    <h1>Bảng gia sư</h1>
    <div class="alert alert-success" role="status" th:if="${success}" th:text="${success}"></div>
    <div class="alert alert-danger" role="alert" th:if="${error}" th:text="${error}"></div>

    <section class="card card-body my-4">
        <h2 class="h4">Hồ sơ</h2>
        <p th:if="${profile == null}">Tạo hồ sơ để quản trị viên duyệt và hiển thị cho học viên.</p>
        <th:block th:if="${profile != null}">
            <p th:text="${#messages.msg('tutor.approval.' + profile.approvalStatus.name())}"></p>
            <p class="text-break" th:if="${profile.approvalStatus.name() == 'REJECTED' and profile.rejectionReason}"
               th:text="|Lý do từ chối · ${profile.rejectionReason}|"></p>
        </th:block>
        <div>
            <a class="btn btn-primary" th:href="@{/tutor/profile}" th:text="${profile == null ? 'Tạo hồ sơ' : 'Chỉnh sửa hồ sơ'}"></a>
            <a th:if="${profile != null and profile.approvalStatus.name() == 'APPROVED'}" class="btn btn-outline-secondary"
               th:href="@{/tutors/{id}(id=${profile.id})}">Xem hồ sơ công khai</a>
        </div>
    </section>

    <section>
        <h2 class="h4">Yêu cầu học</h2>
        <p th:if="${bookings.empty}">Bạn chưa nhận được yêu cầu học nào.</p>
        <article class="card card-body my-3" th:each="booking : ${bookings}">
            <h3 class="h5" th:text="${booking.student.fullName}"></h3>
            <div th:replace="~{tutor/booking-details :: details(${booking})}"></div>
            <p th:if="${booking.status.name() == 'ACCEPTED'}">
                <b>Email học viên</b> <a th:href="|mailto:${booking.student.email}|" th:text="${booking.student.email}"></a>
            </p>
            <div class="d-flex flex-wrap gap-2" th:if="${booking.status.name() == 'PENDING'}">
                <form method="post" th:action="@{/tutor/requests/{id}/accept(id=${booking.id})}">
                    <button class="btn btn-primary">Chấp nhận</button>
                </form>
                <form method="post" th:action="@{/tutor/requests/{id}/decline(id=${booking.id})}">
                    <button class="btn btn-outline-danger">Từ chối</button>
                </form>
            </div>
        </article>
    </section>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/tutor/profile-form.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hồ sơ gia sư | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <script defer th:src="@{/js/tutor-profile.js}"></script>
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5">
    <h1>Hồ sơ gia sư</h1>
    <p class="text-body-secondary">Hồ sơ sẽ được quản trị viên duyệt sau mỗi lần bạn gửi.</p>
    <form method="post" enctype="multipart/form-data" th:action="@{/tutor/profile}" th:object="${profileForm}" class="row g-3">
        <div class="alert alert-danger" role="alert" th:if="${#fields.hasAnyErrors()}">
            <ul class="mb-0"><li th:each="error : ${#fields.allErrors()}" th:text="${error}"></li></ul>
        </div>
        <div class="col-12">
            <label for="bio" class="form-label">Giới thiệu</label>
            <textarea class="form-control" th:field="*{bio}" rows="4" maxlength="3000" required></textarea>
            <div class="text-danger" th:errors="*{bio}"></div>
        </div>
        <div class="col-md-6">
            <label for="education" class="form-label">Học vấn</label>
            <textarea class="form-control" th:field="*{education}" rows="3" maxlength="1500"></textarea>
            <div class="text-danger" th:errors="*{education}"></div>
        </div>
        <div class="col-md-6">
            <label for="experience" class="form-label">Kinh nghiệm giảng dạy</label>
            <textarea class="form-control" th:field="*{experience}" rows="3" maxlength="2000"></textarea>
            <div class="text-danger" th:errors="*{experience}"></div>
        </div>
        <div class="col-md-3">
            <label for="yearsExperience" class="form-label">Số năm kinh nghiệm</label>
            <input type="number" min="0" max="80" class="form-control" th:field="*{yearsExperience}">
            <div class="text-danger" th:errors="*{yearsExperience}"></div>
        </div>
        <div class="col-md-3">
            <label for="hourlyRate" class="form-label">Học phí (đ/giờ)</label>
            <input type="number" min="0.01" max="9999999999.99" step="0.01" class="form-control" th:field="*{hourlyRate}" required>
            <div class="text-danger" th:errors="*{hourlyRate}"></div>
        </div>
        <div class="col-md-3">
            <label for="teachingMode" class="form-label">Hình thức dạy</label>
            <select class="form-select" th:field="*{teachingMode}" required>
                <option value="">Chọn hình thức</option>
                <option th:each="mode : ${modes}" th:value="${mode}" th:text="${#messages.msg('tutor.mode.' + mode.name())}"></option>
            </select>
            <div class="text-danger" th:errors="*{teachingMode}"></div>
        </div>
        <div class="col-md-3">
            <label for="city" class="form-label">Tỉnh hoặc thành phố</label>
            <input class="form-control" th:field="*{city}" maxlength="255" aria-describedby="city-help">
            <div class="text-danger" th:errors="*{city}"></div>
            <p id="city-help" class="form-text mb-0">Bắt buộc nếu có dạy trực tiếp.</p>
        </div>
        <fieldset class="col-12">
            <legend class="h5">Môn học và cấp học</legend>
            <div id="offering-rows">
                <div class="row g-2 align-items-end mb-3" data-offering-row th:each="row, status : *{offerings}">
                    <label class="col-sm">
                        <span class="form-label d-block">Môn học</span>
                        <select class="form-select" data-field="subjectId" th:field="*{offerings[__${status.index}__].subjectId}" required>
                            <option value="">Chọn môn học</option>
                            <option th:each="subject : ${subjects}" th:value="${subject.id}" th:text="${subject.name}"></option>
                        </select>
                    </label>
                    <label class="col-sm">
                        <span class="form-label d-block">Cấp học</span>
                        <select class="form-select" data-field="level" th:field="*{offerings[__${status.index}__].level}" required>
                            <option value="">Chọn cấp học</option>
                            <option th:each="level : ${levels}" th:value="${level}"
                                    th:text="${#messages.msg('tutor.level.' + level.name())}"></option>
                        </select>
                    </label>
                    <div class="col-sm-auto">
                        <button type="button" class="btn btn-outline-danger" data-remove-offering hidden>Xóa dòng</button>
                    </div>
                </div>
            </div>
            <button type="button" class="btn btn-outline-primary" id="add-offering" hidden>Thêm môn và cấp học</button>
        </fieldset>
        <div class="col-md-6">
            <label for="cv" class="form-label">CV</label>
            <input id="cv" name="cv" type="file" class="form-control" accept="application/pdf,.pdf" aria-describedby="cv-help">
            <p id="cv-help" class="form-text">Không bắt buộc. Tệp PDF tối đa 5 MB.</p>
        </div>
        <div>
            <button class="btn btn-primary">Gửi hồ sơ để duyệt</button>
            <a class="btn btn-link" th:href="@{/tutor/dashboard}">Quay lại</a>
        </div>
    </form>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/main/resources/templates/tutor/public-profile.html

````html
<!doctype html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Hồ sơ gia sư | TutorMatch</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body>
<nav th:replace="~{fragments/layout :: nav}"></nav>
<main class="container py-5">
    <div class="alert alert-danger" role="alert" th:if="${error}" th:text="${error}"></div>
    <div class="row g-4">
        <div class="col-lg-7">
            <h1 th:text="${profile.user.fullName}"></h1>
            <p class="lead" th:if="${profile.hourlyRate != null}" th:text="|${#numbers.formatDecimal(profile.hourlyRate, 1, 'POINT', 0, 'COMMA')} đ/giờ|"></p>
            <p th:if="${profile.teachingMode != null}" th:text="${#messages.msg('tutor.mode.' + profile.teachingMode.name())}"></p>
            <p th:unless="${#strings.isEmpty(profile.city)}" th:text="${profile.city}"></p>
            <section th:unless="${#strings.isEmpty(profile.bio)}" class="mb-4">
                <h2 class="h4">Giới thiệu</h2>
                <p class="text-break" style="white-space: pre-wrap" th:text="${profile.bio}"></p>
            </section>
            <section th:unless="${#strings.isEmpty(profile.education)}" class="mb-4">
                <h2 class="h4">Học vấn</h2>
                <p class="text-break" style="white-space: pre-wrap" th:text="${profile.education}"></p>
            </section>
            <section th:if="${profile.yearsExperience != null or !#strings.isEmpty(profile.experience)}" class="mb-4">
                <h2 class="h4">Kinh nghiệm giảng dạy</h2>
                <p th:if="${profile.yearsExperience != null}" th:text="|${profile.yearsExperience} năm|"></p>
                <p th:unless="${#strings.isEmpty(profile.experience)}" class="text-break" style="white-space: pre-wrap" th:text="${profile.experience}"></p>
            </section>
            <section class="mb-4" th:unless="${offerings.empty}">
                <h2 class="h4">Môn học và cấp học</h2>
                <ul><li th:each="offering : ${offerings}" th:text="|${offering.subject.name} · ${#messages.msg('tutor.level.' + offering.level.name())}|"></li></ul>
            </section>
            <a th:if="${profile.cvFilePath}" class="btn btn-outline-secondary" th:href="@{/tutors/{id}/cv(id=${profile.id})}">Tải CV (PDF)</a>
        </div>
        <div class="col-lg-5" sec:authorize="hasRole('STUDENT')" th:unless="${offerings.empty}">
            <form class="card card-body" method="post" th:action="@{/student/requests}">
                <h2 class="h4">Gửi yêu cầu học</h2>
                <input type="hidden" name="tutorId" th:value="${profile.id}">
                <div class="mb-3">
                    <label for="offering" class="form-label">Môn học và cấp học</label>
                    <select class="form-select" id="offering" name="offering" required>
                        <option value="">Chọn môn và cấp học</option>
                        <option th:each="offering : ${offerings}" th:value="|${offering.subject.id}:${offering.level}|"
                                th:text="|${offering.subject.name} · ${#messages.msg('tutor.level.' + offering.level.name())}|"></option>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="preferredSchedule" class="form-label">Lịch học mong muốn</label>
                    <input class="form-control" id="preferredSchedule" name="preferredSchedule" maxlength="255" required>
                </div>
                <div class="mb-3">
                    <label for="message" class="form-label">Lời nhắn cho gia sư</label>
                    <textarea class="form-control" id="message" name="message" rows="3" maxlength="1000"></textarea>
                </div>
                <button class="btn btn-primary">Gửi yêu cầu</button>
            </form>
        </div>
        <div class="col-lg-5" sec:authorize="isAnonymous()">
            <a class="btn btn-primary" th:href="@{/login}">Đăng nhập để gửi yêu cầu học</a>
        </div>
    </div>
</main>
</body>
</html>
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/controller/AdminPagesTest.java

````java
package com.example.tutormatch.controller;

import java.math.BigDecimal;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AdminPagesTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileRepository tutors;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    @Test
    @WithMockUser(username = "admin@example.test", roles = "ADMIN")
    void rendersAdminPagesAndProtectsSubjectUsedByBooking() throws Exception {
        saveUser("Quản trị", "admin@example.test", Role.ADMIN);
        User student = saveUser("Mai Anh", "student@example.test", Role.STUDENT);
        TutorProfile tutor = new TutorProfile();
        tutor.setUser(saveUser("Minh Đức", "tutor@example.test", Role.TUTOR));
        tutor.setCvFilePath("cv.pdf");
        tutor.setHourlyRate(BigDecimal.valueOf(200000));
        tutors.save(tutor);
        Subject subject = new Subject();
        subject.setName("Địa lý");
        subjects.save(subject);
        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(subject);
        booking.setLevel(Level.PRIMARY);
        booking.setPreferredSchedule("Chiều thứ Ba");
        bookings.save(booking);

        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chờ phản hồi")));
        mvc.perform(get("/admin/tutors"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/tutors/" + tutor.getId() + "/cv")));
        mvc.perform(get("/admin/tutors/{id}", tutor.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("200.000 đ/giờ")));
        mvc.perform(get("/admin/users").param("q", "@example.test").param("role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mai Anh")));
        mvc.perform(get("/admin/subjects"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Địa lý")));
        mvc.perform(get("/admin/bookings").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chiều thứ Ba")));
        mvc.perform(post("/admin/subjects/{id}/delete", subject.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Môn học đang được sử dụng."));
        assertThat(subjects.existsById(subject.getId())).isTrue();
    }

    private User saveUser(String fullName, String email, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        user.setPasswordHash("unused");
        return users.save(user);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/repository/MatchRepositoryTest.java

````java
package com.example.tutormatch.repository;
import com.example.tutormatch.entity.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MatchRepositoryTest {
    @Autowired MatchRepository matches;
    @Autowired TestEntityManager db;

    @Test void searchRequiresVisibleProfileAndMatchingPairAndOrdersCompatibleRates() {
        Subject math = new Subject();
        math.setName("Math");
        db.persist(math);
        TutorProfile cheap = tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.BOTH, 90000);
        TutorProfile dear = tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.IN_PERSON, 120000);
        tutor(math, ApprovalStatus.PENDING, true, TeachingMode.BOTH, 80000);
        tutor(math, ApprovalStatus.APPROVED, false, TeachingMode.BOTH, 70000);
        tutor(math, ApprovalStatus.APPROVED, true, TeachingMode.ONLINE, 95000);
        assertThat(matches.search(math.getId(), Level.PRIMARY, null, null, TeachingMode.IN_PERSON, "hà nội"))
            .containsExactly(cheap, dear);
        assertThat(matches.search(math.getId(), Level.PRIMARY, new BigDecimal("100000"), null, null, null))
            .containsExactly(dear);
        assertThat(matches.search(math.getId(), Level.SECONDARY, null, null, null, null)).isEmpty();
    }

    private TutorProfile tutor(Subject subject, ApprovalStatus status, boolean enabled, TeachingMode mode, int rate) {
        User user = new User();
        user.setRole(Role.TUTOR);
        user.setEmail(rate + "@example.vn");
        user.setFullName("Nguyễn An");
        user.setPasswordHash("test");
        user.setEnabled(enabled);
        db.persist(user);
        TutorProfile tutor = new TutorProfile();
        tutor.setUser(user);
        tutor.setCity("Hà Nội");
        tutor.setApprovalStatus(status);
        tutor.setTeachingMode(mode);
        tutor.setHourlyRate(BigDecimal.valueOf(rate));
        db.persist(tutor);
        TutorSubject pair = new TutorSubject();
        pair.setTutorProfile(tutor);
        pair.setSubject(subject);
        pair.setLevel(Level.PRIMARY);
        db.persistAndFlush(pair);
        return tutor;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/service/AdminServiceTest.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.AdminUserQueries;
import com.example.tutormatch.repository.AdminTutorQueries;
import com.example.tutormatch.repository.AdminSubjectQueries;
import com.example.tutormatch.exception.AdminRuleException;
import com.example.tutormatch.repository.AdminBookingQueries;

import java.util.Optional;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.repository.TutorSubjectQueries;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {
    @Mock UserRepository users;
    @Mock SubjectRepository subjects;
    @Mock AdminUserQueries userQueries;
    @Mock AdminTutorQueries tutorQueries;
    @Mock AdminSubjectQueries subjectQueries;
    @Mock AdminBookingQueries bookingQueries;
    @Mock TutorSubjectQueries tutorSubjects;
    @InjectMocks AdminService service;

    @Test
    void approvesPendingProfileAndRecordsReviewTime() {
        TutorProfile profile = new TutorProfile();
        profile.setRejectionReason("Lý do cũ");
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        service.approve(1L);

        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(profile.getRejectionReason()).isNull();
        assertThat(profile.getReviewedAt()).isNotNull();
    }

    @Test
    void rejectsWithTrimmedReason() {
        TutorProfile profile = new TutorProfile();
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        service.reject(1L, "  Thiếu thông tin học vấn.  ");

        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.REJECTED);
        assertThat(profile.getRejectionReason()).isEqualTo("Thiếu thông tin học vấn.");
        assertThat(profile.getReviewedAt()).isNotNull();
    }

    @Test
    void rejectsBlankReasonBeforeReviewing() {
        assertThatThrownBy(() -> service.reject(1L, "   "))
                .isInstanceOf(AdminRuleException.class);
        verifyNoInteractions(tutorQueries);
    }

    @Test
    void preventsReviewingAnAlreadyReviewedProfile() {
        TutorProfile profile = new TutorProfile();
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        when(tutorQueries.findForReview(1L)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> service.reject(1L, "Thiếu thông tin."))
                .isInstanceOf(AdminRuleException.class);
        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);
    }

    @Test
    void preventsAdminFromDisablingTheirOwnAccount() {
        User admin = new User();
        admin.setEmail("admin@example.com");
        when(users.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.setEnabled(1L, false, "ADMIN@example.com"))
                .isInstanceOf(AdminRuleException.class);
        assertThat(admin.isEnabled()).isTrue();
    }

    @Test
    void changesAnotherAccountsEnabledState() {
        User account = new User();
        account.setEmail("student@example.com");
        when(users.findById(2L)).thenReturn(Optional.of(account));

        service.setEnabled(2L, false, "admin@example.com");
        assertThat(account.isEnabled()).isFalse();

        service.setEnabled(2L, true, "admin@example.com");
        assertThat(account.isEnabled()).isTrue();
    }

    @Test
    void preventsDeletingUsedSubject() {
        when(subjects.findById(1L)).thenReturn(Optional.of(new Subject()));
        when(subjectQueries.isUsed(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteSubject(1L))
                .isInstanceOf(AdminRuleException.class);
        verify(subjects).findById(1L);
        verifyNoMoreInteractions(subjects);
    }

    @Test
    void deletesUnusedSubject() {
        Subject subject = new Subject();
        when(subjects.findById(1L)).thenReturn(Optional.of(subject));

        service.deleteSubject(1L);

        verify(subjects).delete(subject);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/service/BookingServiceTest.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.BookingQueries;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    @Mock private BookingRequestRepository bookings;
    @Mock private BookingQueries bookingQueries;
    @Mock private TutorAccountQueries accounts;
    @Mock private UserRepository users;
    @Mock private TutorProfileQueries profiles;
    @Mock private TutorSubjectQueries subjects;
    @InjectMocks private BookingService service;

    private final User student = user(1L, "student@example.com", Role.STUDENT);
    private final User tutor = user(2L, "tutor@example.com", Role.TUTOR);
    private final TutorProfile profile = new TutorProfile();
    private final Subject subject = new Subject();
    private final TutorSubject offering = new TutorSubject();

    @BeforeEach
    void fixtures() {
        profile.setId(5L);
        profile.setUser(tutor);
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        subject.setId(9L);
        offering.setSubject(subject);
        offering.setLevel(Level.HIGH_SCHOOL);
    }

    @Test
    void createsPendingBookingForAnOfferedSubjectAndLevel() {
        givenPublicOffering();

        create();

        ArgumentCaptor<BookingRequest> booking = ArgumentCaptor.forClass(BookingRequest.class);
        verify(bookings).save(booking.capture());
        assertThat(booking.getValue().getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getValue().getStudent()).isSameAs(student);
        assertThat(booking.getValue().getTutor()).isSameAs(profile);
        assertThat(booking.getValue().getSubject()).isSameAs(subject);
        assertThat(booking.getValue().getLevel()).isEqualTo(Level.HIGH_SCHOOL);
        assertThat(booking.getValue().getPreferredSchedule()).isEqualTo("Monday at 18:00");
    }

    @Test
    void rejectsSecondPendingBookingForTheSameTutor() {
        givenPublicOffering();
        when(bookingQueries.existsByStudentIdAndTutorIdAndStatus(student.getId(), profile.getId(), BookingStatus.PENDING))
                .thenReturn(true);

        assertThatThrownBy(this::create).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(bookings);
    }

    @Test
    void rejectsRequestsForUnapprovedTutor() {
        profile.setApprovalStatus(ApprovalStatus.PENDING);
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findWithUserById(profile.getId())).thenReturn(Optional.of(profile));

        assertThatThrownBy(this::create).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verifyNoInteractions(bookings, subjects);
    }

    @Test
    void rejectsSubjectAndLevelNotOfferedByTutor() {
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findWithUserById(profile.getId())).thenReturn(Optional.of(profile));

        assertThatThrownBy(this::create).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(bookings);
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"ACCEPTED", "DECLINED", "CANCELLED"})
    void ownerCanMovePendingBookingToFinalState(BookingStatus status) {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        if (status == BookingStatus.CANCELLED) {
            when(users.findByEmail(student.getEmail())).thenReturn(Optional.of(student));
            service.cancel(student.getEmail(), booking.getId());
        } else {
            when(users.findByEmail(tutor.getEmail())).thenReturn(Optional.of(tutor));
            service.respond(tutor.getEmail(), booking.getId(), status == BookingStatus.ACCEPTED);
        }

        assertThat(booking.getStatus()).isEqualTo(status);
        verify(bookings).save(booking);
    }

    @Test
    void rejectsTutorRespondingToAnotherTutorsRequest() {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        User otherTutor = user(20L, "other@example.com", Role.TUTOR);
        when(users.findByEmail(otherTutor.getEmail())).thenReturn(Optional.of(otherTutor));

        assertThatThrownBy(() -> service.respond(otherTutor.getEmail(), booking.getId(), true))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(bookings);
    }

    @Test
    void rejectsStudentCancellingAnotherStudentsRequest() {
        BookingRequest booking = givenBooking(BookingStatus.PENDING);
        User otherStudent = user(20L, "other@example.com", Role.STUDENT);
        when(users.findByEmail(otherStudent.getEmail())).thenReturn(Optional.of(otherStudent));

        assertThatThrownBy(() -> service.cancel(otherStudent.getEmail(), booking.getId()))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(bookings);
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"ACCEPTED", "DECLINED", "CANCELLED"})
    void preventsReopeningTerminalBooking(BookingStatus status) {
        BookingRequest booking = givenBooking(status);
        when(users.findByEmail(tutor.getEmail())).thenReturn(Optional.of(tutor));

        assertThatThrownBy(() -> service.respond(tutor.getEmail(), booking.getId(), true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(booking.getStatus()).isEqualTo(status);
        verifyNoInteractions(bookings);
    }

    private void givenPublicOffering() {
        when(accounts.lockByEmail(student.getEmail())).thenReturn(Optional.of(student));
        when(profiles.findWithUserById(profile.getId())).thenReturn(Optional.of(profile));
        when(subjects.findByTutorProfileIdAndSubjectIdAndLevel(profile.getId(), subject.getId(), Level.HIGH_SCHOOL))
                .thenReturn(Optional.of(offering));
    }

    private void create() {
        service.create(student.getEmail(), profile.getId(), subject.getId(), Level.HIGH_SCHOOL, " Monday at 18:00 ", "");
    }

    private BookingRequest givenBooking(BookingStatus status) {
        BookingRequest booking = new BookingRequest();
        booking.setId(13L);
        booking.setStudent(student);
        booking.setTutor(profile);
        booking.setStatus(status);
        when(bookingQueries.lockById(booking.getId())).thenReturn(Optional.of(booking));
        return booking;
    }

    private static User user(Long id, String email, Role role) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/service/MatchingServiceTest.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.dto.SearchForm;
import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class MatchingServiceTest {
    @Test void onlyInPersonSearchUsesCity() {
        MatchRepository repo = mock(MatchRepository.class);
        MatchingService service = new MatchingService(repo);
        SearchForm form = new SearchForm();
        form.setSubjectId(3L);
        form.setLevel(Level.UNIVERSITY);
        form.setCity("  Hà Nội ");
        form.setMode(TeachingMode.ONLINE);
        service.search(form);
        verify(repo).search(3L, Level.UNIVERSITY, null, null, TeachingMode.ONLINE, null);
        form.setMode(TeachingMode.IN_PERSON);
        service.search(form);
        verify(repo).search(3L, Level.UNIVERSITY, null, null, TeachingMode.IN_PERSON, "Hà Nội");
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/java/com/example/tutormatch/service/TutorPagesSmokeTest.java

````java
package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorProfileQueries;

import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TutorPagesSmokeTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired SubjectRepository catalog;
    @Autowired BookingRequestRepository bookings;
    @Autowired TutorProfileQueries profiles;

    @Test
    void submitsTwoOfferingsAndExchangesEmailOnlyAfterAcceptance() throws Exception {
        User tutor = userAccount("tutor-smoke@example.test", Role.TUTOR);
        User student = userAccount("student-smoke@example.test", Role.STUDENT);
        Subject subject = new Subject();
        subject.setName("Smoke Subject");
        catalog.save(subject);

        var asTutor = user(tutor.getEmail()).roles("TUTOR");
        var asStudent = user(student.getEmail()).roles("STUDENT");

        mvc.perform(get("/tutor/profile").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("offerings[0].subjectId")));
        mvc.perform(multipart("/tutor/profile").with(asTutor).with(csrf())
                        .param("bio", "Tutor bio")
                        .param("hourlyRate", "200000")
                        .param("teachingMode", "ONLINE")
                        .param("offerings[0].subjectId", subject.getId().toString())
                        .param("offerings[0].level", "PRIMARY")
                        .param("offerings[1].subjectId", subject.getId().toString())
                        .param("offerings[1].level", "HIGH_SCHOOL"))
                .andExpect(redirectedUrl("/tutor/dashboard"));

        TutorProfile profile = profiles.findByUserId(tutor.getId()).orElseThrow();
        mvc.perform(get("/tutors/{id}", profile.getId()).with(asStudent)).andExpect(status().isNotFound());
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        mvc.perform(get("/tutors/{id}", profile.getId()).with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(subject.getId() + ":HIGH_SCHOOL")));
        mvc.perform(post("/student/requests").with(asStudent).with(csrf())
                        .param("tutorId", profile.getId().toString())
                        .param("offering", subject.getId() + ":HIGH_SCHOOL")
                        .param("preferredSchedule", "Monday"))
                .andExpect(redirectedUrl("/student/requests"));

        mvc.perform(get("/student/requests").with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(tutor.getEmail()))));
        mvc.perform(get("/tutor/dashboard").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(student.getEmail()))));

        Long bookingId = bookings.findAll().get(0).getId();
        mvc.perform(post("/tutor/requests/{id}/accept", bookingId).with(asTutor).with(csrf()))
                .andExpect(redirectedUrl("/tutor/dashboard"));
        mvc.perform(get("/student/requests").with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(tutor.getEmail())));
        mvc.perform(get("/tutor/dashboard").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(student.getEmail())));
    }

    private User userAccount(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(role.name());
        user.setRole(role);
        user.setPasswordHash("unused");
        return users.save(user);
    }
}
````

## C:/Users/trann/.t3/scratch/2026-11-22-orchestrate-6-2-sol-subagents-8ba854a7/src/test/resources/application.properties

````properties
spring.datasource.url=jdbc:h2:mem:tutormatch;MODE=MySQL;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=create-drop
app.seed.enabled=false
````

