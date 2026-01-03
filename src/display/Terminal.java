package display;

import listener.CommandeListener;
import utils.Database;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Terminal {
    private final Scanner scanner;
    private CommandeListener commandeListener;

    public Terminal(){
        this.scanner = new Scanner(System.in);
    }

    public void run(){
        printWelcomeHeader();
        printWelcomeMessage();

        commandeListener = new CommandeListener();

        while (true){
            System.out.print("\n🗄️ Juan_DB> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("veloma") || input.equalsIgnoreCase("sura")) {
                try {
                    commandeListener.getDb().save();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                printGoodbye();
                break;
            }
            else if (input.equalsIgnoreCase("fanampiana")) {
                printInstructions();
            } else {
                try {
                    if (input.isEmpty()) continue;
                    System.out.print("\n");
                    commandeListener.executeCommand(input);
                }catch (Exception e){
                    System.err.println("⚠️ Tandremo: " + e.getMessage());
                }
            }
        }
    }

    private void printWelcomeHeader(){
        System.out.println("\n");
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                     🚀 Juan_DB 🚀                         ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
    }

    private void printWelcomeMessage(){
        System.out.println("\n📌 Miarahaba anao tompoko!");
        System.out.println("   Tongasoa eto amin'ny Juan_DB, enga anie mba ho tontosa ny fangatahanao.\n");
    }

    private void printInstructions(){
        System.out.println("\n📘 AIDE – COMMANDES DISPONIBLES");
        System.out.println("═".repeat(65));

        System.out.println("\n🧩 COMMANDES SYSTÈME");
        System.out.println("  COMMIT");
        System.out.println("     ➜ Sauvegarde les modifications en mémoire");
        System.out.println("     Ex: COMMIT");

        System.out.println("  ASEHOY DAHOLO");
        System.out.println("     ➜ Affiche toutes les tables existantes");

        System.out.println("\n🗂️ GESTION DES TABLES");
        System.out.println("  MAMORONA TABLE nom(col type, col type, ...)");
        System.out.println("     ➜ Crée une nouvelle table");
        System.out.println("     Ex: MAMORONA TABLE Mpianatra(id INT, nom STRING)");

        System.out.println("  AZAVAO nomTable");
        System.out.println("     ➜ Décrit la structure d’une table");
        System.out.println("     Ex: AZAVAO Mpianatra");

        System.out.println("\n✍️ INSERTION DE DONNÉES");
        System.out.println("  AMPIDIRO ANATY table(col1, col2, ...) (val1, val2, ...)");
        System.out.println("     ➜ Insère des données dans une table");
        System.out.println("     Ex: AMPIDIRO ANATY Mpianatra(id, nom) (1, Juan)");

        System.out.println("\n🔍 SÉLECTION (SELECT)");
        System.out.println("  ALAIVO colonnes ANATY table");
        System.out.println("     ➜ Sélection simple");
        System.out.println("     Ex: ALAIVO * ANATY Mpianatra");

        System.out.println("  ALAIVO colonnes ANATY table REHEFA condition");
        System.out.println("     ➜ Sélection avec condition");
        System.out.println("     Ex: ALAIVO nom ANATY Mpianatra REHEFA id = 1");

        System.out.println("  ALAIVO colonnes ANATY table1 MIAMPY table2 RAHA condition");
        System.out.println("     ➜ Jointure entre deux tables");
        System.out.println("     Ex: ALAIVO * ANATY Mpianatra m MIAMPY Classe c RAHA m.idClasse = c.id");

        System.out.println("\n🧮 ALGÈBRE RELATIONNELLE");
        System.out.println("  ATAMBARO table1 SY table2");
        System.out.println("     ➜ UNION");

        System.out.println("  JEREO IZAY MITOVY AO table1 SY table2");
        System.out.println("     ➜ INTERSECTION");

        System.out.println("  ANESORY table1 I table2");
        System.out.println("     ➜ DIFFÉRENCE");

        System.out.println("  ASORY ANATY table REHEFA condition");
        System.out.println("     ➜ Supprime des lignes d'une table selon une condition");
        System.out.println("     Ex: ESORY ANATY Mpianatra REHEFA id = 1");

        System.out.println("\n🗑️ SUPPRESSION DE TABLES");
        System.out.println("  FAFAO nomTable");
        System.out.println("     ➜ Supprime une table complètement");
        System.out.println("     Ex: FAFAO Mpianatra");

        System.out.println("\n⚠️ REMARQUE");
        System.out.println("  - Les chaînes de caractères doivent être entourées de simples quotes (').");
        System.out.println("    Ex: 'Juan', 'Antananarivo'");
        System.out.println("  - Les types de données supportés sont: INT, DOUBLE, STRING, DATE (YYYY-MM-DD), BOOLEAN (true/false).");

        System.out.println("\n🚪 SORTIE");
        System.out.println("  veloma | sura");
        System.out.println("     ➜ Quitter le programme");

        System.out.println("\n" + "═".repeat(65));
    }


    private void printGoodbye(){
        System.out.println("\n");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("👋 Misaotra anao nitsidika!");
        System.out.println("   Amin'ny manaraka indray, veloma!  🌟");
        System.out.println("════════════════════════════════════════════════════════════\n");
    }
}
