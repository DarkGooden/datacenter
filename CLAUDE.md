# Datacenter mod — instruções para o Claude

Mod NeoForge 1.21.1 (standalone, inspirado no AE2). Responder ao utilizador em português.

## Build
- JDK 21 obrigatório: `export JAVA_HOME="C:/Program Files/Android/openjdk/jdk-21.0.8"` (a Java do sistema é 8).
- `./gradlew build`; teste de servidor com `tools/datapacks/dctest`; screenshots com `tools/showcase.sh`.

## Regras
- **Wiki sempre atualizada**: cada funcionalidade/alteração visível atualiza a página certa em `docs/wiki/` no mesmo commit (e `CHANGELOG.md`). Se a mudança é visual, correr `tools/showcase.sh` e/ou `python tools/render_icons.py` para refrescar as imagens.
- Assets (texturas, modelos, receitas, lang, loot, tags) são gerados por `tools/generate_assets.py` — editar o script, não os JSON à mão.
- Tudo o que é ajustável vai para `Config.java` e é documentado em `docs/wiki/Configuracao.md`.
- Strings visíveis por chave de tradução (en_us + pt_br + pt_pt).
- Wiki vive em `docs/wiki/` (links entre páginas como `Pagina.md`; `README.md` é cópia de `Home.md` — manter em sincronia). O repo é público e a wiki está publicada no GitHub: depois de mudar `docs/wiki/`, correr `tools/publish_wiki.sh` (publica e converte os links). Lançar uma versão (GitHub + CurseForge): ver `docs/wiki/Desenvolvimento.md`. Commits com o email noreply do GitHub, nunca o pessoal.
