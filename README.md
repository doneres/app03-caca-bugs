# Caça-Bugs: Central de Bugs

App Android em Java para a atividade **APP 03 – Bug Hunter**.

Registre bugs, marque-os como corrigidos e ganhe pontos. Tudo em uma única tela.

## Autoria

| | |
|---|---|
| **Aluno** | Douglas Neres Cavalcanti |
| **Matrícula** | 20242012000180 |
| **Disciplina** | DESENVOLVIMENTO DE APLICATIVOS P DISPOSITIVOS MOVÉIS - 2026/2 C01 |
| **Professor** | [Fernando Gonçalves Abadia](https://github.com/ferdinandiz) |
| **Entrega** | 11 de Dezembro de 2026 |

## Como usar

1. Preencha **título**, **módulo** e **descrição** (mínimo de 10 caracteres).
2. Escolha a **gravidade** de 1 a 5 e toque em **Registrar bug**.
3. **Toque** num cartão para marcar como corrigido (ou reabrir).
4. **Segure** um cartão para excluir.

Cada bug corrigido vale **gravidade × 10 pontos**.

## Gravidade

| Nível | Cor |
|---|---|
| 1 e 2: Baixa | 🟢 Verde |
| 3: Média | 🟡 Amarelo |
| 4: Alta e 5: Crítica | 🔴 Vermelho |

Um bug corrigido fica cinza, com o título riscado e um ✓ verde no ícone.

## Estrutura do código

| Arquivo | Função |
|---|---|
| `Bug.java` | Modelo: código, título, módulo, descrição, gravidade, status e imagem |
| `BugAdapter.java` | Adapter e as interfaces de clique e clique longo |
| `BugViewHolder.java` | Preenche cada cartão (`bind`) |
| `MainActivity.java` | Formulário, lista e painel |
| `item_bug.xml` | Layout do cartão |

## O que foi usado

- RecyclerView com LinearLayoutManager (altura 0dp, fora de ScrollView)
- ArrayList, Adapter, ViewHolder e View Binding
- `notifyItemInserted`, `notifyItemChanged` e `notifyItemRemoved`
- ConstraintLayout como raiz e SeekBar para a gravidade

## Como rodar

Abra a pasta no **Android Studio** e clique em **Run ▶**.

Ou pelo terminal:
```
.\gradlew.bat installDebug
```
