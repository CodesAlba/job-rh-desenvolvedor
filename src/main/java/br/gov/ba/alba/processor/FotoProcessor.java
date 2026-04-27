package br.gov.ba.alba.processor;

import java.io.ByteArrayInputStream;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;

public class FotoProcessor implements ItemProcessor<ServidorSincronizacaoRh, Foto> {
	

	@Autowired
	private AlbanetUsuarioRepository albanetUsuarioRepository;
	
	private static final Logger log = LoggerFactory.getLogger(FotoProcessor.class);
	
	
	 @Override
	 public Foto process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception { 

		 if (servidorSincronizacaoRh.getFoto() != null) {
			 
			 	log.info("-- FotoProcessor -------------------->" + servidorSincronizacaoRh.getCodigo());
			 		
				Foto fotoUsuario = new Foto();
				fotoUsuario.setCodigo(Long.parseLong(servidorSincronizacaoRh.getCodigo()));	
				
				UsuarioAlbanet usuarioAlbanet = albanetUsuarioRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
				
				fotoUsuario.setCodigo(usuarioAlbanet.getCodigo());
				fotoUsuario.setUsuarioAlbanet(usuarioAlbanet);
			
				String fotoBase64 = servidorSincronizacaoRh.getFoto();
				Base64.Decoder mimeDecoder = java.util.Base64.getMimeDecoder();

				byte[] decodeFoto = null;
				
				  try {
					decodeFoto = mimeDecoder.decode(fotoBase64);
				 }catch (Exception e) {
					 log.error("######## Não foi possível decodificar a foto"+ e.getMessage());
				 }
					
				fotoUsuario.setConteudo(decodeFoto);
				fotoUsuario.setTipo("W");
				
				if (fotoUsuario.getConteudo() != null) {
					ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(fotoUsuario.getConteudo());
					int size = byteArrayInputStream.available();
					if (size >= 5600000) {
						fotoUsuario.setConteudo(null);
					} 
				}
				
				return fotoUsuario;
		 }	
		 
		return null;  
	 }

}



