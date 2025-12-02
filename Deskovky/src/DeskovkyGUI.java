import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class DeskovkyGUI extends JFrame {

    private JPanel panel;
    private JTextField txtNazev;
    private JRadioButton rB1;
    private JRadioButton rB2;
    private JRadioButton rB3;
    private JCheckBox chkKoupeno;
    private JButton btnDalsi;
    private JButton btnPredchozi;
    private JButton btnUlozit;
    private JButton btnPridat;
    private JLabel lblIndex;
    private ButtonGroup btnGroup;

    private final List<Deskovka> seznam;
    private int index = 0;
    private final String cestaSouboru;

    public DeskovkyGUI(List<Deskovka> seznam, String cestaSouboru) {
        super("Deskovky");

        if (seznam == null) throw new IllegalArgumentException("Seznam nesmí být prázdný");
        this.seznam = seznam;
        this.cestaSouboru = cestaSouboru;

        setContentPane(panel);


        btnGroup = new ButtonGroup();
        btnGroup.add(rB1);
        btnGroup.add(rB2);
        btnGroup.add(rB3);

        // Posluchače tlačítek
        btnPredchozi.addActionListener(e -> {
            ulozZmeny();
            zobrazPredchozi();
        });
        btnDalsi.addActionListener(e -> {
            ulozZmeny();
            zobrazNasledujici();
        });
        btnUlozit.addActionListener(e -> {
            ulozZmeny();
            try {
                ulozDoSouboru(cestaSouboru);
                JOptionPane.showMessageDialog(this, "Seznam uložen do: " + cestaSouboru, "Uloženo", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Chyba při ukládání: " + ex.getMessage(), "Chyba", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPridat.addActionListener(e -> pridatHru());

        // Výchozí chování a zobrazení
        if (seznam.isEmpty()) {
            nastavOvladaciPrvky(false);
            txtNazev.setText("Žádné záznamy");
            lblIndex.setText("0 / 0");
        } else {
            aktualizovatZobrazeni();
        }

        // Velikost a zobrazení okna
        //pack();                  // spočítá preferovanou velikost
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    // vytvoří a uloží nový záznam z hodnot v panelu
    private void pridatHru() {
        String nazev = txtNazev.getText().trim();
        if (nazev.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Název nové hry nesmí být prázdný.", "Chyba", JOptionPane.ERROR_MESSAGE);
            txtNazev.requestFocusInWindow();
            return;
        }

        boolean koupeno = chkKoupeno.isSelected();
        int oblib = rB1.isSelected() ? 1 : rB2.isSelected() ? 2 : rB3.isSelected() ? 3 : 2;

        Deskovka nova = new Deskovka(nazev, koupeno, oblib);
        seznam.add(nova);
        index = seznam.size() - 1;

        aktualizovatZobrazeni();

        try {
            ulozDoSouboru(cestaSouboru);
            JOptionPane.showMessageDialog(this, "Nová hra přidána a uložena: " + nazev, "Přidáno", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Nová hra přidána, ale při ukládání do souboru nastala chyba:\n" + ex.getMessage(), "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    // uloží aktuální hodnoty z panelu do aktuální položky seznamu
    private void ulozZmeny() {
        if (seznam.isEmpty()) return;
        Deskovka d = seznam.get(index);

        String nazev = txtNazev.getText().trim();
        if (!nazev.isEmpty()) d.setNazev(nazev);

        d.setKoupeno(chkKoupeno.isSelected());
        int oblib = rB1.isSelected() ? 1 : rB2.isSelected() ? 2 : rB3.isSelected() ? 3 : 2;
        d.setOblibenost(oblib);
    }

    // zobrazí předchozí položku
    private void zobrazPredchozi() {
        if (index > 0) {
            index--;
            aktualizovatZobrazeni();
        }
    }

    // zobrazí následující položku
    private void zobrazNasledujici() {
        if (index < seznam.size() - 1) {
            index++;
            aktualizovatZobrazeni();
        }
    }


    private void aktualizovatZobrazeni() {
        if (seznam.isEmpty()) {
            txtNazev.setText("");
            chkKoupeno.setSelected(false);
            btnGroup.clearSelection();
            btnPredchozi.setEnabled(false);
            btnDalsi.setEnabled(false);
            lblIndex.setText("0 / 0");
            return;
        }
        Deskovka d = seznam.get(index);
        txtNazev.setText(d.getNazev());
        chkKoupeno.setSelected(d.isKoupeno());
        rB1.setSelected(d.getOblibenost() == 1);
        rB2.setSelected(d.getOblibenost() == 2);
        rB3.setSelected(d.getOblibenost() == 3);

        btnPredchozi.setEnabled(index > 0);
        btnDalsi.setEnabled(index < seznam.size() - 1);
        lblIndex.setText((index + 1) + " / " + seznam.size());
    }

    // zapne / vypne ovládací prvky kromě přidání a uložení
    private void nastavOvladaciPrvky(boolean enabled) {
        txtNazev.setEnabled(enabled);
        chkKoupeno.setEnabled(enabled);
        rB1.setEnabled(enabled);
        rB2.setEnabled(enabled);
        rB3.setEnabled(enabled);
        btnPredchozi.setEnabled(enabled);
        btnDalsi.setEnabled(enabled);
        btnPridat.setEnabled(true);
        btnUlozit.setEnabled(true);
    }

    // uloží celý seznam do souboru
    private void ulozDoSouboru(String cesta) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(cesta), StandardCharsets.UTF_8))) {
            for (Deskovka d : seznam) {
                String koupeno = d.isKoupeno() ? "ano" : "ne";
                String nazevSafe = d.getNazev().replace(";", " ");
                bw.write(nazevSafe + ";" + koupeno + ";" + d.getOblibenost());
                bw.newLine();
            }
        }
    }
}
