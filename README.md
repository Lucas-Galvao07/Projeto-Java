# Projeto-Java

Simulador de batalhas Pokémon feito em Java com interface Swing. Os dados de
Pokémon, golpes e efetividade de tipos vêm da [PokéAPI](https://pokeapi.co/);
treinadores NPC e equipes são lidos do MySQL. As respostas da API são
armazenadas em cache local na pasta `Pokemon/cache`.

## Requisitos

- JDK 25
- Maven
- MySQL
- Acesso à internet na primeira consulta à PokéAPI

## Preparar o banco de dados

1. Abra `tabelas_pokemon.sql` no MySQL Workbench ou execute-o com o cliente
   MySQL. O script cria o banco `pokebatalha`, as tabelas e alguns NPCs com
   suas equipes.
2. **Atenção:** o script começa com `DROP DATABASE IF EXISTS pokebatalha`.
   Executá-lo novamente apaga os dados existentes desse banco. Faça backup
   antes de executá-lo em um banco que já tenha dados.
3. Na pasta `Pokemon`, crie o arquivo local de configuração a partir do modelo:

   ```powershell
   Copy-Item .\src\main\resources\db.example .\src\main\resources\db.properties
   ```

4. Edite `src/main/resources/db.properties` e informe os dados do seu MySQL:

   ```properties
   db.url=jdbc:mysql://localhost:3306/pokebatalha?useSSL=false&serverTimezone=UTC
   db.user=seu_usuario
   db.password=sua_senha
   ```

   O nome do banco na URL deve corresponder ao banco criado pelo script. O
   `db.properties` é local e ignorado pelo Git; não publique suas credenciais.

## Informar o jogador e a equipe

Atualmente, a inicialização da partida está definida em
`Pokemon/src/main/java/school/sptech/Main.java`. Para uma partida rápida,
altere o nome do `Jogador` e as chamadas `adicionarPokemon` nesse arquivo:

```java
Jogador jogador = new Jogador(0, "Seu nome", 0, 0);
jogador.adicionarPokemon(pokemonService.criarPokemon("pikachu"));
jogador.adicionarPokemon(pokemonService.criarPokemon("charizard"));
```

Use nomes ou IDs válidos da PokéAPI. A equipe aceita de 1 a 6 Pokémon. Cada
Pokémon e seus golpes são carregados pela API; não é necessário cadastrar seus
atributos manualmente.

O projeto também tem `TreinadorService.cadastrar` e
`TreinadorService.carregarEquipe` para gravar um treinador e IDs de Pokémon
no banco. Por exemplo, no fluxo de inicialização:

```java
treinadorService.cadastrar(jogador, List.of(25, 6));
treinadorService.carregarEquipe(jogador);
```

Esse cadastro persistente ainda não é acionado pela tela nem pelo `Main`: a
partida padrão usa o jogador e a equipe definidos diretamente no código. Para
usar o cadastro persistente, conecte esse fluxo à inicialização e evite
cadastrar novamente um nome já existente (`treinador.nome` é único).

Os NPCs são sorteados entre os registros das tabelas `treinador`,
`treinador_npc` e `equipe_pokemon`, criados pelo script SQL. Se adicionar um
NPC manualmente, grave primeiro o treinador, depois os dados de NPC e, por
fim, entre 1 e 6 Pokémon na equipe. `pokemon_api_id` deve ser um ID válido da
PokéAPI; `posicao` define a ordem da equipe.

## Executar

Na pasta `Pokemon`, compile com:

```powershell
mvn compile
```

Depois, execute a classe `school.sptech.Main` pela sua IDE, com o diretório de
trabalho definido como `Pokemon`. A aplicação abre a janela de batalha e
atualiza o placar do jogador no banco ao vencer ou perder (quando há um
registro correspondente).


## Arquitetura do Sistema (C4 - Componentes)

![Arquitetura de Componentes - C4 Nível 3](docs/arquitetura-c4-componentes.svg)

## Diagrama de Classes (Camada Model)

![Diagrama de Classes da camada Model](docs/diagrama-classes-model.svg)