-- OnTime 로컬 개발용 DB와 계정 생성 (각자 PC에서 한 번만 실행)
-- 실행 (프로젝트 루트, PowerShell): mysql -u root -p -e "source scripts/create-local-db.sql"
--   root 비밀번호는 직접 입력한다.
-- 아래 계정 비밀번호는 로컬 개발 전용 값이다. 바꿨다면 .env의 DB_PASSWORD도 같이 바꾼다.

CREATE DATABASE IF NOT EXISTS ontime
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'ontime'@'localhost' IDENTIFIED BY 'ontime';
GRANT ALL PRIVILEGES ON ontime.* TO 'ontime'@'localhost';
FLUSH PRIVILEGES;
