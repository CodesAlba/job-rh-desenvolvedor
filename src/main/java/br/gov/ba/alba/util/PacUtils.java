package br.gov.ba.alba.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PacUtils {

    //Unidades de tamanho de arquivo baseadas em Bytes
	public static final Long KBYTES=1024l;
    public static final Long MBYTES=1024*KBYTES;
    public static final Long GBYTES=1024*MBYTES;

    //Unidades de tempo baseadas em Miliseconds
    public static final Long SEGUNDOS =1000l;
    public static final Long MINUTOS=60*SEGUNDOS;
    public static final Long HORAS=60*MINUTOS;
    public static final Long DIAS=24*HORAS;

    public static final Locale localePtBR= new Locale("pt","BR");
    
    private static final Logger logger = LoggerFactory.getLogger(PacUtils.class);    
	

	
	public static String writeFile(File file, String linha) {
		
  		 try {
  			file = File.createTempFile("Json", ".json");

  		 }catch (IOException e) {
  			 logger.error("Problema para criar temp file (page control)"+e.getMessage());
  		 }

	    List<String> content = Arrays.asList(linha.toString());
	    try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
	        for (String s : content) {
	            bw.write(s);
        }
	    } catch (IOException e) {
	    	logger.error("Not possible write into a file ( FileLoadLastPageSync)"+ e.getMessage());
		}	
	    
	    return file.getAbsolutePath();
	    
	}
	


	
}
