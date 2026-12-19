package cliniqueSky;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class SkyRendezVous extends JFrame {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color BLEU_CLAIR = new Color(173, 216, 230);
    private static final Color BLEU_FONCE = new Color(30, 90, 140);
    private static final Color BLEU_TRES_CLAIR = new Color(225, 242, 250);

    // Docteurs + spécialité
    private static final String[] DOCTEURS = {
            "Lachheb Hadil - Médecin généraliste",
            "Mekhnache Yasmine - Spécialiste des yeux (Ophtalmologue)",
            "Haddad Darine - Spécialiste du cœur (Cardiologue)",
            "Laayeb Lamis - Spécialiste du foie (Hépatologue)"
    };

    private final JTextField txtNom = new JTextField(15);
    private final JTextField txtPrenom = new JTextField(15);
    private final JTextField txtMaladie = new JTextField(15);
    private final JTextField txtTel = new JTextField(15);
    private final JTextField txtEmail = new JTextField(15);
    private final JComboBox<String> cbDocteur = new JComboBox<>(DOCTEURS);
    private final JTextArea txtNotes = new JTextArea(3, 15);

    private final JSpinner spDate = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JSpinner spHeure = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Nom", "Prénom", "Maladie chronique", "Téléphone", "Docteur", "Date", "Heure", "Notes"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private int numeroTicket = 1;

    public SkyRendezVous() {
        super("Cabinet Sky - Rendez-vous médical");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 760);
        setLocationRelativeTo(null);

        spDate.setEditor(new JSpinner.DateEditor(spDate, "dd/MM/yyyy"));
        spHeure.setEditor(new JSpinner.DateEditor(spHeure, "HH:mm"));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BLEU_CLAIR);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        // Titre
        JLabel titre = new JLabel("Cabinet Sky", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titre.setForeground(BLEU_FONCE);
        JLabel sousTitre = new JLabel("Prise de rendez-vous médical", SwingConstants.CENTER);
        sousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sousTitre.setForeground(BLEU_FONCE);
        JPanel haut = new JPanel(new GridLayout(2, 1));
        haut.setOpaque(false);
        haut.add(titre);
        haut.add(sousTitre);
        root.add(haut, BorderLayout.NORTH);

        // Formulaire
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BLEU_TRES_CLAIR);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLEU_FONCE, 1),
                new EmptyBorder(12, 12, 12, 12)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        ajouterLigne(form, g, 0, "Nom du patient :", txtNom);
        ajouterLigne(form, g, 1, "Prénom du patient :", txtPrenom);
        ajouterLigne(form, g, 2, "Maladie chronique :", txtMaladie);
        ajouterLigne(form, g, 3, "Téléphone :", txtTel);
        ajouterLigne(form, g, 4, "Email (facultatif) :", txtEmail);
        ajouterLigne(form, g, 5, "Docteur :", cbDocteur);
        ajouterLigne(form, g, 6, "Date du rendez-vous :", spDate);
        ajouterLigne(form, g, 7, "Heure du rendez-vous :", spHeure);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        ajouterLigne(form, g, 8, "Notes (motif de la visite) :", new JScrollPane(txtNotes));

        JButton btnAjouter = creerBouton("Prendre rendez-vous");
        JButton btnVider = creerBouton("Vider");
        JButton btnSupprimer = creerBouton("Supprimer");
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        boutons.setOpaque(false);
        boutons.add(btnAjouter);
        boutons.add(btnVider);
        boutons.add(btnSupprimer);
        g.gridx = 0; g.gridy = 9; g.gridwidth = 2;
        form.add(boutons, g);

        // Tableau
        table.setRowHeight(24);
        table.getTableHeader().setBackground(BLEU_FONCE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(BLEU_CLAIR);
        table.setSelectionForeground(Color.BLACK);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BLEU_FONCE), "Liste des rendez-vous"));

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.setOpaque(false);
        centre.add(form, BorderLayout.NORTH);
        centre.add(scroll, BorderLayout.CENTER);
        root.add(centre, BorderLayout.CENTER);

        btnAjouter.addActionListener(e -> ajouter());
        btnVider.addActionListener(e -> vider());
        btnSupprimer.addActionListener(e -> supprimer());
    }

    private void ajouterLigne(JPanel p, GridBagConstraints g, int y, String texte, JComponent champ) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = y; g.weightx = 0;
        JLabel l = new JLabel(texte);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(BLEU_FONCE);
        p.add(l, g);
        g.gridx = 1; g.weightx = 1;
        p.add(champ, g);
    }

    private JButton creerBouton(String texte) {
        JButton b = new JButton(texte);
        b.setBackground(BLEU_FONCE);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return b;
    }

    private void ajouter() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String maladie = txtMaladie.getText().trim();
        String tel = txtTel.getText().trim();
        String email = txtEmail.getText().trim();

        if (nom.isEmpty()  ||prenom.isEmpty()||  tel.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir le nom, le prénom et le téléphone.",
                    "Champs manquants", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!tel.matches("[0-9+ ]{8,15}")) {
            JOptionPane.showMessageDialog(this, "Numéro de téléphone invalide.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(this, "Adresse email invalide.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (maladie.isEmpty()) maladie = "Aucune";

        String docteur = (String) cbDocteur.getSelectedItem();
        String date = new SimpleDateFormat("dd/MM/yyyy").format((Date) spDate.getValue());
        String heure = new SimpleDateFormat("HH:mm").format((Date) spHeure.getValue());

        String notes = txtNotes.getText().trim();
        if (notes.isEmpty()) notes = "-";

        model.addRow(new Object[]{nom, prenom, maladie, tel, docteur, date, heure, notes.replace("\n", " ")});

        int num = numeroTicket++;
        String texte = construireTicket(num, nom, prenom, maladie, tel, docteur, date, heure, notes);
        afficherTicket(num, nom, prenom, maladie, tel, docteur, date, heure, notes, email, texte);
        vider();
    }
    private String construireTicket(int num, String nom, String prenom, String maladie,
            String tel, String docteur, String date, String heure, String notes) {
String ligne = "========================================\n";
String sep = "----------------------------------------\n";
return ligne
+ "           CABINET SKY\n"
+ "       TICKET DE RENDEZ-VOUS\n"
+ ligne
+ String.format("N° : %04d%n", num)
+ sep
+ "Patient   : " + nom + " " + prenom + "\n"
+ "Téléphone : " + tel + "\n"
+ "Maladie chronique : " + maladie + "\n"
+ sep
+ "Docteur   : " + docteur + "\n"
+ "Date      : " + date + "\n"
+ "Heure     : " + heure + "\n"
+ sep
+ "Notes     : " + notes + "\n"
+ ligne
+ "Merci de vous présenter 10 minutes\n"
+ "avant l'heure du rendez-vous.\n"
+ ligne;
}

// Ticket visuel (même thème que l'interface)
private static class TicketPanel extends JPanel implements java.awt.print.Printable {
/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

TicketPanel(int num, String nom, String prenom, String maladie, String tel,
String docteur, String date, String heure, String notes) {
setLayout(new BorderLayout());
setBackground(Color.WHITE);
setBorder(BorderFactory.createLineBorder(BLEU_FONCE, 3));

JPanel entete = new JPanel(new GridLayout(3, 1));
entete.setBackground(BLEU_FONCE);
entete.setBorder(new EmptyBorder(14, 10, 14, 10));
entete.add(centre("Cabinet Sky", new Font("Segoe UI", Font.BOLD, 28), Color.WHITE));
entete.add(centre("Ticket de rendez-vous", new Font("Segoe UI", Font.PLAIN, 15), BLEU_CLAIR));
entete.add(centre(String.format("N° %04d", num), new Font("Segoe UI", Font.BOLD, 14), Color.WHITE));
add(entete, BorderLayout.NORTH);

JPanel corps = new JPanel(new GridBagLayout());
corps.setBackground(BLEU_TRES_CLAIR);
corps.setBorder(new EmptyBorder(14, 18, 14, 18));
GridBagConstraints g = new GridBagConstraints();
g.insets = new Insets(5, 4, 5, 4);
g.anchor = GridBagConstraints.NORTHWEST;
int y = 0;
y = titre(corps, g, y, "PATIENT");
y = ligne(corps, g, y, "Nom et prénom", nom + " " + prenom);
y = ligne(corps, g, y, "Téléphone", tel);
y = ligne(corps, g, y, "Maladie chronique", maladie);
y = titre(corps, g, y, "RENDEZ-VOUS");
y = ligne(corps, g, y, "Docteur", docteur);
y = ligne(corps, g, y, "Date", date);
y = ligne(corps, g, y, "Heure", heure);
y = titre(corps, g, y, "NOTES");
y = ligne(corps, g, y, "Motif de la visite", notes);
add(corps, BorderLayout.CENTER);

JLabel pied = centre("Merci de vous présenter 10 minutes avant l'heure.",
new Font("Segoe UI", Font.ITALIC, 12), BLEU_FONCE);
pied.setBorder(new EmptyBorder(10, 5, 10, 5));
add(pied, BorderLayout.SOUTH);
}

private static JLabel centre(String t, Font f, Color c) {
JLabel l = new JLabel(t, SwingConstants.CENTER);
l.setFont(f);
l.setForeground(c);
return l;
}

private static int titre(JPanel p, GridBagConstraints g, int y, String t) {
g.gridx = 0; g.gridy = y; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
JLabel l = new JLabel(t);
l.setFont(new Font("Segoe UI", Font.BOLD, 13));
l.setForeground(BLEU_FONCE);
l.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BLEU_CLAIR));
p.add(l, g);
return y + 1;
}
private static int ligne(JPanel p, GridBagConstraints g, int y, String k, String v) {
    g.gridwidth = 1; g.fill = GridBagConstraints.NONE;
    g.gridx = 0; g.gridy = y; g.weightx = 0;
    JLabel a = new JLabel(k + " :");
    a.setFont(new Font("Segoe UI", Font.BOLD, 13));
    a.setForeground(BLEU_FONCE);
    p.add(a, g);
    g.gridx = 1; g.weightx = 1;
    JLabel b = new JLabel("<html><div style='width:230px'>" + v.replace("&", "&amp;").replace("<", "&lt;") + "</div></html>");
    b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    p.add(b, g);
    return y + 1;
}

