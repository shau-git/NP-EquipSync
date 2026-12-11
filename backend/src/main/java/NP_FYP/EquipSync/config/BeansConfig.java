package NP_FYP.EquipSync.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class BeansConfig {

    @Value("${cloudinary.api-key}") String apiKey;
    @Value("${cloudinary.cloud-name}") String cloudName;
    @Value("${cloudinary.api-secret}") String apiSecret;


    @Bean
    Cloudinary getCloudinary() {
        Map config = new HashMap<>();
        config.put("cloud_name", cloudName);
        config.put("api_key", apiKey);
        config.put("api_secret", apiSecret);
        config.put("secure", true);

        return new Cloudinary(config);
    }

    @Bean
    public AuditorAware<String> auditorAware() { // every time user perform an action or entity that extend base entity spring will do the rest, this is for @EntityListeners(AuditingEntityListener.class) in the User.java
        return new ApplicationAuditorAware();
    }
}
