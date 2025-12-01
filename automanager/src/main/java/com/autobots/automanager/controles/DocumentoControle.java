package com.autobots.automanager.controles;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.autobots.automanager.dtos.DocumentoDTO;
import com.autobots.automanager.entitades.Documento;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.DocumentoRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/documento")
public class DocumentoControle {
    @Autowired
    private DocumentoRepositorio documentoRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    // ... (Métodos GET - mantidos) ...
    
    @GetMapping("/{id}")
    @Operation(summary = "Obter documento por ID", description = "Retorna os detalhes de um documento específico.")
    public ResponseEntity<?> obterDocumento(@PathVariable Long id) {
        Documento documento = documentoRepositorio.findById(id).orElse(null);
        if (documento == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");
        }

        DocumentoDTO dto = converterParaDTO(documento);
        EntityModel<DocumentoDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(DocumentoControle.class).obterDocumento(id)).withSelfRel());
        modelo.add(linkTo(methodOn(DocumentoControle.class).listar()).withRel("todos-documentos"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar documentos por ID do usuário", description = "Retorna uma lista de documentos associados a um usuário específico.")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        if (usuario.getDocumentos().isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum documento encontrado para o usuário.");

        List<EntityModel<DocumentoDTO>> documentosModel = usuario.getDocumentos().stream()
            .map(doc -> EntityModel.of(converterParaDTO(doc), 
                linkTo(methodOn(DocumentoControle.class).obterDocumento(doc.getId())).withSelfRel()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(documentosModel, linkTo(methodOn(DocumentoControle.class).listarPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @Operation(summary = "Listar todos os documentos", description = "Retorna uma lista de todos os documentos cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Documento> documentos = documentoRepositorio.findAll();
        if (documentos.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum documento encontrado.");

        List<EntityModel<DocumentoDTO>> documentosModel = documentos.stream()
            .map(doc -> EntityModel.of(converterParaDTO(doc), 
                linkTo(methodOn(DocumentoControle.class).obterDocumento(doc.getId())).withSelfRel()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(documentosModel, linkTo(methodOn(DocumentoControle.class).listar()).withSelfRel()));
    }


    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar novo documento", description = "Adiciona um novo documento ao usuário especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody Documento documento) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");

        try {
            Documento salvo = documentoRepositorio.save(documento);
            usuario.getDocumentos().add(salvo);
            usuarioRepositorio.save(usuario);
            
            DocumentoDTO dto = converterParaDTO(salvo);
            EntityModel<DocumentoDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(DocumentoControle.class).obterDocumento(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(DocumentoControle.class).listarPorUsuario(usuarioId)).withRel("documentos-do-usuario"));
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
            
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O número do documento já existe no sistema.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar documento", description = "Atualiza os detalhes de um documento existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Documento documentoAtualizado) {
        Documento existente = documentoRepositorio.findById(id).orElse(null);
        if (existente == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");

        if (documentoAtualizado.getTipo() != null) existente.setTipo(documentoAtualizado.getTipo());
        if (documentoAtualizado.getNumero() != null) existente.setNumero(documentoAtualizado.getNumero());
        if (documentoAtualizado.getDataEmissao() != null) existente.setDataEmissao(documentoAtualizado.getDataEmissao());
        
        try {
            Documento salvo = documentoRepositorio.save(existente);
            return ResponseEntity.ok(EntityModel.of(converterParaDTO(salvo)));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O número do documento já existe no sistema.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir documento", description = "Remove um documento existente.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!documentoRepositorio.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");
        
        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getDocumentos() != null && !usuario.getDocumentos().isEmpty()) {
                if (usuario.getDocumentos().removeIf(doc -> doc.getId().equals(id))) {
                    usuarioRepositorio.save(usuario);
                }
            }
        }
        return ResponseEntity.ok("Documento excluído com sucesso.");
    }
    
    private DocumentoDTO converterParaDTO(Documento documento) {
        DocumentoDTO dto = new DocumentoDTO();
        dto.setId(documento.getId());
        dto.setNumero(documento.getNumero());
        dto.setTipo(documento.getTipo().toString());
        dto.setDataEmissao(documento.getDataEmissao());
        return dto;
    }
}