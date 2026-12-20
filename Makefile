.PHONY: install format format-check lint typecheck test build check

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

lint:
	cd backend && ./gradlew checkstyleMain checkstyleTest --no-daemon -q
	cd web && npm run lint
	cd mobile && npm run lint

typecheck:
	cd web && npm run typecheck
	cd mobile && npm run typecheck

test:
	cd backend && ./gradlew test --no-daemon -q
	cd web && npm test
	cd mobile && npm test

build:
	cd backend && ./gradlew build -x test --no-daemon -q
	cd web && npm run build
	cd mobile && npm run build

check: format-check lint typecheck test build
