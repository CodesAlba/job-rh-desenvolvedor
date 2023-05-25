package br.gov.ba.alba.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.producao.EmailTemporaria;
import br.gov.ba.alba.repository.emailtemporaria.EmailTemporariaRepositoryQueries;

public interface EmailTemporariaRepository extends JpaRepository<EmailTemporaria, Long>, EmailTemporariaRepositoryQueries {

}
