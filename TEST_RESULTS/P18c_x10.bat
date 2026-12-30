@echo off
set "TNTD_PROJ=C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu"
set "TNTD_DIR=C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS"
cd /d "%TNTD_PROJ%"
for /l %%i in (1,1,10) do (
  call .\gradlew.bat build --console=plain > "%TNTD_DIR%\P18c_x10_%%i.log" 2>&1
  echo EXITCODE=%%ERRORLEVEL%% >> "%TNTD_DIR%\P18c_x10_%%i.log"
)
echo ALLDONE >> "%TNTD_DIR%\P18c_x10.done"
