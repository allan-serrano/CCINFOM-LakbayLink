package services;
import models.*;
import dao.*;

import java.util.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeParseException;

public class SleeperChecksRecord {
    private static Scanner input = new Scanner(System.in);

    public static void sleeperRecords() throws SQLException, NullPointerException {
        BusesDAO.setConnection();
        OperatorsDAO.setConnection();
        InspectionsDAO.setConnection();
        boolean run = true;
        while (run) {
            System.out.println("Sleeper Inspections=========");
            System.out.println("[1] Create Record");
            System.out.println("[2] Search Records");
            System.out.println("[3] Update Record");
            System.out.println("[4] Delete Record");
            System.out.println("[0] Return");
            System.out.print("Enter Choice: ");
            int choice = Integer.parseInt(input.nextLine());

            switch (choice) {
                case 1: 
                    register();
                    break;
                case 2: 
                    try {
                        Inspections check = getInspection();
                        if (check != null) Inspections.displayInfoHeader();
                        check.displayBusInfo();
                    } catch (NullPointerException e) {
                        System.out.println("[!] No checks found/selected");
                    }
                    
                    break;
                case 3:
                    update();
                    break;
                case 4:
                    delete();
                    break;
                case 0:
                    run = false;
                    break;
                default:
                    System.out.println("Invalid input try again");
            }
        }
        

    }

