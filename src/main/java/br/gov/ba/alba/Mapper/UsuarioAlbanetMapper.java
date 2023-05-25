package br.gov.ba.alba.Mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;

public class UsuarioAlbanetMapper implements RowMapper<UsuarioAlbanet> {
	
	   public UsuarioAlbanet mapRow(ResultSet rs, int rowNum) throws SQLException {
		   UsuarioAlbanet usuarioAlbanet = new UsuarioAlbanet();		   
		   usuarioAlbanet.setCodigoUnidade(rs.getLong("uni_codigo"));
		   usuarioAlbanet.setCodigo(rs.getLong("usu_codigo"));
		   usuarioAlbanet.setNome(rs.getString("usu_nome"));
		   usuarioAlbanet.setStatus(rs.getString("usu_status"));
		   usuarioAlbanet.setEmail(rs.getString("usu_email"));
		   usuarioAlbanet.setDataAdmissao(rs.getDate("usu_dt_admissao").toLocalDate());		 
		   usuarioAlbanet.setDataDemissao(rs.getDate("usu_dt_demissao").toLocalDate());
		   return usuarioAlbanet;
	   }

}
