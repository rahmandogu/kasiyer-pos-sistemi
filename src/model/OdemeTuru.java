package model;

public enum OdemeTuru {
    NAKIT("Nakit"),
    KREDI_KARTI("Kredi Karti");

    private final String etiket;

    OdemeTuru(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }
}
