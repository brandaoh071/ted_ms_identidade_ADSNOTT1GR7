package br.ucsal.ted.identidade.web;

import br.ucsal.ted.compartilhado.seguranca.UsuarioLogado;
import br.ucsal.ted.identidade.api.NomePerfil;
import br.ucsal.ted.identidade.aplicacao.UsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * Contas de acesso, chamadas pelo ms-pessoas ao cadastrar/inativar/reativar docentes e discentes
 * (no monólito era a interface UsuarioApi, em memória). O JWT do usuário logado é repassado.
 */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasAnyRole('ADMIN', 'COLABORADOR')")
public class UsuarioController {

    /** email vem do ms-pessoas mas não é guardado aqui (a conta só tem login/senha/perfis). */
    public record CriarContaRequest(@NotBlank @Size(max = 100) String login, String email,
                                    @NotBlank String senha, @NotEmpty Set<NomePerfil> perfis) {
    }

    public record ContaCriadaResponse(Long id) {
    }

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaCriadaResponse criar(@Valid @RequestBody CriarContaRequest request) {
        if (!ehAdmin() && !request.perfis().equals(Set.of(NomePerfil.USUARIO))) {
            throw new AccessDeniedException("Colaborador só cria contas com perfil USUARIO");
        }
        return new ContaCriadaResponse(service.criarConta(request.login().trim(), request.senha(), request.perfis()));
    }

    @PatchMapping("/{id}/inativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        exigirPermissaoSobre(id);
        service.desativarConta(id);
    }

    @PatchMapping("/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativar(@PathVariable Long id) {
        exigirPermissaoSobre(id);
        service.reativarConta(id);
    }

    private void exigirPermissaoSobre(Long id) {
        if (!ehAdmin() && !service.contaSomenteDeUsuario(id)) {
            throw new AccessDeniedException("Colaborador só gerencia contas com perfil USUARIO");
        }
    }

    private static boolean ehAdmin() {
        return UsuarioLogado.atual().ehAdministrador();
    }
}
