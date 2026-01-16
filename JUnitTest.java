package Doenerladen;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JUnitTest {

    @Test
    void gesamttest_preisGratisGetraenkUndUmsatz() {
        // Testet in einem Durchlauf:
        // 1) Endpreis einer normalen Bestellung
        // 2) Gratis-Getränk Regel ab 12€
        // 3) Gesamtumsatz im Repo

        var repo = new Doenerladen.BestellungRepo();


        var b1 = new Doenerladen.Bestellung(
                Doenerladen.Katalog.DOENER, 1, "Hähnchen", false, Doenerladen.Katalog.WASSER
        );
        assertEquals(8.50, b1.endpreis(), 0.0001);


        var b2 = new Doenerladen.Bestellung(
                Doenerladen.Katalog.DUERUEM, 2, "Kalb", false, Doenerladen.Katalog.COLA
        );
        assertTrue(b2.istGetraenkGratis());
        assertEquals(15.00, b2.endpreis(), 0.0001);

        repo.add(b1);
        repo.add(b2);


        assertEquals(23.50, repo.umsatz(), 0.0001);
    }
}