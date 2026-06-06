package services;

import model.Etudiant;

import java.util.Comparator;
import java.util.List;

public record TriService(EtudiantService service) {

    public enum Critere {NOM, AGE, GENRE, FILIERE, MOYENNE, NIVEAU};

    public enum Ordre {CROISSANT, DECROISSANT};

    public List<Etudiant> trier(Critere critere, Ordre ordre) {
        Comparator<Etudiant> comparateur = selectionnerComparateur(critere);
        if (ordre == Ordre.DECROISSANT) {
            comparateur = comparateur.reversed();
        }

        return service.lireTous().stream()
                .sorted(comparateur)
                .toList();
    }

    private Comparator<Etudiant> selectionnerComparateur(Critere critere) {

        return switch (critere) {
            case NOM -> Comparator.comparing(Etudiant::nom, String.CASE_INSENSITIVE_ORDER);
            case AGE -> Comparator.comparingInt(Etudiant::age);
            case GENRE -> Comparator.comparing(e -> e.genre().name());
            case FILIERE -> Comparator.comparing(Etudiant::filiere, String.CASE_INSENSITIVE_ORDER);
            case MOYENNE -> Comparator.comparingDouble(Etudiant::moyenne);
            case NIVEAU -> Comparator.comparingInt(Etudiant::niveau);
        };
    }


    public List<Etudiant> trierCombine(
            Critere premier,
            Critere second,
            Ordre ordreFinal
    ) {
        Comparator<Etudiant> comp = selectionnerComparateur(premier).thenComparing(selectionnerComparateur(second));
        if (ordreFinal == Ordre.DECROISSANT) {
            comp = comp.reversed();
        }

        return service.lireTous().stream()
                .sorted(comp)
                .toList();
    }
}