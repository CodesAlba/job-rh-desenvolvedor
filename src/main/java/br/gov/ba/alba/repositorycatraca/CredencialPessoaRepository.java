package br.gov.ba.alba.repositorycatraca;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.catraca.CredencialPessoa;

public interface CredencialPessoaRepository extends JpaRepository<CredencialPessoa, Long> , CredencialPessoaRepositoryQuery {

}
