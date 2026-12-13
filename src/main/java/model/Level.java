package model;

/** Five learner-selected difficulty levels. */
// OOD: Appropriate Data Types - uses an enum to represent valid difficulty levels.
public enum Level {
    BRACHIOSAURUS("Brachiosaurus", 20, 0),
    STEGOSAURUS("Stegosaurus", 100, 5),
    TRICERATOPS("Triceratops", 999, 10),
    VELOCIRAPTOR("Velociraptor", 1999, 15),
    TREX("T. rex", 9999, 25);

    private final String dinosaur;
    private final int maximum;
    private final int factor;

    Level(String dinosaur, int maximum, int factor) {
        this.dinosaur = dinosaur;
        this.maximum = maximum;
        this.factor = factor;
    }

    public String dinosaur() { return dinosaur; }
    public int number() { return ordinal() + 1; }
    public int maximum() { return maximum; }
    public int factor() { return factor; }
    public Level lower() { return values()[Math.max(0, ordinal() - 1)]; }
    public static Level fromNumber(int number) {
        if (number < 1 || number > values().length) throw new IllegalArgumentException("Choose a level from 1 to 5.");
        return values()[number - 1];
    }
}
