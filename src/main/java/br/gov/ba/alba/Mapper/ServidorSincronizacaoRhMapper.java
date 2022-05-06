package br.gov.ba.alba.Mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;


 

public class ServidorSincronizacaoRhMapper implements RowMapper<ServidorSincronizacaoRh> {
	   public ServidorSincronizacaoRh mapRow(ResultSet rs, int rowNum) throws SQLException {
		   ServidorSincronizacaoRh servidor = new ServidorSincronizacaoRh();
		   servidor.setCodigo(rs.getString("srh_matricula"));
		   servidor.setCpf(rs.getString("srh_cpf"));
		   servidor.setEmail(rs.getString("srh_email"));
		   servidor.setFoto(rs.getString("srh_foto"));
		   servidor.setIndicadorAtualizacao(rs.getInt("srh_indicador_atualizacao"));
		   servidor.setLotacao(rs.getString("srh_lotacao"));
		   servidor.setNome(rs.getString("srh_nome"));
		   servidor.setLotacao_id(rs.getLong("srh_lotacao_id"));
		   servidor.setRefeitorio(rs.getString("srh_refeitorio"));
		   servidor.setStatus(rs.getString("srh_status"));
		   servidor.setUnidade(rs.getString("srh_unidade"));
		   servidor.setUnidade_id(rs.getLong("srh_unidade_id"));
		   return servidor;
	   }
}
