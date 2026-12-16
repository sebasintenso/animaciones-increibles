# animaciones increibles (Fabric, Minecraft 26.2)

Mod cliente que anima al jugador con animaciones en formato Bedrock (`*.animation.json`, con Molang).
Viene con tu archivo `dedsafio_3.animation.json` ya incluido.

## Compilar sin instalar nada (GitHub)
Sube el proyecto a un repositorio de GitHub: la pestaña Actions compila solo (`.github/workflows/build.yml`) y deja el .jar en el apartado Artifacts.

## Compilar en tu PC
Requisitos: JDK 25.

1. Genera el wrapper de Gradle (una vez): `gradle wrapper` — o copia la carpeta `gradle/` y `gradlew*` de la plantilla oficial de https://fabricmc.net/develop/template/ (elige 26.2).
2. `./gradlew build`
3. El mod queda en `build/libs/animaciones-increibles-1.0.0.jar` (mételo en `mods/` junto a Fabric API).
4. Para probar en desarrollo: `./gradlew runClient`

Las versiones (Loom, Loader, Fabric API) están en `gradle.properties`. Si Gradle no encuentra alguna, mira la última para 26.2 en https://fabricmc.net/develop/ y cámbiala ahí.

## Cómo funciona
- `anim/` es Java puro (sin Minecraft): lector JSON, evaluador de Molang (math.sin/cos en grados, query.pitch/yaw/anim_time/ground_speed...), keyframes y el selector de animaciones.
- `mixin/PlayerModelMixin` engancha el final de `PlayerModel.setupAnim` y `client/PlayerPoseApplier` escribe las rotaciones en cabeza, cuerpo, brazos y piernas.
- Solo se cambian rotaciones de partes del modelo. **No se toca ninguna textura**: skins custom (clásica/slim), capa de la skin (hat, jacket, mangas, pantalones), capas y elytras funcionan igual que en vanilla. Las capas de la skin siguen al hueso (si en esta versión son hijas del hueso ya lo hacen solas; si son partes sueltas, se copia la transformación).

## Qué animación se usa
Base: `sleep` > `elytras` > `swimming` > `sit` (montado) > `sneaking` > `idle` (que incluye caminar con `ground_speed`).
Manos: `bow_*`, `trident_*`, `crossbow_*`, `crossbow_charge_*`, `spyglass_*`, `goat_horn_*`, `shield_*` sustituyen el brazo; `item_*`, `eat_*`, `brush_*` se suman. Golpe: `swing.main_hand` / `swing.off_hand` se suman al brazo que golpea.

## Añadir o cambiar animaciones sin recompilar
Pon tus JSON en cualquier resource pack, en `assets/animaciones_increibles/animations/nombre.json`, y pulsa F3+T. Si repites el nombre de una animación, gana el archivo que va después por orden alfabético.

## Límites conocidos
- `root`, `waist` y `head_scale` de Bedrock se ignoran: vanilla ya tumba el cuerpo al nadar, dormir o planear.
- Las `position` del JSON están desactivadas (`AnimConfig.APPLY_POSITIONS`). Actívalas si quieres probarlas.
- No hay mezcla suave entre animaciones al cambiar de estado.
- El motor (Molang, keyframes, selector) está probado con tu JSON en `dev-tests/AnimTest.java`. La parte que habla con Minecraft 26.2 (mixin y nombres de campos del render state) no se pudo compilar aquí; si `./gradlew build` marca un nombre, es ahí donde hay que ajustar.
