import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/** Run with --auto for the Phase 2 driver regression suite. */
public class Driver_Phase2_Test_Main {
    private static int passed, failed;

    private interface Test {
        void run() throws Exception;
    }

    private static void test(String label, Test body) {
        try {
            body.run();
            passed++;
            System.out.println("[PASS] " + label);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("[FAIL] " + label + " -> " + e);
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }

    private static Driver driver(int id, String plate, VehicleType type) {
        return new Driver(id, "Driver " + id, "0500000000", plate, type);
    }

    private static RideSharingSystem seed() {
        RideSharingSystem s = new RideSharingSystem();
        s.addDriver(driver(3, "ABC0003", VehicleType.SUV));
        s.addDriver(driver(1, "ABC0001", VehicleType.SUV));
        s.addDriver(driver(2, "ABC0002", VehicleType.VAN));
        return s;
    }

    private static void expectIds(LinkedList<IDriver> drivers, int... ids) {
        if (!drivers.empty()) {
            drivers.findFirst();
        }

        for (int i = 0; i < ids.length; i++) {
            check(!drivers.empty() && drivers.retrieve().getId() == ids[i],
                    "Expected driver " + ids[i]);
            check(drivers.last() == (i == ids.length - 1),
                    "Unexpected number of drivers");

            if (!drivers.last()) {
                drivers.findNext();
            }
        }

        if (ids.length == 0) {
            check(drivers.empty(), "Expected an empty list");
        }
    }

    private static TimeSlot slot(int start, int end) {
        return new TimeSlot(
                new DateTime(2027, 1, 1, start, 0),
                new DateTime(2027, 1, 1, end, 0)
        );
    }

    private static int book(RideSharingSystem s) {
        s.addRider(new Rider(
                10, "Test Rider", "r@example.com", "0500000001", "Riyadh"
        ));

        int ride = s.schedulePrivateRide(
                "Campus", "Station", slot(9, 10), 10, 1
        );

        check(ride != -1, "Expected booking to succeed");
        return ride;
    }

    public static void runTests() {
        passed = failed = 0;

        test("Find by ID and list in ID order", () -> {
            RideSharingSystem s = seed();

            expectIds(s.getAllDrivers(), 1, 2, 3);
            check(s.searchDriverById(2).getVehiclePlate().equals("ABC0002"),
                    "Wrong plate");
            check(s.searchDriverById(99) == null, "Unknown ID found");
        });

        test("Reject duplicate ID and plate without changing indexes", () -> {
            RideSharingSystem s = seed();

            check(!s.addDriver(driver(1, "XYZ0001", VehicleType.VAN)),
                    "Accepted duplicate ID");
            check(!s.addDriver(driver(4, "ABC0001", VehicleType.VAN)),
                    "Accepted duplicate plate");

            expectIds(s.searchDriversByVehicleType(VehicleType.VAN), 2);
            expectIds(s.getAllDrivers(), 1, 2, 3);
        });

        test("Filter by vehicle type", () -> {
            RideSharingSystem s = seed();

            expectIds(s.searchDriversByVehicleType(VehicleType.SUV), 1, 3);
            expectIds(s.searchDriversByVehicleType(VehicleType.SEDAN));
        });

        test("Remove a driver and reuse the plate", () -> {
            RideSharingSystem s = seed();

            check(s.removeDriver(2) && !s.removeDriver(2),
                    "Unexpected removal result");
            expectIds(s.searchDriversByVehicleType(VehicleType.VAN));

            check(s.indexSize(IndexName.DRIVERS_BY_VEHICLE_TYPE) == 1,
                    "Empty type retained");
            check(s.addDriver(driver(4, "ABC0002", VehicleType.SUV)),
                    "Plate still reserved");

            expectIds(s.getAllDrivers(), 1, 3, 4);
        });

        test("Busy driver excluded during an overlapping slot", () -> {
            RideSharingSystem s = seed();
            book(s);

            expectIds(s.findAvailableDrivers(slot(8, 11), VehicleType.SUV), 3);
        });

        test("Adjacent rides can use the same driver", () -> {
            RideSharingSystem s = seed();
            book(s);

            expectIds(s.findAvailableDrivers(slot(8, 9), VehicleType.SUV), 1, 3);
            expectIds(s.findAvailableDrivers(slot(10, 11), VehicleType.SUV), 1, 3);
        });

        test("Driver schedule is chronological", () -> {
            RideSharingSystem s = seed();
            int later = book(s);
            int earlier = s.schedulePrivateRide("A", "B", slot(7, 8), 10, 1);

            LinkedList<IRide> rides = s.searchDriverById(1).getSchedule().inOrder();
            check(earlier != -1 && !rides.empty(), "Earlier booking missing");

            rides.findFirst();
            check(rides.retrieve().getRideId() == earlier && !rides.last(),
                    "Wrong first ride");

            rides.findNext();
            check(rides.retrieve().getRideId() == later && rides.last(),
                    "Wrong last ride");
        });

        test("Removing a booked driver clears the rider schedule", () -> {
            RideSharingSystem s = seed();
            book(s);

            check(s.removeDriver(1), "Removal failed");
            check(s.searchRiderById(10).getSchedule().empty(),
                    "Rider still booked");
            check(s.indexSize(IndexName.RIDES_BY_ID) == 0,
                    "Ride still indexed");
        });

        test("CSV counts valid rows and continues after a bad row", () -> {
            Path path = Files.createTempFile("drivers-phase2", ".csv");

            try {
                Files.write(path, java.util.Arrays.asList(
                        "8,A,0500000000,ABC0008,SUV",
                        "bad,row",
                        "8,Duplicate,0500000001,XYZ0008,VAN",
                        "9,B,0500000001,ABC0009,VAN"
                ));

                RideSharingSystem s = new RideSharingSystem();
                check(s.loadDriversFromCSV(path.toString()) == 2,
                        "Expected two additions");
                expectIds(s.getAllDrivers(), 8, 9);
            } finally {
                Files.deleteIfExists(path);
            }
        });

        test("Bonus balances the ID index and preserves bookings", () -> {
            RideSharingSystem s = new RideSharingSystem();

            for (int id = 1; id <= 7; id++) {
                s.addDriver(driver(id, "ABC000" + id, VehicleType.SUV));
            }

            book(s);
            int before = s.indexHeight(IndexName.DRIVERS_BY_ID);

            s.balanceDriversById();

            check(s.indexHeight(IndexName.DRIVERS_BY_ID) < before,
                    "ID tree did not get shorter");
            expectIds(s.getAllDrivers(), 1, 2, 3, 4, 5, 6, 7);
            expectIds(s.findAvailableDrivers(slot(9, 10), VehicleType.SUV),
                    2, 3, 4, 5, 6, 7);
        });

        System.out.printf("TOTAL=%d PASS=%d FAIL=%d%n",
                passed + failed, passed, failed);
    }

    private static void print(LinkedList<IDriver> drivers) {
        if (drivers.empty()) {
            System.out.println("No results.");
            return;
        }

        drivers.findFirst();

        while (true) {
            System.out.println(drivers.retrieve());

            if (drivers.last()) {
                return;
            }

            drivers.findNext();
        }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt + ": ");
        return in.nextLine().trim();
    }

