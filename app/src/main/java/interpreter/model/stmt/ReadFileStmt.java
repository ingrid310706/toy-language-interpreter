package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.model.adt.MyHeap;

import java.io.BufferedReader;
import java.io.IOException;

import java.util.Optional;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;

//it checks that the variable is declared and of type int,
// then that the expression is a string naming an open file
public record ReadFileStmt(IExp exp, String varName) implements IStmt { // S9

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "readFile: variable " + varName + " was not declared"
            );
        }

        if (!symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException(
                    "readFile: variable " + varName + " is not of type int"
            );
        }

        IValue value = exp.eval(symTable, new MyHeap());

        if (!(value instanceof StringValue fileName)) {
            throw new StatementException(
                    "readFile: " + exp + " is not a string"
            );
        }

        var fileTable = state.getFileTable();

        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "readFile: " + fileName + " is not open"
            );
        }

        BufferedReader reader = fileTable.lookup(fileName);

        try {
            String line = reader.readLine();
            int number = (line == null) ? 0 : Integer.parseInt(line.strip());
            symTable.update(varName, new IntValue(number));
        } catch (IOException e) {
            throw new StatementException(
                    "readFile: cannot read " + fileName + ": " + e.getMessage()
            );
        } catch (NumberFormatException e) {
            throw new StatementException(
                    "readFile: a line of " + fileName + " is not an integer"
            );
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }

    //A6
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("readFile: the file name " + exp + " is not a string");
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("readFile: variable " + varName + " is not declared");
        if (!typeEnv.lookup(varName).equals(new IntType()))
            throw new TypeCheckException("readFile: variable " + varName + " is not of type int");
        return typeEnv;
    }
}