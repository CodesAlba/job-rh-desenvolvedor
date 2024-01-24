package br.gov.ba.alba.dto;

import java.io.Serializable;

public class Items  implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String id;	
//	private String externalId;	
//	private String userAccountTypeId;
//	private String userName;
	private String name;
	private String userAccountTypeName;
	private String document;
	private String email;
	private String status;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
//	public String getExternalId() {
//		return externalId;
//	}
//	public void setExternalId(String externalId) {
//		this.externalId = externalId;
//	}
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
//	public String getUserAccountTypeId() {
//		return userAccountTypeId;
//	}
//	public void setUserAccountTypeId(String userAccountTypeId) {
//		this.userAccountTypeId = userAccountTypeId;
//	}
//	public String getUserName() {
//		return userName;
//	}
//	public void setUserName(String userName) {
//		this.userName = userName;
//	}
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
	

}
