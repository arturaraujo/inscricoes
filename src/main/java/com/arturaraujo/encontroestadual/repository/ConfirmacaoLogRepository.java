package com.arturaraujo.encontroestadual.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arturaraujo.encontroestadual.model.ConfirmacaoLog;

public interface ConfirmacaoLogRepository extends JpaRepository<ConfirmacaoLog, Long> {
	
    List<ConfirmacaoLog> findByOrderByDataHoraDesc();
    
}