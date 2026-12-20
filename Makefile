.PHONY: install format format-check

install:
	cd web && npm ci
	cd mobile && npm ci

format:
	cd backend && ./gradlew spotlessApply --no-daemon -q
	cd web && npm run format
	cd mobile && npm run format

format-check:
	cd backend && ./gradlew spotlessCheck --no-daemon -q
	cd web && npm run format:check
	cd mobile && npm run format:check
