# Toy Language Interpreter

An interpreter for a small imperative programming language, written in **Java** for the *Advanced Programming Methods* course at Babeș-Bolyai University.

Programs are built as abstract syntax trees and executed step by step. The interpreter supports a heap with garbage collection, file input, and concurrent threads created with `fork`.

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?style=flat&logo=junit5&logoColor=white)

## Features

- **Types and values:** `int`, `bool`, `string`, and reference types (`Ref int`, `Ref Ref int`, ...)
- **Statements:** variable declaration, assignment, `if`, `while`, `print`, compound statements and `nop`
- **Expressions:** arithmetic (`+ - * /`), relational (`< <= == != > >=`) and logical (`and`, `or`)
- **Heap management:** `new`, read heap (`rH`) and write heap (`wH`)
- **Garbage collection:** a *safe* collector that keeps every heap address reachable from any thread's symbol table, including addresses reachable only through other heap cells
- **File operations:** `openRFile`, `readFile`, `closeRFile`
- **Concurrency:** `fork` creates a new thread with its own execution stack and a copy of the symbol table, sharing the heap, output and file table. Threads run in parallel using an `ExecutorService`, and the shared heap is synchronized.
- **Execution logging:** each program state (execution stack, symbol table, heap, output, file table) is written to a log file before and after every step
- **Text menu** to choose and run the 11 built-in example programs

## Example program

```
int v; Ref int a; v = 10; new(a, 22);
fork(wH(a, 30); v = 32; print(v); print(rH(a)));
print(v); print(rH(a))
```

The forked thread changes its own copy of `v` but writes to the **shared** heap, so both threads see the new value of `a`.

## Architecture

The project follows a **Model-View-Controller** design:

| Layer | Package | Responsibility |
|---|---|---|
| Model | `model.stmt`, `model.exp`, `model.value`, `model.type` | Language statements, expressions, values and types |
| Model | `model.adt` | Custom generic data structures: stack, dictionary, list, heap |
| Model | `model.PrgState` | One thread's state: execution stack, symbol table, heap, output, file table |
| Repository | `repository` | Stores the program states and writes the log file |
| Controller | `controller` | Runs all threads step by step and calls the garbage collector |
| View | `view` | Text menu and example programs |

Errors are handled through a custom exception hierarchy (`MyException`, `StatementException`, `ExpressionException`, `ADTException`, `RepositoryException`).

## Testing

The project has **210 unit tests** (JUnit 5) covering statements, expressions, data structures, the garbage collector, concurrency and the controller.

```bash
./gradlew test
```

## How to run

Requires **JDK 25** (Gradle can download it automatically through the toolchain).

```bash
git clone https://github.com/ingrid310706/toy-language-interpreter.git
cd toy-language-interpreter
./gradlew run
```

On Windows, use `gradlew.bat run`. Pick a program number from the menu. Each program's execution is logged to `log<N>.txt` in the project folder.
