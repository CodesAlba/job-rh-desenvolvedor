package br.gov.ba.alba.repositorycatraca;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sun.mail.imap.protocol.ID;

import br.gov.ba.al.catraca.PessoaCatraca;

public interface PessoaCatracaRepository  extends JpaRepository<PessoaCatraca, ID>, PessoaCatracaRepositoryQuery {
	
}
