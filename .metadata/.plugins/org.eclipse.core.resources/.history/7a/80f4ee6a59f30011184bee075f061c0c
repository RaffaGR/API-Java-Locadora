package br.com.locadora.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.UsuarioRepository;

// SERVICE - RF01 (cadastro), RF02 (perfil) e RF03 (troca de perfil pelo ADMIN)
// SERVICE = onde ficam as REGRAS DE NEGÓCIO (validações, decisões).
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // RF01: cadastro público. Todo mundo que se cadastra vira CLIENTE.
    public Usuario cadastrar(Usuario novo) {
        if (novo.getNome() == null || novo.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (novo.getEmail() == null || novo.getEmail().isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório");
        }
        if (novo.getSenha() == null || novo.getSenha().length() < 4) {
            throw new IllegalArgumentException("A senha precisa ter pelo menos 4 caracteres");
        }
        if (usuarioRepository.existsByEmail(novo.getEmail())) {
            throw new IllegalArgumentException("E-mail já cadastrado");
        }
        novo.setPerfil(Perfil.CLIENTE);   // segurança: mesmo que mandem "ADMIN" no JSON, vira CLIENTE
        return usuarioRepository.save(novo);
    }

    // RF02: atualiza SÓ os campos permitidos (perfil, e-mail e token não mudam por aqui)
    public Usuario atualizar(Usuario logado, Usuario dados) {
        if (dados.getNome() != null && !dados.getNome().isBlank()) {
            logado.setNome(dados.getNome());
        }
        if (dados.getTelefone() != null) {
            logado.setTelefone(dados.getTelefone());
        }
        if (dados.getEndereco() != null) {
            logado.setEndereco(dados.getEndereco());
        }
        if (dados.getSenha() != null && dados.getSenha().length() >= 4) {
            logado.setSenha(dados.getSenha());
        }
        return usuarioRepository.save(logado);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário " + id + " não encontrado"));
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // RF03: o ADMIN promove/rebaixa alguém (ex.: CLIENTE -> OPERADOR)
    public Usuario alterarPerfil(Long id, Perfil novoPerfil) {
        Usuario usuario = buscarPorId(id);
        usuario.setPerfil(novoPerfil);
        return usuarioRepository.save(usuario);
    }
}