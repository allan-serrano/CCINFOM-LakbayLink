package services;
import models.Passengers;
import dao.PassengersDAO;

import java.util.*;
import java.sql.*;
<<<<<<< HEAD
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
=======
>>>>>>> Arc3

public class PassengerRecords {
	private static Scanner scan = new Scanner(System.in);
	
<<<<<<< HEAD
	private static final String PASSENGER_FORMAT = "%-11s  %-15s  %-26s  %-22s  %-30s%n";
	private static final String PASSENGER_SINGLE_FORMAT = "%-15s  %-26s  %-22s  %-30s%n";
	private static final String PASSENGER_REPORT_FORMAT = "%-11s  %-15s  %-26s  %-23s%n";
	
	public static void displayPassengerHeader() {
	    System.out.printf(PASSENGER_FORMAT,
	            "Index No.", "Passenger No.", "Full Name", "Phone Number", "Email");
	}
	
	public static void displayPassengerSingleHeader() {
	    System.out.printf(PASSENGER_SINGLE_FORMAT,
	            "Passenger No.", "Full Name", "Phone Number", "Email");
	}
	
	public static void displayReportHeader() {
		System.out.printf(PASSENGER_REPORT_FORMAT,
	            "Index No.", "Passenger No.", "Full Name", "Booking Count");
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
	
	public static void displayReportPassenger(Passengers passenger, int ctr) {
		System.out.printf(PASSENGER_REPORT_FORMAT,
	            "[" + ctr + "]",
	            passenger.getPassno(),
	            passenger.getFullname(),
	            passenger.getBookingCount());
=======
	public static void recordsMenu() throws SQLException{
		while(true) {
			// set connections related to the module
			PassengersDAO.setConnection();
			
			System.out.println("\n========Passenger Records========"
							+ "\n\n[1] Registration"
							+ "\n[2] Update"
							+ "\n[3] Search"
							+ "\n[4] Go Back");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 4) throw new IllegalArgumentException("Invalid input! Please try again.");
						break;
				} catch(IllegalArgumentException e) {
						System.out.println(e.getMessage());
				}
			}
			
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
			}
			
			if(choice != 4) {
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
								throw new IllegalArgumentException("Invalid input! Please try again: ");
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
>>>>>>> Arc3
	}
	
	public static boolean getChoice(String choice) throws IllegalArgumentException {
		switch(choice.trim()) {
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
				}
				catch(IllegalArgumentException e) {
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
						mainSearch();
						break;
					case 4:
						delete();
						break;
					case 5:
						break;
				}
			} catch (NullPointerException e) {
				System.out.println("\n" + e.getMessage());
			}
			
