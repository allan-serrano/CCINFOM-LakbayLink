package database;

import services.*;
import java.sql.*;
import java.util.Scanner;

public class Menu {
	public static boolean getChoice(String choice) throws IllegalArgumentException {
		switch(choice) {
		case "Y":
			return true;

		case "N":
	        return false;

		default:
			throw new IllegalArgumentException("[!] Invalid input! Please try again.");
	 }
	}
	
	public static void displayReportsMenu(Scanner scan) throws SQLException{
		while(true) {
			System.out.println("\n======="
								+"\nREPORTS"
								+"\n=======\n");
			
			System.out.println("[1] Passenger Booking Activity"
								+ "\n[2] Fleet Trip Assignment Summary"
								+ "\n[3] Trip Occupancy Summary"
								+ "\n[4] Recorded Collection Summary"
								+ "\n[5] Go Back");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 5) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(NumberFormatException e) {
					System.out.println("\n[!] Invalid input! Please try again.");
				} catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
				}
			}
			
			try {
				switch(choice) {
					case 1:
						PassengerRecords.passenger_bookings();
						break;
					case 2:
						BusesRecord.report2();
						break;
					case 3:
						TripsRecords.tripOccupancyReport();
						break;
					case 4:
						CollectionReport.recordedCollectionSummary();
						break;
					case 5:
						break;
				}
			} catch (SQLException e) {
				throw e;
			}
			
			if(choice == 5) {
				String goback;
				boolean quit = false;
				while(true) {
					System.out.print("\nAre you sure you want to go back? [Y/N]: ");
					try {
						goback = scan.nextLine().trim().toUpperCase();
						
						if(getChoice(goback)) quit = true;
						break;
					} catch(IllegalArgumentException e) {
						System.out.print("\n" + e.getMessage() + "\n");
					}
				}
				
				if (quit) break;
			}
		}
	}
	
	public static void displayMenu(Scanner scan) throws SQLException{
		while(true) {
			System.out.println("\n======================"
								+"\nWelcome to LakbayLink!"
								+"\n======================\n");
			
			System.out.println("[1] Passenger Records"
								+ "\n[2] Fleet Records and Sleeper Checks"
								+ "\n[3] Scheduled Trips"
								+ "\n[4] Bookings and Payment Records"
								+ "\n[5] Reports"
								+ "\n[6] Quit");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 6) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(NumberFormatException e) {
					System.out.println("\n[!] Invalid input! Please try again.");
				}
				catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
				}
			}
			
			try {
				switch(choice) {
					case 1:
						PassengerRecords.recordsMenu();
						break;
					case 2:
						BusesRecord.busRecord();
						break;
					case 3:
						TripsRecords.TripsMenu();
						break;
					case 4:
						BookingService.bookingsMenu();
						break;
					case 5:
						displayReportsMenu(scan);
						break;
					case 6:
						break;
				}
			} catch (SQLException e) {
				throw e;
			}
			
			if(choice == 6) {
				String goback;
				boolean quit = false;
				while(true) {
					System.out.print("\nAre you sure you want to quit? [Y/N]: ");
					try {
						goback = scan.nextLine().trim().toUpperCase();
						
						if(getChoice(goback)) quit = true;
						break;
					} catch(IllegalArgumentException e) {
						System.out.print("\n" + e.getMessage() + "\n");
					}
				}
				
				if (quit) break;
			}
		}
	}
}
