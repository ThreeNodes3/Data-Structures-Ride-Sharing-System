/**
 * CSC 212 Phase 2 - all 91 tests in one file. No JUnit needed (Java 8 or later).
 *
 *   BSTTest                 23 tests   your BST class
 *   ModelTest               18 tests   DateTime, TimeSlot, Rider, Driver and the rides
 *   RideSharingSystemTest   50 tests   RideSharingSystem, loaded from the three CSV files
 *
 * How to run:
 *   1. Put this file in the folder that holds your .java files
 *      (in Eclipse or IntelliJ: your project's src folder).
 *   2. Put riders_100.csv, drivers_30.csv and rides_40.csv in the folder you run
 *      from (in Eclipse or IntelliJ: the project folder, next to src).
 *   3. Run Phase2Tests like any class with a main method. From a terminal:
 *          javac *.java
 *          java Phase2Tests
 *
 * Each test prints PASS or FAIL. A failure shows what was expected, what your
 * code returned and the line of this file that checked it. A test that runs
 * for more than 10 seconds is stopped and reported as failed (usually an
 * infinite loop). The last line gives the total.
 *
 * Do not change this file. The tests use only the interfaces and the
 * constructors required in the assignment, and assume your classes are not in
 * a package. The whole file must compile, so every class of the assignment
 * must exist and compile before any test can run.
 */
public class Phase2Tests {

    public static void main(String[] args) {
        int[] bst = BSTTest.runTests();
        int[] model = ModelTest.runTests();
        int[] system = RideSharingSystemTest.runTests();
        int passed = bst[0] + model[0] + system[0];
        int run = bst[1] + model[1] + system[1];
        System.out.println("TOTAL: " + passed + " of " + run + " tests passed");
    }

    // ======================================================================
    // THE TESTS OF YOUR BST
    // ======================================================================

    /**
     * Tests for the generic BST (class BST implementing IBST).
     *
     * Most tests use this tree, built by inserting M, D, T, B, F, R, W, E in that
     * order (the data stored with each key is its position in that order):
     *
     *              M(0)
     *            /      \
     *        D(1)        T(2)
     *       /    \      /    \
     *    B(3)   F(4)  R(5)   W(6)
     *           /
     *        E(7)
     */
    static class BSTTest extends Assertions {

        private static final String[] KEYS = { "M", "D", "T", "B", "F", "R", "W", "E" };

        private BST<String, Integer> tree;

        void setUp() {
            tree = new BST<String, Integer>();
        }

        private void insertAll() {
            for (int i = 0; i < KEYS.length; i++)
                tree.insert(KEYS[i], i);
        }

        // The elements of a LinkedList, separated by spaces ("" if empty).
        private static <T> String str(LinkedList<T> list) {
            StringBuilder sb = new StringBuilder();
            if (list.empty())
                return "";
            list.findFirst();
            while (true) {
                sb.append(list.retrieve());
                if (list.last())
                    break;
                sb.append(' ');
                list.findNext();
            }
            return sb.toString();
        }

        // ---------------------------------------------------------------- basics

        void newTreeIsEmpty() {
            assertTrue(tree.empty());
            assertEquals(0, tree.size());
            assertEquals(0, tree.height());
        }

        void insertIncreasesSize() {
            insertAll();
            assertFalse(tree.empty());
            assertEquals(8, tree.size());
        }

        void insertDuplicateKeyFailsAndKeepsOriginalData() {
            insertAll();
            assertFalse(tree.insert("F", 99));
            assertEquals(8, tree.size());
            assertTrue(tree.findKey("F"));
            assertEquals(4, (int) tree.retrieve());
        }

        void findKeyThenRetrieve() {
            insertAll();
            assertTrue(tree.findKey("R"));
            assertEquals(5, (int) tree.retrieve());
            assertTrue(tree.findKey("M"));
            assertEquals(0, (int) tree.retrieve());
        }

        void findKeyMissingReturnsFalse() {
            assertFalse(tree.findKey("A"), "empty tree");
            insertAll();
            assertFalse(tree.findKey("A"));
            assertFalse(tree.findKey("Z"));
        }

        void retrieveAfterInsertReturnsInsertedData() {
            insertAll();
            assertTrue(tree.insert("G", 42));
            assertEquals(42, (int) tree.retrieve());
        }

        void heightCountsNodesOnLongestPath() {
            tree.insert("M", 0);
            assertEquals(1, tree.height());
            tree = new BST<String, Integer>();
            insertAll();
            assertEquals(4, tree.height());
        }

        void heightOfSortedInsertionIsLinear() {
            BST<Integer, Integer> chain = new BST<Integer, Integer>();
            for (int i = 1; i <= 20; i++)
                chain.insert(i, i);
            assertEquals(20, chain.height());
        }

        void inOrderReturnsDataSortedByKey() {
            insertAll();
            // keys in order: B D E F M R T W
            assertEquals("3 1 7 4 0 5 2 6", str(tree.inOrder()));
        }

        void inOrderOfEmptyTreeIsEmptyList() {
            assertTrue(tree.inOrder().empty());
        }

        // -------------------------------------------------------------- removeKey

        void removeLeaf() {
            insertAll();
            assertTrue(tree.removeKey("E"));
            assertEquals(7, tree.size());
            assertFalse(tree.findKey("E"));
            assertEquals("3 1 4 0 5 2 6", str(tree.inOrder()));
        }

        void removeNodeWithOneChild() {
            insertAll();
            assertTrue(tree.removeKey("F")); // F has one child, E
            assertFalse(tree.findKey("F"));
            assertTrue(tree.findKey("E"));
            assertEquals("3 1 7 0 5 2 6", str(tree.inOrder()));
        }

        void removeNodeWithTwoChildren() {
            insertAll();
            assertTrue(tree.removeKey("M")); // the root, with two children
            assertEquals(7, tree.size());
            assertFalse(tree.findKey("M"));
            assertEquals("3 1 7 4 5 2 6", str(tree.inOrder()));
            for (String k : new String[] { "D", "T", "B", "F", "R", "W", "E" })
                assertTrue(tree.findKey(k), "key " + k + " lost after removing M");
        }

        void removeMissingKeyReturnsFalse() {
            assertFalse(tree.removeKey("A"), "empty tree");
            insertAll();
            assertFalse(tree.removeKey("A"));
            assertEquals(8, tree.size());
        }

        void removeAllKeysEmptiesTree() {
            insertAll();
            for (String k : KEYS)
                assertTrue(tree.removeKey(k));
            assertTrue(tree.empty());
            assertEquals(0, tree.size());
            assertEquals(0, tree.height());
        }

        // ------------------------------------------------------------ rangeSearch

        void rangeSearchReturnsKeysInRangeInOrder() {
            insertAll();
            assertEquals("1 7 4 0 5", str(tree.rangeSearch("C", "R"))); // D E F M R
        }

        void rangeSearchIncludesBothBounds() {
            insertAll();
            assertEquals("1 7 4", str(tree.rangeSearch("D", "F")));
        }

        void rangeSearchWithLowAboveHighIsEmpty() {
            insertAll();
            assertTrue(tree.rangeSearch("R", "C").empty());
        }

        // -------------------------------------------------------------- nbKeyComp

