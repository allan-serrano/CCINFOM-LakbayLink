package services;
import database.DBConnection;
import models.*;
import dao.*;

import java.util.*;
import java.sql.*;

public class BusesRecord {
    private static Scanner input = new Scanner(System.in);
    private static Connection connect = null;

    public BusesRecord() {

    }

    public static void busRecord() throws SQLException {
        boolean run = true;
        while (run) {
            System.out.println("Enter Choice: ");
            System.out.println("[1] Create Record");
            System.out.println("[2] Search Records");
            System.out.println("[3] Update Record");
            System.out.println("[4] Delete Record");
            System.out.println("[0] Return");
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
        connect = DBConnection.getConnection();
        boolean validity;

        Operators.displayInfoHeader();

        ArrayList<Operators> operators = OperatorsDAO.getActiveOperators();
        validity = false;
        String opno;
        do {
            System.out.println("Active Operators:");
            for (int i = 0;i<operators.size();i++) {
                operators.get(i).displayInfo();
            }
            System.out.println("Input the Operator Number of an Active Operator");
            opno = input.nextLine();
            for (int i = 0;i<operators.size();i++) {
                if (opno.equals(operators.get(i).getOpno())) {
                    validity = true;
                    break;
                }
            }
            if (!validity)System.out.println("Invalid input, please try again.");
        } while (validity == false);
        

        // TODO: Error handle duplicate plateno
        System.out.println("Input Registration Plate: ");
        String plateno = input.nextLine();

        // TODO: Ensure that fleet number is not duplicated in the same operator
        System.out.println("Input Fleet Number: ");
        String fleetno = input.nextLine();

        int bustype = 1;
        boolean run = true;
        while (run) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Seated ");
            System.out.println("[2] Sleeper ");
            System.out.println("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: bustype = choice; run = false; break;
                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        // Alternate tables
        double info1 = 0.0, info2 = 0.0;
        if (bustype == 1) {
            System.out.println("Input Seat Pitch (cm): ");
            info1 = Double.parseDouble(input.nextLine());

            System.out.println("Input Maximum recline angle (degrees): ");
            info2 = Double.parseDouble(input.nextLine());
        }

        if (bustype == 2) {
            System.out.println("Input Berth Length (cm): ");
            info1 = Double.parseDouble(input.nextLine());

            System.out.println("Input Berth Width (degrees): ");
            info2 = Double.parseDouble(input.nextLine());
        }

        System.out.println("Input capacity: ");
        int capacity = Integer.parseInt(input.nextLine());

        int busstat = 1;
        validity = false;
        while (!validity) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Active ");
            System.out.println("[2] Maintenance ");
            System.out.println("[3] Retired ");
            System.out.println("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: case 2: case 3: busstat = choice; validity = true; break;
                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        // Previews output table
        System.out.println("Preview:");
        Buses.displayInfoHeader();
        Buses.previewBusInfo(plateno, opno, fleetno, bustype, capacity, busstat, info1, info2);
        System.out.println("Is this correct? [Y/N]");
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
                    System.out.println("Invalid input! Please try again!");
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
                    String plateno = input.nextLine();
                    buses = BusesDAO.getmatches(plateno, choice);
                    break;

                case 2:

                    String opno = input.nextLine();
                    ArrayList<Operators> operators = OperatorsDAO.getActiveOperators();
                    
                    validity = false;
                    do {
                        Operators.displayInfoHeader();
                        for (int i = 0;i<operators.size();i++) {
                            operators.get(i).displayInfo();
                        }

                        System.out.println("Input the Operator Number of an Active Operator");
                        // Reminder to self: Add self-checking if the opno is valid
                        opno = input.nextLine();
                        for (int i = 0;i<operators.size();i++) {
                            if (opno.equals(operators.get(i).getOpno())) {
                                validity = true;
                                break;
                            }
                        }
                        if (!validity) System.out.println("Invalid input, please try again.");
                    } while (validity == false);
                    buses = BusesDAO.getmatches(opno, choice);
                    break;

                case 3: 
                    String fleetno = input.nextLine();
                    buses = BusesDAO.getmatches(fleetno, choice);
            
                    break;

                case 4: 
                    validity = false;
                    do {
                        System.out.println("[1] Seated ");
                        System.out.println("[2] Sleeper ");
                        System.out.println("[0] Return ");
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

        Buses bus = null;
        int choice;
        do {
            ArrayList<Buses> busList = search();
            if (busList.size() == 0) {
                System.out.println("No buses found!");
                return;
            }
            else {
                Buses.displayInfoHeader();
                for (int i = 0;i<busList.size();i++) {
                    busList.get(i).displayBusInfo();
                }
                System.out.println("Input the plateno of the bus you want to edit:");
                select = input.nextLine();
                for (int i = 0;i<busList.size();i++) {
                    if (select.equals(busList.get(i).getPlateno())) {
                        bus = busList.get(i);
                        break;
                    }
                }
                // if we have a bus, continue
                if (bus != null) {
                    validity = true;
                }
                else {
                    System.out.println("No buses found");
                    while (true) {
                        System.out.print("Try Again (Y/N): ");
                        select = input.nextLine().toUpperCase();
                        if (select.equals("Y")) {
                            return;
                        }
                        else if (select.equals("N"))
                                break;
                        else System.out.println("Invalid input! Please try again.");
                    }
                }
            }
        } while (validity == false);
        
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
        boolean validity = false;
        String select;
        int busSelect;

        Buses bus = null;

        // get Bus to delete
        do {
            ArrayList<Buses> busList = search();
            if (busList.size() == 0) {
                System.out.println("No buses found!");
                return;
            }
            else {
                Buses.displayInfoHeader();
                for (int i = 0;i<busList.size();i++) {
                    System.out.printf("[%02d]",i+1);
                    busList.get(i).displayBusInfo();
                }
                System.out.printf("[%02d] Cancel",0);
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
                            return;
                        else System.out.println("Invalid input! Please try again.");
                    }
                }
            }
        } while (validity == false);
        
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
