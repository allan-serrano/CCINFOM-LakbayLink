package services;

import dao.BookingsDAO;
import dao.OperatorsDAO;
import models.CollectionSummary;
import models.Operators;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class CollectionReport {
	private static Scanner scan = new Scanner(System.in);

	// menu number n maps to PAY_METHODS[n - 1]; these are the ENUM values in bookings.paymeth
	private static final String[] PAY_METHODS = {"Cash", "GCash", "Card"};

	private static final String OPERATOR_FORMAT = "%5s  %-8s  %-40s%n";
	private static final String REPORT_FORMAT = "%5s  %-40s  %-10s  %8s  %18s%n";

	private static String formatPesos(BigDecimal amount) {
		return String.format("PHP %,.2f", amount);
	}

	private static LocalDate readDate(String prompt, LocalDate earliest) {
		while (true) {
			System.out.print(prompt);
			try {
				LocalDate date = LocalDate.parse(scan.nextLine().trim());
				if (earliest != null && date.isBefore(earliest)) {
					System.out.println("\n[!] End date cannot be earlier than start date.\n");
					continue;
				}
				return date;
			} catch (DateTimeParseException e) {
				System.out.println("\n[!] Invalid date. Please use YYYY-MM-DD.\n");
			}
		}
	}

	// returns null when the user picks [0] All
	private static Operators selectOperator(ArrayList<Operators> operators) {
		System.out.println("\nOperator:");
		System.out.printf(OPERATOR_FORMAT, "no.", "opno", "operator name");
		int ctr = 1;
		for (Operators operator : operators) {
			System.out.printf(OPERATOR_FORMAT, "[" + ctr + "]", operator.getOpno(), operator.getOpname());
			ctr++;
		}
		System.out.printf(OPERATOR_FORMAT, "[0]", "", "ALL OPERATORS");

		while (true) {
			System.out.print("\nChoice: ");
			try {
				int choice = Integer.parseInt(scan.nextLine().trim());
				if (choice < 0 || choice > operators.size())
					throw new IllegalArgumentException("[!] Invalid input! Please try again.");
				return choice == 0 ? null : operators.get(choice - 1);
			} catch (IllegalArgumentException e) {   // also catches NumberFormatException
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}

	// returns null when the user picks [0] All
	private static String selectPaymentMethod() {
		System.out.println("\nPayment Method:");
		for (int i = 0; i < PAY_METHODS.length; i++) {
			System.out.println("[" + (i + 1) + "] " + PAY_METHODS[i]);
		}
		System.out.println("[0] All");

		while (true) {
			System.out.print("\nChoice: ");
			try {
				int choice = Integer.parseInt(scan.nextLine().trim());
				if (choice < 0 || choice > PAY_METHODS.length)
					throw new IllegalArgumentException("[!] Invalid input! Please try again.");
				return choice == 0 ? null : PAY_METHODS[choice - 1];
			} catch (IllegalArgumentException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}

	// returns null when left empty (no minimum)
	private static BigDecimal readMinimum() {
		while (true) {
			System.out.print("\nEnter minimum collection total in pesos (leave empty for none): ");
			String input = scan.nextLine().trim();
			if (input.isEmpty()) return null;

			try {
				BigDecimal minimum = new BigDecimal(input);
				if (minimum.signum() < 0) {
					System.out.println("\n[!] Minimum cannot be negative. Please try again.");
					continue;
				}
				return minimum;
			} catch (NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}

	public static void recordedCollectionSummary() throws SQLException {
		BookingsDAO.setConnection();
		OperatorsDAO.setConnection();

		System.out.println("\n==========================="
						+ "\nRECORDED COLLECTION SUMMARY"
						+ "\n===========================");

		// all operators, including Inactive ones: historical collections must stay reportable
		ArrayList<Operators> operators = OperatorsDAO.getMatches(null, 0);
		if (operators.isEmpty()) {
			System.out.println("\n[!] Report cannot be generated as there are no registered operators.");
			return;
		}

		System.out.println("\nInput payment period");
		LocalDate startDate = readDate("Enter start date (YYYY-MM-DD): ", null);
		LocalDate endDate = readDate("Enter end date (YYYY-MM-DD): ", startDate);

		Operators operator = selectOperator(operators);
		String paymeth = selectPaymentMethod();
		BigDecimal minimum = readMinimum();

		System.out.println("\nSelected Report Filters"
						+ "\nPayment Period: " + startDate + " to " + endDate
						+ "\nOperator: " + (operator == null ? "All" : operator.getOpname())
						+ "\nPayment Method: " + (paymeth == null ? "All" : paymeth)
						+ "\nMinimum Collection Total: " + (minimum == null ? "None" : formatPesos(minimum)));
		System.out.println();

		ArrayList<CollectionSummary> rows = BookingsDAO.retrieveReport4(
				startDate, endDate,
				operator == null ? null : operator.getOpno(),
				paymeth, minimum);

		if (rows.isEmpty()) {
			System.out.println("[!] Report cannot be generated as there are no records that match the inputs.");
			return;
		}

		System.out.printf(REPORT_FORMAT, "no.", "operator", "method", "bookings", "total collected");
		int ctr = 1;
		for (CollectionSummary row : rows) {
			System.out.printf(REPORT_FORMAT,
					"[" + ctr + "]",
					row.getOpname(),
					row.getPaymeth(),
					row.getPaidCount(),
					formatPesos(row.getTotal()));
			ctr++;
		}
	}
}