@Override
public int print(Graphics gr, java.awt.print.PageFormat pf, int page) {
    if (page > 0) return NO_SUCH_PAGE;
    Graphics2D g2 = (Graphics2D) gr;
    g2.translate(pf.getImageableX(), pf.getImageableY());
    double sc = Math.min(1.0, pf.getImageableWidth() / getWidth());
    g2.scale(sc, sc);
    printAll(g2);
    return PAGE_EXISTS;
}
}

private void afficherTicket(int num, String nom, String prenom, String maladie, String tel,
                        String docteur, String date, String heure, String notes,
                        String email, String texte) {
TicketPanel ticket = new TicketPanel(num, nom, prenom, maladie, tel, docteur, date, heure, notes);

JDialog d = new JDialog(this, "Ticket de rendez-vous", true);
d.setLayout(new BorderLayout(8, 8));
d.getContentPane().setBackground(BLEU_CLAIR);
JPanel marge = new JPanel(new BorderLayout());
marge.setOpaque(false);
marge.setBorder(new EmptyBorder(12, 12, 0, 12));
marge.add(ticket, BorderLayout.CENTER);
d.add(marge, BorderLayout.CENTER);

JButton btnImprimer = creerBouton("Imprimer");
JButton btnEmail = creerBouton("Envoyer par email");
JButton btnFermer = creerBouton("Fermer");
JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
bas.setBackground(BLEU_CLAIR);
bas.add(btnImprimer);
bas.add(btnEmail);
bas.add(btnFermer);
d.add(bas, BorderLayout.SOUTH);

btnImprimer.addActionListener(e -> {
    try {
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setPrintable(ticket);
        if (job.printDialog()) job.print();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(d, "Impression impossible : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
});
btnEmail.addActionListener(e -> envoyerEmail(d, texte, email));
btnFermer.addActionListener(e -> d.dispose());

d.pack();
d.setLocationRelativeTo(this);
d.setVisible(true);
}

// Ouvre le client mail par défaut avec le ticket pré-rempli
private void envoyerEmail(Component parent, String ticket, String email) {
String dest = email;
if (dest.isEmpty()) {
    dest = JOptionPane.showInputDialog(parent, "Adresse email du patient :");
    if (dest == null || dest.trim().isEmpty()) return;
    dest = dest.trim();
}
try {
    String sujet = URLEncoder.encode("Ticket de rendez-vous - Cabinet Sky", StandardCharsets.UTF_8).replace("+", "%20");
    String corps = URLEncoder.encode(ticket, StandardCharsets.UTF_8).replace("+", "%20");
    Desktop.getDesktop().mail(new URI("mailto:" + dest + "?subject=" + sujet + "&body=" + corps));
} catch (Exception ex) {
    JOptionPane.showMessageDialog(parent,
            "Impossible d'ouvrir le client email.\nInstallez/configurez un client mail par défaut.",
            "Erreur", JOptionPane.ERROR_MESSAGE);
}
}
private void vider() {
    txtNom.setText("");
    txtPrenom.setText("");
    txtMaladie.setText("");
    txtTel.setText("");
    txtEmail.setText("");
    txtNotes.setText("");
    cbDocteur.setSelectedIndex(0);
    spDate.setValue(new Date());
    spHeure.setValue(new Date());
    txtNom.requestFocus();
}

private void supprimer() {
    int row = table.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Sélectionnez un rendez-vous à supprimer.");
        return;
    }
    model.removeRow(row);
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new SkyRendezVous().setVisible(true));
}
}