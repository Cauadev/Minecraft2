# Minecraft2 - Voxel Sandbox

Base inicial de um sandbox voxel 3D em Java com LibGDX.

## Rodando

```bash
mvn exec:java
```

## Controles

- `WASD`: mover
- `Mouse`: olhar
- `Espaco`: pular
- `Clique esquerdo`: quebrar bloco
- `Clique direito`: colocar bloco selecionado
- `1` a `6`: selecionar hotbar
- `E`: abrir/fechar inventario
- `Esc`: voltar ao menu
- `Tab`: mostrar players online e ping

## Estrutura principal

- `VoxelGame`: entrada LibGDX baseada em `Game`.
- `MainMenuScreen` e `GameScreen`: telas separadas de menu e jogo.
- `network`: servidor/cliente TCP simples para salas LAN, sincronizacao de players, blocos, PvP e knockback.
- `World`, `ChunkManager`, `Chunk`, `WorldGenerator`: dados do mundo, chunks e geracao procedural.
- `ChunkMeshBuilder` e `VoxelRenderer`: mesh por chunk com faces visiveis, evitando instancias por bloco.
- `Block`, `BlockType`, `BlockRegistry`: definicao e registro expansivel de blocos.
- `Biome`, `BiomeType`, `BiomeGenerator`: base de biomas e suas regras.
- `PlayerController` e `CameraController`: primeira pessoa, mouse look, movimento, pulo e colisao.
- `RaycastSystem`: interacao de quebrar/colocar blocos.
- `InventorySystem`, `HotbarSystem`, `HealthSystem`, `HungerSystem`, `FallDamageSystem`: sistemas de gameplay.
- `UIManager`: HUD, mira, vida, fome, hotbar e inventario.

## Expandindo

Para adicionar blocos, registre uma nova constante e um novo `Block` em `BlockRegistry`, apontando para uma textura em `src/main/resources/textures/blocks`. Para adicionar biomas, crie uma nova configuracao em `BiomeGenerator` e use os campos de altura, densidade de arvores, superficie e agua para controlar o terreno. Sistemas novos podem ser plugados no `GameManager` sem acoplar regras diretamente ao renderizador ou aos chunks.

O carregador de blocos entende tanto o caminho antigo `textures/blocks` quanto o formato de resource pack `textures/block`. A HUD usa os sprites de `textures/gui/sprites/hud` e `textures/gui/sprites/container` quando eles existem.
