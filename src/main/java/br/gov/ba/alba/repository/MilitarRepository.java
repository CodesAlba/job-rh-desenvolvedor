package br.gov.ba.alba.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.gov.ba.al.albamodel.Militar;
import br.gov.ba.al.albamodel.PessoaFisica;


public interface MilitarRepository extends JpaRepository<Militar, Long>   {

	
	@Query("select m from Militar m  where m.pessoaFisica = :pessoaFisica ")
	Militar buscarPessoaFisicaMilitar(@Param("pessoaFisica") PessoaFisica pessoaFisica);

}
