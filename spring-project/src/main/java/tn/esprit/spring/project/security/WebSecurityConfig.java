package tn.esprit.spring.project.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Arrays;
import tn.esprit.spring.project.security.jwt.AuthEntryPointJwt;
import tn.esprit.spring.project.security.jwt.AuthTokenFilter;
import tn.esprit.spring.project.security.services.UserDetailsServiceImpl;

@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> 
            auth
               .requestMatchers("/engine-rest/**").permitAll()
            // Camunda Web Apps (Tasklist, Cockpit)
                .requestMatchers("/camunda/**" ,"/camunda/app/**", "/camunda/lib/**", "/camunda/api/**", "/camunda/assets/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/camunda/history/process-instance/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/camunda/history/process-instances").permitAll()
                .requestMatchers("/api/candidatures/history/**").permitAll()

                


                
                // Auth public APIs
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/tests/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/tests/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/tests/**").permitAll()                
                .requestMatchers("/api/candidatures/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/candidatures/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/candidatures/deleteAll").permitAll()
                .requestMatchers("/api/report/download").permitAll()
                

                
                .requestMatchers(HttpMethod.POST, "/api/auth/signup", "/api/auth/signin", "/error").permitAll()
        
                // Autres
                .requestMatchers("/api/auth/AllUsers").hasAnyRole("ADMIN", "MANAGER", "RH", "Expert")
                .requestMatchers("/api/auth/updateRole/**").hasRole("ADMIN")
                .requestMatchers("/api/auth/updateUser/**").hasRole("ADMIN")
                .requestMatchers("/api/auth/deleteUser/**").hasRole("ADMIN")
                .requestMatchers("/api/auth/users/experts/**").permitAll()
                .requestMatchers("/candidature/**").permitAll()
                .requestMatchers("/candidature/candidatures-stats").permitAll()
                .requestMatchers("/api/roles/**").permitAll()
                .requestMatchers("/notifications/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/candidature/**").permitAll()
                .requestMatchers("/api/candidatures/submit").permitAll()
                .requestMatchers("/api/candidatures/AllCandidatures").permitAll()
                .requestMatchers("/api/candidatures/cv/{filename:.+}").permitAll()
                .requestMatchers("/api/candidatures/preselection").permitAll()
                .requestMatchers("/api/candidatures/proposition/{email}").permitAll()
                .requestMatchers(HttpMethod.DELETE,"/api/affectations/deleteAll").permitAll()
                .requestMatchers("/api/candidatures/preselectionnees/non-affectees/**").permitAll()


                .requestMatchers("/api/entretiens/**").permitAll()
                .requestMatchers(HttpMethod.DELETE,"/api/entretiens/deleteAll").permitAll()

                .requestMatchers("/api/resultats/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/resultats/evaluation").permitAll()

                .requestMatchers("/api/demandes-expert/**").hasAnyRole("ADMIN", "EXPERT_TECHNIQUE","RH")
                .requestMatchers(HttpMethod.POST, "/api/demandes-expert/mesDemandes").hasAnyRole("ADMIN", "EXPERT_TECHNIQUE","RH")
                .requestMatchers("/api/affectations/**").hasAnyRole("ADMIN", "EXPERT_TECHNIQUE","RH")


                

                .requestMatchers(HttpMethod.GET,  "/api/experts/requests").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/experts/requests").permitAll()

                .requestMatchers("/api/tests").permitAll()
                .requestMatchers("/api/entretiens").permitAll()
                .requestMatchers("/entretiens/planifier/**").permitAll()
                .requestMatchers("/entretiens/noter/**").permitAll()
                
                .requestMatchers(HttpMethod.PUT, "/offres/**").hasAnyRole("ADMIN", "RH")
                .requestMatchers("/api/projets/**").permitAll()

                .requestMatchers("/api/dashboard/**").permitAll()
                .requestMatchers("/api/dashboard/process-status").permitAll()
                .requestMatchers("/api/offres/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/offres/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/offres/**").permitAll()

        
                .anyRequest().authenticated()
        );
        
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
    
        return http.build();
    }
    

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(Arrays.asList(
            "http://localhost:4200",
            "http://localhost:4300"
          ));
                  config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        source.registerCorsConfiguration("/**", config);
        return source;
    }
    



    


 
}
