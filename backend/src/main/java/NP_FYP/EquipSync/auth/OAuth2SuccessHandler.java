package NP_FYP.EquipSync.auth;

import NP_FYP.EquipSync.security.JwtUtils;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;

@Component
@Slf4j
//@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtils jwtUtils;
    private final String jwtCookieName;
    private final long jwtExpirationMs;
    private final String frontendUrl;
    private final UserRepository userRepository;

    // Manual Constructor Injection
    public OAuth2SuccessHandler(
            JwtUtils jwtUtils,
            @Value("${jwt.cookieName}") String jwtCookieName,
            @Value("${jwt.expirationMs}") long jwtExpirationMs,
            @Value("${app.frontend.url}") String frontendUrl,
            UserRepository userRepository
    ) {
        this.jwtUtils = jwtUtils;
        this.jwtCookieName = jwtCookieName;
        this.jwtExpirationMs = jwtExpirationMs;
        this.frontendUrl = frontendUrl;
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        // 1. Extract email from Google OidcUser / OAuth2User
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        // 2. Fetch user from DB
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalStateException("User verified by OAuth2 but not found in DB: " + email));

        // 3. Generate Custom JWT Token
        String token = jwtUtils.generateToken(user.getEmail(), user.getRoles());

        // 2. Build HTTP-Only SameSite Cookie
        ResponseCookie cookie = ResponseCookie.from(jwtCookieName, token)
                .httpOnly(true)                // Blocks JavaScript from reading the cookie (prevents XSS)
                .secure(false)                 // Set to 'true' in production when using HTTPS
                .path("/")                     // Cookie sent on all backend endpoints
                .maxAge(Duration.ofMillis(jwtExpirationMs).minusSeconds(60))      // Expiration in seconds, but makes the browser drop the cookie slightly before the JWT expires
                .sameSite("Lax")               // Controls cross-site cookie behavior
                .build();

        // 3. Add Set-Cookie header to HTTP response
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        log.info("i am logging in ....................");

        // 4. Clean Redirect to React (No tokens in the URL!)
        //String targetUrl = frontendUrl + "/";
        getRedirectStrategy().sendRedirect(request, response, frontendUrl);
    }

}
