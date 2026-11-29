@echo off
setlocal

set "DIR=%~dp0"

@REM Remove trailing backslash for the -D property
set "MAVEN_PROJECTBASEDIR=%DIR:~0,-1%"
set "WRAPPER_JAR=%DIR%.mvn\wrapper\maven-wrapper.jar"

if not exist "%WRAPPER_JAR%" (
  echo ERROR: Maven Wrapper JAR not found at %WRAPPER_JAR%
  exit /b 1
)

@REM Find java executable
if defined JAVA_HOME (
  set "JAVACMD=%JAVA_HOME%\bin\java.exe"
) else (
  set "JAVACMD=java.exe"
)

"%JAVACMD%" --enable-native-access=ALL-UNNAMED "--class-path=%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*

endlocal
