package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class NopaperUserGroupDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String userAccountId;
	private UserAccountGroups[]  userAccountGroups;
	
	
	public String getUserAccountId() {
		return userAccountId;
	}
	public void setUserAccountId(String userAccountId) {
		this.userAccountId = userAccountId;
	}
	
	public UserAccountGroups[] getUserAccountGroups() {
		return userAccountGroups;
	}
	public void setUserAccountGroups(UserAccountGroups[] userAccountGroups) {
		this.userAccountGroups = userAccountGroups;
	}
	

	

}
