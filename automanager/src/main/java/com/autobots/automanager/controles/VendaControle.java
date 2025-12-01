package com.autobots.automanager.controles;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException; // <-- Importante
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

import com.autobots.automanager.dtos.VendaDTO;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;
import com.autobots.automanager.entitades.Venda;
import com.autobots.automanager.repositorios.MercadoriaRepositorio;
import com.autobots.automanager.repositorios.ServicoRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

import io.swagger.v3.oas.annotations.Operation;
import org.hibernate.exception.ConstraintViolationException; // Import necessário

@RestController
@RequestMapping("/venda")
public class VendaControle {
    @Autowired
    private VendaRepositorio vendaRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    @Autowired
    private VeiculoRepositorio veiculoRepositorio;
    @Autowired
    private MercadoriaRepositorio mercadoriaRepositorio;
    @Autowired
    private ServicoRepositorio servicoRepositorio;
    
    @GetMapping("/{id}")
    @Operation(summary = "Obter venda por ID", description = "Retorna os detalhes de uma venda específica.")
    public ResponseEntity<?> obterVenda(@PathVariable Long id) {
        Venda venda = vendaRepositorio.findById(id).orElse(null);
        if (venda == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Venda não encontrada.");
        }

        VendaDTO dto = converterParaDTO(venda);

        EntityModel<VendaDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(VendaControle.class).obterVenda(id)).withSelfRel());
        modelo.add(linkTo(methodOn(VendaControle.class).listar()).withRel("todas-vendas"));
        
        if (dto.getClienteId() != null) {
            modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuario(dto.getClienteId())).withRel("cliente"));
        }
        if (dto.getFuncionarioId() != null) {
            modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuario(dto.getFuncionarioId())).withRel("funcionario"));
        }
        if (dto.getVeiculoId() != null) {
            modelo.add(linkTo(methodOn(VeiculoControle.class).obterVeiculo(dto.getVeiculoId())).withRel("veiculo"));
        }

        return ResponseEntity.ok(modelo);
    }
    
    @GetMapping
    @Operation(summary = "Listar todas as vendas", description = "Retorna uma lista de todas as vendas registradas.")
    public ResponseEntity<?> listar() {
        List<Venda> vendas = vendaRepositorio.findAll();
        
        if (vendas.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma venda encontrada.");
        }

        List<EntityModel<VendaDTO>> vendasModelo = vendas.stream()
            .map(venda -> {
                VendaDTO dto = converterParaDTO(venda);
                EntityModel<VendaDTO> modelo = EntityModel.of(dto, 
                    linkTo(methodOn(VendaControle.class).obterVenda(venda.getId())).withSelfRel());
                return modelo;
            })
            .collect(Collectors.toList());

        CollectionModel<EntityModel<VendaDTO>> colecao = CollectionModel.of(vendasModelo);
        colecao.add(linkTo(methodOn(VendaControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }
    
    @PostMapping
    @Operation(summary = "Registrar venda", description = "Cadastra uma nova venda no sistema.")
    public ResponseEntity<?> cadastrar(@RequestBody Venda venda) {
        if (vendaRepositorio.findByIdentificacao(venda.getIdentificacao()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Já existe uma venda com essa identificação.");
        }

        if (venda.getCliente() != null) {
            Usuario cliente = usuarioRepositorio.findById(venda.getCliente().getId()).orElse(null);
            if (cliente == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cliente informado não existe.");
            venda.setCliente(cliente);
        }
        if (venda.getFuncionario() != null) {
            Usuario funcionario = usuarioRepositorio.findById(venda.getFuncionario().getId()).orElse(null);
            if (funcionario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Funcionário informado não existe.");
            venda.setFuncionario(funcionario);
        }
        if (venda.getVeiculo() != null) {
            Veiculo veiculo = veiculoRepositorio.findById(venda.getVeiculo().getId()).orElse(null);
            if (veiculo == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Veículo informado não existe.");
            venda.setVeiculo(veiculo);
        }

        if (venda.getMercadorias() != null && !venda.getMercadorias().isEmpty()) {
            Set<Mercadoria> mercadoriasReais = new HashSet<>();
            for (Mercadoria m : venda.getMercadorias()) {
                if (m.getId() != null) {
                    Mercadoria real = mercadoriaRepositorio.findById(m.getId()).orElse(null);
                    if (real != null) mercadoriasReais.add(real);
                }
            }
            venda.setMercadorias(mercadoriasReais);
        }
        if (venda.getServicos() != null && !venda.getServicos().isEmpty()) {
            Set<Servico> servicosReais = new HashSet<>();
            for (Servico s : venda.getServicos()) {
                if (s.getId() != null) {
                    Servico real = servicoRepositorio.findById(s.getId()).orElse(null);
                    if (real != null) servicosReais.add(real);
                }
            }
            venda.setServicos(servicosReais);
        }

        if (venda.getCadastro() == null) {
            venda.setCadastro(new Date());
        }

        try {
            Venda salvo = vendaRepositorio.save(venda);

            VendaDTO dto = converterParaDTO(salvo);
            EntityModel<VendaDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(VendaControle.class).obterVenda(salvo.getId())).withSelfRel());
            modelo.add(linkTo(methodOn(VendaControle.class).listar()).withRel("todas-vendas"));

            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
            
        } catch (DataIntegrityViolationException e) {
            Throwable rootCause = e.getRootCause();
            if (rootCause instanceof java.sql.SQLIntegrityConstraintViolationException || e.getCause() instanceof ConstraintViolationException) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Mercadoria ou Serviço indisponível: Item já está associado a outra venda ou ID duplicado.");
            }
            throw e; 
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar venda", description = "Atualiza dados de uma venda existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Venda atualizacao) {
        Venda venda = vendaRepositorio.findById(id).orElse(null);
        if (venda == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Venda não encontrada.");
        }

        if (atualizacao.getIdentificacao() != null) venda.setIdentificacao(atualizacao.getIdentificacao());
        
        if (atualizacao.getMercadorias() != null) {
            venda.setMercadorias(atualizacao.getMercadorias());
        }
        if (atualizacao.getServicos() != null) {
            venda.setServicos(atualizacao.getServicos());
        }
        
        if (atualizacao.getVeiculo() != null) {
            Veiculo v = veiculoRepositorio.findById(atualizacao.getVeiculo().getId()).orElse(null);
            if (v != null) venda.setVeiculo(v);
        }
        if (atualizacao.getCliente() != null) {
            Usuario c = usuarioRepositorio.findById(atualizacao.getCliente().getId()).orElse(null);
            if (c != null) venda.setCliente(c);
        }
        if (atualizacao.getFuncionario() != null) {
            Usuario f = usuarioRepositorio.findById(atualizacao.getFuncionario().getId()).orElse(null);
            if (f != null) venda.setFuncionario(f);
        }

        Venda salvo = vendaRepositorio.save(venda);

        VendaDTO dto = converterParaDTO(salvo);
        EntityModel<VendaDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(VendaControle.class).obterVenda(salvo.getId())).withSelfRel());
        modelo.add(linkTo(methodOn(VendaControle.class).listar()).withRel("todas-vendas"));

        return ResponseEntity.ok(modelo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir venda", description = "Remove uma venda do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!vendaRepositorio.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Venda não encontrada.");
        }
        
        vendaRepositorio.deleteById(id);
        
        return ResponseEntity.ok("Venda excluída com sucesso.");
    }

    private VendaDTO converterParaDTO(Venda venda) {
        VendaDTO dto = new VendaDTO();
        dto.setId(venda.getId());
        dto.setCadastro(venda.getCadastro());
        dto.setIdentificacao(venda.getIdentificacao());
        dto.setMercadorias(venda.getMercadorias());
        dto.setServicos(venda.getServicos());
        
        if (venda.getCliente() != null) {
            dto.setClienteId(venda.getCliente().getId());
            dto.setClienteNome(venda.getCliente().getNome());
        }
        
        if (venda.getFuncionario() != null) {
            dto.setFuncionarioId(venda.getFuncionario().getId());
            dto.setFuncionarioNome(venda.getFuncionario().getNome());
        }
        if (venda.getVeiculo() != null) {
            dto.setVeiculoId(venda.getVeiculo().getId());
            dto.setVeiculoPlaca(venda.getVeiculo().getPlaca());
            dto.setVeiculoModelo(venda.getVeiculo().getModelo());
        }
        
        return dto;
    }
}