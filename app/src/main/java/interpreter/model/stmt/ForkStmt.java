package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;

import java.util.Optional;

import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

public record ForkStmt(IStmt stmt) implements IStmt {                            // S14
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        PrgState child = new PrgState(new MyStack<>(),
                state.getSymTable().copy(),          // a copy: not shared
                state.getOut(),                      // shared
                state.getFileTable(),                // shared
                state.getHeap(),                     // shared
                stmt);                               // the program of the child
        return Optional.of(child);
    }

    @Override
    public String toString() {
        return "fork(" + stmt + ")";
    }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        stmt.typecheck(typeEnv.copy());
        return typeEnv;
    }
}