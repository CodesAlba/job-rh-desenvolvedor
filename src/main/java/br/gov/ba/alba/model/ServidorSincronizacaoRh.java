package br.gov.ba.alba.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;


@Entity
@Table(name = "[SERVICO_SINCRONIZACAO_RH]",  schema="dbo")
public class ServidorSincronizacaoRh implements Serializable {	
	
private static final long serialVersionUID = 1L;
	
	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)	
	@Column(name = "srh_matricula")		
	private Long codigo;
	
	@Column(name = "srh_nome")
	private String nome;
	
	@Column(name = "srh_foto")
	private String foto;

	@Column(name = "srh_unidade_id")
	private Long unidade_id;
	
	@Column(name = "srh_unidade")
	private String unidade;
	
	@Column(name = "srh_lotacao")
	private String lotacao;
		
	
	@Column(name = "srh_lotacao_id")
	private Long lotacao_id;
	
	@Column(name = "srh_refeitorio")
	private String refeitorio;
	
	@Column(name = "srh_status")
	private String status;
	
	@Column(name = "srh_cpf")
	private String cpf;
	
	@Column(name = "srh_email")
	private String email;
	
	@Column(name = "srh_vacinado")
	private String vacinado;

	@Column(name = "srh_indicador_atualizacao")
	private int indicadorAtualizacao;
	
	@Column(name = "srh_pagina")
	private int pagina;
	

	public Long getCodigo() {
		return codigo;
	}

	public void setCodigo(Long codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	public Long getUnidade_id() {
		return unidade_id;
	}

	public void setUnidade_id(Long unidade_id) {
		this.unidade_id = unidade_id;
	}

	public String getUnidade() {
		return unidade;
	}

	public void setUnidade(String unidade) {
		this.unidade = unidade;
	}

	public String getLotacao() {
		return lotacao;
	}

	public void setLotacao(String lotacao) {
		this.lotacao = lotacao;
	}

	public Long getLotacao_id() {
		return lotacao_id;
	}

	public void setLotacao_id(Long lotacao_id) {
		this.lotacao_id = lotacao_id;
	}

	public String getRefeitorio() {
		return refeitorio;
	}

	public void setRefeitorio(String refeitorio) {
		this.refeitorio = refeitorio;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getVacinado() {
		return vacinado;
	}

	public void setVacinado(String vacinado) {
		this.vacinado = vacinado;
	}

	public int getIndicadorAtualizacao() {
		return indicadorAtualizacao;
	}

	public void setIndicadorAtualizacao(int indicadorAtualizacao) {
		this.indicadorAtualizacao = indicadorAtualizacao;
	}

	public int getPagina() {
		return pagina;
	}

	public void setPagina(int pagina) {
		this.pagina = pagina;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((codigo == null) ? 0 : codigo.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ServidorSincronizacaoRh other = (ServidorSincronizacaoRh) obj;
		if (codigo == null) {
			if (other.codigo != null)
				return false;
		} else if (!codigo.equals(other.codigo))
			return false;
		return true;
	}
	
	


	
	

}
