package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatementsReturnNoThreadTest {

    @Test
    void statementsReturnOptionalEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertEquals(Optional.empty(), new VarDeclStmt("v", new IntType()).execute(state));
        assertEquals(Optional.empty(),
                new AssignStmt("v", new ValueExp(new IntValue(1))).execute(state));
        assertEquals(Optional.empty(), new NopStmt().execute(state));
    }
}