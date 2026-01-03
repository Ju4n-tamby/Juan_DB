package utils;

import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.zip.DataFormatException;

public class AnalyseRequete {

    /// Termes en malgache
    private static final String AND = "sy";
    private static final String OR = "na";

    private static final List<String> CONJONCTIONS = List.of(AND, OR);
    private static final List<String> OPERATEURS = List.of("=", "<", ">", "<=", ">=", "!=");

    public static boolean parenthesesValides(String requete){
        int count = 0;
        for (char c: requete.toCharArray()){
            if (c == '(') count++;
            if (c == ')') count--;
            if (count < 0) return false;
        }

        return count == 0;
    }

    public static List<String> separerCondition(String requete){
        requete = requete.replace("(", " ( ").replace(")", " ) ");
        return Arrays.asList(requete.trim().split("\\s+"));
    }

    public static List<String> formaterCondition(List<String> conditions){
        List<String> sortie = new ArrayList<>();
        Vector<String> temp = new Vector<>();

        for (String mot : conditions){
            if (mot.equals("(")){
                temp.add(mot);
            } else if (mot.equals(")")) {
                String dernier = temp.lastElement();
                while (!dernier.equals("(")){
                    sortie.add(dernier);
                    temp.removeLast();
                    dernier = temp.lastElement();
                }
                temp.removeLast();
            } else if (CONJONCTIONS.contains(mot)){
                while (!temp.isEmpty() && !temp.lastElement().equals("(")){
                    sortie.add(temp.lastElement());
                    temp.removeLast();
                }
                temp.add(mot);
            } else if (OPERATEURS.contains(mot)){
                temp.add(mot);
            } else {
                sortie.add(mot);
            }
        }

        while (!temp.isEmpty()){
            sortie.add(temp.lastElement());
            temp.removeLast();
        }
        return sortie;
    }

    public static boolean ligneValide(Map<String, Object> ligne, List<String> conditions){
        Vector<Object> temp = new Vector<>();

        for (String mot : conditions){
            if (CONJONCTIONS.contains(mot)) {
                boolean b2 = (boolean) temp.lastElement();
                temp.removeLast();
                boolean b1 = (boolean) temp.lastElement();
                temp.removeLast();
                if (mot.equals(AND)) {
                    temp.add(b1 && b2);
                } else if (mot.equals(OR)) {
                    temp.add(b1 || b2);
                }
            } else if (OPERATEURS.contains(mot)) {
                Object o2 = temp.lastElement();
                temp.removeLast();
                Object o1 = temp.lastElement();
                temp.removeLast();
                temp.add(comparerObjets(o1, o2, mot));
            } else {
                temp.add(getValeur(mot, ligne));
            }
        }
        return temp.size() == 1 && (boolean) temp.lastElement();
    }

    public static boolean comparerObjets(Object o1, Object o2, String operateur){
        o1 = normaliserValeur(o1);
        o2 = normaliserValeur(o2);

        if (o1.getClass() != o2.getClass()){
            throw new IllegalArgumentException("Comparaison entre types différents : " + o1.getClass().getName() + ":" + o1.toString() + " et " + o2.getClass().getName() + ":" + o2.toString());
        }

        return switch (operateur){
            case "=" -> o1.equals(o2);
            case "!=" -> !o1.equals(o2);
            case "<" -> {
                if (o1 instanceof Double d1 && o2 instanceof Double d2) {
                    yield d1 < d2;
                } else if (o1 instanceof java.time.LocalDate date1 && o2 instanceof java.time.LocalDate date2) {
                    yield date1.isBefore(date2);
                } else {
                    throw new IllegalArgumentException("Opérateur '<' non supporté pour le type : " + o1.getClass().getName());
                }
            }
            case ">" -> {
                if (o1 instanceof Double d1 && o2 instanceof Double d2) {
                    yield d1 > d2;
                } else if (o1 instanceof java.time.LocalDate date1 && o2 instanceof java.time.LocalDate date2) {
                    yield date1.isAfter(date2);
                } else {
                    throw new IllegalArgumentException("Opérateur '>' non supporté pour le type : " + o1.getClass().getName());
                }
            }
            case "<=" -> {
                if (o1 instanceof Double d1 && o2 instanceof Double d2) {
                    yield d1 <= d2;
                } else if (o1 instanceof java.time.LocalDate date1 && o2 instanceof java.time.LocalDate date2) {
                    yield !date1.isAfter(date2);
                } else {
                    throw new IllegalArgumentException("Opérateur '<=' non supporté pour le type : " + o1.getClass().getName());
                }
            }
            case ">=" -> {
                if (o1 instanceof Double d1 && o2 instanceof Double d2) {
                    yield d1 >= d2;
                } else if (o1 instanceof java.time.LocalDate date1 && o2 instanceof java.time.LocalDate date2) {
                    yield !date1.isBefore(date2);
                } else {
                    throw new IllegalArgumentException("Opérateur '>=' non supporté pour le type : " + o1.getClass().getName());
                }
            }
            default -> throw new IllegalArgumentException("Opérateur inconnu : " + operateur);
        };
    }

    public static Object normaliserValeur(Object o){
        return switch (o) {
            case Integer i -> i.doubleValue();
            case Double v -> o;
            case java.time.LocalDate localDate -> o;
            case Boolean b -> o;
            case String s -> o;
            default -> throw new IllegalArgumentException("Type de donnée non supporté : " + o.getClass().getName());
        };
    }

    public static Object getValeur(String mot, Map<String, Object> ligne){
        if (ligne.containsKey(mot)){
            return ligne.get(mot);
        }

        try {
            return Integer.parseInt(mot);
        } catch (NumberFormatException ignored) {
        }

        try {
            return java.time.LocalDate.parse(mot);
        } catch (DateTimeParseException ignored) {
        }

        try {
            return Double.parseDouble(mot);
        } catch (NumberFormatException ignored) {
        }

        if (mot.equalsIgnoreCase("true")) {
            return true;
        } else if (mot.equalsIgnoreCase("false")) {
            return false;
        }

        return mot.replaceAll("^\"|\"$", ""); // Enlever les guillemets si présents
    }
}
