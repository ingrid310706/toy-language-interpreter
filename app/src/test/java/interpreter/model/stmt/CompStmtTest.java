package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

class CompStmtTest {

    private static IStmt dummyStmt(String name) {
        return new IStmt() {
            @Override
            public Optional<PrgState> execute(PrgState state) {
                return Optional.empty();
            }

            @Override
            public String toString() {
                return name;
            }

            //A6
            @Override
            public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) {
                return typeEnv;
            }
        };
    }

    @Test
    void pushesStatementsInCorrectOrder() throws MyException {
        IStmt first = dummyStmt("first");
        IStmt second = dummyStmt("second");

        IStmt compound = new CompStmt(first, second);

        PrgState state = PrgState.of(compound);

        // Simulate the controller popping the compound statement.
        state.getExeStack().pop();

        compound.execute(state);

        assertSame(first, state.getExeStack().pop());
        assertSame(second, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void executeReturnsSameProgramState() throws MyException {
        IStmt compound = new CompStmt(
                dummyStmt("first"),
                dummyStmt("second")
        );

        PrgState state = PrgState.of(compound);

        state.getExeStack().pop();

        assertEquals(Optional.empty(), compound.execute(state));
    }

    @Test
    void toStringDisplaysBothStatements() {
        IStmt compound = new CompStmt(
                dummyStmt("first"),
                dummyStmt("second")
        );

        assertEquals("(first; second)", compound.toString());
    }
}