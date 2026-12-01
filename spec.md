# Standalone Wildcard Prompt Library — Kotlin Specification

**Status:** Final  
**Version:** 2.8  
**Package / Group ID:** `com.hordeslop.wildcards`  
**Targets:** Android applications and JVM command-line tools  
**Purpose:** A standalone Kotlin library for expanding wildcard-style prompt templates, with an example CLI demonstrating the library’s features.

## 1. Product boundary

The library (`com.hordeslop.wildcards`) provides parsing, wildcard resolution, prompt expansion, validation, and result metadata. It does **not** integrate with A1111, Forge, or ComfyUI; those names describe compatibility targets for prompt syntax and behavior only.

Consuming projects are responsible for their own application integration, persistence layers (such as Room or SQLite), and custom adapters. The library MUST define stable abstractions for prompt inputs and wildcard resources, and SHOULD provide lightweight Android and JVM adapters for standard platform storage APIs.

The CLI is an example consumer of the same public library API. It MUST NOT contain a separate parser or expansion implementation.

## 2. Kotlin structure

Use a shared Kotlin core with platform-specific I/O:

```text
wildcard-core/
  commonMain/       syntax, AST, expansion, options, results, validation, extension SPI
  commonTest/       platform-independent tests
  jvmCommonMain/    shared JVM bytecode utilities (streams, zip archive source)
  androidMain/      optional Android input/resource adapters
  jvmMain/          filesystem adapters and example CLI
  androidTest/
  jvmTest/
```

The shared core (`commonMain`) MUST NOT depend on Android APIs, Java filesystem APIs, UI frameworks, or a particular database. `androidMain` and `jvmMain` MAY share an intermediate `jvmCommonMain` source set for standard JVM bytecode utilities, while platform-specific storage code belongs in dedicated adapters.

Expansion and resource-loading APIs SHOULD be suspendable, support cancellation, and avoid blocking Android’s UI thread.

## 3. Input and resource abstractions

Prompt inputs and wildcard resources MAY come from ordinary files, app assets, Android document providers, `.zip` archives, databases, network-backed stores, or other application-defined systems. The core MUST treat their identifiers as opaque; it MUST NOT assume every input has a filesystem path.

```kotlin
package com.hordeslop.wildcards.core

interface TextInput {
    val id: String
    val displayName: String
    suspend fun readText(): String
}

interface TextInputCollection {
    suspend fun list(): List<TextInput>
}

enum class WildcardFormat {
    TXT, YAML, JSON, AUTO
}

interface WildcardResource {
    val id: String
    val logicalPath: String // Normalized forward-slash path (e.g., "clothing/winter")
    val format: WildcardFormat
}

interface WildcardSource {
    val cacheKey: String // Stable logical identifier for caching without retaining platform Context/Handles
    suspend fun listAll(): List<WildcardResource>
    suspend fun read(resource: WildcardResource): String
}
```

