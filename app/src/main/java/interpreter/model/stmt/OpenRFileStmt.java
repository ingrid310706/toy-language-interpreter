package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.util.Optional;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;

public record OpenRFileStmt(IExp exp) implements IStmt {

    @Override
    public Optional<PrgState>  execute(PrgState state) throws MyException {

        IValue value = exp.eval(state.getSymTable(),state.getHeap());

        if (!(value instanceof StringValue stringValue)) {
            throw new StatementException(
                    "openRFile: " + exp + " is not a string"
            );
        }

        if (state.getFileTable().isDefined(stringValue)) {
            throw new StatementException(
                    "openRFile: " + stringValue + " is already open"
            );
        }

        try {
            // no try-with-resources: the file must stay open until closeRFile
            BufferedReader bufferedReader =
                    new BufferedReader(
                            new FileReader(stringValue.val())
                    );

            state.getFileTable().put(stringValue, bufferedReader);

        } catch (IOException e) {
            throw new StatementException(
                    "openRFile: cannot open " + stringValue
                            + ": " + e.getMessage()
            );
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("openRFile: the argument of " + this + " is not a string");
        return typeEnv;
    }
}