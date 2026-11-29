package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;

class ControllerTest {

    private PrgState createState(IStmt program) {
        return PrgState.of(program);
    }

    @Test
    void example1Produces2() throws Exception {
        IStmt ex1 = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v",
                                new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );

        PrgState state = createState(ex1);
        Controller controller = new Controller(
                repoFor(state), false
        );

        controller.allStep();

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void example2Produces18() throws Exception {
        IStmt ex2 = new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new CompStmt(
                        new VarDeclStmt("b", new IntType()),
                        new CompStmt(
                                new AssignStmt("a",
                                        new ArithExp(ArithOp.ADD,
                                                new ValueExp(new IntValue(2)),
                                                new ArithExp(ArithOp.MUL,
                                                        new ValueExp(new IntValue(3)),
                                                        new ValueExp(new IntValue(5))
                                                )
                                        )
                                ),
                                new CompStmt(
                                        new AssignStmt("b",
                                                new ArithExp(ArithOp.ADD,
                                                        new VarExp("a"),
                                                        new ValueExp(new IntValue(1))
                                                )
                                        ),
                                        new PrintStmt(new VarExp("b"))
                                )
                        )
                )
        );

        PrgState state = createState(ex2);
        Controller controller = new Controller(
                repoFor(state), false
        );

        controller.allStep();

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(18), state.getOut().get(0));
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void example3Produces2() throws Exception {
        IStmt ex3 = new CompStmt(
                new VarDeclStmt("a", new BoolType()),
                new CompStmt(
                        new VarDeclStmt("v", new IntType()),
                        new CompStmt(
                                new AssignStmt("a",
                                        new ValueExp(new BoolValue(true))),
                                new CompStmt(
                                        new IfStmt(
                                                new VarExp("a"),
                                                new AssignStmt("v",
                                                        new ValueExp(new IntValue(2))),
                                                new AssignStmt("v",
                                                        new ValueExp(new IntValue(3)))
                                        ),
                                        new PrintStmt(new VarExp("v"))
                                )
                        )
                )
        );

        PrgState state = createState(ex3);
        Controller controller = new Controller(
                repoFor(state), false
        );

        controller.allStep();

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
        assertTrue(state.getExeStack().isEmpty());
    }
    @TempDir
    Path dir;

    private Repository repoFor(PrgState state) {
        return new Repository(state, dir.resolve("log.txt").toString());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        PrgState state = createState(new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new PrintStmt(new ValueExp(new IntValue(1)))));

        new Controller(repoFor(state), false).allStep();

        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void everyStepIsLoggedBeforeAndAfter() throws Exception {
        // CompStmt, VarDeclStmt, PrintStmt = 3 steps, each logged before and after
        PrgState state = createState(new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new PrintStmt(new ValueExp(new IntValue(1)))));

        new Controller(repoFor(state), false).allStep();

        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(6, log.split("ExeStack:", -1).length - 1);
    }

    @Test
    void allStepRemovesTheUnreachableHeapLocations() throws Exception {
        // Ref int v; new(v, 20); new(v, 30); nop  -> address 1 is no longer referenced;
        // the collector runs between two rounds, so a statement must follow new(v, 30)
        PrgState state = createState(new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new NewStmt("v", new ValueExp(new IntValue(30))),
                                new NopStmt()))));

        new Controller(repoFor(state), false).allStep();

        assertEquals(java.util.Set.of(2), state.getHeap().getContent().keySet());
        assertEquals(new IntValue(30), state.getHeap().get(2));
    }

    @Test
    void allStepKeepsTheLocationsReachableThroughTheHeap() throws Exception {
        // Ref int v; new(v, 20); Ref Ref int a; new(a, v); new(v, 30)
        PrgState state = createState(new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                new CompStmt(new NewStmt("a", new VarExp("v")),
                                        new NewStmt("v", new ValueExp(new IntValue(30))))))));

        new Controller(repoFor(state), false).allStep();

        assertEquals(java.util.Set.of(1, 2, 3), state.getHeap().getContent().keySet());
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = createState(new NopStmt());
        PrgState completed = createState(new NopStmt());
        completed.oneStep();

        var kept = new Controller(repoFor(running), false)
                .removeCompletedPrg(java.util.List.of(running, completed));

        assertEquals(java.util.List.of(running), kept);
    }

    @Test
    void aLocationReachableOnlyFromAChildThreadIsKept() throws Exception {
        // Ref int v; new(v, 20); fork(nop; print(rH(v))); new(v, 30)
        // after new(v, 30) address 1 is in the SymTable of the child only
        PrgState state = createState(new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new ForkStmt(new CompStmt(new NopStmt(),
                                new PrintStmt(new ReadHeapExp(new VarExp("v"))))),
                                new NewStmt("v", new ValueExp(new IntValue(30)))))));

        new Controller(repoFor(state), false).allStep();

        assertEquals(java.util.List.of(new IntValue(20)), state.getOut().toList());
    }
}