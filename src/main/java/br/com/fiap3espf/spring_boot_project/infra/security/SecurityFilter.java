package br.com.fiap3espf.spring_boot_project.infra.security;

import br.com.fiap3espf.spring_boot_project.domain.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        System.out.println("🔎 [SecurityFilter] Request path: " + requestPath);

        // liberar health-check e login sem necessidade de token
        if (requestPath.startsWith("/login") || requestPath.startsWith("/health-check")) {
            System.out.println("✅ Rota pública liberada: " + requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        String token = recuperarToken(request);

        if (token != null) {
            try {
                System.out.println("🔑 Token recebido: " + token);
                String subject = tokenService.getSubject(token);
                System.out.println("👤 Usuário autenticado via token: " + subject);

                UserDetails usuario = usuarioRepository.findByLogin(subject);
                if (usuario != null) {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    System.out.println("⚠️ Usuário não encontrado no banco para o token!");
                }

            } catch (RuntimeException e) {
                System.out.println("❌ Erro ao validar token: " + e.getMessage());
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Token inválido ou expirado!");
                return;
            }
        } else {
            System.out.println("🚫 Nenhum token encontrado no header Authorization!");
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.replace("Bearer ", "");
        }
        return null;
    }
}
