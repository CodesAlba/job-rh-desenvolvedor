package br.gov.ba.alba.step;


import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import org.hibernate.exception.SQLGrammarException;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.Militar;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.EmailTemporaria;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.dto.ServidorDTO;

@Component
public  class AlbanetFactoryStep  {	
	 
    @Autowired
    StepBuilderFactory stepBuilderFactory;   
    
   
	
    @Bean
	public Step servicoRhStep(
			@Qualifier("servidorItemReader") ItemReader<? extends ServidorDTO> reader,
			@Qualifier("servidorRhProcessor") ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> servidorRhProcessor,
			@Qualifier("servidorSincronizacaoRhItemWriter") ItemWriter<ServidorSincronizacaoRh>	servidorSincronizacaoRhItemWriter ) {   	
            return stepBuilderFactory
            	.get("servicoRhStep")
                .<ServidorDTO, ServidorSincronizacaoRh>chunk(100)                
                .reader(reader)
                .processor(servidorRhProcessor)                
                .writer(servidorSincronizacaoRhItemWriter) 
                .faultTolerant()
                .skipLimit(50000)
                .skip(SQLException.class)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }    

    @Bean
	public Step lotacaoStep(
			@Qualifier("lotacaoDTOItemReader") ItemReader<? extends LotacaoDTO> lotacaoDTOItemReader,
			@Qualifier("lotacaoProcessor") ItemProcessor<LotacaoDTO, Lotacao> lotacaoProcessor,
			@Qualifier("lotacaoItemWriter") ItemWriter<Lotacao> writer) {    	
            return stepBuilderFactory
            	.get("lotacaoStep")
                .<LotacaoDTO, Lotacao>chunk(100)
                .reader(lotacaoDTOItemReader)
                .processor(lotacaoProcessor)
                .writer(writer)
				.faultTolerant()
				.skipLimit(5000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    
    @Bean
	public Step usuarioAlbanetStep(
			@Qualifier("usuariosRhItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("albanetProcessor") ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> albanetProcessor,
			@Qualifier("usuarioAlbanetItemWriter") ItemWriter<UsuarioAlbanet> usuarioAlbanetItemWriter ) {
            return stepBuilderFactory
            	.get("usuarioAlbanetStep")
                .<ServidorSincronizacaoRh, UsuarioAlbanet>chunk(100)
                .reader(sincronizacaoItemReader)
                .processor(albanetProcessor)
                .writer(usuarioAlbanetItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    @Bean
	public Step enviarEmailProvisorioStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("emailProvisorioSProcessor") ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> emailProvisorioSProcessor,
			@Qualifier("usuarioAlbanetItemWriter") ItemWriter<UsuarioAlbanet> usuarioAlbanetItemWriter ) {
            return stepBuilderFactory
            	.get("enviarEmailProvisorioStep")
                .<ServidorSincronizacaoRh, UsuarioAlbanet>chunk(100)
                .reader(sincronizacaoItemReader)
                .processor(emailProvisorioSProcessor)
                .writer(usuarioAlbanetItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    
    @Bean
    public Step fotoUsuarioStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("fotoProcessor") ItemProcessor<ServidorSincronizacaoRh, Foto> fotoProcessor,
			@Qualifier("fotoUsuarioItemWriter") ItemWriter<Foto> fotoUsuarioItemWriter) {   	
            return stepBuilderFactory
            	.get("fotoUsuarioStep")
                .<ServidorSincronizacaoRh, Foto>chunk(100)
                .reader(sincronizacaoItemReader)
                .processor(fotoProcessor)
                .writer(fotoUsuarioItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
				.skip(SQLGrammarException.class)
                .build();
    }
    
    @Bean
	public Step acessoUsuarioStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("grupoAcessoUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, Usuario> grupoAcessoUsuarioProcessor,
			@Qualifier("grupoAcessoUsuarioItemWriter") ItemWriter<Usuario>	grupoAcessoUsuarioItemWriter ) {   	
            return stepBuilderFactory
            	.get("acessoUsuarioStep")
                .<ServidorSincronizacaoRh, Usuario>chunk(100)
                .reader(sincronizacaoItemReader)
                .processor(grupoAcessoUsuarioProcessor)
                .writer(grupoAcessoUsuarioItemWriter)
				.faultTolerant()
				.skipLimit(3000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    @Bean
	public Step atualizacaoUsuarioAlbanetStep(
			@Qualifier("usuariosRhItemReader") ItemReader<? extends ServidorSincronizacaoRh> usuariosRhItemReader,
			@Qualifier("atualizacaoUsuarioAlbanetProcessor") ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> atualizacaoUsuarioAlbanetProcessor,
			@Qualifier("usuarioAlbanetItemWriter") ItemWriter<UsuarioAlbanet> usuarioAlbanetItemWriter ) {
            return stepBuilderFactory
            	.get("atualizacaoUsuarioAlbanetStep")
                .<ServidorSincronizacaoRh, UsuarioAlbanet>chunk(100)
                .reader(usuariosRhItemReader)
                .processor(atualizacaoUsuarioAlbanetProcessor)
                .writer(usuarioAlbanetItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    @Bean
	public Step enviarEmailExclusaoStep(
			@Qualifier("usuarioAlbanetReader") ItemReader<? extends UsuarioAlbanet> usuarioAlbanetReader,
			@Qualifier("emailExclusaoProcessor") ItemProcessor<UsuarioAlbanet, EmailTemporaria> emailExclusaoProcessor,
			@Qualifier("envioEmailItemWriter") ItemWriter<EmailTemporaria> envioEmailItemWriter ) {
            return stepBuilderFactory
            	.get("enviarEmailExclusaoStep")
                .<UsuarioAlbanet, EmailTemporaria>chunk(100)
                .reader(usuarioAlbanetReader)
                .processor(emailExclusaoProcessor)
                .writer(envioEmailItemWriter)
                .build();
    }
    
    @Bean
	public Step militarStep(
			@Qualifier("usuarioMilitarItemReader") ItemReader<? extends ServidorSincronizacaoRh> usuarioMilitarItemReader,
			@Qualifier("militarProcessor") ItemProcessor<ServidorSincronizacaoRh, Militar> militarProcessor,
			@Qualifier("militarItemWriter") ItemWriter<Militar> militarItemWriter) {
            return stepBuilderFactory
            	.get("militarStep")
                .<ServidorSincronizacaoRh, Militar>chunk(100)
                .reader(usuarioMilitarItemReader)
                .processor(militarProcessor)
                .writer(militarItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }


}