`TextInput` and `TextInputCollection` serve as standardized input-adapter abstractions for consumers (such as the CLI's file/manifest loaders or Android document pickers) to load raw prompt text before passing `String` templates into `PromptEngine`.

The concrete types MAY expose additional metadata such as modification time, MIME type, or format hints. Core behavior MUST rely only on the interface contract:
- **Lazy per-resource cache & safety validation:** Engine caches MUST load and parse wildcard resources lazily on demand (rather than eagerly parsing every unreferenced file in a source) and key raw un-ordered/un-deduplicated pre-parsed resource data by `(source.cacheKey, resource.id, profile, choiceOpen, choiceClose, wildcardDelimiter)` rather than `WildcardSource` object reference equality. Cached records MUST store `rawByteSize` and `rawEntryCount` and re-validate them against the active request's `SafetyLimits` on every cache hit. `wildcardEntryOrder` and `deduplicateWildcardEntries` MUST be applied dynamically on lookup so per-request ordering/deduplication overrides never serve stale sorted/unsorted results.
- **Resource provenance identity:** Because `WildcardResource` instances may be recreated across `listAll()` calls and distinct roots in a `CompositeWildcardSource` may share identical relative resource IDs, engine tracking (`resourcesUsed`) MUST key resources by `(sourceCacheKey, resource.id, resource.logicalPath)`.
- **Glob execution:** All wildcard glob matching (`*`, `**`, `?`, character ranges) MUST execute inside `commonMain` against resolved virtual wildcard paths so glob semantics remain identical across custom storage adapters.

**Multi-root composition:** The core MUST provide a `CompositeWildcardSource(sources: List<WildcardSource>, strategy: PrecedenceStrategy)` implementation supporting explicit root ordering (`FIRST_MATCH_WINS` override vs. `MERGE_ALL` union). `CompositeWildcardSource` MUST derive its own `cacheKey` deterministically from `strategy` and its ordered child `cacheKey`s (e.g., `"composite:\({strategy.name}:[\){sources.joinToString(",") { it.cacheKey }}]"`). Precedence MUST apply at the **resolved logical wildcard key level** (after flattening structured `.json`/`.yaml` trees) so a flat `.txt` resource in a higher-priority root cleanly overrides or merges with a matching sub-key inside a `.yaml` file in a lower-priority root. Under `MERGE_ALL`, the repository MUST retain all contributing `(sourceCacheKey, WildcardResource)` instances for each merged key so `ExpansionResult.resourcesUsed` accurately records every contributing root.

**Android & shared archive support:** The library SHOULD include lightweight, zero-database adapters for app-owned directories (`filesDir`), Android Storage Access Framework document trees (`DocumentFile` / `Uri`), APK assets (`AssetManager`), and `.zip` archives (`ZipWildcardSource` in `jvmCommonMain` so large wildcard packs can be mounted without extracting thousands of small files onto slow flash storage). It MUST NOT require consumers to use these adapters; an app can provide its own adapter backed by Room, SQLite, or any custom storage model. Android’s Storage Access Framework exposes content through document providers, which may store data in different ways; an adapter MUST NOT assume a selected document has a normal filesystem path.

**JVM support:** The example CLI MUST include adapters for filesystem paths, directories, `.zip` archives, standard input, and files listed in a manifest.

## 4. Compatibility profiles

The library MUST expose a named syntax profile and report it in results. At minimum:

- `DYNAMIC_PROMPTS_COMPAT`
- `COMFY_DYNAMIC_PROMPTS_COMPAT`
- `EXTENDED`

A feature MUST NOT be advertised as compatible with a profile unless it has profile-specific tests. Where observed behavior differs by profile, the profile MUST define the behavior rather than silently choosing one interpretation.

Compatibility MUST cover syntax and expansion semantics—not the UI, workflow, or batch controls of those applications.

## 5. Template syntax

The default delimiters are `{` and `}` for inline choices and `__` for wildcard references. Delimiters MUST be configurable via `ExpansionOptions` (`choiceOpen`, `choiceClose`, and `wildcardDelimiter`).

Delimiter configurations MUST be validated before parsing:
- Empty strings (`""`), identical `choiceOpen == choiceClose`, or prefix collisions between `choiceOpen`, `choiceClose`, and `wildcardDelimiter` are invalid.
- Configured delimiters MUST NOT contain or collide with reserved internal syntax operators (`|`, `::`, `$$`, `%`, `\`, `~`, `@`, `^`, `#`) or equal `"$"` (which would make `$<choiceOpen>` collide with `$$`).
- Invalid delimiter configurations report an `ERROR` diagnostic in `parse()` and throw `PromptExpansionException` in `estimate()`, `expand()`, `expandAt()`, and `listWildcards()`.

Inline variable syntax and optional template control blocks MUST derive their outer delimiters directly from the configured inline choice delimiters (`choiceOpen` / `choiceClose`):
- **Inline variables & negative directives:** `$<choiceOpen>var=expr<choiceClose>` (default `${var=expr}`) and `$<choiceOpen>neg:...<choiceClose>` (default `${neg:...}`).
- **Template control blocks (optional module):** `<choiceOpen>% if ... %<choiceClose>` (default `{% if ... %}`).

### 5.1 Inline choices and nesting

```text
A {red|green|blue} balloon
```

Nested choices MUST work:

```text
{blue apple|red {cherry|berry}}
```

Random mode selects one alternative; combinatorial mode enumerates alternatives.

### 5.2 Weighted choices

```text
{5::common|1::rare}
```

An unweighted alternative has weight `1`. Weights affect random selection, not the number of combinations. All-zero, negative, malformed, or non-finite weights MUST return a validation error. Both inline choice alternatives and wildcard file entries MUST support `weight::value` prefixes.

### 5.3 Multiple selection, batch samplers (`~`, `@`), & local seeds (`#`)

Support fixed-count selection and a count range:

```text
{2$$red|green|blue}
{1-3$$red|green|blue}
{2$$__colors__}
```

Support an explicit separator:

```text
{2$$ and $$red|green|blue}
```

- **Wildcard flattening inside multi-select:** When a multi-select choice contains wildcard option(s) (such as `{2$$__colors__}` or `{2$$__warm__|__cool__}`), the resolved wildcard entries MUST flatten into the multi-select candidate pool before sampling or combinatorial enumeration so `{2$$__colors__}` selects `2` distinct entries from `__colors__`.
- **Sequential cycling (`~`):** Where enabled by the active profile (`COMFY_DYNAMIC_PROMPTS_COMPAT`, `EXTENDED`), `{~a|b|c}` or `__~filename__` cycles deterministically through items by stream output index (`index % size`) in `RANDOM` mode.
- **Deck / shuffle without replacement (`@`):** Where enabled by the active profile (`COMFY_DYNAMIC_PROMPTS_COMPAT`, `EXTENDED`), `{@a|b|c}` or `__@filename__` shuffles items using `ExpansionOptions.random` and draws without replacement across a single `asFlow()` collection in `RANDOM` mode, reshuffling cleanly only after all items in the deck have been drawn.
- **Combinatorial mode behavior:** In `COMBINATORIAL` mode, `~` and `@` modifiers enumerate all alternatives systematically identically to standard `{a|b|c}` choices (just as weights `::` do not alter combinatorial enumeration) so `estimate()`, `expand()`, and `expandAt()` stay 100% consistent.
- **Per-node local seed modifiers (`#`):** Where enabled by the active profile (`COMFY_DYNAMIC_PROMPTS_COMPAT`, `EXTENDED`), `{a|b}#42` or `__filename#42__` evaluates that specific node using an isolated `Random(42L)` instance, while `{a|b}#+1` or `__filename#+1__` evaluates using an isolated `Random(streamOutputIndex + 1L)` instance.

The active profile MUST define whether selected order matters in random and combinatorial modes, how count ranges enumerate in combinatorial mode (e.g., `k = min..max`), and whether requesting `k > options.size` clamps to available options or fails validation. Selection MUST NOT silently repeat an option when selection is without replacement.

### 5.4 Wildcards, dynamic wildcard names, & case modifiers

```text
__animals__
__clothing/winter__
__{a|b}_color__
__${theme}/outfit__
__^animals__
__^^animals__
```

References resolve against the configured wildcard source. Nested directories use `/` in templates. Wildcard names MAY contain nested inline choices or variables (`__{a|b}_color__`), which resolve prior to wildcard lookup.

Where enabled by the active profile (`COMFY_DYNAMIC_PROMPTS_COMPAT`, `EXTENDED`), wildcard prefix modifiers transform resolved output:
- `__^name__` capitalizes the first character of the resolved wildcard output.
- `__^^name__` converts the entire resolved wildcard output to uppercase.

Wildcard entries MAY contain more wildcards or inline choices and MUST be parsed lazily on first access into AST nodes (keyed by active delimiters). `parse()` MUST recursively validate only the transitive closure of wildcards reachable from `template` so syntax errors inside referenced wildcard files are reported without failing on unrelated unused files in `WildcardSource`. Recursive resolution MUST detect cycles and enforce a maximum depth.

### 5.5 Globs, escaping, and literals

Profiles MAY support wildcard patterns such as `*`, `**`, `?`, and character ranges, where fixtures establish compatibility. Matching order, case sensitivity, and duplicate handling MUST be specified.

Backslash escaping (`\`) MUST be available dynamically for any configured delimiter (`choiceOpen`, `choiceClose`, `wildcardDelimiter`), pipe (`\|`), weight separator (`\::`), multi-select separator (`\$\$`), variable prefix (`\$`), hash (`\#`), and literal backslashes (`\\`). Escaping the leading character of a single- or multi-character delimiter or operator (e.g., `\_` for `__`, `\[` for `[[`, or `\:` for `::`) emits that character literally and prevents the token from triggering syntax parsing. The parser MUST report malformed constructs with an offset or source location. Strict mode MUST be the default; permissive handling of unknown syntax MAY be available only as an explicit option.

The core MUST preserve ordinary prompt text, multiline content, and model-specific syntax it does not recognize. It MUST NOT interpret attention or prompt-editing notation unless that is a separately enabled module.

### 5.6 Negative prompt routing, inline variables, & article macros (profile-gated)

Where enabled by the active profile (e.g., `COMFY_DYNAMIC_PROMPTS_COMPAT` or `EXTENDED`):
- **Negative prompt routing:** Inline negative delimiters (such as `--neg`) and explicit negative tags (`\${neg:...}`, using configured `choiceOpen`/`choiceClose`) MUST be parsed as scoped `NegativeDirectiveNode` AST constructs within their enclosing choice branch or wildcard entry. Evaluating a `NegativeDirectiveNode` routes its trailing branch/entry content into the negative channel without swallowing subsequent positive prompt tokens outside that branch or wildcard entry.
- **Core inline variables:** Variable binding (`\({var=expression}`, `\){!var=expression}`, `\({var}`, `\){var:default}`, using the configured `choiceOpen`/`choiceClose` delimiters) MUST evaluate during AST expansion so dynamic choices and wildcards can be captured and reused within the same prompt pair. Cyclic variable evaluations (e.g., `a={b}}` with `b={a}}` or via recursive wildcards) MUST be detected and bounded by `SafetyLimits.maxRecursionDepth` and `SafetyLimits.maxExpansionSteps`.
- **Phonetic indefinite article macro (`<choiceOpen>a/an<choiceClose>`, default `{a/an}`):** Evaluates the immediately following resolved token and substitutes `"a"` or `"an"` using English phonetic article rules (e.g., `"{a/an} __animal__"` → `"an owl"` vs. `"a tiger"`).
- **Deterministic post-processing order:** After AST evaluation produces separate positive and negative channel buffers, post-processors MUST execute in strict order:
  1. `ArticleResolver` resolves `{a/an}` macros against the next non-whitespace word on both `resolvedText` and `resolvedNegativeText` independently (collapsing `{a/an}` cleanly if no following word exists).
  2. Whitespace cleanup normalizes redundant spaces left by empty alternatives or stripped directives while preserving intentional newlines.

## 6. Wildcard data and collections

The core MUST support `.txt` wildcard files with one entry per nonblank line. It SHOULD support `.json` and `.yaml` wildcard resources using documented schemas (dispatched via `WildcardResource.format`):
- **Format auto-detection (`WildcardFormat.AUTO`):** Because plain `.txt` lines (such as `1girl:1.2` or `ratio: 16:9`) are syntactically valid YAML scalars/mappings, `AUTO` MUST resolve format strictly from explicit resource extension/MIME metadata when present, or sniff JSON via leading `{` / `[` tokens—defaulting ambiguous extensionless content to `TXT` rather than attempting speculative YAML parsing.
- **Flat sequences:** Top-level JSON arrays or YAML sequences map directly to the resource's `logicalPath`.
- **Nested category trees:** Nested JSON objects or YAML mappings flatten keys with `/` separators into virtual sub-paths (e.g., `classes: { mage: [...] }` inside `fantasy.yaml` registers virtual path `fantasy/classes/mage`). The engine's wildcard resolver MUST index flattened sub-paths after parsing structured resources so globs (such as `__fantasy/classes/*__`) resolve seamlessly across both directory trees and nested YAML/JSON files.
- **Scalar coercion:** All leaf entries in JSON and YAML MUST be parsed or coerced strictly as UTF-8 strings so unquoted scalars (such as `yes`, `no`, or `16:9`) are never silently converted into booleans or numbers.
- **Comment vs. local-seed isolation in `.txt` files:** `#` comment stripping in `.txt` files MUST only strip comments starting at column 0 (ignoring leading whitespace) or preceded by whitespace outside of open choice/wildcard delimiters (`{...}` / `__...__`), ensuring inline local seeds such as `bright {red|blue}#42` or `__subfile#10__` are never truncated.

Other structured forms MUST be added only with documented parsing rules and tests.

The library MUST define behavior for:

- Blank lines, comments, whitespace (individual wildcard file lines are trimmed per profile rules while outer template whitespace/newlines are preserved verbatim), and line endings.
- Duplicate entries and source ordering.
- Multiple wildcard roots and root precedence (via `CompositeWildcardSource`).
- Missing or empty wildcard resources.
- Cache invalidation and reload (via `PromptEngine.invalidateCache()`).
- File encoding; default to UTF-8.

Compatibility profiles SHOULD reproduce their documented ordering and duplicate behavior. `EXTENDED` MUST offer configurable entry ordering (`EntryOrder`: `PROFILE_DEFAULT`, `PRESERVE`, `SORTED`) and entry deduplication (`deduplicateWildcardEntries: Boolean?`) on `ExpansionOptions`.

A **collection** is a named set of wildcard resources. The core MAY expose collection discovery via `PromptEngine.listWildcards(options)`, while downloading, installing, or managing collections remains outside core expansion.

## 7. Expansion modes

### 7.1 Random expansion

Random mode MUST support streaming one or more results (optionally bounded by `SafetyLimits.maxOutputs`), weights, wildcards, and nested constructs. It MUST support optional duplicate-output suppression via `DuplicatePolicy.Suppress(maxAttemptsPerOutput, maxHistorySize)`—terminating cleanly when `maxAttemptsPerOutput` is reached, and failing with `PromptExpansionException` (`LIMIT_EXCEEDED`) if unique tracked outputs exceed `maxHistorySize` on an unbounded stream.

When `maxOutputs` is `null` in Random mode, `expand().asFlow()` MUST produce an infinite stream until the consumer cancels collection (e.g., via `.take(n)`), `DuplicatePolicy.Suppress` reaches `maxAttemptsPerOutput`, or a configured work/history limit is exceeded.

Entropy MUST default to Kotlin's built-in `kotlin.random.Random.Default`, while allowing callers to inject their own `kotlin.random.Random` instance (such as `Random(seed)` or a custom PRNG) via `ExpansionOptions`. Cross-platform or cross-version reproducibility is **not** required.

### 7.2 Combinatorial expansion

Combinatorial mode MUST support nested choices, dynamic wildcard names, bound inline variables, and wildcard entries with stable ordering, a total-count estimate, optional output limits (`SafetyLimits.maxOutputs`), and indexed iteration. Large expansions MUST stream lazily one item at a time with constant memory overhead; callers MUST NOT have to materialize the full result set or block threads while reading suspendable wildcard sources.

Combinatorial counting and positional indexing MUST account for:
- **Jagged dynamic wildcard trees:** `__{a|b}_color__` sums the combination counts of each resolved branch (`count(a_color) + count(b_color)`).
- **Flattened multi-select wildcards:** `{2$$__colors__}` expands `__colors__` into its candidate list before computing C(n, k) or P(n, k) combinations.
- **Bound inline variables:** Once `${var=expr}` is evaluated along a combinatorial path, subsequent `${var}` recalls evaluate as count `1` (the bound value) rather than multiplying the combination space again.

When `SafetyLimits.maxOutputs` is set and a combinatorial space exceeds it, `expand().asFlow()` MUST truncate cleanly after yielding `maxOutputs` items (counting from `offset`) and attach a truncation warning to the **final emitted `ExpansionResult`**. When `maxOutputs` is `null`, `expand().asFlow()` streams until the combinatorial space is exhausted or the caller cancels collection.

`expandAt(template, index, options)` is supported only when `options.mode == ExpansionMode.COMBINATORIAL`; calling it in `RANDOM` mode MUST fail with `PromptExpansionException` (`UNSUPPORTED_MODE`). It MUST index into the **raw, un-deduplicated combinatorial space** using positional addressing so random access does not require evaluating preceding indices. Out-of-bounds, negative, or empty-space (`count == 0`) indices MUST fail via `PromptExpansionException` carrying a `Diagnostic` rather than throwing an uncaught `IndexOutOfBoundsException` or `ArithmeticException`. Duplicate-output suppression (`DuplicatePolicy.Suppress`) applies only to sequential streaming via `expand()`, where consecutive skipped duplicates increment and are bounded by `SafetyLimits.maxExpansionSteps` rather than `maxAttemptsPerOutput`.

## 8. Optional modules and extension SPI

Optional features MUST be separate modules or dependencies so Android consumers can omit them. `:wildcard-core` MUST expose a lightweight extension SPI registered via `ExpansionOptions` so optional modules compose without introducing core dependencies:

```kotlin
package com.hordeslop.wildcards.core

data class ExtensionContext(
    val options: ExpansionOptions,
    val wildcardSource: WildcardSource,
    val variables: Map<String, String>
)

interface PromptExtension {
    val id: String
    suspend fun beforeParse(template: String, context: ExtensionContext): String = template
    suspend fun initialVariables(context: ExtensionContext): Map<String, String> = emptyMap()
    suspend fun afterExpand(result: ExpansionResult, context: ExtensionContext): ExpansionResult = result
}
```

- **Pipeline integration:** `beforeParse` and `initialVariables` MUST execute consistently across `parse()`, `estimate()`, `expand()`, and `expandAt()` so syntax validation and combination estimation reflect preprocessed templates (such as `{% for %}` or `{% include %}` blocks). `afterExpand` executes on every produced `ExpansionResult` during `expand()` and `expandAt()`.
- **Jinja-like templates:** Optional control-flow blocks (`<choiceOpen>% if %<choiceClose>`, `<choiceOpen>% for %<choiceClose>`), includes (reading via `ExtensionContext.wildcardSource`), and template helpers. Claim full Jinja2 compatibility only if the relevant syntax and semantics are implemented and tested. Arbitrary code execution MUST NOT be permitted.
- **Attention Grabber:** Optional phrase selection and emphasis formatting. Keep separate from the core parser.
- **Prompt enrichment:** Optional local-model prompt expansion or remote related-prompt retrieval. These MUST be explicitly enabled, clearly identified as nondeterministic or network-dependent, and MUST NOT alter ordinary expansion.
- **Prompt export and collection tools:** Optional helpers built on the public API, not requirements for the core engine.

The example CLI SHOULD expose all features included in the shipped library modules, while clearly reporting unavailable optional modules.

## 9. Public engine API

The public API SHOULD provide equivalents of:

```kotlin
package com.hordeslop.wildcards.core

interface PromptEngine {
    suspend fun parse(
        template: String,
        options: ExpansionOptions
    ): ParseResult

    suspend fun estimate(
        template: String,
        options: ExpansionOptions
    ): EstimateResult

    suspend fun expand(
        template: String,
        options: ExpansionOptions
    ): ExpansionSequence

    suspend fun expandAt(
        template: String,
        index: Long,
        options: ExpansionOptions
    ): ExpansionResult

    suspend fun listWildcards(
        options: ExpansionOptions
    ): List<WildcardKeyInfo>

    suspend fun invalidateCache()
}

interface ExpansionSequence {
    fun asFlow(offset: Long = 0L, limit: Int? = null): Flow<ExpansionResult>
}

sealed interface DuplicatePolicy {
    data object Allow : DuplicatePolicy
    data class Suppress(
        val maxAttemptsPerOutput: Int = 100,
        val maxHistorySize: Int = 100_000
    ) : DuplicatePolicy
}

enum class EntryOrder {
    PROFILE_DEFAULT,
    PRESERVE,
    SORTED
}
```

- **Structured Error Handling:**
  - `parse()` MUST NOT throw `PromptExpansionException` for invalid options, delimiters, limits, or reachable template/wildcard syntax; it returns all errors and warnings non-throwingly inside `ParseResult.diagnostics`.
  - `estimate()`, `expand()`, `expandAt()`, and `listWildcards()` MUST validate options/template upfront (throwing `PromptExpansionException(val diagnostics: List<Diagnostic>, cause: Throwable? = null)` immediately if any `ERROR`-severity diagnostic is produced) and MUST surface runtime limit breaches, unsupported modes, invalid indices, or source I/O failures via `PromptExpansionException` rather than uncaught platform exceptions.
- **`ParseResult`:** MUST expose `isValid: Boolean`, `diagnostics: List<Diagnostic>` (each with severity, message, and source character offset/range), and `referencedWildcards: Set<String>`.
- **`ExpansionSequence`:** Returned by `suspend fun expand(...)` after upfront option validation and AST preparation so `asFlow(offset, limit)` can be collected safely and repeatably (maintaining isolated per-collection state for `~` sequential and `@` deck modifiers). Supports asynchronous, cancellable consumption rather than blocking Kotlin `Sequence` iteration because underlying `WildcardSource` reads are suspendable. The effective maximum emitted items per collection is bounded by `minOfNotNull(options.limits.maxOutputs, limit)` (attaching a truncation warning to the final emitted item if `options.limits.maxOutputs` truncates the stream). In `COMBINATORIAL` mode, non-zero `offset` values MUST jump directly via positional indexing without evaluating skipped items; in `RANDOM` mode, passing `offset > 0` MUST fail with `PromptExpansionException` (`UNSUPPORTED_MODE`).
- **`EstimateResult`:** Always estimates the **raw, un-deduplicated combinatorial space** (matching `expandAt`) using standard `Long` arithmetic (`count: Long`, saturating at `Long.MAX_VALUE` without overflowing into negative values) paired with `isExact: Boolean` and `isOverflow: Boolean` metadata. If estimation is bounded early by `maxRecursionDepth` or `maxExpansionSteps`, `isExact` MUST be `false`.
- **`SafetyLimits`:** Configurable resource and work bounds (`maxTemplateLength: Int`, `maxResourceBytes: Long`, `maxEntriesPerResource: Int`, `maxRecursionDepth: Int = 50`, `maxOutputs: Int? = null`, `maxExpansionSteps: Long`).
- **`ExpansionOptions`:** MUST include `profile: CompatibilityProfile`, `mode: ExpansionMode`, `wildcardSource: WildcardSource`, `random: Random = Random.Default`, `choiceOpen: String = "{"`, `choiceClose: String = "}"`, `wildcardDelimiter: String = "__"`, `limits: SafetyLimits = SafetyLimits()`, `strict: Boolean = true`, `duplicatePolicy: DuplicatePolicy = DuplicatePolicy.Allow`, `wildcardEntryOrder: EntryOrder = EntryOrder.PROFILE_DEFAULT`, `deduplicateWildcardEntries: Boolean? = null`, `initialVariables: Map<String, String> = emptyMap()`, and `extensions: List<PromptExtension> = emptyList()`.
- **`ExpansionResult`:** MUST include `resolvedText`, `resolvedNegativeText` (nullable when unused/disabled by profile), `originalTemplate`, active profile, library version, `resourcesUsed: List<WildcardResource>`, `choicesMade: List<ChoiceRecord>` (recording node path/type, selected option(s), and source resource if applicable), and `warnings: List<Diagnostic>`.

## 10. Example CLI requirements

The CLI MUST be a demonstration consumer of the library—not a second implementation. It MUST show the library’s core parsing, expansion modes, wildcard roots, optional PRNG seeds, validation, limits, and output metadata.

### 10.1 Input methods

The CLI MUST support:

- **Standard input:** Treat stdin as one prompt by default; offer line mode as an option.
- **REPL:** Read commands and prompt text interactively.
- **File input:** Support the following explicit modes:

| Mode | Meaning |
|---|---|
| `single` | The entire file contents are one prompt, including internal newlines. |
| `lines` | Each nonblank physical line is a separate prompt. |
| `manifest` | Each nonblank line names a prompt file; each listed file is treated as one prompt. Relative paths resolve from the manifest’s directory. |

It SHOULD also accept multiple input files directly. Manifest syntax MUST be documented, including how comments, blank lines, and paths containing spaces are represented. The CLI MUST NOT infer a file’s mode from its contents.

For every mode, each resulting prompt is expanded independently.

### 10.2 REPL

The REPL MUST support entering templates and changing the active options without restarting. It SHOULD provide commands to show help, list or select wildcard roots (via `PromptEngine.listWildcards`), set mode and optional seed, inspect an expansion, estimate combinations, invalidate/reload wildcard cache, and exit. Commands MUST have an escape or quoting rule so input can be treated literally when it resembles a command.

### 10.3 Output and errors

Provide:

- `plain` output for human use.
- `jsonl` output for machine processing, with one result record per expanded prompt (mapping `ExpansionResult` and opaque `WildcardResource` metadata to concrete `@Serializable` JSONL DTOs).

Diagnostics go to standard error. Errors MUST identify the input record and, where possible, source location. Exit codes MUST distinguish invalid arguments, invalid templates/data, and I/O failures. Output MUST preserve multiline prompt text unambiguously; JSONL is the recommended format for that case.

## 11. Limits and safety

Configurable limits (`SafetyLimits`) MUST cover template size, resource size, number of entries, recursion depth, optional output count (`maxOutputs: Int? = null`), and total expansion work. File-based adapters MUST prevent paths from escaping configured roots. The core MUST handle unavailable sources, revoked permissions, malformed data, cancellation, and I/O failures as structured errors rather than crashes.

## 12. Acceptance tests

The release MUST include:

- Golden parse-and-expand fixtures per compatibility profile.
- Nested, weighted, and multiple-selection tests (including `{2\$\$__wildcard__}` flattening, `~` sequential, `@` deck, `#` local seeds, `__^__`/`__^^__` case modifiers, and `{a/an}` article resolution).
- Custom delimiter validation (including reserved operators and `"\("` collision checks), escaping (`\::`, `\$\)`, single- and multi-character delimiters), and derived variable/template delimiter tests.
- Wildcard recursion, dynamic wildcard names, cyclic variable guards, cycle detection, and glob tests (including globs across flattened YAML/JSON sub-paths).
- Tests for each documented file format (`.txt`, flat/nested `.json` and `.yaml`, `AUTO` format resolution, scalar coercion, inline entry weights, and `#` comment vs. `#seed` isolation) and entry rule.
- Combinatorial count (including jagged dynamic wildcards, flattened multi-select wildcards, and bound-variable singletons), ordering, `offset`/`limit` pagination, duplicate-suppression step bounds, truncation warning placement, cancellation, and limit tests.
- Custom `kotlin.random.Random` injection and duplicate-suppression (`DuplicatePolicy.Suppress` attempt and `maxHistorySize` bounds) tests.
- Extension SPI lifecycle tests verifying `beforeParse`, `initialVariables`, and `afterExpand` across `parse()`, `estimate()`, `expand()`, and `expandAt()`.
- Adapter tests using an in-memory source, `ZipWildcardSource`, and `CompositeWildcardSource` key-level precedence (`FIRST_MATCH_WINS` and `MERGE_ALL` source-qualified multi-resource provenance) and auto-derived `cacheKey`.
- Cache invalidation, reload, lazy per-resource parsing, cache-hit `SafetyLimits` enforcement, per-request `EntryOrder`/deduplication isolation, and delimiter-change cache isolation tests.
- Android tests using both ordinary files and a document-provider URI.
- CLI tests for stdin, REPL commands, `single`, `lines`, `manifest`, JSONL, and error exit codes.

**Core design rule:** the engine owns prompt semantics; the consumer owns application integration and storage adapters. The library provides a useful baseline for common Android and JVM sources, but its public abstractions must also allow databases and other non-file-backed storage without pretending those are filesystem paths.

