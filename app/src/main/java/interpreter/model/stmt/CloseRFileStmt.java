package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;

import java.util.Optional;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;

public record CloseRFileStmt(IExp exp) implements IStmt { // S10

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        IValue value = exp.eval(state.getSymTable(),state.getHeap());

        if (!(value instanceof StringValue fileName)) {
            throw new StatementException(
                    "closeRFile: " + exp + " is not a string"
            );
        }

        var fileTable = state.getFileTable();

        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "closeRFile: " + fileName + " is not open"
            );
        }

        BufferedReader reader = fileTable.lookup(fileName);

        try {
            reader.close();
        } catch (IOException e) {
            throw new StatementException(
                    "closeRFile: cannot close " + fileName + ": " + e.getMessage()
            );
        }

        fileTable.remove(fileName);

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("closeRFile: the argument of " + this + " is not a string");
        return typeEnv;
    }
}