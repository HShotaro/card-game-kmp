.PHONY: server stop-server android web web-build ios-framework open test clean docs docker-up docker-down docker-logs

server:
	./gradlew :server:run

stop-server:
	@lsof -ti tcp:8080 | xargs kill -9 2>/dev/null && echo "サーバーを停止しました" || echo "起動中のサーバーが見つかりません"

android:
	./gradlew :composeApp:assembleDebug

web:
	./gradlew :webApp:jsBrowserDevelopmentRun

web-build:
	./gradlew :webApp:jsBrowserDistribution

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

docker-up:
	docker compose up --build -d

docker-down:
	docker compose down

docker-logs:
	docker compose logs -f server
