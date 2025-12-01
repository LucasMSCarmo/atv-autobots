package com.autobots.automanager.controles;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.autobots.automanager.dtos.CredencialDTO;
import com.autobots.automanager.dtos.DocumentoDTO;
import com.autobots.automanager.dtos.EmailDTO;
import com.autobots.automanager.dtos.EnderecoDTO;
import com.autobots.automanager.dtos.TelefoneDTO;
import com.autobots.automanager.dtos.UsuarioDTO;
import com.autobots.automanager.entitades.CredencialCodigoBarra;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/usuario")
public class UsuarioControle {

    @Autowired
    private UsuarioRepositorio repositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter usuário por ID", description = "Retorna os detalhes de um usuário específico.")
    public ResponseEntity<?> obterUsuario(@PathVariable long id) {
        Usuario usuario = repositorio.findById(id).orElse(null);
        if (usuario == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");

        UsuarioDTO dto = converterParaDTO(usuario);
        EntityModel<UsuarioDTO> modelo = EntityModel.of(dto);

        modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuario(id)).withSelfRel());
        modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuarios()).withRel("todos-usuarios"));
        modelo.add(linkTo(methodOn(VeiculoControle.class).listarPorUsuario(id)).withRel("veiculos"));

        return ResponseEntity.ok(modelo);
    }

    @GetMapping
    @Operation(summary = "Listar todos os usuários", description = "Retorna uma lista de todos os usuários cadastrados.")
    public ResponseEntity<?> obterUsuarios() {
        List<Usuario> usuarios = repositorio.findAll();
        if (usuarios.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum usuário encontrado.");

        List<EntityModel<UsuarioDTO>> modelos = usuarios.stream()
                .map(u -> {
                    UsuarioDTO dto = converterParaDTO(u);
                    return EntityModel.of(dto,
                            linkTo(methodOn(UsuarioControle.class).obterUsuario(u.getId())).withSelfRel());
                })
                .collect(Collectors.toList());

        return ResponseEntity
                .ok(CollectionModel.of(modelos, linkTo(methodOn(UsuarioControle.class).obterUsuarios()).withSelfRel()));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo usuário", description = "Cria um novo usuário.")
    public ResponseEntity<?> cadastrarUsuario(@RequestBody Usuario usuario) {
        Usuario salvo = repositorio.save(usuario);
        UsuarioDTO dto = converterParaDTO(salvo);
        EntityModel<UsuarioDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuario(salvo.getId())).withSelfRel());
        return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza dados básicos do usuário.")
    public ResponseEntity<?> atualizarUsuario(@PathVariable long id, @RequestBody Usuario atualizacao) {
        Usuario usuario = repositorio.findById(id).orElse(null);
        if (usuario == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");

        if (atualizacao.getNome() != null)
            usuario.setNome(atualizacao.getNome());
        if (atualizacao.getNomeSocial() != null)
            usuario.setNomeSocial(atualizacao.getNomeSocial());
        if (atualizacao.getPerfis() != null)
            usuario.setPerfis(atualizacao.getPerfis());

        repositorio.save(usuario);
        return ResponseEntity.ok(EntityModel.of(converterParaDTO(usuario)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário", description = "Remove um usuário do sistema.")
    public ResponseEntity<?> excluirUsuario(@PathVariable long id) {
        if (!repositorio.existsById(id))
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        repositorio.deleteById(id);
        return ResponseEntity.ok("Usuário excluído.");
    }

    private UsuarioDTO converterParaDTO(Usuario usuario) {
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

        dto.setTelefones(usuario.getTelefones().stream().map(t -> {
            TelefoneDTO tDto = new TelefoneDTO();
            tDto.setId(t.getId());
            tDto.setDdd(t.getDdd());
            tDto.setNumero(t.getNumero());
            return tDto;
        }).collect(Collectors.toSet()));

        dto.setDocumentos(usuario.getDocumentos().stream().map(d -> {
            DocumentoDTO dDto = new DocumentoDTO();
            dDto.setId(d.getId());
            dDto.setNumero(d.getNumero());
            dDto.setTipo(d.getTipo().toString());
            dDto.setDataEmissao(d.getDataEmissao());
            return dDto;
        }).collect(Collectors.toSet()));

        dto.setEmails(usuario.getEmails().stream().map(e -> {
            EmailDTO eDto = new EmailDTO();
            eDto.setId(e.getId());
            eDto.setEndereco(e.getEndereco());
            return eDto;
        }).collect(Collectors.toSet()));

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

        return dto;
    }
}