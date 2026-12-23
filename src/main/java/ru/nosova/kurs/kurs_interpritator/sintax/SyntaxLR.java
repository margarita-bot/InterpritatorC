package ru.nosova.kurs.kurs_interpritator.sintax;

import ru.nosova.kurs.kurs_interpritator.enums.EnumRules;
import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialSymbols;
import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialWords;
import ru.nosova.kurs.kurs_interpritator.tools.Errors;
import ru.nosova.kurs.kurs_interpritator.tools.TokenType;

import java.util.*;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class SyntaxLR {
    List<TokenType> tokens;
    Deque<Integer> conditionStack;
    Deque<TokenType> parsingStack;
    int index = 0;
    private String errorMessage = null;

    private EnumSpecialWords globalPeremType;
    private Deque<String> peremId;

    private Deque<String> poliz;
    private Deque<String> operSrav;
    private Deque<String> operLog;

    private List<String> id;
    private List<TokenType> type = new ArrayList<>();
    private List<Long> val = new ArrayList<>();

    private PrintWriter resFile;
    private Deque<String> arifmOper;

    public String getErrorMessage() {return errorMessage;}

    public Deque<String> getPoliz() {
        return poliz;
    }

    private int syntaxerror(String e){
        TokenType vxod;
        if(index < tokens.size()){
            vxod = tokens.get(index);
        }else {
            vxod = null;
        }
        this.errorMessage = Errors.syntaxError(e, vxod);
        return conditionStack.peek();
    }
    private int simanticTypeError(String e){
        this.errorMessage = Errors.simanticTypeError(e);
        return conditionStack.peek();
    }
    private int simanticError(String e){
        this.errorMessage = Errors.simanticError(e);
        return conditionStack.peek();
    }
    private int simanticValError(String e){
        this.errorMessage = Errors.simanticValError(e);
        return conditionStack.peek();
    }

    private int longSlot(int index) {
        return 1 + index * 2;
    }

    public SyntaxLR(List<TokenType> tokens, List<String> id) {
        this.tokens = tokens;
        conditionStack = new ArrayDeque<>(100);
        parsingStack = new ArrayDeque<>(100);
        peremId = new ArrayDeque<>(50);
        poliz = new ArrayDeque<>(100);
        operSrav = new ArrayDeque<>(50);
        operLog = new ArrayDeque<>(50);
        conditionStack.push(0);
        arifmOper = new ArrayDeque<>(50);
        this.id = id;

        for (int i = 0; i < id.size(); i++){
            type.add(new TokenType('S', EnumSpecialWords.NO_TYPE.getValue(), EnumSpecialWords.NO_TYPE.getIndex(), EnumSpecialWords.NO_TYPE));
            val.add(null);
        }
    }

    private void sdvig() {
        parsingStack.push(tokens.get(index++));
    }

    private void pereh(int nom) {
        conditionStack.push(nom);
    }

    private void priv(int kol, TokenType elem) {
        for (int i = 0; i < kol; i++) {
            conditionStack.pop();
            parsingStack.pop();
        }
        parsingStack.push(elem);
    }

    public int sintax() {
        try {
            resFile = new PrintWriter(new FileWriter("result.txt"));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать файл результата", e);
        }
        while (true) {
            if (index >= tokens.size() && conditionStack.peek() == 0) break;
            switch (conditionStack.peek()) {
                case 0: {
                    if (parsingStack.isEmpty()) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.PROGRAMMA){
                        resFile.close();
                        return -1;
                    }
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) pereh(1);
                    else {
                        return syntaxerror("int");
                    }
                }
                case 1: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) sdvig();
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.MAIN) pereh(2);
                    else {
                        return syntaxerror("MAIN");
                    }
                }
                case 2: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.MAIN) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(3);//(
                    else {
                        return syntaxerror("(");
                    }
                }
                case 3: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) sdvig();//(
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE) pereh(4);//)
                    else {
                        return syntaxerror(")");
                    }
                }
                case 4: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE) sdvig();//)
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN){
                        resFile.println(".method public static main([Ljava/lang/String;)V");
                        pereh(5);//{
                    }
                    else {
                        return syntaxerror("{");
                    }
                }
                case 5: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN) sdvig();//{
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISOPER) pereh(7);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) pereh(6);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) pereh(9);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT)  pereh(27);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) pereh(32);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(11);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN) pereh(36);//{
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE) pereh(39);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) pereh(71);
                    else {
                        return syntaxerror("} или INT или LONG или идентификатор или { или WHILE или RETURN");
                    }
                    break;
                }
                case 6: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) priv(1,
                            new TokenType('P', EnumRules.SPISOPER.getValue(), EnumRules.SPISOPER.getIndex(), EnumRules.SPISOPER));
                    else return conditionStack.peek();
                    break;
                }
                case 7: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISOPER) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) pereh(8);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_PAREN) pereh(10);//}
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) pereh(9);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) pereh(27);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) pereh(32);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(11);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN) pereh(36);//{
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE) pereh(39);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) pereh(71);
                    else {
                        return syntaxerror("} или INT или LONG или идентификатор или { или WHILE или RETURN");
                    }
                    break;
                }
                case 8: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) priv(2,
                            new TokenType('P', EnumRules.SPISOPER.getValue(), EnumRules.SPISOPER.getIndex(), EnumRules.SPISOPER));
                    else return conditionStack.peek();
                    break;
                }
                case 9: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) priv(2,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 10: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_PAREN){
                        priv(7, new TokenType('P', EnumRules.PROGRAMMA.getValue(), EnumRules.PROGRAMMA.getIndex(), EnumRules.PROGRAMMA));//}
                        conditionStack.push(0);
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 11: {
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) {
                        peremId.push(parsingStack.peek().znac);
                        sdvig();
                    }
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PLUS_PLUS) {
                        int i = id.indexOf(peremId.peek());
                        if (val.get(i) != null) {
                            int slot = longSlot(i);
                            resFile.println("lload " + slot);
                            resFile.println("lconst_1");
                            resFile.println("ladd");
                            resFile.println("lstore " + slot);
                        }else {
                            return simanticTypeError(peremId.peek());
                        }
                        pereh(12);
                    }
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.ASSIGN){
                        pereh(14);
                    }
                    else {
                        return syntaxerror("++ или =");
                    }
                    break;
                }
                case 12: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PLUS_PLUS) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) pereh(13);
                    else {
                        return syntaxerror(";");
                    }
                    break;
                }
                case 13: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) priv(3,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 14: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.ASSIGN){
                        int index = id.indexOf(peremId.peek());
                        if (type.get(index).token == EnumSpecialWords.NO_TYPE) return simanticTypeError(peremId.peek());

                        sdvig();
                    }
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.EXPRESSION) pereh(25);
                    else if ((parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH)) pereh(17);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(15);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(16);
                    else {
                        return syntaxerror("идентификатор или число");
                    }
                    break;
                }
                case 15: {
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER){
                        String name = parsingStack.peek().znac;
                        int index = id.indexOf(name);
                        if (val.get(index) == null) {
                            return simanticValError(parsingStack.peek().znac);
                        }
                        resFile.println("lload " + longSlot(index));
                        priv(1, new TokenType('P', EnumRules.ZNACH.getValue(), EnumRules.ZNACH.getIndex(), EnumRules.ZNACH));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 16: {
                    if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL){
                        String perem = peremId.peek();
                        int i = id.indexOf(perem);
                        if (type.get(i) != null) {
                            String value = parsingStack.peek().znac;
                            long num;
                            if(value.startsWith("0x"))
                            {
                                num = Long.parseLong(value.substring(2), 16);
                            } else {
                                num = Long.parseLong(value);
                            }
                            val.set(i, num);
                            resFile.println("ldc2_w " + num);
                        }
                        priv(1, new TokenType('P', EnumRules.ZNACH.getValue(), EnumRules.ZNACH.getIndex(), EnumRules.ZNACH));
                    }

                    else return conditionStack.peek();
                    break;
                }
                case 17: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.PLUS ||
                                tmp.token == EnumSpecialSymbols.MINUS ||
                                tmp.token == EnumSpecialSymbols.MULTIPLY ||
                                tmp.token == EnumSpecialSymbols.DIVIDE ||
                                tmp.token == EnumSpecialSymbols.PERCENT)) {
                            sdvig();
                        } else if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.SEMICOLON) {
                            priv(1, new TokenType('P', EnumRules.EXPRESSION.getValue(), EnumRules.EXPRESSION.getIndex(), EnumRules.EXPRESSION));
                        } else {
                            return syntaxerror("+ или - или * или / или % или ;");
                        }
                    }
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ARIFOPER) pereh(23);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PLUS) pereh(18);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.MINUS) pereh(19);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.MULTIPLY) pereh(20);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.DIVIDE) pereh(21);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PERCENT) pereh(22);
                    else {
                        return syntaxerror("+ или - или * или / или % или ;");
                    }
                    break;
                }
                case 18: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PLUS){
                        arifmOper.push(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.ARIFOPER.getValue(), EnumRules.ARIFOPER.getIndex(), EnumRules.ARIFOPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 19: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.MINUS){
                        arifmOper.push(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.ARIFOPER.getValue(), EnumRules.ARIFOPER.getIndex(), EnumRules.ARIFOPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 20: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.MULTIPLY){
                        arifmOper.push(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.ARIFOPER.getValue(), EnumRules.ARIFOPER.getIndex(), EnumRules.ARIFOPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 21: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.DIVIDE){
                        arifmOper.push(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.ARIFOPER.getValue(), EnumRules.ARIFOPER.getIndex(), EnumRules.ARIFOPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 22: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.PERCENT){
                        arifmOper.push(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.ARIFOPER.getValue(), EnumRules.ARIFOPER.getIndex(), EnumRules.ARIFOPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 23: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ARIFOPER) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(24);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(15);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(16);
                    else {
                        return syntaxerror("идентификатор или число");
                    }
                    break;
                }
                case 24: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH){
                        String znak = arifmOper.pop();
                        if (znak.equals("+")) resFile.println("ladd");
                        else if (znak.equals("-")) resFile.println("lsub");
                        else if (znak.equals("*")) resFile.println("lmul");
                        else if (znak.equals("/")) resFile.println("ldiv");
                        else if (znak.equals("%")) resFile.println("lrem");
                        priv(3, new TokenType('P', EnumRules.EXPRESSION.getValue(), EnumRules.EXPRESSION.getIndex(), EnumRules.EXPRESSION));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 25: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.EXPRESSION) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) pereh(26);
                    else {
                        return syntaxerror(";");
                    }
                    break;
                }
                case 26: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON){
                        int i = id.indexOf(peremId.peek());
                        resFile.println("lstore " + longSlot(i));
                        priv(4, new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 27: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) {
                        globalPeremType = (EnumSpecialWords) parsingStack.peek().token;
                        sdvig();
                    }
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISPEREM) pereh(28);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) {
                        peremId.push(parsingStack.peek().znac);
                        int index = id.indexOf(peremId.peek());
                        if (type.get(index).token == EnumSpecialWords.NO_TYPE) {
                            type.set(index, new TokenType(index, globalPeremType));
                            pereh(33);
                        }
                        else return syntaxerror(peremId.peek());
                    }
                    else {
                        return syntaxerror("идентификатор");
                    }
                    break;
                }
                case 28: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISPEREM) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) pereh(29);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.COMMA) pereh(30);
                    else {
                        return syntaxerror("; или ,");
                    }
                    break;
                }
                case 29: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) priv(3,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 30: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.COMMA) sdvig();
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER){
                        int index =  id.indexOf(parsingStack.peek().znac);
                        if (type.get(index).token == EnumSpecialWords.NO_TYPE) {
                            type.set(index, new TokenType(index, globalPeremType));
                            pereh(31);
                        }else {
                            return syntaxerror(parsingStack.peek().znac);
                        }
                    }
                    else {
                        return syntaxerror("идентификатор");
                    }
                    break;
                }
                case 31: {
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) {
                        priv(3, new TokenType('P', EnumRules.SPISPEREM.getValue(), EnumRules.SPISPEREM.getIndex(), EnumRules.SPISPEREM));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 32: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) {
                        globalPeremType = (EnumSpecialWords) parsingStack.peek().token;
                        sdvig();
                    }
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISPEREM) pereh(34);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) {
                        int index = parsingStack.peek().index;
                        if (type.get(index) == null) {
                            type.add(new TokenType(index, globalPeremType));
                            pereh(33);
                        }
                        else return simanticError(parsingStack.peek().znac);
                    }
                    else {
                        return syntaxerror("идентификатор");
                    }
                    break;
                }
                case 33: {
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) priv(1,
                            new TokenType('P', EnumRules.SPISPEREM.getValue(), EnumRules.SPISPEREM.getIndex(), EnumRules.SPISPEREM));
                    else return conditionStack.peek();
                    break;
                }
                case 34: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISPEREM) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.COMMA) pereh(30);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) pereh(35);
                    else {
                        return syntaxerror(", или ;");
                    }
                    break;
                }
                case 35: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) priv(3,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 36: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN) sdvig();//{
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISOPER) pereh(37);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) pereh(6);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) pereh(9);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) pereh(27);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) pereh(32);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(11);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE) pereh(39);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) pereh(71);
                    else {
                        return syntaxerror("} или INT или LONG или идентификатор или WHILE или RETURN");
                    }
                    break;
                }
                case 37: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.SPISOPER) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_PAREN) pereh(38);//}
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) pereh(8);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) pereh(9);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) pereh(27);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) pereh(32);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(11);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE) pereh(39);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) pereh(71);
                    else {
                        return syntaxerror("} или INT или LONG или идентификатор или WHILE или RETURN");
                    }
                    break;
                }
                case 38: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_PAREN) priv(3,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 39: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE){
                        resFile.println("L1:");
                        sdvig();
                    }
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(40);//(
                    else {
                        return syntaxerror("(");
                    }

                }
                case 40: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) sdvig();//(
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOG) pereh(68);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) pereh(41);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) pereh(54);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) pereh(55);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(58);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 41: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.RIGHT_BRACE){
                            while (!operLog.isEmpty()) {
                                poliz.add(operLog.pop());
                            }
                            priv(1, new TokenType('P', EnumRules.LOG.getValue(), EnumRules.LOG.getIndex(), EnumRules.LOG));//)
                        }
                        else if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.DOUBLE_OR) {
                            while (!operLog.isEmpty() &&
                                    operLog.peek().equals("&&")) {
                                poliz.add(operLog.pop());
                            }
                            sdvig();
                            operLog.push(tmp.znac);
                            pereh(42);
                        }
                        else {
                            return syntaxerror(") или ||");
                        }
                    }
                    else {
                        return syntaxerror(") или ||");
                    }
                    break;
                }
                case 42: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.DOUBLE_OR) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) pereh(43);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) pereh(55);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(58);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 43: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.RIGHT_BRACE) priv(3,
                                new TokenType('P', EnumRules.LOGILI.getValue(), EnumRules.LOGILI.getIndex(), EnumRules.LOGILI));//)
                        else if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.DOUBLE_AND){
                            sdvig();
                            operLog.push(tmp.znac);
                            pereh(44);
                        }
                        else {
                            return syntaxerror(") или &&");
                        }
                    } else {
                        return syntaxerror(") или &&");
                    }
                    break;
                }
                case 44: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.DOUBLE_AND) sdvig();
                    if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) pereh(45);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(58);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 45: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.LESS ||
                                tmp.token == EnumSpecialSymbols.GREATER ||
                                tmp.token == EnumSpecialSymbols.LESS_EQUAL ||
                                tmp.token == EnumSpecialSymbols.GREATER_EQUAL ||
                                tmp.token == EnumSpecialSymbols.EQUAL_EQUAL ||
                                tmp.token == EnumSpecialSymbols.NOT_EQUAL)) {
                            sdvig();
                        } else if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.DOUBLE_AND ||
                                tmp.token == EnumSpecialSymbols.DOUBLE_OR ||
                                tmp.token == EnumSpecialSymbols.RIGHT_BRACE)) {
                            if (!operSrav.isEmpty()) {
                                String perem = operSrav.pop();
                                poliz.add(perem);

                                resFile.println("lcmp");
                                if (perem.equals("<")) resFile.println("ifge L2");
                                else if (perem.equals(">")) resFile.println("ifle L2");
                                else if (perem.equals("<=")) resFile.println("ifgt L2");
                                else if (perem.equals(">=")) resFile.println("iflt L2");
                                else if (perem.equals("==")) resFile.println("ifne L2");
                                else if (perem.equals("!=")) resFile.println("ifeq L2");
                            }
                            priv(3, new TokenType('P', EnumRules.LOGI.getValue(), EnumRules.LOGI.getIndex(), EnumRules.LOGI));//)
                        } else {
                            return syntaxerror("< или > или <= или >= или == или != или && или || или )");
                        }
                    }
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPERSRAV) pereh(52);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS) pereh(46);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER) pereh(47);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS_EQUAL) pereh(48);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER_EQUAL) pereh(49);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.EQUAL_EQUAL) pereh(50);
                    else if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT_EQUAL) pereh(51);
                    else {
                        return syntaxerror("< или > или <= или >= или == или != или && или || или )");
                    }
                    break;
                }
                case 46: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS){
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 47: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER){
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 48: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS_EQUAL) {
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 49: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER_EQUAL){
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 50: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.EQUAL_EQUAL){
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 51: {
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT_EQUAL){
                        operSrav.add(parsingStack.peek().znac);
                        priv(1, new TokenType('P', EnumRules.OPERSRAV.getValue(), EnumRules.OPERSRAV.getIndex(), EnumRules.OPERSRAV));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 52: {
                    if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPERSRAV) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(53);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 53: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) priv(3,
                            new TokenType('P', EnumRules.YSLOVIE.getValue(), EnumRules.YSLOVIE.getIndex(), EnumRules.YSLOVIE));
                    else return conditionStack.peek();
                    break;
                }
                case 54: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.DOUBLE_AND) {
                            sdvig();
                            operLog.push(tmp.znac);
                            pereh(44);
                        }
                        else if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.DOUBLE_OR ||
                                        tmp.token == EnumSpecialSymbols.RIGHT_BRACE)) {
                            while (!operLog.isEmpty() &&
                                    operLog.peek().equals("&&")) {
                                poliz.add(operLog.pop());
                            }
                            priv(1, new TokenType('P', EnumRules.LOGILI.getValue(), EnumRules.LOGILI.getIndex(), EnumRules.LOGILI));
                        }
                        else {
                            return syntaxerror("&& или || или )");
                        }
                    }
                    else {
                        return conditionStack.peek();
                    }
                    break;
                }
                case 55: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE){
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.RIGHT_BRACE ||
                                tmp.token == EnumSpecialSymbols.DOUBLE_AND ||
                                tmp.token == EnumSpecialSymbols.DOUBLE_OR)){
                            if (!operSrav.isEmpty()) {
                                String perem = operSrav.pop();
                                poliz.add(perem);

                                resFile.println("lcmp");
                                if (perem.equals("<")) resFile.println("ifge L2");
                                else if (perem.equals(">")) resFile.println("ifle L2");
                                else if (perem.equals("<=")) resFile.println("ifgt L2");
                                else if (perem.equals(">=")) resFile.println("iflt L2");
                                else if (perem.equals("==")) resFile.println("ifne L2");
                                else if (perem.equals("!=")) resFile.println("ifeq L2");
                            }
                            priv(1, new TokenType('P', EnumRules.LOGI.getValue(), EnumRules.LOGI.getIndex(), EnumRules.LOGI));//)
                        }
                        else if (tmp.type == 'R' && (tmp.token == EnumSpecialSymbols.LESS ||
                                tmp.token == EnumSpecialSymbols.GREATER ||
                                tmp.token == EnumSpecialSymbols.LESS_EQUAL ||
                                tmp.token == EnumSpecialSymbols.GREATER_EQUAL ||
                                tmp.token == EnumSpecialSymbols.EQUAL_EQUAL ||
                                tmp.token == EnumSpecialSymbols.NOT_EQUAL)){
                            sdvig();
                        } else {
                            return syntaxerror("< или > или <= или >= или == или != или && или || или )");
                        }
                    }
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPERSRAV) pereh(56);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS) pereh(46);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER) pereh(47);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LESS_EQUAL) pereh(48);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.GREATER_EQUAL) pereh(49);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.EQUAL_EQUAL) pereh(50);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT_EQUAL) pereh(51);
                    else {
                        return syntaxerror("< или > или <= или >= или == или != или && или || или )");
                    }
                    break;
                }
                case 56: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPERSRAV) sdvig();
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(57);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if(parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 57: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) priv(3,
                            new TokenType('P', EnumRules.YSLOVIE.getValue(), EnumRules.YSLOVIE.getIndex(), EnumRules.YSLOVIE));
                    else return conditionStack.peek();
                    break;
                }
                case 58: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) priv(1,
                            new TokenType('P', EnumRules.YSLOVIE.getValue(), EnumRules.YSLOVIE.getIndex(), EnumRules.YSLOVIE));
                    else return conditionStack.peek();
                    break;
                }
                case 59: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(60);//(
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(63);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("( или идентификатор или число");
                    }
                    break;
                }
                case 60: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) sdvig();//(
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) pereh(61);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) pereh(54);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) pereh(55);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(58);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 61: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE) pereh(62);//)
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.DOUBLE_OR) pereh(42);
                    else {
                        return syntaxerror(") или ||");
                    }
                    break;
                }
                case 62: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE){
                        poliz.add("!");
                        priv(4, new TokenType('P', EnumRules.LOGNE.getValue(), EnumRules.LOGNE.getIndex(), EnumRules.LOGNE));//)
                    }
                    else {
                        return syntaxerror(")");
                    }
                    break;
                }
                case 63: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) {
                        poliz.add("!");
                        priv(2, new TokenType('P', EnumRules.LOGNE.getValue(), EnumRules.LOGNE.getIndex(), EnumRules.LOGNE));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 64: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) sdvig();//(
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) pereh(65);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGI) pereh(54);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.YSLOVIE) pereh(55);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGNE) pereh(58);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.NOT) pereh(59);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_BRACE) pereh(64);//(
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(67);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(75);
                    else {
                        return syntaxerror("! или ( или идентификатор или число");
                    }
                    break;
                }
                case 65: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOGILI) {
                        TokenType tmp = tokens.get(index);
                        if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.RIGHT_BRACE) {
                            sdvig();
                            pereh(66);
                        } else if (tmp.type == 'R' && tmp.token == EnumSpecialSymbols.DOUBLE_OR) {
                            sdvig();
                            pereh(42);
                        } else {
                            return syntaxerror(") или ||");
                        }
                    } else return syntaxerror("логическое выражение");
                    break;
                }
                case 66: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE) priv(3,
                            new TokenType('P', EnumRules.LOGNE.getValue(), EnumRules.LOGNE.getIndex(), EnumRules.LOGNE));//)
                    else return conditionStack.peek();
                    break;
                }
                case 67: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) priv(1,
                            new TokenType('P', EnumRules.LOGNE.getValue(), EnumRules.LOGNE.getIndex(), EnumRules.LOGNE));
                    else return conditionStack.peek();
                    break;
                }
                case 68: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOG) sdvig();
                    if(parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE){
                        pereh(69);//)
                    }
                    else {
                        return syntaxerror(")");
                    }
                    break;
                }
                case 69: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.RIGHT_BRACE) {
                        sdvig();//)
                    }
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER) pereh(70);
                    else if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.LOOP) pereh(9);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.INT) pereh(27);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.LONG) pereh(32);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(11);
                    else if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.LEFT_PAREN) pereh(36);//{
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.WHILE) pereh(39);
                    else if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) pereh(71);
                    else {
                        return syntaxerror("INT или LONG или идентификатор или { или WHILE или RETURN");
                    }
                    break;
                }
                case 70: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.OPER){
                        resFile.println("goto L1");
                        resFile.println("L2:");
                        priv(5, new TokenType('P', EnumRules.LOOP.getValue(), EnumRules.LOOP.getIndex(), EnumRules.LOOP));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 71: {
                    if (parsingStack.peek().type == 'S' && parsingStack.peek().token == EnumSpecialWords.RETURN) {
                        sdvig();
                    }
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) pereh(72);
                    else if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER) pereh(74);
                    else if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL) pereh(76);
                    else {
                        return syntaxerror("идентификатор или число");
                    }
                    break;
                }
                case 72: {
                    if (parsingStack.peek().type == 'P' && parsingStack.peek().token == EnumRules.ZNACH) sdvig();
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON){
                        pereh(73);
                    }
                    else {
                        return syntaxerror(";");
                    }
                    break;
                }
                case 73: {
                    if (parsingStack.peek().type == 'R' && parsingStack.peek().token == EnumSpecialSymbols.SEMICOLON) priv(3,
                            new TokenType('P', EnumRules.OPER.getValue(), EnumRules.OPER.getIndex(), EnumRules.OPER));
                    else return conditionStack.peek();
                    break;
                }
                case 74: {
                    if (parsingStack.peek().type == 'I' && parsingStack.peek().token == EnumSpecialWords.IDENTIFIER){
                        int index = parsingStack.peek().index;
                        if(type.get(index).token == EnumSpecialWords.NO_TYPE){
                            return simanticTypeError(parsingStack.peek().znac);
                        }
                        poliz.add(parsingStack.peek().znac);
                        resFile.println("lload " + (1 + index * 2));
                        priv(1, new TokenType('P', EnumRules.ZNACH.getValue(), EnumRules.ZNACH.getIndex(), EnumRules.ZNACH));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 75: {
                    if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL){
                        String value = parsingStack.peek().znac;
                        long num;
                        if(value.startsWith("0x"))
                        {
                            num = Long.parseLong(value.substring(2), 16);
                        } else {
                            num = Long.parseLong(value);
                        }
                        poliz.add(String.valueOf(num));
                        resFile.println("ldc2_w " + num);
                        priv(1, new TokenType('P', EnumRules.ZNACH.getValue(), EnumRules.ZNACH.getIndex(), EnumRules.ZNACH));
                    }
                    else return conditionStack.peek();
                    break;
                }
                case 76: {
                    if (parsingStack.peek().type == 'L' && parsingStack.peek().token == EnumSpecialWords.LITERAL){
                        priv(1, new TokenType('P', EnumRules.ZNACH.getValue(), EnumRules.ZNACH.getIndex(), EnumRules.ZNACH));
                    }
                    else return conditionStack.peek();
                    break;
                }
            }
        }
        resFile.close();
        return -1;
    }
}