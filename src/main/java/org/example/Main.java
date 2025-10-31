package org.example;

import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger ERROR_LOG = LoggerFactory.getLogger(Main.class);
    private static final Logger INPUT_LOG = LoggerFactory.getLogger("USER_INPUT");
    private static List<Car> cars = Collections.synchronizedList(new ArrayList<>());
    private static List<Client> clients = Collections.synchronizedList(new ArrayList<>());
    private static List<LeasingContract> contracts = Collections.synchronizedList(new ArrayList<>());

    private static volatile boolean dataLoaded = false;

    private static final String DB_NAME = "autoleasing";
    private static final String DB_URL = "jdbc:postgresql://localhost:5433/";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgres";

    public static void main(String[] args) {

        Thread dbThread = new Thread(() -> {
            try {
                checkAndCreateDatabase();
            } catch (SQLException e) {
                System.out.println("Ошибка при создании БД: " + e.getMessage());
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            }
        }, "DB-Init-Thread");
        dbThread.start();


        try {
            dbThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Инициализация БД прервана.");
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }

        loadCars();
        loadClients();
        loadContracts();

        dataLoaded = true;

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("=== АВТОЛИЗИНГ ===");
            System.out.println("1. Управление автомобилями");
            System.out.println("2. Управление клиентами");
            System.out.println("3. Управление договорами");
            System.out.println("4. Управление платежами");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод. Попробуйте снова.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }

            if (!dataLoaded && choice != 0) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }

            switch (choice) {
                case 1:
                    carsMenu(scanner);
                    break;
                case 2:
                    clientsMenu(scanner);
                    break;
                case 3:
                    contractsMenu(scanner);
                    break;
                case 4:
                    paymentsMenu(scanner);
                    break;
                case 0:
                    System.out.println("Выход из программы.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор!");
                    break;
            }
        }
    }


    private static void carsMenu(Scanner scanner) {
        while (true) {
            System.out.println("=== АВТОМОБИЛИ ===");
            System.out.println("1. Добавить автомобиль");
            System.out.println("2. Список всех автомобилей");
            System.out.println("3. Поиск по критериям");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }
            switch (choice) {
                case 0:
                    return;
                case 1:
                    addCarInteractive(scanner);
                    break;
                case 2:
                    synchronized (cars) {
                        if (cars.isEmpty()) {
                            System.out.println("Список автомобилей пуст.");
                        } else {
                            int index = 1;
                            for (Car c : cars) {
                                System.out.println(index + ". " + c.toString());
                                index++;
                            }
                        }
                    }
                    break;
                case 3:
                    System.out.print("Введите критерий поиска (марка, модель или год): ");
                    String search = scanner.nextLine();
                    INPUT_LOG.info("Пользователь ввёл критерий поиска: {}", search);
                    synchronized (cars) {
                        boolean found = false;
                        for (Car c : cars) {
                            if (c.getBrand().contains(search) || c.getModel().contains(search) || String.valueOf(c.getYear()).contains(search)) {
                                System.out.println(c.toString());
                                found = true;
                            }
                        }
                        if (!found) {
                            System.out.println("Автомобили не найдены.");
                        }
                    }
                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private static void clientsMenu(Scanner scanner) {
        while (true) {
            System.out.println("=== КЛИЕНТЫ ===");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Список клиентов");
            System.out.println("3. Поиск по ФИО/Паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }
            switch (choice) {
                case 0:
                    return;
                case 1:
                    addClientInteractive(scanner);
                    break;
                case 2:
                    synchronized (clients) {
                        if (clients.isEmpty()) {
                            System.out.println("Список клиентов пуст.");
                        } else {
                            for (Client c : clients) {
                                System.out.println(c.toString());
                            }
                        }
                    }
                    break;
                case 3:
                    System.out.print("Введите ФИО или паспорт для поиска: ");
                    String search = scanner.nextLine();
                    INPUT_LOG.info("Пользователь ввёл ФИО или паспорт для поиска: {}", search);
                    synchronized (clients) {
                        boolean found = false;
                        for (Client c : clients) {
                            if (c.getFullName().contains(search) || String.valueOf(c.getPassportNumber()).contains(search)) {
                                System.out.println(c.toString());
                                found = true;
                            }
                        }
                        if (!found) {
                            System.out.println("Клиент не найден");
                        }
                    }
                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private static void contractsMenu(Scanner scanner) {
        while (true) {
            System.out.println("=== ДОГОВОРЫ ===");
            System.out.println("1. Создать договор");
            System.out.println("2. Активные договоры");
            System.out.println("3. История по клиенту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }
            switch (choice) {
                case 0:
                    return;
                case 1:
                    createContractInteractive(scanner);
                    break;
                case 2:
                    synchronized (contracts) {
                        boolean found = false;
                        for (LeasingContract c : contracts) {
                            if (c.isStatus()) {
                                printContractSummary(c);
                                found = true;
                            }
                        }
                        if (!found) {
                            System.out.println("Активные договоры не найдены.");
                        }
                    }
                    break;
                case 3:
                    System.out.print("Введите ID клиента: ");
                    long clientIdSearch;
                    try {
                        clientIdSearch = Long.parseLong(scanner.nextLine());
                        INPUT_LOG.info("Пользователь ввёл ID клиента: {}", clientIdSearch);
                    } catch (NumberFormatException e) {
                        System.out.println("Некорректный ID.");
                        ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                        break;
                    }
                    synchronized (contracts) {
                        boolean found = false;
                        for (LeasingContract c : contracts) {
                            if (c.getClient().getId() == clientIdSearch) {
                                printContractFull(c);
                                found = true;
                            }
                        }
                        if (!found) {
                            System.out.println("Договоры не найдены.");
                        }
                    }
                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private static void paymentsMenu(Scanner scanner) {
        while (true) {
            System.out.println("=== ПЛАТЕЖИ ===");
            System.out.println("1. Зарегистрировать платёж");
            System.out.println("2. История по договору");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }
            switch (choice) {
                case 0:
                    return;
                case 1:
                    System.out.print("Введите номер договора: ");
                    int contractNum;
                    try {
                        contractNum = Integer.parseInt(scanner.nextLine());
                        INPUT_LOG.info("Пользователь ввёл номер договора: {}", contractNum);
                    } catch (NumberFormatException e) {
                        System.out.println("Некорректный номер договора.");
                        ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                        break;
                    }
                    System.out.print("Введите сумму платежа: ");
                    BigDecimal paymentAmount;
                    try {
                        paymentAmount = new BigDecimal(scanner.nextLine());
                        INPUT_LOG.info("Пользователь ввёл сумму платежа: {}", paymentAmount);
                    } catch (NumberFormatException e) {
                        System.out.println("Некорректная сумма.");
                        ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                        break;
                    }
                    processPayment(contractNum, paymentAmount);
                    break;
                case 2:
                    System.out.print("Введите номер договора: ");
                    int contractNumSearch;
                    try {
                        contractNumSearch = Integer.parseInt(scanner.nextLine());
                        INPUT_LOG.info("Пользователь ввёл номер договора: {}", contractNumSearch);
                    } catch (NumberFormatException e) {
                        System.out.println("Некорректный номер договора.");
                        ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                        break;
                    }
                    synchronized (contracts) {
                        LeasingContract contract = null;
                        for (LeasingContract c : contracts) {
                            if (c.getContractNumber() == contractNumSearch) {
                                contract = c;
                                break;
                            }
                        }
                        if (contract != null) {
                            printContractFull(contract);
                        } else {
                            System.out.println("История платежей не найдена.");
                        }
                    }
                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }


    private static void addCarInteractive(Scanner scanner) {
        String vin;
        boolean isNotValid = true;
        do {
            System.out.print("Введите VIN (17 символов): ");
            vin = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл VIN: {}", vin);
            if (vin.length() == 17 && vin.matches("^[a-zA-Z0-9]+$")) {
                final String vinToCheck = vin;
                boolean vinExists = cars.stream().anyMatch(c -> c.getVIN().equals(vinToCheck));
                if (vinExists) {
                    System.out.println("Автомобиль с таким VIN уже существует!");
                } else {
                    isNotValid = false;
                }
            } else {
                System.out.println("VIN должен быть длиной 17 символов и содержать только буквы латинского алфавита и цифры!");
            }
        } while (isNotValid);

        String brand;
        do {
            System.out.print("Марка: ");
            brand = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл марку: {}", brand);
        } while (brand == null || brand.isEmpty());

        String model;
        do {
            System.out.print("Модель: ");
            model = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл модель: {}", model);
        } while (model == null || model.isEmpty());

        int year = 0;
        boolean rightYear = false;
        do {
            System.out.print("Год выпуска: ");
            try {
                year = Integer.parseInt(scanner.nextLine());
                INPUT_LOG.info("Пользователь ввёл год: {}", year);
            } catch (NumberFormatException e) {
                System.out.println("Некорректный год.");
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                continue;
            }
            if (year >= 2000 && year <= 2025) {
                rightYear = true;
            } else {
                System.out.println("Год выпуска должен быть между 2000 и 2025!");
            }
        } while (!rightYear);

        year = Integer.parseInt(String.valueOf(year));

        BigDecimal price = null;
        boolean rightPrice = false;
        do {
            System.out.print("Стоимость: ");
            try {
                price = new BigDecimal(scanner.nextLine());
                INPUT_LOG.info("Пользователь ввёл стоимость: {}", price);
                if (price.compareTo(BigDecimal.ZERO) > 0) {
                    rightPrice = true;
                } else System.out.println("Стоимость должна быть больше 0!");
            } catch (NumberFormatException _) {
                System.out.println("Ошибка: введите корректное число (например, 1000 или 1000.50)! Попробуйте снова.");
            }
        } while (!rightPrice);

        boolean status = true;
        Car car = new Car(vin, brand, model, year, price, status);
        cars.add(car);

        saveCar(car);
        System.out.println("Автомобиль добавлен! (Статус: " + (status ? "доступен" : "в лизинге") + ")");
    }

    private static void addClientInteractive(Scanner scanner) {
        String fio;
        do {
            System.out.print("ФИО: ");
            fio = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл ФИО: {}", fio);
        } while (fio == null || fio.isEmpty());

        String passportStr;
        boolean isNotValid = true;
        do {
            System.out.print("Паспорт (10 цифр): ");
            passportStr = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл паспорт: {}", passportStr);
            if (passportStr.matches("^[0-9]{10}$")) {
                final String passportToCheck = passportStr;
                boolean passportExists = clients.stream().anyMatch(c -> String.valueOf(c.getPassportNumber()).equals(passportToCheck));
                if (passportExists) {
                    System.out.println("Пользователь с таким паспортом уже существует!");
                } else {
                    isNotValid = false;
                }
            } else {
                System.out.println("Паспорт должен состоять из 10 цифр!");
            }
        } while (isNotValid);

        int passport = Integer.parseInt(passportStr);

        String phoneNumber;
        boolean isNotValid2 = true;
        do {
            System.out.print("Телефон (+7XXXXXXXXXX): ");
            phoneNumber = scanner.nextLine();
            INPUT_LOG.info("Пользователь ввёл номер телефона: {}", passport);
            if (phoneNumber.matches("^\\+7[0-9]{10}$")) {
                final String phoneToCheck = phoneNumber;
                boolean phoneExists = clients.stream().anyMatch(c -> c.getPhoneNumber().equals(phoneToCheck));
                if (phoneExists) {
                    System.out.println("Пользователь с таким номером уже существует!");
                } else {
                    isNotValid2 = false;
                }
            } else {
                System.out.println("Телефон должен быть в формате +7XXXXXXXXXX!");
            }
        } while (isNotValid2);

        long clientId = clients.size() + 1;
        Client client = new Client(clientId, fio, passport, phoneNumber);
        clients.add(client);

        saveClient(client);
        System.out.println("Клиент добавлен! (ID: " + clientId + ")");
    }

    private static void createContractInteractive(Scanner scanner) {
        System.out.print("Введите ID, ФИО или телефон клиента: ");
        String clientSearch = scanner.nextLine();
        INPUT_LOG.info("Пользователь ввёл ID, ФИО или телефон клиента: {}", clientSearch);
        Client selectedClient = null;
        synchronized (clients) {
            for (Client c : clients) {
                if (String.valueOf(c.getId()).contains(clientSearch) ||
                        c.getFullName().contains(clientSearch) ||
                        c.getPhoneNumber().contains(clientSearch)) {
                    selectedClient = c;
                    break;
                }
            }
        }
        if (selectedClient == null) {
            System.out.println("Клиент не найден!");
            return;
        }

        System.out.println("Доступные автомобили:");
        List<Car> availableCars = new ArrayList<>();
        synchronized (cars) {
            int index = 1;
            for (Car c : cars) {
                if (c.getStatus()) {
                    availableCars.add(c);
                    System.out.println(index + ". " + c);
                    index++;
                }
            }
        }
        if (availableCars.isEmpty()) {
            System.out.println("Нет доступных автомобилей!");
            return;
        }

        System.out.print("Выберите автомобиль (введите номер): ");
        int carIndex;
        try {
            carIndex = Integer.parseInt(scanner.nextLine());
            INPUT_LOG.info("Пользователь ввёл индекс автомобиля: {}", carIndex);
        } catch (NumberFormatException e) {
            System.out.println("Неверный выбор автомобиля!");
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            return;
        }
        if (carIndex < 1 || carIndex > availableCars.size()) {
            System.out.println("Неверный выбор автомобиля!");
            return;
        }
        Car selectedCar = availableCars.get(carIndex - 1);

        System.out.print("Срок (мес.): ");
        int months;
        try {
            months = Integer.parseInt(scanner.nextLine());
            INPUT_LOG.info("Пользователь ввёл срок (мес.): {}", months);
        } catch (NumberFormatException e) {
            System.out.println("Некорректный срок.");
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            return;
        }

        System.out.print("Первоначальный взнос: ");
        BigDecimal firstPayment;
        try {
            firstPayment = new BigDecimal(scanner.nextLine());
            INPUT_LOG.info("Пользователь ввёл первоначальный взнос: {}", firstPayment);
        } catch (NumberFormatException e) {
            System.out.println("Некорректная сумма взноса.");
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            return;
        }

        System.out.print("Процентная ставка: ");
        int percent;
        try {
            percent = Integer.parseInt(scanner.nextLine());
            INPUT_LOG.info("Пользователь ввёл процентную ставку: {}", percent);
        } catch (NumberFormatException e) {
            System.out.println("Некорректная ставка.");
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            return;
        }

        BigDecimal creditAmount = selectedCar.getPrice().subtract(firstPayment);
        double monthlyRate = percent / 100.0 / 12;
        if (monthlyRate == 0) {
            System.out.println("Ставка 0% — аннуитет не применяется.");
            return;
        }
        BigDecimal monthlyPayment = creditAmount.multiply(
                BigDecimal.valueOf(monthlyRate / (1 - Math.pow(1 + monthlyRate, -months)))
        ).setScale(2, BigDecimal.ROUND_HALF_UP);

        int contractNumber = contracts.size() + 1;

        List<Payment> payments = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD)) {
            String insertSQL = "INSERT INTO payments (contract_number, payment_number, amount, status) VALUES (?, ?, ?, ?) " +
                    "ON CONFLICT (contract_number, payment_number) DO UPDATE SET amount = EXCLUDED.amount, status = EXCLUDED.status";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                for (int i = 1; i <= months; i++) {
                    Payment p = new Payment(i, monthlyPayment, false);
                    payments.add(p);

                    pstmt.setInt(1, contractNumber);
                    pstmt.setInt(2, i);
                    pstmt.setBigDecimal(3, monthlyPayment);
                    pstmt.setBoolean(4, false);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении графика платежей: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            return;
        }

        LeasingContract contract = new LeasingContract(contractNumber, selectedCar, selectedClient, months, firstPayment, percent, true);
        contract.setPayments(payments);
        contracts.add(contract);

        saveContractToFile(contract);

        selectedCar.setStatus(false);
        updateCarStatus(selectedCar);

        System.out.println("Договор создан! Номер: " + contractNumber);
        System.out.println("Ежемесячный платёж: " + monthlyPayment + " ₽");
    }

    private static void saveContractToFile(LeasingContract contract) {
        String filename = "contract_" + contract.getContractNumber() + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write(contract.toString());
            bw.newLine();
            for (Payment p : contract.getPayments()) {
                bw.write("  Платёж " + p.getPaymentsNumber() + ": " + p.getAmount() + " ₽ — " + (p.isStatus() ? "оплачен" : "ожидает"));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении договора в файл: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }
    }

    private static void printContractSummary(LeasingContract c) {
        System.out.println("=== ДОГОВОР " + c.getContractNumber() + " ===");
        System.out.println("Клиент: " + c.getClient().getFullName() + " (ID: " + c.getClient().getId() + ")");
        System.out.println("Автомобиль: " + c.getCar().getBrand() + " " + c.getCar().getModel() + " VIN: " + c.getCar().getVIN());
        System.out.println("Стоимость: " + c.getCar().getPrice() + " ₽; Ставка: " + c.getPercent() + "%; Срок: " + c.getMonth() + " мес.");
        System.out.println("Статус: " + (c.isStatus() ? "активен" : "закрыт"));
    }

    private static void printContractFull(LeasingContract c) {
        System.out.println("=== ДОГОВОР " + c.getContractNumber() + " ===");
        System.out.println("Клиент:");
        System.out.println("ФИО: " + c.getClient().getFullName());
        System.out.println("ID: " + c.getClient().getId());
        System.out.println("Телефон: " + c.getClient().getPhoneNumber());
        System.out.println("Паспорт: " + c.getClient().getPassportNumber());
        System.out.println("Автомобиль:");
        System.out.println("Марка: " + c.getCar().getBrand());
        System.out.println("Модель: " + c.getCar().getModel());
        System.out.println("VIN: " + c.getCar().getVIN());
        System.out.println("Год: " + c.getCar().getYear());
        System.out.println("Стоимость: " + c.getCar().getPrice() + " ₽");
        System.out.println("Взнос: " + c.getFirstPayment());
        System.out.println("Ставка: " + c.getPercent() + "% годовых");
        System.out.println("Срок: " + c.getMonth() + " мес.");
        System.out.println("Платежи:");
        for (Payment p : c.getPayments()) {
            System.out.println(p.toString());
        }
        System.out.println("Статус: " + (c.isStatus() ? "активен" : "закрыт"));
    }


    private static void checkAndCreateDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL + "postgres", DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + DB_NAME + "'")) {
            if (!rs.next()) {
                stmt.executeUpdate("CREATE DATABASE " + DB_NAME);
            }
        }

        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS cars (" +
                    "vin VARCHAR(17) PRIMARY KEY, " +
                    "brand VARCHAR(255), " +
                    "model VARCHAR(255), " +
                    "year INT, " +
                    "price DECIMAL, " +
                    "status BOOLEAN)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS clients (" +
                    "id BIGINT PRIMARY KEY, " +
                    "full_name VARCHAR(255), " +
                    "passport_number VARCHAR(20), " +
                    "phone_number VARCHAR(20))");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS payments (" +
                    "contract_number INT, " +
                    "payment_number INT, " +
                    "amount DECIMAL, " +
                    "status BOOLEAN, " +
                    "PRIMARY KEY (contract_number, payment_number))");
        }
    }

    private static void loadCars() {
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM cars")) {
            while (rs.next()) {
                String vin = rs.getString("vin");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                int year = rs.getInt("year");
                BigDecimal price = rs.getBigDecimal("price");
                boolean status = rs.getBoolean("status");
                cars.add(new Car(vin, brand, model, year, price, status));
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при загрузке автомобилей: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }
    }

    private static void loadClients() {
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM clients")) {
            while (rs.next()) {
                long id = rs.getLong("id");
                String fullName = rs.getString("full_name");

                String passportStr = rs.getString("passport_number");
                int passportNumber = 0;
                try {
                    passportNumber = Integer.parseInt(passportStr);
                } catch (NumberFormatException ignored) {ERROR_LOG.error("Ошибка: {}", ignored.getMessage(), ignored);}
                String phoneNumber = rs.getString("phone_number");
                clients.add(new Client(id, fullName, passportNumber, phoneNumber));
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при загрузке клиентов: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }
    }

    private static void loadContracts() {
        File dir = new File(".");
        File[] contractFiles = dir.listFiles((d, name) -> name.matches("contract_\\d+\\.txt"));
        if (contractFiles == null || contractFiles.length == 0) {
            return;
        }

        for (File file : contractFiles) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String header = br.readLine();
                if (header == null || !header.startsWith("[Номер: ")) continue;

                String[] parts = header.split(" ");
                int contractNumber = Integer.parseInt(parts[1].replace("]", ""));
                String vin = parts[3];
                long clientId = Long.parseLong(parts[5]);
                int months = Integer.parseInt(parts[7]);
                BigDecimal firstPayment = new BigDecimal(parts[9]);
                int percent = Integer.parseInt(parts[11]);
                boolean status = parts[13].equals("активен");

                Car car = null;
                synchronized (cars) {
                    car = cars.stream().filter(c -> c.getVIN().equals(vin)).findFirst().orElse(null);
                }
                Client client = null;
                synchronized (clients) {
                    client = clients.stream().filter(c -> c.getId() == clientId).findFirst().orElse(null);
                }
                if (car == null || client == null) continue;

                LeasingContract contract = new LeasingContract(contractNumber, car, client, months, firstPayment, percent, status);

                List<Payment> payments = new ArrayList<>();
                try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
                     PreparedStatement pstmt = conn.prepareStatement(
                             "SELECT payment_number, amount, status FROM payments WHERE contract_number = ? ORDER BY payment_number")) {
                    pstmt.setInt(1, contractNumber);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            payments.add(new Payment(
                                    rs.getInt("payment_number"),
                                    rs.getBigDecimal("amount"),
                                    rs.getBoolean("status")
                            ));
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Ошибка загрузки платежей для договора " + contractNumber);
                    ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                }
                contract.setPayments(payments);
                contracts.add(contract);

            } catch (IOException | NumberFormatException e) {
                System.out.println("Ошибка при чтении файла договора: " + file.getName());
                ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
            }
        }
    }

    private static void saveCar(Car car) {
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO cars (vin, brand, model, year, price, status) VALUES (?, ?, ?, ?, ?, ?)" +
                             " ON CONFLICT (vin) DO UPDATE SET brand = EXCLUDED.brand, model = EXCLUDED.model, year = EXCLUDED.year, price = EXCLUDED.price, status = EXCLUDED.status")) {
            pstmt.setString(1, car.getVIN());
            pstmt.setString(2, car.getBrand());
            pstmt.setString(3, car.getModel());
            pstmt.setInt(4, car.getYear());
            pstmt.setBigDecimal(5, car.getPrice());
            pstmt.setBoolean(6, car.getStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении автомобиля: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }
    }

    private static void saveClient(Client client) {
        try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO clients (id, full_name, passport_number, phone_number) VALUES (?, ?, ?, ?)" +
                             " ON CONFLICT (id) DO UPDATE SET full_name = EXCLUDED.full_name, passport_number = EXCLUDED.passport_number, phone_number = EXCLUDED.phone_number")) {
            pstmt.setLong(1, client.getId());
            pstmt.setString(2, client.getFullName());

            pstmt.setString(3, String.valueOf(client.getPassportNumber()));
            pstmt.setString(4, client.getPhoneNumber());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении клиента: " + e.getMessage());
            ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
        }
    }

    private static void updateCarStatus(Car car) {
        saveCar(car);
    }

    private static void processPayment(int contractNum, BigDecimal paymentAmount) {
        synchronized (contracts) {
            LeasingContract contract = contracts.stream()
                    .filter(c -> c.getContractNumber() == contractNum)
                    .findFirst().orElse(null);

            if (contract == null) {
                System.out.println("Договор не найден.");
                return;
            }

            boolean updated = false;
            boolean allPaid = true;

            for (Payment p : contract.getPayments()) {
                if (!p.isStatus() && paymentAmount.compareTo(p.getAmount()) == 0) {
                    p.setStatus(true);
                    updated = true;

                    try (Connection conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USER, DB_PASSWORD);
                         PreparedStatement pstmt = conn.prepareStatement(
                                 "UPDATE payments SET status = true WHERE contract_number = ? AND payment_number = ?")) {
                        pstmt.setInt(1, contractNum);
                        pstmt.setInt(2, p.getPaymentsNumber());
                        pstmt.executeUpdate();
                    } catch (SQLException e) {
                        System.out.println("Ошибка обновления статуса платежа: " + e.getMessage());
                        ERROR_LOG.error("Ошибка: {}", e.getMessage(), e);
                    }
                }
                if (!p.isStatus()) allPaid = false;
            }

            if (updated) {
                if (allPaid) {
                    contract.setStatus(false);
                    contract.getCar().setStatus(true);
                    updateCarStatus(contract.getCar());
                }
                saveContractToFile(contract);
                System.out.println("Платеж обработан.");
            } else {
                System.out.println("Платеж не соответствует требуемой сумме.");
            }
        }
    }
}
