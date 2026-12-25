package com.client.module;

public enum Category {
    COMBAT("Combat"), SPEAR_MACE("Spear Mace"), MOVEMENT("Movement"), RENDER("Visual"),
    PLAYER("Player"), WORLD("World"), MISC("Misc");

    private final String label;

    Category(String label) { this.label = label; }

    public String label() { return label; }
}
