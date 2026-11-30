package com.plataforma_academica.plataforma.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.security.OAuth2ExchangeCodeService;
import com.plataforma_academica.plataforma.service.UsuarioService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handler de sucesso OAuth2 seguro:
 * valida {@code email_verified} quando informado pelo provedor, emite código temporário
 * de uso único e redireciona sem expor PII ou tokens na URL.
 */
@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UsuarioService usuarioService;
    private final OAuth2ExchangeCodeService exchangeCodeService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            UsuarioService usuarioService,
            OAuth2ExchangeCodeService exchangeCodeService,
            @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl) {
        this.usuarioService = usuarioService;
        this.exchangeCodeService = exchangeCodeService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)
                || !(authentication.getPrincipal() instanceof OAuth2User principal)) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?oauth=erro&motivo=autenticacao-invalida");
            return;
        }

        String email = principal.getAttribute("email");
        String nome = principal.getAttribute("name");
        Object emailVerifiedAttr = principal.getAttribute("email_verified");

        if (email == null || email.isBlank()) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?oauth=erro&motivo=email-nao-disponivel");
            return;
        }

        // Previne pre-account takeover quando o provedor informa explicitamente e-mail não verificado
        if (emailVerifiedAttr instanceof Boolean verified && !verified) {
            getRedirectStrategy().sendRedirect(request, response,
                    frontendUrl + "/login?oauth=erro&motivo=email-nao-verificado");
            return;
        }

        Usuario usuario = usuarioService.loginSocial(email, nome);
        String exchangeCode = exchangeCodeService.issueCode(usuario.getId());
        String provider = oauthToken.getAuthorizedClientRegistrationId();

        String target = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("oauth", "sucesso")
                .queryParam("provider", provider)
                .queryParam("code", exchangeCode)
                .build().encode().toUriString();
        getRedirectStrategy().sendRedirect(request, response, target);
    }
}
