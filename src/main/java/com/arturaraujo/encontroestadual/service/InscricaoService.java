package com.arturaraujo.encontroestadual.service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.arturaraujo.encontroestadual.model.ConfirmacaoLog;
import com.arturaraujo.encontroestadual.model.Inscricao;
import com.arturaraujo.encontroestadual.repository.ConfirmacaoLogRepository;
import com.arturaraujo.encontroestadual.repository.InscricaoRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

@Service
public class InscricaoService {
    
    @Autowired
    private InscricaoRepository inscricaoRepository;
    
    @Autowired
    private ConfirmacaoLogRepository confirmacaoLogRepository;
    
    public List<Inscricao> getInscricoesNaoConfirmadas() {
        return inscricaoRepository.findByConfirmadoFalseOrderByNomeCompleto();
    }
    
    public List<Inscricao> getInscricoesConfirmadasPorData() {
        return inscricaoRepository.findByConfirmadoTrueOrderByDataConfirmacaoDesc();
    }
    
    public List<Inscricao> getInscricoesConfirmadasPorNome() {
        return inscricaoRepository.findByConfirmadoTrueOrderByNomeCompleto();
    }
    
    public List<Inscricao> getInscricoesPorCidade() {
        return inscricaoRepository.findByConfirmadoFalseOrderByCidadeAscParoquiaAscNomeCompletoAsc();
    }
    
    public Map<String, List<Inscricao>> getInscricoesAgrupadasPorLetra() {
        List<Inscricao> inscricoes = getInscricoesNaoConfirmadas();
        Map<String, List<Inscricao>> agrupadas = new TreeMap<>();
        
        for (Inscricao inscricao : inscricoes) {
            String primeiraLetra = inscricao.getNomeCompleto().substring(0, 1).toUpperCase();
            agrupadas.computeIfAbsent(primeiraLetra, k -> new ArrayList<>()).add(inscricao);
        }
        
        return agrupadas;
    }
    
    public Map<String, List<Inscricao>> getInscricoesAgrupadasPorCidade() {
        List<Inscricao> inscricoes = getInscricoesPorCidade();
        Map<String, List<Inscricao>> agrupadas = new TreeMap<>();
        
        for (Inscricao inscricao : inscricoes) {
            String cidade = inscricao.getCidade();
            agrupadas.computeIfAbsent(cidade, k -> new ArrayList<>()).add(inscricao);
        }
        
        agrupadas.values().forEach(lista -> 
	        lista.sort(Comparator.comparing(Inscricao::getNomeCompleto))
	    );
        
        return agrupadas;
    }
    
    public void confirmarInscricao(Long id, String usuario) {
        Optional<Inscricao> optional = inscricaoRepository.findById(id);
        if (optional.isPresent()) {
            Inscricao inscricao = optional.get();
            inscricao.setConfirmado(true);
            inscricao.setDataConfirmacao(LocalDateTime.now());
            inscricao.setConfirmadoPor(usuario);
            inscricaoRepository.save(inscricao);
            
            // Log da confirmação
            ConfirmacaoLog log = new ConfirmacaoLog();
            log.setInscricaoId(inscricao.getId());
            log.setNomeCompleto(inscricao.getNomeCompleto());
            log.setAcao("CONFIRMAR");
            log.setUsuario(usuario);
            confirmacaoLogRepository.save(log);
        }
    }
    
    public void desfazerConfirmacao(Long id, String usuario) {
        Optional<Inscricao> optional = inscricaoRepository.findById(id);
        if (optional.isPresent()) {
            Inscricao inscricao = optional.get();
            inscricao.setConfirmado(false);
            inscricao.setDataConfirmacao(null);
            inscricao.setConfirmadoPor(null);
            inscricaoRepository.save(inscricao);
            
            // Log do desfazer
            ConfirmacaoLog log = new ConfirmacaoLog();
            log.setInscricaoId(inscricao.getId());
            log.setNomeCompleto(inscricao.getNomeCompleto());
            log.setAcao("DESFAZER");
            log.setUsuario(usuario);
            confirmacaoLogRepository.save(log);
        }
    }
    
    public void importarCSV(MultipartFile file) throws IOException, CsvValidationException {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String[] nextLine;
            boolean firstLine = true;
            
            while ((nextLine = reader.readNext()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Pular cabeçalho
                }
                
                if (nextLine.length >= 7) {
                    Inscricao inscricao = new Inscricao();
                    inscricao.setNomeCompleto(nextLine[1].trim());
                    inscricao.setTelefone(nextLine[2].trim());
                    inscricao.setParoquia(nextLine[3].trim());
                    inscricao.setCidade(nextLine[4].trim());
                    inscricao.setPixVerificado(nextLine[5].trim());
                    
                    // Verificar se é sem almoço
                    if (nextLine[6] != null && nextLine[6].toUpperCase().contains("SEM ALMOÇO")) {
                        inscricao.setSemAlmoco(true);
                    }
                    
                    inscricaoRepository.save(inscricao);
                }
            }
        }
    }

	public void truncate() {
		inscricaoRepository.deleteAll();
	}
}