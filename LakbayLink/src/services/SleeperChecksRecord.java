package services;
import models.*;
import dao.*;
import services.*;

import java.util.*;
import java.sql.*;
import java.time.LocalDateTime;

public class SleeperChecksRecord {
    private static Scanner input = new Scanner(System.in);

    public static void sleeperRecords() throws SQLException {
        BusesDAO.setConnection();
        OperatorsDAO.setConnection();
        boolean run = true;
        while (run) {
            System.out.println("Sleeper Inspections=========");
            System.out.println("[1] Create Record");
            System.out.println("[2] Search Records");
            System.out.println("[3] Update Record");
            System.out.println("[4] Delete Record");
            System.out.println("[5] Fleet Assignment Summary");
            System.out.println("[0] Return");
            System.out.print("Enter Choice: ");
            int choice = Integer.parseInt(input.nextLine());

            switch (choice) {
                case 1: 
                    register();
                    break;
                case 2: 
                    search();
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
                Buses.displayInfoHeader();
                for (int i = 0;i<busList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    busList.get(i).displayBusInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);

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
                        else System.out.println("Invalid input! Please try again.");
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
                System.out.println("No checks found!");
                return null;
            }
            else {
                Inspections.displayInfoHeader();
                for (int i = 0;i<checksList.size();i++) {
                    System.out.printf("[%3d] ",i+1);
                    checksList.get(i).displayBusInfo();
                }
                System.out.printf("[%3d] Cancel\n",0);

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
                    System.out.println("No buses selected");
                    while (true) {
                        System.out.print("Try Again? (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            break;
                        }
                        else if (select.equals("N"))
                            return null;
                        else System.out.println("Invalid input! Please try again.");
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
        LocalDateTime checkdt = null;
        while (!validity) {
            System.out.print("Inspection Date (yyyy-mm-dd): ");
            String date = input.nextLine();
            checkdt = Inspections.getLocalDateTime(date);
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
                else System.out.println("Invalid input! Please try again.");
            }
        }

        // Catch if checkdt is null;
        if (checkdt == null) {
            System.out.println("Invalid input!");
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
            System.out.println("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: case 0: result = choice; validity = true; break;
                default:
                    System.out.println("Invalid input, please try again.");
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
            System.out.print("Try Again? (Y/N): ");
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
            notes = input.nextLine();
        }
        
        // Previews output table
        System.out.println("Preview:");
        Inspections.displayInfoHeader();
        Inspections.previewBusInfo(InspectionsDAO.generateID(),plateno, checkdt, checker, result, notes);
        System.out.println("Is this correct? [Y/N]");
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
                    System.out.println("Invalid input! Please try again!");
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
        LocalDateTime checkdt;
        LocalDateTime checkdt2;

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
            System.out.println("[5] Inspection Date Between ");
            System.out.println("[6] Inspection Date (On or After) ");
            System.out.println("[7] Inspection Date (On or Before) ");
            System.out.println("[0] Exit Search Menu ");
            System.out.println("Input choice: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: 
                    System.out.print("Search Check Number: ");
                    String checkno = input.nextLine();
                    checks = InspectionsDAO.getmatches(checkno, choice,null);
                    break;

                case 2:
                    System.out.print("Search Plate Number: ");
                    String plateno = input.nextLine();
                    checks = InspectionsDAO.getmatches(plateno, choice,null);
                    break;

                case 3: 
                    System.out.print("Search inspectors with: ");
                    String checker = input.nextLine();
                    checks = InspectionsDAO.getmatches(checker, choice,null);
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
                    break;
                case 5: 
                    validity = false;
                    checkdt = null;
                    // earliest date
                    while (!validity) {
                        System.out.print("From (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt = Inspections.getLocalDateTime(date);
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
                        checkdt2 = Inspections.getLocalDateTime(date);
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
                    break;
                case 6:
                    validity = false;
                    checkdt = null;
                    // earliest date
                    while (!validity) {
                        System.out.print("From (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt = Inspections.getLocalDateTime(date);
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
                    checks = InspectionsDAO.getmatches(Inspections.convertTimeToString(checkdt), choice, null);
                    break;
                case 7:
                    validity = false;
                    checkdt2 = null;
                    // Lastest date
                    while (!validity) {
                        System.out.print("To (yyyy-mm-dd): ");
                        String date = input.nextLine();
                        checkdt2 = Inspections.getLocalDateTime(date);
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
                    
                    checks = InspectionsDAO.getmatches(Inspections.convertTimeToString(checkdt2), choice, null);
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
    private static void update() throws SQLException {
        boolean validity = false;
        boolean goback = false;
        String select;
        int choice;

        Buses bus = getBuses();
        if (bus == null) {
            return;
        }
        
        while (true) {
            if (goback) {
                goback = false;
                break;
            }
            Buses.displayInfoHeader();
            bus.displayBusInfo();
            System.out.println("Update: ");
            System.out.println("[1] Category ");
            System.out.println("[2] Capacity ");
            System.out.println("[3] Availability Status ");

            if (bus.getbustype().equals("Seated")) {
                System.out.println("[4] Seat Pitch (cm) ");
                System.out.println("[5] Seat Maximum Recline (degrees) ");
            }
            if (bus.getbustype().equals("Sleeper")) {
                System.out.println("[4] Berth Length (cm) ");
                System.out.println("[5] Berth Width (cm) ");
            }

            System.out.println("[0] Exit Search Menu ");
            System.out.println("Input choice: ");

            choice = Integer.parseInt(input.nextLine());
            search();
            switch (choice) {
                case 1: // Update category
                    // check if bus has been used in trips
                    // Updates the category,
                    // Prompts the user to input alternate table data.
                    // Deletes previous category data.

                    break;
                case 2: // Update capacity
                    // check if bus has been used in trips
                    // If not, update capacity
                    break;
                case 3: // Update availability status
                    // simple!
                    break;
                case 4: 
                    // Also simple
                    break;
                case 5: 
                    break;
                case 0:
                    goback = true;
                    break;

                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        

    }
    
    // delete func
    private static void delete() throws SQLException {
        String select;

        Inspections check = getInspection();
        if (check == null) {
            return;
        }

        // TODO: add deletion checks
        // If a trip used this to allow a sleeper bus.
        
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
            else System.out.println("Invalid input! Please try again.");
        }
    }
}
