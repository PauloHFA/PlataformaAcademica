package com.plataforma_academica.plataforma.service;

import java.util.UUID;

import com.plataforma_academica.plataforma.dto.PostagemDTO;
import com.plataforma_academica.plataforma.dto.PostagemResponseDTO;
import com.plataforma_academica.plataforma.mapper.PostagemMapper;
import com.plataforma_academica.plataforma.model.Plataforma;
import com.plataforma_academica.plataforma.model.Postagem;
import com.plataforma_academica.plataforma.model.Usuario;
import com.plataforma_academica.plataforma.repository.PlataformaRepository;
import com.plataforma_academica.plataforma.repository.PostagemRepository;
import com.plataforma_academica.plataforma.repository.UsuarioRepository;
import com.plataforma_academica.plataforma.repository.CurtidaRepository;
import com.plataforma_academica.plataforma.repository.ComentarioRepository;
import com.plataforma_academica.plataforma.model.Curtida;
import com.plataforma_academica.plataforma.security.CurrentUserSecurity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementação do serviço de postagens sociais.
 * 
 * Camada: Application Service
 * Responsabilidades: Criar, listar, atualizar e excluir postagens no
 * ecossistema social.
 */
/**
 * Implementação do serviço de Postagens no feed social.
 * 
 * Camada: Application / Business Service (Social Context)
 * Padrões aplicados: Service Layer, Repository Pattern, Transactional.
 * 
 * @see PostagemService
 * @see docs/domain/social_context.md
 * @see REQ-025 (Publicação no Feed Social)
 */
@Service
public class PostagemServiceImpl implements PostagemService {

    @Autowired
    PostagemRepository postagemRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    PlataformaRepository plataformaRepository;

    @Autowired
    AmizadeService amizadeService;

    @Autowired
    CurtidaRepository curtidaRepository;

    @Autowired
    ComentarioRepository comentarioRepository;

    private FileStorageService fileStorageService = new FileStorageService();

    @Autowired(required = false)
    public void setFileStorageService(FileStorageService fileStorageService) {
        if (fileStorageService != null) {
            this.fileStorageService = fileStorageService;
        }
    }

    private String storeFile(org.springframework.web.multipart.MultipartFile file) {
        return fileStorageService.storeImage(file);
    }

    @Override
    public PostagemDTO publicar(PostagemDTO dto) {
        CurrentUserSecurity.requireOwnerOrAdmin(dto.getAutorId(),
                "Você não tem permissão para publicar em nome de outro usuário.");

        Usuario autor = usuarioRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new RuntimeException("Autor não encontrado"));

        Plataforma plataforma = null;
        if (dto.getPlataformaId() != null) {
            plataforma = plataformaRepository.findById(dto.getPlataformaId())
                    .orElseThrow(() -> new RuntimeException("Plataforma não encontrada"));
        }

