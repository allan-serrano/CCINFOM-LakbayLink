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
            System.out.println("[1] Create Record");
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
                case 3:
                    update();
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
        String opno;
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
        

        // TODO: Error handle duplicate plateno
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
        if (bustype.equals("Seated")) {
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
        if (bustype.equals("Sleeper")) {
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

    private static ArrayList<Buses> search() throws SQLException {
        connect = DBConnection.getConnection();
        ArrayList<Buses> buses = new ArrayList<Buses>();
        PreparedStatement statement = connect.prepareStatement("SELECT * FROM buses");
        String sql;
        boolean validity = false;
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
                
                    sql = "SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE plateno = ?"; 
                    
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

                    sql = "SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE opno = ?"; 

                    statement = connect.prepareStatement(sql);
                    statement.setString(1,opno);
                    break;

                case 3: 
                    String fleetno = input.nextLine();
                
                    sql = "SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE fleetno = ?"; 
                    
                    statement = connect.prepareStatement(sql);
                    statement.setString(1,fleetno);
                    break;

                case 4: 
                    validity = false;
                    sql = "SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE bustype = ?";
                    statement = connect.prepareStatement(sql);
                    do {
                        System.out.println("[1] Seated ");
                        System.out.println("[2] Sleeper ");
                        System.out.println("[3] Return ");
                        int option = Integer.parseInt(input.nextLine());
                        switch (option) {
                            case 1:
                                statement.setString(1, "Seated");
                                validity = true;
                                break;
                            case 2:
                               statement.setString(1, "Sleeper");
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
        if (goback) {
            goback = false;
            return null;
        }

        ResultSet busesList = statement.executeQuery();
        int selection = 0;
        System.out.printf("%-10s | %-10s | %-10s | %s-10 | %s-5 | %s-10 |%s-8|%s-8|%s-8|%s-8| \n", "plateno", "opno", "fleetno", "Type", "cap", "busstat", "pitchcm", "recldeg", "berthlen", "berthwid");

        // get all the buses' info
        do {
            while (busesList.next()) {
                String plateno = busesList.getString("plateno");
                String opno = busesList.getString("opno");
                String fleetno = busesList.getString("fleetno");
                String bustype = busesList.getString("bustype");
                int capacity = busesList.getInt("capacity");
                String busstat = busesList.getString("busstat");
                double pitchcm = busesList.getDouble("pitchcm");
                if (busesList.wasNull()) {
                    selection = 1;
                }
                double recldeg = busesList.getDouble("recldeg");
                if (busesList.wasNull()) {
                    selection = 1;
                }
                double berthlen = busesList.getDouble("berthlen");
                if (busesList.wasNull()) {
                    selection = 0;
                }
                double berthwid = busesList.getDouble("berthwid");
                if (busesList.wasNull()) {
                    selection = 0;
                }
                double info1;
                double info2;

                switch (selection) {
                    default:
                    case 1: info1 = pitchcm; info2 = recldeg; break;
                    case 2: info1 = berthlen; info2 = berthwid; break;
                }
                
                Buses busInfo = new Buses(plateno,opno,fleetno,bustype,capacity,busstat,info1,info2);

                buses.add(busInfo);

                busInfo.displayBusInfo();
            }
            
        } while (validity == false);
        statement.close();
        return buses;
    }

    // update func
    private static void update() throws SQLException {
        connect = DBConnection.getConnection();
        PreparedStatement statement;
        String sql;
        boolean validity = false;
        boolean goback = false;
        String select;

        Buses bus = null;
        int choice;
        do {
            ArrayList<Buses> busList = search();
            if (busList.size() == 0) {

            }
            else {
                busList.get(0).displayInfoHeader();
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
            bus.displayInfoHeader();
            bus.displayBusInfo();
            System.out.println("Update: ");
            System.out.println("[1] Operator ");
            System.out.println("[2] Fleet Number ");
            System.out.println("[3] Category ");
            System.out.println("[4] Capacity ");
            System.out.println("[5] Availability Status ");
            if (bus.getbustype().equals("Seated")) {
                System.out.println("[6] Seat Pitch (cm) ");
                System.out.println("[7] Seat Maximum Recline (degrees) ");
            }
            if (bus.getbustype().equals("Sleeper")) {
                System.out.println("[6] Berth Length (cm) ");
                System.out.println("[7] Berth Width (cm) ");
            }
            System.out.println("[8] Exit Search Menu ");
            System.out.println("Input choice: ");

            choice = Integer.parseInt(input.nextLine());
            search();
            switch (choice) {
                case 1: 
                    sql = "SELECT * FROM operators WHERE opstat = 'Active'";
                    PreparedStatement a = connect.prepareStatement(sql);
                    ResultSet activeOperators = a.executeQuery();
                    System.out.println("Active Operators:");
                    System.out.printf("%-10s | %-40s | %-20s | %s-10", "opno", "operator name", "phone", "status\n");

                    ArrayList<Operators> operators = new ArrayList<Operators>();
                    String opno;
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
                    
                    sql = ("UPDATE buses SET opno = ? WHERE plateno = ?;");

                    break;
                case 2: 
                    break;
                case 3: 
                    break;
                case 4: 
                    break;
                case 5: 
                    break;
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
