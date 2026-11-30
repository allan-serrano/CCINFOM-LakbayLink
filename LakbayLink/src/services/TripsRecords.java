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
        
        int dec = input.nextLine();        
        switch(dec){
            
            case 1 -> create();
            case 2 -> read();
            case 3 -> Update();
            case 4 -> delete();
            case 0 -> act = false;
            default -> systen.out.println("Invalid input, try again D:");
        }
        
        
        
   } 
    
    

    
    
    
}
}
