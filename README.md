# MediClinic — Padrões Comportamentais (AV3)

## Como executar
```bash
javac -d out $(find src -name "*.java")
java -cp out br.edu.clinica.main.ClinicaMain
```

## Responsáveis
| Padrão | Responsável |
|---|---|
| Iterator | João Alberto |
| Memento | Guilherme Alencar |
| State | Hebert Santos |
| Strategy | Alan |
| Observer | Luiz Luna |

---

## Iterator — João Alberto
- **Problema:** `FilaService` guardava um `ArrayList` e percorria só a ordem de inserção com o iterador da própria lista. Quem listava a fila conhecia a estrutura e não havia como percorrer a mesma fila por prioridade clínica sem reordenar essa lista.
- **Arquivos:**
    - Modificados:
        - `service/FilaService` e `controller/AtendimentoController` (método `listarPacientesFila`)
    - Criados:
        - `iterator/FilaPacientes` (agregado, `Iterable<Paciente>`), `iterator/IteradorFila`, `iterator/PacienteNaFila`, `iterator/Prioridade`, `iterator/OrdemFila`
        - `test/br/edu/clinica/iterator/FilaPacientesTeste`
- **Como verificar:**
    - Execução: a seção "Iterator - Fila de Pacientes" entra Clara (NORMAL), Diego (EMERGENCIA), Elena (PREFERENCIAL) e Fabio (NORMAL). Na ordem de chegada a saída é Clara, Diego, Elena, Fabio. Na ordem de prioridade é Diego, Elena, Clara, Fabio.
    - Testes:
      ```bash
      javac -d out $(find src test -name "*.java")
      java -cp out br.edu.clinica.iterator.FilaPacientesTeste
      ```
      Deve terminar com "Todos os testes do Iterator passaram.".
- **Branch:** `iterator`

## Memento — Guilherme Alencar
- **Problema:** `ProntuarioService` guardava o texto atual e uma pilha de strings. O serviço precisava conhecer o estado do prontuário para salvar e restaurar cada versão.
- **Arquivos**
    - Modificados
        - `service/ProntuarioService` coordena as edições e o desfazer. `controller/AtendimentoController` demonstra a restauração em `historicoProntuario`.
    - Criados
        - `memento/Prontuario` (Originator) captura e restaura o próprio estado por meio de `Prontuario.Snapshot` (Memento), uma versão imutável.
        - `memento/HistoricoProntuario` (Caretaker) guarda as versões em uma pilha. Cada desfazer retira a versão mais recente.
        - `test/br/edu/clinica/memento/ProntuarioTeste.java`
- **Como verificar**
    - Execute `ClinicaMain`. A seção “Memento - Histórico / Desfazer” escreve duas entradas e, ao desfazer a segunda, exibe `[Service] (undo) Restaurado: Entrada 1: sinais vitais estáveis`.
    - Para executar os testes no PowerShell:
      ```powershell
      javac -encoding UTF-8 -d out (Get-ChildItem -Path src,test -Recurse -Filter *.java).FullName
      java -cp out br.edu.clinica.memento.ProntuarioTeste
      ```
      A saída termina com “Todos os testes do Memento passaram.”.
- **Branch** `feat/memento`

## State — Hebert Santos
- **Problema:** as transições de estado da consulta eram feitas por `String` solta em `EstadoConsultaService`, sem impedir transições inválidas.
- **Arquivos:** 
    - Modificados:
        - `model/Consulta`, `service/EstadoConsultaService`, `controller/AtendimentoController`, `controller/NotificacaoController` e `service/NotificacaoService`
    - Criados:
        - `model/EstadoConsulta`, `model/Agendada`, `model/EmAtendimento`, `model/Concluida`, `model/Cancelada`, `model/TransicaoInvalidaException`
        - `test/br/edu/clinica/state/EstadoConsultaTeste`
- **Como verificar:** execute `br.edu.clinica.main.ClinicaMain`. A seção "State - Ciclo de Vida da Consulta" deve avançar uma consulta até `CONCLUIDA`, bloquear seu cancelamento e permitir o cancelamento de outra consulta ainda `AGENDADA`.
    - Teste automatizado:
      ```bash
      javac -d out $(find src test -name "*.java")
      java -cp out br.edu.clinica.state.EstadoConsultaTeste
      ```
      A saída esperada termina com "Todos os testes do State passaram.".
- **Branch:** `feat/state`

## Strategy — Alan
- **Problema:** `EstrategiaAtendimentoService` tinha um método por modo de atendimento (`atenderPresencial`, `atenderTelemedicina`, `atenderEmergencia`), todos com o mesmo formato. Um novo modo exigia mexer no service e no controller, e não havia como escolher o modo em tempo de execução.
- **Arquivos:**
    - Modificados:
        - `service/EstrategiaAtendimentoService` (agora é o Context: `setEstrategia` + `atender`) e `controller/AtendimentoController` (método `atendimentoComEstrategia`)
    - Criados:
        - `strategy/EstrategiaAtendimento` (interface), `strategy/AtendimentoPresencial`, `strategy/AtendimentoTelemedicina`, `strategy/AtendimentoEmergencia`
        - `test/br/edu/clinica/strategy/EstrategiaAtendimentoTeste` (testes)
- **Como verificar:**
    - Execução: a seção "Strategy - Modos de Atendimento" mostra três atendimentos diferentes do mesmo paciente (Presencial, Telemedicina com link, Emergência pulando a fila), todos pela mesma chamada `atender(p)` com a estratégia trocada entre elas.
    - Testes:
      ```bash
      javac -d out $(find src test -name "*.java")
      java -cp out br.edu.clinica.strategy.EstrategiaAtendimentoTeste
      ```
      Deve terminar com "Todos os testes do Strategy passaram.". O teste também cria um 4º modo (Domiciliar) sem alterar o Context.

## Observer — Luiz Luna
- **Problema:** as notificações eram disparadas por `Runnable` anônimo, sem evento e sem saber quem reagia.
- **Arquivos:** 
    - Modificados:
        - `service/NotificacaoService` e `controller/NotificacaoController`
    - Criados:
        - `observer/ObservadorConsulta`, `observer/EventoConsulta`, `observer/EnfermagemObservador`, `observer/FarmaciaObservador`, `observer/AuditoriaObservador`
        - `test/br/edu/clinica/observer/ObserverTeste`
- **Como verificar:**
    - Execução: seção "Observer — Eventos e Assinantes" mostra Enfermagem e Auditoria na 1ª transição (AGENDADA→EM_ATENDIMENTO); apenas Farmácia na 2ª (EM_ATENDIMENTO→CONCLUIDA), pois Auditoria foi desinscrita.
    - Testes:
      ```bash
      javac -d out $(find src test -name "*.java")
      java -cp out br.edu.clinica.observer.ObserverTeste
      ```
      Deve terminar com "Todos os testes do Observer passaram.".
