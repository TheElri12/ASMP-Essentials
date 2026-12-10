package de.theelri12.asmp.fractions;

public enum Fraction {
    BLUE("blaue-fraktion", "<gradient:blue:#3335d4>Blau</gradient>"),
    RED("rote-fraktion", "<gradient:#db3047:#c22549>Rot</gradient>"),
    YELLOW("gelbe-fraktion", "<gradient:yellow:#ffd000>Gelb</gradient>"),
    GREEN("grüne-fraktion", "<gradient:#19a83f:#158f36>Grün</gradient>");

    Fraction(String lpGroupName, String name) {
        this.lpGroupName = lpGroupName;
        this.name = name;
    }

    private final String lpGroupName;
    private final String name;

    public String getLPGroupName() {
        return lpGroupName;
    }
    public String getName() {
        return name;
    }

}
