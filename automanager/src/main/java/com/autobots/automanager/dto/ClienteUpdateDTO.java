package com.autobots.automanager.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClienteUpdateDTO {
  private String nome;
  private String nomeSocial;
  private Date dataNascimento;
}