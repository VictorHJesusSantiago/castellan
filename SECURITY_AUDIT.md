# Reconciliacao da auditoria - castellan

Data: 10/12/2026

Este suplemento preserva a revisao detalhada em [CLAUDE.md](CLAUDE.md) e reconcilia a cobertura com o inventario global. Nenhum codigo foi alterado nesta reconciliacao.

## Cobertura atual

- O inventario atualizado contem 1.095 caminhos, incluindo este relatorio e o indice local.
- 425 arquivos tem hash SHA-256 no indice: 422 arquivos de codigo, configuracao e documentacao cobertos na revisao anterior, dois POMs reduzidos do Maven Shade lidos naquela revisao e este suplemento.
- 669 artefatos gerados em `target/` foram classificados por metadados; seus binarios nao foram descompilados ou lidos nesta reconciliacao.
- O indice inclui uma linha de autorreferencia sem hash; o proprio indice e validado no inventario global, mas nao calcula seu proprio hash.

## Achados e riscos restantes

O relatorio anterior documenta limites para frames e recursos, protecao contra XXE e expressoes sem limites, redacao de dados sensiveis, binds loopback por padrao e correcoes de concorrencia no ledger e no flow. Nao ha CRITICAL confirmado no uso local padrao.

Continuam dois HIGHs condicionais: collector, ledger e flow nao autenticam chamadas; e o protocolo broker nao tem autenticacao nem TLS. Qualquer exposicao remota exige gateway autenticado com TLS. O opt-in `--allow-insecure-network` habilita trafego remoto inseguro e nao fornece protecao.

O backlog MEDIUM em `CLAUDE.md` cobre limites de protocolo, retencao de spans, locks entre processos, paginacao e shutdown do exporter.

## Validacao desta reconciliacao

- A revisao anterior registrou `git diff --check` aprovado. A compilacao Maven foi bloqueada antes da compilacao das fontes, quando o sandbox negou acesso ao Maven Central durante a resolucao de BOMs; testes nao foram executados.
- Nenhum teste, build, servico ou trafego remoto foi executado nesta reconciliacao.
