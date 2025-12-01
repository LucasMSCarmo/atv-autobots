package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;

public interface CredencialUsuarioSenhaRepositorio extends JpaRepository<CredencialUsuarioSenha, Long> {
    CredencialUsuarioSenha findByNomeUsuario(String nomeUsuario);
}