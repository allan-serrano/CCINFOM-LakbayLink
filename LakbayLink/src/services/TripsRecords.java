package services;

import database.DBConnection;
import models.*;
import dao.*;


import java.util.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.math.*;
import java.time.format.DateTimeParseException;



public class TripsRecords {
    private static Scanner input = new Scanner(System.in);
    
    private static final  DateTimeFormatter dt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter ymd = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private static TripStatusRefDAO tsrDAO = new TripStatusRefDAO();
    private static LocationRefDAO lrDAO = new LocationRefDAO();
    private static TripsDAO tDAO = new TripsDAO();
    private static OperatorsDAO oDAO = new OperatorsDAO();
    private static BusesDAO bsDAO = new BusesDAO();
    private static BookingsDAO boDAO = new BookingsDAO(); 
    
    
    public TripsRecords(){
    
        
    }
    
    public static void TripsMenu() throws SQLException{
        
        tDAO.setConnection();
        lrDAO.setConnection();
        tsrDAO.setConnection();
        oDAO.setConnection();
        boDAO.setConnection();
        bsDAO.setConnection();
       
        
        boolean act = true;
        while(act){
            System.out.println("=====Trips Records=====");
            System.out.println("""
               
                                [1] Create new""");
            System.out.println("[2] Read/Search");
            System.out.println("[3] Update");
            System.out.println("[4] Delete");
            System.out.println("[5] Report");
            System.out.println("[0] Close");
        
            int dec = Integer.parseInt(input.nextLine());        
            switch(dec){
            
            case 1 -> createTrip();
            case 2 -> searchTrip(input);
            case 3 -> updateTrip(input);
            case 4 -> deleteTrip();
            case 5 -> tripOccupancyReport();
            case 0 -> act = false;
            default -> System.out.println("Invalid input, try again D:");
        }
        }
    }
    
