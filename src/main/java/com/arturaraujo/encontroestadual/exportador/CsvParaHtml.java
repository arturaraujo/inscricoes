package com.arturaraujo.encontroestadual.exportador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

public class CsvParaHtml {

    public static void main(String[] args) {
        String csvPath = "C:\\Users\\artur\\OneDrive\\Desktop\\inscricoes.csv";   // caminho do CSV
        String htmlPath = "C:\\Users\\artur\\OneDrive\\Desktop\\inscricoes.html"; // saída HTML

        try {
            List<String> linhas = Files.readAllLines(Paths.get(csvPath));
            linhas.removeIf(String::isBlank);
            Collections.sort(linhas); // ordena alfabeticamente pelo nome

            StringBuilder html = new StringBuilder();

            html.append("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Lista de Inscrições</title>
                    <style>
                        body {
                            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                            background: #fafafa;
                            color: #222;
                            padding: 40px;
                            line-height: 1.6;
                        }
                        .indice-principal {
                            font-size: 40px;
                            font-weight: 800;
                            margin-top: 10px;
                            margin-bottom: 10px;
                            color: #111;
                            letter-spacing: -2px;
                        }
                        .indice-secundario {
                            font-size: 20px;
                            font-weight: 700;
                            margin-top: 5px;
                            margin-bottom: 5px;
                            color: #333;
                        }
                        .linha {
                            margin-left: 30px;
                            font-size: 12px;
                            color: #444;
                            padding: 4px 8px;
                            border-radius: 6px;
                            display: block;
                            margin-bottom: 2px;
                        }
                        .sem-almoco {
                            background-color: rgba(0, 180, 0, 0.1);
                        }
                        .nao-confirmada {
                            background-color: rgba(255, 0, 0, 0.12);
                        }
                    </style>
                </head>
                <body>
            """);

            String ultimaLetraPrincipal = "";
            String ultimoIndiceSecundario = "";

            for (String linha : linhas) {
                String[] partes = linha.split(",", -1); // preserva colunas vazias
                if (partes.length < 4) continue; // ignora linhas incompletas

                String nome = partes[3].trim();
                String status = partes[4].trim();

                if (nome.isEmpty()) continue;

                // Índice especial para "Maria"
                String indiceSecundario;
                if (nome.startsWith("Maria ")) {
                    int espaco = nome.indexOf(' ');
                    if (espaco > -1 && espaco + 1 < nome.length()) {
                        indiceSecundario = "Maria " + nome.substring(espaco + 1, espaco + 2).toUpperCase();
                    } else {
                        indiceSecundario = "Maria";
                    }
                } else {
                    indiceSecundario = nome.substring(0, Math.min(2, nome.length())).toUpperCase();
                }

                // Índice principal (primeira letra)
                String letraPrincipal = indiceSecundario.substring(0, 1).toUpperCase();

                if (!letraPrincipal.equals(ultimaLetraPrincipal)) {
                    html.append("<div class='indice-principal'>").append(letraPrincipal).append("</div>\n");
                    ultimaLetraPrincipal = letraPrincipal;
                    ultimoIndiceSecundario = "";
                }

                if (!indiceSecundario.equals(ultimoIndiceSecundario)) {
                    html.append("<div class='indice-secundario'>").append(indiceSecundario).append("</div>\n");
                    ultimoIndiceSecundario = indiceSecundario;
                }

                // Define a classe de cor
                String classe = "linha";
                if (status.equalsIgnoreCase("Sem Almoço")) {
                    classe += " sem-almoco";
                } else if (status.equalsIgnoreCase("Não Confirmada") || status.equalsIgnoreCase("Nao Confirmada")) {
                    classe += " nao-confirmada";
                }

                html.append("<div class='").append(classe).append("'>")
                    .append(nome)
                    .append("</div>\n");
            }

            html.append("</body></html>");

            Files.writeString(Paths.get(htmlPath), html.toString());
            System.out.println("✅ HTML gerado com sucesso: " + htmlPath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
