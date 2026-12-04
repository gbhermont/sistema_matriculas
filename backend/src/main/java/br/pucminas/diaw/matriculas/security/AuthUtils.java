package br.pucminas.diaw.matriculas.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Utilitário para obter o usuário autenticado no contexto de segurança. */
public final class AuthUtils {

    private AuthUtils() {
    }

    public static UsuarioPrincipal usuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new IllegalStateException("Nenhum usuário autenticado no contexto.");
        }
        return principal;
    }

    public static String idUsuarioLogado() {
        return usuarioLogado().getId();
    }
}
