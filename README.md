# Polynomial Expression Evaluator
## Project README and Source Run Guide

## 1. Overview

Polynomial Expression Evaluator is a Java console application. It accepts an expression, validates it, normalizes supported notation, converts infix notation to postfix notation, requests values for variables, evaluates the postfix expression with a stack, and displays a result or an error message.

**This ZIP is a source-code project.** It contains Java source files, documentation, and test/demo sources. It does **not** currently include a packaged `PolynomialEvaluator.jar`, Windows `.bat` launcher, Linux `.sh` launcher, Maven `pom.xml`, or Gradle build file. Build the application from source using a JDK.

## 2. Project Structure in This ZIP

```text
PE/
├── common/
│   ├── CommonFunction.java
│   └── CommonTokenizer.java
├── doc/
│   ├── Conversion_Module_Documentation_Proper.pdf
│   ├── ErrorHandling_Module_Final_Documentation (1).docx
│   ├── IO-Module-Documentation.docx
│   ├── Polynomial_Validation_Module_Documentation.docx
│   └── Polynomial_Expression_Evaluator_Industry_Project_Documentation.docx
├── errorhandling/
│   ├── ConversionErrorHandler.java
│   ├── ErrorHandler.java
│   ├── EvaluationErrorHandler.java
│   ├── InputOutputErrorHandler.java
│   ├── PolynomialException.java
│   └── ValidationErrorHandler.java
├── src/
│   ├── conversion/       # Normalisation, InfixToPostfix, demo
│   ├── evaluation/       # Evaluator, stack, variable extractor, demo
│   ├── io/               # Input/output and variable input provider
│   ├── validation/       # Expression and variable validation, demo
│   └── Main.java         # Application entry point
└── test/
    ├── conversion-testing/
    ├── errorhandling-test/
    ├── evaluation-test/
    └── validation-test/
```

The `out/` directory is present in the ZIP but contains no compiled classes in this distribution. The test directory contains a mixture of test/demo sources; a complete JUnit/Maven/Gradle test setup is not supplied.

## 3. Modules

- **Input/output (`src/io`)** — reads expression and variable input and prints results/messages.
- **Validation (`src/validation`)** — checks expression input and variable values.
- **Normalization and conversion (`src/conversion`)** — standardizes supported expression notation and converts infix expressions to postfix form.
- **Evaluation (`src/evaluation`)** — extracts variables and evaluates postfix tokens using a stack.
- **Shared utilities (`common`)** — tokenization and common checks.
- **Error handling (`errorhandling`)** — structured `PolynomialException` errors and module-specific message handlers.
- **Main class (`src/Main.java`)** — coordinates the application modules.

## 4. Requirements

- A Java Development Kit (JDK) must be installed. A JDK is required to compile the source.
- Confirm availability with:

```text
java -version
javac -version
```

- The source files use standard Java APIs; no external library is required to compile the application source shown in this ZIP.
- Some test source files reference JUnit 5 or package/class names that do not match the current source tree. They should not be assumed to compile as a single test suite without further integration work.

## 5. Compile and Run on Windows

Open **Command Prompt** in the extracted `PE` directory (the directory containing `common`, `errorhandling`, and `src`).

Compile the application:

```bat
if not exist out mkdir out
javac -d out common\*.java errorhandling\*.java src\conversion\*.java src\evaluation\*.java src\io\*.java srcalidation\*.java src\Main.java
```

Run it:

```bat
java -cp out Main
```

The application starts in the console. Follow the prompts to enter an expression and variable values. The exact supported syntax is governed by the current implementation; see the validation and conversion module documentation.

## 6. Compile and Run on Linux or macOS

Open a terminal in the extracted `PE` directory.

Compile:

```bash
mkdir -p out
javac -d out common/*.java errorhandling/*.java src/conversion/*.java src/evaluation/*.java src/io/*.java src/validation/*.java src/Main.java
```

Run:

```bash
java -cp out Main
```

These commands compile and run the source directly; they do not create a JAR. macOS/Linux shell globbing is used in the compile command.

## 7. Create an Executable JAR (Optional)

After compiling successfully from the `PE` directory, create a JAR with `Main` as the entry point:

**Windows Command Prompt:**

```bat
jar --create --file PolynomialEvaluator.jar --main-class Main -C out .
java -jar PolynomialEvaluator.jar
```

**Linux/macOS:**

```bash
jar --create --file PolynomialEvaluator.jar --main-class Main -C out .
java -jar PolynomialEvaluator.jar
```

The JAR is created only after you run the command; it is not included in the supplied ZIP. Use a JDK that supports the `jar --create` syntax. To target a specific Java release, compile with the appropriate `javac --release <version>` option and test with that runtime.

## 8. Current Limitations and Verification Notes

- The ZIP does not contain a ready-to-run JAR or launcher scripts.
- No Maven or Gradle build configuration is included.
- Test sources are not a verified, unified automated test suite. Some tests use package names that differ from the current source packages; review and align them before running all tests.
- Supported variable identifiers, exponent rules, implicit multiplication, and division restrictions should be confirmed against `PolynomialValidator`, `Normalisation`, `InfixToPostfix`, and `PolynomialEvaluator` before release.
- The application is a console program, not a native Windows executable, Android APK, or GUI application.

## 9. Workflow

1. Read the expression from the console.
2. Validate the expression.
3. Normalize supported notation.
4. Convert infix notation to postfix notation.
5. Identify required variables and obtain their numeric values.
6. Evaluate postfix tokens with a stack.
7. Display the numerical result or a mapped error message.

## 10. Documentation

The `doc/` directory contains the module documentation. The consolidated system document describes architecture, module responsibilities, processing algorithms, constraints, testing guidance, and deployment commands. Design intentions and test recommendations are not proof that every behavior has been exhaustively verified.
