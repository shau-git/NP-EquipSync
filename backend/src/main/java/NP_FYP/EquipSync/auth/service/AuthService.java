package NP_FYP.EquipSync.auth.service;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    private final boolean secure;
    private final String jwtCookieName;

    // constructor injection
    public AuthService(
            @Value("${jwt.cookieName}") String jwtCookieName,
            @Value("${app.cookiie.secure:false}") boolean secure) {
        this.jwtCookieName = jwtCookieName;
        this.secure = secure;
    }

    public ResponseCookie createLogoutCookie() {
        return ResponseCookie.from(jwtCookieName, "")
                .httpOnly(true)
                .secure(secure)    // Set to  'false' in dev& test , 'true' in production
                .path("/")
                .maxAge(0)  // Immediately expires the cookie
                .sameSite("Lax")
                .build();
    }
}
