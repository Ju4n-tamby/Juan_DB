package listener;

import utils.AnalyseRequete;
import utils.Convertisseur;
import utils.Database;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CommandeListener {

    private Database db;

    public CommandeListener() {
        this.db = new Database();
    }

    public Database getDb() {
        return db;
    }

    public void executeCommand(String input) {
        String cmd = input.trim().toUpperCase();
        if (cmd.equals("COMMIT")){
            try {
                db.commit();
                System.out.println("✅ Vita");
                return;
            }catch (Exception e){
                throw new IllegalArgumentException("Tsy tontosa ny fangatahanao !\nAntony: " + e.getMessage());
            }
        }

        if (cmd.equals("ASEHOY DAHOLO")){
            db.afficherTables();
            return;
        }

        if (cmd.startsWith("MAMORONA TABLE ")){
            String demande = input.substring(15).trim();
            gererCreation(demande);
            return;
        }

        if (cmd.startsWith("AMPIDIRO ANATY ")){
            String demande = input.substring(15).trim();
            gererInsert(demande);
            return;
        }

        if (cmd.startsWith("AZAVAO ")){
            String table = input.substring(7).trim();
            db.describe(table);
            return;
        }

        if (cmd.startsWith("JEREO IZAY MITOVY AO ")){
            String requete = input.substring(21).trim();
            String[] parts = requete.split(" (?i)SY ");
            List<String> tables = List.of(parts);
            db.intersection(tables);
            return;
        }

        if (cmd.startsWith("ALAIVO ")) {
            String requete = input.substring(7).trim();
            gererSelect(requete);
            return;
        }

        if (cmd.startsWith("ATAMBARO ")) {
            String requete = input.substring(9).trim();
            String[] parts = requete.split(" (?i)SY ");
            List<String> tables = List.of(parts);
            db.union(tables);
            return;
        }

        if (cmd.startsWith("AMPIFANDRAISO ")) {
            String requete = input.substring(14).trim();
            String[] parts = requete.split(" (?i)SY ");
            List<String> tables = List.of(parts);
            db.jointure(tables);
            return;
        }

        if (cmd.startsWith("ANESORY ")){
            String requete = input.substring(8).trim();
            String[] parts = requete.split(" (?i)I ", 2);
            List<String> tables = List.of(parts);
            db.difference(tables);
            return;
        }

        if (cmd.startsWith("ASORY ANATY ")){
            String demande = input.substring(12).trim();
            gererDelete(demande);
            return;
        }

        if (cmd.startsWith("FAFAO ")){
            String demande = input.substring(6).trim();
            db.drop(demande);
            System.out.println("✅ Table " + demande + " voafafa.");
            return;
        }

        throw new IllegalArgumentException("Tsy mazava ny fangatahanao.");
    }

    public void gererDelete(String demande){
        if (!AnalyseRequete.parenthesesValides(demande))
            throw new IllegalArgumentException("Tsy ampy fononteny ilay fangatahana!");

        String[] parts = demande.split("(?i)REHEFA", 2);
        String nom = parts[0].trim();
        String condition = parts.length == 2 ? parts[1].trim() : null;

        try {
            db.delete(nom, condition);
            System.out.println("✅ Données voafafa.");
        } catch (Exception e) {
            throw new IllegalArgumentException("Tsy tontosa ny fangatahanao !\nAntony: " + e.getMessage());
        }
    }

    public void gererCreation(String demande){
        if (!demande.contains("(") || !demande.contains(")"))
            throw new IllegalArgumentException("Tsy ampy fononteny ilay fangatahana!");

        String nom = demande.substring(0, demande.indexOf("(")).trim();
        List<String> colonnes = new ArrayList<>();
        List<Class<?>> domaines = new ArrayList<>();

        String cols = demande.substring(demande.indexOf("(") + 1, demande.indexOf(")")).trim();
        String[] colonnesStr = cols.split(",");
        for (String colonne: colonnesStr){
            String[] parts = colonne.trim().split("\\s+");
            if (parts.length != 2) throw new IllegalArgumentException("diso fanoratra: " + colonne);

            colonnes.add(parts[0]);
            domaines.add(Convertisseur.stringToClass(parts[1]));
        }
        try {
            db.creerTable(nom, colonnes, domaines);
            System.out.println("✅ " + nom + " voaforona.");
        }catch (Exception e){
            throw new IllegalArgumentException("Tsy tontosa ny fangatahanao !\nAntony: " + e.getMessage());
        }
    }

    public void gererInsert(String demande) {
        if (!AnalyseRequete.parenthesesValides(demande))
            throw new IllegalArgumentException("Tsy ampy fononteny ilay fangatahana!");

        int parenthese1 = demande.indexOf("(");
        String nom = demande.substring(0, parenthese1).trim();

        // 2️⃣ Colonnes (première parenthèse)
        int firstClose = demande.indexOf(")", parenthese1);
        String colonnesStr = demande.substring(parenthese1 + 1, firstClose).trim();

        // 3️⃣ Values (deuxième parenthèse)
        int secondParen = demande.indexOf("(", firstClose);
        int secondClose = demande.indexOf(")", secondParen);
        String valuesStr = demande.substring(secondParen + 1, secondClose).trim();

        // Découpage
        String[] colonnes = colonnesStr.split(",");
        String[] valeurs = valuesStr.split(",");

        if (colonnes.length != valeurs.length)
            throw new IllegalArgumentException("Tsy mitovy ny isan'ny colonnes sy valeurs");

        List<String> cols = new ArrayList<>();
        List<String> vals = new ArrayList<>(List.of(valeurs));

        for (String c : colonnes)
            cols.add(c.trim());

        // Insertion
        try {
            db.insert(nom, cols, vals);
            System.out.println("✅ Données nampidirina.");
        } catch (Exception e) {
            throw new IllegalArgumentException("Tsy tontosa ny fangatahanao !\nAntony: " + e.getMessage());
        }
    }

    public void gererSelectSansJoin(String requete){
        if (!AnalyseRequete.parenthesesValides(requete))
            throw new IllegalArgumentException("Tsy ampy fononteny ilay fangatahana!");

        String[] parts = requete.split("(?i)ANATY", 2);
        if (parts.length < 2)
            throw new IllegalArgumentException("Tsy feno ilay fangatahana!");

        String colonnesStr = parts[0].trim();
        String autre = parts[1].trim();

        parts = autre.split("(?i)REHEFA", 2);
        String table = parts[0].replace("\\s+", "").trim();
        String condition = parts.length == 2? parts[1].trim(): null;

        List<String> colonnes = new ArrayList<>();
        if (!colonnesStr.equals("*")){
            String[] cols = colonnesStr.split(",");
            colonnes.addAll(List.of(cols));
        }

        db.select(table, colonnes, condition);
    }

    public void gererSelect(String requete) {

        if (!AnalyseRequete.parenthesesValides(requete))
            throw new IllegalArgumentException("Tsy ampy fononteny ilay fangatahana!");

        String[] parts = requete.split("(?i)ANATY", 2);
        if (parts.length < 2)
            throw new IllegalArgumentException("Tsy feno ilay fangatahana!");

        String colonnesStr = parts[0].trim();
        String reste = parts[1].trim();

        parts = reste.split("(?i)REHEFA", 2);
        String fromPart = parts[0].trim();
        String conditions = parts.length == 2 ? parts[1].trim() : null;

        List<String> colonnes = new ArrayList<>();
        if (!colonnesStr.equals("*")) {
            for (String c : colonnesStr.split(",")) {
                colonnes.add(c.trim());
            }
        }

        String table = null;
        String alias1 = null;
        List<String> jointures = new ArrayList<>();
        List<String> alias2List = new ArrayList<>();
        List<String> conditionsJointure = new ArrayList<>();

        String[] joinParts = fromPart.split("(?i)MIAMPY");

        if (joinParts.length > 1) {
            String[] t1 = joinParts[0].trim().split("\\s+");
            table = t1[0];
            alias1 = t1.length > 1 ? t1[t1.length - 1] : table;

            for (int i = 1; i < joinParts.length; i++) {
                String joinPart = joinParts[i].trim();
                String condJoin = null;

                if (joinPart.toUpperCase().contains("RAHA")) {
                    String[] onSplit = joinPart.split("(?i)RAHA", 2);
                    joinPart = onSplit[0].trim();
                    condJoin = onSplit[1].trim();
                }

                String[] t2 = joinPart.split("\\s+");
                String tableJoin = t2[0];
                String aliasJoin = t2.length > 1 ? t2[t2.length - 1] : tableJoin;

                jointures.add(tableJoin);
                alias2List.add(aliasJoin);
                conditionsJointure.add(condJoin);
            }
        } else {
            String[] t = fromPart.split("\\s+");
            table = t[0];
            alias1 = t.length > 1 ? t[t.length - 1] : null;
        }

        db.select(table, alias1, jointures, alias2List, conditionsJointure, colonnes, conditions);
    }


}