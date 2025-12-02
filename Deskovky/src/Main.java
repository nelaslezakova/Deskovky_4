//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import javax.swing.*;

void main() {
    SwingUtilities.invokeLater(() -> {
        String cesta = "deskovky.txt";
        List<Deskovka> seznam;
        try {
            seznam = nacteniZeSouboru(cesta);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Chyba při načítání souboru:\n" + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
            seznam = new ArrayList<>();
        }

        DeskovkyGUI gui = new DeskovkyGUI(seznam, cesta);
        gui.setVisible(true);
    });
}

private static List<Deskovka> nacteniZeSouboru(String cesta) throws IOException {
        List<Deskovka> result = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(cesta), StandardCharsets.UTF_8))) {
        String line;
        int radek = 0;
        while ((line = br.readLine()) != null) {
            radek++;
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                Deskovka d = Deskovka.parse(line);
                result.add(d);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Chyba v souboru na řádku " + radek + ": " + ex.getMessage());
            }
        }
    } catch (FileNotFoundException fnf) {
        throw new IOException("Soubor nenalezen: " + cesta);
    }
    return result;
}
