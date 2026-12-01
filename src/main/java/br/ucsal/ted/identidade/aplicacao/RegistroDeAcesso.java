package br.ucsal.ted.identidade.aplicacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * LOGIN vai para o ms-auditoria em nome do próprio usuário (com o token que acabou de receber).
 * LOGIN_FALHO fica só no log: não há token e o POST /api/auditoria/eventos exige autenticação.
 */
@Component
public class RegistroDeAcesso {

    private static final Logger log = LoggerFactory.getLogger(RegistroDeAcesso.class);

    private final RestClient cliente;
    private final boolean habilitada;
    private final String url;

    public RegistroDeAcesso(@LoadBalanced RestClient.Builder restClientBuilderBalanceado,
                            @Value("${app.auditoria.habilitada:true}") boolean habilitada,
                            @Value("${app.auditoria.url:http://ms-auditoria/api/auditoria/eventos}") String url) {
        this.cliente = restClientBuilderBalanceado.clone().build();
        this.habilitada = habilitada;
        this.url = url;
    }

    public void sucesso(Long usuarioId, String login, String perfis, String token) {
        log.info("LOGIN usuario={} id={} perfis={}", login, usuarioId, perfis);
        if (!habilitada) {
            return;
        }
        try {
            cliente.post().uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(Map.of("acao", "LOGIN", "entidade", "Usuario", "idRegistro", usuarioId))
                    .retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("Não foi possível enviar LOGIN ao ms-auditoria: {}", e.getMessage());
        }
    }

    public void falha(String login) {
        log.warn("LOGIN_FALHO usuario={}", login);
    }
}
