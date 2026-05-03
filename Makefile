.PHONY: server android web ios test clean docs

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

docs:
	./gradlew dokkaHtmlMultiModule
	@echo "ドキュメントを生成しました: build/dokka/htmlMultiModule/index.html"
