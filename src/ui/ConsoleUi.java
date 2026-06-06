package ui;

import model.Etudiant;
import model.Genre;
import model.ResultatRecherche;
import services.EtudiantService;
import services.RechercheService;
import services.TriService;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUi {

    private final Scanner scanner;
    private final EtudiantService service;
    private final RechercheService rechercher;
    private final TriService tri;
    
    public ConsoleUi() {
        this.scanner = new Scanner(System.in);
        this.service = new EtudiantService();
        this.rechercher = new RechercheService(service);
        this.tri = new TriService(service);
    }
    
    public void run() {
        boolean actif = true;
        while (actif) {
            afficherMenu();
            String choix = scanner.nextLine().strip();
            actif = traiterChoix(choix);
        }
        
        System.out.println("\nAu revoir !!!");
        scanner.close();
    }

    private boolean traiterChoix(String choix) {
        
        System.out.println();
        switch (choix) {
            case "1"-> menuAjouter();
            case "2"->menuSupprimer();
            case "3"-> menuModifier();
            case "4"-> menuRechercher();
            case "5"-> menuTrier();
            case "6"-> menuAfficherTous();
            case "7" -> menuStatistiques();
            default -> System.out.println("choix invalide ! Veuillez entrer un chiffre entre 0 et 7");
        }
        
        return true;
    }


    private void afficherMenu() {

        System.out.println("_______________________________________");
        System.out.println("*       GESTION DES ETUDIANTS         *");
        System.out.println("_______________________________________");
        System.out.println("1. Ajouter un etudiant                *");
        System.out.println("2. Supprimer un etudiant              *");
        System.out.println("3. Modifier un etudiant               *");
        System.out.println("4. Rechercher un etudiant(predictif)  *");
        System.out.println("5. lister  &Trier un etudiant         *");
        System.out.println("6. Afficher tous les etudiants        *");
        System.out.println("7. Statistiques                       *");
        System.out.println("0. Quitter                            *");
        System.out.println("_______________________________________");
        System.out.println();
        System.out.print("Votre choix : ");
    }

    //menu recherche de l'etudiant - recherche predictive lettre par lettre
    private void  menuRechercher() {
        System.out.println("____recherche predictive d'un etudiant (entre vide pour terminer)____");
        StringBuilder tampon = new  StringBuilder();

        while (true) {
            System.out.println("> " + tampon + "| Lettre suivante :");
            String lettre = scanner.nextLine().strip();

            if (lettre.isEmpty()) break;

            tampon.append(lettre);
            ResultatRecherche res = rechercher.rechercheParNom(tampon.toString());

            System.out.println(res.problematique());
            if (res.candidats().isEmpty()) {
                System.out.println("( Aucun resultat )");
            } else {
                res.candidats().forEach(e->System.out.println("->" +e));
            }
        }
    }

    //Trie interactif
    private void menuTrier(){
        System.out.println("____ TRI DES ETUDIANTS _____");
        System.out.println("Critere  : 1-NOM  2-AGE  3-GENRE 4-FILIERE  5-MOYENNE  6-NIVEAU");
        int c = lireIntBorne("Critere :", 1, 6);
        System.out.println("Ordre : 1-CROISSANT 2-DECROISSANT");
        int o= lireIntBorne("Ordre :", 1, 2);

        TriService.Critere critere = TriService.Critere.values()[c-1];
        TriService.Ordre ordre = (o == 1)? TriService.Ordre.CROISSANT : TriService.Ordre.DECROISSANT;

        List<Etudiant> resultats = tri.trier(critere, ordre);
        if (resultats.isEmpty()) {
            System.out.println("Aucun etudiant enregistre. ");
        } else {
            System.out.println("\n----Resultat (" +resultats.size() + "etudiant(s) )------");
            resultats.forEach(System.out::println);
        }
    }


    //Affichier tous les etudiants
    private void menuAfficherTous() {
        List <Etudiant> tous = service.lireTous();
        if (tous.isEmpty()) {
            System.out.println("Aucun etudiant enregistre. ");
        }
        System.out.println("\n--- Liste complete (" +tous.size() + "etudiant(s) )------");
        tous.forEach(System.out::println);
    }

    private void menuStatistiques() {
        List <Etudiant> tous = service.lireTous();
        if (tous.isEmpty()) {
            System.out.println("Aucun etudiant pour generer les statistiques. ");
        }

        DoubleSummaryStatistics stats = tous.stream().mapToDouble(Etudiant::moyenne)
                .summaryStatistics();

        long admis = tous.stream().filter(Etudiant::estAdmis).count();
        long ajournes = tous.size() - admis;

        System.out.println("\n---- STATISTIQUES GENERALES ----");
        System.out.printf("Total etudiants: %d%n", tous.size());
        System.out.printf("Moyenne generale : %.2f/20%n", stats.getAverage());
        System.out.printf("Meilleure note : %.2f/20%n", stats.getMax());
        System.out.printf("note la plus basse : %.2f/20%n", stats.getMin());
        System.out.printf("Admis :  %d (%.1f%%)%n", admis, (admis * 100.0) / tous.size());
        System.out.printf("Ajournes :  %d (%.1f%%)%n", ajournes, (ajournes * 100.0) / tous.size());

        //repartition par filiere
        System.out.println("\n--- Par filiere ---");
        tous.stream().collect(java.util.stream.Collectors.groupingBy(
                Etudiant::filiere,
                java.util.stream.Collectors.averagingDouble(Etudiant::moyenne)
        )).forEach((filiere,moy)->System.out.printf(" %-20s -> moy : %.2f%n",filiere,moy));
    }


    //modifier etudiant
    private void menuModifier() {
        System.out.println("____Modifier un etudiant____");
        System.out.print("entrer l'ID de l'etudiant : ");
        String id = scanner.nextLine().strip();

        Optional<Etudiant> opt = service.trouverParId(id);
        if (opt.isEmpty()) {
            System.out.println("Aucun etudiant trouve avec l'ID " +id);
        }

        Etudiant actuel = opt.get();
        System.out.println("\nEtudiant actuel :" + actuel);
        System.out.println("laissez vide pour conserver les valeurs actuelles");

        System.out.println("Nouvelle filier [" +actuel.filiere()+ "]");
        String filiere = scanner.nextLine().strip();

        System.out.println("Nouveau niveau [" +actuel.niveau()+ "]");
        String niveau = scanner.nextLine().strip();

        System.out.println("Nouvelle moyenne [" +actuel.moyenne()+ "]");
        String moyenneStr = scanner.nextLine().strip();


        //application des modifications
        Etudiant modifie = actuel;

        if (!filiere.isEmpty()) modifie = modifie.avecFiliere(filiere);
        if (!niveau.isEmpty()) modifie = modifie.avecNiveau(Integer.parseInt(niveau));
        if (!moyenneStr.isEmpty()) modifie = modifie.avecMoyenne(Double.parseDouble(moyenneStr));

        service.mettreAJour(id, modifie);
        System.out.println("modification effectuer !" + modifie.toString());

    }


    //supprimer etudiant
    private void menuSupprimer() {
        System.out.println("__SUPPRIMER UN ETUDIANT__");
        System.out.println("Entrez l'ID ou le nom de l'etudiant :");
        String saisie = scanner.nextLine().strip();
        
        //chercher par Id d'abord, puis par le nom
        Optional<Etudiant> cible = service.trouverParId(saisie).or(
                ()->rechercher.rechercheParNom(saisie).candidats().stream().findFirst()
        );
        
        if(cible.isEmpty())
            System.out.println("Aucun etudiant trouve" + saisie);
        
        Etudiant etudiant = cible.get();
        System.out.println("\nEtudiant trouve : " + etudiant.toString());
        
        System.out.println("Confirmer la suppression ? (O/N) : ");
        String rep = scanner.nextLine().strip();
        if (rep.equalsIgnoreCase("O")){
            service.supprimer(etudiant.id());
            System.out.println("Etudiant supprimer avec Succes");
        } else{
            System.out.println("Suppression annulee !");
        }
    }


    //ajouter
    private void menuAjouter() {
        System.out.print("Nom : ");
        String nom = scanner.nextLine().strip();
        System.out.print("Prenom : ");
        String prenom = scanner.nextLine().strip();
        
        //verification doublon avant toute saisi supplementaire
        Optional<Etudiant> doublon = rechercher.verifierDoublon(nom, prenom);
        if (doublon.isPresent()) {
            Etudiant existant = doublon.get();
            System.out.println("\n Etudiant deja enregistre : " +existant);
            
            System.out.println("Voulez-vous le mettre a jour ? (O/N) :");
            String rep = scanner.nextLine().strip();
            if (rep.equalsIgnoreCase("O")) {
                saisirEtMettreAjour(existant.id(), nom, prenom);
            } else {
                System.out.println("Operation annulee");
            }
        }
        
        // Nouvelle etudiant - saisie complete
        int age = lireInt("Age : ");
        Genre genre = lireGenre();
        String filiere = lireChaine("Filiere : ");
        int niveau = lireIntBorne("Niveau (1-5): ", 1, 5);
        double moy = lireDoubleBorne("Moyenne (0-20) : ", 0.0, 20.0);
        
        Etudiant e = service.ajouter(nom, prenom, age, genre,  niveau, filiere, moy);
        System.out.println("Ajoute :" +e);
    }

    private void saisirEtMettreAjour(String id, String nom, String prenom) {
        int age = lireInt("Age : ");
        Genre genre = lireGenre();
        String filiere = lireChaine("Filiere : ");
        int niveau = lireIntBorne("Niveau (1-5): ", 1, 5);
        double moy = lireDoubleBorne("Moyenne (0-20) : ", 0.0, 20.0);

        Etudiant mis = new Etudiant(id, nom, prenom, age, genre, niveau, filiere, moy);
        service.mettreAJour(id, mis);

        System.out.println("Mis a jour  :" +mis);

    }

    private String lireChaine(String invite) {
        while (true) {
            System.out.print(invite);
            String v = scanner.nextLine().strip();
            if (!v.isEmpty()) {
                return v;
            }
            System.out.println("Ce champ ne peut pas etre vide.");
        }
    }

    private Genre lireGenre() {
        Genre[] genres = Genre.values();
        System.out.println("Genre : ");

        for (int i = 0; i < genres.length; i++) {
            System.out.printf("%d - %s%n ", i+1, genres[i]);
        }

        int choix = lireIntBorne("votre choix : ", 1, genres.length);
        return genres[choix - 1];
    }

    private int lireIntBorne(String invite, int min, int max) {
        while (true) {
            int v = lireInt(invite);
            if (v >= min && v <= max) {
                return v;
            }
            System.out.printf("Valeur entre %d et %d attendu.%n", min, max);
        }
    }

    private int lireInt(String invite) {
        while (true) {
            System.out.print(invite);
            String ligne = scanner.nextLine().strip();
            try {
                return Integer.parseInt(ligne);
            }catch (NumberFormatException e) {
                System.out.print("Entier attendu ! reessayez");
            }
        }
    }

    private double lireDoubleBorne(String invite, double min, double max) {
        while (true) {
            double v= lireDouble(invite);
            if (v >= min && v <= max) {
                return v;
            }

            System.out.printf("Valeur entre  %.1f et %.1f attendu.%n", min, max);
        }
    }

    private double lireDouble(String invite) {
        while (true) {
            System.out.println(invite);
            String ligne = scanner.nextLine().strip().replace(",",".");

            try{
                return Double.parseDouble(ligne);
            }catch(NumberFormatException e){
                System.out.println("Nombre decimal attendu. Ressayez.");
            }
        }
    }

}