			if(choice != 5) {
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
	
	public static String getNameInput() {
		String name;
		while(true) {
			try {
				System.out.print("Last Name: ");
				name = scan.nextLine().trim();
				
				if(name.isEmpty()) throw new IllegalArgumentException("[!] Field cannot be empty.");
				if(name.matches(".*\\d.*")) throw new IllegalArgumentException("[!] Field cannot have numbers.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage() + "\n");
			}
		}
		
		while(true) {
			try {
				System.out.print("First Name: ");
				String temp  = scan.nextLine().trim();
							
				if(temp.isEmpty()) throw new IllegalArgumentException("[!] Field cannot be empty.");
				if(temp.matches(".*\\d.*")) throw new IllegalArgumentException("[!] Field cannot have numbers.");
				
				name =  temp + " " + name;
				break;
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage() + "\n");
			}
		}
		
		return name;
	}
	
	public static String getPhoneInput() {
		String phone;
		while(true) {
			try {
				System.out.print("Phone Number [09XXXXXXXXX]: ");
				phone = scan.nextLine().trim();
							
				if(phone.isEmpty()) throw new IllegalArgumentException("[!] Field cannot be empty.");
				if(!phone.matches("09\\d{9}")) throw new IllegalArgumentException("[!] Invalid phone number format.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage() + "\n");
			}
		}
		
		return phone;
	}
	
	public static String getEmailInput() {
		String email;
		while(true) {
			try {
				System.out.print("Email: ");
				email = scan.nextLine().trim();
							
				if(email.isEmpty()) throw new IllegalArgumentException("[!] Field cannot be empty.");
				if(!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) throw new IllegalArgumentException("[!] Invalid email address format.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage() + "\n");
			}
		}
		
		return email;
	}
	
	public static void registration() throws SQLException{		
			System.out.println("\n========REGISTRATION========\n");
			
			String name;
			String phone;
			
			// get name
			name = getNameInput();
			
			// get number
			phone = getPhoneInput();
			
			// get email
			System.out.print("Do you want to add an Email?[Y/N]: ");
			String hasEmail;
			String email = null;
			
			while(true) {
				try {
					hasEmail = scan.nextLine();
					
<<<<<<< HEAD
					if(getChoice(hasEmail)) {
						
						email = getEmailInput();
=======
					switch(hasEmail.trim().toUpperCase()) {
						case "Y": 
							System.out.print("Email: ");
							email = scan.nextLine();
							break;
						case "N":
							break;
						default:
							throw new IllegalArgumentException("\nInvalid input! Please try again.");
>>>>>>> Arc3
					}
					
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			String id = PassengersDAO.generateID();
			int inserted = PassengersDAO.insert(name, id, phone, email);
			
<<<<<<< HEAD
			if(inserted > 0) 
			{
				System.out.println("\nSuccessfully Registered!\n");
				displayPassengerSingle(PassengersDAO.getPassenger(id));
			}
=======
			if(inserted > 0) System.out.println("Successfully Registered!");
>>>>>>> Arc3
	}
	
	public static Passengers search() throws SQLException, NullPointerException{
<<<<<<< HEAD
=======
		System.out.println("\n========SEARCH========");
>>>>>>> Arc3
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
					
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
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
		System.out.println("[0] NO MATCH");
		for (Passengers passenger : passengers) {
				
			System.out.print("[" + ctr + "] ");
			displayPassenger(passenger);
			ctr++;
		}
<<<<<<< HEAD
		System.out.println("[0]          NO MATCH");
=======
>>>>>>> Arc3
		
		int index;
		// input error control
		while(true) {
			try {
				System.out.print("\nEnter the index of your correct match: ");
				index = Integer.parseInt(scan.nextLine());
										
				if (index < 0 || index > passengers.size()) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
					break;
			} catch(NumberFormatException e)  {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
			catch(IllegalArgumentException e) {
					System.out.println("\n" + e.getMessage());
			}
		}
		
		// TODO: ADD CASE FOR WHEN THERE IS NO MATCH
		if(index == 0) throw new NullPointerException("No Passenger was Found.");
		return passengers.get(index - 1);
	}
	
	public static Passengers mainSearch() throws SQLException, NullPointerException{
		System.out.println("\n======"
				+"\nSEARCH"
				+"\n======");
		
		ArrayList<Passengers> passengers = PassengersDAO.getAllPassengers();
		
		if(passengers.isEmpty()) {
			throw new NullPointerException("[!] List cannot be generated as there are no records available.");
        }
		
		int ctr = 1;
		
		displayPassengerHeader();
		for (Passengers passenger : passengers) {
			displayPassenger(passenger, ctr);
			ctr++;
		}
		System.out.println("[0]          NO MATCH");
			
		int choice;
		
		System.out.println("\n[1] - Filter"
				+ "\n[2] - Choose Match");
		
		// input error control
				while(true) {
					try {
						System.out.print("\nChoice: ");
						String input = scan.nextLine();
						choice = Integer.parseInt(input);
							
						if (choice <= 0 || choice > 2) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
					} catch(NumberFormatException e) {
						System.out.println("\n[!] Invalid input! Please try again.");
					}
					catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
					}
				}
			
		if(choice == 1) {
			System.out.println("\nFilter By:");
			System.out.println("[1] - Passenger Number"
									+ "\n[2] - Name"
									+ "\n[3] - Telephone Number");
			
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
			passengers = PassengersDAO.getMatches(scan.nextLine(), choice);
				
			// print matches
			ctr = 1;
			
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
			System.out.println("[0]          NO MATCH");
			
			int index;
			// input error control
			while(true) {
				try {
					System.out.print("\nEnter the index of your correct match: ");
					index = Integer.parseInt(scan.nextLine());
											
					if (index < 0 || index > passengers.size()) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(NumberFormatException e)  {
					System.out.println("\n[!] Invalid input! Please try again.");
				}
				catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
				}
			}
			
			if(index == 0) throw new NullPointerException("[!] No matching record was found.");
			
			// display one record of passenger
			Passengers passenger = passengers.get(index - 1);
			
			System.out.println("\nPassenger Details\n");
			displayPassengerSingle(passenger);
			return passenger;
		}
		else {
			int index;
			// input error control
			while(true) {
				try {
					System.out.print("\nEnter the index of your correct match: ");
					index = Integer.parseInt(scan.nextLine());
											
					if (index < 0 || index > passengers.size()) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
						break;
				} catch(NumberFormatException e)  {
					System.out.println("\n[!] Invalid input! Please try again.");
				}
				catch(IllegalArgumentException e) {
						System.out.println("\n" + e.getMessage());
				}
			}
			
			if(index == 0) throw new NullPointerException("[!] No matching record was found.");
			
			// display one record of passenger
			Passengers passenger = passengers.get(index - 1);
			
			System.out.println("\nPassenger Details\n");
			displayPassengerSingle(passenger);
			return passenger;
		}
		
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
<<<<<<< HEAD
				// get choice
				while(true) {
					try {
						System.out.print("\n" + NP.getMessage() + " Try again? [Y/N]: ");
						String choice = scan.nextLine().toUpperCase();
						
						if(!getChoice(choice)) break searchLoop;
						break;
					} catch(IllegalArgumentException e) {
						System.out.println("\n"+e.getMessage()+"\n");
					}
				}
=======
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
				            System.out.println("Invalid input! Please try again.");
				    }
				}
				
			// TODO: UPDATE THIS ERROR HANDLING
>>>>>>> Arc3
			} catch(SQLException e) {
				throw e;
			}
		}
		
		if (passenger == null) throw new NullPointerException("No Passenger was Found.");
		
		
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
							
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
				break;
			} catch(NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			} catch(IllegalArgumentException e) {
				System.out.println("\n" + e.getMessage());
			}
		}
		
		displayPassenger(passenger);
		String new_input = null;
		
		switch(choice) {
			case 1: 
				new_input = getNameInput();
				break;
			case 2:
				new_input = getPhoneInput();
				break;
			case 3:
				new_input = getEmailInput();
				break;
		}
		
		PassengersDAO.updatePassenger(new_input, passenger.getPassno(), choice);
<<<<<<< HEAD
		System.out.println("\nSuccessfully edited!");
		displayPassengerSingle(PassengersDAO.getPassenger(passenger.getPassno()));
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
	                    System.out.print("\n" + NP.getMessage() + " Try again? [Y/N]: ");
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
        		else minThreshold = Integer.parseInt(input.trim());
        		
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
        	int ctr = 1;
            displayReportHeader();
            for(Passengers passenger : passengers) {
            	displayReportPassenger(passenger, ctr);
            	ctr++;
            }
            
            System.out.println("\n\nReport: Passenger Booking Activity has successfully generated.");
            
            while (true) {
    	        try {
    	            System.out.print("View a passenger's record? [Y/N]: ");
    	            String choice = scan.nextLine().toUpperCase();

    	            if (getChoice(choice)) {
    	            	int index;
    	    			// input error control
    	    			while(true) {
    	    				try {
    	    					System.out.print("\nEnter the index of your correct match: ");
    	    					index = Integer.parseInt(scan.nextLine());
    	    											
    	    					if (index < 1 || index > passengers.size()) throw new IllegalArgumentException("[!] Invalid input! Please try again.");
    	    						break;
    	    				} catch(NumberFormatException e)  {
    	    					System.out.println("\n[!] Invalid input! Please try again.");
    	    				}
    	    				catch(IllegalArgumentException e) {
    	    						System.out.println("\n" + e.getMessage());
    	    				}
    	    			}
    	    			
    	    			// display one record of passenger
    	    			Passengers passenger = passengers.get(index - 1);
    	    			
    	    			System.out.println("\nPassenger Details\n");
    	    			displayPassengerSingle(passenger);
    	            }
    	            break;
    	        } catch (IllegalArgumentException e) {
    	            System.out.println("\n" + e.getMessage() + "\n");
    	        }
    	    }
        }
=======
		System.out.println("Successfully edited!");
>>>>>>> Arc3
	}
}
