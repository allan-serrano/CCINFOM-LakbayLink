package models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Inspections {
	private String checkno;
	private String plateno;
	private LocalDateTime checkdt;
	private String checker;
	private String result;
	private String notes;
	
	
	public Inspections(String checkno, String plateno, LocalDateTime checkdt, String checker, String result, String notes) {
		this.checkno = checkno;
		this.plateno = plateno;
		this.checkdt = checkdt;
		this.checker = checker;
		this.result = result;
		this.notes = notes;
	}
	
	public String getCheckno() {return checkno;}
	public String getPlateno() {return plateno;}
	public LocalDateTime getCheckDate() {return checkdt;}
	public String getChecker() {return checker;}
	public String getResult() {return result;}
	public String getNotes() {return notes;}

	public static String convertTimeToString(LocalDateTime currTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		String dateString = currTime.format(formatter);
		return dateString;
	}

	public static LocalDateTime getLocalDateTime(String input) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDateTime localDate = null;

		try {
			localDate = LocalDateTime.parse(input.trim(),formatter);
		} catch (DateTimeParseException e) {
			System.out.println("Invalid format! Example: 2026-11-29 17:45");
		}

		return localDate;
	}

	public static void displayInfoHeader() {
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-4s | %s \n", "checkno", "plateno", "checkdt", "checker", "result", "notes");
	}
	public static void previewBusInfo(String checkno, String plateno, LocalDateTime checkdt, String checker, int result, String notes) {
		String res;
		switch (result) {
			default: case 0: res = "Fail"; break;
			case 1: res = "Pass"; break;
		}
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-4s | %s \n",checkno, plateno, checkdt, checker, res, notes);
	}

	public void displayBusInfo() {
		System.out.printf("%-12s | %-12s | %-10s | %-30s | %-4s | %s \n",checkno, plateno, checkdt, checker, result, notes);
	}

}
