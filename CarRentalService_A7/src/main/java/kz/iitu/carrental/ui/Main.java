
package kz.iitu.carrental.ui;

import kz.iitu.carrental.exception.RentalException;
import kz.iitu.carrental.model.*;
import kz.iitu.carrental.repository.Repository;
import kz.iitu.carrental.service.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Repository<Vehicle> VEHICLES = new Repository<>();
    private static final Repository<Customer> CUSTOMERS = new Repository<>();
    private static final Repository<Rental> RENTALS = new Repository<>();
    private static final DataStore DATA_STORE = new DataStore();
    private static final RentalService RENTAL_SERVICE =
            new RentalService(VEHICLES, CUSTOMERS, RENTALS, new StandardPricingStrategy());

    public static void main(String[] args) {
        try {
            DATA_STORE.load(VEHICLES, CUSTOMERS, RENTALS);
            seedVehiclesIfEmpty();
            DATA_STORE.save(VEHICLES, CUSTOMERS, RENTALS);
            System.out.println("=== АВТОКӨЛІКТІ ЖАЛҒА БЕРУ ЖҮЙЕСІ ===");
            runMenu();
        } catch (IOException e) {
            System.out.println("Деректерді сақтау қатесі: " + e.getMessage());
        } finally {
            saveQuietly();
            SCANNER.close();
        }
    }

    private static void seedVehiclesIfEmpty() {
        if (VEHICLES.size() == 0) {
            VEHICLES.add(VehicleFactory.create("car", "V001", "Toyota", "Camry", 2022, 15000));
            VEHICLES.add(VehicleFactory.create("car", "V002", "Hyundai", "Elantra", 2021, 12000));
            VEHICLES.add(VehicleFactory.create("truck", "V003", "Volvo", "FH", 2020, 30000));
            VEHICLES.add(VehicleFactory.create("motorcycle", "V004", "Honda", "CBR", 2023, 8000));
        }
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n1. Барлық көліктерді көрсету");
            System.out.println("2. Түрі бойынша бос көліктерді іздеу");
            System.out.println("3. Клиентті тіркеу");
            System.out.println("4. Көлікті жалға беру");
            System.out.println("5. Көлікті қайтару");
            System.out.println("6. Статистиканы көрсету");
            System.out.println("7. Көліктерді күндік бағасы бойынша кему ретімен сұрыптау");
            System.out.println("0. Шығу");
            int choice = readInt("Таңдаңыз: ");
            try {
                switch (choice) {
                    case 1 -> showVehicles(RENTAL_SERVICE.getVehicles());
                    case 2 -> searchVehicles();
                    case 3 -> registerCustomer();
                    case 4 -> rentVehicle();
                    case 5 -> returnVehicle();
                    case 6 -> showStatistics();
                    case 7 -> showVehicles(RENTAL_SERVICE.sortByPriceDescending());
                    case 0 -> running = false;
                    default -> System.out.println("0 мен 7 аралығындағы мәзір тармағын таңдаңыз.");
                }
            } catch (RentalException | IllegalArgumentException e) {
                System.out.println("Операция орындалмады: " + e.getMessage());
            }
            saveQuietly();
        }
        System.out.println("Сау болыңыз!");
    }

    private static void showVehicles(List<Vehicle> list) {
        if (list.isEmpty()) { System.out.println("Көліктер табылмады."); return; }
        list.forEach(System.out::println);
    }

    private static void searchVehicles() {
        System.out.print("Көлік түрі (Car/Truck/Motorcycle): ");
        showVehicles(RENTAL_SERVICE.searchByType(SCANNER.nextLine().trim()));
    }

    private static void registerCustomer() {
        String id = "C" + (CUSTOMERS.size() + 1);
        System.out.print("Клиенттің аты-жөні: ");
        String name = SCANNER.nextLine().trim();
        System.out.print("Телефон нөмірі: ");
        String phone = SCANNER.nextLine().trim();
        Customer customer = new Customer(id, name, phone);
        CUSTOMERS.add(customer);
        System.out.println("Клиент тіркелді: " + customer);
    }

    private static void rentVehicle() throws RentalException {
        showVehicles(RENTAL_SERVICE.availableVehicles());
        System.out.print("Көлік ID нөмірі: ");
        String vehicleId = SCANNER.nextLine().trim();
        if (CUSTOMERS.size() == 0) {
            System.out.println("Алдымен клиентті тіркеңіз (3-мәзір тармағы).");
            return;
        }
        RENTAL_SERVICE.getCustomers().forEach(System.out::println);
        System.out.print("Клиент ID нөмірі: ");
        String customerId = SCANNER.nextLine().trim();
        LocalDate start = readDate("Басталу күні (YYYY-MM-DD): ");
        int days = readInt("Күн саны: ");
        Rental rental = RENTAL_SERVICE.rent(vehicleId, customerId, start, days);
        System.out.printf("Жалға алу рәсімделді: %s | аяқталу күні %s | жалпы құны %.2f теңге%n",
                rental.getId(), rental.getDueDate(), rental.getTotalPrice());
    }

    private static void returnVehicle() throws RentalException {
        List<Rental> active = RENTAL_SERVICE.activeRentals();
        if (active.isEmpty()) { System.out.println("Белсенді жалға алулар жоқ."); return; }
        active.forEach(r -> System.out.println(r.getId() + " | көлік " + r.getVehicleId()
                + " | клиент " + r.getCustomerId() + " | қайтару мерзімі " + r.getDueDate()));
        System.out.print("Жалға алу ID нөмірі: ");
        String id = SCANNER.nextLine().trim();
        LocalDate date = readDate("Қайтару күні (YYYY-MM-DD): ");
        double penalty = RENTAL_SERVICE.returnVehicle(id, date);
        System.out.printf("Көлік қайтарылды. Кешіктіргені үшін айыппұл: %.2f теңге%n", penalty);
    }

    private static void showStatistics() {
        System.out.println("Көлік түрлері бойынша саны: " + RENTAL_SERVICE.countVehiclesByType());
        System.out.println("Белсенді жалға алулар: " + RENTAL_SERVICE.activeRentals().size());
        System.out.printf("Жалға беруден түскен негізгі табыс: %.2f теңге%n", RENTAL_SERVICE.totalRentalRevenue());
        System.out.println("Тіркелген клиенттер: " + RENTAL_SERVICE.getCustomers().size());
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Бүтін санды дұрыс енгізіңіз."); }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return LocalDate.parse(SCANNER.nextLine().trim()); }
            catch (Exception e) { System.out.println("YYYY-MM-DD пішімін қолданыңыз."); }
        }
    }

    private static void saveQuietly() {
        try { DATA_STORE.save(VEHICLES, CUSTOMERS, RENTALS); }
        catch (IOException e) { System.err.println("Деректерді сақтау мүмкін болмады: " + e.getMessage()); }
    }
}
