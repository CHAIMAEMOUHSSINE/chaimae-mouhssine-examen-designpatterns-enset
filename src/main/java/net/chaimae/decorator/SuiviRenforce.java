package net.chaimae.decorator;

import net.chaimae.strategy.PolitiqueTarifaire;

public final class SuiviRenforce extends OptionTarifaire {
    public SuiviRenforce(PolitiqueTarifaire composant) {
        super(composant, 3);
    }
}
