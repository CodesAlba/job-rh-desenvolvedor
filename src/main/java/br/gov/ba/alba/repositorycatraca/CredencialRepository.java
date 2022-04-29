package br.gov.ba.alba.repositorycatraca;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.catraca.Credencial;

public interface CredencialRepository extends JpaRepository<Credencial, Long>, CredencialRepositoryQuery {

}