        void nbKeyCompCountsNodesOnSearchPath() {
            insertAll();
            assertEquals(1, tree.nbKeyComp("M"));
            assertEquals(4, tree.nbKeyComp("E"));
            assertEquals(3, tree.nbKeyComp("A"), "absent key: M, D, B");
            assertEquals(3, tree.nbKeyComp("Z"), "absent key: M, T, W");
        }

        void nbKeyCompOnEmptyTreeIsZero() {
            assertEquals(0, tree.nbKeyComp("A"));
        }

        void nbKeyCompDoesNotChangeCurrentNode() {
            insertAll();
            assertTrue(tree.findKey("R"));
            tree.nbKeyComp("B");
            assertEquals(5, (int) tree.retrieve());
        }

        // ------------------------------------------------------------- key types

        void enumKeysAreOrderedByDeclaration() {
            BST<VehicleType, String> types = new BST<VehicleType, String>();
            types.insert(VehicleType.SUV, "SUV");
            types.insert(VehicleType.SEDAN, "SEDAN");
            types.insert(VehicleType.VAN, "VAN");
            types.insert(VehicleType.LUXURY_SEDAN, "LUXURY_SEDAN");
            assertEquals("SEDAN LUXURY_SEDAN SUV VAN", str(types.inOrder()));
        }

        void dateTimeKeysAreOrderedChronologically() {
            BST<IDateTime, String> times = new BST<IDateTime, String>();
            times.insert(new DateTime(2026, 10, 1, 9, 0), "c");
            times.insert(new DateTime(2026, 9, 30, 23, 59), "b");
            times.insert(new DateTime(2025, 12, 31, 0, 0), "a");
            times.insert(new DateTime(2026, 10, 1, 9, 30), "d");
            assertEquals("a b c d", str(times.inOrder()));
            assertTrue(times.findKey(new DateTime(2026, 9, 30, 23, 59)), "equal date/time found as the same key");
        }

        // ------------------------------------------------------------- running


        /** Runs every test and returns {tests passed, tests run}. */
        static int[] runTests() {
            TestRunner<BSTTest> run = new TestRunner<BSTTest>("BSTTest", () -> { BSTTest t = new BSTTest(); t.setUp(); return t; });
            run.test("newTreeIsEmpty", t -> t.newTreeIsEmpty());
            run.test("insertIncreasesSize", t -> t.insertIncreasesSize());
            run.test("insertDuplicateKeyFailsAndKeepsOriginalData", t -> t.insertDuplicateKeyFailsAndKeepsOriginalData());
            run.test("findKeyThenRetrieve", t -> t.findKeyThenRetrieve());
            run.test("findKeyMissingReturnsFalse", t -> t.findKeyMissingReturnsFalse());
            run.test("retrieveAfterInsertReturnsInsertedData", t -> t.retrieveAfterInsertReturnsInsertedData());
            run.test("heightCountsNodesOnLongestPath", t -> t.heightCountsNodesOnLongestPath());
            run.test("heightOfSortedInsertionIsLinear", t -> t.heightOfSortedInsertionIsLinear());
            run.test("inOrderReturnsDataSortedByKey", t -> t.inOrderReturnsDataSortedByKey());
            run.test("inOrderOfEmptyTreeIsEmptyList", t -> t.inOrderOfEmptyTreeIsEmptyList());
            run.test("removeLeaf", t -> t.removeLeaf());
            run.test("removeNodeWithOneChild", t -> t.removeNodeWithOneChild());
            run.test("removeNodeWithTwoChildren", t -> t.removeNodeWithTwoChildren());
            run.test("removeMissingKeyReturnsFalse", t -> t.removeMissingKeyReturnsFalse());
            run.test("removeAllKeysEmptiesTree", t -> t.removeAllKeysEmptiesTree());
            run.test("rangeSearchReturnsKeysInRangeInOrder", t -> t.rangeSearchReturnsKeysInRangeInOrder());
            run.test("rangeSearchIncludesBothBounds", t -> t.rangeSearchIncludesBothBounds());
            run.test("rangeSearchWithLowAboveHighIsEmpty", t -> t.rangeSearchWithLowAboveHighIsEmpty());
            run.test("nbKeyCompCountsNodesOnSearchPath", t -> t.nbKeyCompCountsNodesOnSearchPath());
            run.test("nbKeyCompOnEmptyTreeIsZero", t -> t.nbKeyCompOnEmptyTreeIsZero());
            run.test("nbKeyCompDoesNotChangeCurrentNode", t -> t.nbKeyCompDoesNotChangeCurrentNode());
            run.test("enumKeysAreOrderedByDeclaration", t -> t.enumKeysAreOrderedByDeclaration());
            run.test("dateTimeKeysAreOrderedChronologically", t -> t.dateTimeKeysAreOrderedChronologically());
            return new int[] { run.finish(), run.testsRun() };
        }
    }

    // ======================================================================
    // THE TESTS OF THE MODEL CLASSES
    // ======================================================================

    /**
     * Tests for DateTime, TimeSlot, Rider, Driver, PrivateRide and SharedRide,
     * using only the interfaces and the mandatory constructors.
     */
    static class ModelTest extends Assertions {

        private static IDateTime dt(int y, int mo, int d, int h, int mi) {
            return new DateTime(y, mo, d, h, mi);
        }

        // A slot on 01/10/2027 from h1:m1 to h2:m2.
        private static ITimeSlot slot(int h1, int m1, int h2, int m2) {
            return new TimeSlot(dt(2027, 1, 10, h1, m1), dt(2027, 1, 10, h2, m2));
        }

        private static IRider rider(int id) {
            return new Rider(id, "Rider " + id, "r" + id + "@example.com", "0551234567", "RiyadhNorth");
        }

        private static IDriver driver(int id) {
            return new Driver(id, "Driver " + id, "0559876543", "ABC1234", VehicleType.SEDAN);
        }

        private static <T> String ids(LinkedList<T> list) {
            StringBuilder sb = new StringBuilder();
            if (list.empty())
                return "";
            list.findFirst();
            while (true) {
                sb.append(((IPerson) list.retrieve()).getId());
                if (list.last())
                    break;
                sb.append(' ');
                list.findNext();
            }
            return sb.toString();
        }

        // -------------------------------------------------------------- DateTime

        void dateTimeGetters() {
            IDateTime d = dt(2026, 9, 19, 16, 30);
            assertEquals(2026, d.getYear());
            assertEquals(9, d.getMonth());
            assertEquals(19, d.getDay());
            assertEquals(16, d.getHour());
            assertEquals(30, d.getMinute());
        }

        void dateTimeComparesChronologically() {
            IDateTime[] ordered = { dt(2025, 12, 31, 23, 59), dt(2026, 1, 1, 0, 0), dt(2026, 1, 1, 0, 1),
                    dt(2026, 1, 1, 1, 0), dt(2026, 1, 2, 0, 0), dt(2026, 2, 1, 0, 0) };
            for (int i = 0; i + 1 < ordered.length; i++) {
                assertTrue(ordered[i].compareTo(ordered[i + 1]) < 0, "element " + i + " should be before " + (i + 1));
                assertTrue(ordered[i + 1].compareTo(ordered[i]) > 0, "element " + (i + 1) + " should be after " + i);
            }
            assertEquals(0, dt(2026, 5, 5, 5, 5).compareTo(dt(2026, 5, 5, 5, 5)));
        }

        // -------------------------------------------------------------- TimeSlot

