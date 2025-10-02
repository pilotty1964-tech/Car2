package main.java.clases.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import main.java.clases.model.Clients;
import main.java.clases.db.ConnectionManager;

public class ClientsDAO {
    private static final String Q_FIND_BY_BUDGET =
            "SELECT c.ClientId, c.FullName, c.LicenseNumber, c.PhoneNumber, SUM(o.Price) AS TotalBudget " +
                    "FROM Clients c " +
                    "JOIN Orders o ON c.ClientId = o.ClientId " +
                    "GROUP BY c.ClientId, c.FullName, c.LicenseNumber, c.PhoneNumber " +
                    "HAVING SUM(o.Price) <= ? " +
                    "ORDER BY TotalBudget DESC"; // Сортировка по убыванию бюджета

    public ClientsDAO() {
    }

    public List<Clients> findByBudget(double budget) throws SQLException {
        Connection connection = ConnectionManager.getInstance().getConnection();
        List<Clients> clients = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(Q_FIND_BY_BUDGET)) {
            statement.setDouble(1, budget);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    clients.add(handleResultSet(resultSet));
                }
            }
        }
        return clients;
    }

    private Clients handleResultSet(ResultSet resultSet) throws SQLException {
        int clientId = resultSet.getInt("ClientId");
        String fullName = resultSet.getString("FullName");
        String licenseNumber = resultSet.getString("LicenseNumber");
        String phoneNumber = resultSet.getString("PhoneNumber");
        double totalBudget = resultSet.getDouble("TotalBudget"); // Получаем бюджет
        return new Clients(clientId, fullName, licenseNumber, phoneNumber, totalBudget); // Передаем бюджет в конструктор
    }
}