        Postagem postagem = PostagemMapper.toEntity(dto, autor, plataforma);
        return PostagemMapper.toDTO(postagemRepository.save(postagem));
    }

    @Override
    public List<PostagemDTO> listarTodas() {
        return postagemRepository.findAll()
                .stream()
                .map(PostagemMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostagemDTO buscarPorId(UUID id) {
        return postagemRepository.findById(id)
                .map(PostagemMapper::toDTO)
                .orElse(null);
    }

    @Override
    public List<PostagemDTO> buscarPorTitulo(String titulo) {
        return postagemRepository.findByTituloContainingIgnoreCase(titulo)
                .stream()
                .map(PostagemMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostagemDTO atualizar(PostagemDTO dto) {
        return publicar(dto);
    }

    @Override
    @Transactional
    public void deletar(UUID id) {
        Postagem postagem = postagemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Postagem não encontrada"));
        UUID autorId = postagem.getAutor() != null ? postagem.getAutor().getId() : null;
        CurrentUserSecurity.requireOwnerOrAdmin(autorId,
                "Apenas o autor ou um administrador pode excluir esta postagem.");
        // Deletar comentários relacionados à postagem
        comentarioRepository.deleteByPostagemId(id);
        // Deletar curtidas relacionadas à postagem
        curtidaRepository.deleteByPostagemId(id);
        // Agora deletar a postagem
        postagemRepository.deleteById(id);
    }

    @Override
    public PostagemResponseDTO publicarResponse(PostagemDTO dto) {
        CurrentUserSecurity.requireOwnerOrAdmin(dto.getAutorId(),
                "Você não tem permissão para publicar em nome de outro usuário.");
        Usuario autor = usuarioRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new RuntimeException("Autor não encontrado"));

        Plataforma plataforma = null;
        if (dto.getPlataformaId() != null) {
            plataforma = plataformaRepository.findById(dto.getPlataformaId())
                    .orElseThrow(() -> new RuntimeException("Plataforma não encontrada"));
        }

        Postagem postagem = PostagemMapper.toEntity(dto, autor, plataforma);
        return PostagemMapper.toResponse(postagemRepository.save(postagem));
    }

    @Override
    public List<PostagemResponseDTO> listarTodasResponse() {
        return postagemRepository.findAll()
                .stream()
                .map(PostagemMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostagemResponseDTO> listarTodasResponse(Pageable pageable) {
        return postagemRepository.findAll(pageable).map(PostagemMapper::toResponse);
    }

    @Override
    public PostagemResponseDTO buscarPorIdResponse(UUID id) {
        return postagemRepository.findById(id)
                .map(PostagemMapper::toResponse)
                .orElse(null);
    }

    @Override
    public List<PostagemResponseDTO> buscarPorTituloResponse(String titulo) {
        return postagemRepository.findByTituloContainingIgnoreCase(titulo)
                .stream()
                .map(PostagemMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PostagemResponseDTO atualizarResponse(PostagemDTO dto) {
        if (dto.getId() == null) {
            return publicarResponse(dto);
        }
        Postagem existente = postagemRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Postagem não encontrada"));
        UUID autorId = existente.getAutor() != null ? existente.getAutor().getId() : null;
        CurrentUserSecurity.requireOwnerOrAdmin(autorId,
                "Apenas o autor ou um administrador pode editar esta postagem.");
        if (dto.getTitulo() != null) {
            existente.setTitulo(dto.getTitulo());
        }
        if (dto.getConteudo() != null) {
            existente.setConteudo(dto.getConteudo());
        }
        if (dto.getImagemUrl() != null) {
            existente.setImagemUrl(dto.getImagemUrl());
        }
        return PostagemMapper.toResponse(postagemRepository.save(existente));
    }

    @Override
    public PostagemResponseDTO publicarComImagemResponse(PostagemDTO dto,
            org.springframework.web.multipart.MultipartFile imagem) {
        Usuario autor = usuarioRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new RuntimeException("Autor não encontrado"));

        Plataforma plataforma = null;
        if (dto.getPlataformaId() != null) {
            plataforma = plataformaRepository.findById(dto.getPlataformaId())
                    .orElseThrow(() -> new RuntimeException("Plataforma não encontrada"));
        }

        Postagem postagem = PostagemMapper.toEntity(dto, autor, plataforma);

        // salvar imagem se fornecida
        if (imagem != null && !imagem.isEmpty()) {
            String url = storeFile(imagem);
            postagem.setImagemUrl(url);
        }

        return PostagemMapper.toResponse(postagemRepository.save(postagem));
    }

    @Override
    @Transactional
    public PostagemResponseDTO curtir(UUID postagemId, UUID usuarioId) {
        Postagem postagem = postagemRepository.findById(postagemId)
                .orElseThrow(() -> new RuntimeException("Postagem não encontrada"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        boolean jaCurtiu = curtidaRepository.existsByUsuarioIdAndPostagemId(usuarioId, postagemId);

        if (jaCurtiu) {
            curtidaRepository.deleteByUsuarioIdAndPostagemId(usuarioId, postagemId);
            postagem.setCurtidas(Math.max(0, postagem.getCurtidas() - 1));
        } else {
            Curtida curtida = new Curtida();
            curtida.setUsuario(usuario);
            curtida.setPostagem(postagem);
            curtidaRepository.save(curtida);
            postagem.setCurtidas(postagem.getCurtidas() + 1);
        }

        return PostagemMapper.toResponse(postagemRepository.save(postagem));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostagemResponseDTO> listarDeAmigos(UUID usuarioId) {
        List<UUID> amigosIds = amizadeService.listarAmigos(usuarioId)
                .stream()
                .map(amizade -> amizade.getSolicitante().getId().equals(usuarioId)
                        ? amizade.getDestinatario().getId()
                        : amizade.getSolicitante().getId())
                .collect(Collectors.toList());

        if (amigosIds.isEmpty()) {
            return List.of();
        }

        return postagemRepository.findByAutorIdIn(amigosIds)
                .stream()
                .map(PostagemMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostagemResponseDTO> listarMaisCurtidas() {
        return postagemRepository.findTop10ByOrderByCurtidasDesc()
                .stream()
                .map(PostagemMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public boolean verificarCurtida(UUID postagemId, UUID usuarioId) {
        return curtidaRepository.existsByUsuarioIdAndPostagemId(usuarioId, postagemId);
    }
}
