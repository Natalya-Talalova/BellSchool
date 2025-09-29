package org.example;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    private static List<Car> cars = Collections.synchronizedList(new ArrayList<>());
    private static List<Client> clients = Collections.synchronizedList(new ArrayList<>());
    private static List<LeasingContract> contracts = Collections.synchronizedList(new ArrayList<>());

    private static ExecutorService executor = Executors.newFixedThreadPool(4);
    private static volatile boolean dataLoaded = false;
    private static CountDownLatch latch = new CountDownLatch(3);

    public static void main(String[] args) {
        executor.submit(() -> {
            loadCars();
            latch.countDown();
        });
        executor.submit(() -> {
            loadClients();
            latch.countDown();
        });
        executor.submit(() -> {
            loadContracts();
            latch.countDown();
        });
        executor.submit(() -> {
            try {
                latch.await();
                dataLoaded = true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        while (true) {
            System.out.println("=== АВТОЛИЗИНГ ===");
            System.out.println("1. Управление автомобилями");
            System.out.println("2. Управление клиентами");
            System.out.println("3. Управление договорами");
            System.out.println("4. Управление платежами");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            Scanner scanner = new Scanner(System.in);
            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("Неверный ввод. Попробуйте снова.");
                continue;
            }

            if (!dataLoaded && choice != 0) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }

            switch (choice) {
                case 1:
                    while (true) {
                        System.out.println("=== АВТОМОБИЛИ ===");
                        System.out.println("1. Добавить автомобиль");
                        System.out.println("2. Список всех автомобилей");
                        System.out.println("3. Поиск по критериям");
                        System.out.println("0. Назад");
                        System.out.print("Выберите действие: ");
                        choice = scanner.nextInt();
                        switch (choice) {
                            case 0:
                                break;
                            case 1:
                                scanner.nextLine();
                                String vin;
                                boolean isNotValid = true;
                                do {
                                    System.out.print("Введите VIN (17 символов): ");
                                    vin = scanner.nextLine();
                                    if (vin.length() == 17 && vin.matches("^[a-zA-Z0-9]+$")) {
                                        // Создаем локальную константу для использования в лямбда-выражении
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
                                } while (brand == null || brand.isEmpty());
                                String model;
                                do {
                                    System.out.print("Модель: ");
                                    model = scanner.nextLine();
                                } while (model == null || model.isEmpty());
                                int year;
                                boolean rightYear = false;
                                do {
                                    System.out.print("Год выпуска: ");
                                    year = scanner.nextInt();
                                    if (year >= 2000 && year <= 2025) {
                                        rightYear = true;
                                    } else System.out.println("Год выпуска должен быть между 2000 и 2025!");
                                } while (!rightYear);
                                scanner.nextLine();
                                BigDecimal price = null;
                                boolean rightPrice = false;
                                do {
                                    System.out.print("Стоимость: ");
                                    try {
                                        price = new BigDecimal(scanner.nextLine());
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
                                executor.submit(Main::saveCars);
                                System.out.println("Автомобиль добавлен! (Статус: " + (status ? "доступен" : "в лизинге") + ")");
                                break;
                            case 2:
                                synchronized (cars) {
                                    if (cars.isEmpty()) {
                                        System.out.println("Список автомобилей пуст.");
                                    } else {
                                        for (int i = 0; i < cars.size(); i++) {
                                            System.out.println((i + 1) + ". " + cars.get(i).toString());
                                        }
                                    }
                                }
                                break;
                            case 3:
                                scanner.nextLine();
                                System.out.print("Введите критерий поиска (марка, модель или год): ");
                                String search = scanner.nextLine();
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
                        }
                        if (choice == 0) {
                            break;
                        }
                    }
                    break;
                case 2:
                    while (true) {
                        System.out.println("=== КЛИЕНТЫ ===");
                        System.out.println("1. Добавить клиента");
                        System.out.println("2. Список клиентов");
                        System.out.println("3. Поиск по ФИО/Паспорту");
                        System.out.println("0. Назад");
                        System.out.print("Выберите действие: ");
                        choice = scanner.nextInt();
                        switch (choice) {
                            case 0:
                                break;
                            case 1:
                                scanner.nextLine();
                                String fio;
                                do {
                                    System.out.print("ФИО: ");
                                    fio = scanner.nextLine();
                                } while (fio == null || fio.isEmpty());
                                int passport;
                                boolean isNotValid = true;
                                do {
                                    System.out.print("Паспорт (10 цифр): ");
                                    passport = scanner.nextInt();
                                    scanner.nextLine();
                                    if (String.valueOf(passport).length() == 10 && String.valueOf(passport).matches("^[0-9]+$")) {
                                        final int passportToCheck = passport; // Локальная константа
                                        boolean passportExists = clients.stream().anyMatch(c -> c.getPassportNumber() == passportToCheck);
                                        if (passportExists) {
                                            System.out.println("Пользователь с таким паспортом уже существует!");
                                        } else {
                                            isNotValid = false;
                                        }
                                    } else {
                                        System.out.println("Паспорт должен состоять из 10 цифр!");
                                    }
                                } while (isNotValid);
                                String phoneNumber;
                                boolean isNotValid2 = true;
                                do {
                                    System.out.print("Телефон (+7XXXXXXXXXX): ");
                                    phoneNumber = scanner.nextLine();
                                    if (phoneNumber.matches("^\\+7[0-9]{10}$")) {
                                        final String phoneToCheck = phoneNumber; // Локальная константа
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
                                executor.submit(Main::saveClients);
                                System.out.println("Клиент добавлен! (ID: " + clientId + ")");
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
                                scanner.nextLine();
                                System.out.print("Введите ФИО или паспорт для поиска: ");
                                String search = scanner.nextLine();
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
                        }
                        if (choice == 0) {
                            break;
                        }
                    }
                    break;
                case 3:
                    while (true) {
                        System.out.println("=== ДОГОВОРЫ ===");
                        System.out.println("1. Создать договор");
                        System.out.println("2. Активные договоры");
                        System.out.println("3. История по клиенту");
                        System.out.println("0. Назад");
                        System.out.print("Выберите действие: ");
                        choice = scanner.nextInt();
                        switch (choice) {
                            case 0:
                                break;
                            case 1:
                                scanner.nextLine();
                                // Выбор клиента
                                System.out.print("Введите ID, ФИО или телефон клиента: ");
                                String clientSearch = scanner.nextLine();
                                Client selectedClient = null;
                                synchronized (clients) {
                                    for (Client c : clients) {
                                        if (String.valueOf(c.getId()).contains(clientSearch) || c.getFullName().contains(clientSearch) || c.getPhoneNumber().contains(clientSearch)) {
                                            selectedClient = c;
                                            break;
                                        }
                                    }
                                }
                                if (selectedClient == null) {
                                    System.out.println("Клиент не найден!");
                                    break;
                                }

                                // Выбор автомобиля
                                System.out.println("Доступные автомобили:");
                                List<Car> availableCars = new ArrayList<>();
                                synchronized (cars) {
                                    int index = 1;
                                    for (Car c : cars) {
                                        if (c.getStatus()) {
                                            availableCars.add(c);
                                            System.out.println(index + ". " + c.getBrand() + " " + c.getModel() + " " + c.getYear() + " (" + c.getPrice() + " ₽)");
                                            index++;
                                        }
                                    }
                                }
                                if (availableCars.isEmpty()) {
                                    System.out.println("Нет доступных автомобилей!");
                                    break;
                                }
                                System.out.print("Выберите автомобиль (введите номер): ");
                                int carIndex = scanner.nextInt();
                                scanner.nextLine();
                                if (carIndex < 1 || carIndex > availableCars.size()) {
                                    System.out.println("Неверный выбор автомобиля!");
                                    break;
                                }
                                Car selectedCar = availableCars.get(carIndex - 1);

                                System.out.print("Срок (мес.): ");
                                int months = scanner.nextInt();
                                scanner.nextLine();
                                System.out.print("Первоначальный взнос: ");
                                BigDecimal firstPayment = new BigDecimal(scanner.nextLine());
                                System.out.print("Процентная ставка: ");
                                int percent = scanner.nextInt();
                                scanner.nextLine();

                                BigDecimal creditAmount = selectedCar.getPrice().subtract(firstPayment);

                                double monthlyRate = percent / 100.0 / 12;
                                BigDecimal monthlyPayment = creditAmount.multiply(BigDecimal.valueOf(monthlyRate / (1 - Math.pow(1 + monthlyRate, -months))));

                                int contractNumber = contracts.size() + 1;

                                List<Payment> payments = new ArrayList<>();
                                for (int i = 1; i <= months; i++) {
                                    payments.add(new Payment(i, monthlyPayment, false));
                                }

                                LeasingContract contract = new LeasingContract(contractNumber, selectedCar, selectedClient, months, firstPayment, percent, true);
                                contract.setPayments(payments);
                                contracts.add(contract);

                                executor.submit(Main::saveContracts);

                                selectedCar.setStatus(false);
                                executor.submit(Main::saveCars);

                                System.out.println("Договор создан! Номер: " + contractNumber);
                                break;
                            case 2:
                                synchronized (contracts) {
                                    boolean found = false;
                                    for (LeasingContract c : contracts) {
                                        if (c.isStatus()) {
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
                                            System.out.println("Статус: активен");
                                            found = true;
                                        }
                                    }
                                    if (!found) {
                                        System.out.println("Активные договоры не найдены.");
                                    }
                                }
                                break;
                            case 3:
                                scanner.nextLine();
                                System.out.print("Введите ID клиента: ");
                                long clientIdSearch = scanner.nextLong();
                                scanner.nextLine();
                                synchronized (contracts) {
                                    boolean found = false;
                                    for (LeasingContract c : contracts) {
                                        if (c.getClient().getId() == clientIdSearch) {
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
                                            System.out.println("Статус: " + (c.isStatus() ? "активен" : "закрыт"));
                                            found = true;
                                        }
                                    }
                                    if (!found) {
                                        System.out.println("Договоры не найдены.");
                                    }
                                }
                                break;
                        }
                        if (choice == 0) {
                            break;
                        }
                    }
                    break;
                case 4:
                    while (true) {
                        System.out.println("=== ПЛАТЕЖИ ===");
                        System.out.println("1. Зарегистрировать платёж");
                        System.out.println("2. История по договору");
                        System.out.println("0. Назад");
                        System.out.print("Выберите действие: ");
                        choice = scanner.nextInt();
                        switch (choice) {
                            case 0:
                                break;
                            case 1:
                                scanner.nextLine();
                                System.out.print("Введите номер договора: ");
                                int contractNum = scanner.nextInt();
                                scanner.nextLine();
                                System.out.print("Введите сумму платежа: ");
                                BigDecimal paymentAmount = new BigDecimal(scanner.nextLine());
                                executor.submit(() -> processPayment(contractNum, paymentAmount));
                                System.out.println("Обработка платежа запущена в фоновом режиме.");
                                break;
                            case 2:
                                scanner.nextLine();
                                System.out.print("Введите номер договора: ");
                                int contractNumSearch = scanner.nextInt();
                                scanner.nextLine();
                                synchronized (contracts) {
                                    LeasingContract contract = null;
                                    for (LeasingContract c : contracts) {
                                        if (c.getContractNumber() == contractNumSearch) {
                                            contract = c;
                                            break;
                                        }
                                    }
                                    if (contract != null) {
                                        System.out.println("=== ДОГОВОР " + contractNumSearch + " ===");
                                        System.out.println("Клиент:");
                                        System.out.println("ФИО: " + contract.getClient().getFullName());
                                        System.out.println("ID: " + contract.getClient().getId());
                                        System.out.println("Телефон: " + contract.getClient().getPhoneNumber());
                                        System.out.println("Паспорт: " + contract.getClient().getPassportNumber());
                                        System.out.println("Автомобиль:");
                                        System.out.println("Марка: " + contract.getCar().getBrand());
                                        System.out.println("Модель: " + contract.getCar().getModel());
                                        System.out.println("VIN: " + contract.getCar().getVIN());
                                        System.out.println("Год: " + contract.getCar().getYear());
                                        System.out.println("Стоимость: " + contract.getCar().getPrice() + " ₽");
                                        System.out.println("Взнос: " + contract.getFirstPayment());
                                        System.out.println("Ставка: " + contract.getPercent() + "% годовых");
                                        System.out.println("Срок: " + contract.getMonth() + " мес.");
                                        System.out.println("Платежи:");
                                        for (Payment p : contract.getPayments()) {
                                            System.out.println(p.toString());
                                        }
                                        System.out.println("Статус: " + (contract.isStatus() ? "активен" : "закрыт"));
                                    } else {
                                        System.out.println("История платежей не найдена.");
                                    }
                                }
                                break;
                        }
                        if (choice == 0) {
                            break;
                        }
                    }
                    break;
                case 0:
                    System.out.println("Выход из программы.");
                    executor.shutdown();
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор!");
                    break;
            }
        }
    }

    private static void loadCars() {
        File carsFile = new File("cars.txt");
        if (carsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(carsFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String vin = line.split("\\[VIN: ")[1].split("\\]")[0];
                    String[] parts = line.split("\\] ")[1].split(" ");
                    String brand = parts[0];
                    String model = parts[1];
                    int year = Integer.parseInt(parts[2]);
                    BigDecimal price = new BigDecimal(parts[4]);
                    boolean status = parts[5].contains("доступен");
                    cars.add(new Car(vin, brand, model, year, price, status));
                }
            } catch (IOException e) {
                System.out.println("Ошибка при загрузке автомобилей: " + e.getMessage());
            }
        }
    }

    private static void loadClients() {
        File clientsFile = new File("clients.txt");
        if (clientsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(clientsFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(" ");
                    long id = Long.parseLong(parts[1].replace("]", ""));
                    String fio = parts[3] + " " + parts[4] + " " + parts[5].replace("]", "");
                    int passport = Integer.parseInt(parts[7]);
                    String phone = parts[9];
                    clients.add(new Client(id, fio, passport, phone));
                }
            } catch (IOException e) {
                System.out.println("Ошибка при загрузке клиентов: " + e.getMessage());
            }
        }
    }

    private static void loadContracts() {
        File contractsFile = new File("contracts.txt");
        if (contractsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(contractsFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.startsWith("[Номер: ")) {
                        String[] parts = line.split(" ");
                        int contractNumber = Integer.parseInt(parts[1].replace("]", ""));
                        String vin = parts[3];
                        long clientId = Long.parseLong(parts[5]);
                        int months = Integer.parseInt(parts[7]);
                        BigDecimal initialPayment = new BigDecimal(parts[9]);
                        int percent = Integer.parseInt(parts[11]);
                        boolean status = parts[13].equals("активен");
                        Car car = null;
                        synchronized (cars) {
                            for (Car c : cars) {
                                if (c.getVIN().equals(vin)) {
                                    car = c;
                                    break;
                                }
                            }
                        }
                        Client client = null;
                        synchronized (clients) {
                            for (Client c : clients) {
                                if (c.getId() == clientId) {
                                    client = c;
                                    break;
                                }
                            }
                        }
                        LeasingContract contract = new LeasingContract(contractNumber, car, client, months, initialPayment, percent, status);
                        List<Payment> payments = new ArrayList<>();
                        for (int i = 1; i <= months; i++) {
                            line = br.readLine();
                            if (line != null) {
                                String[] pParts = line.split(" ");
                                int pNum = Integer.parseInt(pParts[1].replace(":", ""));
                                BigDecimal amount = new BigDecimal(pParts[2]);
                                boolean pStatus = pParts[3].contains("оплачен");
                                payments.add(new Payment(pNum, amount, pStatus));
                            }
                        }
                        contract.setPayments(payments);
                        contracts.add(contract);
                    }
                }
            } catch (IOException e) {
                System.out.println("Ошибка при загрузке договоров: " + e.getMessage());
            }
        }
    }

    private static void saveCars() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("cars.txt"))) {
            synchronized (cars) {
                for (Car car : cars) {
                    bw.write(car.toString());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении автомобилей: " + e.getMessage());
        }
    }

    private static void saveClients() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("clients.txt"))) {
            synchronized (clients) {
                for (Client client : clients) {
                    bw.write(client.toString());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении клиентов: " + e.getMessage());
        }
    }

    private static void saveContracts() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("contracts.txt"))) {
            synchronized (contracts) {
                for (LeasingContract contract : contracts) {
                    bw.write(contract.toString());
                    bw.newLine();
                    for (Payment p : contract.getPayments()) {
                        bw.write(p.toString());
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении договоров: " + e.getMessage());
        }
    }

    private static void processPayment(int contractNum, BigDecimal paymentAmount) {
        synchronized (contracts) {
            LeasingContract contract = null;
            for (LeasingContract c : contracts) {
                if (c.getContractNumber() == contractNum) {
                    contract = c;
                    break;
                }
            }
            if (contract != null) {
                boolean updated = false;
                boolean allPaid = true;
                for (Payment p : contract.getPayments()) {
                    if (!p.isStatus() && paymentAmount.compareTo(p.getAmount()) == 0) {
                        p.setStatus(true);
                        updated = true;
                    }
                    if (!p.isStatus()) {
                        allPaid = false;
                    }
                }
                if (updated) {
                    if (allPaid) {
                        contract.setStatus(false);
                        contract.getCar().setStatus(true);
                    }
                    executor.submit(Main::saveContracts);
                    executor.submit(Main::saveCars);
                    System.out.println("Платеж обработан в фоновом режиме.");
                } else {
                    System.out.println("Платеж не соответствует требуемой сумме.");
                }
            } else {
                System.out.println("Договор не найден.");
            }
        }
    }
}