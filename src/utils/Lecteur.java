package utils;

import model.Relation;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lecteur {
    public final String folder = "data";

    public Lecteur(){
        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public void saveData(List<Relation> tables) throws IOException {
        for (Relation table: tables){
            saveInfoTable(table);
            saveDataTable(table);
        }
    }

    public void saveInfoTable(Relation table) throws IOException{
        File fichier = new File(folder + "/" + table.getNom() + ".meta");

        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            writer.println(table.getNom());
            for (int i = 0; i < table.getColonnes().size(); i++) {
                writer.println(table.getColonnes().get(i) + ":"
                        + table.getDomaines().get(i).getSimpleName());
            }
        }
    }

    public void saveDataTable(Relation table) throws IOException{
        File fichier = new File(folder + "/" + table.getNom() + ".csv");
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            for (int i = 0; i < table.getColonnes().size(); i++) {
                writer.print(table.getColonnes().get(i));
                if (i < table.getColonnes().size() - 1) {
                    writer.print(",");
                }
            }
            writer.println();

            for (Map<String, Object> ligne : table.getLignes()) {
                String ligneStr = Convertisseur.convertionLigne(ligne, table.getColonnes());
                writer.print(ligneStr);
                writer.println();
            }
        }
    }

    public List<Relation> chargerData() throws IOException{
        List<Relation> tables = new ArrayList<>();
        File dir = new File(folder);
        if (!dir.exists()){
            return tables;
        }

        File[] files = dir.listFiles();
        if (files == null){
            return tables;
        }

        for (File file: files){
            if (file.getName().endsWith(".meta")){
                String nom = file.getName().replace(".meta", "");
                tables.add(chargerTable(nom));
            }
        }
        return tables;
    }

    public Relation chargerTable(String nom) throws IOException{
        File info = new File(folder + "/" + nom + ".meta");
        File data = new File(folder+ "/" + nom + ".csv");

        List<String> colonnes = new ArrayList<>();
        List<Class<?>> domaines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(info))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length < 2) {
                    System.err.println("❌ Format invalide dans " + nom + ".meta : " + line);
                    continue;
                }
                colonnes.add(parts[0]);
                domaines.add(Convertisseur.stringToClass(parts[1]));
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur lecture " + nom + ".meta : " + e.getMessage());
            throw e;
        }

        Relation relation = new Relation(nom, colonnes, domaines);

        try (BufferedReader reader = new BufferedReader(new FileReader(data))) {
            reader.readLine();
            String line;
            int lineNumber = 2;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] values = line.split(",");
                    Map<String, Object> lineData = new HashMap<>();
                    for (int i = 0; i < values.length; i++) {
                        lineData.put(colonnes.get(i),
                                Convertisseur.castValeur(values[i], domaines.get(i)));
                    }
                    relation.ajouterLigne(lineData);
                } catch (Exception e) {
                    System.err.println("❌ Erreur ligne " + lineNumber + " de " + nom + ".csv : " + e.getMessage());
                }
                lineNumber++;
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur lecture " + nom + ".csv : " + e.getMessage());
            throw e;
        }

        return relation;
    }

    public void deleteTable(String nom){
        File info = new File(folder + "/" + nom + ".meta");
        File data = new File(folder+ "/" + nom + ".csv");

        if (info.exists()){
            info.delete();
        }

        if (data.exists()){
            data.delete();
        }
    }
}
