package model;

import java.util.Objects;
import java.util.UUID;

public record Etudiant(
        String id,
        String nom,
        String prenom,
        int age,
        Genre genre,
        int niveau,
        String filiere,
        double moyenne
) {

    public Etudiant {
        Objects.requireNonNull(nom, "Le nom est obligatoire");
        Objects.requireNonNull(prenom, "Le prenom est obligatoire");
        Objects.requireNonNull(genre, "Le genre est obligatoire");
        Objects.requireNonNull(filiere, "La filiere est obligatoire");

        id = id.trim().toUpperCase();
        nom = nom.trim();
        prenom = prenom.trim();
        filiere = filiere.trim();

        if (age <12 || age>120)
            throw new IllegalArgumentException("age incorrect " + age);
        if (moyenne<0 || moyenne>20)
            throw new IllegalArgumentException("moyenne incorrect " +moyenne);
        if (niveau <1 || niveau >5)
            throw new IllegalArgumentException("Niveau invalide " +niveau);
    }

    public static Etudiant creer(
            String nom,
            String prenom,
            int age,
            Genre genre,
            String filiere,
            int niveau,
            double moyenne

    ) {
        String id = "ETU-" +UUID.randomUUID()
                .toString()
                .substring(0,8)
                .toUpperCase();

        return new Etudiant(id, nom, prenom, age, genre, niveau, filiere,moyenne);

    }

    public Etudiant avecMoyenne(double nouvelleMoyenne) {
        return new Etudiant(id, nom , prenom, age, genre, niveau, filiere, nouvelleMoyenne);
    }

    public Etudiant avecFiliere(String nouvelleFiliere) {
        return new Etudiant(id, nom , prenom, age, genre, niveau, nouvelleFiliere, moyenne);
    }

    public Etudiant avecNiveau(int nouveauNiveau) {
        return new Etudiant(id, nom , prenom, age, genre, nouveauNiveau, filiere, moyenne);
    }

    public Etudiant avecAge(int nouvelAge) {
        return new Etudiant(id, nom , prenom, nouvelAge, genre, niveau, filiere, moyenne);
    }

    public String mention() {
        if(moyenne >= 16.) return "Tres bien";
        if(moyenne >= 14.) return "Bien";
        if(moyenne >=12.) return "assez bien";
        if (moyenne >=10.) return "passable";
        return "insuffisant";
    }

    public boolean estAdmis() {
        return moyenne >=10;
    }

    @Override
    public String toString() {
        return "[%s]  %s  %s  | Age: %d  | %s  | Niv.%d  |  Moy: %.2f/20  | %s  |  %s  |  %s  "
                .formatted(
                        id,
                        nom,
                        prenom,
                        age,
                        filiere,
                        niveau,
                        moyenne,
                        genre,
                        mention(),
                        estAdmis() ? "Admis" : "Ajourne"
                );
    }

}