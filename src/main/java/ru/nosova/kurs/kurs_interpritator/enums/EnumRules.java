package ru.nosova.kurs.kurs_interpritator.enums;

public enum EnumRules {
    PROGRAMMA(0, "programma"),
    SPISOPER(1, "spis_oper"),
    OPER(2, "oper"),
    SPISPEREM(3, "spis_perem"),
    EXPRESSION(4, "expression"),
    ARIFOPER(5, "arif_oper"),
    LOOP(6, "loop"),
    LOG(7, "log_expr"),
    LOGILI(8, "log_ili"),
    LOGI(9, "log_i"),
    LOGNE(10, "log_ne"),
    YSLOVIE(11, "yslovie"),
    OPERSRAV(12, "oper_srav"),
    ZNACH(13, "znac");

    private final int index;
    private final String value;

    EnumRules(int index, String value) {
        this.index = index;
        this.value = value;
    }

    public int getIndex() {
        return index;
    }

    public String getValue() {
        return value;
    }

    public static EnumRules fromNumber(int index) {
        for (EnumRules rule : values()) {
            if (rule.index == index) {
                return rule;
            }
        }
        throw new IllegalArgumentException("Нет правила на позиции: " + index);
    }
}
