.PHONY: all compile run test clean
.DEFAULT_GOAL := run

JAVAC ?= javac
JAVA ?= java
BUILD_DIR := tp3/bin
SOURCES := $(wildcard tp3/src/*.java)
TEST_SOURCES := $(wildcard tp3/test/*.java)

all: run

compile:
	mkdir -p $(BUILD_DIR)
	$(JAVAC) --release 17 -encoding UTF-8 -d $(BUILD_DIR) $(SOURCES)

run: compile
	cd tp3 && $(JAVA) -cp bin App

test:
	mkdir -p $(BUILD_DIR)
	$(JAVAC) --release 17 -encoding UTF-8 -d $(BUILD_DIR) $(SOURCES) $(TEST_SOURCES)
	cd tp3 && $(JAVA) -cp bin Tests

clean:
	rm -rf $(BUILD_DIR)
