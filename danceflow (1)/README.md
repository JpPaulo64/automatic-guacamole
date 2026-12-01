# DanceFlow (Fabric 1.21.11)

Mod de **cosméticos e danças**: uma tecla abre o menu, outra abre a roda de danças favoritas.
Só quem tem o mod instalado vê os cosméticos/danças dos outros.

## Teclas (mudam em Opções > Controles > DanceFlow)
- **K**: abre o menu (abas Cosméticos / Danças)
  - Cosméticos: clique para equipar/tirar (um item por slot)
  - Danças: clique esquerdo = favoritar (até 8); clique direito = testar
- **G (segurar)**: roda radial. Aponte com o mouse e solte, ou aperte **1-8**, ou clique.
- Qualquer tecla de movimento (WASD/espaço) para a dança.

## Como gerar o .jar (Windows)
1. Instale o **JDK 21** (ex.: Temurin 21).
2. Instale o **IntelliJ IDEA Community** e abra a pasta `danceflow` (ele baixa o Gradle sozinho),
   ou instale o Gradle 9.2+ e rode na pasta: `gradle build`
3. O arquivo fica em `build/libs/danceflow-1.0.0.jar` (**não** use o `-sources.jar`).
4. Coloque o jar em `.minecraft/mods` junto com **Fabric Loader 0.18+** e **Fabric API (1.21.11)**.

Para testar direto: `gradle runClient`.

## Para ver outros jogadores
Os cosméticos e danças só aparecem para os outros se **o servidor também tiver este .jar** (ele só repassa
os dados). Em singleplayer/LAN funciona sozinho. Em servidor sem o mod, só você se vê.

## Adicionar danças e cosméticos (sem recompilar)
Crie arquivos `.json` em:
- `.minecraft/config/danceflow/dances/`
- `.minecraft/config/danceflow/cosmetics/`

Mesmo formato dos arquivos em `src/main/resources/assets/danceflow/data/`.
Ou edite `tools/gen_assets.py` e rode `python tools/gen_assets.py`.

### Dança
Para cada parte (`head, body, rightArm, leftArm, rightLeg, leftLeg`) e canal
(`rx, ry, rz` = rotação em graus; `px, py, pz` = deslocamento em pixels):
`[deslocamento, amplitude, frequência_Hz, fase_graus]`. `ry_spin: [base, graus_por_segundo]` gira continuamente.

### Cosmético
Grupos de caixas coloridas (`b: [x, y, z, largura, altura, profundidade]` em pixels, `c: "#RRGGBB"`,
`glow: true` = brilha no escuro) presos a uma parte do corpo (`attach`). Animação opcional:
`bob: [amplitude, Hz]` e `rot: [{axis, base, amp, hz, spin}]` (com `pivot`).
Coordenadas estilo Blockbench: y para baixo, rosto em -z, costas em +z.

## Se der erro ao compilar
O código foi escrito sem poder compilar no ambiente do assistente. A 1.21.11 mudou bastante as APIs de
renderização, então os pontos mais sensíveis são:
1. `client/render/CosmeticLayer.java` (RenderTypes, submitCustomGeometry)
2. `mixin/PlayerModelMixin.java` e `mixin/AvatarRendererMixin.java`
3. `client/screen/*` (assinaturas de Screen/GuiGraphics)
Copie a mensagem de erro e envie para corrigir.
