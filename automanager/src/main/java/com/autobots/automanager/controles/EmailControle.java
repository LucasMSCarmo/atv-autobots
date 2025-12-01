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

import com.autobots.automanager.dtos.EmailDTO;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Email;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.EmailRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/email")
public class EmailControle {
    @Autowired
    private EmailRepositorio emailRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    
    @GetMapping("/{id}")
    @Operation(summary = "Obter email por ID", description = "Retorna os detalhes de um email específico.")
    public ResponseEntity<?> obterEmail(@PathVariable Long id) {
        Email email = emailRepositorio.findById(id).orElse(null);
        if (email == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email não encontrado.");
        
        EmailDTO dto = converterParaDTO(email);
        EntityModel<EmailDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(EmailControle.class).obterEmail(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmailControle.class).listar()).withRel("todos-emails"));

        return ResponseEntity.ok(modelo);
    }
    
    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar emails por ID do usuário", description = "Retorna uma lista de emails associados a um usuário específico.")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        if (usuario.getEmails().isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum email encontrado para o usuário.");

        List<EntityModel<EmailDTO>> emailsModelo = usuario.getEmails().stream()
            .map(email -> EntityModel.of(converterParaDTO(email), 
                linkTo(methodOn(EmailControle.class).obterEmail(email.getId())).withSelfRel()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(emailsModelo, linkTo(methodOn(EmailControle.class).listarPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @Operation(summary = "Listar todos os emails", description = "Retorna uma lista de todos os emails cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Email> emails = emailRepositorio.findAll();
        if (emails.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum email encontrado.");

        List<EntityModel<EmailDTO>> emailsModelo = emails.stream()
            .map(email -> EntityModel.of(converterParaDTO(email), 
                linkTo(methodOn(EmailControle.class).obterEmail(email.getId())).withSelfRel()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(emailsModelo, linkTo(methodOn(EmailControle.class).listar()).withSelfRel()));
    }

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar novo email", description = "Adiciona um novo email ao usuário especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody Email email) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");

        try {
            Email salvo = emailRepositorio.save(email);
            usuario.getEmails().add(salvo);
            usuarioRepositorio.save(usuario);
            
            EmailDTO dto = converterParaDTO(salvo);
            EntityModel<EmailDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(EmailControle.class).obterEmail(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(EmailControle.class).listarPorUsuario(usuarioId)).withRel("emails-do-usuario"));
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O endereço de e-mail já existe no sistema.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar email", description = "Atualiza os detalhes de um email existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Email emailAtualizado) {
        Email existente = emailRepositorio.findById(id).orElse(null);
        if (existente == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email não encontrado.");

        if (emailAtualizado.getEndereco() != null) existente.setEndereco(emailAtualizado.getEndereco());
        
        try {
            Email salvo = emailRepositorio.save(existente);
            return ResponseEntity.ok(EntityModel.of(converterParaDTO(salvo)));
        } catch (DataIntegrityViolationException e) {
            // Captura o erro de chave única (endereço duplicado)
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O endereço de e-mail já existe no sistema.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir email", description = "Remove um email existente.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!emailRepositorio.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email não encontrado.");
        
        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getEmails() != null && !usuario.getEmails().isEmpty()) {
                if (usuario.getEmails().removeIf(email -> email.getId().equals(id))) {
                    usuarioRepositorio.save(usuario);
                }
            }
        }
        return ResponseEntity.ok("Email excluído com sucesso.");
    }
    
    private EmailDTO converterParaDTO(Email email) {
        EmailDTO dto = new EmailDTO();
        dto.setId(email.getId());
        dto.setEndereco(email.getEndereco());
        return dto;
    }
}