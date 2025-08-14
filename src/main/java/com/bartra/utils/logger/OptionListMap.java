package com.bartra.utils.logger;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;

public class OptionListMap {
    private final Map<Integer, String> options = new LinkedHashMap<>();
    private Integer selectedId = null;
    private static final Scanner scanner = new Scanner(System.in);

    public static OptionListMap create() {
        return new OptionListMap();
    }

    public OptionListMap put(int id, String text) {
        options.put(id, text);
        return this;
    }

    public void select(int id) {
        if (options.containsKey(id)) {
            this.selectedId = id;
        } else {
            this.selectedId = null;
            throw new IllegalArgumentException("No fue encontrado un identificador " + id + "entre las opciones.");
        }
    }

    public String buildMenu() {
        StringJoiner sj = new StringJoiner(System.lineSeparator());
        for (Map.Entry<Integer, String> entry : options.entrySet()) {
            sj.add("(" + ((entry.getKey()>0) ? entry.getKey() : "→") + ") " + entry.getValue());
        }
        return sj.toString();
    }

    public void replaceValueFromKey(int key, String value) {
        for (Map.Entry<Integer, String> entry : options.entrySet()) {
            if (entry.getKey() == key) {
                options.replace(key, value);
                break;
            }
        }
    }
    public void printBuildMenu() {
        System.out.println(buildMenu());
    }

    public boolean isValidId(int id) {
        try {
            this.select(id);
        } catch (IllegalArgumentException e) {
            System.out.println("Opción inválida: " + e.getMessage());
            return false;
            // puedes pedir al usuario que intente de nuevo o asignar una opción por defecto
        }
        return true;
    }

    public boolean is(int id) {
        return id == this.selectedId;
    }

    public Integer getSelectedId() {
        return selectedId;
    }

    public Scanner getInput() {
        return scanner;
    }

    public void restartCurrentChoose() {
        selectedId = null;
    }

    public static void header(String text, int gain) {
        String repeat = "=".repeat(text.length() + gain * 2);
        System.out.printf("%s\n|%s|\n%s\n", repeat, " ".repeat(gain-1) + text + " ".repeat(gain-1), repeat);
    }
}