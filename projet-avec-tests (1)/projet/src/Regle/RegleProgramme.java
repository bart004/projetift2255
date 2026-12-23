package Regle;

import Data.PlanDeSession;
import Data.ResultatContrainte;

public interface RegleProgramme {
    public abstract String code();
    public abstract ResultatContrainte evaluer(PlanDeSession plan);
}
