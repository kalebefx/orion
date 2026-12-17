# Java básico

A linguagem em si, sem Spring.

## Strings e listas

*Aprendido no console de estudo (antes da S05).*

### String.isBlank()
Retorna `true` se a String for vazia ou só tiver espaços. Diferente de `.isEmpty()`, que não considera espaços.

```java
if (nome.isBlank()) // "   " → true
```

### .equalsIgnoreCase()
Compara duas Strings ignorando maiúsculas e minúsculas.

```java
"Java".equalsIgnoreCase("java") // → true
```

### StringBuilder + sb.append()
Monta Strings de forma eficiente dentro de laços. Termine sempre com `.toString()`.

```java
StringBuilder sb = new StringBuilder();
sb.append("Dia: " + bloco.getDiaDaSemana() + "\n");
return sb.toString();
```

### .add() e .size()
`.add()` coloca um elemento no fim de uma `List`. `.size()` devolve quantos elementos ela tem.

```java
this.habitos.add(novoHabito);
lista.size(); // → int com o total
```

### for-each com objeto próprio

```java
for (Bloco bloco : semana.getListaBlocos()) {
    // bloco = cada elemento da lista
}
```

### Expressão lambda ( e -> ) e removeIf()
O nome antes do `->` representa cada elemento da coleção. É um atalho para uma lógica curta.

```java
this.habitos.removeIf(h -> h.getNome().equalsIgnoreCase(nome));
//                    ^    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
//              parâmetro          condição (corpo)
```

## Classes e objetos

*S05 · 29/11/2026*

### Método × construtor
- **Construtor:** tem o **mesmo nome da classe** e **não tem tipo de retorno**. Roda no `new`.
- **Método:** tem um **tipo de retorno** antes do nome (ou `void`).

```java
public Atributo(Usuario usuario, String nome, ...) { ... }        // construtor
ProblemDetail tratarRegraNegocio(RegraNegocioException e) { ... } // método
```

### Modificadores de acesso (public, protected, private)
Dizem **quem pode usar** uma classe, um campo, um construtor ou um método.

| Modificador | Quem pode usar | Exemplo no Orion |
|---|---|---|
| `public` | Qualquer classe, de qualquer pacote | O construtor com parâmetros da entidade: o service (outro pacote) usa |
| `protected` | Só o **mesmo pacote** e as classes **filhas** | O construtor vazio da entidade: só o JPA usa |
| *(nada)* | Só o mesmo pacote | Os métodos do `TratadorGlobalDeErros`: só o Spring chama |
| `private` | Só a **própria classe** | Os campos das entidades: de fora, só pelos getters |

Regra prática: dê o **menor acesso possível**. Se ninguém de fora precisa, não deixe aberto.

### Herança com extends e super(...)
`extends` faz a classe ser filha de outra e herdar seus campos e métodos.
`super(...)` chama o construtor da classe mãe.

```java
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem); // a mãe guarda a mensagem
    }
}
e.getMessage(); // método herdado da mãe
```

### Tipos primitivos e classes
O Java tem tipos **primitivos** (minúsculos) e as **classes** equivalentes (maiúsculas).

| Primitivo | Classe | Diferença que importa |
|---|---|---|
| `long` | `Long` | `long` nunca é vazio (começa em 0). `Long` pode ser `null` |
| `int` | `Integer` | Mesma ideia |
| `char` | `String` | `char` guarda **uma** letra (`'#'`). `String` guarda um texto (`"#FF5733"`) |
| `double` | `BigDecimal` | `double` arredonda (0.1 + 0.2 = 0.30000000000000004). `BigDecimal` é exato |
| `boolean` | `Boolean` | `boolean` é só `true` ou `false`. `Boolean` também pode ser `null` |

No Orion:
- **`Long id`**: fica `null` até o banco gerar, e é assim que o JPA sabe que o objeto ainda não foi salvo.
- **`String cor`**: a cor tem 7 caracteres.
- **`BigDecimal metaHorasSemanais`**: 7.5 horas tem que ser exatamente 7.5.
- **`boolean ativo`** no `alterarAtivo`: "ativo = nulo" não faz sentido, e o primitivo impede isso.
- **`Boolean ativo`** no filtro `?ativo=` do listar: o `null` é útil e quer dizer "não mandaram filtro" (três estados: todos, só ativos, só desativados).

### Declarar uma variável com o resultado de um método (método fábrica)
Leia **da direita para a esquerda**: o lado direito cria o objeto, e o `=` guarda na variável.

```java
ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
└── tipo ──┘ └ nome ┘   └─ classe ─┘ └──── método ───┘ └─ 1º argumento ─┘ └ 2º argumento ┘
```

`forStatusAndDetail` é um **método estático** (chamado pela classe, sem `new`) que funciona como uma "fábrica".
Os argumentos vão entre parênteses, separados por vírgula, **na ordem** que o método espera.

### Ponto × espaço
- O **ponto** acessa algo **dentro** de uma classe ou objeto: `ProblemDetail.forStatusAndDetail`, `e.getMessage()`.
- O **espaço** separa **tipo e nome**: `RegraNegocioException e`, `String nome`.

### camelCase × snake_case
- **Java:** camelCase → `senhaHash`, `metaHorasSemanais`.
- **Banco:** snake_case → `senha_hash`, `meta_horas_semanais`.

## record
*S05 · 03/12/2026*

Classe **imutável** escrita em uma linha, feita para carregar dados (Java 16+). É o formato dos DTOs.

```java
public record AtributoResponse(Long id, String nome) { }
```

O Java gera sozinho: o construtor com todos os campos, os "getters", o `equals`, o `hashCode` e o `toString`.

| Classe comum | record |
|---|---|
| `atributo.getNome()` | `response.nome()` (sem o "get") |
| Pode ter `setNome(...)` | Não tem setter: depois de criado, não muda |
| Você escreve construtor e getters | O Java escreve |

Pode ter métodos `static`, como o `AtributoResponse.de(atributo)`.
**Entidade não pode ser record**, porque o JPA precisa do construtor vazio e de alterar os campos.

## enum
*S07 · 17/12/2026*

Tipo com uma **lista fechada de valores**. Só existem os valores escritos ali, e nenhum outro.

```java
public enum Aparencia {
    CLARO,
    ESCURO
}
```

- Cada valor (`CLARO`, `ESCURO`) **não é uma String**. É um objeto do próprio tipo `Aparencia`. O Java o torna `public static final` sozinho, por isso não se escreve tipo nem modificador.
- Usa-se pelo nome do tipo: `Aparencia.CLARO`.
- `Aparencia.CLARO.name()` devolve o texto `"CLARO"`. `Aparencia.valueOf("CLARO")` faz o caminho inverso.
- Um arquivo por enum, com o mesmo nome dele (`Aparencia.java`), como as classes.
- Nomes em MAIÚSCULAS e **sem acento** (`TERCA`, `SABADO`), porque o texto vai para o banco e para o JSON.

**Por que não usar String?** Uma String aceita `"claro"`, `"Clara"` ou `"banana"`. O enum só aceita os valores da lista. Valor errado no código **não compila**, e valor errado no JSON vira **400** sozinho.

**No banco:** use `@Enumerated(EnumType.STRING)` no campo da entidade. Sem isso, o JPA grava a **posição** (CLARO = 0, ESCURO = 1). Se alguém mudar a ordem do enum, os dados antigos passam a significar outra coisa.

No Orion: `DiaSemana` (SEGUNDA a DOMINGO, em `Usuario.inicioSemana`) e `Aparencia` (CLARO, ESCURO).