    private static int number(Scanner in, String prompt) {
        return Integer.parseInt(ask(in, prompt));
    }

    private static VehicleType type(Scanner in) {
        String input = ask(in, "Type (SUV/VAN/SEDAN/LUXURY_SEDAN)");
        return VehicleType.valueOf(input.toUpperCase(java.util.Locale.ROOT));
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--auto")) {
            runTests();
            if (failed > 0) {
                System.exit(1);
            }
            return;
        }

        RideSharingSystem s = seed();

        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.println(
                        "1 List | 2 Find by ID | 3 Find by type | 4 Add | 5 Remove | 6 Load CSV"
                );
                System.out.println(
                        "7 Available (Jan 1, 2027) | 8 Book demo ride (driver 1, 09-10)"
                                + " | 90 Auto | 91 Reset | 0 Exit"
                );

                try {
                    switch (number(in, "Choice")) {
                        case 0:
                            return;

                        case 1:
                            print(s.getAllDrivers());
                            break;

                        case 2:
                            System.out.println(s.searchDriverById(number(in, "ID")));
                            break;

                        case 3:
                            print(s.searchDriversByVehicleType(type(in)));
                            break;

                        case 4:
                            System.out.println(s.addDriver(new Driver(
                                    number(in, "ID"), ask(in, "Name"),
                                    ask(in, "Phone"), ask(in, "Plate"), type(in)
                            )));
                            break;

                        case 5:
                            System.out.println(s.removeDriver(number(in, "ID")));
                            break;

                        case 6:
                            System.out.println("Rows added (-1 = open failed): "
                                    + s.loadDriversFromCSV(ask(in, "CSV path")));
                            break;

                        case 7:
                            print(s.findAvailableDrivers(
                                    slot(number(in, "Start hour"), number(in, "End hour")),
                                    type(in)
                            ));
                            break;

                        case 8:
                            s.addRider(new Rider(
                                    10, "Test Rider", "r@example.com", "0500000001", "Riyadh"
                            ));
                            System.out.println("Ride ID (-1 = declined): "
                                    + s.schedulePrivateRide(
                                            "Campus", "Station", slot(9, 10), 10, 1
                                    ));
                            break;

                        case 90:
                            runTests();
                            break;

                        case 91:
                            s = seed();
                            break;

                        default:
                            System.out.println("Unknown option.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                } catch (java.util.NoSuchElementException e) {
                    return;
                }
            }
        }
    }
}