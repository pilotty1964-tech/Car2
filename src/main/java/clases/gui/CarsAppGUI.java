package main.java.clases.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import main.java.clases.model.Cars;
import main.java.clases.dao.CarsDAO;
import main.java.clases.dao.ClientsDAO;
import main.java.clases.model.Clients;
import main.java.clases.db.ConnectionManager;

import javax.swing.*;
import java.awt.*;

public class CarsAppGUI {
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableBrand;
    private DefaultTableModel tableClients; // Модель для таблицы клиентов
    private final CarsDAO carsDAO;
    private final ClientsDAO clientsDAO;
    private JTextField modelField;
    private JTextField budgetField;

    public CarsAppGUI() {
        carsDAO = new CarsDAO();
        clientsDAO = new ClientsDAO();
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Информация об автомобилях и клиентах");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLayout(new BorderLayout());

        // Создание модели таблицы для автомобилей
        String[] carColumnNames = {"ID", "Марка", "Модель", "Государственный номер", "Год изготовления", "Код заказа"};
        tableBrand = new DefaultTableModel(carColumnNames, 0);
        table = new JTable(tableBrand);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Установка цвета фона заголовка таблицы
        table.getTableHeader().setBackground(Color.YELLOW); // Установите нужный цвет
        table.getTableHeader().setForeground(Color.RED); // Установите цвет текста заголовка


        // Добавление таблицы в JScrollPane
        JScrollPane carScrollPane = new JScrollPane(table);
        frame.add(carScrollPane, BorderLayout.CENTER);
        carScrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Панель для ввода информации об автомобиле и бюджете
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.X_AXIS));

        modelField = new JTextField(10);
        modelField.setMaximumSize(modelField.getPreferredSize());
        budgetField = new JTextField(10);
        budgetField.setMaximumSize(budgetField.getPreferredSize());

        inputPanel.add(new JLabel("Введите марку автомобиля:"));
        inputPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        inputPanel.add(modelField);
        inputPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        inputPanel.add(new JLabel("Введите бюджет:"));
        inputPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        inputPanel.add(budgetField);

        frame.add(inputPanel, BorderLayout.NORTH);

        // Панель для кнопок действий
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton loadByBrand = new JButton("Загрузка авто по модели");
        JButton loadClientsByBudget = new JButton("Загрузка клиентов по бюджету");

        loadByBrand.addActionListener(e -> loadCarsByBrand());
        loadClientsByBudget.addActionListener(e -> loadClientsByBudget());

        buttonPanel.add(loadByBrand);
        buttonPanel.add(loadClientsByBudget);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private void loadCarsByBrand() {
        String brandText = modelField.getText();
        try {
            List<Cars> cars = carsDAO.findByBrand(brandText);
            tableBrand.setRowCount(0);
            if (cars.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Нет автомобилей марки: " + brandText, "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (Cars car : cars) {
                    Object[] row = {
                            car.getCarId(),
                            car.getBrand(),
                            car.getModel(),
                            car.getLicensePlate(),
                            car.getYear(),
                            car.getOrderId()
                    };
                    tableBrand.addRow(row);
                }
                clearInputFields();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Ошибка ввода данных: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadClientsByBudget() {
        String budgetText = budgetField.getText();
        try {
            double budget = Double.parseDouble(budgetText);
            List<Clients> clients = clientsDAO.findByBudget(budget);

            // Создаем новое окно для клиентов
            JFrame clientsFrame = new JFrame("Клиенты с бюджетом до: " + budget);
            clientsFrame.setSize(900, 600);
            clientsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            // Создание модели таблицы для клиентов
            String[] clientColumnNames = {"ID", "ФИО", "Номер лицензии", "Телефон", "Бюджет"};
            DefaultTableModel clientTableModel = new DefaultTableModel(clientColumnNames, 0);
            //JTable clientTable = new JTable(clientTableModel);

            JTable clientTable = new JTable(clientTableModel);
            JScrollPane clientScrollPane = new JScrollPane(clientTable);

            // Установка цвета фона заголовка таблицы
            clientTable.getTableHeader().setBackground(Color.YELLOW); // Установите нужный цвет
            clientTable.getTableHeader().setForeground(Color.RED); // Установите цвет текста заголовка

            if (clients.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Нет клиентов с бюджетом до: " + budget, "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (Clients client : clients) {
                    Object[] row = {
                            client.getClientId(),
                            client.getFullName(),
                            client.getLicenseNumber(),
                            client.getPhoneNumber(),
                            client.getTotalBudget()
                    };
                    clientTableModel.addRow(row);
                }
                // Добавляем таблицу клиентов в новое окно
                clientsFrame.add(clientScrollPane);
                clientsFrame.setLocationRelativeTo(null);
                clientsFrame.setVisible(true); // Показываем новое окно
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Введите корректный бюджет.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Ошибка ввода данных: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearInputFields() {
        modelField.setText("");
        budgetField.setText("");
    }
}

