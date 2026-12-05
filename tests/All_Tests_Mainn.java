
    import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;

    public class All_Tests_Mainn {

        static int passed = 0;
        static int failed = 0;
        static int skipped = 0;

        public static void main(String[] args) {

            System.out.println("======================================");
            System.out.println("   CSC212 FULL PROJECT TESTS");
            System.out.println("======================================");

            testBST();
            testRiders();
            testDrivers();
            testRides();
            testConflicts();
            testCancelRide();
            testRemoveRider();
            testRemoveDriver();
            testSearching();
            testIndexes();
            testCSV();
            testBonus();

            System.out.println();
            System.out.println("======================================");
            System.out.println("PASSED  : " + passed);
            System.out.println("FAILED  : " + failed);
            System.out.println("SKIPPED : " + skipped);
            System.out.println("======================================");

            if (failed == 0) {
                System.out.println("ALL TESTS PASSED");
            } else {
                System.out.println("CHECK THE [FAIL] TESTS ABOVE");
            }
        }

        // =========================================================
        // Helpers
        // =========================================================

        static void section(String name) {
            System.out.println();
            System.out.println("========== " + name + " ==========");
        }

        static void check(String name, boolean condition) {

            if (condition) {
                passed++;
                System.out.println("[PASS] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name);
            }
        }

        static void checkInt(
                String name,
                int expected,
                int actual) {

            if (expected == actual) {
                passed++;
                System.out.println(
                        "[PASS] " + name
                                + " -> " + actual
                );
            } else {
                failed++;

                System.out.println(
                        "[FAIL] " + name
                                + " | expected: "
                                + expected
                                + " | actual: "
                                + actual
                );
            }
        }

        static int listSize(LinkedList<?> list) {

            if (list == null || list.empty()) {
                return 0;
            }

            int count = 0;

            list.findFirst();

            while (true) {

                count++;

                if (list.last()) {
                    break;
                }

                list.findNext();
            }

            return count;
        }

        static IRider rider(
                int id,
                String name,
                String city) {

            return new Rider(
                    id,
                    name,
                    "rider" + id + "@test.com",
                    String.format(
                            "05%08d",
                            id % 100000000
                    ),
                    city
            );
        }

        static IDriver driver(
                int id,
                String name,
                String plate,
                VehicleType type) {

            return new Driver(
                    id,
                    name,
                    String.format(
                            "05%08d",
                            id % 100000000
                    ),
                    plate,
                    type
            );
        }

        static ITimeSlot slot(
                int day,
                int startHour,
                int endHour) {

            return new TimeSlot(
                    new DateTime(
                            2026,
                            12,
                            day,
                            startHour,
                            0
                    ),
                    new DateTime(
                            2026,
                            12,
                            day,
                            endHour,
                            0
                    )
            );
        }

        // =========================================================
        // 1. BST
        // =========================================================

        static void testBST() {

            section("BST");

            BST<Integer, String> tree =
                    new BST<Integer, String>();

            check(
                    "New BST is empty",
                    tree.empty()
            );

            checkInt(
                    "New BST size",
                    0,
                    tree.size()
            );

            checkInt(
                    "New BST height",
                    0,
                    tree.height()
            );

            check(
                    "Insert 50",
                    tree.insert(50, "A")
            );

            check(
                    "Insert 30",
                    tree.insert(30, "B")
            );

            check(
                    "Insert 70",
                    tree.insert(70, "C")
            );

            check(
                    "Insert 20",
                    tree.insert(20, "D")
            );

            check(
                    "Insert 40",
                    tree.insert(40, "E")
            );

            check(
                    "Insert 60",
                    tree.insert(60, "F")
            );

            check(
                    "Insert 80",
                    tree.insert(80, "G")
            );

            checkInt(
                    "BST size after inserts",
                    7,
                    tree.size()
            );

            checkInt(
                    "BST height",
                    3,
                    tree.height()
            );

            check(
                    "Duplicate key rejected",
                    !tree.insert(50, "X")
            );

            check(
                    "findKey existing",
                    tree.findKey(40)
            );

            check(
                    "findKey missing",
                    !tree.findKey(999)
            );

            checkInt(
                    "inOrder returns all nodes",
                    7,
                    listSize(tree.inOrder())
            );

            checkInt(
                    "rangeSearch 30..60",
                    4,
                    listSize(
                            tree.rangeSearch(
                                    30,
                                    60
                            )
                    )
            );

            checkInt(
                    "nbKeyComp root",
                    1,
                    tree.nbKeyComp(50)
            );

            check(
                    "remove leaf",
                    tree.removeKey(20)
            );

            check(
                    "remove internal node",
                    tree.removeKey(30)
            );

            check(
                    "remove root",
                    tree.removeKey(50)
            );

            check(
                    "remove missing key returns false",
                    !tree.removeKey(9999)
            );
        }

        // =========================================================
        // 2. Riders
        // =========================================================

        static void testRiders() {

            section("RIDERS");

            RideSharingSystem system =
                    new RideSharingSystem();

            IRider r3 =
                    rider(
                            3,
                            "Same Name",
                            "Riyadh"
                    );

            IRider r1 =
                    rider(
                            1,
                            "Same Name",
                            "Riyadh"
                    );

            IRider r2 =
                    rider(
                            2,
                            "Other Name",
                            "Jeddah"
                    );

            check(
                    "Add rider 3",
                    system.addRider(r3)
            );

            check(
                    "Add rider 1",
                    system.addRider(r1)
            );

            check(
                    "Add rider 2",
                    system.addRider(r2)
            );

            check(
                    "Duplicate rider ID rejected",
                    !system.addRider(
                            rider(
                                    1,
                                    "Duplicate",
                                    "Dammam"
                            )
                    )
            );

            check(
                    "Null rider rejected",
                    !system.addRider(null)
            );

            check(
                    "searchRiderById existing",
                    system.searchRiderById(2)
                            != null
            );

            check(
                    "searchRiderById missing",
                    system.searchRiderById(999)
                            == null
            );

            checkInt(
                    "Search riders by name",
                    2,
                    listSize(
                            system.searchRidersByName(
                                    "Same Name"
                            )
                    )
            );

            checkInt(
                    "Search riders by home city",
                    2,
                    listSize(
                            system.searchRidersByHomeCity(
                                    "Riyadh"
                            )
                    )
            );

            checkInt(
                    "Get all riders",
                    3,
                    listSize(
                            system.getAllRiders()
                    )
            );

            LinkedList<IRider> all =
                    system.getAllRiders();

            all.findFirst();

            checkInt(
                    "Riders sorted by ID - first",
                    1,
                    all.retrieve().getId()
            );
        }

        // =========================================================
        // 3. Drivers
        // =========================================================

        static void testDrivers() {

            section("DRIVERS");

            RideSharingSystem system =
                    new RideSharingSystem();

            IDriver d30 =
                    driver(
                            30,
                            "Driver 30",
                            "CCC3030",
                            VehicleType.SUV
                    );

            IDriver d10 =
                    driver(
                            10,
                            "Driver 10",
                            "AAA1010",
                            VehicleType.SEDAN
                    );

            IDriver d20 =
                    driver(
                            20,
                            "Driver 20",
                            "BBB2020",
                            VehicleType.SEDAN
                    );

            check(
                    "Add driver 30",
                    system.addDriver(d30)
            );

            check(
                    "Add driver 10",
                    system.addDriver(d10)
            );

            check(
                    "Add driver 20",
                    system.addDriver(d20)
            );

            check(
                    "Duplicate driver ID rejected",
                    !system.addDriver(
                            driver(
                                    10,
                                    "Duplicate",
                                    "DDD4040",
                                    VehicleType.VAN
                            )
                    )
            );

            check(
                    "Duplicate plate rejected",
                    !system.addDriver(
                            driver(
                                    40,
                                    "Duplicate Plate",
                                    "AAA1010",
                                    VehicleType.VAN
                            )
                    )
            );

            check(
                    "Search existing driver",
                    system.searchDriverById(20)
                            != null
            );

            check(
                    "Search missing driver",
                    system.searchDriverById(999)
                            == null
            );

            checkInt(
                    "SEDAN drivers count",
                    2,
                    listSize(
                            system.searchDriversByVehicleType(
                                    VehicleType.SEDAN
                            )
                    )
            );

            checkInt(
                    "All drivers count",
                    3,
                    listSize(
                            system.getAllDrivers()
                    )
            );
        }

        // =========================================================
        // Base system
        // =========================================================

        static RideSharingSystem baseSystem() {

            RideSharingSystem system =
                    new RideSharingSystem();

            system.addRider(
                    rider(
                            1,
                            "Rider One",
                            "Riyadh"
                    )
            );

            system.addRider(
                    rider(
                            2,
                            "Rider Two",
                            "Riyadh"
                    )
            );

            system.addRider(
                    rider(
                            3,
                            "Rider Three",
                            "Jeddah"
                    )
            );

            system.addRider(
                    rider(
                            4,
                            "Rider Four",
                            "Dammam"
                    )
            );

            system.addDriver(
                    driver(
                            10,
                            "Driver 10",
                            "AAA1010",
                            VehicleType.SEDAN
                    )
            );

            system.addDriver(
                    driver(
                            20,
                            "Driver 20",
                            "BBB2020",
                            VehicleType.SEDAN
                    )
            );

            system.addDriver(
                    driver(
                            30,
                            "Driver 30",
                            "CCC3030",
                            VehicleType.SUV
                    )
            );

            system.addDriver(
                    driver(
                            40,
                            "Driver 40",
                            "DDD4040",
                            VehicleType.VAN
                    )
            );

            return system;
        }

        // =========================================================
        // 4. Rides
        // =========================================================

        static void testRides() {

            section("RIDES");

            RideSharingSystem system =
                    baseSystem();

            int ride1 =
                    system.schedulePrivateRide(
                            "Airport",
                            "KSU",
                            slot(10, 9, 10),
                            1,
                            10
                    );

            checkInt(
                    "Private ride ID",
                    1,
                    ride1
            );

            int ride2 =
                    system.schedulePrivateRide(
                            "Zoo",
                            "Mall",
                            slot(10, 10, 11),
                            2,
                            20
                    );

            checkInt(
                    "Second private ride ID",
                    2,
                    ride2
            );

            int shared =
                    system.scheduleSharedRide(
                            "KSU",
                            "Olaya",
                            slot(10, 12, 13),
                            new int[]{1, 3},
                            30
                    );

            checkInt(
                    "Shared ride ID",
                    3,
                    shared
            );

            checkInt(
                    "Shared participants",
                    2,
                    listSize(
                            system.getSharedRideParticipants(
                                    shared
                            )
                    )
            );

            checkInt(
                    "All rides count",
                    3,
                    listSize(
                            system.getAllRidesAlphabetically()
                    )
            );

            checkInt(
                    "Airport pickup search",
                    1,
                    listSize(
                            system.searchRidesByPickupLocation(
                                    "Airport"
                            )
                    )
            );
        }

        // =========================================================
        // 5. Conflicts
        // =========================================================

        static void testConflicts() {

            section("SCHEDULING CONFLICTS");

            RideSharingSystem system =
                    baseSystem();

            ITimeSlot original =
                    slot(
                            15,
                            9,
                            10
                    );

            int id =
                    system.schedulePrivateRide(
                            "A",
                            "B",
                            original,
                            1,
                            10
                    );

            checkInt(
                    "Initial ride scheduled",
                    1,
                    id
            );

            ITimeSlot overlapping =
                    new TimeSlot(
                            new DateTime(
                                    2026,
                                    12,
                                    15,
                                    9,
                                    30
                            ),
                            new DateTime(
                                    2026,
                                    12,
                                    15,
                                    10,
                                    30
                            )
                    );

            checkInt(
                    "Same rider overlap rejected",
                    -1,
                    system.schedulePrivateRide(
                            "X",
                            "Y",
                            overlapping,
                            1,
                            20
                    )
            );

            checkInt(
                    "Same driver overlap rejected",
                    -1,
                    system.schedulePrivateRide(
                            "X",
                            "Y",
                            overlapping,
                            2,
                            10
                    )
            );

            checkInt(
                    "Missing rider rejected",
                    -1,
                    system.schedulePrivateRide(
                            "X",
                            "Y",
                            slot(15, 11, 12),
                            999,
                            20
                    )
            );

            checkInt(
                    "Missing driver rejected",
                    -1,
                    system.schedulePrivateRide(
                            "X",
                            "Y",
                            slot(15, 11, 12),
                            2,
                            999
                    )
            );

            checkInt(
                    "Shared ride needs at least 2 riders",
                    -1,
                    system.scheduleSharedRide(
                            "A",
                            "B",
                            slot(15, 12, 13),
                            new int[]{1},
                            30
                    )
            );

            checkInt(
                    "Shared duplicate rider rejected",
                    -1,
                    system.scheduleSharedRide(
                            "A",
                            "B",
                            slot(15, 12, 13),
                            new int[]{1, 1},
                            30
                    )
            );
        }

        // =========================================================
        // 6. Cancel ride
        // =========================================================

        static void testCancelRide() {

            section("CANCEL RIDE");

            RideSharingSystem system =
                    baseSystem();

            int id =
                    system.schedulePrivateRide(
                            "Airport",
                            "KSU",
                            slot(16, 9, 10),
                            1,
                            10
                    );

            check(
                    "Cancel existing ride",
                    system.cancelRide(id)
            );

            checkInt(
                    "Ride removed from ride indexes",
                    0,
                    listSize(
                            system.getAllRidesAlphabetically()
                    )
            );

            checkInt(
                    "Rider schedule cleared",
                    0,
                    system.searchRiderById(1)
                            .getSchedule().size()
            );

            checkInt(
                    "Driver schedule cleared",
                    0,
                    system.searchDriverById(10)
                            .getSchedule().size()
            );

            check(
                    "Cancel missing ride returns false",
                    !system.cancelRide(999)
            );
        }

        // =========================================================
        // 7. Remove rider
        // =========================================================

        static void testRemoveRider() {

            section("REMOVE RIDER");

            RideSharingSystem system =
                    baseSystem();

            system.schedulePrivateRide(
                    "A",
                    "B",
                    slot(17, 9, 10),
                    1,
                    10
            );

            check(
                    "Remove rider",
                    system.removeRider(1)
            );

            check(
                    "Removed rider not searchable",
                    system.searchRiderById(1)
                            == null
            );

            checkInt(
                    "Private ride cascade deleted",
                    0,
                    listSize(
                            system.getAllRidesAlphabetically()
                    )
            );

            checkInt(
                    "Driver schedule cleared after rider removal",
                    0,
                    system.searchDriverById(10)
                            .getSchedule().size()
            );

            check(
                    "Remove same rider again false",
                    !system.removeRider(1)
            );


            RideSharingSystem sharedSystem =
                    baseSystem();

            int shared =
                    sharedSystem.scheduleSharedRide(
                            "KSU",
                            "Olaya",
                            slot(17, 12, 13),
                            new int[]{1, 2},
                            20
                    );

            sharedSystem.removeRider(1);

            checkInt(
                    "Shared ride remains after one rider removed",
                    1,
                    listSize(
                            sharedSystem.getAllRidesAlphabetically()
                    )
            );

            checkInt(
                    "Shared ride now has one participant",
                    1,
                    listSize(
                            sharedSystem.getSharedRideParticipants(
                                    shared
                            )
                    )
            );
        }

        // =========================================================
        // 8. Remove driver
        // =========================================================

        static void testRemoveDriver() {

            section("REMOVE DRIVER");

            RideSharingSystem system =
                    baseSystem();

            system.schedulePrivateRide(
                    "A",
                    "B",
                    slot(18, 9, 10),
                    1,
                    10
            );

            system.schedulePrivateRide(
                    "C",
                    "D",
                    slot(18, 10, 11),
                    2,
                    10
            );

            check(
                    "Remove driver",
                    system.removeDriver(10)
            );

            check(
                    "Removed driver not searchable",
                    system.searchDriverById(10)
                            == null
            );

            checkInt(
                    "Driver rides cascade deleted",
                    0,
                    listSize(
                            system.getAllRidesAlphabetically()
                    )
            );

            checkInt(
                    "Rider 1 schedule cleared",
                    0,
                    system.searchRiderById(1)
                            .getSchedule().size()
            );

            checkInt(
                    "Rider 2 schedule cleared",
                    0,
                    system.searchRiderById(2)
                            .getSchedule().size()
            );
        }

        // =========================================================
        // 9. Searches
        // =========================================================

        static void testSearching() {

            section("SEARCH METHODS");

            RideSharingSystem system =
                    baseSystem();

            system.schedulePrivateRide(
                    "Airport",
                    "KSU",
                    slot(19, 8, 9),
                    1,
                    10
            );

            system.schedulePrivateRide(
                    "Mall",
                    "Olaya",
                    slot(19, 10, 11),
                    2,
                    20
            );

            system.scheduleSharedRide(
                    "Airport",
                    "Diriyah",
                    slot(19, 12, 13),
                    new int[]{1, 3},
                    30
            );

            checkInt(
                    "Search Airport rides",
                    2,
                    listSize(
                            system.searchRidesByPickupLocation(
                                    "Airport"
                            )
                    )
            );

            checkInt(
                    "Search rides by Rider One name",
                    2,
                    listSize(
                            system.searchRidesByRiderName(
                                    "Rider One"
                            )
                    )
            );

            checkInt(
                    "Search rides by pickup time range",
                    2,
                    listSize(
                            system.searchRidesByPickupTimeRange(
                                    new DateTime(
                                            2026,
                                            12,
                                            19,
                                            7,
                                            0
                                    ),
                                    new DateTime(
                                            2026,
                                            12,
                                            19,
                                            11,
                                            0
                                    )
                            )
                    )
            );

            checkInt(
                    "Available SEDAN driver",
                    1,
                    listSize(
                            system.findAvailableDrivers(
                                    slot(19, 8, 9),
                                    VehicleType.SEDAN
                            )
                    )
            );
        }

        // =========================================================
        // 10. Indexes
        // =========================================================

        static void testIndexes() {

            section("INDEX SIZE / HEIGHT");

            RideSharingSystem system =
                    baseSystem();

            checkInt(
                    "RIDERS_BY_ID size",
                    4,
                    system.indexSize(
                            IndexName.RIDERS_BY_ID
                    )
            );

            checkInt(
                    "RIDERS_BY_NAME size",
                    4,
                    system.indexSize(
                            IndexName.RIDERS_BY_NAME
                    )
            );

            checkInt(
                    "RIDERS_BY_HOME_CITY size",
                    3,
                    system.indexSize(
                            IndexName.RIDERS_BY_HOME_CITY
                    )
            );

            checkInt(
                    "DRIVERS_BY_ID size",
                    4,
                    system.indexSize(
                            IndexName.DRIVERS_BY_ID
                    )
            );

            checkInt(
                    "DRIVERS_BY_PLATE size",
                    4,
                    system.indexSize(
                            IndexName.DRIVERS_BY_PLATE
                    )
            );

            checkInt(
                    "DRIVERS_BY_VEHICLE_TYPE size",
                    3,
                    system.indexSize(
                            IndexName.DRIVERS_BY_VEHICLE_TYPE
                    )
            );

            check(
                    "Rider ID height > 0",
                    system.indexHeight(
                            IndexName.RIDERS_BY_ID
                    ) > 0
            );

            check(
                    "nbKeyComp rider > 0",
                    system.nbKeyCompRiderById(3)
                            > 0
            );
        }

        // =========================================================
        // 11. CSV loaders
        // =========================================================

        static void testCSV() {

            section("CSV LOADERS");

            try {

                File folder =
                        new File("temp-tests");

                folder.mkdir();

                FileWriter riders =
                        new FileWriter(
                                "temp-tests/riders.csv"
                        );

                riders.write(
                        "1,Alice,a@test.com,0500000001,Riyadh\n"
                );

                riders.write(
                        "2,Bob,b@test.com,0500000002,Jeddah\n"
                );

                riders.write(
                        "bad,line\n"
                );

                riders.write(
                        "1,Duplicate,d@test.com,0500000003,Dammam\n"
                );

                riders.write(
                        "3,Dana,dana@test.com,0500000004,Riyadh\n"
                );

                riders.close();


                FileWriter drivers =
                        new FileWriter(
                                "temp-tests/drivers.csv"
                        );

                drivers.write(
                        "10,D1,0500000010,AAA1010,SEDAN\n"
                );

                drivers.write(
                        "20,D2,0500000020,BBB2020,SUV\n"
                );

                drivers.write(
                        "10,Dup,0500000030,CCC3030,VAN\n"
                );

                drivers.write(
                        "30,D3,0500000030,DDD3030,VAN\n"
                );

                drivers.close();


                RideSharingSystem system =
                        new RideSharingSystem();

                checkInt(
                        "Load riders CSV",
                        3,
                        system.loadRidersFromCSV(
                                "temp-tests/riders.csv"
                        )
                );

                checkInt(
                        "Load drivers CSV",
                        3,
                        system.loadDriversFromCSV(
                                "temp-tests/drivers.csv"
                        )
                );

                checkInt(
                        "Missing riders file returns -1",
                        -1,
                        new RideSharingSystem()
                                .loadRidersFromCSV(
                                        "not-found.csv"
                                )
                );

                checkInt(
                        "Missing drivers file returns -1",
                        -1,
                        new RideSharingSystem()
                                .loadDriversFromCSV(
                                        "not-found.csv"
                                )
                );

                checkInt(
                        "Missing rides file returns -1",
                        -1,
                        new RideSharingSystem()
                                .loadRidesFromCSV(
                                        "not-found.csv"
                                )
                );

            } catch (Exception e) {

                failed++;

                System.out.println(
                        "[FAIL] CSV setup -> "
                                + e
                );
            }
        }

        // =========================================================
        // 12. Bonus
        // =========================================================

        static void testBonus() {

            section("BONUS");

            RideSharingSystem system =
                    new RideSharingSystem();

            for (int i = 1; i <= 15; i++) {

                system.addRider(
                        rider(
                                i,
                                "Rider " + i,
                                "Riyadh"
                        )
                );
            }

            checkInt(
                    "Rider ID skewed height before balance",
                    15,
                    system.indexHeight(
                            IndexName.RIDERS_BY_ID
                    )
            );

            try {

                Method method =
                        RideSharingSystem.class
                                .getMethod(
                                        "balanceRidersById"
                                );

                method.invoke(system);

                passed++;

                System.out.println(
                        "[PASS] balanceRidersById exists and runs"
                );

                checkInt(
                        "Rider ID height after balance",
                        4,
                        system.indexHeight(
                                IndexName.RIDERS_BY_ID
                        )
                );

                checkInt(
                        "Rider count preserved after balance",
                        15,
                        system.indexSize(
                                IndexName.RIDERS_BY_ID
                        )
                );

            } catch (NoSuchMethodException e) {

                skipped++;

                System.out.println(
                        "[SKIP] balanceRidersById not found"
                );

            } catch (Exception e) {

                failed++;

                System.out.println(
                        "[FAIL] balanceRidersById -> "
                                + e
                );
            }
        }
    }
