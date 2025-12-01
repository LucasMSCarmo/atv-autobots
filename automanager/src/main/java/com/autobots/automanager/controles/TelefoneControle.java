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
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.TelefoneRepositorio;

@RestController
@RequestMapping("/telefone")
public class TelefoneControle {
    @Autowired
    private TelefoneRepositorio telefoneRepositorio;
    @Autowired
    private ClienteRepositorio clienteRepositorio;

    @GetMapping("/{telefoneId}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long telefoneId) {
        Telefone telefone = telefoneRepositorio.findById(telefoneId).orElse(null);
        if (telefone == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        return ResponseEntity.ok(telefone);
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<?> buscarPorCliente(@PathVariable Long clienteId) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        List<Telefone> telefones = cliente.getTelefones();
        if (telefones == null || telefones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum telefone encontrado para o cliente.");
        }
        return ResponseEntity.ok(telefones);
    }

    @GetMapping("/todos")
    public ResponseEntity<?> listar() {
        List<Telefone> telefones = telefoneRepositorio.findAll();
        if (telefones == null || telefones.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum telefone encontrado.");
        }
        return ResponseEntity.ok(telefones);
    }

    @PostMapping("/cliente/{clienteId}")
    public ResponseEntity<?> cadastrar(@PathVariable Long clienteId, @RequestBody Telefone telefone) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        Telefone salvo = telefoneRepositorio.save(telefone);
        cliente.getTelefones().add(salvo);
        clienteRepositorio.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{telefoneId}")
    public ResponseEntity<?> atualizar(@PathVariable Long telefoneId, @RequestBody Telefone telefoneAtualizado) {
        Telefone existente = telefoneRepositorio.findById(telefoneId).orElse(null);
        if (existente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Telefone não encontrado.");
        }
        telefoneAtualizado.setId(telefoneId);
        Telefone salvo = telefoneRepositorio.save(telefoneAtualizado);
        return ResponseEntity.ok(salvo);
    }

    @DeleteMapping("/{telefoneId}")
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