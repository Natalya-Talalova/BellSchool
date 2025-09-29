package org.example;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        while (true) {
            System.out.println("=== АВТОЛИЗИНГ ===");
            System.out.println("1. Управление автомобилями");
            System.out.println("2. Управление клиентами");
            System.out.println("3. Управление договорами");
            System.out.println("4. Управление платежами");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            Scanner scanner = new Scanner(System.in);
            int choice = scanner.nextInt();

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
                                        boolean vinExists = false;
                                        File carsFile = new File("cars.txt");
                                        if (carsFile.exists()) {
                                            try (BufferedReader br = new BufferedReader(new FileReader(carsFile))) {
                                                String line;
                                                while ((line = br.readLine()) != null) {
                                                    if (line.contains("[VIN: " + vin + "]")) {
                                                        vinExists = true;
                                                        break;
                                                    }
                                                }
                                            } catch (FileNotFoundException e) {
                                                System.out.println("Файл не найден!" + e.getMessage());
                                            } catch (IOException e) {
                                                System.out.println("Ошибка при чтении файла cars.txt: " + e.getMessage());
                                                break;
                                            }
                                        }
                                        if (vinExists) {
                                            System.out.println("Автомобиль с таким VIN уже существует!\n");
                                        } else {
                                            isNotValid = false;
                                        }
                                    } else {
                                        System.out.println("VIN должен быть длиной 17 символов и содержать " +
                                                "только буквы латинского алфавита и цифры!\n");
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
                                    } else System.out.println("Год выпуска должен быть между 2000 и 2025!\n");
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
                                        } else System.out.println("Стоимость должна быть больше 0!\n");
                                    } catch (NumberFormatException _) {
                                        System.out.println("Ошибка: введите корректное число (например, 1000 или 1000.50)! Попробуйте снова.");
                                    }
                                } while (!rightPrice);
                                boolean status = true;
                                Car car = new Car(vin, brand, model, year, price, status);
                                try (BufferedWriter bw = new BufferedWriter(new FileWriter("cars.txt", true))) {
                                    bw.write(car.toString());
                                    bw.newLine();
                                } catch (IOException e) {
                                    System.out.println("Ошибка при записи в файл: " + e.getMessage());
                                }
                                System.out.println("Автомобиль добавлен! (Статус: " + (status ? "доступен" : "в лизинге") + ")");
                                break;
                            case 2:
                                File carsFile = new File("cars.txt");
                                if (carsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(carsFile))) {
                                        String line;
                                        int index = 1;
                                        while ((line = br.readLine()) != null) {
                                            System.out.println(index + ". " + line);
                                            index++;
                                        }
                                        if (index == 1) {
                                            System.out.println("Список автомобилей пуст.\n");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Список автомобилей пуст.\n");
                                }
                                break;
                            case 3:
                                scanner.nextLine();
                                System.out.print("Введите критерий поиска (марка, модель или год): ");
                                String search = scanner.nextLine();
                                File searchCarsFile = new File("cars.txt");
                                if (searchCarsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(searchCarsFile))) {
                                        String line;
                                        boolean found = false;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains(search)) {
                                                System.out.println(line);
                                                found = true;
                                            }
                                        }
                                        if (!found) {
                                            System.out.println("Автомобили не найдены.\n");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Автомобили не найдены.\n");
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
                                        boolean passportExists = false;
                                        File clientsFile = new File("clients.txt");
                                        if (clientsFile.exists()) {
                                            try (BufferedReader br = new BufferedReader(new FileReader(clientsFile))) {
                                                String line;
                                                while ((line = br.readLine()) != null) {
                                                    if (line.contains("Паспорт: " + passport)) {
                                                        passportExists = true;
                                                        break;
                                                    }
                                                }
                                            } catch (IOException e) {
                                                System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                            }
                                        }
                                        if (passportExists) {
                                            System.out.println("Пользователь с таким паспортом уже существует!\n");
                                        } else {
                                            isNotValid = false;
                                        }
                                    } else {
                                        System.out.println("Паспорт должен состоять из 10 цифр!\n");
                                    }
                                } while (isNotValid);
                                String phoneNumber;
                                boolean isNotValid2 = true;
                                do {
                                    System.out.print("Телефон (+7XXXXXXXXXX): ");
                                    phoneNumber = scanner.nextLine();
                                    if (phoneNumber.matches("^\\+7[0-9]{10}$")) {
                                        boolean phoneExists = false;
                                        File clientsFile = new File("clients.txt");
                                        if (clientsFile.exists()) {
                                            try (BufferedReader br = new BufferedReader(new FileReader(clientsFile))) {
                                                String line;
                                                while ((line = br.readLine()) != null) {
                                                    if (line.contains("Телефон: " + phoneNumber)) {
                                                        phoneExists = true;
                                                        break;
                                                    }
                                                }
                                            } catch (IOException e) {
                                                System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                            }
                                        }
                                        if (phoneExists) {
                                            System.out.println("Пользователь с таким номером уже существует!\n");
                                        } else {
                                            isNotValid2 = false;
                                        }
                                    } else {
                                        System.out.println("Телефон должен быть в формате +7XXXXXXXXXX!\n");
                                    }
                                } while (isNotValid2);
                                long clientId = 1;
                                File clientsFile = new File("clients.txt");
                                if (clientsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(clientsFile))) {
                                        while (br.readLine() != null) {
                                            clientId++;
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Файл не существует! " + e.getMessage());
                                    }
                                }
                                Client client = new Client(clientId, fio, passport, phoneNumber);
                                try (BufferedWriter bw = new BufferedWriter(new FileWriter("clients.txt", true))) {
                                    bw.write(client.toString());
                                    bw.newLine();
                                } catch (IOException e) {
                                    System.out.println("Ошибка при записи в файл: " + e.getMessage());
                                }
                                System.out.println("Клиент добавлен! (ID: " + clientId + ")");
                                break;
                            case 2:
                                File clientsListFile = new File("clients.txt");
                                if (clientsListFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(clientsListFile))) {
                                        String line;
                                        while ((line = br.readLine()) != null) {
                                            System.out.println(line);
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Список клиентов пуст.\n");
                                }
                                break;
                            case 3:
                                scanner.nextLine();
                                System.out.print("Введите ФИО или паспорт для поиска: ");
                                String search = scanner.nextLine();
                                File clientsSearchFile = new File("clients.txt");
                                if (clientsSearchFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(clientsSearchFile))) {
                                        String line;
                                        boolean found = false;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains(search)) {
                                                System.out.println(line);
                                                found = true;
                                            }
                                        }
                                        if (!found) {
                                            System.out.println("Клиент не найден.\n");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Клиент не найден.\n");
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
                                System.out.print("Введите ID, ФИО или телефон клиента: ");
                                String clientSearch = scanner.nextLine();
                                Client selectedClient = null;
                                File clientsFile = new File("clients.txt");
                                if (clientsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(clientsFile))) {
                                        String line;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains(clientSearch)) {
                                                String[] parts = line.split(" ");
                                                long id = Long.parseLong(parts[1].replace("]", ""));
                                                String fio = parts[3] + " " + parts[4] + " " + parts[5].replace("]", "");
                                                int passport = Integer.parseInt(parts[7]);
                                                String phone = parts[9];
                                                selectedClient = new Client(id, fio, passport, phone);
                                                break;
                                            }
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                }
                                if (selectedClient == null) {
                                    System.out.println("Клиент не найден!\n");
                                    break;
                                }

                                System.out.println("Доступные автомобили:");
                                List<Car> availableCars = new ArrayList<>();
                                File carsFileForContract = new File("cars.txt");
                                if (carsFileForContract.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(carsFileForContract))) {
                                        String line;
                                        int index = 1;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains("(доступен)")) {
                                                String[] parts = line.split(" ");
                                                String vin = parts[1].replace("]", "");
                                                String brand = parts[2];
                                                String model = parts[3];
                                                int year = Integer.parseInt(parts[4]);
                                                BigDecimal price = new BigDecimal(parts[6]);
                                                availableCars.add(new Car(vin, brand, model, year, price, true));
                                                System.out.println(index + ". " + brand + " " + model + " " + year + " (" + price + " ₽)");
                                                index++;
                                            }
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                }
                                if (availableCars.isEmpty()) {
                                    System.out.println("Нет доступных автомобилей!\n");
                                    break;
                                }
                                System.out.print("Выберите автомобиль (введите номер): ");
                                int carIndex = scanner.nextInt();
                                scanner.nextLine();
                                if (carIndex < 1 || carIndex > availableCars.size()) {
                                    System.out.println("Неверный выбор автомобиля!\n");
                                    break;
                                }
                                Car selectedCar = availableCars.get(carIndex - 1);

                                int months;
                                do {
                                    System.out.print("Срок (мес.): ");
                                    months = scanner.nextInt();
                                    if (months <= 0) {
                                        System.out.println("Срок должен быть больше 0!\n");
                                    }
                                } while (months <= 0);
                                scanner.nextLine();
                                BigDecimal initialPayment = null;
                                boolean validInitialPayment = false;
                                do {
                                    System.out.print("Первоначальный взнос: ");
                                    try {
                                        initialPayment = new BigDecimal(scanner.nextLine());
                                        if (initialPayment.compareTo(BigDecimal.ZERO) >= 0 && initialPayment.compareTo(selectedCar.getPrice()) < 0) {
                                            validInitialPayment = true;
                                        } else {
                                            System.out.println("Взнос должен быть от 0 до стоимости автомобиля!");
                                        }
                                    } catch (NumberFormatException _) {
                                        System.out.println("Ошибка: введите корректное число!");
                                    }
                                } while (!validInitialPayment);
                                int interestRate;
                                do {
                                    System.out.print("Процентная ставка: ");
                                    interestRate = scanner.nextInt();
                                    if (interestRate <= 0) {
                                        System.out.println("Процентная ставка должна быть больше 0!");
                                    }
                                } while (interestRate <= 0);
                                scanner.nextLine();

                                BigDecimal creditAmount = selectedCar.getPrice().subtract(initialPayment);

                                double monthlyRate = (double) interestRate / 100 / 12;
                                BigDecimal monthlyPayment = creditAmount.multiply(BigDecimal.valueOf(monthlyRate / (1 - Math.pow(1 + monthlyRate, -months))));

                                int contractNumber = 1;
                                File contractsFile = new File("contracts.txt");
                                if (contractsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(contractsFile))) {
                                        while (br.readLine() != null) {
                                            contractNumber++;
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Файл не существует!: " + e.getMessage());
                                    }
                                }

                                List<Payment> payments = new ArrayList<>();
                                for (int i = 1; i <= months; i++) {
                                    payments.add(new Payment(i, monthlyPayment, false));
                                }

                                LeasingContract contract = new LeasingContract(contractNumber, selectedCar, selectedClient, months, initialPayment, interestRate, true);
                                contract.setPayments(payments);

                                try (BufferedWriter bw = new BufferedWriter(new FileWriter("contracts.txt", true))) {
                                    bw.write(contract.toString());
                                    bw.newLine();
                                    for (Payment p : payments) {
                                        bw.write(p.toString());
                                        bw.newLine();
                                    }
                                } catch (IOException e) {
                                    System.out.println("Ошибка при записи в файл: " + e.getMessage());
                                }

                                List<String> carLines = new ArrayList<>();
                                try (BufferedReader br = new BufferedReader(new FileReader("cars.txt"))) {
                                    String line;
                                    while ((line = br.readLine()) != null) {
                                        if (line.contains("[VIN: " + selectedCar.getVIN() + "]")) {
                                            line = line.replace("(доступен)", "(в лизинге)");
                                        }
                                        carLines.add(line);
                                    }
                                } catch (IOException e) {
                                    System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                }
                                try (BufferedWriter bw = new BufferedWriter(new FileWriter("cars.txt"))) {
                                    for (String line : carLines) {
                                        bw.write(line);
                                        bw.newLine();
                                    }
                                } catch (IOException e) {
                                    System.out.println("Ошибка при записи в файл: " + e.getMessage());
                                }
                                System.out.println("Договор создан! Номер: " + contractNumber);
                                break;
                            case 2:
                                File activeContractsFile = new File("contracts.txt");
                                if (activeContractsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(activeContractsFile))) {
                                        String line;
                                        boolean found = false;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains("Статус: активен")) {
                                                String[] parts = line.split(" ");
                                                String vin = parts[3];
                                                long clientId = Long.parseLong(parts[5]);
                                                Car contractCar = null;
                                                Client contractClient = null;
                                                try (BufferedReader carBr = new BufferedReader(new FileReader("cars.txt"))) {
                                                    String carLine;
                                                    while ((carLine = carBr.readLine()) != null) {
                                                        if (carLine.contains("[VIN: " + vin + "]")) {
                                                            String[] carParts = carLine.split(" ");
                                                            contractCar = new Car(vin, carParts[2], carParts[3], Integer.parseInt(carParts[4]), new BigDecimal(carParts[6]), carLine.contains("(доступен)"));
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла автомобилей: " + e.getMessage());
                                                }
                                                try (BufferedReader clientBr = new BufferedReader(new FileReader("clients.txt"))) {
                                                    String clientLine;
                                                    while ((clientLine = clientBr.readLine()) != null) {
                                                        if (clientLine.contains("[ID: " + clientId + "]")) {
                                                            String[] clientParts = clientLine.split(" ");
                                                            contractClient = new Client(clientId, clientParts[3] + " " + clientParts[4] + " " + clientParts[5].replace("]", ""), Integer.parseInt(clientParts[7]), clientParts[9]);
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла клиентов: " + e.getMessage());
                                                }
                                                if (contractCar != null && contractClient != null) {
                                                    System.out.println("=== ДОГОВОР " + parts[1].replace("]", "") + " ===");
                                                    System.out.println("Клиент:");
                                                    System.out.println("ФИО: " + contractClient.getFullName());
                                                    System.out.println("ID: " + contractClient.getId());
                                                    System.out.println("Телефон: " + contractClient.getPhoneNumber());
                                                    System.out.println("Паспорт: " + contractClient.getPassportNumber());
                                                    System.out.println("Автомобиль:");
                                                    System.out.println("Марка: " + contractCar.getBrand());
                                                    System.out.println("Модель: " + contractCar.getModel());
                                                    System.out.println("VIN: " + contractCar.getVIN());
                                                    System.out.println("Год: " + contractCar.getYear());
                                                    System.out.println("Стоимость: " + contractCar.getPrice() + " ₽");
                                                    System.out.println("Взнос: " + parts[7]);
                                                    System.out.println("Ставка: " + parts[9] + "% годовых");
                                                    System.out.println("Срок: " + parts[5] + " мес.");
                                                    System.out.println("Статус: активен");
                                                    found = true;
                                                }
                                            }
                                        }
                                        if (!found) {
                                            System.out.println("Активные договоры не найдены.");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Активные договоры не найдены.");
                                }
                                break;
                            case 3:
                                scanner.nextLine();
                                System.out.print("Введите ID клиента: ");
                                long clientIdSearch = scanner.nextLong();
                                scanner.nextLine();
                                File historyContractsFile = new File("contracts.txt");
                                if (historyContractsFile.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(historyContractsFile))) {
                                        String line;
                                        boolean found = false;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains("Клиент: " + clientIdSearch)) {
                                                // Загрузка клиента и автомобиля
                                                String[] parts = line.split(" ");
                                                String vin = parts[3];
                                                long clientId = Long.parseLong(parts[5]);
                                                Car contractCar = null;
                                                Client contractClient = null;
                                                try (BufferedReader carBr = new BufferedReader(new FileReader("cars.txt"))) {
                                                    String carLine;
                                                    while ((carLine = carBr.readLine()) != null) {
                                                        if (carLine.contains("[VIN: " + vin + "]")) {
                                                            String[] carParts = carLine.split(" ");
                                                            contractCar = new Car(vin, carParts[2], carParts[3], Integer.parseInt(carParts[4]), new BigDecimal(carParts[6]), carLine.contains("(доступен)"));
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла автомобилей: " + e.getMessage());
                                                }
                                                try (BufferedReader clientBr = new BufferedReader(new FileReader("clients.txt"))) {
                                                    String clientLine;
                                                    while ((clientLine = clientBr.readLine()) != null) {
                                                        if (clientLine.contains("[ID: " + clientId + "]")) {
                                                            String[] clientParts = clientLine.split(" ");
                                                            contractClient = new Client(clientId, clientParts[3] + " " + clientParts[4] + " " + clientParts[5].replace("]", ""), Integer.parseInt(clientParts[7]), clientParts[9]);
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла клиентов: " + e.getMessage());
                                                }
                                                if (contractCar != null && contractClient != null) {
                                                    System.out.println("=== ДОГОВОР " + parts[1].replace("]", "") + " ===");
                                                    System.out.println("Клиент:");
                                                    System.out.println("ФИО: " + contractClient.getFullName());
                                                    System.out.println("ID: " + contractClient.getId());
                                                    System.out.println("Телефон: " + contractClient.getPhoneNumber());
                                                    System.out.println("Паспорт: " + contractClient.getPassportNumber());
                                                    System.out.println("Автомобиль:");
                                                    System.out.println("Марка: " + contractCar.getBrand());
                                                    System.out.println("Модель: " + contractCar.getModel());
                                                    System.out.println("VIN: " + contractCar.getVIN());
                                                    System.out.println("Год: " + contractCar.getYear());
                                                    System.out.println("Стоимость: " + contractCar.getPrice() + " ₽");
                                                    System.out.println("Взнос: " + parts[7]);
                                                    System.out.println("Ставка: " + parts[9] + "% годовых");
                                                    System.out.println("Срок: " + parts[5] + " мес.");
                                                    System.out.println("Статус: " + (line.contains("Статус: активен") ? "активен" : "закрыт"));
                                                    found = true;
                                                }
                                            }
                                        }
                                        if (!found) {
                                            System.out.println("Договоры не найдены.\n");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("Договоры не найдены.\n");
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
                                BigDecimal paymentAmount;
                                try {
                                    paymentAmount = new BigDecimal(scanner.nextLine());
                                } catch (NumberFormatException _) {
                                    System.out.println("Ошибка: введите корректное число!\n");
                                    break;
                                }
                                List<String> lines = new ArrayList<>();
                                boolean updated = false;
                                boolean allPaid = true;
                                File contractsFileForPayment = new File("contracts.txt");
                                if (contractsFileForPayment.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(contractsFileForPayment))) {
                                        String line;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains("[Номер: " + contractNum + "]")) {
                                                lines.add(line);
                                                for (int i = 1; i <= 24; i++) { // Пример для 24 месяцев
                                                    line = br.readLine();
                                                    if (line != null && line.contains("не оплачен") && !updated && paymentAmount.compareTo(new BigDecimal(line.split(": ")[1].split(" ")[0])) == 0) {
                                                        line = line.replace("(не оплачен)", "(оплачен)");
                                                        updated = true;
                                                    }
                                                    if (line != null && line.contains("не оплачен")) {
                                                        allPaid = false;
                                                    }
                                                    if (line != null) {
                                                        lines.add(line);
                                                    }
                                                }
                                            } else {
                                                lines.add(line);
                                            }
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                    if (updated) {
                                        if (allPaid) {
                                            for (int i = 0; i < lines.size(); i++) {
                                                if (lines.get(i).contains("[Номер: " + contractNum + "]")) {
                                                    lines.set(i, lines.get(i).replace("Статус: активен", "Статус: закрыт"));
                                                    break;
                                                }
                                            }
                                        }
                                        try (BufferedWriter bw = new BufferedWriter(new FileWriter("contracts.txt"))) {
                                            for (String line : lines) {
                                                bw.write(line);
                                                bw.newLine();
                                            }
                                        } catch (IOException e) {
                                            System.out.println("Ошибка при записи в файл: " + e.getMessage());
                                        }
                                        System.out.println("Платеж зачислен!\n");
                                    } else {
                                        System.out.println("Платеж не соответствует требуемой сумме или договор не найден!\n");
                                    }
                                } else {
                                    System.out.println("Договор не найден!\n");
                                }
                                break;
                            case 2:
                                scanner.nextLine();
                                System.out.print("Введите номер договора: ");
                                int contractNumSearch = scanner.nextInt();
                                scanner.nextLine();
                                File historyContractsFileForPayment = new File("contracts.txt");
                                if (historyContractsFileForPayment.exists()) {
                                    try (BufferedReader br = new BufferedReader(new FileReader(historyContractsFileForPayment))) {
                                        String line;
                                        boolean found = false;
                                        while ((line = br.readLine()) != null) {
                                            if (line.contains("[Номер: " + contractNumSearch + "]")) {
                                                String[] parts = line.split(" ");
                                                String vin = parts[3];
                                                long clientId = Long.parseLong(parts[5]);
                                                Car contractCar = null;
                                                Client contractClient = null;
                                                try (BufferedReader carBr = new BufferedReader(new FileReader("cars.txt"))) {
                                                    String carLine;
                                                    while ((carLine = carBr.readLine()) != null) {
                                                        if (carLine.contains("[VIN: " + vin + "]")) {
                                                            String[] carParts = carLine.split(" ");
                                                            contractCar = new Car(vin, carParts[2], carParts[3], Integer.parseInt(carParts[4]), new BigDecimal(carParts[6]), carLine.contains("(доступен)"));
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла автомобилей: " + e.getMessage());
                                                }
                                                try (BufferedReader clientBr = new BufferedReader(new FileReader("clients.txt"))) {
                                                    String clientLine;
                                                    while ((clientLine = clientBr.readLine()) != null) {
                                                        if (clientLine.contains("[ID: " + clientId + "]")) {
                                                            String[] clientParts = clientLine.split(" ");
                                                            contractClient = new Client(clientId, clientParts[3] + " " + clientParts[4] + " " + clientParts[5].replace("]", ""), Integer.parseInt(clientParts[7]), clientParts[9]);
                                                            break;
                                                        }
                                                    }
                                                } catch (IOException e) {
                                                    System.out.println("Ошибка при чтении файла клиентов: " + e.getMessage());
                                                }
                                                if (contractCar != null && contractClient != null) {
                                                    System.out.println("=== ДОГОВОР " + contractNumSearch + " ===");
                                                    System.out.println("Клиент:");
                                                    System.out.println("ФИО: " + contractClient.getFullName());
                                                    System.out.println("ID: " + contractClient.getId());
                                                    System.out.println("Телефон: " + contractClient.getPhoneNumber());
                                                    System.out.println("Паспорт: " + contractClient.getPassportNumber());
                                                    System.out.println("Автомобиль:");
                                                    System.out.println("Марка: " + contractCar.getBrand());
                                                    System.out.println("Модель: " + contractCar.getModel());
                                                    System.out.println("VIN: " + contractCar.getVIN());
                                                    System.out.println("Год: " + contractCar.getYear());
                                                    System.out.println("Стоимость: " + contractCar.getPrice() + " ₽");
                                                    System.out.println("Взнос: " + parts[7]);
                                                    System.out.println("Ставка: " + parts[9] + "% годовых");
                                                    System.out.println("Срок: " + parts[5] + " мес.");
                                                    System.out.println("Платежи:");
                                                    for (int i = 1; i <= 24; i++) { // Пример для 24 месяцев
                                                        line = br.readLine();
                                                        if (line != null) {
                                                            System.out.println(line);
                                                        }
                                                    }
                                                    System.out.println("Статус: " + (parts[11].equals("активен") ? "активен" : "закрыт"));
                                                    found = true;
                                                }
                                                break;
                                            }
                                        }
                                        if (!found) {
                                            System.out.println("История платежей не найдена.");
                                        }
                                    } catch (IOException e) {
                                        System.out.println("Ошибка при чтении файла: " + e.getMessage());
                                    }
                                } else {
                                    System.out.println("История платежей не найдена.\n");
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
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор!");
                    break;
            }
        }
    }
}