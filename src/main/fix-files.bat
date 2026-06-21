@echo off
echo Fixing file names...

REM Delete incorrect files if they exist
if exist "src\main\java\com\project\jobscheduler\JobSchedulerApplication.java" del "src\main\java\com\project\jobscheduler\JobSchedulerApplication.java"
if exist "src\main\java\com\project\jobscheduler\service\BasepaperGA.java" del "src\main\java\com\project\jobscheduler\service\BasepaperGA.java"

echo Creating correct files...

REM Create JobschedulerApplication.java
echo package com.project.jobscheduler;> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo.>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo import org.springframework.boot.SpringApplication;>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo import org.springframework.boot.autoconfigure.SpringBootApplication;>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo.>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo @SpringBootApplication>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo public class JobschedulerApplication {>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo     public static void main(String[] args) {>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo         SpringApplication.run(JobschedulerApplication.class, args);>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo         System.out.println("\n🚀 Job Scheduler Application Started!");>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo         System.out.println("📊 Open: http://localhost:8080");>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo     }>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"
echo }>> "src\main\java\com\project\jobscheduler\JobschedulerApplication.java"

echo Files fixed! Now run: mvn clean install -U
pause