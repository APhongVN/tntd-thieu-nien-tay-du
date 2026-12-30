@echo on
cd /d "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\PROJECTS\ThieuNienTayDu"
cd >> "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P18_diag.log"
dir /b gradlew.bat >> "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P18_diag.log" 2>&1
if exist gradlew.bat (echo FOUND >> "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P18_diag.log") else (echo MISSING >> "C:\Users\ASUS\AppData\Roaming\PrismLauncher\instances\1.21.11(1)\minecraft\TNTD_WORKSPACE\TEST_RESULTS\P18_diag.log")
