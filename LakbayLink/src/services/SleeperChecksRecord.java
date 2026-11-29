package services;
import models.*;
import dao.*;
import services.*;

import java.util.*;
import java.sql.*;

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

    // register func
        // Staff select an existing "Active" operator, 
            // reference the Operator table
        // supply the registration plate and operator-scoped fleet number, 
        // and enter capacity and the measurements appropriate to "Seated" or "Sleeper".

    private static void register() throws SQLException {
        boolean validity;

        
        // gets a list of active operators
        String plateno = BusesRecord.getBuses().getPlateno();
        if (plateno == null) {
            return;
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

    private static ArrayList<Buses> search() throws SQLException {
        ArrayList<Buses> buses = new ArrayList<Buses>();
        boolean validity = false;
        boolean goback = false;

        boolean run = true;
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
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: 
                    System.out.print("Search Plate Number: ");
                    String plateno = input.nextLine();
                    buses = BusesDAO.getmatches(plateno, choice);
                    break;

                case 2:
                    String opno = getOperator();
                    if (opno != null) {
                        buses = BusesDAO.getmatches(opno, choice);
                    }
                    break;

                case 3: 
                    System.out.print("Search Fleet Number: ");
                    String fleetno = input.nextLine();
                    fleetno = String.format("FL-%03d", Integer.parseInt(fleetno.trim()));
                    buses = BusesDAO.getmatches(fleetno, choice);
            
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
                                System.out.println("Invalid input, please try again.");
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
                                System.out.println("Invalid input, please try again.");
                        }
                    } while (validity == false);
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
            return new ArrayList<Buses>();
        }

        
        return buses;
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

        Buses bus = getBuses();
        if (bus == null) {
            return;
        }
        
        while (true) {
            Buses.displayInfoHeader();
            bus.displayBusInfo();
            System.out.print("Will you delete this bus? (Y/N): ");
            select = input.nextLine().toUpperCase();
            if (select.equals("Y")) {
                int result = BusesDAO.delete(bus.getPlateno(),1);
                if (result > 0) System.out.println("Successfully Deleted record");
                return;
            }
            else if (select.equals("N"))
                return;
            else System.out.println("Invalid input! Please try again.");
        }
    }
}
