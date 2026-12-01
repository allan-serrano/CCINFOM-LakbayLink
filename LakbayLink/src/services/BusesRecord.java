package services;
import models.*;
import dao.*;
import services.*;

import java.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class BusesRecord {
    private static Scanner input = new Scanner(System.in);

    public BusesRecord() {

    }

    public static void busRecord() throws SQLException {
        BusesDAO.setConnection();
        OperatorsDAO.setConnection();
        InspectionsDAO.setConnection();
        TripsDAO.setConnection();
        boolean run = true;
        while (run) {
            System.out.println("\n=============="
            		+ "\nBuses Records"
            		+ "\n==============\n");
            System.out.println("[1] Create Record");
            System.out.println("[2] Search Records");
            System.out.println("[3] Update Record");
            System.out.println("[4] Delete Record");
            System.out.println("[5] Sleeper Checks");
            System.out.println("[0] Return");
            System.out.print("\nEnter Choice: ");
            int choice = Integer.parseInt(input.nextLine());

            switch (choice) {
                case 1: 
                    register();
                    break;
                case 2: 
                    try {
                        Buses bus = getBuses();
                        bus = BusesDAO.getSubtable(bus);
                        Buses.displayInfoHeader(bus.getbustype());
                        bus.displayBusInfo();
                        // IF SEATED GET SLEEPER CHECK RECORDS
                        if (bus.getbustype().equals("Sleeper")) {
                            while (true) {
                                System.out.print("Get Sleeper Check Records? (Y/N): ");
                                String selection = input.nextLine().toUpperCase();
                                if (selection.equals("Y")) {
                                    SleeperChecksRecord.getBusInspections(bus.getPlateno());
                                    break;
                                }
                                else if (selection.equals("N"))
                                    break;
                                else System.out.println("[!] Invalid input! Please try again.");
                            }
                        }
                    } catch (NullPointerException e) {
                        System.out.println("[!] No buses found/selected");
                    }

                    break;
                case 3:
                    update();
                    break;
                case 4:
                    delete();
                    break;
                case 5:
                    SleeperChecksRecord.sleeperRecords();
                    break;
                case 0:
                    run = false;
                    break;
                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
        }
        

    }

    
    public static String getOperator() throws SQLException {
        ArrayList<Operators> operators = OperatorsDAO.getActiveOperators();
        boolean validity = false;
        String opno;
        String selection;
        int operatorSelect;
        do {
            System.out.println("Active Operators:");
            System.out.printf("[SEL] ");
            Operators.displayInfoHeader();
            for (int i = 0;i<operators.size();i++) {
                System.out.printf("[%3d] ",i+1);
                operators.get(i).displayInfo();
            }
            System.out.printf("[%3d] Cancel\n",0);
            System.out.print("Input [] of the chosen active operator: ");
            operatorSelect = Integer.parseInt(input.nextLine());
                if (operatorSelect <= 0) {
                    opno = null;
                }
                else opno = operators.get(operatorSelect-1).getOpno();
                // if we have a bus, continue
                if (opno != null || operatorSelect == 0) {
                    validity = true;
                }
                else {
                    System.out.println("No buses selected");
                    while (true) {
                        System.out.print("Try Again? (Y/N): ");
                        selection = input.nextLine().toUpperCase();
                        if (selection.equals("Y")) {
                            break;
                        }
                        else if (selection.equals("N"))
                            return null;
                        else System.out.println("[!] Invalid input! Please try again.");
                    }
                }
            if (!validity)System.out.println("[!] Invalid input, please try again.");
        } while (validity == false);
        return opno;
    }

    public static Buses getBuses() throws SQLException{
        String select;
        int busSelect;
        boolean validity = false;

        Buses bus = null;

        // get Bus
        do {
            ArrayList<Buses> busList = search();
            if (busList == null || busList.size() == 0) {
                System.out.println("No buses found!");
                return null;
            }
            else {
                Buses.displaySimplifiedHeader();
                for (int i = 0;i<busList.size();i++) {
                    busList.get(i).setOperator(OperatorsDAO.getOperator(busList.get(i).getOpno()));
                    System.out.printf("[%3d] ",i+1);
                    busList.get(i).displaySimpleInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);
                System.out.print("Input [] of the chosen buses: ");

                busSelect = Integer.parseInt(input.nextLine());
                if (busSelect <= 0) {
                    bus = null;
                }

                else bus = busList.get(busSelect-1);
                // if we have a bus, continue
                if (bus != null || busSelect == 0) {
                    validity = true;
                }
                else {
                    System.out.println("No buses selected");
                    while (true) {
                        System.out.print("Try Again? (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            break;
                        }
                        else if (select.equals("N"))
                            return null;
                        else System.out.println("[!] Invalid input! Please try again.");
                    }
                }
            }
        } while (validity == false);
        return bus;
    }

    // register func
        // Staff select an existing "Active" operator, 
            // reference the Operator table
        // supply the registration plate and operator-scoped fleet number, 
        // and enter capacity and the measurements appropriate to "Seated" or "Sleeper".

    public static void register() throws SQLException {
        boolean validity;
        ArrayList<Buses> test;
        String plateno;
        String fleetno;

        
        // gets a list of active operators
        String opno = getOperator();
        if (opno == null) {
            return;
        }
        

        // Error handle duplicate plateno
        validity = false;
        do {
            System.out.print("Input Registration Plate (ABC-1234): ");
            plateno = input.nextLine();
            test = BusesDAO.getmatches(plateno, 1);
            if (test.size() == 0) {
                validity = true;
            }
            else {
                System.out.println("[!] This registration plate has already been registered!");
                return;
            }
            if (plateno.length() == 0) {
                System.out.println("[!] Field must not be empty!");
                return;
            }
            if (plateno.length() > 12) {
                System.out.println("[!] Plateno length is too long (Max. 12 Characters)");
                return;
            }
        } while (!validity);
        

        // Ensures that fleet number is not duplicated in the same operator
        validity = false;
        do {
            System.out.print("Input Fleet Number (Number or FL-000): ");
            fleetno = input.nextLine();
            try { // if number
                fleetno = String.format("FL-%03d", Integer.parseInt(fleetno.trim()));
                validity =true;
            } catch (NumberFormatException e) { // if it uses prefix 'FL-'
                if (!fleetno.substring(0,3).equals("FL-")) {
                    try {
                        Integer.parseInt(fleetno.substring(3));
                        validity = true;
                    } catch (NumberFormatException c) {
                        System.out.println("[!] Invalid Format!");
                    }
                    
                }
                else System.out.println("[!] Invalid Format!");
            }

            if (validity) {
                test = BusesDAO.opnoFleetValidation(opno, fleetno);
                if (test.size() == 0) {
                    validity = true;
                }
                else {
                    System.out.println("[!] This operator already runs this fleet number!");
                    return;
                }
            }
        } while (!validity);
        

        int bustype = 1;
        boolean run = true;
        while (run) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Seated ");
            System.out.println("[2] Sleeper ");
            System.out.print("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: bustype = choice; run = false; break;
                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
        }

        // Alternate tables
        validity = false;
        double info1 = 0.0, info2 = 0.0;
        do {
            if (bustype == 1) {
                System.out.print("Input Seat Pitch (cm): ");
                info1 = Double.parseDouble(input.nextLine());

                System.out.print("Input Maximum recline angle (degrees): ");
                info2 = Double.parseDouble(input.nextLine());

                if (info1 > 0 && info2 >= 0 && info2 <= 180) validity = true;
            }

            if (bustype == 2) {
                System.out.print("Input Berth Length (cm): ");
                info1 = Double.parseDouble(input.nextLine());

                System.out.print("Input Berth Width (cm): ");
                info2 = Double.parseDouble(input.nextLine());
                if (info1 > 0 && info2 > 0) validity = true;
            }
            if (!validity) System.out.print("[!] Invalid input, please try again. ");
        } while (!validity);
        
        int capacity = 0;
        do {
            System.out.print("Input capacity: ");
            try {
                capacity = Integer.parseInt(input.nextLine());
                if (capacity >= 0) {
                    validity = true;
                }
            } catch (NumberFormatException e) {
                System.out.print("[!] Not a number! Please try again. ");
            }
        } while (!validity);
        

        int busstat = 1;
        validity = false;
        while (!validity) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Active ");
            System.out.println("[2] Maintenance ");
            System.out.println("[3] Retired ");
            System.out.print("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: case 3: busstat = choice; validity = true; break;
                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
        }

        // Previews output table
        System.out.println("Preview:");
        Buses.displayInfoHeader(bustype);
        Buses.previewBusInfo(plateno, opno, fleetno, bustype, capacity, busstat, info1, info2);
        System.out.print("Is this correct? [Y/N]: ");
        String ans;

        // Will this be pushed?
        run = true;
        while(run) {
            ans = input.nextLine();
            switch(ans.trim().toUpperCase()) {
                case "Y": 
                    validity = true;
                    run = false;
                    break;
                case "N":
                    validity = false;
                    run = false;
                    break;
                default:
                    System.out.println("[!] Invalid input! Please try again!");
                    break;
            }
        }
        if (validity) {
            int inserts = BusesDAO.insert(plateno, opno, fleetno, bustype, capacity, busstat, info1, info2);
            if (inserts > 0) System.out.println("Sucessfully inserted info");
        }
        else System.out.println("Insertion cancelled");

    }

    // search func
        // Search via plate, 
        // Search via operator, 
        // Search via fleet number, 
        // Search via category,
        // Search via availability status

    public static ArrayList<Buses> search() throws SQLException {
        ArrayList<Buses> buses = new ArrayList<Buses>();
        boolean validity = false;
        boolean goback = false;

        boolean run = true;
        int choice;
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            System.out.println("Search Buses");
            System.out.println("[1] Plate Number ");
            System.out.println("[2] Operator ");
            System.out.println("[3] Fleet Number ");
            System.out.println("[4] Category ");
            System.out.println("[5] Availability Status ");
            System.out.println("[0] Exit Search Menu ");
            System.out.println("Input choice: ");
            choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: 
                    System.out.print("Search Plate Number: ");
                    String plateno = input.nextLine();
                    try {
                        buses = BusesDAO.getmatches(plateno, choice);
                        run = false;
                    } catch (SQLException e) {
                        System.out.print("[!] No bus found!");
                    }
                    break;

                case 2:
                    System.out.print("Input operator name: ");
                    String operator = input.nextLine();
                    try {
                        buses = BusesDAO.getmatches(operator, choice);
                    } catch (SQLException e) {
                        System.out.print("[!] No bus found!");
                    }
                    run = false;
                    break;

                case 3: 
                    validity = false;
                    System.out.print("Input Fleet Number: ");
                    String fleetno = input.nextLine();
                    try {
                        fleetno = String.format("FL-%03d", Integer.parseInt(fleetno.trim()));
                        validity = true;
                    } catch (NumberFormatException e) {
                        if (!fleetno.substring(0,3).equals("FL-")) {
                            validity = true;
                        }
                    }
                    if (validity) {
                        buses = BusesDAO.getmatches(fleetno, choice);
                        run = false;
                    }
                    break;

                case 4: 
                    validity = false;
                    do {
                        System.out.println("[1] Seated ");
                        System.out.println("[2] Sleeper ");
                        System.out.println("[0] Return ");
                        System.out.print("Select option: ");
                        String option = (input.nextLine());
                        switch (Integer.parseInt(option)) {
                            case 1: case 2:
                                buses = BusesDAO.getmatches(option, choice);
                                validity = true;
                                run = false;
                                break;
                            case 0:
                                goback = true;
                                validity = true;
                                break; 
                            default:
                                System.out.println("[!] Invalid input, please try again.");
                        }
                        if (goback) {
                            goback = false;
                            break;
                        }
                    } while (validity == false);
                    break;

                case 5:
                    validity = false;
                    do {
                        System.out.println("[1] Active ");
                        System.out.println("[2] Maintenance ");
                        System.out.println("[3] Retired ");
                        System.out.println("[0] Return ");
                        System.out.print("Select option: ");
                        String option = input.nextLine();
                        switch (Integer.parseInt(option)) {
                            case 1: case 2: case 3:
                                buses = BusesDAO.getmatches(option, choice);
                                validity = true;
                                run = false;
                                break;
                            case 0:
                                validity = true;
                                break; 
                            default:
                                System.out.println("[!] Invalid input, please try again.");
                        }
                    } while (validity == false);
                    break;
                case 0:
                    goback = true;
                    run = false;
                    break;

                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
        }
        if (goback) {
            goback = false;
            return new ArrayList<Buses>();
        }

        
        return buses;
    }

    // update func
    public static void update() throws SQLException {
        boolean validity = false;
        boolean goback = false;
        boolean run = true;
        String select = null;
        int choice = 0;
        int result;
        int categoryMode = 0;

        Buses bus = getBuses();
        if (bus == null) {
            return;
        }
        bus = BusesDAO.getSubtable(bus);

        boolean checkRestricted = false;
        boolean restricted = false;

        // Restrictions based on trips
        ArrayList<Trips> trips = null;
        trips = TripsDAO.searchTrips(null, null, null, null, null, null, null, null, null, bus.getPlateno());
        if (trips.size() > 0) {
            restricted = true;
        }
        // Restriction based on sleeper Inspections
        ArrayList<Inspections> inspects = null;
        if (bus.getbustype().equals("Sleeper")) {
            inspects = InspectionsDAO.getmatches(bus.getPlateno(),2,null);
            if (inspects.size() > 0) {
                checkRestricted = true;
            }
        }
        

        
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            System.out.println("\n");
            System.out.println("Update: ");

            Buses.displayInfoHeader(bus.getbustype());
            bus.displayBusInfo();
            
            if (!(checkRestricted || restricted)) {
                System.out.println("[1] Category ");
            }
            if (!restricted) {
                System.out.println("[2] Capacity ");
            }
            
            System.out.println("[3] Availability Status ");

            if (bus.getbustype().equals("Seated")) {
                System.out.println("[4] Seat Pitch (cm) ");
                System.out.println("[5] Seat Maximum Recline (degrees) ");
            }
            if (bus.getbustype().equals("Sleeper")) {
                System.out.println("[4] Berth Length (cm) ");
                System.out.println("[5] Berth Width (cm) ");
            }

            System.out.println("[0] Exit Update Menu ");
            System.out.println("Input choice: ");

            choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: // Update category
                    // check if bus has been used in trips
                    if (checkRestricted || restricted) {
                        System.out.println("[!] Cannot update Category as the bus has been used in trips.");
                    }
                    else {
                        // Updates the category assumes that there is no sleeper check hidged on this
                        validity = false;
                        do {
                            System.out.println("[1] Seated ");
                            System.out.println("[2] Sleeper ");
                            System.out.println("[0] Return ");
                            System.out.print("Select option: ");
                            String option = input.nextLine();
                            switch (Integer.parseInt(option)) {
                                case 1: case 2:
                                    select = option;
                                    validity = true;
                                    result = BusesDAO.update(select, bus.getPlateno(),choice,categoryMode);
                                    break;
                                case 0:
                                    validity = true;
                                    break; 
                                default:
                                    System.out.println("[!] Invalid input, please try again.");
                            }
                        } while (validity == false);
                        // Deletes subcategories
                        BusesDAO.delete(bus.getPlateno(),1);
                        BusesDAO.delete(bus.getPlateno(),2);

                        // Prompts user for new measurements for x category.
                        
                        validity = false;
                        double info1 = 0.0, info2 = 0.0;
                        do {
                            // Validation for measurement input
                            if (Integer.parseInt(select) == 1) {
                                System.out.print("Input Seat Pitch (cm): ");
                                info1 = Double.parseDouble(input.nextLine());

                                System.out.print("Input Maximum recline angle (degrees): ");
                                info2 = Double.parseDouble(input.nextLine());
                                if (info1 > 0 && info2 >= 0 && info2 <= 180) validity = true;
                            }
                            
                            // Validation for measurement input
                            if (Integer.parseInt(select) == 2) {
                                System.out.print("Input Berth Length (cm): ");
                                info1 = Double.parseDouble(input.nextLine());

                                System.out.print("Input Berth Width (cm): ");
                                info2 = Double.parseDouble(input.nextLine());
                                if (info1 > 0 && info2 > 0) validity = true;
                            }
                        } while (!validity);
                        
                        if (validity) BusesDAO.insertSubTable(bus.getPlateno(), Integer.parseInt(select), info1, info2);

                    }

                    break;
                case 2: // Update capacity
                    if (restricted) { // check if bus has been used in trips
                        System.out.println("[!] Cannot update Capacity as the bus has been used in trips.");
                    }
                    // If not, update capacity
                    else {
                        System.out.print("Input capacity: ");
                        select = input.nextLine();
                        if (Integer.parseInt(select) >= 0) {
                            result = BusesDAO.update(select, bus.getPlateno(),choice,categoryMode);
                            if (result > 0) System.out.println("Successfully updated info");
                        }
                        else {
                            System.out.println("[!] Invalid input, please try again.");
                        }

                    }
                    
                    break;
                case 3: // Update availability status
                    validity = false;
                    do {
                        System.out.println("[1] Active ");
                        System.out.println("[2] Maintenance ");
                        System.out.println("[3] Retired ");
                        System.out.println("[0] Return ");
                        System.out.print("Select option: ");
                        String option = input.nextLine();
                        switch (Integer.parseInt(option)) {
                            case 1: case 2: case 3:
                                select = option;
                                validity = true;
                                result = BusesDAO.update(select, bus.getPlateno(),choice,categoryMode);
                                if (result > 0) System.out.println("Successfully updated info");
                                break;
                            case 0:
                                validity = true;
                                break; 
                            default:
                                System.out.println("[!] Invalid input, please try again.");
                        }
                    } while (validity == false);
                    break;
                case 4: 
                    System.out.printf("Input measurements for %s: ", bus.getbustype().equals("Seated") ? "Seat Pitch (cm)" : "Berth Length (cm)");
                    switch (bus.getbustype()) {
                        default: case "Seated":
                            categoryMode = 1;
                            break;
                        case "Sleeper":
                            categoryMode = 2;
                            break;
                    }
                    validity = false;
                    select = input.nextLine();
                    if (Double.parseDouble(select) > 0) validity = true;
                    
                    if (validity) {
                        result = BusesDAO.update(select, bus.getPlateno(),choice,categoryMode);
                        if (result > 0) System.out.println("Successfully updated info");
                    }
                    else {
                        System.out.println("[!] Invalid input!");
                    }

                    break;
                case 5: 
                    // also also simple
                    System.out.printf("Input measurements for %s: ", bus.getbustype().equals("Seated") ? "Maximum Seat Reclin (deg)" : "Berth Width (cm)");
                    switch (bus.getbustype()) {
                        default: case "Seated":
                            categoryMode = 1;
                            break;
                        case "Sleeper":
                            categoryMode = 2;
                            break;
                    }
                    validity = false;
                    select = input.nextLine();
                    if (categoryMode == 1 && Double.parseDouble(select) >= 0 && Double.parseDouble(select) <= 180.0) validity = true;
                    else if (categoryMode == 2 && Double.parseDouble(select) > 0) validity = true;
                    
                    if (validity) {
                        result = BusesDAO.update(select, bus.getPlateno(),choice,categoryMode);
                        if (result > 0) System.out.println("Successfully updated info");
                    }
                    else {
                        System.out.println("[!] Invalid input!");
                    }
                    break;
                case 0:
                    goback = true;
                    run = false;
                    break;

                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
            ArrayList<Buses> temp = BusesDAO.getmatches(bus.getPlateno(), 1);
            bus = temp.get(0);
            bus = BusesDAO.getSubtable(bus);
        }

        ArrayList<Buses> temp = BusesDAO.getmatches(bus.getPlateno(), 1);
        bus = temp.get(0);
        bus = BusesDAO.getSubtable(bus);
        Buses.displayInfoHeader(temp.get(0).getbustype());
        temp.get(0).displayBusInfo();

    }
    
    // delete func
    public static void delete() throws SQLException {
        String select;

        Buses bus = getBuses();
        if (bus == null) {
            return;
        }
        bus = BusesDAO.getSubtable(bus);

        boolean restricted = false;

        // deletion checks
        // if trips were sent
        ArrayList<Trips> trips = null;
        trips = TripsDAO.searchTrips(null, null, null, null, null, null, null, null, null, bus.getPlateno());
        if (trips.size() > 0) {
            restricted = true;
        }
        // Restriction based on sleeper Inspections
        ArrayList<Inspections> inspects = null;
        if (bus.getbustype().equals("Sleeper")) {
            inspects = InspectionsDAO.getmatches(bus.getPlateno(),2,null);
            if (inspects.size() > 0) {
                restricted = true;
            }
        }

        if (restricted) {
            System.out.println("[!] This bus has been referred to by other records and is protected from deletion!");
            return;
        }
        
        while (true) {
            Buses.displayInfoHeader(bus.getbustype());
            bus.displayBusInfo();
            System.out.println("Will you delete this bus? (Y/N): ");
            select = input.nextLine().toUpperCase();
            if (select.equals("Y")) {
                int result = BusesDAO.delete(bus.getPlateno(),1);
                if (result > 0) System.out.println("Successfully Deleted record");
                return;
            }
            else if (select.equals("N"))
                return;
            else System.out.println("[!] Invalid input! Please try again.");
        }
    }

    public static ArrayList<Buses> fleetTripSummary() throws SQLException, DateTimeParseException {
        String select;

        boolean run = true;
        LocalDate startDate = null;
        LocalDate endDate = null;
        String operatorname = null;
        int busCategory = 0;
        int minimum = -1;
        int choice = 0;
        String date;
        ArrayList<Buses> buses = new ArrayList<Buses>();

        boolean validity = false;
        while (!validity) {
            System.out.print("Input Start Date (yyyy-mm-dd): ");
            date = input.nextLine();
            try {
                startDate = Inspections.getLocalDate(date);
            } catch (DateTimeParseException e) {
                 System.out.println("\n[!] Invalid input.\n");
            }
            
            if (startDate != null) {
                validity = true;
            }
            if (validity == false) while (true) {
                System.out.print("Try Again? (Y/N): ");
                select = input.nextLine().toUpperCase();
                if (select.equals("Y")) {
                    break;
                }
                else if (select.equals("N"))
                    return null;
                else System.out.println("[!] Invalid input! Please try again.");
            }
        }

        validity = false;
        while (!validity) {
            System.out.print("Input End Date (yyyy-mm-dd): ");
            date = input.nextLine();
            try {
                endDate = Inspections.getLocalDate(date);
            } catch (DateTimeParseException e) {
                 System.out.println("\n[!] Invalid input.\n");
            }
            
            if (endDate != null) {
                validity = true;
            }
            if (validity == false) while (true) {
                System.out.print("Try Again? (Y/N): ");
                select = input.nextLine().toUpperCase();
                if (select.equals("Y")) {
                    break;
                }
                else if (select.equals("N"))
                    return null;
                else System.out.println("[!] Invalid input! Please try again.");
            }
        }

        // Start and End Dates
        // May select a specific operator or ALL
        // A Specific vehicle category or ALL
        // Considers Scheduled, Departed and Completed Trips

        // Filter based on count, blank = no min.
        // sort by Operator, trip count, Registration plate.
        while (run) {
            System.out.println("");
            System.out.println("Additional Search Filters");
            System.out.printf("[1] Start Date ");
            System.out.printf(": %s", Inspections.convertTimeToString(startDate));
            System.out.printf("\n");
            System.out.printf("[2] End Date ");
            System.out.printf(": %s", Inspections.convertTimeToString(endDate));
            System.out.printf("\n");
            System.out.printf("[3] Operator ");
            if (operatorname != null) {
                System.out.printf(": %s", operatorname);
            }
            System.out.printf("\n");
            System.out.printf("[4] Bus Category ");
            if (busCategory > 0) {
                switch (busCategory) {
                    case 1: System.out.printf(": %s", "Seated"); break;
                    case 2: System.out.printf(": %s", "Sleeper"); break;
                    default: System.out.printf(": %s", "Error!"); break;
                }
            }
            System.out.printf("\n");
            System.out.printf("[5] Minimum ");
            if (minimum >= 0) {
                System.out.printf(": %d", minimum);
            }
            System.out.printf("\n");
            System.out.println("[6] Search ");
            System.out.println("[0] Exit Search Menu ");
            System.out.print("Input choice: ");

            choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1:
                    validity = false;
                    while (!validity) {
                        System.out.print("Input Start Date (yyyy-mm-dd): ");
                        date = input.nextLine();
                        try {
                            startDate = Inspections.getLocalDate(date);
                        } catch (DateTimeParseException e) {
                            System.out.println("\n[!] Invalid input.\n");
                        }
                        if (startDate != null) {
                            validity = true;
                        }
                    }
                    break;

                case 2:
                    validity = false;
                    while (!validity) {
                        System.out.print("Input End Date (yyyy-mm-dd): ");
                        date = input.nextLine();
                        try {
                            endDate = Inspections.getLocalDate(date);
                        } catch (DateTimeParseException e) {
                            System.out.println("\n[!] Invalid input.\n");
                        }
                        
                        if (endDate != null) {
                            validity = true;
                        }
                    }
                    break;
                case 3:
                    while (true) {
                        System.out.print("Will you add an operator? (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            System.out.print("Operator: ");
                            operatorname = input.nextLine();
                            break;
                        }
                        else if (select.equals("N"))
                            operatorname = null;
                            break;
                    }
                    break;
                case 4:
                    validity = false;
                    while (validity == false) {
                        System.out.println("Filter by Bus Type: ");
                        System.out.println("[1] Seated ");
                        System.out.println("[2] Sleeper ");
                        System.out.println("[0] None ");
                        System.out.print("Select option: ");
                        String option = input.nextLine();
                        switch (Integer.parseInt(option)) {
                            case 1: case 2: case 0:
                                busCategory = Integer.parseInt(option);
                                validity = true;
                                break;
                            default:
                                System.out.println("[!] Invalid input, please try again.");
                                break;
                        }
                    } 
                    break;
                case 5:
                    System.out.println("Input a minimum value: ");
                    minimum = Integer.parseInt(input.nextLine());
                    break;
                case 6:
                    run = false;
                    break;
                case 0:
                    run = false;
                    break;
                default:
                    System.out.println("[!] Invalid input;");
                    break;
            }
            
        }

        if (choice == 0) {
            return null;
        }

        buses = BusesDAO.fleetSummaryReport(startDate, endDate, operatorname, busCategory, minimum);

        return buses;
    }

    public static Buses report2() throws SQLException, DateTimeParseException{
        BusesDAO.setConnection();
        String select;
        int busSelect;
        boolean validity = false;

        Buses bus = null;

        // get Bus
        do {
            ArrayList<Buses> busList = fleetTripSummary();
            if (busList == null || busList.size() == 0) {
                System.out.println("No buses found!");
                return null;
            }
            else {
                Buses.displayReportHeader();
                for (int i = 0;i<busList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    busList.get(i).displayReportInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);

                busSelect = Integer.parseInt(input.nextLine());
                if (busSelect <= 0) {
                    bus = null;
                }

                else bus = busList.get(busSelect-1);
                // if we have a bus, continue
                if (bus != null || busSelect == 0) {
                    validity = true;
                }
                else {
                    System.out.println("No buses selected");
                    while (true) {
                        System.out.print("Try Again? (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            break;
                        }
                        else if (select.equals("N"))
                            return null;
                        else System.out.println("[!] Invalid input! Please try again.");
                    }
                }
            }
        } while (validity == false);
        return bus;
    }
}
