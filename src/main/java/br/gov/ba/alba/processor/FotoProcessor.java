package br.gov.ba.alba.processor;

import java.util.Base64;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.FotoRepository;

public class FotoProcessor implements ItemProcessor<ServidorSincronizacaoRh, Foto> {
	
	@Autowired
	private FotoRepository fotoRepository;
	
	@Autowired
	private AlbanetUsuarioRepository albanetUsuarioRepository;
	
	private Logger log = LoggerFactory.getLogger(getClass());	
	
	
	 @Override
	 public Foto process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception { 

		 Foto fotoUsuario = new Foto();
		 
		 if (servidorSincronizacaoRh.getFoto() != null) {
			 
			Long id = Long.parseLong(servidorSincronizacaoRh.getCodigo());
			
			Optional<Foto> foto = fotoRepository.findById(id);
			
//			if (!foto.isPresent()) {
				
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
					log.info("Não foi possível decodificar a foto"+ e.getMessage());
				 }
					
				fotoUsuario.setConteudo(decodeFoto);
				fotoUsuario.setTipo("W");
				System.out.println("-- FOTO -->"+servidorSincronizacaoRh.getCodigo());
//			}
		 }
		 
		return fotoUsuario;	     	    	
	       
	 } 

}
