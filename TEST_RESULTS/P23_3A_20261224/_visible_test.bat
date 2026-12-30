@echo off
echo [TNTD] visible window test
echo %DATE% %TIME% > "%~dp0_visible_test_out.txt"
timeout /t 20 /nobreak > nul
echo done >> "%~dp0_visible_test_out.txt"
