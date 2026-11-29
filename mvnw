#!/bin/sh
# Maven Wrapper script
# Forwards arguments to Maven Wrapper JAR

# Resolve script directory
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_DIR="${SCRIPT_DIR}/.mvn/wrapper"

# Choose java executable
if [ -z "$JAVA_HOME" ]; then
  JAVA_CMD=java
else
  JAVA_CMD="$JAVA_HOME/bin/java"
fi

exec "$JAVA_CMD" -Dmaven.home="$WRAPPER_DIR" -classpath "${WRAPPER_DIR}/maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain "$@"