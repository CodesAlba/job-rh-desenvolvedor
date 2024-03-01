package br.gov.ba.alba.dto;

import java.io.Serializable;

public class Items  implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String id;	
	private String name;
	private String document;
	private String userAccountTypeName;
	private String status;
	private String email;
	private String phoneNumber;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUserAccountTypeName() {
		return userAccountTypeName;
	}
	public void setUserAccountTypeName(String userAccountTypeName) {
		this.userAccountTypeName = userAccountTypeName;
	}
	public String getDocument() {
		return document;
	}
	public void setDocument(String document) {
		this.document = document;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}	

}
