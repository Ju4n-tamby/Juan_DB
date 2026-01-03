package model;

import utils.AnalyseRequete;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Relation {

    private String nom;
    private List<String> colonnes;
    private List<Class<?>> domaines;
    private List<Map<String, Object>> lignes;

    public Relation(String nom, List<String> colonnes, List<Class<?>> domaines) {
        if (colonnes.size() != domaines.size()) {
            throw new IllegalArgumentException("Colonnes et domaines incompatibles");
        }
        this.nom = nom;
        this.colonnes = new ArrayList<>(colonnes);
        this.domaines = new ArrayList<>(domaines);
        this.lignes = new ArrayList<>();
    }

    public Relation(String nom) {
        this.nom = nom;
        this.colonnes = new ArrayList<>();
        this.domaines = new ArrayList<>();
        this.lignes = new ArrayList<>();
    }

    /// Supprimer ligne
    public void supprimerLigne(Map<String, Object> ligne){
        lignes.remove(ligne);
    }

    /// Produit cartésien
    public Relation produitCartesien(Relation autre){
        List<String> allColonnes = new ArrayList<>();
        for (String col : this.colonnes){
            allColonnes.add(col.contains(".") ? col : this.nom + "." + col);
        }
        for (String col : autre.colonnes){
            allColonnes.add(col.contains(".") ? col : autre.nom + "." + col);
        }
        List<Class<?>> allDomaines = new ArrayList<>(this.domaines);
        allDomaines.addAll(autre.domaines);

        Relation produit = new Relation(this.nom + "_X_" + autre.nom, allColonnes, allDomaines);

        for (Map<String, Object> ligne1: this.lignes){
            for (Map<String, Object> ligne2: autre.lignes){
                Map<String, Object> nouvelleLigne = new HashMap<>();
                for (String col : this.colonnes){
                    String clePrefixee = col.contains(".") ? col : this.nom + "." + col;
                    nouvelleLigne.put(clePrefixee, ligne1.get(col));
                }
                for (String col : autre.colonnes){
                    String clePrefixee = col.contains(".") ? col : autre.nom + "." + col;
                    nouvelleLigne.put(clePrefixee, ligne2.get(col));
                }
                produit.ajouterLigne(nouvelleLigne);
            }
        }
        return produit;
    }


    /// Methode union
    public static Relation union(Relation r1, Relation r2){
        List<String> allColonnes = new ArrayList<>(r1.colonnes);
        List<Class<?>> allDomaines = new ArrayList<>(r1.domaines);
        for (String col : r2.colonnes){
            if (!allColonnes.contains(col)){
                allColonnes.add(col);
                allDomaines.add(r2.domaines.get(r2.colonnes.indexOf(col)));
            }
        }

        Relation uni = new Relation(r1.nom + "_UNION_" + r2.nom, allColonnes, allDomaines);
        List<Map<String, Object>> allLignes = new ArrayList<>(r1.lignes);
        allLignes.addAll(r2.lignes);

        for (Map<String, Object> ligne: allLignes){
            Map<String, Object> row = new HashMap<>();
            for (String col : uni.colonnes){
                row.put(col, ligne.get(col));
            }
            uni.ajouterLigne(row);
        }
        return uni;
    }

    /// Methode intersection
    public void verifierCompatibilite(Relation autre) {
        if (autre == null) {
            throw new IllegalArgumentException("Relation ne peut pas être null");
        }

        if (colonnes.size() != autre.colonnes.size()) {
            throw new IllegalArgumentException("Relations incompatibles");
        }

        for (int i = 0; i < colonnes.size(); i++) {
            String col = colonnes.get(i);
            if (!autre.colonnes.contains(col)) {
                throw new IllegalArgumentException("Relations incompatibles");
            }

            Class<?> thisType = domaines.get(i);
            Class<?> otherType = autre.domaines.get(autre.colonnes.indexOf(col));

            if (!thisType.equals(otherType)) {
                throw new IllegalArgumentException("Relations incompatibles");
            }
        }
    }

    public Relation intersection(Relation autre) {
        verifierCompatibilite(autre);

        Relation inter = new Relation(nom + "_INTER_" + autre.nom, colonnes, domaines);
        for (Map<String, Object> ligne : lignes) {
            if (autre.lignes.contains(ligne)) {
                inter.ajouterLigne(new HashMap<>(ligne));
            }
        }
        return inter;
    }

    /// Methode difference
    public Relation difference(Relation autre) {
        verifierCompatibilite(autre);

        Relation diff = new Relation(nom + "_DIFF_" + autre.nom, colonnes, domaines);
        for (Map<String, Object> ligne : lignes) {
            if (!autre.lignes.contains(ligne)) {
                diff.ajouterLigne(new HashMap<>(ligne));
            }
        }
        return diff;
    }

    /// Methode projection
    public Relation projection(List<String> colonnes) {
        if (colonnes.isEmpty()) {
            Relation proj = new Relation(nom + "_PROJ_tout", this.colonnes, this.domaines);
            proj.lignes = new ArrayList<>(this.lignes);
            return proj;
        }

        Relation proj = new Relation(nom + "_PROJ");
        proj.setColonnes(colonnes);
        List<Class<?>> domainesProj = new ArrayList<>();
        for (String col : colonnes) {
            if (!this.colonnes.contains(col)) {
                throw new IllegalArgumentException("Colonne " + col + " inexistante");
            }
            domainesProj.add(domaines.get(this.colonnes.indexOf(col)));
        }
        proj.setDomaines(domainesProj);
        for (Map<String, Object> ligne : lignes) {
            Map<String, Object> nouveau = new HashMap<>();
            for (String col : colonnes) {
                nouveau.put(col, ligne.get(col));
            }
            proj.ajouterLigne(nouveau);
        }
        return proj;
    }

    /// Methode selection
    public void selection(String requete) {
        List<String> conditions = AnalyseRequete.separerCondition(requete);
        conditions = AnalyseRequete.formaterCondition(conditions);

        Relation sel = new Relation(nom + "_SEL", colonnes, domaines);
        for (Map<String, Object> ligne : lignes) {
            if (AnalyseRequete.ligneValide(ligne, conditions)) {
                sel.ajouterLigne(new HashMap<>(ligne));
            }
        }

        this.lignes = sel.lignes;
    }

    /// Methode Jointure Naturelle
    public static Relation jointureNaturelle(Relation r1, Relation r2) {
        List<String> colonnesCommunes = new ArrayList<>();
        for (String col : r1.colonnes) {
            if (r2.colonnes.contains(col)) {
                colonnesCommunes.add(col);
            }
        }

        Relation produit = r1.produitCartesien(r2);
        StringBuilder condition = new StringBuilder();
        for (String col : colonnesCommunes) {
            if (!condition.isEmpty()) {
                condition.append(" sy ");
            }
            String col1 = r1.colonnes.contains(col) && !col.contains(".") ? r1.nom + "." + col : col;
            String col2 = r2.colonnes.contains(col) && !col.contains(".") ? r2.nom + "." + col : col;
            condition.append(col1).append(" = ").append(col2);
        }

        produit.selection(condition.toString());
        produit.setNom(r1.nom + "_JOIN_" + r2.nom);

        List<String> nouvellesColonnes = new ArrayList<>(produit.colonnes);
        List<Class<?>> nouveauxDomaines = new ArrayList<>(produit.domaines);
        for (String col : colonnesCommunes) {
            String colARetirer = r2.nom + "." + col;
            int index = nouvellesColonnes.indexOf(colARetirer);
            if (index != -1) {
                nouvellesColonnes.remove(index);
                nouveauxDomaines.remove(index);
            }
        }
        produit.setColonnes(nouvellesColonnes);
        produit.setDomaines(nouveauxDomaines);

        return produit;
    }


    /// Methode Jointure
    public static Relation equijointure(Relation r1, Relation r2, String requete) {
        Relation produit = r1.produitCartesien(r2);
        produit.selection(requete);
        produit.setNom(r1.nom + "_JOIN_" + r2.nom);
        return produit;
    }

    /// Suppression avec condition
    public void supprimer(String condition){
        if (condition.isEmpty()){
            lignes.clear();
            return;
        }

        Relation temp = new Relation(nom, colonnes, domaines);
        temp.setLignes(new ArrayList<>(lignes));
        temp.selection(condition);

        Relation retour  = this.difference(temp);
        this.setLignes(retour.lignes);
    }

    /// Affichage
    public void afficher(){
        if (colonnes.isEmpty()) {
            System.out.println("Relation vide");
            return;
        }

        if (lignes.isEmpty()) {
            System.out.println("Aucune ligne trouvée.");
            return;
        }

        // Calculer les largeurs des colonnes
        int[] largeurs = new int[colonnes.size()];
        for (int i = 0; i < colonnes.size(); i++) {
            largeurs[i] = colonnes.get(i).length();
        }

        for (Map<String, Object> ligne : lignes) {
            for (int i = 0; i < colonnes.size(); i++) {
                String affichage = ligne.get(colonnes.get(i)) != null ?
                        ligne.get(colonnes.get(i)).toString() : "NULL";
                largeurs[i] = Math.max(largeurs[i], affichage.length());
            }
        }

        // Afficher tableau
        String sep = "+" + String.join("", java.util.stream.IntStream.range(0, colonnes.size())
                .mapToObj(i -> "-".repeat(largeurs[i] + 2)).toArray(String[]::new)) + "+";

        System.out.println(sep);
        System.out.print("|");
        for (int i = 0; i < colonnes.size(); i++) {
            System.out.print(" " + String.format("%-" + largeurs[i] + "s", colonnes.get(i)) + " |");
        }
        System.out.println("\n" + sep);

        for (Map<String, Object> ligne : lignes) {
            System.out.print("|");
            for (int i = 0; i < colonnes.size(); i++) {
                String val = ligne.get(colonnes.get(i)) != null ?
                        ligne.get(colonnes.get(i)).toString() : "NULL";
                System.out.print(" " + String.format("%-" + largeurs[i] + "s", val) + " |");
            }
            System.out.println();
        }
        System.out.println(sep);
        System.out.println("Hita: " + lignes.size());
    }


    @Override
    public String toString() {
        if (colonnes.isEmpty()) {
            return "Structure de la relation vide";
        }

        String[] headers = {"Colonne", "Type"};
        int[] widths = {
                headers[0].length(),
                headers[1].length()
        };

        for (int i = 0; i < colonnes.size(); i++) {
            widths[0] = Math.max(widths[0], colonnes.get(i).length());
            widths[1] = Math.max(widths[1], domaines.get(i).getSimpleName().length());
        }

        String sep = "+"
                + "-".repeat(widths[0] + 2) + "+"
                + "-".repeat(widths[1] + 2) + "+\n";

        StringBuilder sb = new StringBuilder();

        sb.append("Structure de la relation : ").append(nom).append("\n");
        sb.append(sep);

        sb.append(String.format("| %-" + widths[0] + "s ", headers[0]))
                .append(String.format("| %-" + widths[1] + "s |\n", headers[1]));

        sb.append(sep);

        for (int i = 0; i < colonnes.size(); i++) {
            sb.append(String.format("| %-" + widths[0] + "s ", colonnes.get(i)))
                    .append(String.format("| %-" + widths[1] + "s |\n",
                            domaines.get(i).getSimpleName()));
        }
        sb.append(sep);
        sb.append(colonnes.size()).append(" colonnes\n");
        return sb.toString();
    }


    /// Methode ajouterLigne
    public void ajouterLigne(Map<String, Object> ligne){
        validateRow(ligne);
        lignes.add(ligne);
    }

    private void validateRow(Map<String, Object> ligne) {
        for (int i = 0; i < colonnes.size(); i++) {
            String column = colonnes.get(i);
            Class<?> type = domaines.get(i);
            Object value = ligne.get(column);

            if (value != null && !type.isInstance(value)) {
                throw new IllegalArgumentException("Type incorrect pour la colonne " + column);
            }
        }
    }

    public List<Class<?>> getDomaines() {
        return domaines;
    }

    public List<Map<String, Object>> getLignes() {
        return lignes;
    }

    public List<String> getColonnes() {
        return colonnes;
    }

    public String getNom() {
        return nom;
    }

    public void setColonnes(List<String> colonnes) {
        this.colonnes = colonnes;
    }

    public void setDomaines(List<Class<?>> domaines) {
        this.domaines = domaines;
    }

    public void setLignes(List<Map<String, Object>> lignes) {
        this.lignes = lignes;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    /// Fusion colonnes et domaines
    public Map<String , Class<?>> fusionColonnesDomaines() {
        Map<String, Class<?>> fusion = new HashMap<>();
        for (int i = 0; i < colonnes.size(); i++) {
            fusion.put(colonnes.get(i), domaines.get(i));
        }
        return fusion;
    }
}
