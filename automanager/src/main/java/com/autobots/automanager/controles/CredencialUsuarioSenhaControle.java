package com.autobots.automanager.controles;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.autobots.automanager.dtos.CredencialDTO;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.CredencialUsuarioSenhaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/credencial/senha")
public class CredencialUsuarioSenhaControle {
    @Autowired
    private CredencialUsuarioSenhaRepositorio repositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar usuário/senha", description = "Vincula login e senha a um usuário.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody CredencialUsuarioSenha credencial) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }
        
        if (repositorio.findByNomeUsuario(credencial.getNomeUsuario()) != null) {
             return ResponseEntity.status(HttpStatus.CONFLICT).body("Nome de usuário já existe.");
        }

        credencial.setCriacao(new Date());
        credencial.setInativo(false);
        
        try {
            CredencialUsuarioSenha salvo = repositorio.save(credencial);
            usuario.getCredenciais().add(salvo);
            usuarioRepositorio.save(usuario);

            CredencialDTO dto = converterParaDTO(salvo);
            EntityModel<CredencialDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(CredencialControle.class).obterCredencial(salvo.getId())).withSelfRel());
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O nome de usuário já existe ou outro campo é inválido.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário/senha", description = "Atualiza senha ou nome de usuário.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody CredencialUsuarioSenha atualizacao) {
        CredencialUsuarioSenha alvo = repositorio.findById(id).orElse(null);
        if (alvo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Credencial não encontrada.");
        }
        
        if (atualizacao.getSenha() != null) alvo.setSenha(atualizacao.getSenha());
        if (atualizacao.getNomeUsuario() != null) alvo.setNomeUsuario(atualizacao.getNomeUsuario());
        
        try {
            repositorio.save(alvo);
            CredencialDTO dto = converterParaDTO(alvo);
            EntityModel<CredencialDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(CredencialControle.class).obterCredencial(id)).withSelfRel());
            return ResponseEntity.ok(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O nome de usuário já existe.");
        }
    }
    
    private CredencialDTO converterParaDTO(CredencialUsuarioSenha credencial) {
        CredencialDTO dto = new CredencialDTO();
        dto.setId(credencial.getId());
        dto.setCriacao(credencial.getCriacao());
        dto.setUltimoAcesso(credencial.getUltimoAcesso());
        dto.setInativo(credencial.isInativo());
        dto.setNomeUsuario(credencial.getNomeUsuario());
        return dto;
    }
}