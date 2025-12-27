@echo off
echo Cleaning up old Kotlin files...

cd /d "%~dp0"

echo Deleting MainActivity.kt...
del /F /Q "app\src\main\java\com\example\schoolmanagementsystem\MainActivity.kt" 2>nul

echo Deleting ui theme folder...
rmdir /S /Q "app\src\main\java\com\example\schoolmanagementsystem\ui" 2>nul

echo Deleting old Kotlin test files...
del /F /Q "app\src\test\java\com\example\schoolmanagementsystem\ExampleUnitTest.kt" 2>nul
del /F /Q "app\src\androidTest\java\com\example\schoolmanagementsystem\ExampleInstrumentedTest.kt" 2>nul

echo.
echo Cleanup complete!
echo.
echo NEXT STEPS:
echo 1. Open Android Studio
echo 2. Go to File ^> Sync Project with Gradle Files
echo 3. Build ^> Clean Project
echo 4. Build ^> Rebuild Project
echo.
echo IMPORTANT: You need a valid google-services.json from Firebase Console!
echo Download it from: https://console.firebase.google.com/
echo Place it in the 'app' folder.
echo.
pause

