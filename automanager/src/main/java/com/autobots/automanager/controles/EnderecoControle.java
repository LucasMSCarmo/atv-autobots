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

import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Endereco;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.EnderecoRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/endereco")
public class EnderecoControle {
    @Autowired
    private EnderecoRepositorio enderecoRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter endereço por ID", description = "Retorna os detalhes de um endereço específico.")
    public ResponseEntity<?> obterEndereco(@PathVariable Long id) {
        Endereco endereco = enderecoRepositorio.findById(id).orElse(null);
        if (endereco == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }

        EntityModel<Endereco> modelo = EntityModel.of(endereco);
        modelo.add(linkTo(methodOn(EnderecoControle.class).obterEndereco(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EnderecoControle.class).listar()).withRel("todos-enderecos"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Buscar endereço por ID do usuário", description = "Retorna o endereço associado a um usuário específico.")
    public ResponseEntity<?> buscarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }
        if (usuario.getEndereco() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado para este usuário.");
        }

        Endereco endereco = usuario.getEndereco();
        EntityModel<Endereco> modelo = EntityModel.of(endereco);
        
        modelo.add(linkTo(methodOn(EnderecoControle.class).obterEndereco(endereco.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(EnderecoControle.class).buscarPorUsuario(usuarioId)).withRel("endereco-usuario"));
        modelo.add(linkTo(methodOn(EnderecoControle.class).listar()).withRel("todos-enderecos"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @Operation(summary = "Listar todos os endereços", description = "Retorna uma lista de todos os endereços cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Endereco> enderecos = enderecoRepositorio.findAll();
        
        if (enderecos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum endereço encontrado.");
        }

        List<EntityModel<Endereco>> enderecosModelo = enderecos.stream()
            .map(end -> EntityModel.of(end, 
                linkTo(methodOn(EnderecoControle.class).obterEndereco(end.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Endereco>> colecao = CollectionModel.of(enderecosModelo);
        colecao.add(linkTo(methodOn(EnderecoControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar novo endereço", description = "Adiciona um novo endereço ao usuário especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody Endereco endereco) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }
        
        if (usuario.getEndereco() != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Usuário já possui um endereço cadastrado. Use PUT para atualizar.");
        }

        Endereco salvo = enderecoRepositorio.save(endereco);
        usuario.setEndereco(salvo);
        usuarioRepositorio.save(usuario);

        EntityModel<Endereco> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(EnderecoControle.class).obterEndereco(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(EnderecoControle.class).buscarPorUsuario(usuarioId)).withRel("dono-endereco"));

        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar endereço", description = "Atualiza os detalhes de um endereço existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Endereco enderecoAtualizado) {
        Endereco endereco = enderecoRepositorio.findById(id).orElse(null);
        if (endereco == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }
        
        enderecoAtualizado.setId(id);
        Endereco salvo = enderecoRepositorio.save(enderecoAtualizado);
        
        EntityModel<Endereco> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(EnderecoControle.class).obterEndereco(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(EnderecoControle.class).listar()).withRel("todos-enderecos"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir endereço", description = "Remove um endereço existente.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!enderecoRepositorio.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }
        
        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getEndereco() != null && usuario.getEndereco().getId().equals(id)) {
                usuario.setEndereco(null);
                usuarioRepositorio.save(usuario);
                break;
            }
        }
        
        if (enderecoRepositorio.existsById(id)) {
            enderecoRepositorio.deleteById(id);
        }
        
        return ResponseEntity.ok("Endereço excluído com sucesso.");
    }
}