        void timeSlotKeepsStartAndEnd() {
            ITimeSlot s = slot(8, 0, 9, 30);
            assertEquals(0, s.getStart().compareTo(dt(2027, 1, 10, 8, 0)));
            assertEquals(0, s.getEnd().compareTo(dt(2027, 1, 10, 9, 30)));
        }

        void timeSlotRejectsEndBeforeStart() {
            assertThrows(IllegalArgumentException.class, () -> slot(9, 0, 8, 0));
        }

        void timeSlotRejectsEmptyInterval() {
            assertThrows(IllegalArgumentException.class, () -> slot(9, 0, 9, 0));
        }

        void overlappingTimeSlotsCompareAsZero() {
            assertEquals(0, slot(8, 0, 9, 0).compareTo(slot(8, 30, 9, 30)), "partial overlap");
            assertEquals(0, slot(8, 30, 9, 30).compareTo(slot(8, 0, 9, 0)), "partial overlap, reversed");
            assertEquals(0, slot(8, 0, 12, 0).compareTo(slot(9, 0, 10, 0)), "one inside the other");
            assertEquals(0, slot(8, 0, 9, 0).compareTo(slot(8, 0, 9, 0)), "same slot");
        }

        void separateTimeSlotsCompareByTime() {
            assertTrue(slot(8, 0, 9, 0).compareTo(slot(10, 0, 11, 0)) < 0);
            assertTrue(slot(10, 0, 11, 0).compareTo(slot(8, 0, 9, 0)) > 0);
        }

        void backToBackTimeSlotsDoNotOverlap() {
            assertTrue(slot(8, 0, 9, 0).compareTo(slot(9, 0, 10, 0)) < 0);
            assertTrue(slot(9, 0, 10, 0).compareTo(slot(8, 0, 9, 0)) > 0);
        }

        // ------------------------------------------------------- Rider and Driver

        void riderConstructorStoresFieldsInCsvOrder() {
            IRider r = new Rider(7, "Sara Al-Harbi", "sara@example.com", "0551112222", "JeddahNorth");
            assertEquals(7, r.getId());
            assertEquals("Sara Al-Harbi", r.getName());
            assertEquals("sara@example.com", r.getEmail());
            assertEquals("0551112222", r.getPhoneNumber());
            assertEquals("JeddahNorth", r.getHomeCity());
        }

        void invalidPhoneNumberRejected() {
            assertThrows(IllegalArgumentException.class, () -> new Rider(1, "A", "a@x.com", "12345", "C"), "too short");
            assertThrows(IllegalArgumentException.class, () -> new Rider(1, "A", "a@x.com", "05512345678", "C"), "too long");
            assertThrows(IllegalArgumentException.class, () -> new Rider(1, "A", "a@x.com", "05512a4567", "C"), "not digits");
            assertThrows(IllegalArgumentException.class, () -> new Driver(1, "A", "123", "ABC1234", VehicleType.VAN), "driver");
        }

        void setPhoneNumberValidates() {
            IRider r = rider(1);
            r.setPhoneNumber("0509998888");
            assertEquals("0509998888", r.getPhoneNumber());
            assertThrows(IllegalArgumentException.class, () -> r.setPhoneNumber("050999888"));
        }

        void driverConstructorStoresFields() {
            IDriver d = new Driver(3, "Khalid Al-Harbi", "0511491316", "PWO2326", VehicleType.VAN);
            assertEquals(3, d.getId());
            assertEquals("Khalid Al-Harbi", d.getName());
            assertEquals("0511491316", d.getPhoneNumber());
            assertEquals("PWO2326", d.getVehiclePlate());
            assertEquals(VehicleType.VAN, d.getVehicleType());
        }

        void invalidVehiclePlateRejected() {
            String[] bad = { "abc1234", "AB12345", "ABCD123", "ABC123", "ABC12345", "1234ABC" };
            for (String p : bad)
                assertThrows(IllegalArgumentException.class,
                        () -> new Driver(1, "A", "0551234567", p, VehicleType.SUV), "plate " + p);
        }

        void ridersAndDriversCompareById() {
            assertTrue(rider(1).compareTo(rider(2)) < 0);
            assertTrue(rider(2).compareTo(rider(1)) > 0);
            assertEquals(0, rider(5).compareTo(new Rider(5, "Other", "o@x.com", "0550000000", "Other")));
            assertTrue(driver(3).compareTo(driver(9)) < 0);
            assertEquals(0, driver(4).compareTo(driver(4)));
        }

        void newPersonHasEmptySchedule() {
            assertNotNull(rider(1).getSchedule());
            assertTrue(rider(1).getSchedule().empty());
            assertTrue(driver(1).getSchedule().empty());
        }

        // ------------------------------------------------------------------ rides

        void privateRideStoresFields() {
            IRider r = rider(34);
            IDriver d = driver(14);
            ITimeSlot s = slot(16, 30, 17, 15);
            IPrivateRide ride = new PrivateRide(3, "RiyadhNorth", "KhobarSouth", s, r, d);
            assertEquals(3, ride.getRideId());
            assertEquals("RiyadhNorth", ride.getPickupLocation());
            assertEquals("KhobarSouth", ride.getDropoffLocation());
            assertEquals(0, ride.getTimeSlot().compareTo(s));
            assertEquals(14, ride.getDriver().getId());
            assertEquals(34, ride.getRider().getId());
            assertTrue(ride.hasRider(34));
            assertFalse(ride.hasRider(35));
        }

        void ridesCompareByRideId() {
            IRide a = new PrivateRide(1, "Z", "A", slot(8, 0, 9, 0), rider(1), driver(1));
            IRide b = new SharedRide(2, "A", "Z", slot(10, 0, 11, 0), driver(2));
            assertTrue(a.compareTo(b) < 0, "ride 1 before ride 2, even though its pickup location is later");
            assertTrue(b.compareTo(a) > 0);
        }

        void sharedRideParticipants() {
            ISharedRide ride = new SharedRide(17, "ArarNorth", "RiyadhWest", slot(15, 30, 16, 15), driver(14));
            assertTrue(ride.isEmpty());
            assertTrue(ride.addParticipant(rider(30)));
            assertTrue(ride.addParticipant(rider(10)));
            assertTrue(ride.addParticipant(rider(20)));
            assertFalse(ride.addParticipant(rider(10)), "duplicate participant");
            assertEquals("10 20 30", ids(ride.getParticipants()), "sorted by rider ID");
            assertTrue(ride.hasRider(20));
            assertTrue(ride.removeParticipantById(20));
            assertFalse(ride.removeParticipantById(20), "already removed");
            assertFalse(ride.hasRider(20));
            assertTrue(ride.removeParticipantById(10));
            assertTrue(ride.removeParticipantById(30));
            assertTrue(ride.isEmpty());
            assertTrue(ride.getParticipants().empty());
        }

        // ------------------------------------------------------------- running


