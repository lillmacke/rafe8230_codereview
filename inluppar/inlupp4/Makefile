JUNIT = junit-platform-console-standalone-1.8.1.jar
RUNJUNIT = java -jar $(JUNIT) -cp classes --disable-banner
PKG = org.ioopm.calculator.tests
SRC = $(shell find src -name "*.java" -not -path "*/tests/*")
ALLSRC = $(shell find src -name "*.java")
SYSDIR = src/org/ioopm/calculator/tests/systemTests

all: classes/.main.stamp
classes/.main.stamp: $(SRC)
	mkdir -p classes
	javac -d classes -cp classes -sourcepath src $?
	touch $@

compile_tests: classes/.tests.stamp

classes/.tests.stamp: $(ALLSRC)
	mkdir -p classes
	javac -d classes -cp classes:$(JUNIT) -sourcepath src $?
	touch $@
	
run: all
	java -cp classes org.ioopm.calculator.Calculator

TestGetName: compile_tests
	$(RUNJUNIT) -c $(PKG).GetNameTests
TestGetValue: compile_tests
	$(RUNJUNIT) -c $(PKG).GetValueTests
TestIsCommand: compile_tests
	$(RUNJUNIT) -c $(PKG).IsCommandTests
TestIsConstant: compile_tests
	$(RUNJUNIT) -c $(PKG).IsConstantTests
TestPriority: compile_tests
	$(RUNJUNIT) -c $(PKG).PriorityTests
TestConditionalEval: compile_tests
	$(RUNJUNIT) -c $(PKG).ConditionalEvalTests
TestConditionalParser: compile_tests
	$(RUNJUNIT) -c $(PKG).ConditionalParserTests

TestFunctionEqulas: compile_tests
	$(RUNJUNIT) -c $(PKG).FunctionEqualsTests
TestFunctionParser: compile_tests
	$(RUNJUNIT) -c $(PKG).FunctionParserTests


TestJUnit: compile_tests
	$(RUNJUNIT) --select-package $(PKG)

TestSystem: all
	@fail=0; \
	for f in $(SYSDIR)/*.txt; do \
	  java -cp classes org.ioopm.calculator.Calculator < $$f > /tmp/out.txt 2>&1; \
	  if diff /tmp/out.txt $${f%.txt}.expected > /dev/null; then \
	    echo "PASS $$f"; \
	  else \
	    echo "FAIL $$f"; diff /tmp/out.txt $${f%.txt}.expected; fail=1; \
	  fi; \
	done; \
	exit $$fail

TestAll: TestJUnit TestSystem

clean:
	rm -rf classes

.PHONY: all run compile_tests TestGetName TestGetValue TestIsCommand TestIsConstant TestPriority TestConditionalEval TestConditionalParser TestJUnit TestSystem TestAll clean

































































