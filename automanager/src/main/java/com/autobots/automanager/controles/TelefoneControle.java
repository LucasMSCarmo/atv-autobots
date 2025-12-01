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
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.TelefoneRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/telefone")
public class TelefoneControle {
    @Autowired
    private TelefoneRepositorio telefoneRepositorio;
    @Autowired
    private ClienteRepositorio clienteRepositorio;

    @GetMapping("/{telefoneId}")
    @Operation(summary = "Obter telefone por ID", description = "Retorna os detalhes de um telefone específico.")
    public ResponseEntity<?> obterTelefone(@PathVariable Long telefoneId) {
        Telefone telefone = telefoneRepositorio.findById(telefoneId).orElse(null);
        if (telefone == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }

        EntityModel<Telefone> modelo = EntityModel.of(telefone);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(telefoneId)).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listar()).withRel("todos-telefones"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Buscar telefones por ID do cliente", description = "Retorna uma lista de telefones associados a um cliente específico.")
    public ResponseEntity<?> listarPorCliente(@PathVariable Long clienteId) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        
        List<Telefone> telefones = cliente.getTelefones();
        if (telefones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum telefone encontrado para o cliente.");
        }

        List<EntityModel<Telefone>> telefonesModel = telefones.stream()
            .map(tel -> EntityModel.of(tel, 
                linkTo(methodOn(TelefoneControle.class).obterTelefone(tel.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Telefone>> colecao = CollectionModel.of(telefonesModel);
        colecao.add(linkTo(methodOn(TelefoneControle.class).listarPorCliente(clienteId)).withSelfRel());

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

    @PostMapping("/cliente/{clienteId}")
    @Operation(summary = "Cadastrar novo telefone", description = "Adiciona um novo telefone ao cliente especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long clienteId, @RequestBody Telefone telefone) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }

        Telefone salvo = telefoneRepositorio.save(telefone);
        cliente.getTelefones().add(salvo);
        clienteRepositorio.save(cliente);

        EntityModel<Telefone> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listarPorCliente(clienteId)).withRel("telefones-do-cliente"));

        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{telefoneId}")
    @Operation(summary = "Atualizar telefone", description = "Atualiza os detalhes de um telefone existente com base no ID fornecido.")
    public ResponseEntity<?> atualizar(@PathVariable Long telefoneId, @RequestBody Telefone telefoneAtualizado) {
        Telefone existente = telefoneRepositorio.findById(telefoneId).orElse(null);
        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        
        telefoneAtualizado.setId(telefoneId);
        Telefone salvo = telefoneRepositorio.save(telefoneAtualizado);
        
        EntityModel<Telefone> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(TelefoneControle.class).obterTelefone(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(TelefoneControle.class).listar()).withRel("todos-telefones"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{telefoneId}")
    @Operation(summary = "Excluir telefone", description = "Remove um telefone existente com base no ID fornecido.")
    public ResponseEntity<?> excluir(@PathVariable Long telefoneId) {
        if (!telefoneRepositorio.existsById(telefoneId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        
        List<Cliente> clientes = clienteRepositorio.findAll();
        for (Cliente cliente : clientes) {
            if (cliente.getTelefones() != null && !cliente.getTelefones().isEmpty()) {
                boolean alterou = cliente.getTelefones().removeIf(telefone -> telefone.getId().equals(telefoneId));
                if (alterou) {
                    clienteRepositorio.save(cliente);
                }
            }
        }
        
        return ResponseEntity.ok("Telefone excluído com sucesso.");
    }
}