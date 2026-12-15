package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {

    // ---------- helpers ----------

    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    // an environment with int v, bool b, string s, Ref(int) r
    private static IDictionary<String, IType> env() {
        IDictionary<String, IType> e = emptyEnv();
        e.put("v", new IntType());
        e.put("b", new BoolType());
        e.put("s", new StringType());
        e.put("r", new RefType(new IntType()));
        return e;
    }

    private static IExp num(int n)      { return new ValueExp(new IntValue(n)); }
    private static IExp bool(boolean b) { return new ValueExp(new BoolValue(b)); }
    private static IExp str(String s)   { return new ValueExp(new StringValue(s)); }
    private static IExp var(String n)   { return new VarExp(n); }
    private static IStmt decl(String n, IType t) { return new VarDeclStmt(n, t); }
    private static IStmt seq(IStmt a, IStmt b)   { return new CompStmt(a, b); }

    // ---------- expressions ----------

    @Test
    void typeOfEachKindOfExpression() throws MyException {
        assertEquals(new IntType(), num(1).typecheck(env()));
        assertEquals(new BoolType(), bool(true).typecheck(env()));
        assertEquals(new StringType(), str("a").typecheck(env()));
        assertEquals(new IntType(), var("v").typecheck(env()));
        assertEquals(new IntType(),
                new ArithExp(ArithOp.ADD, num(1), var("v")).typecheck(env()));
        assertEquals(new BoolType(),
                new LogicExp(LogicOp.AND, bool(true), var("b")).typecheck(env()));
        assertEquals(new BoolType(),
                new RelationalExp(RelOp.LT, var("v"), num(2)).typecheck(env()));
        assertEquals(new IntType(),
                new ReadHeapExp(var("r")).typecheck(env()));
    }

    @Test
    void arithmeticWithAWrongOperandIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new ArithExp(ArithOp.ADD, bool(true), num(1)).typecheck(env()));
        assertThrows(TypeCheckException.class,
                () -> new ArithExp(ArithOp.ADD, num(1), bool(true)).typecheck(env()));
    }

    @Test
    void logicWithAWrongOperandIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new LogicExp(LogicOp.OR, num(1), bool(true)).typecheck(env()));
        assertThrows(TypeCheckException.class,
                () -> new LogicExp(LogicOp.OR, bool(true), num(1)).typecheck(env()));
    }

    @Test
    void relationalWithAWrongOperandIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new RelationalExp(RelOp.LT, bool(true), num(1)).typecheck(env()));
        assertThrows(TypeCheckException.class,
                () -> new RelationalExp(RelOp.LT, num(1), bool(true)).typecheck(env()));
    }

    @Test
    void anUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> var("zzz").typecheck(env()));
    }

    @Test
    void readHeapOfANonReferenceIsRejected() {
        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(var("v")).typecheck(env()));
    }

    // ---------- declarations and assignment ----------

    @Test
    void aDeclarationAddsTheVariable() throws MyException {
        IDictionary<String, IType> after = decl("x", new IntType()).typecheck(emptyEnv());
        assertTrue(after.isDefined("x"));
        assertEquals(new IntType(), after.lookup("x"));
    }

    @Test
    void aSecondDeclarationIsRejected() {
        IStmt program = seq(decl("x", new IntType()), decl("x", new IntType()));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new AssignStmt("v", bool(true)).typecheck(env()));
    }

    @Test
    void assignmentToAnUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new AssignStmt("zzz", num(1)).typecheck(env()));
    }

    // ---------- scope: copy of the type environment ----------

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        IStmt program = seq(new IfStmt(var("b"), decl("x", new IntType()), decl("x", new IntType())),
                new PrintStmt(var("x")));
        assertThrows(TypeCheckException.class, () -> program.typecheck(env()));
    }

    @Test
    void aVariableDeclaredInAWhileBodyIsUnknownAfterIt() {
        IStmt program = seq(new WhileStmt(var("b"), decl("x", new IntType())),
                new PrintStmt(var("x")));
        assertThrows(TypeCheckException.class, () -> program.typecheck(env()));
    }

    @Test
    void aVariableDeclaredInAForkIsUnknownAfterIt() {
        IStmt program = seq(new ForkStmt(decl("x", new IntType())),
                new PrintStmt(var("x")));
        assertThrows(TypeCheckException.class, () -> program.typecheck(env()));
    }

    @Test
    void conditionsOfIfAndWhileMustBeBoolean() {
        assertThrows(TypeCheckException.class,
                () -> new IfStmt(var("v"), new NopStmt(), new NopStmt()).typecheck(env()));
        assertThrows(TypeCheckException.class,
                () -> new WhileStmt(var("v"), new NopStmt()).typecheck(env()));
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new IfStmt(new RelationalExp(RelOp.LT, var("v"), num(1)),
                new PrintStmt(var("v")),
                new PrintStmt(new ArithExp(ArithOp.ADD, bool(true), num(1))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(env()));
    }

    // ---------- heap and files ----------

    @Test
    void newWithTheWrongTypeIsRejected() {
        assertThrows(TypeCheckException.class, () -> new NewStmt("r", bool(true)).typecheck(env()));
    }

    @Test
    void writeHeapWithTheWrongTypeIsRejected() {
        assertThrows(TypeCheckException.class, () -> new WriteHeapStmt("r", bool(true)).typecheck(env()));
    }

    @Test
    void newAndWriteHeapWithTheRightTypeAreAccepted() throws MyException {
        new NewStmt("r", num(1)).typecheck(env());
        new WriteHeapStmt("r", num(1)).typecheck(env());
    }

    @Test
    void openAndCloseRFileOfANonStringAreRejected() {
        assertThrows(TypeCheckException.class, () -> new OpenRFileStmt(num(1)).typecheck(env()));
        assertThrows(TypeCheckException.class, () -> new CloseRFileStmt(num(1)).typecheck(env()));
    }

    @Test
    void readFileIntoANonIntVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> new ReadFileStmt(var("s"), "b").typecheck(env()));
    }

    @Test
    void readFileOfANonStringNameIsRejected() {
        assertThrows(TypeCheckException.class, () -> new ReadFileStmt(num(1), "v").typecheck(env()));
    }

    @Test
    void fileStatementsWithTheRightTypesAreAccepted() throws MyException {
        new OpenRFileStmt(var("s")).typecheck(env());
        new ReadFileStmt(var("s"), "v").typecheck(env());
        new CloseRFileStmt(var("s")).typecheck(env());
    }

    // ---------- the examples ----------

    @Test
    void allExamplesAreWellTyped() throws MyException {
        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9,
                Examples.EX10, Examples.EX11);
        for (IStmt program : programs)
            program.typecheck(emptyEnv());                  // must not throw
    }

    @Test
    void theIllTypedExamplesAreRejected() {
        for (IStmt program : List.of(Examples.BAD1, Examples.BAD2, Examples.BAD3))
            assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }
}