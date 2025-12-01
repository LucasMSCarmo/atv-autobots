package com.autobots.automanager.controles;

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

import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.ServicoRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/servico")
public class ServicoControle {
    @Autowired
    private ServicoRepositorio servicoRepositorio;
    @Autowired
    private EmpresaRepositorio empresaRepositorio; 

    @GetMapping("/{id}")
    @Operation(summary = "Obter serviço por ID", description = "Retorna os detalhes de um serviço específico.")
    public ResponseEntity<?> obterServico(@PathVariable Long id) {
        Servico servico = servicoRepositorio.findById(id).orElse(null);
        if (servico == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Serviço não encontrado.");

        EntityModel<Servico> modelo = EntityModel.of(servico);
        modelo.add(linkTo(methodOn(ServicoControle.class).obterServico(id)).withSelfRel());
        modelo.add(linkTo(methodOn(ServicoControle.class).listar()).withRel("todos-servicos"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Listar serviços da empresa", description = "Retorna todos os serviços oferecidos por uma empresa específica.")
    public ResponseEntity<?> listarPorEmpresa(@PathVariable Long empresaId) {
        Empresa empresa = empresaRepositorio.findById(empresaId).orElse(null);
        if (empresa == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Empresa não encontrada.");
        if (empresa.getServicos().isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum serviço encontrado para esta empresa.");

        CollectionModel<Servico> modelo = CollectionModel.of(empresa.getServicos());
        modelo.add(linkTo(methodOn(ServicoControle.class).listarPorEmpresa(empresaId)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(empresaId)).withRel("empresa"));
        
        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @Operation(summary = "Listar todos os serviços", description = "Retorna uma lista de todos os serviços cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Servico> servicos = servicoRepositorio.findAll();
        if (servicos.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum serviço encontrado.");

        List<EntityModel<Servico>> servicosModelo = servicos.stream()
            .map(servico -> EntityModel.of(servico, 
                linkTo(methodOn(ServicoControle.class).obterServico(servico.getId())).withSelfRel()))
            .collect(Collectors.toList());

        CollectionModel<EntityModel<Servico>> colecao = CollectionModel.of(servicosModelo);
        colecao.add(linkTo(methodOn(ServicoControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @PostMapping
    @Operation(summary = "Cadastrar serviço (Catálogo)", description = "Cadastra um novo serviço de forma independente.")
    public ResponseEntity<?> cadastrar(@RequestBody Servico servico) {
        try {
            Servico salvo = servicoRepositorio.save(servico);
            EntityModel<Servico> modelo = EntityModel.of(salvo);
            modelo.add(linkTo(methodOn(ServicoControle.class).obterServico(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(ServicoControle.class).listar()).withRel("todos-servicos"));
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O serviço já existe ou campo é inválido.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar serviço", description = "Atualiza os dados de um serviço existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Servico atualizacao) {
        Servico servico = servicoRepositorio.findById(id).orElse(null);
        if (servico == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Serviço não encontrado.");

        if (atualizacao.getNome() != null) servico.setNome(atualizacao.getNome());
        if (atualizacao.getDescricao() != null) servico.setDescricao(atualizacao.getDescricao());
        if (atualizacao.getValor() != 0) servico.setValor(atualizacao.getValor());

        try {
            Servico salvo = servicoRepositorio.save(servico);
            EntityModel<Servico> modelo = EntityModel.of(salvo);
            modelo.add(linkTo(methodOn(ServicoControle.class).obterServico(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(ServicoControle.class).listar()).withRel("todos-servicos"));
            return ResponseEntity.ok(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O serviço já existe ou campo é inválido.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir serviço", description = "Remove um serviço do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!servicoRepositorio.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Serviço não encontrado.");

        List<Empresa> empresas = empresaRepositorio.findAll();
        for (Empresa empresa : empresas) {
            if (empresa.getServicos() != null && empresa.getServicos().removeIf(s -> s.getId().equals(id))) {
                empresaRepositorio.save(empresa);
            }
        }
        
        if (servicoRepositorio.existsById(id)) {
            servicoRepositorio.deleteById(id);
        }

        return ResponseEntity.ok("Serviço excluído com sucesso.");
    }
}