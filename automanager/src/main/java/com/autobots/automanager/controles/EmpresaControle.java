package com.autobots.automanager.controles;

import java.util.Date;
import java.util.List;
import java.util.Set;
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

import com.autobots.automanager.dtos.*;
import com.autobots.automanager.entitades.CredencialCodigoBarra;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Venda;
import com.autobots.automanager.repositorios.EmpresaRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/empresa")
public class EmpresaControle {
    @Autowired
    private EmpresaRepositorio empresaRepositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter empresa por ID", description = "Retorna apenas os dados cadastrais da empresa.")
    public ResponseEntity<?> obterEmpresa(@PathVariable Long id) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Empresa não encontrada.");
        }

        EmpresaDTO dto = converterParaDTO(empresa);

        EntityModel<EmpresaDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).listar()).withRel("todas-empresas"));
        
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarMercadorias(id)).withRel("mercadorias"));
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarServicos(id)).withRel("servicos"));
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarUsuarios(id)).withRel("usuarios"));
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarVendas(id)).withRel("vendas"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @Operation(summary = "Listar todas as empresas", description = "Retorna uma lista de empresas cadastradas.")
    public ResponseEntity<?> listar() {
        List<Empresa> empresas = empresaRepositorio.findAll();
        if (empresas.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma empresa encontrada.");
        }

        List<EntityModel<EmpresaDTO>> empresasModelo = empresas.stream()
            .map(empresa -> {
                EmpresaDTO dto = converterParaDTO(empresa);
                return EntityModel.of(dto, 
                    linkTo(methodOn(EmpresaControle.class).obterEmpresa(empresa.getId())).withSelfRel());
            })
            .collect(Collectors.toList());

        CollectionModel<EntityModel<EmpresaDTO>> colecao = CollectionModel.of(empresasModelo);
        colecao.add(linkTo(methodOn(EmpresaControle.class).listar()).withSelfRel());

        return ResponseEntity.ok(colecao);
    }

    @GetMapping("/{id}/mercadorias")
    @Operation(summary = "Listar mercadorias da empresa", description = "Rota própria para pegar o estoque da empresa.")
    public ResponseEntity<?> listarMercadorias(@PathVariable Long id) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null || empresa.getMercadorias().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma mercadoria encontrada para esta empresa.");
        }
        
        CollectionModel<Mercadoria> modelo = CollectionModel.of(empresa.getMercadorias());
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarMercadorias(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withRel("empresa"));
        
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/{id}/servicos")
    @Operation(summary = "Listar serviços da empresa", description = "Rota própria para pegar os serviços prestados pela empresa.")
    public ResponseEntity<?> listarServicos(@PathVariable Long id) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null || empresa.getServicos().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum serviço encontrado para esta empresa.");
        }
        
        CollectionModel<Servico> modelo = CollectionModel.of(empresa.getServicos());
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarServicos(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withRel("empresa"));
        
        return ResponseEntity.ok(modelo);
    }

    // --- CORREÇÃO AQUI ---
    @GetMapping("/{id}/usuarios")
    @Operation(summary = "Listar usuários da empresa", description = "Lista convertida para DTO para evitar erro de loop.")
    public ResponseEntity<?> listarUsuarios(@PathVariable Long id) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null || empresa.getUsuarios().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum usuário encontrado para esta empresa.");
        }
        
        List<EntityModel<UsuarioDTO>> usuariosDTO = empresa.getUsuarios().stream()
                .map(u -> {
                    UsuarioDTO dto = converterUsuarioParaDTO(u);
                    return EntityModel.of(dto, linkTo(methodOn(UsuarioControle.class).obterUsuario(u.getId())).withSelfRel());
                })
                .collect(Collectors.toList());
        
        CollectionModel<EntityModel<UsuarioDTO>> modelo = CollectionModel.of(usuariosDTO);
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarUsuarios(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withRel("empresa"));
        
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/{id}/vendas")
    @Operation(summary = "Listar vendas da empresa", description = "Lista convertida para DTO para evitar erro de loop.")
    public ResponseEntity<?> listarVendas(@PathVariable Long id) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null || empresa.getVendas().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhuma venda encontrada para esta empresa.");
        }

        Set<VendaDTO> vendasDTO = empresa.getVendas().stream()
                .map(this::converterVendaParaDTO)
                .collect(Collectors.toSet());
        
        CollectionModel<VendaDTO> modelo = CollectionModel.of(vendasDTO);
        modelo.add(linkTo(methodOn(EmpresaControle.class).listarVendas(id)).withSelfRel());
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withRel("empresa"));
        
        return ResponseEntity.ok(modelo);
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova empresa")
    public ResponseEntity<?> cadastrar(@RequestBody Empresa empresa) {
        if (empresa.getCadastro() == null) empresa.setCadastro(new Date());
        Empresa salvo = empresaRepositorio.save(empresa);
        EmpresaDTO dto = converterParaDTO(salvo);
        EntityModel<EmpresaDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(EmpresaControle.class).obterEmpresa(salvo.getId())).withSelfRel());
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar empresa por ID", description = "Atualiza os dados cadastrais de uma empresa específica.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Empresa atualizacao) {
        Empresa empresa = empresaRepositorio.findById(id).orElse(null);
        if (empresa == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Empresa não encontrada.");

        if (atualizacao.getRazaoSocial() != null) empresa.setRazaoSocial(atualizacao.getRazaoSocial());
        if (atualizacao.getNomeFantasia() != null) empresa.setNomeFantasia(atualizacao.getNomeFantasia());
        
        if (atualizacao.getEndereco() != null) {
            if (empresa.getEndereco() == null) {
                empresa.setEndereco(atualizacao.getEndereco());
            } else {
                empresa.setEndereco(atualizacao.getEndereco());
            }
        }

        if (atualizacao.getTelefones() != null && !atualizacao.getTelefones().isEmpty()) {
            empresa.setTelefones(atualizacao.getTelefones());
        }
        
        Empresa salvo = empresaRepositorio.save(empresa);
        return ResponseEntity.ok(EntityModel.of(converterParaDTO(salvo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir empresa por ID", description = "Remove uma empresa específica do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!empresaRepositorio.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Empresa não encontrada.");
        empresaRepositorio.deleteById(id);
        return ResponseEntity.ok("Empresa excluída com sucesso.");
    }

    private EmpresaDTO converterParaDTO(Empresa empresa) {
        EmpresaDTO dto = new EmpresaDTO();
        dto.setId(empresa.getId());
        dto.setRazaoSocial(empresa.getRazaoSocial());
        dto.setNomeFantasia(empresa.getNomeFantasia());
        dto.setCadastro(empresa.getCadastro());
        
        if (empresa.getEndereco() != null) {
            EnderecoDTO eDto = new EnderecoDTO();
            eDto.setId(empresa.getEndereco().getId());
            eDto.setRua(empresa.getEndereco().getRua());
            eDto.setCidade(empresa.getEndereco().getCidade());
            eDto.setEstado(empresa.getEndereco().getEstado());
            eDto.setNumero(empresa.getEndereco().getNumero());
            eDto.setBairro(empresa.getEndereco().getBairro());
            eDto.setCodigoPostal(empresa.getEndereco().getCodigoPostal());
            eDto.setInformacoesAdicionais(empresa.getEndereco().getInformacoesAdicionais());
            dto.setEndereco(eDto);
        }
        
        if (empresa.getTelefones() != null) {
            dto.setTelefones(empresa.getTelefones().stream().map(t -> {
                TelefoneDTO tDto = new TelefoneDTO();
                tDto.setId(t.getId());
                tDto.setDdd(t.getDdd());
                tDto.setNumero(t.getNumero());
                return tDto;
            }).collect(Collectors.toSet()));
        }
        return dto;
    }

    private VendaDTO converterVendaParaDTO(Venda venda) {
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

    private UsuarioDTO converterUsuarioParaDTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setNomeSocial(usuario.getNomeSocial());
        dto.setPerfis(usuario.getPerfis());

        if (usuario.getEndereco() != null) {
            EnderecoDTO eDto = new EnderecoDTO();
            eDto.setId(usuario.getEndereco().getId());
            eDto.setRua(usuario.getEndereco().getRua());
            eDto.setCidade(usuario.getEndereco().getCidade());
            eDto.setEstado(usuario.getEndereco().getEstado());
            eDto.setNumero(usuario.getEndereco().getNumero());
            eDto.setBairro(usuario.getEndereco().getBairro());
            eDto.setCodigoPostal(usuario.getEndereco().getCodigoPostal());
            eDto.setInformacoesAdicionais(usuario.getEndereco().getInformacoesAdicionais());
            dto.setEndereco(eDto);
        }

        if (usuario.getTelefones() != null) {
            dto.setTelefones(usuario.getTelefones().stream().map(t -> {
                TelefoneDTO tDto = new TelefoneDTO();
                tDto.setId(t.getId());
                tDto.setDdd(t.getDdd());
                tDto.setNumero(t.getNumero());
                return tDto;
            }).collect(Collectors.toSet()));
        }

        if (usuario.getDocumentos() != null) {
            dto.setDocumentos(usuario.getDocumentos().stream().map(d -> {
                DocumentoDTO dDto = new DocumentoDTO();
                dDto.setId(d.getId());
                dDto.setNumero(d.getNumero());
                dDto.setTipo(d.getTipo().toString());
                dDto.setDataEmissao(d.getDataEmissao());
                return dDto;
            }).collect(Collectors.toSet()));
        }

        if (usuario.getEmails() != null) {
            dto.setEmails(usuario.getEmails().stream().map(e -> {
                EmailDTO eDto = new EmailDTO();
                eDto.setId(e.getId());
                eDto.setEndereco(e.getEndereco());
                return eDto;
            }).collect(Collectors.toSet()));
        }

        if (usuario.getCredenciais() != null) {
            dto.setCredenciais(usuario.getCredenciais().stream().map(c -> {
                CredencialDTO cDto = new CredencialDTO();
                cDto.setId(c.getId());
                cDto.setCriacao(c.getCriacao());
                cDto.setUltimoAcesso(c.getUltimoAcesso());
                cDto.setInativo(c.isInativo());
                if (c instanceof CredencialUsuarioSenha) {
                    cDto.setNomeUsuario(((CredencialUsuarioSenha) c).getNomeUsuario());
                } else if (c instanceof CredencialCodigoBarra) {
                    cDto.setCodigo(((CredencialCodigoBarra) c).getCodigo());
                }
                return cDto;
            }).collect(Collectors.toSet()));
        }

        return dto;
    }
}