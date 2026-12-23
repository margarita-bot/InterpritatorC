package ru.nosova.kurs.kurs_interpritator;

import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialSymbols;
import ru.nosova.kurs.kurs_interpritator.enums.EnumSpecialWords;
import ru.nosova.kurs.kurs_interpritator.tools.Errors;
import ru.nosova.kurs.kurs_interpritator.tools.TokenType;

import java.util.*;

public class Analyzer {
    private final List<String> literal = new ArrayList<>();
    private final List<String> identifier = new ArrayList<>();

    private final Queue<Map<String, Object>> result = new ArrayDeque<>();
    private final List<String> errors = new ArrayList<>();
    private int counter;

    public List<String> getIdentifier() {
        return identifier;
    }

    public List<String> analiz (List<String> file){
        StringBuilder tmp = new StringBuilder("");
        for(String str: file){
            counter = 0;
            while (counter < str.length()){
                char curr = str.charAt(counter);
                tmp.delete(0, tmp.length());

                if(Character.isWhitespace(curr)){
                    counter++;
                    continue;
                }

                if(isChar(curr)) {
                    while (counter < str.length() &&
                            (isChar(str.charAt(counter)) || isNum(str.charAt(counter)))) {
                        tmp.append(str.charAt(counter));
                        counter++;
                    }
                    counter--;
                    String word = tmp.toString();
                    EnumSpecialWords specialWord = EnumSpecialWords.fromString(word);
                    if (specialWord != null) {
                        result.add(Map.of(word, specialWord));
                    }else {
                        String id = word.length() > 15 ? word.substring(0, 15) : word;
                        result.add(Map.of(id, EnumSpecialWords.IDENTIFIER));
                        if(!identifier.contains(id)) identifier.add(id);
                    }
                }
                else if (curr == '0' && counter+1 < str.length()
                        && (str.charAt(counter+1) == 'x')) {
                    tmp.append("0x");
                    counter += 2;
                    while (counter < str.length() && isNum(str.charAt(counter))) {
                        tmp.append(str.charAt(counter));
                        counter++;
                    }

                    // Проверяем, что после числа нет недопустимых символов
                    if (tmp.length() == 2 ||
                            (counter < str.length() &&
                                    (isChar(str.charAt(counter)) || isNum(str.charAt(counter))))) {
                        errors.add(Errors.lexicalError(tmp.toString()));
                        return errors;
                    }

                    String hex = tmp.substring(2);

                    try {
                        long value = Long.parseLong(hex, 16);

                        if (value > 0xFFFFFFFFL) {
                            errors.add(Errors.lexicalError(tmp.toString()));
                            return errors;
                        }

                        String literalValue = tmp.toString();

                        result.add(Map.of(literalValue, EnumSpecialWords.LITERAL));

                        if (!literal.contains(literalValue)) {
                            literal.add(literalValue);
                        }

                    } catch (NumberFormatException e) {
                        errors.add(Errors.lexicalError(tmp.toString()));
                        return errors;
                    }

                    counter--;
                }
                else if(isNum(curr)){
                    while (counter < str.length() && isNum(str.charAt(counter))) {
                        tmp.append(str.charAt(counter));
                        counter++;
                    }
                    counter--;
                    result.add(Map.of(String.valueOf(tmp), EnumSpecialWords.LITERAL));
                    if(!literal.contains(String.valueOf(tmp))){
                        literal.add(String.valueOf(tmp));
                    }
                }
                else{
                    EnumSpecialSymbols symbols = EnumSpecialSymbols.fromString(String.valueOf(curr));
                    if (symbols != null){
                        if(counter + 1 < str.length()){
                            String par = str.substring(counter, counter+2);
                            EnumSpecialSymbols doubleSymbol = EnumSpecialSymbols.fromString(par);
                            if(doubleSymbol != null) {
                                if (par.equals("//")){
                                    break;
                                }
                                if(par.equals("--")){
                                    String eror = Errors.lexicalError(par);
                                    errors.add(eror);
                                    return errors;
                                }
                                result.add(Map.of(par, doubleSymbol));
                                counter++;
                            }else {
                                result.add(Map.of(String.valueOf(curr), symbols));
                            }
                        }else {
                            result.add(Map.of(String.valueOf(curr), symbols));
                        }
                    } else {
                        String eror = Errors.lexicalError(curr);
                        errors.add(eror);
                        return errors;
                    }
                }
                counter++;
            }
        }
        return errors;
    }

    private boolean isChar (char curr){
        return (curr >= 'a' && curr <= 'z') || (curr >= 'A' && curr <= 'Z');
    }

    private boolean isNum (char curr){
        return (curr >= '0' && curr <= '9') ||
                (curr >= 'a' && curr <= 'f');
    }

    public List<String> getLexicalTable(){
        List<String> output = new ArrayList<>();
        for(var map: result)
            output.add(map.toString());
        return output;
    }

    private int findID(List<String> current, String line) {
        for (int i = 0; i < current.size(); i++) {
            if (Objects.equals(current.get(i), line))
                return i;
        }
        return -1;
    }

    public List<TokenType> getTable() {
        List<TokenType> res_table = new ArrayList<>();
        for (var map : result) {
            String key = map.keySet().iterator().next();
            Object tk = map.values().iterator().next();
            int position;

            if (tk instanceof EnumSpecialWords) {
                EnumSpecialWords word = (EnumSpecialWords) tk;

                if (word == EnumSpecialWords.IDENTIFIER) {
                    position = findID(identifier, key);
                    res_table.add(new TokenType('I', key, position, word));
                } else if (word == EnumSpecialWords.LITERAL) {
                    position = findID(literal, key);
                    res_table.add(new TokenType('L', key, position, word));
                } else {
                    position = word.getIndex();
                    res_table.add(new TokenType('S', key, position, word));
                }

            } else if (tk instanceof EnumSpecialSymbols) {
                EnumSpecialSymbols symbol = (EnumSpecialSymbols) tk;
                position = symbol.getIndex();
                res_table.add(new TokenType('R', key, position, symbol));
            }
        }
        return res_table;
    }
}