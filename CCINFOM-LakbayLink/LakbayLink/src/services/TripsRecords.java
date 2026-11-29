package services;

import models.Trips;
import database.DBConnection;
import java.util.*;
import java.sql.*;
import java.time.*;
import java.math.*;



public class TripsRecords {
    private static Scanner input = new Scanner(System.in);
    private static Connection connect = null;
    
    
    public TripsRecords(){
        
    }
    
    public static void TripsRecord() throws SQLException{
        boolean act = true;
        while(act){
            System.out.println("=====Trips Records=====");
            System.out.println("""
               
                           [1] Register""");
            System.out.println("[2] Read/Search");
            System.out.println("[3] Update");
            System.out.println("[4] Delete");
            System.out.println("[0] Close");
        
            int dec = Integer.parseInt(input.nextLine());        
            switch(dec){
            
            case 1 -> create();
            case 2 -> read();
            case 3 -> Update();
            case 4 -> delete();
            case 0 -> act = false;
            default -> system.out.println("Invalid input, try again D:");
        }
    }
    }
    
        public void createTrip(){}
        public void searchTrip(){}
        public void updateTrip(){}
        public void deleteTrip(){}
        
        //The bus ,must also belong to the same operator, layout, and accomdate every reserved seat number
        public void reassignTripBus(){}
        
        
        public void generateReport(){}
        
    
    
}
