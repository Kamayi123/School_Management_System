# Cleanup Instructions

After setting up the project, you need to manually delete the following old Kotlin files:

## Files to Delete:

1. `app/src/main/java/com/example/schoolmanagementsystem/MainActivity.kt`
2. `app/src/main/java/com/example/schoolmanagementsystem/ui/` (entire folder)
3. `app/src/test/java/com/example/schoolmanagementsystem/ExampleUnitTest.kt`
4. `app/src/androidTest/java/com/example/schoolmanagementsystem/ExampleInstrumentedTest.kt`

## In Android Studio:

1. Right-click on each file/folder listed above
2. Select "Delete"
3. Confirm deletion

## Command Line (Windows):

```cmd
cd app\src\main\java\com\example\schoolmanagementsystem
del MainActivity.kt
rmdir /S /Q ui
cd ..\..\..\..\..\..\test\java\com\example\schoolmanagementsystem
del ExampleUnitTest.kt
cd ..\..\..\..\androidTest\java\com\example\schoolmanagementsystem
del ExampleInstrumentedTest.kt
```

## After Cleanup:

1. Sync Gradle files (File > Sync Project with Gradle Files)
2. Build the project (Build > Make Project)
3. Add your Firebase `google-services.json` file to the `app/` folder
4. Run the app!

