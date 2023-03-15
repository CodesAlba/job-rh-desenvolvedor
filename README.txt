Etapas para executar o JOB em LocalHost:

1) Comantar no AlbanetProcessor.java:
   senhaService.enviarEmailUsuarioNovo(userAlbanetNovo);	


2) Comentar no NopaperUsuarioProcessor.java:
//  valores de produção	
	private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
	private static final String USER_ACCOUNT_TYPE_ID = "0beb4ed2-2251-4d48-84c0-4ddd99e7d5d1";
	private static final String POSITION_ID_SEM_UNIDADE = "d4443866-5c66-4e07-ae26-1da1bb349b9e";
	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";

3) Descomentar no NopaperUsuarioProcessor.java:
//  valores de homologação	
	private static final String STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff";
	private static final String USER_ACCOUNT_TYPE_ID = "6d58a4f1-9b68-465b-95d8-c148d6706058";	
	private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";

4) Confirmar se as linhas no application.properties estão assim:
app.restservice.base.rh=http://portalrh.alba.ba.gov.br/api/v1
app.restservice.base.nopaper=https://service-nopaper-alba-rel.azurewebsites.net/public/v1

5) Confirmar se as linhas no application.properties as linhas estão estão assim:
database.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
database.url=jdbc:sqlserver://albanet143.alba.ba.gov.br;database=Intranet

Observação: caso tenha que apontar para o ambiente de produção, o metadados deve escrever no banco Intranet:
database.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
database.url=jdbc:sqlserver://albanet122.alba.ba.gov.br;database=Intranet