        /** Runs every test and returns {tests passed, tests run}. */
        static int[] runTests() {
            TestRunner<ModelTest> run = new TestRunner<ModelTest>("ModelTest", () -> new ModelTest());
            run.test("dateTimeGetters", t -> t.dateTimeGetters());
            run.test("dateTimeComparesChronologically", t -> t.dateTimeComparesChronologically());
            run.test("timeSlotKeepsStartAndEnd", t -> t.timeSlotKeepsStartAndEnd());
            run.test("timeSlotRejectsEndBeforeStart", t -> t.timeSlotRejectsEndBeforeStart());
            run.test("timeSlotRejectsEmptyInterval", t -> t.timeSlotRejectsEmptyInterval());
            run.test("overlappingTimeSlotsCompareAsZero", t -> t.overlappingTimeSlotsCompareAsZero());
            run.test("separateTimeSlotsCompareByTime", t -> t.separateTimeSlotsCompareByTime());
            run.test("backToBackTimeSlotsDoNotOverlap", t -> t.backToBackTimeSlotsDoNotOverlap());
            run.test("riderConstructorStoresFieldsInCsvOrder", t -> t.riderConstructorStoresFieldsInCsvOrder());
            run.test("invalidPhoneNumberRejected", t -> t.invalidPhoneNumberRejected());
            run.test("setPhoneNumberValidates", t -> t.setPhoneNumberValidates());
            run.test("driverConstructorStoresFields", t -> t.driverConstructorStoresFields());
            run.test("invalidVehiclePlateRejected", t -> t.invalidVehiclePlateRejected());
            run.test("ridersAndDriversCompareById", t -> t.ridersAndDriversCompareById());
            run.test("newPersonHasEmptySchedule", t -> t.newPersonHasEmptySchedule());
            run.test("privateRideStoresFields", t -> t.privateRideStoresFields());
            run.test("ridesCompareByRideId", t -> t.ridesCompareByRideId());
            run.test("sharedRideParticipants", t -> t.sharedRideParticipants());
            return new int[] { run.finish(), run.testsRun() };
        }
    }

    // ======================================================================
    // THE TESTS OF RideSharingSystem
    // ======================================================================

    /**
     * Tests for RideSharingSystem. Before each test, a new system is created and
     * riders_100.csv, drivers_30.csv and rides_40.csv are loaded from the working
     * directory. Expected values come from those files; for example, ride i is
     * the ride on line i of rides_40.csv.
     */
    static class RideSharingSystemTest extends Assertions {

        private RideSharingSystem sys;

        void setUp() {
            sys = new RideSharingSystem();
            sys.loadRidersFromCSV("riders_100.csv");
            sys.loadDriversFromCSV("drivers_30.csv");
            sys.loadRidesFromCSV("rides_40.csv");
        }

        // ---------------------------------------------------------------- helpers

        private static IDateTime dt(int y, int mo, int d, int h, int mi) {
            return new DateTime(y, mo, d, h, mi);
        }

        private static ITimeSlot slot(IDateTime start, IDateTime end) {
            return new TimeSlot(start, end);
        }

        // IDs of the riders/drivers/rides in a list, separated by spaces ("" if empty).
        private static <T> String ids(LinkedList<T> list) {
            assertNotNull(list, "a LinkedList result must never be null");
            StringBuilder sb = new StringBuilder();
            if (list.empty())
                return "";
            list.findFirst();
            while (true) {
                Object o = list.retrieve();
                sb.append(o instanceof IRide ? ((IRide) o).getRideId() : ((IPerson) o).getId());
                if (list.last())
                    break;
                sb.append(' ');
                list.findNext();
            }
            return sb.toString();
        }

        private static <T> int count(LinkedList<T> list) {
            String s = ids(list);
            return s.isEmpty() ? 0 : s.split(" ").length;
        }

        // Finds a ride through the public interface (null if absent).
        private IRide ride(int rideId) {
            LinkedList<IRide> all = sys.getAllRidesAlphabetically();
            if (all.empty())
                return null;
            all.findFirst();
            while (true) {
                if (all.retrieve().getRideId() == rideId)
                    return all.retrieve();
                if (all.last())
                    return null;
                all.findNext();
            }
        }

        private static boolean contains(String idList, int id) {
            return (" " + idList + " ").contains(" " + id + " ");
        }

        // Ride 1: SHARED, RiyadhSouth, 10/28/2026 08:45 - 10:15, driver 4, riders 27 and 15.
        private ITimeSlot ride1Slot() {
            return slot(dt(2026, 10, 28, 8, 45), dt(2026, 10, 28, 10, 15));
        }

        // Ride 3: PRIVATE, RiyadhNorth, 09/19/2026 16:30 - 17:15, driver 14, rider 34.
        private ITimeSlot ride3Slot() {
            return slot(dt(2026, 9, 19, 16, 30), dt(2026, 9, 19, 17, 15));
        }

        // A slot in 2027, when nobody has a ride.
        private ITimeSlot freeSlot(int day) {
            return slot(dt(2027, 1, day, 8, 0), dt(2027, 1, day, 9, 0));
        }

        // ---------------------------------------------------------------- loading

        void loadingReturnsNumberOfRecords() {
            RideSharingSystem s = new RideSharingSystem();
            assertEquals(100, s.loadRidersFromCSV("riders_100.csv"));
            assertEquals(30, s.loadDriversFromCSV("drivers_30.csv"));
            assertEquals(40, s.loadRidesFromCSV("rides_40.csv"));
        }

        void loadingMissingFileReturnsMinusOne() {
            RideSharingSystem s = new RideSharingSystem();
            assertEquals(-1, s.loadRidersFromCSV("no_such_file.csv"));
            assertEquals(-1, s.loadDriversFromCSV("no_such_file.csv"));
            assertEquals(-1, s.loadRidesFromCSV("no_such_file.csv"));
        }

        void ridesFromCsvGetIdsInFileOrder() {
            IRide r1 = ride(1);
            assertNotNull(r1);
            assertEquals("RiyadhSouth", r1.getPickupLocation());
            assertEquals(4, r1.getDriver().getId());
            IRide r40 = ride(40);
            assertNotNull(r40);
            assertEquals("MadinahEast", r40.getPickupLocation());
            assertNull(ride(41));
        }

        // -------------------------------------------------------- tree statistics

        void indexSizesAfterLoading() {
            assertEquals(100, sys.indexSize(IndexName.RIDERS_BY_ID));
            assertEquals(96, sys.indexSize(IndexName.RIDERS_BY_NAME));
            assertEquals(28, sys.indexSize(IndexName.RIDERS_BY_HOME_CITY));
            assertEquals(30, sys.indexSize(IndexName.DRIVERS_BY_ID));
            assertEquals(30, sys.indexSize(IndexName.DRIVERS_BY_PLATE));
            assertEquals(4, sys.indexSize(IndexName.DRIVERS_BY_VEHICLE_TYPE));
            assertEquals(40, sys.indexSize(IndexName.RIDES_BY_ID));
            assertEquals(24, sys.indexSize(IndexName.RIDES_BY_PICKUP_LOCATION));
            assertEquals(40, sys.indexSize(IndexName.RIDES_BY_PICKUP_TIME));
        }

        void indexHeightsAfterLoading() {
            assertEquals(100, sys.indexHeight(IndexName.RIDERS_BY_ID));
            assertEquals(13, sys.indexHeight(IndexName.RIDERS_BY_NAME));
            assertEquals(11, sys.indexHeight(IndexName.RIDERS_BY_HOME_CITY));
            assertEquals(30, sys.indexHeight(IndexName.DRIVERS_BY_ID));
            assertEquals(7, sys.indexHeight(IndexName.DRIVERS_BY_PLATE));
            assertEquals(3, sys.indexHeight(IndexName.DRIVERS_BY_VEHICLE_TYPE));
            assertEquals(40, sys.indexHeight(IndexName.RIDES_BY_ID));
            assertEquals(11, sys.indexHeight(IndexName.RIDES_BY_PICKUP_LOCATION));
            assertEquals(10, sys.indexHeight(IndexName.RIDES_BY_PICKUP_TIME));
        }

