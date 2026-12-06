.PHONY: all compile run test clean
.DEFAULT_GOAL := run

MVN ?= mvn
POM := tp3/pom.xml

all: run

compile:
	$(MVN) -f $(POM) compile

run:
	$(MVN) -f $(POM) javafx:run

test:
	$(MVN) -f $(POM) test-compile exec:java -Dexec.mainClass=Tests -Dexec.classpathScope=test

clean:
	$(MVN) -f $(POM) clean
	rm -rf tp3/bin
