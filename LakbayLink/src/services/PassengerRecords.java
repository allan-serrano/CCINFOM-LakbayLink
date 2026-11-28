package services;
import models.Passengers;
import dao.PassengersDAO;

import java.util.*;
import java.sql.*;

public class PassengerRecords {
	private static Scanner scan = new Scanner(System.in);
	
	public static void recordsMenu() throws SQLException{
		while(true) {
			// set connections related to the module
			PassengersDAO.setConnection();
			
			System.out.println("\n========Passenger Records========"
							+ "\n\n[1] Registration"
							+ "\n[2] Update"
							+ "\n[3] Search"
							+ "\n[4] Delete"
							+ "\n[5] Go Back");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 4) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(IllegalArgumentException e) {
						System.out.println(e.getMessage());
				}
			}
			
			try {
				switch(choice) {
					case 1:
						registration();
						break;
					case 2:
						update();
						break;
					case 3:
						search();
						break;
					case 4:
						delete();
						break;
				}
			} catch (NullPointerException e) {
				System.out.println("\n" + e.getMessage());
			}
			
			if(choice != 5) {
				System.out.print("\nReturn to Passenger Records?[Y/N]: ");
				String goback;
				boolean quit = false;
				while(true) {
					try {
						goback = scan.nextLine();
						
						switch(goback.trim().toUpperCase()) {
							case "Y": 
								break;
							case "N":
								quit = true;
								break;
							default:
								throw new IllegalArgumentException("[!] Invalid input! Please try again: ");
						}
						
						break;
					} catch(IllegalArgumentException e) {
						System.out.print(e.getMessage());
					}
				}
				
				if (quit) break;
			}
			else break;
		}
	}
	
	public static void displayPassenger(Passengers passenger) {
		// check if record has a email
		boolean hasEmail = true;
		try {
			passenger.getEmail();
		} catch (Exception e) {
			hasEmail = false;
		}
				
		// display passenger record
		System.out.print("Passno: " + passenger.getPassno()
							+", Name: " + passenger.getFullname()
							+", Phone: " + passenger.getPhone());
		if (hasEmail && passenger.getEmail() == null) System.out.print(", Email: N/A");
		else if (hasEmail) System.out.print(", Email: " + passenger.getEmail());
		System.out.println();
	}
	
	public static void registration() throws SQLException{		
			System.out.println("\n========REGISTRATION========\n");
			
			// get name
			System.out.print("Last Name: ");
			String name = scan.nextLine();
			
			System.out.print("First Name: ");
			name = scan.nextLine() + " " + name;
			
			// get number
			System.out.print("Phone Number: ");
			String phone = scan.nextLine();
			
			// get email
			System.out.print("Do you want to add an Email?[Y/N]: ");
			String hasEmail;
			String email = null;
			
			while(true) {
				try {
					hasEmail = scan.nextLine();
					
					switch(hasEmail.trim().toUpperCase()) {
						case "Y": 
							System.out.print("Email: ");
							email = scan.nextLine();
							break;
						case "N":
							break;
						default:
							throw new IllegalArgumentException("\n[!] Invalid input! Please try again.");
					}
					
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			String id = PassengersDAO.generateID();
			int inserted = PassengersDAO.insert(name, id, phone, email);
			
			if(inserted > 0) System.out.println("\nSuccessfully Registered!");
	}
	
	// TODO: cover case where there is a number format exception for choosing match.
	public static Passengers search() throws SQLException, NullPointerException{
		System.out.println("\n========SEARCH========");
		System.out.println("\nSearch By:");
		System.out.println("[1] - Passenger Number"
								+ "\n[2] - Name"
								+ "\n[3] - Telephone Number");
			
		int choice;
			
		// input error control
		while(true) {
			try {
				System.out.print("\nChoice: ");
				String input = scan.nextLine();
				choice = Integer.parseInt(input);
					
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}
			
		// get passno/name/phone no.
		System.out.print("Input: ");
		ArrayList<Passengers> passengers = PassengersDAO.getMatches(scan.nextLine(), choice);
			
		// print matches
		int ctr = 1;
		
		System.out.println("\n========MATCHES========\n");
		System.out.println("[0] NO MATCH");
		for (Passengers passenger : passengers) {
				
			System.out.print("[" + ctr + "] ");
			displayPassenger(passenger);
			ctr++;
		}
		
		System.out.print("\nEnter the index of your correct match: ");
		int index = Integer.parseInt(scan.nextLine());
		
		// TODO: ADD CASE FOR WHEN THERE IS NO MATCH
		if(index == 0) throw new NullPointerException("[!] No matching record was Found.");
		return passengers.get(index - 1);
	}
	
	public static void update() throws SQLException, NullPointerException{
		System.out.println("\n========UPDATE========");
		
		Passengers passenger = null;
		
		// if no passenger was found, ask the user for another input
		// or give the option to leave.
		searchLoop:
		while(true) {
			try {
				passenger = search();
				break;
			} catch(NullPointerException NP) {
				System.out.println(NP.getMessage() + " Try again? [Y/N]");
				
				boolean validChoice = false;

				while (!validChoice) {
					System.out.print("Choice: ");
				    String choice = scan.nextLine().toUpperCase();

				    switch(choice) {
				        case "Y":
				            validChoice = true;
				            break;

				        case "N":
				            validChoice = true;
				            break searchLoop;

				        default:
				            System.out.println("[!] Invalid input! Please try again.");
				    }
				}
				
			// TODO: UPDATE THIS ERROR HANDLING
			} catch(SQLException e) {
				throw e;
			}
		}
		
		if (passenger == null) throw new NullPointerException("[!] No matching record was found.");
		
		
		displayPassenger(passenger);
		
		System.out.println("\nEdit:");
		System.out.println("[1] - Name"
						+ "\n[2] - Telephone Number"
						+ "\n[3] - Email");
		
		int choice = 0;
		// input error control
		while(true) {
			try {
				System.out.print("\nChoice: ");
				String input = scan.nextLine();
				choice = Integer.parseInt(input);
							
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}
		
		displayPassenger(passenger);
		String new_input = null;
		
		switch(choice) {
			case 1: 
				System.out.print("Last Name: ");
				new_input = scan.nextLine();
				
				System.out.print("First Name: ");
				new_input = scan.nextLine() + " " + new_input;
				break;
			case 2:
				System.out.print("New Phone: ");
				new_input = scan.nextLine();
				break;
			case 3:
				System.out.print("New Email: ");
				new_input = scan.nextLine();
				break;
		}
		
		PassengersDAO.updatePassenger(new_input, passenger.getPassno(), choice);
		System.out.println("\nSuccessfully edited!");
	}
	
	public static void delete() throws SQLException, NullPointerException {
		System.out.println("\n========DELETE========");
		
		Passengers passenger = null;
		
		// if no passenger was found, ask the user for another input
		// or give the option to leave.
		searchLoop:
		while(true) {
			try {
				passenger = search();
				break;
			} catch(NullPointerException NP) {
				System.out.println(NP.getMessage() + " Try again? [Y/N]");
				
				boolean validChoice = false;

				while (!validChoice) {
					System.out.print("Choice: ");
				    String choice = scan.nextLine().toUpperCase();

				    switch(choice) {
				        case "Y":
				            validChoice = true;
				            break;

				        case "N":
				            validChoice = true;
				            break searchLoop;

				        default:
				            System.out.println("[!] Invalid input! Please try again.");
				    }
				}
				
			// TODO: UPDATE THIS ERROR HANDLING
			} catch(SQLException e) {
				throw e;
			}
		}
			
		if (passenger == null) throw new NullPointerException("[!] No matching record was found.");
		
		System.out.println("");
		displayPassenger(passenger);
			
		choiceLoop:
		while(true) {
			try {
				System.out.print("Are you sure you want to delete this record? [Y/N]: ");
				String choice = scan.nextLine().toUpperCase();

				switch(choice) {
					case "Y":
						PassengersDAO.deletion(passenger.getPassno());
						System.out.println("\nSuccessfully deleted!");
						break;

					case "N":
				        break choiceLoop;

					default:
						throw new IllegalArgumentException("[!] Invalid input! Please try again.");
				 }
				break;
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage() + "\n");
			} catch(SQLException e) {
				System.out.println("\n" + e.getMessage());
				break;
			}
		}
	}
}
