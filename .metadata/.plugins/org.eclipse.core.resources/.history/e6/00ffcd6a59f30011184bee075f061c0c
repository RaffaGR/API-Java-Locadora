package br.com.locadora;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.UsuarioRepository;

// Cria os primeiros usuários quando o banco está vazio.
// Sem isso ninguém conseguiria cadastrar livros: só ADMIN pode, e o cadastro público cria só CLIENTE.
// "implements CommandLineRunner" = o Spring chama o método run() UMA vez, logo depois de subir.
@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;

    public DadosIniciais(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Administrador", "admin@locadora.com", "admin123", Perfil.ADMIN));
            usuarioRepository.save(new Usuario("Operador do Balcão", "operador@locadora.com", "op123", Perfil.OPERADOR));
            Log.registrar("INICIO", "Criados: admin@locadora.com / admin123  e  operador@locadora.com / op123");
        }
        Log.registrar("INICIO", "API no ar em http://localhost:8080  |  Banco: http://localhost:8080/h2-console");
    }
}