        public static void createTrip() throws SQLException{
        String val1, val2;    
        boolean Checker = true;
        ArrayList<Object> params = new ArrayList<>();
        
        System.out.println("Insert the bus' plate no.");
        params.add(input.nextLine());

        locationList();
        
        while(Checker){
            System.out.print("\n\nInsert the Origin Terminal Code: ");
                val1 = input.nextLine();
        
            System.out.print("\n\nInsert the Destination Terminal Code: ");
                val2 = input.nextLine();

            if(isSameTerminal(val1, val2)){
                System.out.println("The locations are the same, please input two UNIQUE Locations");
            } 
            
            else{
                Checker = false;
                params.add(val1);
                params.add(val2);
            }
        }
        
        Checker = true;
        while (Checker) {
            System.out.println("\n\nInsert the depart time (Ex: 2026-04-30 18:29)");

            System.out.print("Insert the depart time: ");
            val1 = input.nextLine().trim();

            System.out.print("Insert the arrival time: ");
            val2 = input.nextLine().trim();

            try {
                    LocalDateTime dep = LocalDateTime.parse(val1, dt);
                    LocalDateTime arr = LocalDateTime.parse(val2, dt);

                    if (dep.isAfter(LocalDateTime.now()) && isValidDate(dep, arr)) {
                        params.add(dep);
                        params.add(arr);
                        Checker = false;
                    } else {
                        System.out.println("Invalid date inputs, try again.");
                    }       
                } catch (DateTimeParseException e) {
                System.out.println("Invalid date format, please use yyyy-MM-dd HH:mm.");
            }
        }
        BigDecimal cost = null;
        while (cost == null) {
            System.out.print("Insert the fare cost: ");
            try {
                BigDecimal parsed = new BigDecimal(input.nextLine().trim());
                if (parsed.compareTo(BigDecimal.ZERO) > 0) {
                    cost = parsed.setScale(2, RoundingMode.HALF_UP);
                } else {
                    System.out.println("Fare must be greater than 0, try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid fare amount, please enter a valid number.");
            }
        }
        params.add(cost);
        
 
        if(TripsDAO.createTrip( (String) params.get(0), (String) params.get(1),(String) params.get(2),(LocalDateTime) params.get(3), (LocalDateTime) params.get(4), (BigDecimal) params.get(5), "TS01")){
                System.out.println("Trip has been created");
        }
                    
        
        }
        public static void searchTrip(Scanner input) throws SQLException{
            boolean here = true;
            while(here){
            System.out.println("""
                                ======SEARCH=======
                               [1] Search using code
                               [2] Search matching trips
                               [0] Exit
                               """);
                switch(input.nextLine().trim()){
            
                    case "1" -> searchSingle(input);
                    case "2" -> searchMultiple(input);
                    case "0" -> here = false;
                    default -> System.out.println("Invalid input, try again D:");
                }
            }   
        }
    public static void updateTrip(Scanner input) throws SQLException {
        System.out.print("\nInsert the Trip reference code to update (EX. TRP-00001) [0 to cancel]: ");
        String tr = input.nextLine().trim().toUpperCase();
        if ("0".equals(tr)) return;

        Trips original = TripsDAO.getTripByNo(tr);
        if (original == null) {
            System.out.println("Trip code does NOT exist.");
            return;
        }

        displaySingleTrip(original);
        TripStatusRef currentStat = tsrDAO.getStatusByNo(original.getStatusno());
        String statName = currentStat != null ? currentStat.getStatusname() : original.getStatusno();

        boolean here = true;
        while (here) {
            original = TripsDAO.getTripByNo(tr); // refresh to catch newer saves
            currentStat = tsrDAO.getStatusByNo(original.getStatusno());
            statName = currentStat != null ? currentStat.getStatusname() : original.getStatusno();

            System.out.println("""
                                =======UPDATE=======
                               [1] Re-Assign Trip Bus
                               [2] Edit Trip Details (Terminals / Times / Fare)
                               [3] Update Trip Status
                               [0] Exit
                               """);
            switch (input.nextLine().trim()) {
                case "1":
                    reassignTripBus(original, statName);
                    break;
                case "2":
                    editTripFields(original, statName);
                    break;
                case "3":
                    changeTripStatus(original, statName);
                    break;
                case "0":
                    here = false;
                    break;
                default:
                    System.out.println("\nInvalid input. Try again");
                    break;
            }
        }
    }
        
    public static void deleteTrip() throws SQLException {
        System.out.print("\nInsert the Trip reference code to delete (EX. TRP-00001) [0 to cancel]: ");
        String tr = input.nextLine().trim().toUpperCase();
        if ("0".equals(tr)) return;

        Trips trip = TripsDAO.getTripByNo(tr);
        if (trip == null) {
            System.out.println("Trip code does NOT exist.");
            return;
        }

        displaySingleTrip(trip);
        TripStatusRef statRef = tsrDAO.getStatusByNo(trip.getStatusno());
        if (statRef == null || !"Scheduled".equalsIgnoreCase(statRef.getStatusname())) {
            System.out.println("Only erroneously 'Scheduled' trips can be deleted.");
            return;
        }

        ArrayList<Bookings> existingBookings = BookingsDAO.search(null, null, tr, null, null, null);
        if (!existingBookings.isEmpty()) {
            System.out.println("Trip has existing bookings (" + existingBookings.size() + ") and cannot be deleted.");
            return;
        }

        System.out.print("Confirm permanent deletion of " + tr + "? (Y/N): ");
        if ("Y".equalsIgnoreCase(input.nextLine().trim())) {
            if (TripsDAO.deleteTrip(tr)) {
                System.out.println("Trip deleted successfully.");
            } else {
                System.out.println("Failed to delete trip.");
            }
        } else {
            System.out.println("Deletion canceled.");
        }
    }        
        
    public static void reassignTripBus(Trips original, String statName) throws SQLException {
        if (!"Scheduled".equalsIgnoreCase(statName) || !LocalDateTime.now().isBefore(original.getDeparts())) {
            System.out.println("Vehicle reassignment is only permitted before departure while Scheduled.");
            return;
        }

        ArrayList<Buses> currList = BusesDAO.getmatches(original.getPlateno(), 1);
        if (currList.isEmpty()) {
            System.out.println("Assigned bus record not found.");
            return;
        }
        Buses currentBus = currList.get(0);

        ArrayList<Integer> takenSeats = BookingsDAO.getTakenSeats(original.getTripno());
        int highestSeat = takenSeats.isEmpty() ? 0 : Collections.max(takenSeats);

        ArrayList<Buses> allBuses = BusesDAO.getmatches("", 0);
        ArrayList<Buses> validReplacements = new ArrayList<>();
        for (Buses b : allBuses) {
            if (!b.getPlateno().equalsIgnoreCase(currentBus.getPlateno())
                    && "Active".equalsIgnoreCase(b.getBusstat())
                    && b.getOpno().equals(currentBus.getOpno())
                    && b.getbustype().equalsIgnoreCase(currentBus.getbustype())
                    && b.getCapacity() >= highestSeat) {
                validReplacements.add(b);
            }
        }

        if (validReplacements.isEmpty()) {
            System.out.println("No eligible replacement buses found matching operator, layout, and seat capacity (>= " + highestSeat + ").");
            return;
        }

        Buses.displaySimplifiedHeader();
        for (Buses b : validReplacements) {
            b.displaySimpleInfo();
        }

        System.out.print("\nEnter replacement Plate No [0 to cancel]: ");
        String newPlate = input.nextLine().trim().toUpperCase();
        if ("0".equals(newPlate)) return;

        Buses chosen = null;
        for (Buses b : validReplacements) {
            if (b.getPlateno().equalsIgnoreCase(newPlate)) {
                chosen = b;
                break;
            }
        }
        if (chosen == null) {
            System.out.println("Invalid replacement plate selection.");
            return;
        }

        if ("Sleeper".equalsIgnoreCase(chosen.getbustype()) && !hasValidSleeperCheck(chosen.getPlateno(), original.getDeparts())) {
            System.out.println("Replacement sleeper bus failed or lacks a valid check on/before departure.");
            return;
        }

        if (TripsDAO.hasOverlappingTrips(chosen.getPlateno(), original.getDeparts(), original.getArrives(), original.getTripno())) {
            System.out.println("Replacement bus has an overlapping non-canceled trip.");
            return;
        }

        Trips updated = new Trips(original.getTripno(), chosen.getPlateno(), original.getOrgcode(),
                original.getDstcode(), original.getDeparts(), original.getArrives(),
                original.getFare(), original.getStatusno());

        if (tDAO.updateTrip(updated, original)) {
            System.out.println("Bus reassigned to " + chosen.getPlateno() + " successfully.");
        } else {
            System.out.println("Trip was modified by another user.");
        }
    }

    private static void editTripFields(Trips original, String statName) throws SQLException {
        if (!"Scheduled".equalsIgnoreCase(statName) || !LocalDateTime.now().isBefore(original.getDeparts())) {
            System.out.println("Scheduled times and details are protected after departure.");
            return;
        }

        String newOrg = original.getOrgcode();
        String newDst = original.getDstcode();
        LocalDateTime newDep = original.getDeparts();
        LocalDateTime newArr = original.getArrives();
        BigDecimal newFare = original.getFare();

        locationList();
        System.out.print("New Origin Code (blank to keep " + newOrg + "): ");
        String orgIn = input.nextLine().trim().toUpperCase();
        if (!orgIn.isEmpty()) {
            if (lrDAO.getLocationByCode(orgIn) == null) {
                System.out.println("Invalid origin terminal.");
                return;
            }
            newOrg = orgIn;
        }

        System.out.print("New Destination Code (blank to keep " + newDst + "): ");
        String dstIn = input.nextLine().trim().toUpperCase();
        if (!dstIn.isEmpty()) {
            if (lrDAO.getLocationByCode(dstIn) == null) {
                System.out.println("Invalid destination terminal.");
                return;
            }
            newDst = dstIn;
        }

        if (isSameTerminal(newOrg, newDst)) {
            System.out.println("Origin and destination must differ.");
            return;
        }

        try {
            System.out.print("New Departure yyyy-MM-dd HH:mm (blank to keep " + newDep.format(dt) + "): ");
            String depIn = input.nextLine().trim();
            if (!depIn.isEmpty()) newDep = LocalDateTime.parse(depIn, dt);

            System.out.print("New Arrival yyyy-MM-dd HH:mm (blank to keep " + newArr.format(dt) + "): ");
            String arrIn = input.nextLine().trim();
            if (!arrIn.isEmpty()) newArr = LocalDateTime.parse(arrIn, dt);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid datetime format.");
            return;
        }

        if (!isValidDate(newDep, newArr)) {
            System.out.println("Arrival must follow departure.");
            return;
        }

        System.out.print("New Standard Fare (blank to keep " + newFare + "): ");
        String fareIn = input.nextLine().trim();
        if (!fareIn.isEmpty()) {
            try {
                BigDecimal parsed = new BigDecimal(fareIn);
                if (parsed.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Fare must be positive.");
                    return;
                }
                newFare = parsed.setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                System.out.println("Invalid fare.");
                return;
            }
        }

        if (TripsDAO.hasOverlappingTrips(original.getPlateno(), newDep, newArr, original.getTripno())) {
            System.out.println("Schedule overlaps with another non-canceled trip for this bus.");
            return;
        }

        Trips updated = new Trips(original.getTripno(), original.getPlateno(), newOrg, newDst,
                newDep, newArr, newFare, original.getStatusno());

        if (tDAO.updateTrip(updated, original)) {
            System.out.println("Trip updated successfully.");
        } else {
            System.out.println("Update failed: Concurrent modification detected.");
        }
    }
        
        
        
        
        //Printing out the terminal list
        public static void locationList() throws SQLException{
            
            ArrayList<LocationRef> list = LocationRefDAO.getAllLocations();    
            System.out.println("""
                               \n====Terminal list====
                               Terminal Code || Terminal Name || City
                               
                               """);
            
            for(LocationRef loc : list){
                System.out.printf("| %-7s || %-25s || %-20s |\n", loc.getLocationCode(), loc.getLocationName() ,loc.getLocationCity());
            }
        }
        

        
        public static void searchMultiple(Scanner input) throws SQLException {
        String operator = null;
        String origin = null;
        String destination = null;
        LocalDate depL = null;
        LocalDate depH = null;
        String status = null;
        boolean ch = true;
        String hold = null;

        while (ch) {
            System.out.printf("\n"
                    + "| Input search parameters"
                    + "\n| [1] Operator Name      |%-15s"
                    + "\n| [2] Origin Code        |%-15s"
                    + "\n| [3] Destination Code   |%-15s"
                    + "\n| [4] Departs After      |%-15s"
                    + "\n| [5] Departs Before     |%-15s"
                    + "\n| [6] Trip Status Code   |%-15s"
                    + "\n| [7] Begin Search"
                    + "\n| [0] Exit\n\n",
                    operator == null ? "All" : operator,
                    origin == null ? "All" : origin,
                    destination == null ? "All" : destination,
                    depL == null ? "None" : depL.format(dt),
                    depH == null ? "None" : depH.format(dt),
                    status == null ? "All" : status);

            switch (input.nextLine().trim()) {
                case "1":
                    System.out.println("Input operator name [0 to remove filter]");
                    hold = input.nextLine().trim();
                    operator = "0".equals(hold) || hold.isEmpty() ? null : hold;
                    break;
                case "2":
                    locationList();
                    System.out.println("Input origin code [0 to remove filter]");
                    hold = input.nextLine().trim().toUpperCase();
                    origin = "0".equals(hold) || hold.isEmpty() ? null : hold;
                    break;
                case "3":
                    locationList();
                    System.out.println("Input destination code [0 to remove filter]");
                    hold = input.nextLine().trim().toUpperCase();
                    destination = "0".equals(hold) || hold.isEmpty() ? null : hold;
                    break;
                case "4":
                    System.out.println("Input departure start date (yyyy-MM-dd HH:mm) [0 to remove filter]");
                    hold = input.nextLine().trim();
                    depL = "0".equals(hold) || hold.isEmpty() ? null : LocalDate.parse(hold, dt);
                    break;
                case "5":
                    System.out.println("Input departure end date (yyyy-MM-dd HH:mm) [0 to remove filter]");
                    hold = input.nextLine().trim();
                    depH = "0".equals(hold) || hold.isEmpty() ? null : LocalDate.parse(hold, dt);
                    break;
                case "6":
                    for (TripStatusRef s : tsrDAO.getAllTripStatuses()) {
                        System.out.println(s.getStatusno() + " - " + s.getStatusname());
                    }
                    System.out.println("Input trip status code (e.g., TS-01) [0 to remove filter]");
                    hold = input.nextLine().trim().toUpperCase();
                    status = "0".equals(hold) || hold.isEmpty() ? null : hold;
                    break;
                case "7":
                    ArrayList<Trips> matches = TripsDAO.searchTrips(null, operator, origin, destination, depL, depH, status, null, null);
                    if (matches.isEmpty()) {
                        System.out.println("No matching trips found.");
                    } else {
                        displayMultipleTrip(matches);
                        System.out.print("Enter Trip No to inspect saved details [0 to continue]: ");
                        String pick = input.nextLine().trim().toUpperCase();
                        if (!"0".equals(pick) && !pick.isEmpty()) {
                            Trips selected = TripsDAO.getTripByNo(pick);
                            if (selected != null) displaySingleTrip(selected);
                        }
                    }
                    break;
                case "0":
                    ch = false;
                    break;
                default:
                    System.out.println("Invalid input, try again");
                    break;
            }
        }
    }
        
        private static void searchSingle(Scanner input) throws SQLException{
            boolean vali = true;
            String conv = "^TRP-\\d{5}$";
            System.out.println("Insert the Trip reference code (EX. TRP-00000)");
            while(vali){
                String tr = input.nextLine();
                
                if(!convMatch(conv, tr)){
                    System.out.println("Invalid code scheme, try again");
                }
                else{
                    Trips slc = TripsDAO.getTripByNo(tr);
                    if(slc != null){
                        vali = false;
                        displaySingleTrip(slc);
                    }
                    else
                        System.out.println("Trip code does NOT exist, Try again");
                }
            }
        }
        private static void displayMultipleTrip(ArrayList<Trips> trips){
            
            
        System.out.printf("| %-12s | %-12s | %-8s | %-8s | %-16s | %-16s | %10s | %-12s |\n", 
            "Trip No", "Plate No", "Origin", "Dest", "Departs", "Arrives", "Fare", "Trip No");
            for(Trips t : trips){             
                System.out.printf("| %-12s | %-12s | %-8s | %-8s | %tF %<tR | %tF %<tR | %,.2f | %-12s |\n", t.getTripno(), t.getPlateno(),t.getOrgcode(), t.getDstcode(),t.getDeparts() , t.getArrives(), t.getFare(), t.getStatusno());
            }
        }
        
        private static void displaySingleTrip(Trips trip){
            
        System.out.println("\n====DISPLAYING TRIP DETAILS====\n"
                         +"tripno: " + trip.getTripno() + "\n"
                         + "plateno: " + trip.getPlateno() + "\n"
                         + "orgcode: " + trip.getOrgcode() + "\n"
                         + "dstcode: " + trip.getDstcode() + "\n"
                         + "departs: " + trip.getDeparts().format(dt) + "\n"
                         + "arrives: " + trip.getArrives().format(dt) + "\n"
                         + "fare   : " + trip.getFare() + "\n"
                         + "status : " + trip.getStatusno());
        }
        
        
        private static boolean convMatch(String format, String input){
            return input.matches(format);
        }

        private static void changeTripStatus(Trips original, String statName) throws SQLException {
        lrDAO.displayStatusFormat();
        System.out.println("Current Status: " + statName);

        LocalDateTime now = LocalDateTime.now();
        if ("Scheduled".equalsIgnoreCase(statName)) {
            System.out.println("[1] Departed (only after departure time)");
            System.out.println("[2] Canceled (only when no active bookings remain)");
            System.out.println("[0] Cancel");
            String c = input.nextLine().trim();

            if ("1".equals(c)) {
                if (now.isBefore(original.getDeparts())) {
                    System.out.println("Blocked: Cannot set to Departed before departure time.");
                    return;
                }
                String depNo = tsrDAO.getStatusNoByName("Departed");
                if (tDAO.updateTripStatus(original.getTripno(), depNo, original.getStatusno())) {
                    System.out.println("Status updated to Departed.");
                }
            } else if ("2".equals(c)) {
                // Uses BookingsDAO.countActiveByTrip(...)
                if (BookingsDAO.countActiveByTrip(original.getTripno()) > 0) {
                    System.out.println("Cannot cancel trip while Reserved or Paid bookings remain.");
                    return;
                }
                String canNo = tsrDAO.getStatusNoByName("Canceled");
                if (tDAO.updateTripStatus(original.getTripno(), canNo, original.getStatusno())) {
                    System.out.println("Status updated to Canceled.");
                }
            }
        } else if ("Departed".equalsIgnoreCase(statName)) {
            System.out.println("[1] Completed (only after arrival time)");
            System.out.println("[0] Cancel");
            if ("1".equals(input.nextLine().trim())) {
                if (now.isBefore(original.getArrives())) {
                    System.out.println("Cannot set to Completed before arrival time.");
                    return;
                }
                String compNo = tsrDAO.getStatusNoByName("Completed");
                if (tDAO.updateTripStatus(original.getTripno(), compNo, original.getStatusno())) {
                    System.out.println("Status updated to Completed.");
                }
            }
        } else {
            System.out.println("No permitted status transitions from " + statName + ".");
        }
    }
        
    public static void tripOccupancyReport() throws SQLException {
        System.out.println("\n==== Report 3: Trip Occupancy Summary ====");

        LocalDate startDate = null;
        while (startDate == null) {
            System.out.print("Enter departure date (yyyy-MM-dd) [0 to cancel]: ");
            String in = input.nextLine().trim();
            if ("0".equals(in)) return;
            try {
                startDate = LocalDate.parse(in, ymd);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }

        LocalDate endDate = null;
        while (endDate == null) {
            System.out.print("Enter inclusive end departure date (yyyy-MM-dd) [0 to cancel]: ");
            String in = input.nextLine().trim();
            if ("0".equals(in)) return;
            try {
                LocalDate parsed = LocalDate.parse(in, ymd);
                if (parsed.isBefore(startDate)) {
                    System.out.println("End date cannot be earlier than start date.");
                } else {
                    endDate = parsed;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }

        // Optional Operator filter
        String filterOpno = null;
        String filterOpName = null;
        String filterOpLabel = "All Operators";
        ArrayList<Operators> allOps = OperatorsDAO.getMatches("", 0);
        if (!allOps.isEmpty()) {
            Operators.displayInfoHeader();
            for (Operators op : allOps) {
                op.displayInfo();
            }
        }
        System.out.print("Filter by Operator No (blank for All): ");
        String opIn = input.nextLine().trim().toUpperCase();
        if (!opIn.isEmpty()) {
            String opName = OperatorsDAO.getOperator(opIn);
            if (opName == null) {
                System.out.println("Operator number not found.");
                return;
            }
            filterOpno = opIn;
            filterOpName = opName;
            filterOpLabel = opIn + " (" + opName + ")";
        }

        // Optional Origin & Destination filters
        locationList();
        String filterOrg = null;
        System.out.print("Filter by Origin Terminal Code (blank for All): ");
        String orgIn = input.nextLine().trim().toUpperCase();
        if (!orgIn.isEmpty()) {
            if (lrDAO.getLocationByCode(orgIn) == null) {
                System.out.println("Invalid origin terminal code.");
                return;
            }
            filterOrg = orgIn;
        }

        String filterDst = null;
        System.out.print("Filter by Destination Terminal Code (blank for All): ");
        String dstIn = input.nextLine().trim().toUpperCase();
        if (!dstIn.isEmpty()) {
            if (lrDAO.getLocationByCode(dstIn) == null) {
                System.out.println("Invalid destination terminal code.");
                return;
            }
            filterDst = dstIn;
        }

        // Optional Status filter ("Canceled" is always excluded)
        System.out.println("Status Filter: [1] Scheduled  [2] Departed  [3] Completed  [0/Blank] All non-canceled");
        System.out.print("Select status option: ");
        String statChoice = input.nextLine().trim();
        String filterStatusName = null;
        String filterStatusNo = null;
        switch (statChoice) {
            case "1" -> {
                filterStatusName = "Scheduled";
                filterStatusNo = tsrDAO.getStatusNoByName("Scheduled");
            }
            case "2" -> {
                filterStatusName = "Departed";
                filterStatusNo = tsrDAO.getStatusNoByName("Departed");
            }
            case "3" -> {
                filterStatusName = "Completed";
                filterStatusNo = tsrDAO.getStatusNoByName("Completed");
            }
            case "0", "" -> filterStatusName = null;
            default -> {
                System.out.println("Invalid status option.");
                return;
            }
        }

        // Optional minimum occupied-seat count
        Integer minOccupied = null;
        System.out.print("Minimum occupied seats (blank for no minimum, 0 to include empty trips): ");
        String minIn = input.nextLine().trim();
        if (!minIn.isEmpty()) {
            try {
                int parsedMin = Integer.parseInt(minIn);
                if (parsedMin < 0) {
                    System.out.println("Minimum occupied seats cannot be negative.");
                    return;
                }
                minOccupied = parsedMin;
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer for minimum occupied seats.");
                return;
            }
        }

        // Fetch matching trips via DAO
        ArrayList<Trips> trips = TripsDAO.searchTrips(
                null, filterOpName, filterOrg, filterDst, startDate, endDate, filterStatusNo, null, null);

        // Sort by scheduled departure, then trip reference
        trips.sort(Comparator.comparing(Trips::getDeparts).thenComparing(Trips::getTripno));

        System.out.println("\n------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("REPORT 3: TRIP OCCUPANCY SUMMARY");
        System.out.println("Departure Period : " + startDate.format(ymd) + " to " + endDate.format(ymd) + " (inclusive)");
        System.out.println("Filters          : Operator=" + filterOpLabel
                + " | Origin=" + (filterOrg == null ? "All" : filterOrg)
                + " | Destination=" + (filterDst == null ? "All" : filterDst)
                + " | Status=" + (filterStatusName == null ? "All non-canceled" : filterStatusName)
                + " | Min Occupied=" + (minOccupied == null ? "None" : minOccupied));
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");

        boolean hasRows = false;
        for (Trips t : trips) {
            TripStatusRef sr = tsrDAO.getStatusByNo(t.getStatusno());
            String statName = sr != null ? sr.getStatusname() : "";
            if ("Canceled".equalsIgnoreCase(statName)) {
                continue;
            }

            ArrayList<Buses> busMatches = BusesDAO.getmatches(t.getPlateno(), 1);
            if (busMatches.isEmpty()) {
                System.out.printf("[DATA ERROR] Trip %s references missing vehicle %s.\n", t.getTripno(), t.getPlateno());
                continue;
            }
            Buses bus = busMatches.get(0);

            if (filterOpno != null && !filterOpno.equalsIgnoreCase(bus.getOpno())) {
                continue;
            }

            int capacity = bus.getCapacity();
            int occupied = BookingsDAO.countActiveByTrip(t.getTripno());

            if (capacity <= 0 || occupied > capacity) {
                System.out.printf("[DATA ERROR] Trip %s has invalid capacity (%d) or overbooking (%d active bookings). Must be corrected in database.\n",
                        t.getTripno(), capacity, occupied);
                continue;
            }

            if (minOccupied != null && occupied < minOccupied) {
                continue;
            }

            if (!hasRows) {
                System.out.printf("| %-10s | %-22s | %-16s | %-22s | %-22s | %8s | %8s | %9s | %10s |\n",
                        "Trip Ref", "Operator", "Departs", "Origin", "Destination", "Capacity", "Occupied", "Remaining", "Occupancy");
                hasRows = true;
            }

            String opname = OperatorsDAO.getOperator(bus.getOpno());
            if (opname == null) opname = bus.getOpno();

            LocationRef orgRef = lrDAO.getLocationByCode(t.getOrgcode());
            LocationRef dstRef = lrDAO.getLocationByCode(t.getDstcode());
            String orgDisp = t.getOrgcode();
            String dstDisp = t.getDstcode();

            int remaining = capacity - occupied;
            double occupancyPct = (occupied * 100.0) / capacity;

            System.out.printf("| %-10s | %-22s | %-16s | %-22s | %-22s | %8d | %8d | %9d | %9.2f%% |\n",
                    t.getTripno(), opname, t.getDeparts().format(dt), orgDisp, dstDisp,
                    capacity, occupied, remaining, occupancyPct);
        }

        if (!hasRows) {
            System.out.println("No qualifying non-canceled trips matched the selected period and filters.");
        }
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");
    }
        
    private static boolean hasValidSleeperCheck(String plateno, LocalDateTime departs) throws SQLException {
        ArrayList<Inspections> checks = InspectionsDAO.getmatches(plateno, 2, null);
        LocalDate depDate = departs.toLocalDate();
        for (Inspections c : checks) {
            if (!c.getCheckDate().toLocalDate().isAfter(depDate)) {
                return "Pass".equalsIgnoreCase(c.getResult());
            }
        }
        return false;
    }
    
    public static boolean isSameTerminal(String org, String dst){
            return org.equals(dst);
        }
        
        public static boolean isValidDate(LocalDateTime bef, LocalDateTime aft){
            return bef.isBefore(aft);
        }
}

