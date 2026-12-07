package net.chaimae.decorator;

import net.chaimae.strategy.PolitiqueTarifaire;

public final class ManutentionSpeciale extends OptionTarifaire {
    public ManutentionSpeciale(PolitiqueTarifaire composant) {
        super(composant, 7);
    }
}
