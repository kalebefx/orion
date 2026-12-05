# Exceções em Java

*S05 · 29/11/2026*

## O que é uma exceção
Um objeto que interrompe o fluxo normal quando algo dá errado. Ela sobe pela pilha de chamadas
(service → controller → Spring) até alguém tratá-la. Se ninguém tratar, o Spring devolve um erro 500 genérico.

```java
throw new RecursoNaoEncontradoException("Atributo não encontrado");
throw new IllegalArgumentException("Nome não pode ser vazio."); // exceção do próprio Java
```

## A árvore das exceções
Essas classes vêm do próprio Java (`java.lang`, sem import). Ninguém decora a biblioteca padrão:
aprende-se usando e consultando o Javadoc. A árvore é só **herança**.

```
Throwable
├── Error                  ← problema da JVM (falta de memória). Não se trata.
└── Exception              ← checked: o compilador obriga a declarar "throws"
    └── RuntimeException   ← unchecked: sobe livre, sem "throws"
        ├── IllegalArgumentException
        ├── NullPointerException
        ├── RecursoNaoEncontradoException (nossa)
        └── RegraNegocioException (nossa)
```

## Checked × unchecked
- **Checked (`Exception`):** todo método por onde ela passa precisa declarar `throws`.
- **Unchecked (`RuntimeException`):** não precisa. É o padrão do Spring.

No Orion as exceções são unchecked porque quem trata é um lugar só, o tratador global.
Os métodos do meio (service, controller) não precisam saber delas.

## Exceção personalizada
Uma classe própria que estende `RuntimeException`. Dá nome ao problema de negócio
e pode carregar dados extras, como o ID da regra.

```java
public class RegraNegocioException extends RuntimeException {
    private final String regra; // ex.: "RN09"

    public RegraNegocioException(String regra, String mensagem) {
        super(mensagem);
        this.regra = regra;
    }

    public String getRegra() { return regra; }
}
```

No service:

```java
throw new RegraNegocioException("RN09", "Já existe um atributo chamado 'Saúde'.");
```

Como as exceções viram resposta HTTP: [spring-boot.md → Tratamento global de erros](spring-boot.md#tratamento-global-de-erros).
