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

import com.autobots.automanager.entidades.Cliente;
import com.autobots.automanager.dto.ClienteUpdateDTO;
import com.autobots.automanager.repositorios.ClienteRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/cliente")
public class ClienteControle {
    @Autowired
    private ClienteRepositorio repositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter cliente por ID", description = "Retorna os detalhes de um cliente específico com base no ID fornecido.")
    public ResponseEntity<?> obterCliente(@PathVariable long id) {
        Cliente cliente = repositorio.findById(id).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }

        EntityModel<Cliente> modelo = EntityModel.of(cliente);
        modelo.add(linkTo(methodOn(ClienteControle.class).obterCliente(id)).withSelfRel());
        modelo.add(linkTo(methodOn(ClienteControle.class).obterClientes()).withRel("clientes"));
        modelo.add(linkTo(methodOn(ClienteControle.class).atualizarCliente(id, null)).withRel("atualizar"));
        modelo.add(linkTo(methodOn(ClienteControle.class).excluirCliente(id)).withRel("excluir"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping()
    @Operation(summary = "Obter todos os clientes", description = "Retorna uma lista de todos os clientes cadastrados no sistema.")
    public ResponseEntity<?> obterClientes() {
        List<Cliente> clientes = repositorio.findAll();
        if (clientes == null || clientes.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum cliente encontrado.");
        }

        List<EntityModel<Cliente>> clientesModel = clientes.stream()
            .map(cliente -> EntityModel.of(cliente,
                linkTo(methodOn(ClienteControle.class).obterCliente(cliente.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Cliente>> colecao = CollectionModel.of(clientesModel);
        colecao.add(linkTo(methodOn(ClienteControle.class).obterClientes()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo cliente", description = "Adiciona um novo cliente ao sistema com os detalhes fornecidos.")
    public ResponseEntity<?> cadastrarCliente(@RequestBody Cliente cliente) {
        Cliente salvo = repositorio.save(cliente);

        EntityModel<Cliente> modelo = EntityModel.of(salvo,
                linkTo(methodOn(ClienteControle.class).obterCliente(salvo.getId())).withSelfRel());

        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cliente", description = "Atualiza os detalhes de um cliente existente com base no ID fornecido.")
    public ResponseEntity<?> atualizarCliente(@PathVariable long id, @RequestBody ClienteUpdateDTO atualizacao) {
        Cliente cliente = repositorio.findById(id).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        
        if (atualizacao != null) {
            if (atualizacao.getNome() != null) {
                cliente.setNome(atualizacao.getNome());
            }
            if (atualizacao.getNomeSocial() != null) {
                cliente.setNomeSocial(atualizacao.getNomeSocial());
            }
            if (atualizacao.getDataNascimento() != null) {
                cliente.setDataNascimento(atualizacao.getDataNascimento());
            }
        }
        
        repositorio.save(cliente);

        EntityModel<Cliente> modelo = EntityModel.of(cliente);
        modelo.add(linkTo(methodOn(ClienteControle.class).obterCliente(id)).withSelfRel());
        modelo.add(linkTo(methodOn(ClienteControle.class).obterClientes()).withRel("clientes"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir cliente", description = "Remove um cliente existente com base no ID fornecido.")
    public ResponseEntity<?> excluirCliente(@PathVariable long id) {
        Cliente cliente = repositorio.findById(id).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        repositorio.delete(cliente);
        return ResponseEntity.ok("Cliente excluído com sucesso.");
    }
}