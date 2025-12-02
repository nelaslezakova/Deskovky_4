// třída reprezentující jednu hru

public class Deskovka {

    private String nazev;
    private boolean koupeno;
    private int oblibenost;


    public Deskovka(String nazev, boolean koupeno, int oblibenost) {
        this.nazev = nazev;
        this.koupeno = koupeno;
        this.oblibenost = oblibenost;
    }


    public String getNazev() {return nazev;}
    public void setNazev(String nazev) { this.nazev = nazev; }
    public boolean isKoupeno() { return koupeno; }
    public void setKoupeno(boolean koupeno) { this.koupeno = koupeno; }
    public int getOblibenost() { return oblibenost; }
    public void setOblibenost(int oblibenost) { this.oblibenost = oblibenost; }


    // parsování řádku v souboru

    public static Deskovka parse(String line) {
        if (line == null || line.isBlank())
            throw new IllegalArgumentException("Prázdný řádek");

        String[] p = line.split(";");
        if (p.length != 3)
            throw new IllegalArgumentException("Řádek musí obsahovat: název;ano/ne;1-3");

        String nazev = p[0].trim();
        if (nazev.isEmpty())
            throw new IllegalArgumentException("Název nesmí být prázdný");

        boolean koupeno = p[1].trim().equalsIgnoreCase("ano");

        int oblib;
        try {
            oblib = Integer.parseInt(p[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Oblíbenost musí být číslo 1–3");
        }
        if (oblib < 1 || oblib > 3)
            throw new IllegalArgumentException("Oblíbenost musí být 1–3");

        return new Deskovka(nazev, koupeno, oblib);
    }

    @Override
    public String toString() {
        return nazev + " [" + (koupeno ? "koupeno" : "nekoupeno") + ", oblíbenost=" + oblibenost + "]";
    }

}
