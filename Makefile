.DEFAULT_GOAL := help
SIMULATOR ?= iPhone 17 Pro
# Resolvido por UDID, no iOS mais novo que tenha o aparelho: só com o nome, o
# xcodebuild procura apenas no iOS mais recente instalado e falha se ele não estiver lá.
# As chaves são necessárias: o parêntese solto do grep quebraria um $(shell).
SIM_UDID ?= ${or ${shell xcrun simctl list devices available | grep -F ' $(SIMULATOR) (' \
	| tail -1 | grep -oE '[0-9A-Fa-f-]{36}'},${error simulador '$(SIMULATOR)' não encontrado; escolha outro com SIMULATOR='<nome>'}}
SIM_DEST ?= id=$(SIM_UDID)
# O Xcode 27 trocou o Simulator.app pelo DeviceHub.app.
OPEN_SIMULATOR := open -a Simulator 2>/dev/null || open -a DeviceHub
BUNDLE_ID := com.kmpfoundation.iosApp
DERIVED_DATA := build/ios-derived-data

.PHONY: bootstrap gen open-ios check docs-check modules-check comments-check test lint format coverage android android-run android-release ios ios-run ios-release clean help

bootstrap: ## Install tools, wire git hooks, generate the Xcode project
	brew bundle
	lefthook install
	$(MAKE) gen

gen: ## Regenerate the Xcode project (iosApp)
	cd iosApp && xcodegen generate

open-ios: gen ## Generate and open the Xcode project
	open iosApp/iosApp.xcodeproj

check: docs-check modules-check comments-check ## Todos os gates: docs, módulos, comentários, testes, cobertura e lint
	./gradlew check
	swiftlint lint --strict --quiet

docs-check: ## Confere nomes, índices, gatilhos de dívida e links de docs/
	@python3 scripts/check_docs.py

modules-check: ## Confere quem depende de quem entre módulos e camadas
	@python3 scripts/check_modules.py

comments-check: ## Confere o limite de linhas por bloco de comentário
	@python3 scripts/check_comments.py

test: ## Run the multiplatform tests only
	./gradlew allTests

lint: ## Static analysis: detekt (inclui build-logic) + swiftlint
	./gradlew detekt detektBuildLogic
	swiftlint lint --strict --quiet

format: ## Auto-fix what detekt/ktlint and swiftlint can fix on their own
	./gradlew detekt --auto-correct
	swiftlint --fix --quiet

coverage: ## Confere os 80% por módulo e lista os relatórios HTML
	./gradlew koverVerify koverHtmlReport
	@find core feature shared -path '*/reports/kover/html/index.html' | sort

android: ## Build the Android debug APK
	./gradlew :androidApp:assembleDebug

android-run: ## Install and launch on the connected Android device/emulator
	./gradlew :androidApp:installDebug
	adb shell monkey -p com.kmpfoundation -c android.intent.category.LAUNCHER 1

ios: gen ## Build the iOS app for the simulator
	cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
		-configuration Debug -destination '$(SIM_DEST)' \
		-derivedDataPath ../$(DERIVED_DATA) -quiet build

ios-run: ios ## Build, install and launch the app on the simulator
	@# Pelo UDID, e não `booted`, que instala no simulador errado quando há
	@# mais de um ligado — e o app roda desatualizado, sem aviso.
	@set -e; \
	udid=$(SIM_UDID); \
	xcrun simctl boot $$udid 2>/dev/null || true; \
	$(OPEN_SIMULATOR); \
	xcrun simctl install $$udid \
		$(DERIVED_DATA)/Build/Products/Debug-iphonesimulator/iosApp.app; \
	xcrun simctl launch $$udid $(BUNDLE_ID)

android-release: ## Install and launch the RELEASE build (perf só faz sentido em Release)
	./gradlew :androidApp:installRelease
	adb shell monkey -p com.kmpfoundation -c android.intent.category.LAUNCHER 1

ios-release: gen ## Build+launch the iOS RELEASE build on the simulator
	@# A primeira build Release do Kotlin/Native demora vários minutos (linkRelease).
	cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
		-configuration Release -destination '$(SIM_DEST)' \
		-derivedDataPath ../$(DERIVED_DATA) -quiet build
	@set -e; \
	udid=$(SIM_UDID); \
	xcrun simctl boot $$udid 2>/dev/null || true; \
	$(OPEN_SIMULATOR); \
	xcrun simctl install $$udid \
		$(DERIVED_DATA)/Build/Products/Release-iphonesimulator/iosApp.app; \
	xcrun simctl launch $$udid $(BUNDLE_ID)

clean: ## Remove build artifacts and the generated Xcode project
	./gradlew clean
	rm -rf $(DERIVED_DATA) iosApp/iosApp.xcodeproj

help: ## Show this help
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) \
		| awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-12s\033[0m %s\n", $$1, $$2}'
