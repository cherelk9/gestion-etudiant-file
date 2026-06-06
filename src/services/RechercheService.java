package services;

import model.Etudiant;
import model.ResultatRecherche;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public record RechercheService(EtudiantService service) {

    public ResultatRecherche rechercheParNom(String saisie) {
        long debut = System.currentTimeMillis();
        String motif = saisie.toLowerCase().strip();
        List<Etudiant> candidats = service.lireTous().stream().filter(
                e -> e.nom().toLowerCase().contains(motif) ||
                        e.prenom().toLowerCase().contains(motif) ||
                        e.id().toLowerCase().contains(motif)
        ).toList();

        long duree = System.currentTimeMillis() - debut;
        String problematique = genererProblematique(motif, candidats, duree);
        return new ResultatRecherche(saisie, candidats, problematique, duree);
    }

    private String genererProblematique(String motif, List<Etudiant> candidats, long dureeMs) {
        int total = service.lireTous().size();
        int trouve = candidats.size();
        double ratio = total == 0 ? 0 : (double) trouve / total * 100;

        //detecter homonymes
        long homonyme = candidats.stream().collect(Collectors.groupingBy(Etudiant::nom, Collectors.counting()))
                .values().stream()
                .filter(c -> c > 1)
                .count();

        StringBuilder sb = new StringBuilder();
        sb.append(
                String.format(
                        "[RECHERCHE]  Saisie=%s  | Parcouru %d enregistrement(s) | %dms%n",
                        motif, total, dureeMs
                )
        );

        if (motif.isEmpty()) {
            sb.append("Probleme : Saisie vide - tous les enregistrements sont renvoyes.");
        } else if (trouve == 0) {
            sb.append("Probleme: Aucune correspondance - le nom/prenom/id est peut-etre mal orthographie.");
        } else if (trouve == 1) {
            sb.append("Resultat : Correspondance unique trouve - identifacation precise.");
        } else {
            sb.append(String.format("Probleme : %d candidats (%.1f%% du fichier)- saisie ambigue, precisez.%n", trouve, ratio));

            if (homonyme > 0) {
                sb.append(
                        String.format("Attention : %d homonymes - utilisez le prenom ou ID.", homonyme)
                );
            }
        }

        return sb.toString();
    }

    public Optional<Etudiant> verifierDoublon(String nom, String prenom) {
        return service.lireTous().stream()
                .filter(e -> e.nom().equalsIgnoreCase(nom) && e.prenom().equalsIgnoreCase(prenom))
                .findFirst();
    }
}
