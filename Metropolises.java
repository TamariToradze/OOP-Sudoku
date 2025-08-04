import org.apache.commons.dbcp2.BasicDataSource;

import javax.swing.table.AbstractTableModel;
import java.sql.*;

public class Metropolises extends AbstractTableModel {
    int rows = 0;
    int cols = 3;

    BasicDataSource src;
    Connection sqlConnection;
    Statement sqlStatement;
    ResultSet res = null;

    public Metropolises() throws SQLException {
        src = new BasicDataSource();
        src.setUrl("jdbc:mysql://localhost:3306/ttora21");
        src.setUsername("root");
        src.setPassword("VashlisXe!123");
        System.out.println("Connected to database");
        sqlConnection = src.getConnection();
        sqlStatement = sqlConnection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);

    }
    public void add(String metropolis, String continent, String population){
        String query = "INSERT INTO metropolises (metropolis, continent, population) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = sqlConnection.prepareStatement(query)) {
            stmt.setString(1, metropolis);
            stmt.setString(2, continent);
            stmt.setString(3, population);

            int ar = stmt.executeUpdate();
            if (ar > 0) {
                System.out.println("Record added successfully.");
            } else {
                System.out.println("No records were added.");
            }
        } catch (SQLException ex) {
            System.err.println("Failed to add record: " + ex.getMessage());
        }
    }

    public ResultSet search(String metropolis, String continent, String population, Boolean largePopulationFlag, Boolean isFullMatch) throws SQLException {
        StringBuilder searchQuery = new StringBuilder("SELECT * FROM metropolises");
        boolean hasPopulationCondition = false;
        boolean hasContinentCondition = false;
        res = null;
        rows = 0;

// population condition
         hasPopulationCondition=populationCond(hasPopulationCondition, population, largePopulationFlag,searchQuery);

// continent condition
      hasContinentCondition=continentCond(continent,hasContinentCondition,hasPopulationCondition,searchQuery, isFullMatch);

// metropolis condition
      metropolisCond(metropolis,hasPopulationCondition, hasContinentCondition,searchQuery,isFullMatch);

        searchQuery.append(";");
        System.out.println(searchQuery.toString());
        res = sqlStatement.executeQuery(searchQuery.toString());
        while (res.next()) {
            rows++;
        }
        res.beforeFirst();
        return res;
    }
    private boolean populationCond(boolean condition, String population, Boolean largePopulationFlag,StringBuilder searchQuery) {
        if (!population.isEmpty()) {
            searchQuery.append(" WHERE population ");
            searchQuery.append(largePopulationFlag ? "> " : "<= ").append(population);
         return true;
        }
        return condition;
    }
    private boolean continentCond(String continent,boolean conditionCon,boolean conditionPop, StringBuilder searchQuery, Boolean isFullMatch) {
        if (!continent.isEmpty()) {
            if (conditionPop) {
                searchQuery.append(" AND ");
            } else {
                searchQuery.append(" WHERE ");
            }
            searchQuery.append(isFullMatch ? "continent = \"" + continent + "\"" : "continent LIKE \"%" + continent + "%\"");
            return true;
        }
        return conditionCon;
    }
    private void metropolisCond(String metropolis,boolean hasPopulationCondition,boolean hasContinentCondition,StringBuilder searchQuery, Boolean isFullMatch) {
        if (!metropolis.isEmpty()) {
            if (hasPopulationCondition || hasContinentCondition) {
                searchQuery.append(" AND ");
            } else {
                searchQuery.append(" WHERE ");
            }

            searchQuery.append(isFullMatch ? "metropolis = \"" + metropolis + "\"" : "metropolis LIKE \"%" + metropolis + "%\"");
        }
    }

    @Override
    public int getColumnCount() {
        return cols;
    }
    @Override
    public int getRowCount() {
        return rows;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        try {
            res.beforeFirst();
            for (int i = 0; i < rowIndex; i++) {
                if (!res.next()) {
                    throw new SQLException("Row index out of bounds");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

     return  forName(columnIndex);
    }

    private String forName(int columnIndex){
        String columnName;
        if (columnIndex == 1) {
            columnName = "metropolis";
        } else if (columnIndex == 2) {
            columnName = "continent";
        } else if (columnIndex == 3) {
            columnName = "population";
        } else {
            throw new IllegalArgumentException("Invalid column index");
        }

        System.out.println(columnName);

        try {
            return res.getString(columnName);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}












