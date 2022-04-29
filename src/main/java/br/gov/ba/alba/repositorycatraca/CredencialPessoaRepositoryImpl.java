package br.gov.ba.alba.repositorycatraca;

import javax.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

public class CredencialPessoaRepositoryImpl implements CredencialPessoaRepositoryQuery {
	
	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManager manager;
	

}
