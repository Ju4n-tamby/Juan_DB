package utils;

import java.time.LocalDate;
import java.sql.Date;
import java.util.List;
import java.util.Map;

public class Convertisseur {

    public static Class<?> stringToClass(String classe){
        return switch (classe.toUpperCase()){
            case "INT", "INTEGER" -> Integer.class;
            case "DOUBLE" -> Double.class;
            case "STRING" -> String.class;
            case "BOOLEAN" -> Boolean.class;
            case "LOCALDATE", "DATE" -> LocalDate.class;
            default -> throw new IllegalArgumentException("Type non reconnu: " + classe.toUpperCase());
        };
    }

    public static Object castValeur(String valeur, Class<?> domaine){
        valeur = valeur.trim();

        if (valeur.startsWith("'") && valeur.endsWith("'")){
            valeur = valeur.substring(1, valeur.length() - 1);
        }

        if (valeur.isEmpty() || valeur.equals("NULL")) return null;

        if (domaine == Integer.class) return Integer.parseInt(valeur);
        if (domaine == LocalDate.class) return Date.valueOf(valeur).toLocalDate();
        if (domaine == Double.class) return Double.parseDouble(valeur);
        if (domaine == Boolean.class) return Boolean.parseBoolean(valeur);
        return valeur;
    }

    public static String convertionLigne(Map<String, Object> ligne, List<String> colonnes){
        StringBuilder sb = new StringBuilder();
        for (String col: colonnes){
            Object val = ligne.get(col);
            if (val == null){
                sb.append("NULL");
            }else if (val instanceof String){
                sb.append("'").append(val).append("'");
            }else{
                sb.append(val);
            }
            sb.append(", ");
        }
        if (sb.length() >= 2){
            sb.setLength(sb.length() - 2);
        }
        return sb.toString();
    }
}
