@rem Launches the Gradle version pinned in gradle-wrapper.properties.
@rem The wrapper JAR downloads the official Gradle distribution when needed.
@echo off
set APP_HOME=%~dp0
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar

if not exist "%CLASSPATH%" (
    echo Gradle wrapper JAR is missing: %CLASSPATH%
    exit /b 1
)

java %JAVA_OPTS% %GRADLE_OPTS% -Dorg.gradle.appname=gradlew -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
