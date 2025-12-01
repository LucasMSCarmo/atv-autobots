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
import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.repositorios.ClienteRepositorio;
import com.autobots.automanager.repositorios.DocumentoRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/documento")
public class DocumentoControle {
    @Autowired
    private DocumentoRepositorio documentoRepositorio;
    @Autowired
    private ClienteRepositorio clienteRepositorio;

    @GetMapping("/{documentoId}")
    @Operation(summary = "Obter documento por ID", description = "Retorna os detalhes de um documento específico.")
    public ResponseEntity<?> obterDocumento(@PathVariable Long documentoId) {
        Documento documento = documentoRepositorio.findById(documentoId).orElse(null);
        if (documento == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");
        }
        
        EntityModel<Documento> modelo = EntityModel.of(documento);
        modelo.add(linkTo(methodOn(DocumentoControle.class).obterDocumento(documentoId)).withSelfRel());
        modelo.add(linkTo(methodOn(DocumentoControle.class).listar()).withRel("todos-documentos"));
        
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Buscar documentos por ID do cliente", description = "Retorna uma lista de documentos associados a um cliente específico.")
    public ResponseEntity<?> buscarPorCliente(@PathVariable Long clienteId) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        
        List<Documento> documentos = cliente.getDocumentos();
        if (documentos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum documento encontrado para o cliente.");
        }

        List<EntityModel<Documento>> documentosModel = documentos.stream()
            .map(doc -> EntityModel.of(doc, 
                linkTo(methodOn(DocumentoControle.class).obterDocumento(doc.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Documento>> colecao = CollectionModel.of(documentosModel);
        colecao.add(linkTo(methodOn(DocumentoControle.class).buscarPorCliente(clienteId)).withSelfRel());
        
        return ResponseEntity.ok(colecao);
    }

    @GetMapping()
    @Operation(summary = "Listar todos os documentos", description = "Retorna uma lista de todos os documentos cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Documento> documentos = documentoRepositorio.findAll();
        
        if (documentos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum documento encontrado.");
        }

        List<EntityModel<Documento>> documentosModel = documentos.stream()
            .map(doc -> EntityModel.of(doc, 
                linkTo(methodOn(DocumentoControle.class).obterDocumento(doc.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Documento>> colecao = CollectionModel.of(documentosModel);
        colecao.add(linkTo(methodOn(DocumentoControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping("/cliente/{clienteId}")
    @Operation(summary = "Cadastrar novo documento", description = "Adiciona um novo documento ao cliente especificado.")
    public ResponseEntity<?> cadastrar(@PathVariable Long clienteId, @RequestBody Documento documento) {
        Cliente cliente = clienteRepositorio.findById(clienteId).orElse(null);
        if (cliente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente não encontrado.");
        }
        
        Documento salvo = documentoRepositorio.save(documento);
        cliente.getDocumentos().add(salvo);
        clienteRepositorio.save(cliente);
        
        EntityModel<Documento> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(DocumentoControle.class).obterDocumento(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(DocumentoControle.class).buscarPorCliente(clienteId)).withRel("documentos-do-cliente"));

        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{documentoId}")
    @Operation(summary = "Atualizar documento", description = "Atualiza os detalhes de um documento existente com base no ID fornecido.")
    public ResponseEntity<?> atualizar(@PathVariable Long documentoId, @RequestBody Documento documentoAtualizado) {
        Documento documentoExistente = documentoRepositorio.findById(documentoId).orElse(null);
        if (documentoExistente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");
        }
        
        documentoAtualizado.setId(documentoId);
        Documento salvo = documentoRepositorio.save(documentoAtualizado);
        
        EntityModel<Documento> modelo = EntityModel.of(salvo);
        modelo.add(linkTo(methodOn(DocumentoControle.class).obterDocumento(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(DocumentoControle.class).listar()).withRel("todos-documentos"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{documentoId}")
    @Operation(summary = "Excluir documento", description = "Remove um documento existente com base no ID fornecido.")
    public ResponseEntity<?> excluir(@PathVariable Long documentoId) {
        if (!documentoRepositorio.existsById(documentoId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Documento não encontrado.");
        }
        
        List<Cliente> clientes = clienteRepositorio.findAll();
        for (Cliente cliente : clientes) {
            if (cliente.getDocumentos() != null && !cliente.getDocumentos().isEmpty()) {
                boolean alterou = cliente.getDocumentos().removeIf(documento -> documento.getId().equals(documentoId));
                if (alterou) {
                    clienteRepositorio.save(cliente);
                }
            }
        }
        
        return ResponseEntity.ok("Documento excluído com sucesso.");
    }
}