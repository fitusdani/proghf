package basketball.gui;
//
import basketball.model.MatchStat;
import basketball.model.Player;
import basketball.model.Position;
import basketball.model.Team;
import basketball.service.DataManager;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainFrame extends JFrame {
    private final DataManager dataManager = new DataManager();
    private final JTable playerTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<Team> teamComboBox;
    private final JTextField searchField;
    private final JComboBox<Object> filterPositionCombo;
    private final JComboBox<Object> filterTeamCombo;
    private List<Player> displayedPlayers = new ArrayList<>();

    public MainFrame() {
        setTitle("Kosárlabda Nyilvántartó Rendszer");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menüsáv
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Fájl");
        JMenuItem saveItem = new JMenuItem("Mentés JSON-be");
        JMenuItem loadItem = new JMenuItem("Betöltés JSON-ből");

        saveItem.addActionListener(e -> saveFile());
        loadItem.addActionListener(e -> loadFile());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // Fő panel
        setLayout(new BorderLayout(10, 10));

        // Fejléc szűrők (Név, Poszt, Csapat)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        topPanel.add(new JLabel("Név:"));
        searchField = new JTextField(12);
        topPanel.add(searchField);

        topPanel.add(new JLabel("Poszt:"));
        filterPositionCombo = new JComboBox<>();
        filterPositionCombo.addItem("Összes poszt");
        for (Position pos : Position.values()) {
            filterPositionCombo.addItem(pos);
        }
        filterPositionCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Position) {
                    setText(((Position) value).getDisplayName());
                }
                return this;
            }
        });
        topPanel.add(filterPositionCombo);

        topPanel.add(new JLabel("Csapat:"));
        filterTeamCombo = new JComboBox<>();
        topPanel.add(filterTeamCombo);

        JButton filterBtn = new JButton("Szűrés");
        filterBtn.addActionListener(e -> applyFilters());
        topPanel.add(filterBtn);

        JButton resetBtn = new JButton("Alaphelyzet");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            filterPositionCombo.setSelectedIndex(0);
            filterTeamCombo.setSelectedIndex(0);
            updateTable(dataManager.getAllPlayers());
        });
        topPanel.add(resetBtn);

        add(topPanel, BorderLayout.NORTH);

        // JTable megjelenítés oszloptípusokkal és rendezéssel
        String[] columns = {"ID", "Név", "Poszt", "Mezszám", "Magasság (cm)", "Csapat", "Átl. Pont", "Átl. Lep.", "Átl. Gólp."};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 3:
                    case 4:
                        return Integer.class;
                    case 6:
                    case 7:
                    case 8:
                        return Double.class;
                    default:
                        return String.class;
                }
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        playerTable = new JTable(tableModel);
        playerTable.setAutoCreateRowSorter(true);
        playerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer doubleRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Double) {
                    setText(String.format("%.1f", (Double) value));
                } else {
                    super.setValue(value);
                }
            }
        };
        doubleRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        playerTable.getColumnModel().getColumn(6).setCellRenderer(doubleRenderer);
        playerTable.getColumnModel().getColumn(7).setCellRenderer(doubleRenderer);
        playerTable.getColumnModel().getColumn(8).setCellRenderer(doubleRenderer);

        add(new JScrollPane(playerTable), BorderLayout.CENTER);

        // Alsó panel: Csapatkezelés és Játékoskezelés
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));

        JPanel teamPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        teamPanel.add(new JLabel("Csapatok:"));
        teamComboBox = new JComboBox<>();
        teamPanel.add(teamComboBox);

        JButton addTeamBtn = new JButton("Új Csapat");
        addTeamBtn.addActionListener(e -> openAddTeamDialog());
        teamPanel.add(addTeamBtn);

        JButton deleteTeamBtn = new JButton("Kiválasztott Csapat Törlése");
        deleteTeamBtn.addActionListener(e -> deleteSelectedTeam());
        teamPanel.add(deleteTeamBtn);

        JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addPlayerBtn = new JButton("Új Játékos Felvétele");
        addPlayerBtn.addActionListener(e -> openAddPlayerDialog());
        playerPanel.add(addPlayerBtn);

        JButton deletePlayerBtn = new JButton("Kijelölt Játékos Törlése");
        deletePlayerBtn.addActionListener(e -> deleteSelectedPlayer());
        playerPanel.add(deletePlayerBtn);

        JButton addStatBtn = new JButton("Mérkőzésstatisztika Rögzítése");
        addStatBtn.addActionListener(e -> openAddStatDialog());
        playerPanel.add(addStatBtn);

        bottomPanel.add(teamPanel);
        bottomPanel.add(playerPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Mintaadatok betöltése induláshoz
        initSampleData();
    }

    private void initSampleData() {
        Team team1 = new Team(UUID.randomUUID().toString(), "Falco KC", "Szombathely", 1980);
        Team team2 = new Team(UUID.randomUUID().toString(), "Körmend", "Körmend", 1962);

        Player p1 = new Player(UUID.randomUUID().toString(), "Perl Zoltán", Position.SG, 9, 195, team1.getId());
        Player p2 = new Player(UUID.randomUUID().toString(), "Keller Ákos", Position.C, 14, 208, team1.getId());

        team1.addPlayer(p1);
        team1.addPlayer(p2);

        dataManager.addTeam(team1);
        dataManager.addTeam(team2);

        refreshTeamComboBoxes();
        updateTable(dataManager.getAllPlayers());
    }

    private void refreshTeamComboBoxes() {
        teamComboBox.removeAllItems();
        filterTeamCombo.removeAllItems();
        filterTeamCombo.addItem("Összes csapat");

        for (Team t : dataManager.getTeams()) {
            teamComboBox.addItem(t);
            filterTeamCombo.addItem(t);
        }
    }

    private void applyFilters() {
        String nameQuery = searchField.getText();

        Object selectedPosObj = filterPositionCombo.getSelectedItem();
        Position selectedPos = (selectedPosObj instanceof Position) ? (Position) selectedPosObj : null;

        Object selectedTeamObj = filterTeamCombo.getSelectedItem();
        String selectedTeamId = (selectedTeamObj instanceof Team) ? ((Team) selectedTeamObj).getId() : null;

        List<Player> filtered = dataManager.filterPlayers(nameQuery, selectedPos, selectedTeamId);
        updateTable(filtered);
    }

    private void updateTable(List<Player> players) {
        this.displayedPlayers = players;
        tableModel.setRowCount(0);
        for (Player p : players) {
            String teamName = dataManager.getTeams().stream()
                    .filter(t -> t.getId().equals(p.getTeamId()))
                    .map(Team::getName)
                    .findFirst().orElse("Nincs");

            tableModel.addRow(new Object[]{
                    p.getId().substring(0, 5),
                    p.getName(),
                    p.getPosition().getDisplayName(),
                    p.getJerseyNumber(),
                    p.getHeightCm(),
                    teamName,
                    p.getAveragePoints(),
                    p.getAverageRebounds(),
                    p.getAverageAssists()
            });
        }
    }

    private void deleteSelectedTeam() {
        Team selectedTeam = (Team) teamComboBox.getSelectedItem();
        if (selectedTeam == null) {
            JOptionPane.showMessageDialog(this, "Nincs kiválasztott csapat!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Biztosan törlöd a következő csapatot és minden játékosát: " + selectedTeam.getName() + "?",
                "Csapat törlése",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.removeTeam(selectedTeam.getId());
            refreshTeamComboBoxes();
            applyFilters();
        }
    }

    private void deleteSelectedPlayer() {
        int selectedRow = playerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Kattints egy játékosra a táblázatban a törléshez!");
            return;
        }

        int modelRow = playerTable.convertRowIndexToModel(selectedRow);
        Player selectedPlayer = displayedPlayers.get(modelRow);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Biztosan törlöd a játékost: " + selectedPlayer.getName() + "?",
                "Játékos törlése",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.removePlayer(selectedPlayer.getId());
            applyFilters();
        }
    }

    private void openAddTeamDialog() {
        JTextField nameField = new JTextField();
        JTextField cityField = new JTextField();
        JTextField yearField = new JTextField();

        Object[] message = {
                "Csapatnév:", nameField,
                "Város:", cityField,
                "Alapítás éve:", yearField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Új Csapat", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                String city = cityField.getText();
                int year = Integer.parseInt(yearField.getText());
                Team team = new Team(UUID.randomUUID().toString(), name, city, year);
                dataManager.addTeam(team);
                refreshTeamComboBoxes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba az adatok megadásakor!", "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAddPlayerDialog() {
        if (dataManager.getTeams().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Előbb hozz létre egy csapatot!");
            return;
        }

        JTextField nameField = new JTextField();
        JComboBox<Position> posCombo = new JComboBox<>(Position.values());
        JTextField jerseyField = new JTextField();
        JTextField heightField = new JTextField();
        JComboBox<Team> teamCombo = new JComboBox<>(dataManager.getTeams().toArray(new Team[0]));

        Object[] message = {
                "Név:", nameField,
                "Poszt:", posCombo,
                "Mezszám:", jerseyField,
                "Magasság (cm):", heightField,
                "Csapat:", teamCombo
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Új Játékos", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                Position pos = (Position) posCombo.getSelectedItem();
                int jersey = Integer.parseInt(jerseyField.getText());
                int height = Integer.parseInt(heightField.getText());
                Team selectedTeam = (Team) teamCombo.getSelectedItem();

                Player player = new Player(UUID.randomUUID().toString(), name, pos, jersey, height, selectedTeam.getId());
                selectedTeam.addPlayer(player);
                applyFilters();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba: " + ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAddStatDialog() {
        List<Player> allPlayers = dataManager.getAllPlayers();
        if (allPlayers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nincs rögzített játékos!");
            return;
        }

        JComboBox<Player> playerCombo = new JComboBox<>(allPlayers.toArray(new Player[0]));
        playerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Player) {
                    setText(((Player) value).getName());
                }
                return this;
            }
        });

        JComboBox<Team> opponentCombo = new JComboBox<>(dataManager.getTeams().toArray(new Team[0]));
        JTextField dateField = new JTextField("2026-11-17");
        JTextField pointsField = new JTextField();
        JTextField reboundsField = new JTextField();
        JTextField assistsField = new JTextField();

        Object[] message = {
                "Játékos:", playerCombo,
                "Ellenfél:", opponentCombo,
                "Dátum:", dateField,
                "Szerzett pontok:", pointsField,
                "Lepattanók:", reboundsField,
                "Gólpasszok:", assistsField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Mérkőzésstatisztika Rögzítése", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Player selectedPlayer = (Player) playerCombo.getSelectedItem();
                Team opponentTeam = (Team) opponentCombo.getSelectedItem();
                String opponent = (opponentTeam != null) ? opponentTeam.getName() : "";
                String date = dateField.getText();
                int points = Integer.parseInt(pointsField.getText());
                int rebounds = Integer.parseInt(reboundsField.getText());
                int assists = Integer.parseInt(assistsField.getText());

                MatchStat stat = new MatchStat(opponent, date, points, rebounds, assists);
                selectedPlayer.addMatchStat(stat);
                applyFilters();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba: " + ex.getMessage(), "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                dataManager.saveToFile(file);
                JOptionPane.showMessageDialog(this, "Sikeres mentés!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba a mentés során!", "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadFile() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fileChooser.getSelectedFile();
                dataManager.loadFromFile(file);
                refreshTeamComboBoxes();
                applyFilters();
                JOptionPane.showMessageDialog(this, "Sikeres betöltés!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hiba a betöltés során!", "Hiba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}