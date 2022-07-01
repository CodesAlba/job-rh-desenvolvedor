package br.gov.ba.alba.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AlbaPasswordEnconder implements PasswordEncoder {
	

	@Override
	public String encode(CharSequence rawPassword) {
		String textopuro = rawPassword.toString();
		String textoCriptografado = null;
		try {
			textoCriptografado = AESUtil.encrypt(textopuro);
			
		}catch (Exception e) {
			throw new RuntimeException("Problema para no encoder", e);
		}
		return textoCriptografado;
	}
	

	public static String decrypt(String encryptedData) {
	    String decodedPWD = "";
	    try {
	    	decodedPWD = AESUtil.decrypt(encryptedData);

	    } catch (Exception e) {

	    }
	    return decodedPWD;
	}
	
	
	

	@Override
	public boolean matches(CharSequence rawPassword, String encodedPassword) {
		return encode(rawPassword).equalsIgnoreCase(encodedPassword);
	}
	   

}
