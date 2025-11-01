@echo off
echo Starting Online Polling App Backend...
echo.
echo Make sure MySQL is running and database 'polling_db' exists
echo.
mvn spring-boot:run
pause
