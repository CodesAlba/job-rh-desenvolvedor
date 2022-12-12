package br.gov.ba.alba.step;

import java.sql.SQLException;

import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;


@Component
public class NopeperFactoryStep {

    @Autowired
    StepBuilderFactory stepBuilderFactory; 
    
    
//    @Bean
//	public Step nopeperUsuarioStep(
//			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
//			@Qualifier("nopaperUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> nopaperUsuarioProcessor,
//			@Qualifier("nopaperUsuarioItemWriter") ItemWriter<NopaperUsuarioDTO>  nopaperUsuarioItemWriter )  {   
//            return stepBuilderFactory
//            	.get("nopeperUsuarioStep")
//            	.<ServidorSincronizacaoRh, NopaperUsuarioDTO>chunk(1)
//                .reader(sincronizacaoItemReader)
//                .processor(nopaperUsuarioProcessor)
//                .writer(nopaperUsuarioItemWriter)
//				.faultTolerant()
//				.skipLimit(100)
//                .skip(SQLException.class)
//                .build();
//    }
    
    
    //
    // Primeira carga: inclusão de todos os usuários
    //
    @Bean
	public Step nopeperUsuarioStep(
			@Qualifier("usuariosRhItemReader") ItemReader<? extends ServidorSincronizacaoRh> usuariosRhItemReader,
			@Qualifier("nopaperUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> nopaperUsuarioProcessor,
			@Qualifier("nopaperUsuarioItemWriter") ItemWriter<NopaperUsuarioDTO>  nopaperUsuarioItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperUsuarioStep")
            	.<ServidorSincronizacaoRh, NopaperUsuarioDTO>chunk(1)
                .reader(usuariosRhItemReader)
                .processor(nopaperUsuarioProcessor)
                .writer(nopaperUsuarioItemWriter)
				.faultTolerant()
				.skipLimit(100)
                .skip(SQLException.class)
                .build();
    }
    
	
}
