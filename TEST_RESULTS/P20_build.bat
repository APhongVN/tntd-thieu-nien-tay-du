@echo off
set "TNTD_PROJ=C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu"
cd /d "%TNTD_PROJ%"
call .\gradlew.bat build --console=plain > "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P20_build1.log" 2>&1
echo EXITCODE=%ERRORLEVEL% >> "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P20_build1.log"
