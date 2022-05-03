package br.gov.ba.alba.Mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import br.gov.ba.al.albamodel.producao.Lotacao;


public class LotacaoMapper implements RowMapper<Lotacao> {
	
	   public Lotacao mapRow(ResultSet rs, int rowNum) throws SQLException {
		   Lotacao lotacao = new Lotacao();		   
		   lotacao.setCodigo(rs.getString("lot_codigo"));
		   lotacao.setCodigoBackup(rs.getString("lot_codigo_BKP"));
		   lotacao.setGabinete(rs.getString("lot_gabinete"));
		   lotacao.setLotacaoCodigoRH(rs.getLong("lot_codigo_rh"));
		   lotacao.setSetor(rs.getString("lot_setor"));
		   lotacao.setSigla(rs.getString("lot_sigla"));		 
		   lotacao.setAtivo(rs.getString("lot_ativo"));
		   lotacao.setNome(rs.getString("lot_nome"));
		   return lotacao;
	   }

}
