package com.autobots.automanager.controles;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.MercadoriaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/mercadoria")
public class MercadoriaControle {
    @Autowired
    private MercadoriaRepositorio mercadoriaRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio; 

    @GetMapping("/{id}")
    @Operation(summary = "Obter mercadoria por ID", description = "Retorna os detalhes de uma mercadoria específica.")
    public ResponseEntity<?> obterMercadoria(@PathVariable Long id) {
        Mercadoria mercadoria = mercadoriaRepositorio.findById(id).orElse(null);
        if (mercadoria == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Mercadoria não encontrada.");

        EntityModel<Mercadoria> modelo = EntityModel.of(mercadoria);
        modelo.add(linkTo(methodOn(MercadoriaControle.class).obterMercadoria(id)).withSelfRel());
        modelo.add(linkTo(methodOn(MercadoriaControle.class).listar()).withRel("todas-mercadorias"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar mercadorias do usuário", description = "Retorna as mercadorias cadastradas por um usuário específico.")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        if (usuario.getMercadorias().isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma mercadoria encontrada para este usuário.");

        List<EntityModel<Mercadoria>> mercadoriasModelo = usuario.getMercadorias().stream()
            .map(mercadoria -> EntityModel.of(mercadoria, 
                linkTo(methodOn(MercadoriaControle.class).obterMercadoria(mercadoria.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Mercadoria>> colecao = CollectionModel.of(mercadoriasModelo);
        colecao.add(linkTo(methodOn(MercadoriaControle.class).listarPorUsuario(usuarioId)).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @GetMapping
    @Operation(summary = "Listar todas as mercadorias", description = "Retorna uma lista de todas as mercadorias do sistema.")
    public ResponseEntity<?> listar() {
        List<Mercadoria> mercadorias = mercadoriaRepositorio.findAll();
        if (mercadorias.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma mercadoria encontrada.");

        List<EntityModel<Mercadoria>> mercadoriasModelo = mercadorias.stream()
            .map(mercadoria -> EntityModel.of(mercadoria, 
                linkTo(methodOn(MercadoriaControle.class).obterMercadoria(mercadoria.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Mercadoria>> colecao = CollectionModel.of(mercadoriasModelo);
        colecao.add(linkTo(methodOn(MercadoriaControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping
    @Operation(summary = "Cadastrar mercadoria (Estoque)", description = "Cadastra uma nova mercadoria de forma independente.")
    public ResponseEntity<?> cadastrar(@RequestBody Mercadoria mercadoria) {
        if (mercadoria.getCadastro() == null) {
            mercadoria.setCadastro(new Date());
        }

        try {
            Mercadoria salvo = mercadoriaRepositorio.save(mercadoria);
            EntityModel<Mercadoria> modelo = EntityModel.of(salvo);
            modelo.add(linkTo(methodOn(MercadoriaControle.class).obterMercadoria(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(MercadoriaControle.class).listar()).withRel("todas-mercadorias"));

            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: A mercadoria já existe ou campo é inválido.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar mercadoria", description = "Atualiza os dados de uma mercadoria existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Mercadoria atualizacao) {
        Mercadoria mercadoria = mercadoriaRepositorio.findById(id).orElse(null);
        if (mercadoria == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Mercadoria não encontrada.");

        if (atualizacao.getNome() != null) mercadoria.setNome(atualizacao.getNome());
        if (atualizacao.getDescricao() != null) mercadoria.setDescricao(atualizacao.getDescricao());
        if (atualizacao.getValidade() != null) mercadoria.setValidade(atualizacao.getValidade());
        if (atualizacao.getFabricao() != null) mercadoria.setFabricao(atualizacao.getFabricao());
        if (atualizacao.getQuantidade() != 0) mercadoria.setQuantidade(atualizacao.getQuantidade());
        if (atualizacao.getValor() != 0) mercadoria.setValor(atualizacao.getValor());

        try {
            Mercadoria salvo = mercadoriaRepositorio.save(mercadoria);
            EntityModel<Mercadoria> modelo = EntityModel.of(salvo);
            modelo.add(linkTo(methodOn(MercadoriaControle.class).obterMercadoria(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(MercadoriaControle.class).listar()).withRel("todas-mercadorias"));

            return ResponseEntity.ok(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: A mercadoria já existe ou campo é inválido.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir mercadoria", description = "Remove uma mercadoria do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!mercadoriaRepositorio.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Mercadoria não encontrada.");

        List<Usuario> usuarios = usuarioRepositorio.findAll();
        for (Usuario usuario : usuarios) {
            if (usuario.getMercadorias() != null && !usuario.getMercadorias().isEmpty()) {
                if (usuario.getMercadorias().removeIf(m -> m.getId().equals(id))) {
                    usuarioRepositorio.save(usuario);
                }
            }
        }
        
        if (mercadoriaRepositorio.existsById(id)) {
            mercadoriaRepositorio.deleteById(id);
        }

        return ResponseEntity.ok("Mercadoria excluída com sucesso.");
    }
}