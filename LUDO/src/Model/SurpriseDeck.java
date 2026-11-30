package Model;

import java.util.List;
import java.util.Random;

/**
 * Holds the six surprise events and draws one of them with the chances of the SRS.
 *
 * The chances add up to 100, so we pick a number from 0 to 99 and walk through the events,
 * adding their chances, until the number falls inside one of them, see FR SURP 1.
 */
public class SurpriseDeck {

    private static final int ALL_CHANCES = 100;

    private final List<SurpriseEffect> effects;

    public SurpriseDeck() {
        this(List.of(new DirectFinishSurprise(), new PushOpponentBackSurprise(), new ReturnToCastleSurprise(),
                new BackThreeSurprise(), new MissNextTurnSurprise(), new BonusRollSurprise()));
    }

    public SurpriseDeck(List<SurpriseEffect> effects) {
        if (effects == null || effects.isEmpty()) {
            throw new IllegalArgumentException("A surprise deck needs at least one event.");
        }
        int total = 0;
        for (SurpriseEffect effect : effects) {
            total += effect.getChancePercent();
        }
        if (total != ALL_CHANCES) {
            throw new IllegalArgumentException("The chances of the surprise events must add up to 100, but they add up to " + total + ".");
        }
        this.effects = List.copyOf(effects);
    }

    public List<SurpriseEffect> getEffects() {
        return effects;
    }

    /**
     * Draws exactly one event.
     */
    public SurpriseEffect draw(Random random) {
        int number = random.nextInt(ALL_CHANCES);
        int chancesSoFar = 0;
        for (SurpriseEffect effect : effects) {
            chancesSoFar += effect.getChancePercent();
            if (number < chancesSoFar) {
                return effect;
            }
        }
        // The chances add up to 100, so the loop always returns, but the compiler needs an answer here
        return effects.get(effects.size() - 1);
    }
}