        void nbKeyCompOnRiderIdIndex() {
            assertEquals(1, sys.nbKeyCompRiderById(1));
            assertEquals(50, sys.nbKeyCompRiderById(50));
            assertEquals(100, sys.nbKeyCompRiderById(100));
            assertEquals(100, sys.nbKeyCompRiderById(101), "absent ID: the whole chain is visited");
        }

        // ----------------------------------------------------------------- riders

        void getAllRidersSortedById() {
            LinkedList<IRider> all = sys.getAllRiders();
            assertEquals(100, count(all));
            StringBuilder expected = new StringBuilder();
            for (int i = 1; i <= 100; i++)
                expected.append(i == 1 ? "" : " ").append(i);
            assertEquals(expected.toString(), ids(all));
        }

        void searchRiderById() {
            IRider r = sys.searchRiderById(10);
            assertNotNull(r);
            assertEquals("Mohammed Al-Otaibi", r.getName());
            assertEquals("QassimNorth", r.getHomeCity());
            assertNull(sys.searchRiderById(101));
        }

        void searchRidersByNameReturnsAllDuplicatesSortedById() {
            assertEquals("10 55", ids(sys.searchRidersByName("Mohammed Al-Otaibi")));
            assertEquals("", ids(sys.searchRidersByName("Nobody Here")));
        }

        void searchRidersByHomeCity() {
            assertEquals("6 83 85", ids(sys.searchRidersByHomeCity("AbhaCenter")));
            assertEquals("18 36 52 55 61 100", ids(sys.searchRidersByHomeCity("RiyadhNorth")));
            assertEquals("", ids(sys.searchRidersByHomeCity("NoSuchCity")));
        }

        void addRiderWithDuplicateIdFails() {
            assertFalse(sys.addRider(new Rider(5, "New Person", "n@x.com", "0551234567", "TabukNorth")));
            assertEquals(100, sys.indexSize(IndexName.RIDERS_BY_ID));
            assertEquals("", ids(sys.searchRidersByName("New Person")), "rejected rider left in the name index");
        }

        void addRiderUpdatesAllRiderIndexes() {
            assertTrue(sys.addRider(new Rider(101, "Mohammed Al-Otaibi", "m@x.com", "0551234567", "NewCity")));
            assertEquals(101, sys.indexSize(IndexName.RIDERS_BY_ID));
            assertEquals(96, sys.indexSize(IndexName.RIDERS_BY_NAME), "existing name: no new outer key");
            assertEquals(29, sys.indexSize(IndexName.RIDERS_BY_HOME_CITY), "new city: one new outer key");
            assertEquals("10 55 101", ids(sys.searchRidersByName("Mohammed Al-Otaibi")));
            assertEquals("101", ids(sys.searchRidersByHomeCity("NewCity")));
            assertNotNull(sys.searchRiderById(101));
        }

        // ---------------------------------------------------------------- drivers

        void getAllDriversSortedById() {
            LinkedList<IDriver> all = sys.getAllDrivers();
            assertEquals(30, count(all));
            assertTrue(ids(all).startsWith("1 2 3 "));
            assertTrue(ids(all).endsWith(" 29 30"));
        }

        void searchDriversByVehicleType() {
            assertEquals("5 8 13 16 18 19 20 21 24 27 29", ids(sys.searchDriversByVehicleType(VehicleType.SEDAN)));
            assertEquals("4 6 7 12 14 26", ids(sys.searchDriversByVehicleType(VehicleType.LUXURY_SEDAN)));
        }

        void addDriverWithDuplicateIdFails() {
            assertFalse(sys.addDriver(new Driver(14, "New Driver", "0551234567", "ZZZ9999", VehicleType.SUV)));
            assertEquals(30, sys.indexSize(IndexName.DRIVERS_BY_PLATE), "rejected driver left in the plate index");
        }

        void addDriverWithDuplicatePlateFailsAndLeavesNoTrace() {
            // Driver 14's plate is ORU4649.
            assertFalse(sys.addDriver(new Driver(31, "New Driver", "0551234567", "ORU4649", VehicleType.SUV)));
            assertNull(sys.searchDriverById(31), "rejected driver left in the ID index");
            assertEquals(30, sys.indexSize(IndexName.DRIVERS_BY_ID));
            assertFalse(contains(ids(sys.searchDriversByVehicleType(VehicleType.SUV)), 31));
        }

        void addDriverUpdatesIndexes() {
            assertTrue(sys.addDriver(new Driver(31, "New Driver", "0551234567", "ZZZ9999", VehicleType.VAN)));
            assertNotNull(sys.searchDriverById(31));
            assertEquals(31, sys.indexSize(IndexName.DRIVERS_BY_PLATE));
            assertTrue(contains(ids(sys.searchDriversByVehicleType(VehicleType.VAN)), 31));
        }

        // ------------------------------------------------------- ride searches

        void getAllRidesAlphabeticallyByPickupLocationThenId() {
            LinkedList<IRide> all = sys.getAllRidesAlphabetically();
            assertEquals(40, count(all));
            all.findFirst();
            IRide prev = all.retrieve();
            while (!all.last()) {
                all.findNext();
                IRide cur = all.retrieve();
                int c = prev.getPickupLocation().compareTo(cur.getPickupLocation());
                assertTrue(c < 0 || (c == 0 && prev.getRideId() < cur.getRideId()),
                        "ride " + prev.getRideId() + " listed before ride " + cur.getRideId());
                prev = cur;
            }
        }

        void searchRidesByPickupLocation() {
            assertEquals("17 19 26", ids(sys.searchRidesByPickupLocation("ArarNorth")));
            assertEquals("", ids(sys.searchRidesByPickupLocation("Nowhere")));
        }

        void searchRidesByRiderName() {
            // Riders 10 and 55 are both named Mohammed Al-Otaibi; only rider 55 has a ride (ride 10).
            assertEquals("10", ids(sys.searchRidesByRiderName("Mohammed Al-Otaibi")));
            assertEquals("", ids(sys.searchRidesByRiderName("Nobody Here")));
        }

        void getSharedRideParticipants() {
            assertEquals("15 27", ids(sys.getSharedRideParticipants(1)));
            assertEquals("14 26 82", ids(sys.getSharedRideParticipants(17)));
            assertEquals("", ids(sys.getSharedRideParticipants(3)), "ride 3 is private");
            assertEquals("", ids(sys.getSharedRideParticipants(99)), "no such ride");
        }

        void searchRidesByPickupTimeRange() {
            LinkedList<IRide> r = sys.searchRidesByPickupTimeRange(dt(2026, 9, 10, 0, 0), dt(2026, 9, 20, 23, 59));
            assertEquals("26 36 29 8 19 3 11", ids(r), "sorted by pickup date/time");
        }

        void pickupTimeRangeIncludesBounds() {
            // Ride 3 is picked up at exactly 09/19/2026 16:30.
            IDateTime t = dt(2026, 9, 19, 16, 30);
            assertEquals("3", ids(sys.searchRidesByPickupTimeRange(t, t)));
        }

        void pickupTimeRangeWithFromAfterToIsEmpty() {
            assertEquals("", ids(sys.searchRidesByPickupTimeRange(dt(2026, 9, 20, 0, 0), dt(2026, 9, 10, 0, 0))));
        }

