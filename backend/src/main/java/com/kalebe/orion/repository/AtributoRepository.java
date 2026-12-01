package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;

public interface AtributoRepository extends JpaRepository<Atributo, Long> {
    List<Atributo> findByUsuario(Usuario usuario);
    Optional<Atributo> findByIdAndUsuario(Long id, Usuario usuario);

    
}