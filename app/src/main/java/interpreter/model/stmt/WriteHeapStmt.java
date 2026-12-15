package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import java.util.Optional;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;

public record WriteHeapStmt(String varName, IExp exp) implements IStmt {         // S12
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        if (!symTable.isDefined(varName))
            throw new StatementException("wH: " + varName + " is not declared");
        if (!(symTable.lookup(varName) instanceof RefValue ref))
            throw new StatementException("wH: " + varName + " is not a reference");
        if (!heap.isDefined(ref.address()))
            throw new StatementException("wH: address " + ref.address()
                    + " is not in the heap");
        IValue value = exp.eval(symTable, heap);
        if (!value.getType().equals(ref.locationType()))
            throw new StatementException("wH: " + exp + " has type " + value.getType()
                    + ", expected " + ref.locationType());
        heap.update(ref.address(), value);
        return Optional.empty() ;
    }
    @Override public String toString() { return "wH(" + varName + ", " + exp + ")"; }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("wH: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);
        if (!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("wH: the variable has type " + typeVar
                    + ", the expression has type " + typeExp);
        return typeEnv;
    }
}