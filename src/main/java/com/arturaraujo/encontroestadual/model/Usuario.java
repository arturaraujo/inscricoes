package com.arturaraujo.encontroestadual.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "usuarios")
public class Usuario {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true, nullable = false)
	private String nome;

	private LocalDateTime dataCriacao;

	// Construtores
	public Usuario() {
		this.dataCriacao = LocalDateTime.now();
	}

	public Usuario(String nome) {
		this();
		this.nome = nome;
	}
}
