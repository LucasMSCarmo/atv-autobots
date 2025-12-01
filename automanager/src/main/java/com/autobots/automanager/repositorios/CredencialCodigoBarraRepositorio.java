package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import com.autobots.automanager.entitades.CredencialCodigoBarra;

public interface CredencialCodigoBarraRepositorio extends JpaRepository<CredencialCodigoBarra, Long> {
    CredencialCodigoBarra findByCodigo(long codigo);
}