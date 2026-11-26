package services;
import database.DBConnection;
import models.*;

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
            System.out.println("[1] Insert Record");
            System.out.println("[2] Search Records");
            System.out.println("[3] Update Record");
            System.out.println("[4] Delete Record");
            int choice = Integer.parseInt(input.nextLine());

            switch (choice) {
                case 1: 
                    register();
                    break;
                case 2: 
                    search();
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

        String sql = "SELECT * FROM operators WHERE opstat = 'Active'";
        PreparedStatement a = connect.prepareStatement(sql);
        ResultSet activeOperators = a.executeQuery();

        System.out.println("Active Operators:");
        System.out.printf("%-10s | %-40s | %-20s | %s-10", "opno", "operator name", "phone", "status\n");

        ArrayList<Operators> operators = new ArrayList<Operators>();
        String opno = input.nextLine();
        validity = false;
        do {
            while (activeOperators.next()) {
                opno = activeOperators.getString("opno");
                String opname = activeOperators.getString("opname");
                String phone = activeOperators.getString("phone");
                String opstat = activeOperators.getString("opstat");

                operators.add(new Operators(opno,opname,phone,opstat));

                System.out.printf("%-10s | %-40s | %-20s | %s-10\n", opno, opname, phone, opstat);
            }

            System.out.println("Input the Operator Number of an Active Operator");
            // Reminder to self: Add self-checking if the opno is valid
            opno = input.nextLine();
            for (Operators op : operators) {
                if (opno.equals(op.getOpno())) {
                    validity = true;
                    break;
                }
            }
            System.out.println("Invalid input, please try again.");
        } while (validity == false);
        


        System.out.println("Input Registration Plate: ");
        String plateno = input.nextLine();

        System.out.println("Input Fleet Number: ");
        String fleetno = input.nextLine();

        
        String bustype = "Seated";
        boolean run = true;
        while (run) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Seated ");
            System.out.println("[2] Sleeper ");
            System.out.println("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: bustype = "Seated"; run = false; break;
                case 2: bustype = "Sleeper"; run = false; break;
                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        double pitchcm = 0.0;
        double recldeg = 0.0;
        if (bustype == "Seated") {
            System.out.println("Input Seat Pitch (cm): ");
            pitchcm = Double.parseDouble(input.nextLine());

            System.out.println("Input Maximum recline angle (degrees): ");
            recldeg = Double.parseDouble(input.nextLine());
        }

        double berthlen = 0.0;
        double berthwid = 0.0;
        if (bustype == "Sleeper") {
            System.out.println("Input Berth Length (cm): ");
            berthlen = Double.parseDouble(input.nextLine());

            System.out.println("Input Berth Width (degrees): ");
            berthwid = Double.parseDouble(input.nextLine());
        }

        System.out.println("Input capacity: ");
        int capacity = Integer.parseInt(input.nextLine());

        String busstat = "Maintenance";
        run = true;
        while (run) {
            System.out.println("Bus Types: ");
            System.out.println("[1] Active ");
            System.out.println("[2] Maintenance ");
            System.out.println("[3] Retired ");
            System.out.println("Input Bus Type: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: busstat = "Active"; run = false; break;
                case 2: busstat = "Maintenance"; run = false; break;
                case 3: busstat = "Retired"; run = false; break;
                default:
                    System.out.println("Invalid input, please try again.");
            }
        }
        


        sql = "INSERT INTO buses(plateno, opno, fleetno, bustype, capacity, busstat) VALUES (?, ?, ?, ?, ?, ?)";

        a = connect.prepareStatement(sql);
            a.setString(0,plateno);
            a.setString(1,opno);
            a.setString(2,fleetno);
            a.setString(3,bustype);
            a.setInt(4,capacity);
            a.setString(5,busstat);

        int inserted = a.executeUpdate();
		a.close();

        if (inserted > 0) {
            System.out.println("Inserted Bus Info Successfully");
        }

        // SQL Seated
        if (bustype == "Seated") {
            sql = "INSERT INTO seated(plateno, pitchcm, recldeg) VALUES (?,?,?)";

            a = connect.prepareStatement(sql);
                a.setString(0,plateno);
                a.setDouble(1,pitchcm);
                a.setDouble(2,recldeg);

            inserted = a.executeUpdate();
            a.close();

            if (inserted > 0) {
                System.out.println("Inserted Seated Info Successfully");
            }

        }

        // SQL Seated
        if (bustype == "Sleeper") {
            sql = "INSERT INTO sleeper(plateno, berthlen, berthwid) VALUES (?,?,?)";

            a = connect.prepareStatement(sql);
                a.setString(0,plateno);
                a.setDouble(1,berthlen);
                a.setDouble(2,berthwid);

            inserted = a.executeUpdate();
            a.close();

            if (inserted > 0) {
                System.out.println("Inserted Sleeper Info Successfully");
            }
        }

        



    }

    // search func
        // Search via plate, 
        // Search via operator, 
        // Search via fleet number, 
        // Search via category,
        // Search via availability status

    private static void search() throws SQLException {
        connect = DBConnection.getConnection();
        PreparedStatement statement;
        String sql;
        boolean validity;
        boolean goback = false;

        boolean run = true;
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            System.out.println("Search Buses via: ");
            System.out.println("[1] Plate Number ");
            System.out.println("[2] Operator ");
            System.out.println("[3] Fleet Number ");
            System.out.println("[4] Category ");
            System.out.println("[5] Availability Status ");
            System.out.println("[6] Exit Search Menu ");
            System.out.println("Input choice: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 1: 
                    String plateno = input.nextLine();
                
                    sql = "SELECT * FROM buses WHERE plateno = ?"; 
                    
                    statement = connect.prepareStatement(sql);
                    statement.setString(1,plateno);
                    break;


                case 2: 
                    sql = "SELECT * FROM operators WHERE opstat = 'Active'";
                    PreparedStatement a = connect.prepareStatement(sql);
                    ResultSet activeOperators = a.executeQuery();

                    String opno = input.nextLine();
                    ArrayList<Operators> operators = new ArrayList<Operators>();
                    
                    validity = false;
                    do {
                        while (activeOperators.next()) {
                            opno = activeOperators.getString("opno");
                            String opname = activeOperators.getString("opname");
                            String phone = activeOperators.getString("phone");
                            String opstat = activeOperators.getString("opstat");

                            operators.add(new Operators(opno,opname,phone,opstat));

                            System.out.printf("%-10s | %-40s | %-20s | %s-10\n", opno, opname, phone, opstat);
                        }

                        System.out.println("Input the Operator Number of an Active Operator");
                        // Reminder to self: Add self-checking if the opno is valid
                        opno = input.nextLine();
                        for (Operators op : operators) {
                            if (opno.equals(op.getOpno())) {
                                validity = true;
                                break;
                            }
                        }
                        System.out.println("Invalid input, please try again.");
                    } while (validity == false);

                    sql = "SELECT * FROM buses WHERE opno = ?"; 

                    statement = connect.prepareStatement(sql);
                    statement.setString(1,opno);
                    break;

                case 3: 
                    String fleetno = input.nextLine();
                
                    sql = "SELECT * FROM buses WHERE fleetno = ?"; 
                    
                    statement = connect.prepareStatement(sql);
                    statement.setString(1,fleetno);
                    break;

                case 4: 
                    validity = false;
                    sql = "SELECT * FROM buses b JOIN ? s ON b.plateno = s.plateno";
                    statement = connect.prepareStatement(sql);
                    do {
                        System.out.println("[1] Seated ");
                        System.out.println("[2] Sleeper ");
                        System.out.println("[3] Return ");
                        int option = Integer.parseInt(input.nextLine());
                        switch (option) {
                            case 1:
                                statement.setString(1, "seated");
                                validity = true;
                                break;
                            case 2:
                               statement.setString(1, "sleeper");
                                validity = true;
                                break;
                            case 3:
                                goback = true;
                                validity = true;
                                break; 
                            default:
                                System.out.println("Invalid input, please try again.");
                        }
                    } while (validity == false);
                    
                    if (goback) {
                        goback = false;
                        break;
                    }
                    break;

                case 5:
                    validity = false;
                    sql = "SELECT * FROM buses WHERE busstat = ?";
                    statement = connect.prepareStatement(sql);
                    do {
                        System.out.println("[1] Active ");
                        System.out.println("[2] Maintenance ");
                        System.out.println("[3] Retired ");
                        System.out.println("[4] Return ");
                        int option = Integer.parseInt(input.nextLine());
                        sql = "SELECT * FROM buses WHERE busstat = ?";
                        switch (option) {
                            case 1:
                                statement.setString(1, "Active");
                                validity = true;
                                break;
                            case 2:
                                statement.setString(1, "Maintenance");
                                validity = true;
                                break;
                            case 3:
                                statement.setString(1, "Retired");
                                validity = true;
                                break;
                            case 4:
                                goback = true;
                                validity = true;
                                break; 
                            default:
                                System.out.println("Invalid input, please try again.");
                        }
                    } while (validity == false);
                    
                    if (goback) {
                        goback = false;
                        break;
                    }
                    break;
                case 6:
                    goback = true;
                    break;

                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        

    }

    // update func
    private static void update() throws SQLException {
        connect = DBConnection.getConnection();
        PreparedStatement statement;
        String sql;
        boolean validity;
        boolean goback = false;

        boolean run = true;
        while (run) {
            if (goback) {
                goback = false;
                break;
            }
            System.out.println("Search Buses via: ");
            System.out.println("[1] Plate Number ");
            System.out.println("[2] Operator ");
            System.out.println("[3] Fleet Number ");
            System.out.println("[4] Category ");
            System.out.println("[5] Availability Status ");
            System.out.println("[6] Exit Search Menu ");
            System.out.println("Input choice: ");
            int choice = Integer.parseInt(input.nextLine());
            switch (choice) {
                case 6:
                    goback = true;
                    break;

                default:
                    System.out.println("Invalid input, please try again.");
            }
        }

        

    }
    
    // delete func
}
