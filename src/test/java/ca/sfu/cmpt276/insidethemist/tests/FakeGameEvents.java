package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.GameEvents;

/**
 * A mock implementation of GameEvents for testing purposes.
 * It simpley records which callbacks were triggered so tests can verify logic.
 * Fields are public for easy access during assertions.
 */
public class FakeGameEvents implements GameEvents {
    public boolean repaired = false;
    public boolean notEnough = false;
    public boolean already = false;
    public boolean blocked = false;
    public boolean won = false;
    public boolean over = false;
    

    @Override public void onEngineRepaired() { repaired = true; }
    @Override public void onRepairFailedNotEnoughGears() { notEnough = true; }
    @Override public void onEngineAlreadyRepaired() { already = true; }
    @Override public void onExitBlocked() { blocked = true; }
    @Override public void onGameWon() { won = true; }
    @Override public void onGameOver() { over = true; }
    @Override public void onPauseRequested() {}
    @Override public void onQuitRequested() {}
}