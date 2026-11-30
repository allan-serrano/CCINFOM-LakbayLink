package services;
import models.Passengers;
import dao.PassengersDAO;

import java.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PassengerRecords {
	private static Scanner scan = new Scanner(System.in);
	
	private static final String PASSENGER_FORMAT = "%5s  %8s  %-25s  %-15s  %-30s%n";
	private static final String PASSENGER_SINGLE_FORMAT = "%8s  %-25s  %-15s  %-30s%n";
	private static final String PASSENGER_REPORT_FORMAT = "%5s %8s  %-25s  %-15s\n";
	
	public static void displayPassengerHeader() {
	    System.out.printf(PASSENGER_FORMAT,
	            "no.", "passno", "fullname", "phone", "email");
	}
	
	public static void displayPassengerSingleHeader() {
	    System.out.printf(PASSENGER_SINGLE_FORMAT,
	            "passno", "fullname", "phone", "email");
	}
	
	public static void displayPassenger(Passengers passenger, int ctr) {
	    String email = passenger.getEmail();

	    if (email == null) {
	        email = "N/A";
	    }

	    System.out.printf(PASSENGER_FORMAT,
	            "[" + ctr + "]",
	            passenger.getPassno(),
	            passenger.getFullname(),
	            passenger.getPhone(),
	            email);
	}
	
	public static void displayPassengerSingle(Passengers passenger) {
		String email = passenger.getEmail();

	    if (email == null) {
	        email = "N/A";
	    }
	    displayPassengerSingleHeader();
		System.out.printf(PASSENGER_SINGLE_FORMAT,
	            passenger.getPassno(),
	            passenger.getFullname(),
	            passenger.getPhone(),
	            email);
	}
	
	public static void displayReportHeader() {
		System.out.printf(PASSENGER_REPORT_FORMAT,
	            "no.", "passno", "fullname", "booking_count");
	}
	
	public static void displayReportPassenger(Passengers passenger, int ctr) {
		System.out.printf(PASSENGER_REPORT_FORMAT,
	            "[" + ctr + "]",
	            passenger.getPassno(),
	            passenger.getFullname(),
	            passenger.getBookingCount());
	}
	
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
	
	public static void recordsMenu() throws SQLException{
		while(true) {
			// set connections related to the module
			PassengersDAO.setConnection();
			System.out.println("\n================="
							+ "\nPASSENGER RECORDS"
							+ "\n================="
							+ "\n\n[1] Registration"
							+ "\n[2] Update"
							+ "\n[3] Search"
							+ "\n[4] Delete"
							+ "\n[5] Passenger Bookings"
							+ "\n[6] Go Back");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 6) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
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
					case 5:
						passenger_bookings();
						break;
					case 6:
						break;
				}
			} catch (NullPointerException e) {
				System.out.println("\n" + e.getMessage());
			}
			
			if(choice != 6) {
				String goback;
				boolean quit = false;
				while(true) {
					System.out.print("\nReturn to Passenger Records?[Y/N]: ");
					try {
						goback = scan.nextLine().trim().toUpperCase();
						
						if(!getChoice(goback)) quit = true;
						break;
					} catch(IllegalArgumentException e) {
						System.out.print("\n" + e.getMessage() + "\n");
					}
				}
				
				if (quit) break;
			}
			else break;
		}
	}
	
	public static void registration() throws SQLException{		
			System.out.println("\n============"
					+ "\nREGISTRATION"
					+ "\n============\n");
			
			// get name
			System.out.print("Last Name: ");
			String name = scan.nextLine();
			
			System.out.print("First Name: ");
			name = scan.nextLine() + " " + name;
			
			// get number
			System.out.print("Phone Number: ");
			String phone = scan.nextLine();
			
			// get email
			String hasEmail;
			String email = null;
			
			while(true) {
				System.out.print("Do you want to add an Email?[Y/N]: ");
				try {
					hasEmail = scan.nextLine().trim().toUpperCase();
					
					if(getChoice(hasEmail)) {
						System.out.print("Email: ");
						email = scan.nextLine();
					}
					break;
				} catch(IllegalArgumentException e) {
					System.out.println("\n"+e.getMessage()+"\n");
				}
			}
			
			String id = PassengersDAO.generateID();
			int inserted = PassengersDAO.insert(name, id, phone, email);
			
			if(inserted > 0) System.out.println("\nSuccessfully Registered!");
	}
	
	// TODO: cover case where there is a number format exception for choosing match.
	public static Passengers search() throws SQLException, NullPointerException{
		System.out.println("\n======"
						+"\nSEARCH"
						+"\n======");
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
			} catch(NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
			catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage());
			}
		}
			
		// get passno/name/phone no.
		System.out.print("Input: ");
		ArrayList<Passengers> passengers = PassengersDAO.getMatches(scan.nextLine(), choice);
			
		// print matches
		int ctr = 1;
		
		if(passengers.isEmpty()) {
			throw new NullPointerException("[!] List cannot be generated as there are no records that match the inputs.");
        }
		
		System.out.println("\n======="
					+"\nMATCHES"
					+"\n=======\n");
		displayPassengerHeader();
		for (Passengers passenger : passengers) {
			displayPassenger(passenger, ctr);
			ctr++;
		}
		System.out.println("  [0]  NO MATCH");
		
		System.out.print("\nEnter the index of your correct match: ");
		int index = Integer.parseInt(scan.nextLine());
		
		if(index == 0) throw new NullPointerException("[!] No matching record was found.");
		
		// display one record of passenger
		Passengers passenger = passengers.get(index - 1);
		
		System.out.println("\nPassenger Details\n");
		displayPassengerSingle(passenger);
		return passenger;
	}
	
	public static void update() throws SQLException, NullPointerException{
		System.out.println("\n======"
					+"\nUPDATE"
					+"\n======");
		
		Passengers passenger = null;
		
		// if no passenger was found, ask the user for another input
		// or give the option to leave.
		searchLoop:
		while(true) {
			try {
				passenger = search();
				break;
			} catch(NullPointerException NP) {
				// get choice
				while(true) {
					try {
						System.out.print(NP.getMessage() + " Try again? [Y/N]: ");
						String choice = scan.nextLine().toUpperCase();
						
						if(!getChoice(choice)) break searchLoop;
						break;
					} catch(IllegalArgumentException e) {
						System.out.println("\n"+e.getMessage()+"\n");
					}
				}
			} catch(SQLException e) {
				throw e;
			}
		}
		
		if (passenger == null) throw new NullPointerException("[!] No matching record was found.");
		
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
			} catch(NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage());
			}
		}
		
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
	    System.out.println("\n======"
	                + "\nDELETE"
	                + "\n======");

	    Passengers passenger = null;

	    // if no passenger was found, ask the user for another input
	    // or give the option to leave.
	    searchLoop:
	    while (true) {
	        try {
	            passenger = search();
	            break;
	        } catch (NullPointerException NP) {
	            // get choice
	            while (true) {
	                try {
	                    System.out.print(NP.getMessage() + " Try again? [Y/N]: ");
	                    String choice = scan.nextLine().toUpperCase();

	                    if (!getChoice(choice)) break searchLoop;
	                    break;
	                } catch (IllegalArgumentException e) {
	                    System.out.println("\n" + e.getMessage() + "\n");
	                }
	            }
	        }
	    }

	    if (passenger == null) throw new NullPointerException("[!] No matching record was found.");

	    while (true) {
	        try {
	            System.out.print("Are you sure you want to delete this record? [Y/N]: ");
	            String choice = scan.nextLine().toUpperCase();

	            if (getChoice(choice)) {
	                PassengersDAO.deletion(passenger.getPassno());
	                System.out.println("\nSuccessfully deleted!");
	            }
	            break;
	        } catch (IllegalArgumentException e) {
	            System.out.println("\n" + e.getMessage() + "\n");
	        } catch (SQLException e) {
	            System.out.println("\n" + e.getMessage());
	            break;
	        }
	    }
	}
	
	public static void passenger_bookings() throws SQLException {
		LocalDate startDate = null;
        LocalDate endDate = null;
        int minThreshold = 0;
        
		System.out.println("\n=========================="
				+ "\nPASSENGER BOOKING ACTIVITY"
				+ "\n=========================="
				+ "\n\nInput specified booking period");
		
		 // Input start date
        while (startDate == null) {
            System.out.print("Enter start date (YYYY-MM-DD): ");
            String input = scan.nextLine();

            try {
                startDate = LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("\n[!] Invalid date. Please use YYYY-MM-DD.\n");
            }
        }
	
        // Input end date
        while (endDate == null) {
            System.out.print("Enter end date (YYYY-MM-DD): ");
            String input = scan.nextLine();

            try {
                LocalDate tempDate = LocalDate.parse(input);

                if (tempDate.isBefore(startDate)) {
                    System.out.println("\n[!] End date cannot be earlier than start date.\n");
                } else {
                    endDate = tempDate;
                }

            } catch (DateTimeParseException e) {
                System.out.println("\n[!] Invalid date. Please use YYYY-MM-DD.\n");
            }
        }
        
        
        while(true) {
        	System.out.print("Enter minimum booking count threshold: ");
        	try {
        		String input = scan.nextLine();
        		
        		if(input.isEmpty()) minThreshold = 0;
        		else Integer.parseInt(scan.nextLine());
        		
        		if (minThreshold < 0) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
        		break;
        	} catch(NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.\n");
			}catch (IllegalArgumentException e) {
        		System.out.println("\n" + e.getMessage() + "\n");
        	}
        }
        System.out.println("\nSelected Reporting Period"
        					+ "\nStart Date: " + startDate
        					+ "\nEnd Date: " + endDate
        					+ "\nMinimum Threshold: " + minThreshold);
        System.out.println();
        
        ArrayList<Passengers> passengers = PassengersDAO.retrieveReport1(startDate, endDate, minThreshold);
	
        if(passengers.isEmpty()) {
        	System.out.println("\n[!] Report cannot be generated as there are no records that match the inputs.");
        }
        else {
        	int ctr = 0;
            displayReportHeader();
            for(Passengers passenger : passengers) {
            	displayReportPassenger(passenger, ctr);
            	ctr++;
            }
        }
	}
}
