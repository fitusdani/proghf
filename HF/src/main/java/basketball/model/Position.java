package basketball.model;

public enum Position {
    PG("Irányító (PG)"),
    SG("Dobóhátvéd (SG)"),
    SF("Bedobó (SF)"),
    PF("Erőcsatár (PF)"),
    C("Center (C)");

    private final String displayName;

    Position(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}