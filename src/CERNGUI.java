import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.io.IOException;

public class CERNGUI extends JFrame {

    private ArchivioEsperimenti archivioEsperimenti;
    private MappaScoperte mappaPreferiti;

    private DefaultListModel<String> modelloListaEsperimenti;
    private DefaultListModel<String> modelloListaPreferiti;

    private JList<String> listaEsperimenti;
    private JList<String> listaPreferiti;

    // nuova barra di stato in basso
    private JLabel etichettaStato;

    public CERNGUI() {
        super("Gestione Esperimenti CERN");
        inizializzaStruttureDati();
        configuraInterfacciaGrafica();
        popolaDatiDimostrativi();
    }

    private void inizializzaStruttureDati() {
        archivioEsperimenti = new ArchivioEsperimenti();
        mappaPreferiti = new MappaScoperte();
    }

    private void configuraInterfacciaGrafica() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        modelloListaEsperimenti = new DefaultListModel<>();
        modelloListaPreferiti = new DefaultListModel<>();

        listaEsperimenti = new JList<>(modelloListaEsperimenti);
        listaPreferiti = new JList<>(modelloListaPreferiti);

        // piccole personalizzazioni estetiche
        listaEsperimenti.setFont(new Font("SansSerif", Font.PLAIN, 12));
        listaPreferiti.setFont(new Font("SansSerif", Font.PLAIN, 12));
        listaEsperimenti.setVisibleRowCount(12);
        listaPreferiti.setVisibleRowCount(12);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                creaSezioneArchivio(),
                creaSezionePreferiti()
        );
        splitPane.setResizeWeight(0.6);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(true);

        add(creaToolBar(), BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(creaBarraStato(), BorderLayout.SOUTH);

        setSize(950, 600);
        setLocationRelativeTo(null);
    }

    private JPanel creaSezioneArchivio() {
        JPanel pannello = new JPanel(new BorderLayout());
        pannello.setBorder(BorderFactory.createTitledBorder("Archivio esperimenti registrati"));

        listaEsperimenti.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaEsperimenti.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int indice = listaEsperimenti.getSelectedIndex();
                    if (indice >= 0) {
                        Esperimento esperimentoSelezionato = archivioEsperimenti.getEsperimento(indice);
                        mostraFinestraDettaglio(esperimentoSelezionato, false);
                        aggiornaStato("Dettagli esperimento selezionato.");
                    } else {
                        aggiornaStato("Nessun esperimento selezionato.");
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(listaEsperimenti);
        pannello.add(scroll, BorderLayout.CENTER);

        return pannello;
    }

    private JPanel creaSezionePreferiti() {
        JPanel pannello = new JPanel(new BorderLayout());
        pannello.setBorder(BorderFactory.createTitledBorder("Scoperte marcate come preferite"));

        listaPreferiti.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPreferiti.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int indice = listaPreferiti.getSelectedIndex();
                    if (indice >= 0) {
                        String chiave = modelloListaPreferiti.getElementAt(indice);
                        Esperimento esperimento = mappaPreferiti.getEsperimento(chiave);
                        if (esperimento != null) {
                            mostraFinestraDettaglio(esperimento, true);
                            aggiornaStato("Dettagli scoperta preferita: " + chiave);
                        }
                    } else {
                        aggiornaStato("Nessuna scoperta preferita selezionata.");
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(listaPreferiti);
        pannello.add(scroll, BorderLayout.CENTER);

        return pannello;
    }

    // invece del pannello in basso uso una toolbar in alto
    private JToolBar creaToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton btnCarica = new JButton("Carica");
        JButton btnSalva = new JButton("Salva");
        JButton btnNuovo = new JButton("Nuovo esperimento");
        JButton btnSegnaPreferito = new JButton("Aggiungi ai preferiti");
        JButton btnTogliPreferito = new JButton("Rimuovi preferito");
        JButton btnMappa = new JButton("Mappa istituto");

        btnCarica.addActionListener(e -> caricaDaFile());
        btnSalva.addActionListener(e -> salvaSuFile());
        btnNuovo.addActionListener(e -> inserisciNuovoEsperimento());
        btnSegnaPreferito.addActionListener(e -> aggiungiAiPreferiti());
        btnTogliPreferito.addActionListener(e -> rimuoviDaiPreferiti());
        btnMappa.addActionListener(e -> apriMappaIstituto());

        toolBar.add(btnCarica);
        toolBar.add(btnSalva);
        toolBar.addSeparator();
        toolBar.add(btnNuovo);
        toolBar.addSeparator();
        toolBar.add(btnSegnaPreferito);
        toolBar.add(btnTogliPreferito);
        toolBar.addSeparator();
        toolBar.add(btnMappa);

        return toolBar;
    }

    // barra di stato in fondo alla finestra
    private JPanel creaBarraStato() {
        JPanel pannelloStato = new JPanel(new BorderLayout());
        etichettaStato = new JLabel("Pronto.");
        etichettaStato.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        pannelloStato.add(etichettaStato, BorderLayout.CENTER);
        return pannelloStato;
    }

    private void aggiornaStato(String testo) {
        if (etichettaStato != null) {
            etichettaStato.setText(testo);
        }
    }

    private void popolaDatiDimostrativi() {
        try {
            // Esperimenti di esempio
            EsperimentoCollisione runLHC1 = new EsperimentoCollisione("LHC Prima Campagna", 7.0, 800000);
            EsperimentoCollisione runLHC2 = new EsperimentoCollisione("LHC Alta Energia", 13.0, 3000000);
            EsperimentoRilevamento expCMS = new EsperimentoRilevamento("CMS Detector", 13.6, "Bosone di Higgs");
            EsperimentoRilevamento expATLAS = new EsperimentoRilevamento("ATLAS Detector", 13.6, "Quark Top");
            EsperimentoSimulazione simUniverso1 = new EsperimentoSimulazione("Simulazione Big Bang", 14.0, 2022);
            EsperimentoSimulazione simUniverso2 = new EsperimentoSimulazione("Early Universe Study", 10.0, 2024);

            archivioEsperimenti.aggiungiEsperimento(runLHC1);
            archivioEsperimenti.aggiungiEsperimento(runLHC2);
            archivioEsperimenti.aggiungiEsperimento(expCMS);
            archivioEsperimenti.aggiungiEsperimento(expATLAS);
            archivioEsperimenti.aggiungiEsperimento(simUniverso1);
            archivioEsperimenti.aggiungiEsperimento(simUniverso2);

            mappaPreferiti.aggiungiScoperta("Bosone di Higgs", expCMS);
            mappaPreferiti.aggiungiScoperta("Antimateria (run LHC)", runLHC1);
            mappaPreferiti.aggiungiScoperta("Quark Top", expATLAS);

            aggiornaVisteListe();
            aggiornaStato("Dati di esempio caricati.");

        } catch (DatiEsperimentoNonValidiException ex) {
            JOptionPane.showMessageDialog(this,
                    "Errore nel caricamento dei dati iniziali: " + ex.getMessage(),
                    "Errore", JOptionPane.ERROR_MESSAGE);
            aggiornaStato("Errore nel caricamento dei dati iniziali.");
        }
    }

    private void aggiornaVisteListe() {
        modelloListaEsperimenti.clear();
        modelloListaPreferiti.clear();

        for (int i = 0; i < archivioEsperimenti.dimensione(); i++) {
            Esperimento esperimento = archivioEsperimenti.getEsperimento(i);
            modelloListaEsperimenti.addElement(esperimento.descrizione());
        }

        for (String chiave : mappaPreferiti.elencoChiavi()) {
            modelloListaPreferiti.addElement(chiave);
        }
    }

    private void mostraFinestraDettaglio(Esperimento esperimento, boolean provenienteDaPreferiti) {
        if (esperimento instanceof EsperimentoCollisione) {
            new DettaglioCollisioneDialog(this, (EsperimentoCollisione) esperimento, provenienteDaPreferiti);
        } else if (esperimento instanceof EsperimentoRilevamento) {
            new DettaglioRilevamentoDialog(this, (EsperimentoRilevamento) esperimento, provenienteDaPreferiti);
        } else if (esperimento instanceof EsperimentoSimulazione) {
            new DettaglioSimulazioneDialog(this, (EsperimentoSimulazione) esperimento, provenienteDaPreferiti);
        }
    }

    // Metodi per le azioni di I/O e gestione

    private void caricaDaFile() {
        JOptionPane.showMessageDialog(this,
                "Caricamento da file non ancora implementato.",
                "Informazione", JOptionPane.INFORMATION_MESSAGE);
        aggiornaStato("Funzione di caricamento non implementata.");
    }

    private void salvaSuFile() {
        try {
            archivioEsperimenti.salvaSuFile("archivio.cern");
            mappaPreferiti.salvaSuFile("scoperte.cern");
            JOptionPane.showMessageDialog(this,
                    "Dati salvati correttamente su file.",
                    "Salvataggio completato", JOptionPane.INFORMATION_MESSAGE);
            aggiornaStato("Dati salvati su file.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Errore durante il salvataggio: " + ex.getMessage(),
                    "Errore", JOptionPane.ERROR_MESSAGE);
            aggiornaStato("Errore nel salvataggio dei dati.");
        }
    }

    private void inserisciNuovoEsperimento() {
        JOptionPane.showMessageDialog(this,
                "Inserimento nuovo esperimento non ancora implementato.",
                "Informazione", JOptionPane.INFORMATION_MESSAGE);
        aggiornaStato("Funzione di inserimento nuovo esperimento non implementata.");
    }

    private void aggiungiAiPreferiti() {
        int indice = listaEsperimenti.getSelectedIndex();
        if (indice >= 0) {
            Esperimento esperimento = archivioEsperimenti.getEsperimento(indice);
            String nomeScoperta = JOptionPane.showInputDialog(
                    this,
                    "Inserisci il nome da associare alla scoperta:",
                    "Nuova scoperta preferita",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (nomeScoperta != null && !nomeScoperta.trim().isEmpty()) {
                mappaPreferiti.aggiungiScoperta(nomeScoperta.trim(), esperimento);
                aggiornaVisteListe();
                JOptionPane.showMessageDialog(this,
                        "Esperimento aggiunto all'elenco delle scoperte preferite.",
                        "Operazione completata", JOptionPane.INFORMATION_MESSAGE);
                aggiornaStato("Scoperta \"" + nomeScoperta.trim() + "\" aggiunta ai preferiti.");
            } else {
                aggiornaStato("Nome scoperta non valido, operazione annullata.");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Seleziona prima un esperimento dall'elenco.",
                    "Nessuna selezione", JOptionPane.WARNING_MESSAGE);
            aggiornaStato("Nessun esperimento selezionato per l'aggiunta ai preferiti.");
        }
    }

    private void rimuoviDaiPreferiti() {
        int indice = listaPreferiti.getSelectedIndex();
        if (indice >= 0) {
            String chiave = modelloListaPreferiti.getElementAt(indice);
            mappaPreferiti.removeScoperta(chiave);
            aggiornaVisteListe();
            JOptionPane.showMessageDialog(this,
                    "Scoperta rimossa dalla lista dei preferiti.",
                    "Operazione completata", JOptionPane.INFORMATION_MESSAGE);
            aggiornaStato("Scoperta \"" + chiave + "\" rimossa dai preferiti.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Seleziona una voce dalla lista delle scoperte preferite.",
                    "Nessuna selezione", JOptionPane.WARNING_MESSAGE);
            aggiornaStato("Nessuna scoperta selezionata per la rimozione.");
        }
    }

    private void apriMappaIstituto() {
        final String urlIstituto =
                "https://www.google.com/maps/place/Istituto+Tecnico+Industriale+Statale+Alessandro+Rossi/"
                        + "@45.5528375,11.5532759,17.29z/data=!4m6!3m5!1s0x477f33d34ce819cb:0x43192ea25dcff37d!"
                        + "8m2!3d45.5524227!4d11.5556445!16s%2Fg%2F1hc2000m4";

        try {
            Desktop.getDesktop().browse(java.net.URI.create(urlIstituto));
            JOptionPane.showMessageDialog(this,
                    "Mappa dell'Istituto Tecnico \"Alessandro Rossi\" aperta nel browser predefinito.",
                    "Mappa aperta", JOptionPane.INFORMATION_MESSAGE);
            aggiornaStato("Mappa dell'istituto aperta nel browser.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossibile aprire automaticamente la mappa.\n"
                            + "Copia e incolla manualmente questo link nel browser:\n"
                            + urlIstituto,
                    "Errore apertura mappa", JOptionPane.ERROR_MESSAGE);
            aggiornaStato("Errore nell'apertura della mappa.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CERNGUI finestra = new CERNGUI();
            finestra.setVisible(true);
        });
    }
}
