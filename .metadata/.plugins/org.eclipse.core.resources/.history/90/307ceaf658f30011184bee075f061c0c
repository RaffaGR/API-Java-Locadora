package br.com.locadora.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.locadora.model.Perfil;
import br.com.locadora.model.Usuario;
import br.com.locadora.repository.UsuarioRepository;

// SERVICE - RF01 (login) e RF03 (controle de permissões)
// Como funciona: no login geramos um TOKEN aleatório e guardamos no usuário.
// Nas próximas requisições o Postman manda esse token no header "token".
// Aqui descobrimos QUEM é o dono do token e se o PERFIL dele pode fazer a operação.
@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;

    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR: não fazemos "new UsuarioRepository()".
    // O Spring cria o repository e entrega pronto aqui quando cria este service.
    public AutenticacaoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // RF01: confere e-mail e senha e gera um token novo
    public Usuario login(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new SecurityException("E-mail ou senha inválidos"));
        if (!usuario.getSenha().equals(senha)) {
            throw new SecurityException("E-mail ou senha inválidos");
        }
        usuario.setToken(UUID.randomUUID().toString());   // O token funciona como um "crachá" temporário. 
        //Depois de provar quem é no login, o cliente envia apenas esse token nas próximas requisições.
        usuarioRepository.save(usuario);
        return usuario;
    }

    // Descobre QUEM está chamando pelo token (serve para qualquer perfil)
    public Usuario usuarioLogado(String token) {
        Usuario usuario = usuarioRepository.findByToken(token)
                .orElseThrow(() -> new SecurityException("Token inválido. Faça login em POST /usuarios/login"));
        return usuario;
    }

    // RF03: só deixa passar se o perfil do usuário estiver entre os permitidos.
    // "Perfil... permitidos" = pode passar 1 ou vários perfis (vira um array Perfil[])
    public Usuario exigirPerfil(String token, Perfil... permitidos) {
        Usuario usuario = usuarioLogado(token);
        for (Perfil perfil : permitidos) {
            if (usuario.getPerfil() == perfil) {
                return usuario;
            }
        }
        throw new SecurityException("Acesso negado: o perfil " + usuario.getPerfil() + " não pode fazer esta operação");
    }
}