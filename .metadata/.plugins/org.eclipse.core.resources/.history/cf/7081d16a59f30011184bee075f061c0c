package br.com.locadora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// Classe principal: o programa COMEÇA aqui (método main).
// @SpringBootApplication = liga o Spring Boot. Ele procura todas as classes marcadas com
//   @RestController, @Service, @Component... dentro de br.com.locadora (e subpacotes),
//   cria UM objeto de cada e entrega um para o outro (injeção de dependência).
// @EnableScheduling = liga as tarefas automáticas (@Scheduled). (parte do matheus)

@SpringBootApplication
@EnableScheduling
public class LocadoraApplication {

    public static void main(String[] args) {
        // Sobe o servidor web (Tomcat embutido) na porta 8080 e conecta no banco H2
        SpringApplication.run(LocadoraApplication.class, args);
    }

}