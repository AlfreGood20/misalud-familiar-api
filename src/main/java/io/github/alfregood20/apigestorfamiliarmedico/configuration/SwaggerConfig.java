package io.github.alfregood20.apigestorfamiliarmedico.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI personalizacionInfo(){
        return new OpenAPI()
                .info(new Info()
                        .title("Api MiSalud Familiar")
                        .description("""
                    <img src="/logo.svg" alt="Logo MiSalud Familiar" width="120" style="margin-bottom: 12px;" />
                    
                    Documentación interactiva de endpoints para el control de información médica familiar.
                    """)
                        .contact(new Contact()
                                .name("github: AlfreGood20")
                                .url("https://github.com/AlfreGood20/misalud-familiar-api")
                        )
                        .version("v.2")
                );
    }
}
