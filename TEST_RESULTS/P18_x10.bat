@echo off
set "TNTD_PROJ=C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu"
set "TNTD_LOG=C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P18b_build5.log"
cd /d "%TNTD_PROJ%"
call .\gradlew.bat build --console=plain > "%TNTD_LOG%" 2>&1
echo EXITCODE=%ERRORLEVEL% >> "%TNTD_LOG%"
