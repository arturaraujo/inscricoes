let minhaConfirmacaoAtual = null;

    function confirmar(id, button) {
        // Desabilita o botão para evitar múltiplos cliques
        button.disabled = true;
        button.textContent = 'Confirmando...';
        
        // Marca esta como confirmação atual
        minhaConfirmacaoAtual = id;
        
        // Encontra o item da inscrição
        const inscricaoItem = button.closest('.inscricao-item');
        const accordionItem = button.closest('.accordion-item');
        const countBadge = accordionItem.querySelector('.count-badge');
        
        fetch('/confirmar/' + id, { 
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            }
        })
        .then(response => {
            if (response.ok) {
                // Remove localmente apenas para quem confirmou
                removerInscricaoLocalmente(id, inscricaoItem, countBadge);
                
                // Envia mensagem WebSocket para outros usuários
                if (stompClient && stompClient.connected) {
                    stompClient.send("/app/confirmar-inscricao", {}, JSON.stringify({
                        inscricaoId: id,
                        usuario: 'usuario_atual', // Será preenchido no servidor
                        timestamp: new Date().getTime()
                    }));
                }
            } else {
                // Reativa o botão em caso de erro
                button.disabled = false;
                button.textContent = 'Confirmar';
                alert('Erro ao confirmar inscrição');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            button.disabled = false;
            button.textContent = 'Confirmar';
            alert('Erro ao confirmar inscrição');
        });
    }

    function removerInscricaoLocalmente(inscricaoId, inscricaoItem, countBadge) {
        // Animação de fade out
        inscricaoItem.classList.add('fade-out');
        
        // Remove o item após a animação
        setTimeout(() => {
            inscricaoItem.remove();
            
            // Atualiza o contador
            if (countBadge) {
                const currentCount = parseInt(countBadge.textContent);
                countBadge.textContent = currentCount - 1;
                
                // Se não há mais itens, recarrega a página para atualizar o accordion
               /* if (currentCount - 1 === 0) {
                    setTimeout(() => {
                        location.reload();
                    }, 500);
                }*/
            }
        }, 300);
    }
    
    function desabilitarInscricaoLocalmente(inscricaoId, inscricaoItem, countBadge) {
        setTimeout(() => {
        	inscricaoItem.style.opacity = '0.25';
        	inscricaoItem.style.pointerEvents = 'none';
        	inscricaoItem.style.backgroundColor = '#f8f9fa';
            
        	const botao = inscricaoItem.querySelector('.btn-confirmar');
            if (botao) {
                botao.disabled = true;
            }
            
            // Atualiza o contador
            if (countBadge) {
                const currentCount = parseInt(countBadge.textContent);
                countBadge.textContent = currentCount - 1;
            }
        }, 300);
    }

    function removerInscricaoPorWebSocket(inscricaoId) {
        const inscricaoItem = document.querySelector(`[data-inscricao-id="${inscricaoId}"]`);
        if (inscricaoItem) {
            const accordionItem = inscricaoItem.closest('.accordion-item');
            const countBadge = accordionItem.querySelector('.count-badge');
            
            desabilitarInscricaoLocalmente(inscricaoId, inscricaoItem, countBadge);
        }
    }

    // WebSocket para atualizações em tempo real
    let socket = null;
    let stompClient = null;

    function connectWebSocket() {
        try {
            socket = new SockJS('/ws-inscricoes');
            stompClient = Stomp.over(socket);
            
            stompClient.connect({}, function(frame) {
                console.log('WebSocket conectado com sucesso!');
                
                stompClient.subscribe('/topic/inscricoes', function(message) {
                    const data = JSON.parse(message.body);
                    console.log('Atualização recebida:', data);
                    
                    // Se não foi esta sessão que confirmou, remove a inscrição
                    if (data.inscricaoId && data.inscricaoId !== minhaConfirmacaoAtual) {
                        removerInscricaoPorWebSocket(data.inscricaoId);
                    }
                    
                    // Limpa a confirmação atual após processar
                    minhaConfirmacaoAtual = null;
                });
            }, function(error) {
                console.log('Erro na conexão WebSocket:', error);
                // Tenta reconectar após 10 segundos
                setTimeout(connectWebSocket, 10000);
            });
        } catch (error) {
            console.log('Erro ao inicializar WebSocket:', error);
        }
    }
    
 // Pesquisa inteligente com fuzzy search
    function filtrarInscricoes() {
        const termo = document.getElementById('campoPesquisa').value.toLowerCase().trim();
        
        if (termo === '') {
            limparPesquisa();
            return;
        }
        
        const todasInscricoes = document.querySelectorAll('.inscricao-item');
        let encontrouResultados = false;
        
        todasInscricoes.forEach(item => {
            const nome = item.querySelector('strong').textContent.toLowerCase();
            const cidade = item.querySelector('span:nth-child(1)').textContent.toLowerCase();
            const paroquia = item.querySelector('span:nth-child(2)').textContent.toLowerCase();
            
            // Busca fuzzy no nome (permite pequenos erros de digitação)
            const correspondeNome = buscaFuzzy(nome, termo);
            const correspondeCidade = cidade.includes(termo);
            const correspondeParoquia = paroquia.includes(termo);
            
            if (correspondeNome || correspondeCidade || correspondeParoquia) {
                item.classList.remove('oculto');
                item.classList.add('destaque-pesquisa');
                
                // Destacar o texto correspondente
                destacarTexto(item, termo);
                encontrouResultados = true;
            } else {
                item.classList.add('oculto');
                item.classList.remove('destaque-pesquisa');
            }
        });
        
        // Mostrar/ocultar accordions baseado nos resultados
        const todosAccordions = document.querySelectorAll('.accordion-item');
        todosAccordions.forEach(accordion => {
            const itensVisiveis = accordion.querySelectorAll('.inscricao-item:not(.oculto)');
            const header = accordion.querySelector('.accordion-header');
            
            if (itensVisiveis.length > 0) {
                accordion.classList.remove('oculto');
                // Expande automaticamente accordions com resultados
                const collapse = accordion.querySelector('.accordion-collapse');
                if (collapse && collapse.classList.contains('collapse')) {
                    new bootstrap.Collapse(collapse, { toggle: false }).show();
                }
            } else {
                accordion.classList.add('oculto');
            }
        });
        
        // Mostrar mensagem se não encontrou resultados
        const mensagemResultados = document.getElementById('mensagemResultados');
        if (!encontrouResultados) {
            if (!mensagemResultados) {
                const mensagem = document.createElement('div');
                mensagem.id = 'mensagemResultados';
                mensagem.className = 'alert alert-warning mt-3';
                mensagem.innerHTML = `<i class="fas fa-search me-2"></i>Nenhum resultado encontrado para "<strong>${termo}</strong>"`;
                document.querySelector('.container').appendChild(mensagem);
            } else {
                mensagemResultados.innerHTML = `<i class="fas fa-search me-2"></i>Nenhum resultado encontrado para "<strong>${termo}</strong>"`;
            }
        } else if (mensagemResultados) {
            mensagemResultados.remove();
        }
    }

    // Busca fuzzy - permite pequenas diferenças (como Artur/Arthur)
    function buscaFuzzy(texto, termo) {
        if (texto.includes(termo)) return true;
        
        // Permite até 2 caracteres de diferença para nomes similares
        if (termo.length >= 3) {
            const distancia = calcularDistanciaLevenshtein(texto, termo);
            const maxDistancia = Math.floor(termo.length * 0.3); // 30% do tamanho do termo
            return distancia <= maxDistancia;
        }
        
        return false;
    }

    // Algoritmo de Levenshtein para calcular similaridade
    function calcularDistanciaLevenshtein(str1, str2) {
        const matrix = [];
        
        for (let i = 0; i <= str2.length; i++) {
            matrix[i] = [i];
        }
        
        for (let j = 0; j <= str1.length; j++) {
            matrix[0][j] = j;
        }
        
        for (let i = 1; i <= str2.length; i++) {
            for (let j = 1; j <= str1.length; j++) {
                if (str2.charAt(i - 1) === str1.charAt(j - 1)) {
                    matrix[i][j] = matrix[i - 1][j - 1];
                } else {
                    matrix[i][j] = Math.min(
                        matrix[i - 1][j - 1] + 1,
                        matrix[i][j - 1] + 1,
                        matrix[i - 1][j] + 1
                    );
                }
            }
        }
        
        return matrix[str2.length][str1.length];
    }

    // Destacar texto correspondente
    function destacarTexto(item, termo) {
        const elementosTexto = item.querySelectorAll('strong, span:not(.badge)');
        
        elementosTexto.forEach(elemento => {
            const textoOriginal = elemento.textContent;
            const regex = new RegExp(`(${termo})`, 'gi');
            const textoDestacado = textoOriginal.replace(regex, '<mark class="bg-warning">$1</mark>');
            elemento.innerHTML = textoDestacado;
        });
    }

    function limparPesquisa() {
        document.getElementById('campoPesquisa').value = '';
        
        const todasInscricoes = document.querySelectorAll('.inscricao-item');
        todasInscricoes.forEach(item => {
            item.classList.remove('oculto', 'destaque-pesquisa');
            // Restaurar texto original
            const elementosTexto = item.querySelectorAll('mark');
            elementosTexto.forEach(mark => {
                mark.outerHTML = mark.textContent;
            });
        });
        
        const todosAccordions = document.querySelectorAll('.accordion-item');
        todosAccordions.forEach(accordion => {
            accordion.classList.remove('oculto');
            // Recolher todos os accordions para estado inicial
            const collapse = accordion.querySelector('.accordion-collapse');
            if (collapse && collapse.classList.contains('show')) {
                new bootstrap.Collapse(collapse, { toggle: false }).hide();
            }
        });
        
        const mensagemResultados = document.getElementById('mensagemResultados');
        if (mensagemResultados) {
            mensagemResultados.remove();
        }
    }

    // Pesquisa rápida com Enter
    document.addEventListener('DOMContentLoaded', function() {
        const campoPesquisa = document.getElementById('campoPesquisa');
        if (campoPesquisa) {
            campoPesquisa.addEventListener('keypress', function(e) {
                if (e.key === 'Enter') {
                    filtrarInscricoes();
                }
            });
        }
    });

    // Conectar WebSocket quando a página carregar
    document.addEventListener('DOMContentLoaded', function() {
        // Aguarda um pouco para garantir que tudo carregou
        setTimeout(connectWebSocket, 1000);
        
        // Adiciona animação para a seta
        const accordionButtons = document.querySelectorAll('.accordion-button');
        accordionButtons.forEach(button => {
            button.addEventListener('click', function() {
                const icon = this.querySelector('.fa-chevron-right');
                if (icon) {
                    if (this.classList.contains('collapsed')) {
                        icon.style.transform = 'rotate(0deg)';
                    } else {
                        icon.style.transform = 'rotate(90deg)';
                    }
                }
            });
        });
    });

    // Tentar reconectar se a página ficar visível novamente
    document.addEventListener('visibilitychange', function() {
        if (!document.hidden && (stompClient === null || !stompClient.connected)) {
            connectWebSocket();
        }
    });