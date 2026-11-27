# IPNETVIBES — raccourcis usuels
# Usage : make <cible>  (depuis la racine du dépôt)

BACKEND := ipnetvibes-backend
WEB := ipnetvibes-web

.PHONY: aide backend-test backend-run web-install web-build web-test web-e2e web-audit \
        compose-up compose-down clean aide

aide: ## Liste les cibles disponibles
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-16s\033[0m %s\n", $$1, $$2}'

backend-test: ## Backend : compile + tests + contrôle couverture (mvn verify)
	cd $(BACKEND) && mvn -B verify

backend-run: ## Backend : démarre l'API en développement (PostgreSQL attendu sur localhost)
	cd $(BACKEND) && mvn spring-boot:run

web-install: ## Web : installe les dépendances npm
	cd $(WEB) && npm ci

web-build: ## Web : build de production
	cd $(WEB) && npx ng build --configuration=production

web-test: ## Web : tests unitaires Karma
	cd $(WEB) && npm test -- --watch=false

web-e2e: ## Web : parcours end-to-end Cypress (ng serve requis au préalable)
	cd $(WEB) && npm run e2e

web-audit: ## Web : audit accessibilité axe + Lighthouse (ng serve requis au préalable)
	cd $(WEB) && npm run audit

compose-up: ## Démarre API + PostgreSQL + Redis + MinIO + web (http://localhost:8088)
	cd $(BACKEND) && docker compose up -d --build

compose-down: ## Arrête la pile Compose (les volumes sont conservés)
	cd $(BACKEND) && docker compose down

clean: ## Nettoie les artefacts de build
	cd $(BACKEND) && mvn -q clean || true
	rm -rf $(WEB)/dist $(WEB)/.angular
