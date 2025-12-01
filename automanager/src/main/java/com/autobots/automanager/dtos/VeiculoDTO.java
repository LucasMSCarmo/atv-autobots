package com.autobots.automanager.dtos;

import com.autobots.automanager.enumeracoes.TipoVeiculo;
import lombok.Data;

@Data
public class VeiculoDTO {
    private Long id;
    private TipoVeiculo tipo;
    private String modelo;
    private String placa;
    
    private Long proprietarioId;
    private String proprietarioNome;
}