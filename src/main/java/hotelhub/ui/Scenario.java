package hotelhub.ui;

/** One acceptance scenario from Appendix A. */
public interface Scenario {

    /** e.g. "P1 | REGULAR guest, Single, 3 nights, check-in 10 March". */
    String id();

    String expected();

    /** Runs the scenario on a fresh hotel and returns the actual result. */
    String run();
}
