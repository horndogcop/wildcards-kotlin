# wildcard-prompt (`com.hordeslop.wildcards`)

A standalone Kotlin Multiplatform library and command-line tool for parsing, validating, and expanding wildcard prompt templates across **Android** (API 24+) and **JVM** targets.

> **Note:** This codebase is 100% vibeslopped by Gemini *within Google Search AI Mode.*

<small>Because I ran out of tokens in AI studio and agy, duck.ai doesn't have enough context, dreamgen is pretty crap for code generation (limited conversation length), and thus was unable to work on the main project. I should note that what little I've read of this is fairly overdone and unnecessary, but whatever. At least I'll have a comfyui-compatible CLI program for wildcards. I hope.</small>

Designed for compatibility with A1111, Forge, and ComfyUI dynamic prompt syntax while keeping the core engine completely decoupled from any specific UI, database, or inference backend.

---

## Features

- **Compatibility Profiles:**
  - `DYNAMIC_PROMPTS_COMPAT` — Standard `sd-dynamic-prompts` syntax and semantics.
  - `COMFY_DYNAMIC_PROMPTS_COMPAT` — ComfyUI dynamic prompts behavior, inline variables, and negative prompt routing.
  - `EXTENDED` — Full feature set with configurable entry ordering, deduplication, and custom delimiters.
- **Rich Template Syntax:**
  - Nested inline choices (`{red|green|blue}`, `{blue apple|red {cherry|berry}}`)
  - Weighted options (`{5::common|1::rare}`) in both inline choices and wildcard files
  - Multi-selection with ranges and custom separators (`{2$$red|green|blue}`, `{1-3$$ and $$__colors__}`)
  - Wildcards, dynamic wildcard names, globs, and case modifiers (`__animals__`, `__fantasy/classes/*__`, `__{a|b}_color__`, `__^animals__`, `__^^animals__`)
  - Stateful batch samplers (`{~a|b|c}` sequential cycling, `{@a|b|c}` shuffle-without-replacement deck) and per-node seeds (`{a|b}#42`, `__file#+1__`)
  - Inline variables (`${var=expr}`, `${!var=expr}`, `${var:default}`), negative prompt routing (`--neg`, `${neg:...}`), and phonetic `{a/an}` article macros
- **Multiple Wildcard Formats & Storage Adapters:**
  - Supports `.txt`, flat/nested `.json`, and `.yaml` wildcard resources with strict scalar-to-string coercion.
  - Storage-agnostic `WildcardSource` interface with built-in adapters for Android SAF (`DocumentFile` / `Uri`), APK `AssetManager`, app directories, `.zip` archives (`ZipWildcardSource`), JVM directories, and multi-root `CompositeWildcardSource`.
- **Random & Combinatorial Expansion:**
  - Asynchronous `Flow<ExpansionResult>` streaming with injectable `kotlin.random.Random`, duplicate suppression, `Long` combination estimation, and O(1) positional random access (`expandAt`).
- **Modular Extensions & CLI:**
  - Optional `:wildcard-jinja` and `:wildcard-attention` extension modules plus an interactive `:wildcard-cli` executable supporting `single`, `lines`, `manifest`, stdin, REPL, `plain`, and `jsonl` output.

---

## Module Structure

```text
wildcard-prompt/
├── wildcard-core/        # Multiplatform core (commonMain, jvmCommonMain, androidMain, jvmMain)
├── wildcard-jinja/       # Optional Jinja-like control blocks ({% if %}, {% for %}, {% include %})
├── wildcard-attention/   # Optional attention/emphasis post-processor
└── wildcard-cli/         # Example JVM CLI & interactive REPL
```

---

## Quick Start (Kotlin)

```kotlin
import com.hordeslop.wildcards.core.*
import com.hordeslop.wildcards.jvm.DirectoryWildcardSource
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.runBlocking
import java.nio.file.Path
import kotlin.random.Random

fun main() = runBlocking {
    val engine = PromptEngine()
    val source = DirectoryWildcardSource(Path.of("./wildcards"))

    val options = ExpansionOptions(
        profile = CompatibilityProfile.EXTENDED,
        mode = ExpansionMode.RANDOM,
        wildcardSource = source,
        random = Random(42L)
    )

    val sequence = engine.expand(
        template = "A photo of {a/an} __^animals__ in {2\[and\]red|blue|gold} light --neg blurry, watermark",
        options = options
    )

    sequence.asFlow().take(3).collect { result ->
        println("Positive: \${result.resolvedText}")
        println("Negative: \${result.resolvedNegativeText}")
    }
}
```

---

## Building & Testing

### Prerequisites
- **JDK 21**
- **Android SDK** (compileSdk 36, minSdk 24)

### Run Tests & Build Artifacts
```bash
# Run all JVM and Android unit tests
./gradlew check

# Build Android AAR and CLI distribution
./gradlew :wildcard-core:assembleRelease :wildcard-cli:installDist
```

### Run the Example CLI
```bash
# Expand from stdin
echo "A {red|blue} __animals__" | ./wildcard-cli/build/install/wildcard-cli/bin/wildcard-cli --dir ./wildcards

# Start interactive REPL
./wildcard-cli/build/install/wildcard-cli/bin/wildcard-cli --dir ./wildcards --repl
```

---

## License

meh. whatever. apache2.0 or unlicense or wtfpl or something. i didnt actually write any of this.
