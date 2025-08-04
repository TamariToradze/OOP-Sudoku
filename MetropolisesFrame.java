import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

import javax.swing.table.DefaultTableModel;

public class MetropolisesFrame extends JFrame {
    private JTextField metropolis;
    private JTextField continent;
    private JTextField population;
    private JComboBox<String> populationSelector;
    private JComboBox<String> matchSelector;
    private JButton addButton;
    private JButton searchButton;
    private Metropolises data;
    private ResultSet result;
    private final String[] cols = {"Metropolis", "Continent", "Population"};
    private DefaultTableModel tableModel;

    public MetropolisesFrame() throws SQLException {
        setTitle("Metropolises");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout((new BorderLayout(4, 4)));
        Box verticalBox = Box.createVerticalBox();
        forTop();
        forButtons(verticalBox);
        forOptions(verticalBox);
        forTable();
        addButton.addActionListener(e -> {
            tableModel.setRowCount(0);
            String metro = metropolis.getText();
            String cont = continent.getText();
            String pop = population.getText();
            data.add(metro, cont, pop);
            tableModel.addRow(new Object[] {metro, cont, pop}); });

        searchButton.addActionListener(e -> {
            tableModel.setRowCount(0);
            Boolean bigPopulation = Objects.requireNonNull(populationSelector.getSelectedItem()).equals("Populations Larger Than");
            Boolean checkExactMatch = Objects.requireNonNull(matchSelector.getSelectedItem()).equals("Exact Match");

            try {
                result = data.search(metropolis.getText(), continent.getText(), population.getText(), bigPopulation, checkExactMatch);
                while (result.next()) {
                    tableModel.addRow(new Object[]{result.getString("metropolis"),
                            result.getString("continent"),
                            result.getString("population")});

                }
            } catch (SQLException sqlException) {
                throw new RuntimeException("Database query failed", sqlException);
            }
        });

        pack();
        setVisible(true);
    }

    public void forTop() {
        JPanel p = new JPanel();
        metropolis = new JTextField(16);
        p.add(new JLabel(" Metropolis: "));
        p.add(metropolis);

        continent = new JTextField(16);
        p.add(new JLabel(" Continent: "));
        p.add(continent);

        population = new JTextField(16);
        p.add(new JLabel(" Population: "));
        p.add(population);
        add(p, BorderLayout.NORTH);
    }
    public void forTable() throws SQLException {
        data = new Metropolises();
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        add(table, BorderLayout.CENTER);
    }
    public void forButtons(Box verticalBox){
        addButton = new JButton("Add");
        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchButton = new JButton("Search");
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        verticalBox.add(addButton);
        verticalBox.add(searchButton);
    }
    public void forOptions(Box verticalBox){
        Box searchOptions = Box.createVerticalBox();
        searchOptions.setBorder(new TitledBorder("Search Options"));
        populationSelector = new JComboBox<>(new String[] {"Populations Larger Than", "Populations Smaller Than"});
        populationSelector.setAlignmentX(Component.LEFT_ALIGNMENT);
        matchSelector = new JComboBox<>(new String[] {"Exact Match", "Partial Match"});
        matchSelector.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchOptions.add(populationSelector);
        searchOptions.add(matchSelector);
        verticalBox.add(searchOptions);
        add(verticalBox, BorderLayout.EAST);
    }

    public static void main(String[]args) throws SQLException {
        try {
            //UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.getLookAndFeelDefaults()
                    .put("defaultFont", new Font("Arial", Font.BOLD, 14));
        } catch (Exception ignored) {
        }

        MetropolisesFrame frame = new MetropolisesFrame();
        frame.setVisible(true);
    }
}