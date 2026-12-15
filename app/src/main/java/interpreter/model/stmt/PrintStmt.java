package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

public record PrintStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue value = exp.eval(state.getSymTable(),state.getHeap());
        state.getOut().add(value);
        return Optional.empty();
    }
    @Override
    public String toString() {
        return "print(" + exp + ")";
    }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        exp.typecheck(typeEnv);
        return typeEnv;
    } //exp.typecheck(...) throws if the expression is ill-typed

}