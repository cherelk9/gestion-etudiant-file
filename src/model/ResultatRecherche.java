package model;

import java.util.List;

public record ResultatRecherche (
        String saisie,
        List <Etudiant> candidats,
        String problematique,
        long tempsPs
){
    public boolean aucunResultat(){return candidats.isEmpty();}
    public boolean correspondanceExacte() {return candidats.size()==1;}
}
