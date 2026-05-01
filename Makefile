.PHONY: server android web ios test clean

server:
	./gradlew :server:run

android:
	./gradlew :composeApp:assembleDebug

web:
	./gradlew :composeApp:wasmJsBrowserDevelopmentRun

web-build:
	./gradlew :composeApp:wasmJsBrowserDistribution

ios-framework:
	./gradlew :shared:assembleSharedReleaseXCFramework

open:
	open iosApp/iosApp.xcodeproj

test:
	./gradlew test

clean:
	./gradlew clean
