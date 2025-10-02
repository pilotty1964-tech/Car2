package main.java.clases.dao;

import main.java.clases.model.Cars;
import main.java.clases.db.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarsDAO {
    private static final String F_ID = "CarId";
    private static final String F_Brand = "Brand";
    private static final String F_Model = "Model";
    private static final String F_LicensePlate = "LicensePlate";
    private static final String F_Year = "Year";
    private static final String F_OrderId = "OrderId";

    private static final String Q_FIND_BY_Brand = "SELECT * FROM cars WHERE Brand = ?";

    public CarsDAO() {
    }

    public List<Cars> findByBrand(String brand) throws SQLException {
        Connection connection = ConnectionManager.getInstance().getConnection();
        List<Cars> cars = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(Q_FIND_BY_Brand)) {
            statement.setString(1, brand);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    cars.add(handleResultSet(resultSet));
                }
            }
        }
        return cars;
    }

    // Добавлен комментарий
    // Метод handleResultSet
    private Cars handleResultSet(ResultSet resultSet) throws SQLException {
        int carId = resultSet.getInt(F_ID);
        String brand = resultSet.getString(F_Brand);
        String model = resultSet.getString(F_Model);
        String licensePlate = resultSet.getString(F_LicensePlate);
        int year = resultSet.getInt(F_Year);
        int orderId = resultSet.getInt(F_OrderId);
        return new Cars(carId, brand, model, licensePlate, year, orderId);
    }
}
