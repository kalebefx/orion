package com.kalebe.orion.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.repository.AtributoRepository;

@Service
public class AtributoService {
    private final AtributoRepository atributoRepository;

    public AtributoService(AtributoRepository atributoRepository) {
        this.atributoRepository = atributoRepository;
    }

    public Atributo adicionarAtributo(
            Usuario usuario,
            String nome,
            String cor,
            BigDecimal metaHorasSemanais) {

        Atributo atributo = new Atributo(
                usuario,
                nome,
                cor,
                metaHorasSemanais);
        return atributoRepository.save(atributo);
    }

    public List<Atributo> listarAtributos() {
        return atributoRepository.findAll();

    }

    public Optional<Atributo> buscarAtributoPorId(Long id) {
        return atributoRepository.findById(id);
    }

}
