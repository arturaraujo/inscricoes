package com.arturaraujo.encontroestadual.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "confirmacao_log")
@Data
public class ConfirmacaoLog {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long inscricaoId;
	private String nomeCompleto;
	private String acao; // "CONFIRMAR" ou "DESFAZER"
	private String usuario;
	private LocalDateTime dataHora;

	public ConfirmacaoLog() {
		this.dataHora = LocalDateTime.now();
	}
	
}
