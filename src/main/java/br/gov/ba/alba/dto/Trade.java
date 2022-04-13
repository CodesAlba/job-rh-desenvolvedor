package br.gov.ba.alba.dto;

import java.math.BigDecimal;

public class Trade {

	private String isin = "";
	private long quantity = 0;
	private BigDecimal price = BigDecimal.ZERO;
	private String customer = "";
	private Long id;
	private long version = 0;

	public Trade() {
	}

	public Trade(String isin, long quantity, BigDecimal price, String customer){
		this.isin = isin;
		this.quantity = quantity;
		this.price = price;
		this.customer = customer;
	}

	public Trade(long id) {
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getVersion() {
		return version;
	}

	public void setVersion(long version) {
		this.version = version;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public void setIsin(String isin) {
		this.isin = isin;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}

	public String getIsin() {
		return isin;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public long getQuantity() {
		return quantity;
	}

	public String getCustomer() {
		return customer;
	}

	@Override
	public String toString() {
		return "Trade: [isin=" + this.isin + ",quantity=" + this.quantity + ",price="
				+ this.price + ",customer=" + this.customer + "]";
	}
}