        void personScheduleIsInTimeOrder() {
            assertEquals("3 38 6 17", ids(sys.searchDriverById(14).getSchedule().inOrder()));
            assertEquals("13 38 35", ids(sys.searchRiderById(30).getSchedule().inOrder()));
        }

        // ------------------------------------------------------------- scheduling

        void newRideGetsNextId() {
            assertEquals(41, sys.schedulePrivateRide("RiyadhNorth", "RiyadhSouth", freeSlot(1), 1, 1));
            assertEquals(42, sys.schedulePrivateRide("RiyadhNorth", "RiyadhSouth", freeSlot(2), 1, 1));
        }

        void failedSchedulingDoesNotUseAnId() {
            assertEquals(-1, sys.schedulePrivateRide("A", "B", freeSlot(1), 999, 1), "unknown rider");
            assertEquals(41, sys.schedulePrivateRide("A", "B", freeSlot(1), 1, 1));
        }

        void unknownRiderOrDriverRejected() {
            assertEquals(-1, sys.schedulePrivateRide("A", "B", freeSlot(1), 999, 1));
            assertEquals(-1, sys.schedulePrivateRide("A", "B", freeSlot(1), 1, 999));
            assertEquals(-1, sys.scheduleSharedRide("A", "B", freeSlot(1), new int[] { 1, 999 }, 1));
        }

        void driverConflictRejected() {
            // Driver 4 drives ride 1; rider 99 is free then.
            assertEquals(-1, sys.schedulePrivateRide("A", "B", ride1Slot(), 99, 4));
            ITimeSlot overlapping = slot(dt(2026, 10, 28, 10, 0), dt(2026, 10, 28, 11, 0));
            assertEquals(-1, sys.schedulePrivateRide("A", "B", overlapping, 99, 4));
        }

        void riderConflictRejected() {
            // Rider 27 is in ride 1; driver 1 has no rides.
            assertEquals(-1, sys.schedulePrivateRide("A", "B", ride1Slot(), 27, 1));
        }

        void backToBackRideAllowed() {
            // Ride 3 (driver 14) ends at 09/19/2026 17:15; rider 1 is free then.
            ITimeSlot next = slot(dt(2026, 9, 19, 17, 15), dt(2026, 9, 19, 18, 0));
            assertEquals(41, sys.schedulePrivateRide("RiyadhNorth", "RiyadhEast", next, 1, 14));
        }

        void slotOverlappingSeveralRidesIsAConflict() {
            // Driver 14 has rides on 09/19, 10/06, 10/07 and 10/21.
            ITimeSlot wide = slot(dt(2026, 9, 1, 0, 0), dt(2026, 10, 31, 0, 0));
            assertEquals(-1, sys.schedulePrivateRide("A", "B", wide, 1, 14));
            assertTrue(sys.searchDriverById(14).getSchedule().findKey(wide));
        }

        void scheduledRideIsAddedToIndexesAndSchedules() {
            int id = sys.scheduleSharedRide("NewPickup", "RiyadhEast", freeSlot(5), new int[] { 2, 1 }, 1);
            assertEquals(41, id);
            assertEquals(41, sys.indexSize(IndexName.RIDES_BY_ID));
            assertEquals("41", ids(sys.searchRidesByPickupLocation("NewPickup")));
            assertEquals("41", ids(sys.searchRidesByPickupTimeRange(dt(2027, 1, 5, 8, 0), dt(2027, 1, 5, 8, 0))));
            assertEquals("1 2", ids(sys.getSharedRideParticipants(41)), "participants sorted by rider ID");
            assertTrue(sys.searchRiderById(1).getSchedule().findKey(freeSlot(5)));
            assertTrue(sys.searchRiderById(2).getSchedule().findKey(freeSlot(5)));
            assertTrue(sys.searchDriverById(1).getSchedule().findKey(freeSlot(5)));
        }

        void sharedRideWithDuplicateRiderIdsRejected() {
            assertEquals(-1, sys.scheduleSharedRide("A", "B", freeSlot(1), new int[] { 5, 5, 7 }, 2));
        }

        void sharedRideWithOneRiderRejected() {
            assertEquals(-1, sys.scheduleSharedRide("A", "B", freeSlot(1), new int[] { 5 }, 2));
        }

        void failedSharedRideChangesNothing() {
            // Rider 27 is busy during ride 1, so the whole ride must be rejected.
            assertEquals(-1, sys.scheduleSharedRide("A", "B", ride1Slot(), new int[] { 1, 27 }, 1));
            assertFalse(sys.searchRiderById(1).getSchedule().findKey(ride1Slot()), "rider 1 must not be booked");
            assertFalse(sys.searchDriverById(1).getSchedule().findKey(ride1Slot()), "driver 1 must not be booked");
            assertEquals(40, sys.indexSize(IndexName.RIDES_BY_ID));
        }

        void findAvailableDrivers() {
            // During ride 1, every luxury-sedan driver except driver 4 is free.
            assertEquals("6 7 12 14 26", ids(sys.findAvailableDrivers(ride1Slot(), VehicleType.LUXURY_SEDAN)));
            assertEquals("4 6 7 12 14 26", ids(sys.findAvailableDrivers(freeSlot(1), VehicleType.LUXURY_SEDAN)));
        }

        // -------------------------------------------------------------- cancelRide

        void cancelRideRemovesItFromEveryIndexAndSchedule() {
            assertTrue(sys.cancelRide(3));
            assertNull(ride(3));
            assertEquals(39, sys.indexSize(IndexName.RIDES_BY_ID));
            assertFalse(contains(ids(sys.searchRidesByPickupLocation("RiyadhNorth")), 3));
            assertEquals("", ids(sys.searchRidesByPickupTimeRange(ride3Slot().getStart(), ride3Slot().getStart())));
            assertFalse(sys.searchDriverById(14).getSchedule().findKey(ride3Slot()), "still in the driver's schedule");
            assertFalse(sys.searchRiderById(34).getSchedule().findKey(ride3Slot()), "still in the rider's schedule");
        }

        void cancelSharedRideFreesEveryParticipant() {
            assertTrue(sys.cancelRide(1));
            assertFalse(sys.searchRiderById(15).getSchedule().findKey(ride1Slot()));
            assertFalse(sys.searchRiderById(27).getSchedule().findKey(ride1Slot()));
            assertFalse(sys.searchDriverById(4).getSchedule().findKey(ride1Slot()));
        }

        void cancelMissingRideReturnsFalse() {
            assertFalse(sys.cancelRide(99));
            assertTrue(sys.cancelRide(3));
            assertFalse(sys.cancelRide(3), "already cancelled");
        }

        void cancelledRideIdIsNotReused() {
            assertTrue(sys.cancelRide(40));
            assertEquals(41, sys.schedulePrivateRide("A", "B", freeSlot(1), 1, 1));
        }

        void slotIsFreeAgainAfterCancelling() {
            assertTrue(sys.cancelRide(3));
            assertEquals(41, sys.schedulePrivateRide("RiyadhNorth", "KhobarSouth", ride3Slot(), 34, 14));
        }

        // -------------------------------------------------------------- removeRider

        void removeRiderDeletesTheirPrivateRides() {
            // Rider 34's only ride is private ride 3.
            assertTrue(sys.removeRider(34));
            assertNull(sys.searchRiderById(34));
            assertNull(ride(3));
            assertFalse(sys.searchDriverById(14).getSchedule().findKey(ride3Slot()));
        }

