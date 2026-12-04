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
@Table(name = "inscricoes")
public class Inscricao {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nomeCompleto;
    
    private String telefone;
    private String paroquia;
    private String cidade;
    
    @Column(name = "pix_verificado")
    private String pixVerificado;
    
    @Column(name = "sem_almoco")
    private Boolean semAlmoco = false;
    
    private Boolean confirmado = false;
    
    private LocalDateTime dataConfirmacao;
    
    private String confirmadoPor;

}