    public static Buses getBuses() throws SQLException {
        String select;
        int busSelect;
        boolean validity = false;

        Buses bus = null;

        // get Bus
        do {
            ArrayList<Buses> busList = BusesDAO.getmatches("2", 4);
            if (busList.size() == 0) {
                System.out.println("No buses found!");
                return null;
            }
            else {
                Buses.displaySimplifiedHeader();
                for (int i = 0;i<busList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    busList.get(i).setOperator(OperatorsDAO.getOperator(busList.get(i).getOpno()));
                    busList.get(i).displaySimpleInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);
                System.out.print("Enter Choice: ");

                busSelect = Integer.parseInt(input.nextLine());
                if (busSelect <= 0) {
                    bus = null;
                }

                else bus = busList.get(busSelect-1);
                // if we have a bus, continue
                if (bus != null) {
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

    public static Inspections getInspection() throws SQLException{
        String select;
        int checkSelect;
        boolean validity = false;

        Inspections checks = null;

        // get Bus
        do {
            ArrayList<Inspections> checksList = search();
            if (checksList.size() == 0) {
                System.out.println("[!] No checks found!");
                return null;
            }
            else {
                Inspections.displaySelectionHeader();
                for (int i = 0;i<checksList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    checksList.get(i).displayBusInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);
                System.out.print("Enter Choice: ");

                checkSelect = Integer.parseInt(input.nextLine());
                if (checkSelect <= 0) {
                    checks = null;
                }

                else checks = checksList.get(checkSelect-1);
                // if we have a bus, continue
                if (checks != null) {
                    validity = true;
                }
                else {
                    System.out.println("No checks selected");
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
        return checks;
    }

    public static Inspections getBusInspections(String plateno) throws SQLException{
        String select;
        int checkSelect;
        boolean validity = false;

        Inspections checks = null;

        // get Bus
        do {
            ArrayList<Inspections> checksList = InspectionsDAO.getmatches(plateno, 2, null);
            if (checksList.size() == 0) {
                System.out.println("[!] No checks found!");
                return null;
            }
            else {
                Inspections.displaySelectionHeader();
                for (int i = 0;i<checksList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    checksList.get(i).displayBusInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);
                System.out.print("Enter Choice: ");

                checkSelect = Integer.parseInt(input.nextLine());
                if (checkSelect <= 0) {
                    checks = null;
                }

                else checks = checksList.get(checkSelect-1);
                // if we have a bus, continue
                if (checks != null) {
                    validity = true;
                }
                else {
                    System.out.println("No checks selected");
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
        return checks;
    }

    // register func
        // Staff select an existing "Active" operator, 
            // reference the Operator table
        // supply the registration plate and operator-scoped fleet number, 
        // and enter capacity and the measurements appropriate to "Seated" or "Sleeper".

    private static void register() throws SQLException {
        boolean validity;
        String select;

        
        // gets a list of buses
        String plateno = getBuses().getPlateno();
        if (plateno == null) {
            return;
        }

        validity = false;
        LocalDate checkdt = null;
        while (!validity) {
            System.out.print("Inspection Date (yyyy-mm-dd): ");
            String date = input.nextLine();
            try {
                checkdt = Inspections.getLocalDate(date);
            } catch (DateTimeParseException e) {
                 System.out.println("\n[!] Invalid input.\n");
            }
            
            if (checkdt != null) {
                validity = true;
            }
            if (validity == false) while (true) {
                System.out.print("Try Again? (Y/N): ");
                select = input.nextLine().toUpperCase();
                if (select.equals("Y")) {
                    break;
                }
                else if (select.equals("N"))
                    return;
                else System.out.println("[!] Invalid input! Please try again.");
            }
        }

        // Catch if checkdt is null;
        if (checkdt == null) {
            System.out.println("[!] Invalid input!");
            return;
        }

        String checker = null;
        System.out.print("Name of Checker: ");
        checker = input.nextLine();

        int result = 0;
        validity = false;
        while (!validity) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Fail ");
            System.out.println("[2] Pass ");
            System.out.println("[0] Cancel ");
            System.out.print("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: case 0: result = choice; validity = true; break;
                default:
                    System.out.println("[!] Invalid input, please try again.");
            }
        }

        if (result <= 0) {
            return;
        }
        // shift down
        result--;

        // Notes?
        String notes = null;
        boolean isNotes;
        while (true) {
            System.out.print("Add notes? (Y/N): ");
            select = input.nextLine().toUpperCase();
            if (select.equals("Y")) {
                isNotes = true;
                break;
            }
            else if (select.equals("N")) {
                isNotes = false;
                break;
            }
            else System.out.println("[!] Invalid input! Please try again.");
        }


        if (isNotes) {
            System.out.print("Input notes: ");
            notes = input.nextLine();
        }
        
        // Previews output table
        System.out.println("Preview:");
        Inspections.displayInfoHeader();
        Inspections.previewBusInfo(InspectionsDAO.generateID(),plateno, checkdt, checker, result, notes);
        System.out.print("Is this correct? [Y/N]:");
        String ans;

        // Will this be pushed?
        boolean run = true;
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
            int inserts = InspectionsDAO.insert(plateno, checkdt, checker, result, notes);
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

    private static ArrayList<Inspections> search() throws SQLException {
        ArrayList<Inspections> checks = new ArrayList<Inspections>();
        boolean validity = false;
        boolean goback = false;
        LocalDate checkdt;
        LocalDate checkdt2;

        boolean run = true;
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            System.out.println("Search Inspections");
            System.out.println("[1] Inspection Check Number ");
            System.out.println("[2] Plate Number ");
            System.out.println("[3] Inspector Name ");
            System.out.println("[4] Result ");
            System.out.println("[5] Inspection Date ");
            System.out.println("[6] Get All ");
            System.out.println("[0] Exit Search Menu ");
            System.out.print("Input choice: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: 
                    System.out.print("Search Check Number: ");
                    String checkno = input.nextLine();
                    checks = InspectionsDAO.getmatches(checkno, choice,null);
                    run = false;
                    break;

                case 2:
                    System.out.print("Search Plate Number: ");
                    String plateno = input.nextLine();
                    checks = InspectionsDAO.getmatches(plateno, choice,null);
                    run = false;
                    break;

                case 3: 
                    System.out.print("Search inspectors with: ");
                    String checker = input.nextLine();
                    checks = InspectionsDAO.getmatches(checker, choice,null);
                    run = false;
                    break;

                case 4:
                    validity = false;
                    do {
                        System.out.println("[1] Fail ");
                        System.out.println("[2] Pass ");
                        System.out.println("[0] Return ");
                        System.out.print("Select option: ");
                        String option = input.nextLine();
                        switch (Integer.parseInt(option)) {
                            case 1: case 2:
                                checks = InspectionsDAO.getmatches(option, choice,null);
                                validity = true;
                                run = false;
                                break;
                            case 0:
                                validity = true;
                                break; 
                            default:
                                System.out.println("Invalid input, please try again.");
                        }
                    } while (validity == false);
                    run = false;
                    break;
                case 5: 
                    validity = false;
                    checkdt = null;
                    // earliest date
                    while (!validity) {
                        System.out.print("From (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt = Inspections.getLocalDate(date);
                        if (checkdt != null) {
                            validity = true;
                        }
                        if (validity == false) while (true) {
                            System.out.print("Try Again? (Y/N): ");
                            String select = input.nextLine().toUpperCase();
                            if (select.equals("Y")) {
                                break;
                            }
                            else if (select.equals("N"))
                                return new ArrayList<Inspections>();
                            else System.out.println("Invalid input! Please try again.");
                        }
                    }
                    validity = false;

                    // latest date
                    checkdt2 = null;
                    while (!validity) {
                        System.out.print("To (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt2 = Inspections.getLocalDate(date);
                        if (checkdt2 != null) {
                            validity = true;
                        }
                        if (validity == false) while (true) {
                            System.out.print("Try Again? (Y/N): ");
                            String select = input.nextLine().toUpperCase();
                            if (select.equals("Y")) {
                                break;
                            }
                            else if (select.equals("N"))
                                return new ArrayList<Inspections>();
                            else System.out.println("Invalid input! Please try again.");
                        }
                    }
                    
                    checks = InspectionsDAO.getmatches(Inspections.convertTimeToString(checkdt), choice, Inspections.convertTimeToString(checkdt2));
                    run = false;
                    break;
                case 6:
                    checks = InspectionsDAO.getmatches(null, 0,null);
                    validity = true;
                    run = false;
                    run = false;
                    break;
                case 0:
                    goback = true;
                    run = false;
                    break;

                default:
                    System.out.println("Invalid input, please try again.");
            }
        }
        if (goback) {
            goback = false;
            return new ArrayList<Inspections>();
        }

        
        return checks;
    }

    // update func
    private static void update() throws SQLException, NullPointerException {
        boolean validity = false;
        boolean goback = false;
        String select;
        int choice = 0;
        int res;
        String new_input = null;

        Inspections checks = getInspection();
        if (checks == null) {
            return;
        }
        boolean run = true;
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            Inspections.displayInfoHeader();
            checks.displayBusInfo();
            System.out.println("UPDATE==========");
            System.out.println("[1] Checkdate ");
            System.out.println("[2] Inspector name ");
            System.out.println("[3] Result ");
            System.out.println("[4] Notes ");

            System.out.println("[0] Exit Update Menu ");
            System.out.print("Input choice: ");

            choice = Integer.parseInt(input.nextLine());

            switch (choice) {
                case 1: // Update category
                    LocalDate checkdt = null;
                    while (!validity) {
                        System.out.print("Inspection Date (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt = Inspections.getLocalDate(date);
                        if (checkdt != null) {
                            validity = true;
                            new_input = Inspections.convertTimeToString(checkdt);
                            res = InspectionsDAO.update(new_input,checks.getCheckno(),choice);
                            if (res > 0) {
                                System.out.println("Successfully updated info");
                            }
                        }
                        if (validity == false) while (true) {
                            System.out.print("Try Again? (Y/N): ");
                            select = input.nextLine().toUpperCase();
                            if (select.equals("Y")) {
                                break;
                            }
                            else if (select.equals("N"))
                                return;
                            else System.out.println("Invalid input! Please try again.");
                        }
                    }
                    break;
                case 2: // Update Inspector name
                    System.out.print("Name of Checker: ");
                    new_input = input.nextLine();
                    res = InspectionsDAO.update(new_input,checks.getCheckno(),choice);
                    if (res > 0) {
                        System.out.println("Successfully updated info");
                    }
                    break;
                case 3: // Update Result
                    validity = false;
                    int result = 0;
                    while (!validity) {
                        System.out.println("Bus Types: ");
                        System.out.println("[1] Fail ");
                        System.out.println("[2] Pass ");
                        System.out.println("[0] Cancel ");
                        System.out.println("Input Bus Type: ");
                        result = Integer.parseInt(input.nextLine());
                        switch (result) {
                            case 1: case 2: case 0: validity = true; break;
                            default:
                                System.out.println("Invalid input, please try again.");
                        }
                    }
                    if (result > 0) {
                        result = result -1;
                        System.out.println(result);
                        new_input = String.valueOf(result);
                        res = InspectionsDAO.update(new_input,checks.getCheckno(),choice);
                        if (res > 0) {
                            System.out.println("Successfully updated info");
                        }
                    }
                    break;
                case 4: // Update Notes
                    new_input = null;
                    boolean isNotes;
                    while (true) {
                        System.out.print("Add notes? (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            isNotes = true;
                            break;
                        }
                        else if (select.equals("N")) {
                            isNotes = false;
                            break;
                        }
                        else System.out.println("Invalid input! Please try again.");
                    }
                    if (isNotes) {
                        new_input = input.nextLine();
                    }
                    else new_input = null;
                    res = InspectionsDAO.update(new_input,checks.getCheckno(),choice);
                    if (res > 0) {
                        System.out.println("Successfully updated info");
                    }

                    break;
                case 0:
                    goback = true;
                    break;

                default:
                    System.out.println("Invalid input, please try again.");
            }
            ArrayList<Inspections> temp = InspectionsDAO.getmatches(checks.getCheckno(), 1,null);
            checks = temp.get(0);
        }

    }
    
    // delete func
    private static void delete() throws SQLException, NullPointerException {
        String select;

        Inspections check = getInspection();
        if (check == null) {
            return;
        }

        // Deletion checks
        // If a trip used this to allow a sleeper bus.
        if (check.getResult().equals("Pass")) {
            // Get the first trip that uses this bus on or after this check's date.
            ArrayList<Trips> trips = TripsDAO.searchTrips(null, null, null, null, check.getCheckDate(), null, null, null, null, check.getPlateno());
            if (trips.size() > 0) {
                Trips trip = trips.get(0);
                // System.out.println("Has a trip!");

                // now get all the checks between this and that trip, 
                ArrayList<Inspections> checks = InspectionsDAO.getChecksBetweenTrips(String.valueOf(check.getCheckDate()), check, String.valueOf(trip.getDeparts()));
                // if there is none between. Then this check was used to validate that trip.
                // System.out.printf("Has %d checks between this and trip\n",checks.size());
                if (checks.size() == 0) {
                    System.out.println("[!] This check was used to authorize a trip!\n");
                    return;
                }
            }
        }
        
        
        
        while (true) {
            Inspections.displayInfoHeader();
            check.displayBusInfo();
            System.out.print("Will you delete this Inspection check? (Y/N): ");
            select = input.nextLine().toUpperCase();
            if (select.equals("Y")) {
                int result = InspectionsDAO.delete(check.getCheckno());
                if (result > 0) System.out.println("Successfully Deleted record");
                return;
            }
            else if (select.equals("N"))
                return;
            else System.out.println("[!] Invalid input! Please try again.");
        }
    }
}
