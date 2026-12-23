package ru.nosova.kurs.kurs_interpritator.tools;

public class Errors {
    public static String lexicalError(char symbol) {
        return "Ошибка лексического анализа. Неизвестный символ: '{ " + symbol + " }";
    }
    public static String lexicalError(String symbol) {
        return "Ошибка лексического анализа. Неизвестный символ: { " + symbol + " }";
    }

    public static String syntaxError(String expectation, TokenType entrance){
        String vxod = entrance.znac;
        return "Ошибка синтаксического анализа. Ожидалось: " + expectation + " на входе: " + vxod;
    }
    public static String simanticTypeError(String id){
        return "Ошибка семантического анализа. Переменная: " + id + " не объявлена";
    }
    public static String simanticError(String id){
        return "Ошибка семантического анализа. Переменная: " + id + " уже объявлена";
    }
    public static String simanticValError(String id){
        return "Ошибка семантического анализа. Переменная: " + id + " не проиницилизированна";
    }
}
