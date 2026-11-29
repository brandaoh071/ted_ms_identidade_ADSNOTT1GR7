package br.ucsal.ted.identidade.aplicacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RegistroDeAcesso {

    private static final Logger log = LoggerFactory.getLogger(RegistroDeAcesso.class);

    public void sucesso(Long usuarioId, String login, String perfis) {
        log.info("LOGIN usuario={} id={} perfis={}", login, usuarioId, perfis);
    }

    public void falha(String login) {
        log.warn("LOGIN_FALHO usuario={}", login);
    }
}
