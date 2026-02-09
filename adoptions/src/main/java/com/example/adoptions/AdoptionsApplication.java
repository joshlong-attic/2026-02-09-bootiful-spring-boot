package com.example.adoptions;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.BeanRegistrar;
import org.springframework.beans.factory.BeanRegistry;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authorization.EnableMultiFactorAuthentication;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.GetExchange;

import javax.sql.DataSource;
import java.security.Principal;
import java.util.Map;

@EnableMultiFactorAuthentication(authorities = {
        FactorGrantedAuthority.OTT_AUTHORITY,
        FactorGrantedAuthority.PASSWORD_AUTHORITY
})
//@Import(MyBeanRegistrar.class)
@SpringBootApplication
public class AdoptionsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdoptionsApplication.class, args);
    }

    @Bean
    JdbcPostgresDialect jdbcPostgresDialect() {
        return JdbcPostgresDialect.INSTANCE;
    }

}

@Controller
@ResponseBody
class PrincipalController {

    @GetMapping("/")
    Map<String, String> me(Principal principal) {
        return Map.of("name", principal.getName());
    }
}


@Configuration
class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    JdbcUserDetailsManager jdbcUserDetailsManager(DataSource dataSource) {
        var j = new JdbcUserDetailsManager(dataSource);
        j.setEnableUpdatePassword(true);
        return j;
    }

    @Bean
    Customizer<HttpSecurity> httpSecurityCustomizer() {
        return http -> http
                .webAuthn(w -> w
                        .allowedOrigins("http://localhost:8080")
                        .rpName("bootiful")
                        .rpId("localhost")
                )
                .oneTimeTokenLogin(ott -> ott
                        .tokenGenerationSuccessHandler((request, response, oneTimeToken) -> {

                            response.getWriter().println("you've got console mail!");
                            response.setContentType(MediaType.TEXT_PLAIN_VALUE);

                            IO.println("please goto http://localhost:8080/login/ott?token=" + oneTimeToken.getTokenValue());

                        }));
    }

}


// ApplicationContext (ApplicationContextInitializer..)
// -> 0. ingest (xml, component scanning, java config, BeanRegistrar)
// -> 1. BeanDefinition (BeanFactoryPostProcessor)
// -> 2. Beans
// -> 3. run!


class MyBeanRegistrar implements BeanRegistrar {

    @Override
    public void register(@NonNull BeanRegistry registry, @NonNull Environment env) {
        for (var i = 0; i < 10; i++) {
            var ctr = i;
            registry.registerBean(GreetingsRunner.class, spec -> spec
                    .supplier(context -> new GreetingsRunner(
                            context.bean(DataSource.class),
                            ctr)));
        }
    }
}

@RestController
class Foo {

    @GetExchange("/hi")
    String hi() {
        return "hi";
    }
}

class GreetingsRunner implements ApplicationRunner {

    private final int counter;

    GreetingsRunner(DataSource dataSource, int counter) {
        this.counter = counter;
        IO.println("ds: " + dataSource);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        IO.println("hello world #" + this.counter);
    }
}

@Configuration
class AppConfiguration {


}