package models;

import java.math.BigDecimal;

public class CollectionSummary {
	private String opname;
	private String paymeth;
	private int paidcount;
	private BigDecimal total;

	public CollectionSummary(String opname, String paymeth, int paidcount, BigDecimal total) {
		this.opname = opname;
		this.paymeth = paymeth;
		this.paidcount = paidcount;
		this.total = total;
	}

	public String getOpname() {return opname;}
	public String getPaymeth() {return paymeth;}
	public int getPaidCount() {return paidcount;}
	public BigDecimal getTotal() {return total;}
}