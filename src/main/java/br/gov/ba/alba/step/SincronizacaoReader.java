package br.gov.ba.alba.step;

import java.net.SocketException;
import java.util.List;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.Mapper.LotacaoMapper;
import br.gov.ba.alba.Mapper.ServidorSincronizacaoRhMapper;
import br.gov.ba.alba.Mapper.UnidadeMapper;
import br.gov.ba.alba.Mapper.UsuarioAlbanetMapper;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.service.ReadRHService;


@Component
public class SincronizacaoReader {	
	
	static final String ID_TIPO_CARGO_SERVIDOR  = "1";
	static final String ID_TIPO_CARGO_DEPUTADO  = "2";	
	static final String DESCRICAO_TIPO_CARGO_SERVIDOR  = "servidor";
	static final String DESCRICAO_TIPO_CARGO_DEPUTADO  = "deputado";	
	
	
	@Qualifier("servidorItemReader")
	@Bean(destroyMethod = "")
	@StepScope
	public ListItemReader<ServidorDTO> simpleReader(@Qualifier("readRHService") ReadRHService readRHService) throws HttpServerErrorException, SocketException, JsonMappingException, JsonProcessingException, NoSuchMessageException {
			List<ServidorDTO> listaServidorDTO = readRHService.readCollection(readRHService.obterPaginaCorrente());	
			return new ListItemReader<>(listaServidorDTO);	
	}	
	

	@Qualifier("lotacaoDTOItemReader")
    @Bean(destroyMethod="")
    @StepScope
	public ListItemReader<LotacaoDTO> simpleReaderLotacao(@Qualifier("readRHService") ReadRHService readRHService) throws JsonMappingException, JsonProcessingException  {
		List<LotacaoDTO> listaLotacaoDTO = readRHService.readCollectionLotacao(readRHService.obterPaginaCorrente());
		return new ListItemReader<>(listaLotacaoDTO);
	}	

	
	@Qualifier("sincronizacaoItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<ServidorSincronizacaoRh> readerCursor( DataSource dataSource, 
    		@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)  {		
    	JdbcCursorItemReader<ServidorSincronizacaoRh> cursorItemReader = new JdbcCursorItemReader<ServidorSincronizacaoRh>();
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new ServidorSincronizacaoRhMapper());
    	cursorItemReader.setSql("SELECT srh_matricula,srh_nome,srh_foto,srh_unidade_id,srh_unidade,srh_lotacao,   \r\n"
	    		+ "  srh_lotacao_id,srh_refeitorio,srh_status												\r\n"
	    		+ "  ,srh_cpf,srh_email,srh_vacinado,srh_indicador_atualizacao,srh_pagina					\r\n"
	    		+ "  FROM [producao].[dbo].[SERVICO_SINCRONIZACAO_RH]										\r\n"
	    		+ "  WHERE srh_indicador_atualizacao = 1     ORDER BY srh_status   "  );	 
        return cursorItemReader;
    } 
	
	
	@Qualifier("usuariosRhItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<ServidorSincronizacaoRh> readerCursorUsuarios( DataSource dataSource, 
    		@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)  {		
    	JdbcCursorItemReader<ServidorSincronizacaoRh> cursorItemReader = new JdbcCursorItemReader<ServidorSincronizacaoRh>();
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new ServidorSincronizacaoRhMapper());
    	cursorItemReader.setSql("SELECT srh_matricula,srh_nome,srh_foto,srh_unidade_id,srh_unidade,srh_lotacao,   \r\n"
	    	  	+ "  srh_lotacao_id,srh_refeitorio,srh_status												      \r\n"
	    		+ "  ,srh_cpf,srh_email,srh_vacinado,srh_indicador_atualizacao,srh_pagina FROM  [producao].[dbo].[SERVICO_SINCRONIZACAO_RH]   where srh_indicador_atualizacao = 1    ORDER BY srh_status  " ); 
        return cursorItemReader;
	} 
	
	
	@Qualifier("usuarioMilitarItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<ServidorSincronizacaoRh> readerCursorUsuariosMilitares( 
    		DataSource dataSource, 
    		@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)  {
    			JdbcCursorItemReader<ServidorSincronizacaoRh> cursorItemReader = new JdbcCursorItemReader<ServidorSincronizacaoRh>();    	
    			
    			cursorItemReader.setDataSource(dataSource);    	
    			cursorItemReader.setRowMapper(new ServidorSincronizacaoRhMapper());    	
    			cursorItemReader.setSql("SELECT srh_matricula,"
				+ "  srh_nome,                   "
				+ "  srh_foto,srh_unidade_id,    "
				+ "  srh_unidade,srh_lotacao,    "
	    	  	+ "  srh_lotacao_id,             "
	    	  	+ "  srh_refeitorio,srh_status   "
	    		+ " ,srh_cpf,srh_email,          "
	    		+ "  srh_vacinado,               "
	    		+ "  srh_indicador_atualizacao,  "
	    		+ "  srh_pagina                  "
	    		+ " FROM  [producao].[dbo].[SERVICO_SINCRONIZACAO_RH]   "
	    		+ " WHERE srh_indicador_atualizacao = 1 "
	    		+ "   AND srh_unidade_id='10' " ); 
        
    			return cursorItemReader;
	}
	
	
	@Qualifier("lotacaoItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<Lotacao> readerCursorLotacao( DataSource dataSource, 
    						@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)   {		
    	JdbcCursorItemReader<Lotacao> cursorItemReader = new JdbcCursorItemReader<Lotacao>();    	
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new LotacaoMapper());
    	cursorItemReader.setSql(" SELECT   Lot_codigo, lot_codigo_BKP, lot_gabinete, lot_codigo_rh,     \r\n  "
    			               + " lot_setor, lot_sigla, lot_ativo, lot_nome		"
    			               + " FROM [producao].[dbo].[AUT_LOTACAO] "  );
        return cursorItemReader;
    }
	

	
	@Qualifier("unidadeItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<UnidadeUsuario> readerCursorUnidade( DataSource dataSource, 
    						@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)   {		
    	JdbcCursorItemReader<UnidadeUsuario> cursorItemReader = new JdbcCursorItemReader<UnidadeUsuario>();    	
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new UnidadeMapper());
    	cursorItemReader.setSql(" SELECT uni_codigo, uni_nome FROM [producao].[dbo].[AUT_UNIDADE] "  );
        return cursorItemReader;
    }
	
	
	@Qualifier("usuarioAlbanetReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<UsuarioAlbanet> readerCursorUsuarioAlbanet( DataSource dataSource, 
    		@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory)  {		
    	JdbcCursorItemReader<UsuarioAlbanet> cursorItemReader = new JdbcCursorItemReader<UsuarioAlbanet>();
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new UsuarioAlbanetMapper());
    	cursorItemReader.setSql("SELECT uni_codigo,usu_codigo,usu_nome,usu_status,usu_email		                \r\n "
    							+ "    ,usu_dt_admissao,usu_dt_demissao							 			    \r\n "
    							+ "  FROM [producao].[dbo].[AUT_USUARIO] 										\r\n "
    							+ "  WHERE usu_status = 'D'  													\r\n "
    							+ "    and usu_dt_demissao is not null                                          \r\n "
    							+ "    and usu_email like '%@alba%'												\r\n "
    							+ "	   and uni_codigo <> 40														\r\n "
    							+ "	   and usu_email not in (select u.usu_email from [producao].[dbo].[AUT_USUARIO] u WHERE usu_status = 'A' and u.usu_email like '%@alba%' ) "  );	 
        return cursorItemReader;
    } 
	

}
