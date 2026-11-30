import java.util.Scanner;

public class Main {
        public static void main(String[] args) {

            Scanner input = new Scanner(System.in);

            RideSharingSystem system = new RideSharingSystem();
// Load riders first, then drivers, then rides.
int ridersLoaded = system.loadRidersFromCSV("data/riders_100.csv");

int driversLoaded =system.loadDriversFromCSV("data/drivers_30.csv");

int ridesLoaded =system.loadRidesFromCSV("data/rides_40.csv");

System.out.println(ridersLoaded == -1 ? "Could not open the riders file.": "Riders loaded: " + ridersLoaded);

System.out.println(driversLoaded == -1 ? "Could not open the drivers file.": "Drivers loaded: " + driversLoaded);

System.out.println(ridesLoaded == -1 ? "Could not open the rides file.": "Rides loaded: " + ridesLoaded);
            
int choice;

            do {

                System.out.println("\n===== Ride Sharing System =====");

                System.out.println("1. List all riders");
                System.out.println("2. Search for riders by home city");
                System.out.println("3. Search for riders by name");
                System.out.println("4. Add a rider");

                System.out.println("5. Show a rider's or driver's schedule");
                System.out.println("6. Search for drivers by vehicle type");
                System.out.println("7. Add a driver");

                System.out.println("8. Search for rides by pickup time range");
                System.out.println("9. Find available drivers");
                System.out.println("10. Add a ride");
                System.out.println("11. Cancel a ride");
                System.out.println("12. Add a ride");

                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");

                choice = input.nextInt();
                input.nextLine();

                switch (choice) {

                    // Rider
                    case 1: {

                        LinkedList<IRider> riders =
                                system.getAllRiders();

                        if (riders.empty()) {

                            System.out.println(
                                    "No riders found.");

                        } else {

                            riders.findFirst();

                            while (true) {

                                System.out.println(
                                        riders.retrieve());

                                if (riders.last()) {
                                    break;
                                }

                                riders.findNext();
                            }
                        }

                        break;
                    }
                    case 2: {

                        System.out.print("Enter rider ID: ");

                        int riderId =
                                Integer.parseInt(
                                        input.nextLine().trim());

                        IRider rider =
                                system.searchRiderById(riderId);

                        int comparisons =
                                system.nbKeyCompRiderById(riderId);

                        if (rider == null) {

                            System.out.println(
                                    "Rider not found.");

                        } else {

                            System.out.println(rider);
                        }

                        System.out.println(
                                "Key comparisons: "
                                        + comparisons);

                        break;
                    }
                    case 3: {

                        System.out.print("Enter home city: ");

                        String homeCity =
                                input.nextLine().trim();

                        LinkedList<IRider> riders =
                                system.searchRidersByHomeCity(
                                        homeCity);

                        if (riders.empty()) {

                            System.out.println(
                                    "No riders found.");

                        } else {

                            riders.findFirst();

                            while (true) {

                                System.out.println(
                                        riders.retrieve());

                                if (riders.last()) {
                                    break;
                                }

                                riders.findNext();
                            }
                        }

                        break;
                    }

                    case 4: {
                        try {
                            System.out.print("Enter rider ID: ");
                            int riderId = Integer.parseInt(input.nextLine().trim());

                            System.out.print("Enter full name: ");
                            String riderName = input.nextLine().trim();

                            System.out.print("Enter phone number (10 digits): ");
                            String phoneNumber = input.nextLine().trim();

                            System.out.print("Enter email: ");
                            String email = input.nextLine().trim();

                            System.out.print("Enter home city: ");
                            String homeCity = input.nextLine().trim();

                            Rider newRider = new Rider(
                                    riderId,
                                    riderName,
                                    phoneNumber,
                                    email,
                                    homeCity
                            );

                            boolean added = system.addRider(newRider);

                            if (added) {
                                System.out.println("Rider added successfully.");
                            } else {
                                System.out.println(
                                        "Failed to add rider: duplicate ID, duplicate email, or invalid data.");
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("Invalid rider ID. Enter a whole number.");

                        } catch (IllegalArgumentException e) {
                            System.out.println("Failed to add rider: " + e.getMessage());
                        }

                        break;
                    }
                  // Driver
 case 5: {
    try {
        System.out.print("Enter person type (Rider/Driver): ");
        String personType = input.nextLine().trim();

        if (!personType.equalsIgnoreCase("Rider")
                && !personType.equalsIgnoreCase("Driver")) {
            System.out.println(
                    "Invalid person type. Enter Rider or Driver.");
            break;
        }

        System.out.print("Enter person ID: ");
        int personId = Integer.parseInt(input.nextLine().trim());

        IPerson person;

        if (personType.equalsIgnoreCase("Rider")) {
            person = system.searchRiderById(personId);
        } else {
            person = system.searchDriverById(personId);
        }

        if (person == null) {
            System.out.println("Person not found.");
        } else {
            printSchedule(person.getSchedule().inOrder());
        }
    } catch (NumberFormatException e) {
        System.out.println("Invalid person ID. Enter a whole number.");
    }

    break;
}

                    case 6: {

                        IndexName[] indexes =
                                IndexName.values();

                        for (int i = 0; i < indexes.length; i++) {

                            IndexName index =
                                    indexes[i];

                            int size =
                                    system.indexSize(index);

                            int height =
                                    system.indexHeight(index);

                            int minimumHeight;

                            if (size == 0) {
                                minimumHeight = 0;
                            } else {
                                minimumHeight =
                                        (int) Math.ceil(
                                                Math.log(size + 1)
                                                        / Math.log(2)
                                        );
                            }

                            System.out.println(
                                    index
                                            + " | Size: "
                                            + size
                                            + " | Height: "
                                            + height
                                            + " | Minimum Height: "
                                            + minimumHeight
                            );
                        }

                        break;
                    }
                    case 7: {

                        try {

                            System.out.print("Enter rider ID: ");
                            int riderId =
                                    Integer.parseInt(
                                            input.nextLine().trim());

                            System.out.print("Enter full name: ");
                            String name =
                                    input.nextLine().trim();

                            System.out.print("Enter email: ");
                            String email =
                                    input.nextLine().trim();

                            System.out.print("Enter phone number: ");
                            String phoneNumber =
                                    input.nextLine().trim();

                            System.out.print("Enter home city: ");
                            String homeCity =
                                    input.nextLine().trim();

                            Rider rider =
                                    new Rider(
                                            riderId,
                                            name,
                                            email,
                                            phoneNumber,
                                            homeCity
                                    );

                            if (system.addRider(rider)) {

                                System.out.println(
                                        "Rider added successfully.");

                            } else {

                                System.out.println(
                                        "Failed to add rider.");
                            }

                        } catch (IllegalArgumentException e) {

                            System.out.println(
                                    "Invalid input: "
                                            + e.getMessage());
                        }

                        break;
                    }         // Ride
                   case 8: {
    try {
        System.out.print("Enter start date/time (MM/DD/YYYY HH:MM): ");
        IDateTime from = parseDateTime(input.nextLine());

        System.out.print("Enter end date/time (MM/DD/YYYY HH:MM): ");
        IDateTime to = parseDateTime(input.nextLine());

        LinkedList<IRide> rangeRides =
                system.searchRidesByPickupTimeRange(from, to);

        if (rangeRides.empty()) {
            System.out.println("No rides found.");
        } else {
            rangeRides.findFirst();

            while (true) {
                System.out.println(rangeRides.retrieve());

                if (rangeRides.last()) {
                    break;
                }

                rangeRides.findNext();
            }
        }
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid input: " + e.getMessage());
    }

    break;
}

                    case 9: {
    try {
        System.out.print("Enter vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ");

        VehicleType vehicleType = VehicleType.valueOf(input.nextLine().trim().toUpperCase());

        System.out.print("Enter start date/time (MM/DD/YYYY HH:MM): ");
        IDateTime start = parseDateTime(input.nextLine());

        System.out.print("Enter end date/time (MM/DD/YYYY HH:MM): ");
        IDateTime end = parseDateTime(input.nextLine());

        ITimeSlot timeSlot = new TimeSlot(start, end);

        LinkedList<IDriver> availableDrivers =
                system.findAvailableDrivers(timeSlot, vehicleType);

        printDrivers(availableDrivers);
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid input: " + e.getMessage());
    }

    break;
}
                    case 10:  {
    System.out.println("Choose ride type:");
    System.out.println("1. Private Ride");
    System.out.println("2. Shared Ride");
    System.out.print("Enter ride type: ");

    int rideType = input.nextInt();
    input.nextLine();

    if (rideType == 1 || rideType == 2) {

        System.out.print("Enter pickup location: ");
        String pickup = input.nextLine();

        System.out.print("Enter dropoff location: ");
        String dropoff = input.nextLine();

       System.out.print("Enter pickup date/time (MM/DD/YYYY HH:MM): ");
String pickupDate = input.nextLine();

System.out.print("Enter dropoff date/time (MM/DD/YYYY HH:MM): ");
String dropoffDate = input.nextLine();

IDateTime pickupTime;
IDateTime dropoffTime;

try {
    pickupTime = parseDateTime(pickupDate);
    dropoffTime = parseDateTime(dropoffDate);
} catch (IllegalArgumentException e) {
    System.out.println("Invalid date: " + e.getMessage());
    break;
}
ITimeSlot timeSlot;

try {
    timeSlot = new TimeSlot(pickupTime, dropoffTime);
} catch (IllegalArgumentException e) {
    System.out.println("Invalid time slot.");
    break;
}
        System.out.print("Enter driver ID: ");
        int driverId = input.nextInt();

        int newRideId = -1;

        if (rideType == 1) {

            System.out.print("Enter rider ID: ");
            int riderId = input.nextInt();

           newRideId = system.schedulePrivateRide(
    pickup, dropoff, timeSlot,
    riderId, driverId);

        } else {

            System.out.print("Enter number of riders: ");
            int count = input.nextInt();

            if (count > 0) {
                int[] riderIds = new int[count];

                for (int i = 0; i < count; i++) {
                    System.out.print("Enter rider ID " + (i + 1) + ": ");
                    riderIds[i] = input.nextInt();
                }

                newRideId = system.scheduleSharedRide(
    pickup, dropoff, timeSlot,
    riderIds, driverId);
            }
        }

        if (newRideId != -1) {
    System.out.println("Ride scheduled successfully. Ride ID: " + newRideId);
} else {
    System.out.println("Failed to schedule ride.");
}

    } else {
        System.out.println("Invalid ride type.");
    }
    break;
                    }
                    case 11: {
    try {
        System.out.print("Enter ride ID: ");
        int rideId = Integer.parseInt(input.nextLine().trim());

        if (system.cancelRide(rideId)) {
            System.out.println("Ride cancelled successfully.");
        } else {
            System.out.println("Failed to cancel ride.");
        }

    } catch (NumberFormatException e) {
        System.out.println("Invalid ride ID.");
    }

    break;
}

                  case 12:  
    System.out.println("Choose ride type:");
    System.out.println("1. Private Ride");
    System.out.println("2. Shared Ride");
    System.out.print("Enter ride type: ");

    int rideType = input.nextInt();
    input.nextLine();

    if (rideType == 1 || rideType == 2) {

        System.out.print("Enter pickup location: ");
        String pickup = input.nextLine();

        System.out.print("Enter dropoff location: ");
        String dropoff = input.nextLine();

       System.out.print("Enter pickup date/time (MM/DD/YYYY HH:MM): ");
String pickupDate = input.nextLine();

System.out.print("Enter dropoff date/time (MM/DD/YYYY HH:MM): ");
String dropoffDate = input.nextLine();

IDateTime pickupTime;
IDateTime dropoffTime;

try {
    pickupTime = parseDateTime(pickupDate);
    dropoffTime = parseDateTime(dropoffDate);
} catch (IllegalArgumentException e) {
    System.out.println("Invalid date: " + e.getMessage());
    break;
}
ITimeSlot timeSlot;

try {
    timeSlot = new TimeSlot(pickupTime, dropoffTime);
} catch (IllegalArgumentException e) {
    System.out.println("Invalid time slot.");
    break;
}
        System.out.print("Enter driver ID: ");
        int driverId = input.nextInt();

        boolean success = false;

        if (rideType == 1) {

            System.out.print("Enter rider ID: ");
            int riderId = input.nextInt();

           success = system.schedulePrivateRide(
        pickup, dropoff, timeSlot,
        riderId, driverId) != -1;

        } else {

            System.out.print("Enter number of riders: ");
            int count = input.nextInt();

            if (count > 0) {
                int[] riderIds = new int[count];

                for (int i = 0; i < count; i++) {
                    System.out.print("Enter rider ID " + (i + 1) + ": ");
                    riderIds[i] = input.nextInt();
                }

                success = system.scheduleSharedRide(
        pickup, dropoff, timeSlot,
        riderIds, driverId) != -1;
            }
        }

        if (success) {
            System.out.println("Ride scheduled successfully.");
        } else {
            System.out.println("Failed to schedule ride.");
        }

    } else {
        System.out.println("Invalid ride type.");
    }
    break;

                    case 0:
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } while (choice != 0);

            input.close();
        }
        private static void printDrivers(LinkedList<IDriver> driverResults) {
    if (driverResults.empty()) {
        System.out.println("No drivers found.");
        return;
    }

    driverResults.findFirst();

    while (true) {
        System.out.println(driverResults.retrieve().toString());

        if (driverResults.last()) {
            break;
        }

        driverResults.findNext();
    }
}
    
    private static void printSchedule(LinkedList<IRide> schedule) {
    if (schedule.empty()) {
        System.out.println("No rides found.");
        return;
    }

    schedule.findFirst();

    while (true) {
        System.out.println(schedule.retrieve());

        if (schedule.last()) {
            break;
        }

        schedule.findNext();
    }
}

private static IDateTime parseDateTime(String value) {
    String[] parts = value.trim().split("\\s+");

    if (parts.length != 2) {
        throw new IllegalArgumentException(
                "Use MM/DD/YYYY HH:MM."
        );
    }

    String[] date = parts[0].split("/", -1);
    String[] time = parts[1].split(":", -1);

    if (date.length != 3 || time.length != 2) {
        throw new IllegalArgumentException(
                "Use MM/DD/YYYY HH:MM."
        );
    }

    int month = Integer.parseInt(date[0]);
    int day = Integer.parseInt(date[1]);
    int year = Integer.parseInt(date[2]);
    int hour = Integer.parseInt(time[0]);
    int minute = Integer.parseInt(time[1]);

    return new DateTime(year, month, day, hour, minute);
}
}
