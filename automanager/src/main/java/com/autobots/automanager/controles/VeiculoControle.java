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

import com.autobots.automanager.dtos.VeiculoDTO;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/veiculo")
public class VeiculoControle {
    @Autowired
    private VeiculoRepositorio veiculoRepositorio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @GetMapping("/{id}")
    @Operation(summary = "Obter veículo por ID", description = "Retorna os detalhes de um veículo específico.")
    public ResponseEntity<?> obterVeiculo(@PathVariable Long id) {
        Veiculo veiculo = veiculoRepositorio.findById(id).orElse(null);
        if (veiculo == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Veículo não encontrado.");

        VeiculoDTO dto = converterParaDTO(veiculo);
        EntityModel<VeiculoDTO> modelo = EntityModel.of(dto);
        modelo.add(linkTo(methodOn(VeiculoControle.class).obterVeiculo(id)).withSelfRel());
        modelo.add(linkTo(methodOn(VeiculoControle.class).listar()).withRel("todos-veiculos"));
        
        if (dto.getProprietarioId() != null) {
            modelo.add(linkTo(methodOn(UsuarioControle.class).obterUsuario(dto.getProprietarioId())).withRel("proprietario"));
        }

        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar veículos de um usuário", description = "Retorna todos os veículos pertencentes a um usuário específico.")
    public ResponseEntity<?> listarPorUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");
        
        if (usuario.getVeiculos().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum veículo encontrado para este usuário.");
        }

        List<EntityModel<VeiculoDTO>> veiculosModelo = usuario.getVeiculos().stream()
            .map(v -> {
                VeiculoDTO dto = converterParaDTO(v);
                return EntityModel.of(dto, linkTo(methodOn(VeiculoControle.class).obterVeiculo(v.getId())).withSelfRel());
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(veiculosModelo, linkTo(methodOn(VeiculoControle.class).listarPorUsuario(usuarioId)).withSelfRel()));
    }

    @GetMapping
    @Operation(summary = "Listar todos os veículos", description = "Retorna uma lista de todos os veículos cadastrados no sistema.")
    public ResponseEntity<?> listar() {
        List<Veiculo> veiculos = veiculoRepositorio.findAll();
        if (veiculos.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nenhum veículo encontrado.");

        List<EntityModel<VeiculoDTO>> veiculosModelo = veiculos.stream()
            .map(v -> EntityModel.of(converterParaDTO(v), linkTo(methodOn(VeiculoControle.class).obterVeiculo(v.getId())).withSelfRel()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(veiculosModelo, linkTo(methodOn(VeiculoControle.class).listar()).withSelfRel()));
    }

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Cadastrar veículo", description = "Cadastra um novo veículo vinculado a um proprietário (usuário).")
    public ResponseEntity<?> cadastrar(@PathVariable Long usuarioId, @RequestBody Veiculo veiculo) {
        Usuario usuario = usuarioRepositorio.findById(usuarioId).orElse(null);
        if (usuario == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado.");

        veiculo.setProprietario(usuario);
        
        try {
            Veiculo salvo = veiculoRepositorio.save(veiculo);
            usuario.getVeiculos().add(salvo);
            usuarioRepositorio.save(usuario);
            EntityModel<VeiculoDTO> modelo = EntityModel.of(converterParaDTO(salvo));
            modelo.add(linkTo(methodOn(VeiculoControle.class).obterVeiculo(salvo.getId())).withSelfRel());
            return ResponseEntity.status(HttpStatus.CREATED).body(modelo);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: A placa ou identificação já existe no sistema.");
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar veículo", description = "Atualiza os dados de um veículo existente.")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Veiculo atualizacao) {
        Veiculo veiculo = veiculoRepositorio.findById(id).orElse(null);
        if (veiculo == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Veículo não encontrado.");

        if (atualizacao.getModelo() != null) veiculo.setModelo(atualizacao.getModelo());
        if (atualizacao.getPlaca() != null) veiculo.setPlaca(atualizacao.getPlaca());
        if (atualizacao.getTipo() != null) veiculo.setTipo(atualizacao.getTipo());

        try {
            Veiculo salvo = veiculoRepositorio.save(veiculo);
            return ResponseEntity.ok(EntityModel.of(converterParaDTO(salvo)));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Violação de dado: A placa ou identificação já existe no sistema.");
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir veículo", description = "Remove um veículo do sistema.")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        Veiculo veiculo = veiculoRepositorio.findById(id).orElse(null);
        if (veiculo == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Veículo não encontrado.");

        Usuario prop = veiculo.getProprietario();
        if (prop != null) {
            prop.getVeiculos().removeIf(v -> v.getId().equals(id));
            usuarioRepositorio.save(prop);
        }
        if (veiculoRepositorio.existsById(id)) veiculoRepositorio.deleteById(id);

        return ResponseEntity.ok("Veículo excluído.");
    }

    private VeiculoDTO converterParaDTO(Veiculo veiculo) {
        VeiculoDTO dto = new VeiculoDTO();
        dto.setId(veiculo.getId());
        dto.setModelo(veiculo.getModelo());
        dto.setPlaca(veiculo.getPlaca());
        dto.setTipo(veiculo.getTipo());
        
        if (veiculo.getProprietario() != null) {
            dto.setProprietarioId(veiculo.getProprietario().getId());
            dto.setProprietarioNome(veiculo.getProprietario().getNome());
        }
        return dto;
    }
}