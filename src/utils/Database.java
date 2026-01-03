package utils;

import model.Relation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {

    private List<Relation> tables;
    private final Lecteur lecteur;

    public Database() {
        lecteur = new Lecteur();
        try {
            tables = lecteur.chargerData();
        }catch (Exception e){
            System.out.println("❌ Nisy olana teo amin'ny fiaingana." + e.getMessage());
        }
    }

    public void commit() throws IOException {
        lecteur.saveData(tables);
        lecteur.chargerData();
    }

    public void save() throws IOException{
        lecteur.saveData(tables);
    }

    public void afficherTables() {
        if (tables.isEmpty()) {
            System.out.println("❌ Mbola tsy misy table ao amin'ny base de données.");
            return;
        }

        System.out.println("📊 Tables de la base de données:");
        System.out.println("─".repeat(40));

        for (int i = 0; i < tables.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + tables.get(i).getNom());
        }

        System.out.println("─".repeat(40));
        System.out.println("Isany: " + tables.size() + " table(s)\n");
    }

    public void describe(String table){
        Relation r = getTableByName(table);
        System.out.println(r.toString());
    }

    public void creerTable(String nom, List<String> colonnes, List<Class<?>> domaines){
        Relation r = new Relation(nom, colonnes, domaines);
        tables.add(r);
    }

    public void insert(String nom, List<String> colonnes, List<String> valeurs) {
        Relation relation = getTableByName(nom);

        Map<String, Object> ligne = new HashMap<>();
        for (int i = 0; i < colonnes.size(); i++) {
            String col = colonnes.get(i);
            String val = valeurs.get(i);
            if (!relation.getColonnes().contains(col)) throw new IllegalArgumentException("❌ La colonne " + col + "n'existe pas.");

            int rang = relation.getColonnes().indexOf(col);
            Class<?> domaine = relation.getDomaines().get(rang);

            try {
                Object value = Convertisseur.castValeur(val, domaine);
                ligne.put(col, value);
            }catch (Exception e){
                throw new IllegalArgumentException("❌ Valeur invalide pour la colonne " + col + " : " + val);
            }
        }

        relation.ajouterLigne(ligne);
    }

    public Relation getTableByName(String nom){
        for (Relation r: tables){
            if (r.getNom().equals(nom)) return r;
        }
        throw new IllegalArgumentException("❌ Table " + nom + " tsy misy na tsy hita!");
    }

    public void select(String table, List<String> colonnes, String condition){
        Relation temp = new Relation(table, getTableByName(table).getColonnes(), getTableByName(table).getDomaines());
        temp.setLignes(getTableByName(table).getLignes());

        if (condition != null){
            if (!condition.isEmpty()) temp.selection(condition);
        }

        temp = temp.projection(colonnes);
        temp.afficher();
    }

    public void select(String table, String alias, List<String> autres, List<String> alias2, List<String> on, List<String> colonnes, String condition){
        Relation temp = new Relation(table, getTableByName(table).getColonnes(), getTableByName(table).getDomaines());
        temp.setLignes(getTableByName(table).getLignes());
        temp.setNom(alias != null ? alias : table);

        if (autres != null && !autres.isEmpty()) {
            for (int i = 0; i < autres.size(); i++) {
                Relation r2 = new Relation(alias2.get(i), getTableByName(autres.get(i)).getColonnes(), getTableByName(autres.get(i)).getDomaines());
                r2.setLignes(getTableByName(autres.get(i)).getLignes());

                String condition_join = null;
                if (on != null && i < on.size()) {
                    String joinCondition = on.get(i);
                    if (joinCondition != null && !joinCondition.isEmpty()) {
                        condition_join = joinCondition;
                    }
                }

                if (condition_join != null) {
                    temp = Relation.equijointure(temp, r2, condition_join);
                } else {
                    temp = temp.produitCartesien(r2);
                }
            }
        }

        if (condition != null && !condition.isEmpty()) {
            temp.selection(condition);
        }

        temp = temp.projection(colonnes);
        temp.afficher();
    }



    public void union(List<String> tables){
        List<Relation> all = new ArrayList<>();
        for (String table: tables){
            all.add(getTableByName(table));
        }

        Relation union = all.getFirst();
        for (int i = 1; i < all.size(); i++) {
            union = Relation.union(union, all.get(i));
        }

        union.afficher();
    }

    public void jointure(List<String> tables){
        List<Relation> all = new ArrayList<>();
        for (String table: tables){
            all.add(getTableByName(table));
        }

        Relation union = all.getFirst();
        for (int i = 1; i < all.size(); i++) {
            union = Relation.jointureNaturelle(union, all.get(i));
        }

        union.afficher();
    }

    public void intersection(List<String> tables){
        List<Relation> all = new ArrayList<>();
        for (String table: tables){
            all.add(getTableByName(table));
        }

        Relation inter = all.getFirst();
        for (int i = 1; i < all.size(); i++) {
            inter = inter.intersection(all.get(i));
        }

        inter.afficher();
    }

    public void difference(List<String> tables){
        List<Relation> all = new ArrayList<>();
        for (String table: tables){
            all.add(getTableByName(table));
        }

        Relation moins = all.getFirst();
        Relation principal = all.getLast();

        principal.difference(moins).afficher();
    }

    public void drop(String table){
        Relation r = getTableByName(table);
        tables.remove(r);
        lecteur.deleteTable(table);
    }

    public void delete(String table, String condition) throws IOException {
        Relation r = getTableByName(table);
        if (condition == null || condition.isEmpty()){
            r.getLignes().clear();
            lecteur.saveDataTable(r);
            return;
        }
        Relation select = new Relation(table, r.getColonnes(), r.getDomaines());
        select.setLignes(r.getLignes());
        select.selection(condition);

        for (Map<String, Object> ligne: select.getLignes()){
            r.supprimerLigne(ligne);
        }

        lecteur.saveDataTable(r);
    }
}
