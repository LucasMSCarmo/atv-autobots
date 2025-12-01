package com.autobots.automanager.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.autobots.automanager.entidades.Cliente;
import com.autobots.automanager.entidades.Endereco;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.EnderecoRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/endereco")
public class EnderecoControle {
    @Autowired
    private EnderecoRepositorio enderecoRepositorio;
    @Autowired
    private ClienteRepositorio clienteRepositorio;

    @GetMapping("/{enderecoId}")
    @Operation(summary = "Buscar endereço por ID", description = "Retorna um endereço específico com base no ID fornecido.")
    public ResponseEntity<?> buscarPorId(@PathVariable Long enderecoId) {
        Endereco endereco = enderecoRepositorio.findById(enderecoId).orElse(null);
        if (endereco == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }
        return ResponseEntity.ok(endereco);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Buscar endereço por ID do cliente", description = "Retorna o endereço associado a um cliente específico com base no ID do cliente fornecido.")
    public ResponseEntity<?> buscarPorCliente(@PathVariable Long clienteId) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        if (cliente.getEndereco() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço do cliente não encontrado.");
        }
        return ResponseEntity.ok(cliente.getEndereco());
    }

    @GetMapping()
    @Operation(summary = "Listar todos os endereços", description = "Retorna uma lista de todos os endereços cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Endereco> enderecos = enderecoRepositorio.findAll();
        if (enderecos == null || enderecos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum endereço encontrado.");
        }
        return ResponseEntity.ok(enderecos);
    }

    @PostMapping("/cliente/{clienteId}")
    @Operation(summary = "Cadastrar novo endereço", description = "Adiciona um novo endereço ao cliente especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long clienteId, @RequestBody Endereco endereco) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }

        Endereco salvo = enderecoRepositorio.save(endereco);
        cliente.setEndereco(salvo);
        clienteRepositorio.save(cliente);

        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{enderecoId}")
    @Operation(summary = "Atualizar endereço", description = "Atualiza os detalhes de um endereço existente com base no ID fornecido.")
    public ResponseEntity<?> atualizar(@PathVariable Long enderecoId, @RequestBody Endereco enderecoAtualizado) {
        Endereco endereco = enderecoRepositorio.findById(enderecoId).orElse(null);
        if (endereco == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }
        enderecoAtualizado.setId(enderecoId);
        Endereco salvo = enderecoRepositorio.save(enderecoAtualizado);
        return ResponseEntity.ok(salvo);
    }

    @DeleteMapping("/{enderecoId}")
    @Operation(summary = "Excluir endereço", description = "Remove um endereço existente com base no ID fornecido.")
    public ResponseEntity<?> excluir(@PathVariable Long enderecoId) {
        if (!enderecoRepositorio.existsById(enderecoId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Endereço não encontrado.");
        }
        List<Cliente> clientes = clienteRepositorio.findAll();
        for (Cliente cliente : clientes) {
            if (cliente.getEndereco() != null && cliente.getEndereco().getId().equals(enderecoId)) {
                cliente.setEndereco(null);
                clienteRepositorio.save(cliente);
                break;
            }
        }
        return ResponseEntity.ok("Endereço excluído com sucesso.");
    }
}