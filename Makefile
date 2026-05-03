.PHONY: server stop-server android web ios test clean docs

server:
	./gradlew :server:run

stop-server:
	@lsof -ti tcp:8080 | xargs kill -9 2>/dev/null && echo "サーバーを停止しました" || echo "起動中のサーバーが見つかりません"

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
