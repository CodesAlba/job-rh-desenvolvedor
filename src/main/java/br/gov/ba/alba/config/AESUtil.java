package br.gov.ba.alba.config;

import java.security.Key;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.

crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;



public class AESUtil {
	
	    private static final String ALGORITHM = "AES";
	    private static final String KEY = "kmVAXC3oILaMlqCjCKttUg==";
	    private static final String UNICODE_FORMAT = "UTF8";

	    public static String encrypt(String valueToEnc) throws Exception {
	        Key key = generateKey();
	        Cipher c = Cipher.getInstance(ALGORITHM);
	        c.init(Cipher.ENCRYPT_MODE, key);
	        byte[] encValue = c.doFinal(valueToEnc.getBytes(UNICODE_FORMAT));
	        return new Hex().encodeHexString(encValue);
	    }

	    public static String decrypt(String senhaCodificada) throws Exception {
	        Key key = generateKey();
	        Cipher c = Cipher.getInstance(ALGORITHM);
	        c.init(Cipher.DECRYPT_MODE, key);
	        byte[] decordedByts = new Hex().decode(senhaCodificada.getBytes());
	        byte[] decValue = c.doFinal(decordedByts);
	        return new String(decValue);
	    }

	    private static Key generateKey() throws Exception {
	        byte[] ByteKeyValue;
	        Base64.Decoder mimeDecoder = java.util.Base64.getMimeDecoder();
			ByteKeyValue = mimeDecoder.decode(KEY);
	        Key key = new SecretKeySpec(ByteKeyValue, ALGORITHM);

	        return key;
	    }

	    

}
