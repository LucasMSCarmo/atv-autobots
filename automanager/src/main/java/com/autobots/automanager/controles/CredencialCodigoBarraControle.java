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
import com.autobots.automanager.entitades.CredencialCodigoBarra;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.CredencialCodigoBarraRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/credencial/codigo")
public class CredencialCodigoBarraControle {
    @Autowired
    private CredencialCodigoBarraRepositorio repositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar credencial de código de barras", description = "Vincula um código a um usuário.")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody CredencialCodigoBarra credencial) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        }
        
        if (repositorio.findByCodigo(credencial.getCodigo()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Código já cadastrado.");
        }

        credencial.setCriacao(new Date());
        credencial.setInativo(false);
        
        try {
            CredencialCodigoBarra salvo = repositorio.save(credencial);
            usuario.getCredenciais().add(salvo);
            usuarioRepositorio.save(usuario);

            CredencialDTO dto = converterParaDTO(salvo);
            EntityModel<CredencialDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(CredencialControle.class).obterCredencial(salvo.getId())).withSelfRel());
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
            
        } catch (DataIntegrityViolationException e) {
             return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O código de barras já existe.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar código de barras", description = "Atualiza o código numérico.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody CredencialCodigoBarra atualizacao) {
        CredencialCodigoBarra alvo = repositorio.findById(id).orElse(null);
        if (alvo == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Credencial não encontrada.");
        }
        if (atualizacao.getCodigo() != 0) alvo.setCodigo(atualizacao.getCodigo());
        
        try {
            CredencialCodigoBarra salvo = repositorio.save(alvo);
            CredencialDTO dto = converterParaDTO(salvo);
            EntityModel<CredencialDTO> modelo = EntityModel.of(dto);
            modelo.add(linkTo(methodOn(CredencialControle.class).obterCredencial(id)).withSelfRel());
            return ResponseEntity.ok(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: O código de barras já existe.");
        }
    }
    
    private CredencialDTO converterParaDTO(CredencialCodigoBarra credencial) {
        CredencialDTO dto = new CredencialDTO();
        dto.setId(credencial.getId());
        dto.setCriacao(credencial.getCriacao());
        dto.setUltimoAcesso(credencial.getUltimoAcesso());
        dto.setInativo(credencial.isInativo());
        dto.setCodigo(credencial.getCodigo());
        return dto;
    }
}