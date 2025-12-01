package com.autobots.automanager.controles;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.autobots.automanager.entitades.Telefone;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.TelefoneRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/telefone")
public class TelefoneControle {
    @Autowired
    private TelefoneRepositorio telefoneRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter telefone por ID", description = "Retorna os detalhes de um telefone específico.")
    public ResponseEntity<?> obterTelefone(@PathVariable Long id) {
        Telefone telefone = telefoneRepositorio.findById(id).orElse(null);
        if (telefone == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }

        EntityModel<Telefone> modelo = EntityModel.of(telefone);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(id)).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listar()).withRel("todos-telefones"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar telefones por ID do usuário", description = "Retorna uma lista de telefones associados a um usuário específico.")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }
        
        if (usuario.getTelefones().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum telefone encontrado para o usuário.");
        }

        List<EntityModel<Telefone>> telefonesModel = usuario.getTelefones().stream()
            .map(tel -> EntityModel.of(tel, 
                linkTo(methodOn(TelefoneControle.class).obterTelefone(tel.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Telefone>> colecao = CollectionModel.of(telefonesModel);
        colecao.add(linkTo(methodOn(TelefoneControle.class).listarPorUsuario(usuarioId)).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @GetMapping
    @Operation(summary = "Listar todos os telefones", description = "Retorna uma lista de todos os telefones cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Telefone> telefones = telefoneRepositorio.findAll();
        
        if (telefones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum telefone encontrado.");
        }

        List<EntityModel<Telefone>> telefonesModel = telefones.stream()
            .map(tel -> EntityModel.of(tel, 
                linkTo(methodOn(TelefoneControle.class).obterTelefone(tel.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Telefone>> colecao = CollectionModel.of(telefonesModel);
        colecao.add(linkTo(methodOn(TelefoneControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar novo telefone", description = "Adiciona um novo telefone ao usuário especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody Telefone telefone) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }

        Telefone salvo = telefoneRepositorio.save(telefone);
        usuario.getTelefones().add(salvo);
        usuarioRepositorio.save(usuario);

        EntityModel<Telefone> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listarPorUsuario(usuarioId)).withRel("telefones-do-usuario"));

        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar telefone", description = "Atualiza os detalhes de um telefone existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Telefone telefoneAtualizado) {
        Telefone existente = telefoneRepositorio.findById(id).orElse(null);
        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        
        if (telefoneAtualizado.getDdd() != null) existente.setDdd(telefoneAtualizado.getDdd());
        if (telefoneAtualizado.getNumero() != null) existente.setNumero(telefoneAtualizado.getNumero());
        
        Telefone salvo = telefoneRepositorio.save(existente);
        
        EntityModel<Telefone> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listar()).withRel("todos-telefones"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir telefone", description = "Remove um telefone existente.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!telefoneRepositorio.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        
        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getTelefones() != null && !usuario.getTelefones().isEmpty()) {
                boolean alterou = usuario.getTelefones().removeIf(tel -> tel.getId().equals(id));
                if (alterou) {
                    usuarioRepositorio.save(usuario);
                }
            }
        }
        
        return ResponseEntity.ok("Telefone excluído com sucesso.");
    }
}