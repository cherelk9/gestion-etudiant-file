package repository;

import model.Etudiant;
import model.Genre;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EtudiantRepository{

    private static final String FICHIER = "etudiant.csv";
    private static final String ENTETE =
            "id,nom,prenom,age,genre,niveau,filiere,moyenne";

    public List<Etudiant> chargerTous() {
        Path chemin = Path.of(FICHIER);
        if (Files.notExists(chemin)) return List.of();
        try (Stream<String> ligne = Files.lines(chemin)){
            return ligne
                    .skip(1)
                    .filter(l->!l.isBlank())
                    .map(EtudiantRepository::parseLigne)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Erreur de lecture CSV", e);
        }
    }

    public void sauvegarderTous(List<Etudiant> etudiants) {
        List<String> lignes = Stream
                .concat(Stream.of(ENTETE), etudiants.stream()
                        .map(EtudiantRepository::versLigne))
                .collect(Collectors.toList());


        try{
            Files.write(Path.of(FICHIER), lignes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            throw new RuntimeException("Erreur ecriture CSV", e);
        }

    }

    private static Etudiant parseLigne(String ligne) {
        String[] parts= ligne.split(",", -1);

        //"id,nom,prenom,age,genre,niveau,filiere,moyenne";
        return new Etudiant(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                Integer.parseInt(parts[3].trim()),
                Genre.valueOf(parts[4].trim()),
                Integer.parseInt(parts[5].trim()),
                parts[6].trim(),
                Double.parseDouble(parts[7].trim())
        );
    }

    private static String versLigne(Etudiant e) {
        return String.join(",",
                e.id(),
                e.nom(),
                e.prenom(),
                String.valueOf(e.age()),
                e.genre().name(),
                String.valueOf(e.niveau()),
                e.filiere(),
                String.format("%.2f",e.moyenne()));
    }

}