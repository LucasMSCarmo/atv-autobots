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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.autobots.automanager.entitades.Credencial;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.CredencialRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/credencial")
public class CredencialControle {
    @Autowired
    private CredencialRepositorio credencialRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter credencial por ID", description = "Retorna os detalhes de qualquer tipo de credencial.")
    public ResponseEntity<?> obterCredencial(@PathVariable Long id) {
        Credencial credencial = credencialRepositorio.findById(id).orElse(null);
        if (credencial == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Credencial não encontrada.");
        }
        EntityModel<Credencial> modelo = EntityModel.of(credencial);
        modelo.add(linkTo(methodOn(CredencialControle.class).obterCredencial(id)).withSelfRel());
        modelo.add(linkTo(methodOn(CredencialControle.class).listar()).withRel("todas-credenciais"));
        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @Operation(summary = "Listar todas as credenciais", description = "Lista todas as credenciais do sistema.")
    public ResponseEntity<?> listar() {
        List<Credencial> credenciais = credencialRepositorio.findAll();
        if (credenciais.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma credencial encontrada.");
        }
        List<EntityModel<Credencial>> credenciaisModelo = credenciais.stream()
            .map(cred -> EntityModel.of(cred, linkTo(methodOn(CredencialControle.class).obterCredencial(cred.getId())).withSelfRel()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(CollectionModel.of(credenciaisModelo, linkTo(methodOn(CredencialControle.class).listar()).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir credencial", description = "Remove uma credencial do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!credencialRepositorio.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Credencial não encontrada.");
        }
        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getCredenciais() != null) {
                if (usuario.getCredenciais().removeIf(c -> c.getId().equals(id))) {
                    usuarioRepositorio.save(usuario);
                }
            }
        }
        if (credencialRepositorio.existsById(id)) {
            credencialRepositorio.deleteById(id);
        }
        return ResponseEntity.ok("Credencial excluída com sucesso.");
    }
}