        void removeRiderKeepsSharedRideWithOtherRiders() {
            assertTrue(sys.removeRider(27));
            assertNotNull(ride(1), "ride 1 still has rider 15");
            assertEquals("15", ids(sys.getSharedRideParticipants(1)));
            assertTrue(sys.searchDriverById(4).getSchedule().findKey(ride1Slot()));
        }

        void removingLastRiderDeletesSharedRide() {
            assertTrue(sys.removeRider(27));
            assertTrue(sys.removeRider(15));
            assertNull(ride(1));
            assertEquals(39, sys.indexSize(IndexName.RIDES_BY_ID));
            assertFalse(sys.searchDriverById(4).getSchedule().findKey(ride1Slot()));
        }

        void removeRiderUpdatesAllRiderIndexes() {
            assertTrue(sys.removeRider(10));
            assertEquals("55", ids(sys.searchRidersByName("Mohammed Al-Otaibi")));
            assertEquals(96, sys.indexSize(IndexName.RIDERS_BY_NAME), "name still used by rider 55");
            assertTrue(sys.removeRider(55));
            assertEquals("", ids(sys.searchRidersByName("Mohammed Al-Otaibi")));
            assertEquals(95, sys.indexSize(IndexName.RIDERS_BY_NAME), "empty inner BST must be removed");
            assertEquals(98, sys.indexSize(IndexName.RIDERS_BY_ID));
            assertFalse(contains(ids(sys.searchRidersByHomeCity("RiyadhNorth")), 55));
        }

        void removeMissingRiderReturnsFalse() {
            assertFalse(sys.removeRider(101));
            assertTrue(sys.removeRider(34));
            assertFalse(sys.removeRider(34), "already removed");
        }

        // ------------------------------------------------------------- removeDriver

        void removeDriverDeletesAllTheirRides() {
            // Driver 14 drives rides 3, 38, 6 and 17.
            assertTrue(sys.removeDriver(14));
            assertNull(sys.searchDriverById(14));
            for (int id : new int[] { 3, 6, 17, 38 })
                assertNull(ride(id), "ride " + id + " should be deleted");
            assertEquals(36, sys.indexSize(IndexName.RIDES_BY_ID));
            assertEquals("13 35", ids(sys.searchRiderById(30).getSchedule().inOrder()), "rider 30 loses ride 38 only");
            assertEquals("28", ids(sys.searchRiderById(14).getSchedule().inOrder()), "rider 14 loses shared ride 17");
        }

        void removeDriverUpdatesAllDriverIndexes() {
            assertTrue(sys.removeDriver(14));
            assertEquals("4 6 7 12 26", ids(sys.searchDriversByVehicleType(VehicleType.LUXURY_SEDAN)));
            assertEquals(29, sys.indexSize(IndexName.DRIVERS_BY_PLATE));
            assertTrue(sys.addDriver(new Driver(31, "New Driver", "0551234567", "ORU4649", VehicleType.SUV)),
                    "driver 14's plate should be free again");
        }

        void removeMissingDriverReturnsFalse() {
            assertFalse(sys.removeDriver(31));
        }

        // ------------------------------------------------------------- running


        /** Runs every test and returns {tests passed, tests run}. */
        static int[] runTests() {
            TestRunner<RideSharingSystemTest> run = new TestRunner<RideSharingSystemTest>("RideSharingSystemTest", () -> { RideSharingSystemTest t = new RideSharingSystemTest(); t.setUp(); return t; });
            run.test("loadingReturnsNumberOfRecords", t -> t.loadingReturnsNumberOfRecords());
            run.test("loadingMissingFileReturnsMinusOne", t -> t.loadingMissingFileReturnsMinusOne());
            run.test("ridesFromCsvGetIdsInFileOrder", t -> t.ridesFromCsvGetIdsInFileOrder());
            run.test("indexSizesAfterLoading", t -> t.indexSizesAfterLoading());
            run.test("indexHeightsAfterLoading", t -> t.indexHeightsAfterLoading());
            run.test("nbKeyCompOnRiderIdIndex", t -> t.nbKeyCompOnRiderIdIndex());
            run.test("getAllRidersSortedById", t -> t.getAllRidersSortedById());
            run.test("searchRiderById", t -> t.searchRiderById());
            run.test("searchRidersByNameReturnsAllDuplicatesSortedById", t -> t.searchRidersByNameReturnsAllDuplicatesSortedById());
            run.test("searchRidersByHomeCity", t -> t.searchRidersByHomeCity());
            run.test("addRiderWithDuplicateIdFails", t -> t.addRiderWithDuplicateIdFails());
            run.test("addRiderUpdatesAllRiderIndexes", t -> t.addRiderUpdatesAllRiderIndexes());
            run.test("getAllDriversSortedById", t -> t.getAllDriversSortedById());
            run.test("searchDriversByVehicleType", t -> t.searchDriversByVehicleType());
            run.test("addDriverWithDuplicateIdFails", t -> t.addDriverWithDuplicateIdFails());
            run.test("addDriverWithDuplicatePlateFailsAndLeavesNoTrace", t -> t.addDriverWithDuplicatePlateFailsAndLeavesNoTrace());
            run.test("addDriverUpdatesIndexes", t -> t.addDriverUpdatesIndexes());
            run.test("getAllRidesAlphabeticallyByPickupLocationThenId", t -> t.getAllRidesAlphabeticallyByPickupLocationThenId());
            run.test("searchRidesByPickupLocation", t -> t.searchRidesByPickupLocation());
            run.test("searchRidesByRiderName", t -> t.searchRidesByRiderName());
            run.test("getSharedRideParticipants", t -> t.getSharedRideParticipants());
            run.test("searchRidesByPickupTimeRange", t -> t.searchRidesByPickupTimeRange());
            run.test("pickupTimeRangeIncludesBounds", t -> t.pickupTimeRangeIncludesBounds());
            run.test("pickupTimeRangeWithFromAfterToIsEmpty", t -> t.pickupTimeRangeWithFromAfterToIsEmpty());
            run.test("personScheduleIsInTimeOrder", t -> t.personScheduleIsInTimeOrder());
            run.test("newRideGetsNextId", t -> t.newRideGetsNextId());
            run.test("failedSchedulingDoesNotUseAnId", t -> t.failedSchedulingDoesNotUseAnId());
            run.test("unknownRiderOrDriverRejected", t -> t.unknownRiderOrDriverRejected());
            run.test("driverConflictRejected", t -> t.driverConflictRejected());
            run.test("riderConflictRejected", t -> t.riderConflictRejected());
            run.test("backToBackRideAllowed", t -> t.backToBackRideAllowed());
            run.test("slotOverlappingSeveralRidesIsAConflict", t -> t.slotOverlappingSeveralRidesIsAConflict());
            run.test("scheduledRideIsAddedToIndexesAndSchedules", t -> t.scheduledRideIsAddedToIndexesAndSchedules());
            run.test("sharedRideWithDuplicateRiderIdsRejected", t -> t.sharedRideWithDuplicateRiderIdsRejected());
            run.test("sharedRideWithOneRiderRejected", t -> t.sharedRideWithOneRiderRejected());
            run.test("failedSharedRideChangesNothing", t -> t.failedSharedRideChangesNothing());
            run.test("findAvailableDrivers", t -> t.findAvailableDrivers());
            run.test("cancelRideRemovesItFromEveryIndexAndSchedule", t -> t.cancelRideRemovesItFromEveryIndexAndSchedule());
            run.test("cancelSharedRideFreesEveryParticipant", t -> t.cancelSharedRideFreesEveryParticipant());
            run.test("cancelMissingRideReturnsFalse", t -> t.cancelMissingRideReturnsFalse());
            run.test("cancelledRideIdIsNotReused", t -> t.cancelledRideIdIsNotReused());
            run.test("slotIsFreeAgainAfterCancelling", t -> t.slotIsFreeAgainAfterCancelling());
            run.test("removeRiderDeletesTheirPrivateRides", t -> t.removeRiderDeletesTheirPrivateRides());
            run.test("removeRiderKeepsSharedRideWithOtherRiders", t -> t.removeRiderKeepsSharedRideWithOtherRiders());
            run.test("removingLastRiderDeletesSharedRide", t -> t.removingLastRiderDeletesSharedRide());
            run.test("removeRiderUpdatesAllRiderIndexes", t -> t.removeRiderUpdatesAllRiderIndexes());
            run.test("removeMissingRiderReturnsFalse", t -> t.removeMissingRiderReturnsFalse());
            run.test("removeDriverDeletesAllTheirRides", t -> t.removeDriverDeletesAllTheirRides());
            run.test("removeDriverUpdatesAllDriverIndexes", t -> t.removeDriverUpdatesAllDriverIndexes());
            run.test("removeMissingDriverReturnsFalse", t -> t.removeMissingDriverReturnsFalse());
            return new int[] { run.finish(), run.testsRun() };
        }
    }

