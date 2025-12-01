package com.autobots.automanager.dtos;
import java.util.Date;
import lombok.Data;

@Data
public class DocumentoDTO {
    private Long id;
    private String tipo;
    private String numero;
    private Date dataEmissao;
}