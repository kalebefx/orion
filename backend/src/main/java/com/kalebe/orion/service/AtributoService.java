package com.kalebe.orion.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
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

    /** RN01: lista só os atributos do próprio usuário. */
    public List<Atributo> listarAtributos(Usuario usuario) {
        return atributoRepository.findByUsuario(usuario);
    }

    public Atributo buscarAtributoPorId(Long id, Usuario usuario) {
        return buscarDoUsuario(id, usuario);
    }

    public Atributo editarAtributo(Long id, Usuario usuario, String nome, String cor, BigDecimal metaHorasSemanais) {
        Atributo atributo = buscarDoUsuario(id, usuario);

        atributo.setNome(nome);
        atributo.setCor(cor);
        atributo.setMetaHorasSemanais(metaHorasSemanais);

        return atributoRepository.save(atributo);
    }

    /**
     * RN01: busca o atributo só entre os do usuário. Se não existe ou é de outro
     * usuário, responde 404, como se ele não existisse.
     */
    private Atributo buscarDoUsuario(Long id, Usuario usuario) {
        return atributoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atributo não encontrado."));
    }
}
