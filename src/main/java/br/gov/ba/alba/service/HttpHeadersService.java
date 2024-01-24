package br.gov.ba.alba.service;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;



@Service
public class HttpHeadersService {
	
	@Value("${app.restservice.BearerAuth.nopaper}")
	private String bearerAuthNopaper;	

	
	public HttpHeaders retornaHeaders() {

		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.setContentType(MediaType.APPLICATION_JSON);
//		headers.setBasicAuth(bearerAuthNopaper);
		headers.setBearerAuth(bearerAuthNopaper);
		
		return headers;
	}
	
}