    // ======================================================================
    // HELPERS: checks with the same names as JUnit 5
    // ======================================================================

    /**
     * The checks used by the tests, with the same names and messages as JUnit 5's
     * Assertions, so the tests read the same. A failed check throws an
     * AssertionError, which TestRunner reports as a failed test.
     *
     * You do not need to read or change this class.
     */
    static class Assertions {

        /** Code passed to assertThrows. */
        public interface Executable {
            void execute() throws Throwable;
        }

        private static String prefix(String message) {
            return message == null ? "" : message + " ==> ";
        }

        private static void failNotEqual(Object expected, Object actual, String message) {
            throw new AssertionError(prefix(message) + "expected: <" + expected + "> but was: <" + actual + ">");
        }

        public static void assertEquals(long expected, long actual) { assertEquals(expected, actual, null); }
        public static void assertEquals(long expected, long actual, String message) {
            if (expected != actual) failNotEqual(expected, actual, message);
        }

        public static void assertEquals(double expected, double actual) { assertEquals(expected, actual, null); }
        public static void assertEquals(double expected, double actual, String message) {
            if (Double.compare(expected, actual) != 0) failNotEqual(expected, actual, message);
        }

        public static void assertEquals(char expected, char actual) { assertEquals(expected, actual, null); }
        public static void assertEquals(char expected, char actual, String message) {
            if (expected != actual) failNotEqual(expected, actual, message);
        }

        public static void assertEquals(Object expected, Object actual) { assertEquals(expected, actual, null); }
        public static void assertEquals(Object expected, Object actual, String message) {
            if (expected == null ? actual != null : !expected.equals(actual)) failNotEqual(expected, actual, message);
        }

        public static void assertTrue(boolean condition) { assertTrue(condition, null); }
        public static void assertTrue(boolean condition, String message) {
            if (!condition) failNotEqual(true, false, message);
        }

        public static void assertFalse(boolean condition) { assertFalse(condition, null); }
        public static void assertFalse(boolean condition, String message) {
            if (condition) failNotEqual(false, true, message);
        }

        public static void assertNull(Object actual) { assertNull(actual, null); }
        public static void assertNull(Object actual, String message) {
            if (actual != null) failNotEqual(null, actual, message);
        }

        public static void assertNotNull(Object actual) { assertNotNull(actual, null); }
        public static void assertNotNull(Object actual, String message) {
            if (actual == null) throw new AssertionError(prefix(message) + "expected: not <null>");
        }

        public static <T extends Throwable> T assertThrows(Class<T> expectedType, Executable code) {
            return assertThrows(expectedType, code, null);
        }

        public static <T extends Throwable> T assertThrows(Class<T> expectedType, Executable code, String message) {
            try {
                code.execute();
            } catch (Throwable thrown) {
                if (expectedType.isInstance(thrown))
                    return expectedType.cast(thrown);
                throw new AssertionError(prefix(message) + "expected " + expectedType.getSimpleName()
                        + " to be thrown, but " + thrown.getClass().getSimpleName() + " was thrown", thrown);
            }
            throw new AssertionError(prefix(message) + "expected " + expectedType.getSimpleName()
                    + " to be thrown, but nothing was thrown");
        }
    }

    // ======================================================================
    // HELPERS: runs the tests and prints the results
    // ======================================================================

    /**
     * Runs a list of tests and prints PASS or FAIL for each one. Every test gets
     * a new test object (and its setUp), so the tests do not affect each other.
     * A test that runs for more than 10 seconds is stopped and counted as failed,
     * which usually means an infinite loop.
     *
     * You do not need to read or change this class.
     */
    static class TestRunner<T> {

        /** Creates a fresh test object, already set up. */
        public interface Factory<T> {
            T create() throws Throwable;
        }

        /** One test: calls a test method on the test object. */
        public interface Test<T> {
            void run(T tests) throws Throwable;
        }

        private static final long TIME_LIMIT_MS = 10000;

        private final String className;
        private final Factory<T> factory;
        private int run = 0;
        private int passed = 0;

        public TestRunner(String className, Factory<T> factory) {
            this.className = className;
            this.factory = factory;
            System.out.println(className);
        }

        public void test(String name, final Test<T> test) {
            run++;
            final Throwable[] failure = new Throwable[1];
            Thread worker = new Thread(new Runnable() {
                public void run() {
                    try {
                        test.run(factory.create());
                    } catch (Throwable t) {
                        failure[0] = t;
                    }
                }
            });
            worker.setDaemon(true);
            worker.start();
            try {
                worker.join(TIME_LIMIT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (worker.isAlive()) {
                System.out.println("  FAIL " + name);
                System.out.println("       did not finish in " + (TIME_LIMIT_MS / 1000) + " seconds (infinite loop?)");
            } else if (failure[0] == null) {
                passed++;
                System.out.println("  PASS " + name);
            } else {
                System.out.println("  FAIL " + name);
                System.out.println("       " + describe(failure[0]));
            }
        }

        /** Prints the total and returns the number of tests passed. */
        public int finish() {
            System.out.println(className + ": " + passed + " of " + run + " passed");
            System.out.println();
            return passed;
        }

        public int testsRun() {
            return run;
        }

        // The failure's message plus the line of the test file where it happened.
        private String describe(Throwable t) {
            String what = t instanceof AssertionError ? String.valueOf(t.getMessage())
                    : t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
            for (StackTraceElement e : t.getStackTrace()) {
                String c = e.getClassName();
                if ((c.endsWith("$" + className) || c.contains("$" + className + "$")) && e.getLineNumber() > 0)
                    return what + "  (" + e.getFileName() + ":" + e.getLineNumber() + ")";
            }
            return what;
        }
    }
}
