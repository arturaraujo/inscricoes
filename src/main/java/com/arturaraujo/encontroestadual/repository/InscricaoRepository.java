package com.arturaraujo.encontroestadual.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.arturaraujo.encontroestadual.model.Inscricao;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
	
    List<Inscricao> findByConfirmadoFalseOrderByNomeCompleto();
    List<Inscricao> findByConfirmadoTrueOrderByDataConfirmacaoDesc();
    List<Inscricao> findByConfirmadoTrueOrderByNomeCompleto();
    List<Inscricao> findByConfirmadoFalseOrderByCidadeAscParoquiaAscNomeCompletoAsc();
    
    @Query("SELECT DISTINCT i.cidade FROM Inscricao i WHERE i.confirmado = false ORDER BY i.cidade")
    List<String> findDistinctCidades();
    
    @Query("SELECT i FROM Inscricao i WHERE i.confirmado = false AND i.cidade = :cidade ORDER BY i.paroquia, i.nomeCompleto")
    List<Inscricao> findByCidadeOrderByParoquia(String cidade);
    
}