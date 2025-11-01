@echo off
echo Starting Online Polling App Frontend...
echo.
cd frontend
echo Serving frontend on http://localhost:8000
echo.
python -m http.server 8000
pause
