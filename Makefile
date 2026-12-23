JAVAC := javac
JAVA := java
JAVADOC := javadoc
ENCODING := UTF-8

JAVAFX_LIB ?= $(HOME)/javafx-sdk-21/lib
JAVAFX_MODULES := javafx.controls,javafx.fxml

CONSOLE_SOURCES := $(shell find src/console src/io src/model src/service -name '*.java')
FRONTEND_SOURCES := $(shell find src/controller src/io src/model src/service src/view -name '*.java')
CONSOLE_BUILD_DIR := bin/console
TEST_BUILD_DIR := bin/tests
FRONTEND_BUILD_DIR := bin/frontend
DOCS_DIR := docs
ARGS ?=

.PHONY: all compile run console compile-console run-console test frontend compile-frontend run-frontend javadoc clean clean-submission

all: compile-console

# Short aliases keep the original console commands working.
compile: compile-console

run: run-console

console: run-console

compile-console:
	mkdir -p $(CONSOLE_BUILD_DIR)
	$(JAVAC) -encoding $(ENCODING) -d $(CONSOLE_BUILD_DIR) $(CONSOLE_SOURCES)

run-console: compile-console
	$(JAVA) -cp $(CONSOLE_BUILD_DIR) console.Main $(ARGS)

test: compile-console
	mkdir -p $(TEST_BUILD_DIR)
	$(JAVAC) -encoding $(ENCODING) -cp $(CONSOLE_BUILD_DIR) -d $(TEST_BUILD_DIR) $(shell find tests/back -name '*.java')
	$(JAVA) -cp $(CONSOLE_BUILD_DIR):$(TEST_BUILD_DIR) back.BackTests
	$(JAVA) -cp $(CONSOLE_BUILD_DIR):$(TEST_BUILD_DIR) back.ExtendedTests

frontend: run-frontend

compile-frontend:
	test -d "$(JAVAFX_LIB)" || (echo "JavaFX SDK introuvable : définissez JAVAFX_LIB vers son dossier lib." >&2; exit 1)
	mkdir -p $(FRONTEND_BUILD_DIR)
	$(JAVAC) -encoding $(ENCODING) --module-path "$(JAVAFX_LIB)" \
		--add-modules $(JAVAFX_MODULES) -d $(FRONTEND_BUILD_DIR) $(FRONTEND_SOURCES)
	cp -R src/ressources $(FRONTEND_BUILD_DIR)/

run-frontend: compile-frontend
	$(JAVA) --module-path "$(JAVAFX_LIB)" --add-modules $(JAVAFX_MODULES) \
		-cp $(FRONTEND_BUILD_DIR) controller.MainApp

javadoc:
	test -d "$(JAVAFX_LIB)" || (echo "JavaFX SDK introuvable : définissez JAVAFX_LIB vers son dossier lib." >&2; exit 1)
	$(JAVADOC) -d $(DOCS_DIR) -encoding $(ENCODING) -charset $(ENCODING) \
		-docencoding $(ENCODING) -private --module-path "$(JAVAFX_LIB)" \
		--add-modules $(JAVAFX_MODULES) -sourcepath src \
		-subpackages console:io:model:service:controller:view

clean:
	rm -rf bin docs

# Préparation du rendu Moodle (à faire dans un clone, jamais dans le dossier de travail original) :
# 1. Vérifier que les dernières modifications sont bien envoyées sur GitHub.
# 2. Depuis le dossier parent du projet : git clone <URL_DU_DEPOT> rendu-moodle
# 3. Entrer dans le clone : cd rendu-moodle
# 4. Nettoyer les fichiers non demandés : make clean-submission
# 5. Supprimer manuellement les métadonnées Git du clone : rm -rf .git
# Le clone protège le projet original et son historique. La suppression de .git
# retire l'historique uniquement de la copie destinée au rendu Moodle.
# Vérifier avant le dépôt que toutes les sources Java sont présentes et qu'il ne
# reste ni .git, ni bin/, ni docs/ ou autre documentation générée.
clean-submission: clean
	rm -rf .metadata .github groupe.txt .gitignore algo.txt
# 6. Dans le dossier parent du projet, créer l'archive en excluant les fichiers
#    qui ne doivent pas être rendus (adapter « paa_projet » si le dossier porte
#    un autre nom) :
#    zip -r KALININA_SHUBINA_projet_PAA_partie2.zip paa_projet \
#      -x 'paa_projet/.git' 'paa_projet/.git/*' \
#         'paa_projet/bin' 'paa_projet/bin/*' \
#         'paa_projet/docs' 'paa_projet/docs/*' \
#         'paa_projet/.metadata' 'paa_projet/.metadata/*' \
#         'paa_projet/.github' 'paa_projet/.github/*' \
#         'paa_projet/groupe.txt'
# 7. Vérifier le contenu de l'archive avant de la déposer :
#    unzip -l KALININA_SHUBINA_projet_PAA_partie2.zip
# 8. Supprimer cette partie de Makefile et clean-submission de .PHONY