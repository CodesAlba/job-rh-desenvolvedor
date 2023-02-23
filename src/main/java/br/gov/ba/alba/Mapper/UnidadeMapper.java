package br.gov.ba.alba.Mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import br.gov.ba.al.albamodel.producao.UnidadeUsuario;

public class UnidadeMapper implements RowMapper<UnidadeUsuario> {

	@Override
	public UnidadeUsuario mapRow(ResultSet rs, int rowNum) throws SQLException {
		
		UnidadeUsuario unidadeUsuario = new UnidadeUsuario();
		unidadeUsuario.setCodigo(rs.getString("uni_codigo"));
		unidadeUsuario.setNome(rs.getString("uni_nome"));
		return unidadeUsuario;
	}

}
