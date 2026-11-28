package models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss a");
		String dateString = currTime.format(formatter);
		return dateString;
	}

	public static void displayInfoHeader() {
		System.out.printf("%-12s | %-12s | %-10s | %s-30 | %s-4 | %s \n", "checkno", "plateno", "checkdt", "checker", "result", "notes");
	}
	public static void previewBusInfo(String checkno, String plateno, LocalDateTime checkdt, String checker, String result, String notes) {
		System.out.printf("%-12s | %-12s | %-10s | %s-30 | %s-4 | %s \n",checkno, plateno, checkdt, checker, result, notes);
	}

	public void displayBusInfo() {
		System.out.printf("%-12s | %-12s | %-10s | %s-30 | %s-4 | %s \n",checkno, plateno, checkdt, checker, result, notes);
	}

}
