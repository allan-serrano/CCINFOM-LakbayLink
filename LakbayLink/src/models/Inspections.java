package models;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Inspections {
	private String checkno;
	private String plateno;
	private LocalDate checkdt;
	private String checker;
	private String result;
	private String notes;
	
	
	public Inspections(String checkno, String plateno, LocalDate checkdt, String checker, String result, String notes) {
		this.checkno = checkno;
		this.plateno = plateno;
		this.checkdt = checkdt;
		this.checker = checker;
		this.result = result;
		this.notes = notes;
	}
	
	public String getCheckno() {return checkno;}
	public String getPlateno() {return plateno;}
	public LocalDate getCheckDate() {return checkdt;}
	public String getChecker() {return checker;}
	public String getResult() {return result;}
	public String getNotes() {return notes;}

	public static String convertTimeToString(LocalDate currTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		String dateString = currTime.format(formatter);
		return dateString;
	}

	public static LocalDate getLocalDate(String input) throws DateTimeParseException {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate localDate = null;

		try {
			localDate = LocalDate.parse(input.trim(),formatter);
		} catch (DateTimeParseException e) {
			System.out.println("[!] Invalid format! Format must be like: 2026-11-29");
		}

		return localDate;
	}

	public static void displayInfoHeader() {
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-6s | %s \n", "checkno", "plateno", "checkdt", "checker", "result", "notes");
	}
	public static void displaySelectionHeader() {
		System.out.printf("[SEL] %-12s | %-12s | %-10s | %-30s | %-6s | %s \n", "checkno", "plateno", "checkdt", "checker", "result", "notes");
	}
	public static void previewBusInfo(String checkno, String plateno, LocalDate checkdt, String checker, int result, String notes) {
		String res;
		switch (result) {
			default: case 0: res = "Fail"; break;
			case 1: res = "Pass"; break;
		}
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-6s | %s \n",checkno, plateno, checkdt, checker, res, notes);
	}

	public void displayBusInfo() {
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-6s | %s \n",checkno, plateno, checkdt, checker, result, notes);
	}

}
