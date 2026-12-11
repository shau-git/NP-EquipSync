package NP_FYP.EquipSync.security;

import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final UserRepository userRepo;

    /**
     * Authenticates each incoming request using the JWT, if one is present.
     * Reads the token from the HttpOnly cookie (or the Authorization header as a fallback),
     * validates its signature and expiry, extracts the user's email, and loads the user's
     * current authorities from the database to populate the {@code SecurityContext}.
     * If the token is missing or invalid, no authentication is set and the request
     * continues as anonymous, so Spring Security will reject it if the endpoint is protected.
     * The request is always passed on to the next filter in the chain.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)  throws ServletException, IOException {

        // Parse the JWT from the incoming request cookie or Authorization header
        String token = this.jwtUtils.parseJwt(request);;

        // Validate token signature and expiration before extracting claims
        if (token != null && this.jwtUtils.validateToken(token)) {

            // 1. Extract user email (subject) from the validated JWT
            String email = this.jwtUtils.getEmailFromToken(token);
/*
            // 2. Extract string roles directly from JWT claims
            List<String> roleClaims = jwtUtils.getRolesFromToken(token);

            // 3. Map claims to SimpleGrantedAuthority objects
            List<SimpleGrantedAuthority> authorities = roleClaims.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();
*/
            // 2. Fetch the latest user record from DB so role changes apply immediately
            this.userRepo.findByEmailIgnoreCase(email).ifPresent(user -> {

                // 3. Build authentication token using live authorities from the User entity
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(email, null, user.getAuthorities());

                // 4. Store the authenticated user in Spring SecurityContext for this request
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });

        }

        // Continue down the filter chain
        filterChain.doFilter(request, response);
    }
}
