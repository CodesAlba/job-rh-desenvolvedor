package br.gov.ba.alba.mail;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class ValidarEmailMail {	
	
	public boolean isValidEmailAddressRegex(String email) {

		boolean isEmailIdValid = false;

		if (email != null && email.length() > 0) {
			String expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$";
			Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
			Matcher matcher = pattern.matcher(email);
			if (matcher.matches()) {
				isEmailIdValid = true;
			}
		}
		
		if (email.toLowerCase().contains("@jobrh.ba.gov.br")) {
			isEmailIdValid = false;
		}
				
		return isEmailIdValid;
	}
	
	
}	
