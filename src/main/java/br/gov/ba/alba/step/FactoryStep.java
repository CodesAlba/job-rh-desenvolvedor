package br.gov.ba.alba.step;

import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.dto.ServidorDTO;

@Component
public  class FactoryStep  {	
	 
    @Autowired
    StepBuilderFactory stepBuilderFactory;      
	
	
    @Bean
    public Step servicoRhStep(@Qualifier("servidorItemReader")                 ItemReader<? extends ServidorDTO>   				reader,
    		                   @Qualifier("atualizarServidorRhProcessor")       ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> atualizarServidorRhProcessor,
    		                   @Qualifier("servidorSincronizacaoRhItemWriter")  ItemWriter<ServidorSincronizacaoRh> 				servidorSincronizacaoRhItemWriter ) {
    	
            return stepBuilderFactory
            	.get("servicoRhStep")
                .<ServidorDTO, ServidorSincronizacaoRh>chunk(10)
                .reader(reader)
                .processor(atualizarServidorRhProcessor)
                .writer(servidorSincronizacaoRhItemWriter)
				.faultTolerant()
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(100)
				.skip(Exception.class)
                .build();
    }    
    

    @Bean
    public Step lotacaoStep(@Qualifier("lotacaoDTOItemReader")  ItemReader<? extends LotacaoDTO>   		lotacaoDTOItemReader,
    		                @Qualifier("lotacaoProcessor")      ItemProcessor<LotacaoDTO, Lotacao> 		lotacaoProcessor,
    		                @Qualifier("lotacaoItemWriter")     ItemWriter<Lotacao>						writer ) {
    	
            return stepBuilderFactory
            	.get("lotacaoStep")
                .<LotacaoDTO, Lotacao>chunk(1)
                .reader(lotacaoDTOItemReader)
                .processor(lotacaoProcessor)
                .writer(writer)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(15000)
				.skip(Exception.class)
                .build();
    }
    
    
    @Bean
    public Step usuarioAlbanetStep(@Qualifier("sincronizacaoItemReader")  ItemReader<? extends ServidorSincronizacaoRh>   			sincronizacaoItemReader,
    		                	   @Qualifier("albanetProcessor")         ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> 	albanetProcessor,
    		                       @Qualifier("usuarioAlbanetItemWriter") ItemWriter<UsuarioAlbanet>								usuarioAlbanetItemWriter ) {
    	
            return stepBuilderFactory
            	.get("usuarioAlbanetStep")
                .<ServidorSincronizacaoRh, UsuarioAlbanet>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(albanetProcessor)
                .writer(usuarioAlbanetItemWriter)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(1000)
				.skip(Exception.class)
                .build();
    }

    
    @Bean
    public Step fotoUsuarioStep(@Qualifier("sincronizacaoItemReader")  ItemReader<? extends ServidorSincronizacaoRh>   sincronizacaoItemReader,
    		                    @Qualifier("fotoProcessor")            ItemProcessor<ServidorSincronizacaoRh, Foto>    fotoProcessor,
    		                    @Qualifier("fotoUsuarioItemWriter")    ItemWriter<Foto>								   fotoUsuarioItemWriter ) {
    	
            return stepBuilderFactory
            	.get("fotoUsuarioStep")
                .<ServidorSincronizacaoRh, Foto>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(fotoProcessor)
                .writer(fotoUsuarioItemWriter)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(1000)
				.skip(Exception.class)
                .build();
    }
    
    @Bean
    public Step acessoUsuarioStep(@Qualifier("sincronizacaoItemReader")  			ItemReader<? extends ServidorSincronizacaoRh>   	sincronizacaoItemReader,
    		                      @Qualifier("grupoAcessoUsuarioProcessor")         ItemProcessor<ServidorSincronizacaoRh, Usuario>    	grupoAcessoUsuarioProcessor,
    		                      @Qualifier("grupoAcessoUsuarioItemWriter")    	ItemWriter<Usuario>								   	grupoAcessoUsuarioItemWriter ) {
    	
            return stepBuilderFactory
            	.get("acessoUsuarioStep")
                .<ServidorSincronizacaoRh, Usuario>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(grupoAcessoUsuarioProcessor)
                .writer(grupoAcessoUsuarioItemWriter)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(1000)
				.skip(Exception.class)
                .build();
    }
    

}
