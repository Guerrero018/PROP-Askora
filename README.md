# Askora — Entrega 3 · Grup 21.3

**Askora** és una aplicació de gestió d'enquestes desenvolupada per al projecte de l'assignatura **PROP** (Programació) de la **FIB-UPC**. Permet crear, editar i respondre enquestes, analitzar les respostes mitjançant algoritmes de clustering i exportar dades en formats JSON i CSV.

Aquest repositori conté la **tercera entrega** del subgrup **21.3**, incloent el codi font, la documentació, l'executable i els datasets de prova.

---

## Contingut de l'entrega

```
Entrega 3 - Grup 21.3/
├── DOCS/          # Documentació del projecte (PDF, datasets d'anàlisi)
├── EXE/           # JAR executable per provar l'aplicació sense IDE
├── FONTS/         # Codi font del projecte (Gradle)
└── README.md      # Aquest fitxer
```

| Directori | Descripció |
|-----------|------------|
| **DOCS/** | Documentació principal de l'entrega, manual d'usuari, datasets per a l'anàlisi de clustering i proves d'estrès. Consulta `IndexDOCS.txt` per a més detalls. |
| **EXE/** | Conté `askora-1.1.jar`, llest per executar. Consulta `IndexEXE.txt` per a instruccions i jocs de prova. |
| **FONTS/** | Codi font complet del projecte. El projecte Gradle es troba a `FONTS/askora-1.1/subgrup-prop21.3-1.1b/`. Consulta `IndexFONTS.txt` per a més detalls. |

---

## Funcionalitats principals

### Usuaris
- **Enquestador**: crea, edita, consulta i esborra enquestes; exporta enquestes i respostes; executa clustering sobre les respostes rebudes.
- **Enquestat**: respon enquestes disponibles i valora l'experiència.

### Enquestes i preguntes
L'aplicació admet diversos tipus de pregunta (patró Estratègia):
- **Única no ordenada** — selecció d'una opció entre diverses (sense ordre)
- **Única ordenada** — selecció d'una opció amb ordre rellevant
- **Múltiple** — selecció de diverses opcions
- **Numèrica** — resposta numèrica
- **Lliure** — resposta de text obert

També es poden crear enquestes a partir de **plantilles** predefinides.

### Clustering
Anàlisi de les respostes d'una enquesta mitjançant:
- **Algoritmes**: K-Means i K-Medoids
- **Distàncies**: L1 (Manhattan) i L2 (Euclidiana)
- **Inicialització**: aleatòria o K-Means++
- **Visualització**: projecció 2D (MDS) i mètriques de qualitat (silhouette)

### Persistència
Les dades es guarden al sistema de fitxers local, al directori `data/` (creat en executar l'aplicació):
- `users.properties` — usuaris registrats
- `enquestes/<usuari>/<enquesta>/` — enquestes en JSON i respostes en JSON/CSV

---

## Arquitectura del software

El projecte segueix una **arquitectura en 3 capes**:

```
┌─────────────────────────────────────────┐
│           Capa de Presentació           │
│  Swing (VistaPrincipal, Panels, CP)     │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│             Capa de Domini              │
│  ControladorDomini, ControladorEnquesta │
│  ControladorUsuari, ControladorClustering│
│  Enquestes · Respostes · Usuaris · Clustering │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│          Capa de Persistència           │
│  Persistencia · PersistenciaUsuaris     │
└─────────────────────────────────────────┘
```

### Estructura del codi font

```
FONTS/askora-1.1/subgrup-prop21.3-1.1b/src/
├── main/java/edu/upc/prop/askora/
│   ├── Main.java                    # Punt d'entrada
│   ├── domini/                      # Lògica de negoci
│   │   ├── enquesta/                # Enquestes, preguntes, plantilles
│   │   ├── respostes/               # Tipus de resposta i conjunts
│   │   ├── usuari/                  # Enquestador, Enquestat
│   │   └── clustering/              # K-Means, K-Medoids, distàncies, MDS
│   ├── persistencia/                # Lectura/escriptura a fitxers
│   └── presentacio/                 # Interfície gràfica Swing
│       └── panels/                  # Pantalles de l'aplicació
└── test/java/edu/upc/prop/askora/   # Tests unitaris (JUnit 4)
```

---

## Requisits

- **Java 21** (configurat al `build.gradle` mitjançant Java Toolchain)
- **Gradle** (inclòs via wrapper: `gradlew` / `gradlew.bat`)
- IDE recomanada: **IntelliJ IDEA**

---

## Com executar el projecte

### Opció 1 — JAR precompilat (ràpid)

Des del directori `EXE/`:

```bash
java -jar askora-1.1.jar
```

> Si les imatges de la GUI no es carreguen des de `EXE/`, executa el JAR des de l'arrel del projecte Gradle o utilitza l'opció 2 o 3.

### Opció 2 — Gradle run (desenvolupament)

```bash
cd FONTS/askora-1.1/subgrup-prop21.3-1.1b
./gradlew run          # Linux/macOS
gradlew.bat run        # Windows
```

### Opció 3 — Compilar i executar el JAR

```bash
cd FONTS/askora-1.1/subgrup-prop21.3-1.1b
./gradlew jar
java -jar build/libs/askora-1.1.jar
```

### Altres comandes útils

| Comanda | Descripció |
|---------|------------|
| `./gradlew test` | Executa els tests unitaris |
| `./gradlew javadoc` | Genera la documentació Javadoc a `build/docs/javadoc/` |
| `./gradlew assembleDist` | Crea un paquet distribuïble (.zip / .tar) |
| `./gradlew clean` | Neteja artefactes de compilació |

---

## Documentació

- **Documentació de l'entrega**: `DOCS/Documentació Askora Entrega 3.pdf`
  - Relació de classes per membre de l'equip
  - Documentació complementària al Javadoc
  - Jocs de prova
  - Anàlisi de clustering i proves d'estrès
- **Manual d'usuari**: `DOCS/Manual d_Usuari_Guia d'inici ràpid - Askora.pdf`
- **Javadoc**: generar amb `./gradlew javadoc` i obrir `build/docs/javadoc/index.html`
- **Índexs per directori**: `DOCS/IndexDOCS.txt`, `EXE/IndexEXE.txt`, `FONTS/IndexFONTS.txt`

---

## Tests

El projecte inclou tests unitaris amb **JUnit 4**, **Hamcrest** i **Mockito**, organitzats per mòduls:

- `enquesta/` — tipus de pregunta, enquestes, plantilles
- `respostes/` — valors de resposta i conjunts
- `usuari/` — enquestadors i enquestats
- `clustering/` — distàncies, inicialització, K-Means, K-Medoids

```bash
cd FONTS/askora-1.1/subgrup-prop21.3-1.1b
./gradlew test
```

---

## Equip

**Subgrup PROP 21.3** — Grup 21.3, FIB-UPC

| Membre | Àrea principal |
|--------|----------------|
| Martí Piris Grau | Domini, presentació |
| Izan Guerrero Sevilla | Domini, presentació |
| Christofh Jian Dacuycuy Duquez | Persistència |
| Iker Jiménez Rejas | Clustering |
| Iu Franquesa Tarte | Clustering |

---

## Versió

- **Versió de l'aplicació**: 1.1
- **Entrega**: 3 (tercera entrega del projecte PROP)
