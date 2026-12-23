package Regle;

import Data.*;
import Enums.EtatContrainte;
import Services.DepotDonnes;

import java.util.ArrayList;
import java.util.List;

/**
 * Vérifie que l'étudiant complète chaque bloc de cours du programme
 * (cours déjà suivis + cours du plan). Un bloc incomplet donne ORANGE (avertissement).
 */
public class RegleBlocs implements RegleProgramme {
    private final DepotDonnes depot;

    public RegleBlocs() {
        this(new DepotDonnes());
    }

    public RegleBlocs(DepotDonnes depot) {
        this.depot = depot;
    }

    @Override
    public String code() {
        return "BLOCS";
    }

    @Override
    public ResultatContrainte evaluer(PlanDeSession plan) {
        Etudiant etudiant = plan.getEtudiant();
        Programme programme = depot.chargerProgramme(etudiant == null ? null : etudiant.getCodeProgramme());
        if (programme == null) {
            return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention",
                    "Programme introuvable : les blocs n'ont pas pu être vérifiés");
        }

        List<String> suivis = new ArrayList<>();
        if (etudiant != null) {
            for (String id : etudiant.getCoursSuivis()) {
                suivis.add(id);
            }
        }
        for (Cours c : plan.getCours()) {
            if (c.getId() != null) {
                suivis.add(c.getId());
            }
        }
        String[] suivisTab = suivis.toArray(new String[0]);

        StringBuilder raison = new StringBuilder();
        for (BlocDeCours bloc : traduitBloc(programme.getSource())) {
            String[] manquants = bloc.coursManquants(suivisTab);
            if (manquants.length != 0) {
                if (raison.length() > 0) {
                    raison.append("; ");
                }
                raison.append("Bloc « ").append(bloc.getNom()).append(" » incomplet (cours possibles : ")
                        .append(String.join(", ", manquants)).append(")");
            }
        }
        if (raison.length() == 0) {
            return new ResultatContrainte(code(), EtatContrainte.VERT, "Respecté", "Tous les blocs sont complétés");
        }
        return new ResultatContrainte(code(), EtatContrainte.ORANGE, "Attention", raison.toString());
    }

    private List<BlocDeCours> traduitBloc(String source) {
        return BlocDeCours.depuisSource(source);
    }
}
