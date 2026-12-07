package net.chaimae.observer;

@FunctionalInterface
public interface ObservateurExpedition {
    void changementEtat(String reference, String ancienEtat, String nouvelEtat);
}
