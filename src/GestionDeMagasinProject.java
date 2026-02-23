import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import static java.lang.Double.parseDouble;

public class GestionDeMagasinProject {
    static ArrayList<Produit> stock = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static int nbrDesProduits = 0;

    static void afficherMenu() {
        System.out.println("\nMENU:");
        System.out.println("1. Ajouter un nouveau produit.");
        System.out.println("2. Afficher l'inventaire complet.");
        System.out.println("3. Rechercher un produit (par nom).");
        System.out.println("4. Realiser une vente (avec mise a jour stock).");
        System.out.println("5. Afficher les alertes (stock bas < 5).");
        System.out.println("6. Sauvegarder les donnees.");
        System.out.println("7. Quitter.");
        System.out.print("Ton choix: ");
    }

    static int saisirEntier(String message) {
        System.out.print(message);
        while (!sc.hasNextInt()) {
            System.out.print("erreur! entrer un choix valide: ");
            sc.next();
        }
        int valeur = sc.nextInt();
        sc.nextLine();
        return valeur;
    }


    static void ajouterProduit() {
        System.out.print("Nom du prod: ");
        String nom = sc.nextLine();

        System.out.print("Prix en de l'unite en DH: ");
        double prix = sc.nextDouble();

        int quantite = saisirEntier("Quantite: ");

        Produit prod = new Produit(nom, prix, quantite);
        stock.add(prod);
        nbrDesProduits++;

        System.out.println("Ton produit est ajoute avec succes!!");
    }

    static int rechercherProduit(String nom) {
        for (int i = 0; i < stock.size(); i++) {
            if (stock.get(i).nom.equalsIgnoreCase(nom)) {
                return i;
            }
        }
        return -1;
    }

    static void modifierPrix() {
        System.out.print("Nom du produit a modifier: ");
        String nom = sc.nextLine();

        int index = rechercherProduit(nom);

        if (index == -1) {
            System.out.println("Produit introuvable.");
        } else {
            System.out.print("Nouveau prix en DH: ");
            double nouveauPrix = sc.nextDouble();
            sc.nextLine();
            stock.get(index).prix = nouveauPrix;
            System.out.println("Prix mis a jour avec succes!");
        }
    }


    static void effectuerVente() {
        if (stock.isEmpty()) {
            System.out.println("Le stock est vide, ne peut vendre rien.");
            return;
        }

        System.out.print("Nom du produit a vendre : ");
        String nomProdVente = sc.nextLine();

        int index = rechercherProduit(nomProdVente);

        if (index == -1) {
            System.out.println("Produit introuvable.");
            return;
        }

        Produit prod = stock.get(index);
        int quantiteVente = saisirEntier("Quantite a vendre : ");

        if (quantiteVente > prod.quantite) {
            System.out.println("Le stock est moins que la quantite a vendre.");
            return;
        }

        double total = prod.prix * quantiteVente;
        double remise = 0;

        if (total > 1000) {
            remise = total * 0.10;
            total = total - remise;
        }

        prod.quantite -= quantiteVente;

        System.out.println("\nTicket de vente");
        System.out.println("Produit : " + prod.nom);
        System.out.println("Quantite vendue : " + quantiteVente);
        System.out.println("Prix de l'unite : " + prod.prix + " dh");
        if (remise > 0) {
            System.out.println("Remise : " + remise + " dh");
        }
        System.out.println("Le total doit etre paye est: " + total + " dh");
        System.out.println("\nFin.\n");
    }


    static void afficherStock() {

        if (stock.isEmpty()) {
            System.out.println("Le stock n'est pas encore rempli.");
        }
        else {

            System.out.println("\nInventaire complet");

            for (int i = 0; i < stock.size(); i++) {
                Produit prod = stock.get(i);
                System.out.println("ID : " + i);
                System.out.println("Nom : " + prod.nom);
                System.out.println("Prix : " + prod.prix + " DH");
                System.out.println("Quantite : " + prod.quantite);
                System.out.println("Valeur totale : " + prod.totale() + " DH");
                System.out.println("\nFin.");
            }
        }
    }

    static void etatAlerte() {
        if (stock.isEmpty()) {
            System.out.println("Le stock est vide, rien d'alertes pour afficher.");
            return;
        }

        boolean alerte = false;
        System.out.println("\nProduits en stock bas (< 5 unites): ");

        for (int i = 0; i < stock.size(); i++) {
            Produit prod = stock.get(i);
            if (prod.quantite < 5) {
                System.out.println("Produit : " + prod.nom);
                System.out.println("Quantite restante : " + prod.quantite);
                System.out.println();
                alerte = true;
            }
        }

        if (!alerte) {
            System.out.println("Aucun produit qui a un stock moins de 5.");
        }
    }

    static void sauvegarderStock() throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter("stock.txt"));

        for (int i = 0; i < stock.size(); i++) {
            Produit prod = stock.get(i);
            pw.println(prod.nom + ";" + prod.prix + ";" + prod.quantite);
        }

        pw.close();
        System.out.println("Les donnees sont sauvegardees dans stock.txt !");
    }

    static void chargerStock() throws IOException {
        File file = new File("stock.txt");

        if (file.exists()) {
            Scanner fileSc = new Scanner(file);

            while (fileSc.hasNextLine()) {
                String[] parties = fileSc.nextLine().split(";");
                Produit prod = new Produit(parties[0], parseDouble(parties[1]), Integer.parseInt(parties[2]));
                stock.add(prod);
                nbrDesProduits++;
            }

            fileSc.close();
        }
    }


    public static void main(String[] args) throws IOException {
        chargerStock();

        int choix = 0;

        do {
            afficherMenu();
            choix = saisirEntier("");

            if (choix == 1) {
                ajouterProduit();
            } else if (choix == 2) {
                afficherStock();
            } else if (choix == 3) {
                if (stock.isEmpty()) {
                    System.out.println("Le stock est vide. Rempli le!");
                } else {
                    System.out.print("Entre le nom du produit que tu essaye de trouver: ");
                    String nomRecherche = sc.nextLine();
                    int index = rechercherProduit(nomRecherche);
                    if (index == -1) {
                        System.out.println("Le produit est introuvable.");
                    } else {
                        Produit prod = stock.get(index);
                        System.out.println("Le produit est trouve:");
                        System.out.println("ID : " + index);
                        System.out.println("Nom : " + prod.nom);
                        System.out.println("Prix : " + prod.prix + " DH");
                        System.out.println("Quantite : " + prod.quantite);
                        System.out.println("Valeur totale : " + prod.totale() + " dh");
                        System.out.println("\nFIN.");
                    }
                }
            } else if (choix == 4) {
                effectuerVente();
            } else if (choix == 5) {
                etatAlerte();
            } else if (choix == 6) {
                sauvegarderStock();
            } else if (choix == 7) {
                System.out.println("Bye Byeee");
            } else {
                System.out.println("Choix pas valide, svp choisir un choix existant dans le menu!");
            }

        } while (choix != 7);
    }
}

class Produit {
    String nom;
    double prix;
    int quantite;

    public Produit(String nom, double prix, int quantite) {
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
    }

    public double totale() {
        return prix * quantite;
    }
}