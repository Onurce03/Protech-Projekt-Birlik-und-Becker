package Doenerladen;

import javax.swing.*;
import java.util.ArrayList;

public class Doenerladen extends JFrame {


    public static class Produkt {
        private String name;
        private double basisPreis;

        public Produkt(String name, double basisPreis) {
            this.name = name;
            this.basisPreis = basisPreis;
        }

        public String getName() { return name; }
        public double getBasisPreis() { return basisPreis; }

        @Override
        public String toString() { return name; }
    }

    public static class Getraenk {
        private String name;
        private double preis;

        public Getraenk(String name, double preis) {
            this.name = name;
            this.preis = preis;
        }

        public String getName() { return name; }
        public double getPreis() { return preis; }

        @Override
        public String toString() { return name; }
    }


    public static class Katalog {
        public static final Produkt DOENER = new Produkt("Döner", 6.50);
        public static final Produkt DOENERTELLER = new Produkt("Dönerteller", 9.50);
        public static final Produkt DUERUEM = new Produkt("Dürüm", 7.50);

        public static final Getraenk KEINS = new Getraenk("Keins", 0.00);
        public static final Getraenk WASSER = new Getraenk("Wasser", 2.00);
        public static final Getraenk COLA = new Getraenk("Cola", 2.50);
        public static final Getraenk AYRAN = new Getraenk("Ayran", 2.00);

        public static ArrayList<Produkt> produkte() {
            ArrayList<Produkt> list = new ArrayList<>();
            list.add(DOENER);
            list.add(DOENERTELLER);
            list.add(DUERUEM);
            return list;
        }

        public static ArrayList<Getraenk> getraenke() {
            ArrayList<Getraenk> list = new ArrayList<>();
            list.add(KEINS);
            list.add(WASSER);
            list.add(COLA);
            list.add(AYRAN);
            return list;
        }
    }


    public static class Bestellung {
        private Produkt produkt;
        private int anzahl;
        private String fleisch;
        private boolean extraKaese;
        private Getraenk getraenk;

        private static final double EXTRA_KAESE_PREIS = 0.80;

        public Bestellung(Produkt produkt, int anzahl, String fleisch, boolean extraKaese, Getraenk getraenk) {
            if (produkt == null) throw new IllegalArgumentException("Produkt fehlt.");
            if (getraenk == null) throw new IllegalArgumentException("Getränk fehlt.");
            if (anzahl < 1) throw new IllegalArgumentException("Anzahl muss mindestens 1 sein.");

            if (fleisch == null || fleisch.trim().isEmpty()) {
                fleisch = "Unbekannt";
            }

            this.produkt = produkt;
            this.anzahl = anzahl;
            this.fleisch = fleisch.trim();
            this.extraKaese = extraKaese;
            this.getraenk = getraenk;
        }

        public Produkt getProdukt() { return produkt; }
        public int getAnzahl() { return anzahl; }
        public String getFleisch() { return fleisch; }
        public boolean isExtraKaese() { return extraKaese; }
        public Getraenk getGetraenk() { return getraenk; }

        public double warenwertOhneGetraenk() {
            double sum = produkt.getBasisPreis() * anzahl;
            if (extraKaese) {
                sum += EXTRA_KAESE_PREIS * anzahl;
            }
            return r2(sum);
        }

        public boolean istGetraenkGratis() {

            return getraenk != Katalog.KEINS && warenwertOhneGetraenk() >= 12.00;
        }

        public double endpreis() {
            double sum = warenwertOhneGetraenk();
            if (!istGetraenkGratis()) {
                sum += getraenk.getPreis();
            }
            return r2(sum);
        }

        private static double r2(double v) {
            return Math.round(v * 100.0) / 100.0;
        }
    }


    public static class BestellungRepo {
        private ArrayList<Bestellung> bestellungen = new ArrayList<>();

        public void clear() { bestellungen.clear(); }

        public void initObjekte() {
            bestellungen.clear();
            bestellungen.add(new Bestellung(Katalog.DOENER, 1, "Hähnchen", false, Katalog.WASSER));
            bestellungen.add(new Bestellung(Katalog.DOENERTELLER, 1, "Kalb", true, Katalog.COLA));
            bestellungen.add(new Bestellung(Katalog.DUERUEM, 2, "Hähnchen", false, Katalog.AYRAN));
        }

        public void add(Bestellung b) { bestellungen.add(b); }
        public ArrayList<Bestellung> getAll() { return bestellungen; }

        public double umsatz() {
            double sum = 0.0;
            for (Bestellung b : bestellungen) {
                sum += b.endpreis();
            }
            return Math.round(sum * 100.0) / 100.0;
        }

        public int gratisGetraenkeCount() {
            int c = 0;
            for (Bestellung b : bestellungen) {
                if (b.istGetraenkGratis()) c++;
            }
            return c;
        }
    }

    public static void main(String[] args) {
        BestellungRepo repo = new BestellungRepo();
        repo.initObjekte();

        System.out.println("Bestellungen: " + repo.getAll().size());
        System.out.println("Umsatz: " + repo.umsatz());
        System.out.println("Gratis-Getränke: " + repo.gratisGetraenkeCount());
    }
}
