@echo off
cd /d "%~dp0"

set "SPRING_DATASOURCE_USERNAME=root"
set "SPRING_DATASOURCE_PASSWORD="password"

call mvnw.cmd spring-boot:run

pause