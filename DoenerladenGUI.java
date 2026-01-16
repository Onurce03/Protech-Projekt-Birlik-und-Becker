package Doenerladen;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;


public class DoenerladenGUI extends JFrame {

    private JPanel mainPanel;

    private JComboBox comboBox1;
    private JSpinner spinner1;
    private JRadioButton rbHaehnchen;
    private JRadioButton rbKalb;
    private JCheckBox checkBox1;
    private JComboBox comboBox2;
    private JButton bestellungHinzufügenButton;
    private JTextField textField5;
    private JTextArea taAusgabe;
    private JLabel lblUmsatz;
    private JLabel Text1;
    private JLabel text2;
    private JLabel text3;
    private JLabel text4;
    private JLabel text5;
    private JRadioButton bestellungAbschickenButton;
    private JTextField textField1;

    private final Doenerladen.BestellungRepo repo = new Doenerladen.BestellungRepo();

    public DoenerladenGUI() {
        setTitle("Doenerladen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(mainPanel);

        initModels();
        initListeners();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initModels() {

        taAusgabe.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        taAusgabe.setEditable(false);


        DefaultComboBoxModel<Doenerladen.Produkt> produktModel = new DefaultComboBoxModel<>();
        for (Doenerladen.Produkt p : Doenerladen.Katalog.produkte()) {
            produktModel.addElement(p);
        }
        comboBox1.setModel(produktModel);


        DefaultComboBoxModel<Doenerladen.Getraenk> getraenkModel = new DefaultComboBoxModel<>();
        for (Doenerladen.Getraenk g : Doenerladen.Katalog.getraenke()) {
            getraenkModel.addElement(g);
        }
        comboBox2.setModel(getraenkModel);

        spinner1.setModel(new SpinnerNumberModel(1, 1, 50, 1));

        ButtonGroup bg = new ButtonGroup();
        bg.add(rbHaehnchen);
        bg.add(rbKalb);
        rbHaehnchen.setSelected(true);

        renderRechnung();
        updateUmsatzLabel();
    }

    private void initListeners() {
        bestellungHinzufügenButton.addActionListener(e -> addBestellung());
        bestellungAbschickenButton.addActionListener(e -> abschicken()); // /////////
    }

    private void addBestellung() {
        try {
            Doenerladen.Produkt produkt = (Doenerladen.Produkt) comboBox1.getSelectedItem();
            int anzahl = (Integer) spinner1.getValue();
            String fleisch = rbKalb.isSelected() ? "Kalb" : "Hähnchen";
            boolean extraKaese = checkBox1.isSelected();
            Doenerladen.Getraenk getraenk = (Doenerladen.Getraenk) comboBox2.getSelectedItem();

            Doenerladen.Bestellung b = new Doenerladen.Bestellung(produkt, anzahl, fleisch, extraKaese, getraenk);
            repo.add(b);

            renderRechnung();
            updateUmsatzLabel();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Fehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderRechnung() {

        String line = "------------------------------------------------------------";

        StringBuilder sb = new StringBuilder();
        sb.append(line).append("\n");
        sb.append("Rechnung\n");
        sb.append(line).append("\n");

        if (repo.getAll().isEmpty()) {
            sb.append("(noch keine Bestellungen)\n");
        } else {
            for (Doenerladen.Bestellung b : repo.getAll()) {
                sb.append(formatBestellungLine(b)).append("\n");
            }
        }

        sb.append(line).append("\n");
        sb.append("Zu zahlender Betrag: ").append(euro(repo.umsatz())).append(" €\n");
        sb.append(line).append("\n");

        taAusgabe.setText(sb.toString());
        taAusgabe.setCaretPosition(0);
    }
    private void abschicken() { // ///////
        // Falls noch nichts bestellt wurde
        if (repo.getAll().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Keine Bestellungen erfasst! ",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // Optional: Bestätigung anzeigen
        JOptionPane.showMessageDialog(
                this,
                "Bestellung wurde abgeschickt!\nGesamtbetrag: " + euro(repo.umsatz()) + " €",
                "Bestätigung",
                JOptionPane.INFORMATION_MESSAGE
        );

        // Repo leeren -> Rechnung auf null
        repo.clear();

        // Eingaben zurücksetzen
        resetInputs();

        // Anzeige neu rendern
        renderRechnung();
        updateUmsatzLabel();
    } // ///////////

    private void resetInputs() {
        // Standardwerte wie beim Start
        comboBox1.setSelectedIndex(0);
        spinner1.setValue(1);
        rbHaehnchen.setSelected(true);
        checkBox1.setSelected(false);
        comboBox2.setSelectedItem(Doenerladen.Katalog.KEINS);

        // Optional (falls ihr das Textfeld nutzt)
        if (textField5 != null) {
            textField5.setText("");
        }
    }

    private String formatBestellungLine(Doenerladen.Bestellung b) {

        String kaeseTeil = b.isExtraKaese() ? ", Käse" : "";

        String getraenkTeil;
        if (b.getGetraenk() == Doenerladen.Katalog.KEINS) {
            getraenkTeil = "";
        } else if (b.istGetraenkGratis()) {
            getraenkTeil = " + " + b.getGetraenk().getName() + " (gratis)";
        } else {
            getraenkTeil = " + " + b.getGetraenk().getName();
        }

        return String.format(
                "%s x%d (%s%s)%s = %s €",
                b.getProdukt().getName(),
                b.getAnzahl(),
                b.getFleisch(),
                kaeseTeil,
                getraenkTeil,
                euro(b.endpreis())
        );
    }

    private void updateUmsatzLabel() {
        double u = repo.umsatz();
        lblUmsatz.setText("Zu zahlender Betrag: " + euro(u) + " €");

        if (u >= 20.0) {
            lblUmsatz.setForeground(new Color(0, 150, 0));
        } else {
            lblUmsatz.setForeground(new Color(180, 0, 0));
        }
    }

    private static String euro(double v) {
        return String.format(Locale.GERMANY, "%.2f", v);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DoenerladenGUI::new);
    }

    private void createUIComponents() {
        // TODO: place custom component creation code here
    }
}


