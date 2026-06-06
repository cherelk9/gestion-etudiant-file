package services;

import model.Etudiant;
import model.Genre;
import repository.EtudiantRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class EtudiantService {

    private final EtudiantRepository repo;
    private List<Etudiant> cache;

    public EtudiantService() {
        this.repo = new EtudiantRepository();
        this.cache = new ArrayList<>(repo.chargerTous());
    }

    //Ajouter
    public Etudiant ajouter(
            String nom,
            String prenom,
            int age,
            Genre genre,
            int niveau,
            String filiere,
            double moyenne
    ) {
        boolean existe = cache.stream()
                .anyMatch(e->e.nom().equalsIgnoreCase(nom)
                && e.prenom().equalsIgnoreCase(prenom)
                );

        if(existe) throw new IllegalArgumentException("etudiant deja enregistre" + nom + " " + prenom);

        Etudiant nouveau= Etudiant.creer(nom, prenom, age, genre, filiere, niveau, moyenne);
        cache.add(nouveau);
        repo.sauvegarderTous(cache);
        return nouveau;
    }


    //supprimer
    public boolean supprimer(String id) {
        boolean supprimer = cache.removeIf(e->e.id().equals(id));
        if (supprimer) repo.sauvegarderTous(cache);
        return supprimer;
    }

    //modifier
    public Optional<Etudiant> mettreAJour(String id, Etudiant mise) {
        Optional<Etudiant> trouve = cache.stream()
                .filter(e->e.id().equals(id))
                .findFirst();

        trouve.ifPresent(
                ancien->{
                    cache.remove(ancien);
                    cache.add(
                            new Etudiant(
                                    id, mise.nom(), mise.prenom(), mise.age(), mise.genre(), mise.niveau(), mise.filiere(), mise.moyenne()
                            ));
                    repo.sauvegarderTous(cache);
                }
        );

        return cache.stream().filter(e->e.id().equals(id)).findFirst();
    }

    //tous lire
    public List<Etudiant> lireTous() {
        return Collections.unmodifiableList(cache);
    }

    //trouver par son ID
    public Optional<Etudiant> trouverParId(String id){
        return  cache.stream().filter(e->e.id().equalsIgnoreCase(id)).findFirst();
    }
}
