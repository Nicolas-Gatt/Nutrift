package br.com.nutrifit.service;

import br.com.nutrifit.exception.EntidadeNaoEncontradaException;
import br.com.nutrifit.exception.RegraNegocioException;
import br.com.nutrifit.model.entity.Usuario;
import br.com.nutrifit.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado com o ID: " + id));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado com o e-mail: " + email));
    }

    @Transactional(readOnly = true)
    public Usuario autenticar(String email, String senha) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (passwordEncoder.matches(senha, usuario.getSenha())) {
                return usuario;
            }
        }
        return null;
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        validarEmailUnico(usuario.getEmail(), usuario.getId());
        
        // Criptografar senha se fornecida e não for já um hash BCrypt
        if (usuario.getSenha() != null && !usuario.getSenha().trim().isEmpty()) {
            if (!usuario.getSenha().startsWith("$2a$") && !usuario.getSenha().startsWith("$2b$")) {
                usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
            }
        }

        // Se o usuário não tiver tipo definido, padroniza como CLIENTE
        if (usuario.getTipoUsuario() == null) {
            usuario.setTipoUsuario(br.com.nutrifit.model.entity.TipoUsuario.CLIENTE);
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario usuarioAtualizado) {
        Usuario usuarioExistente = buscarPorId(id);
        
        validarEmailUnico(usuarioAtualizado.getEmail(), id);

        usuarioExistente.setNome(usuarioAtualizado.getNome());
        usuarioExistente.setEmail(usuarioAtualizado.getEmail());
        
        // Só atualiza a senha se ela não for nula ou vazia e a criptografa
        if (usuarioAtualizado.getSenha() != null && !usuarioAtualizado.getSenha().trim().isEmpty()) {
            String novaSenha = usuarioAtualizado.getSenha();
            if (!novaSenha.startsWith("$2a$") && !novaSenha.startsWith("$2b$")) {
                novaSenha = passwordEncoder.encode(novaSenha);
            }
            usuarioExistente.setSenha(novaSenha);
        }

        usuarioExistente.setTelefone(usuarioAtualizado.getTelefone());
        usuarioExistente.setDataNascimento(usuarioAtualizado.getDataNascimento());
        usuarioExistente.setTipoUsuario(usuarioAtualizado.getTipoUsuario());
        usuarioExistente.setPlano(usuarioAtualizado.getPlano());
        usuarioExistente.setPesoAtual(usuarioAtualizado.getPesoAtual());
        usuarioExistente.setAltura(usuarioAtualizado.getAltura());
        usuarioExistente.setPesoMeta(usuarioAtualizado.getPesoMeta());
        usuarioExistente.setMetaCalorias(usuarioAtualizado.getMetaCalorias());
        usuarioExistente.setMetaAgua(usuarioAtualizado.getMetaAgua());

        return usuarioRepository.save(usuarioExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    private void validarEmailUnico(String email, Long id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            // Se IDs forem diferentes, significa que outro usuário já está usando este e-mail
            if (id == null || !usuarioOpt.get().getId().equals(id)) {
                throw new RegraNegocioException("Já existe um usuário cadastrado com o e-mail: " + email);
            }
        }
    }
}
