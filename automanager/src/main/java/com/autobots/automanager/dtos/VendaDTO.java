package com.autobots.automanager.dtos;

import java.util.Date;
import java.util.Set;

import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;

import lombok.Data;

@Data
public class VendaDTO {
    private Long id;
    private Date cadastro;
    private String identificacao;
    
    private Long clienteId;
    private String clienteNome;
    
    private Long funcionarioId;
    private String funcionarioNome;
    
    private Long veiculoId;
    private String veiculoPlaca;
    private String veiculoModelo;

    private Set<Mercadoria> mercadorias;
    private Set<Servico> servicos;
}