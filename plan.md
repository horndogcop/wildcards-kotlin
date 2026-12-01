## 1. Root & Multi-Module Layout
```text
wildcard-prompt/
├── settings.gradle.kts
├── build.gradle.kts
├── wildcard-core/
│   ├── build.gradle.kts
│   ├── consumer-proguard-rules.pro
│   └── src/
│       ├── commonMain/kotlin/com/hordeslop/wildcards/core/...
│       ├── commonTest/kotlin/com/hordeslop/wildcards/core/...
│       ├── jvmCommonMain/kotlin/com/hordeslop/wildcards/jvmcommon/...
│       ├── androidMain/kotlin/com/hordeslop/wildcards/android/...
│       ├── jvmMain/kotlin/com/hordeslop/wildcards/jvm/...
│       └── jvmTest/kotlin/com/hordeslop/wildcards/jvm/...
├── wildcard-jinja/          # Optional module: {% if %}, {% for %}, {% include %}
├── wildcard-attention/      # Optional module: Attention Grabber post-processor
└── wildcard-cli/            # Example CLI consumer (JVM executable)
```

## 2. Root Public Package (`com.hordeslop.wildcards.core`)
All consumer-facing interfaces, data classes, and factory entry points live in a single top-level package:
* `CompatibilityProfile.kt` — `CompatibilityProfile`, `ExpansionMode`, `WildcardFormat`, `PrecedenceStrategy`, `EntryOrder`
* `Diagnostics.kt` — `DiagnosticSeverity`, `DiagnosticCode`, `SourceRange`, `Diagnostic`, `PromptExpansionException`
* `Inputs.kt` — `TextInput`, `TextInputCollection`, `WildcardResource`, `BasicWildcardResource`, `WildcardSource` (with `cacheKey: String`), and `CompositeWildcardSource` (auto-deriving `cacheKey` from strategy + child `cacheKey`s)
* `ExpansionOptions.kt` — `ExpansionOptions`, `SafetyLimits`, `DuplicatePolicy` (`Allow`, `Suppress(maxAttemptsPerOutput, maxHistorySize)`)
* `ExpansionModels.kt` — `ParseResult`, `EstimateResult`, `ChoiceRecord`, `ExpansionResult`, `ExpansionSequence`, and `WildcardKeyInfo`
* `PromptExtension.kt` — `ExtensionContext`, `PromptExtension` SPI
* `PromptEngine.kt` — `PromptEngine` public interface (`parse`, `estimate`, `expand`, `expandAt`, `listWildcards(options: ExpansionOptions)`, `invalidateCache`) + `PromptEngine(...)` factory / `DefaultPromptEngine`

## 3. Package `internal/profile` (Compatibility Rule Tables)
* `internal/profile/ProfileRules.kt` — Central declarative rule mapping per `CompatibilityProfile`:
  * `allowInlineVariables: Boolean`
  * `allowNegativeRouting: Boolean`
  * `allowBatchModifiers: Boolean` (`~` sequential, `@` deck)
  * `allowLocalSeeds: Boolean` (`#42`, `#+1`)
  * `allowWildcardCaseModifiers: Boolean` (`__^__`, `__^^__`)
  * `allowArticleMacro: Boolean` (`{a/an}`)
  * `preserveSelectionOrder: Boolean`
  * `clampOversizedMultiSelect: Boolean`
  * `trimWildcardEntries: Boolean`
  * `commentPrefixes: List<String>`
  * `defaultEntryOrder: EntryOrder`
  * `defaultDeduplicateEntries: Boolean`

## 4. Package `internal/validation` (Pre-Parse & Limit Guards)
* `internal/validation/DelimiterValidator.kt` — Validates `choiceOpen`, `choiceClose`, `wildcardDelimiter` (empty checks, prefix collisions, reserved operators `|`, `::`, `$$`, `%`, `\`, `~`, `@`, `^`, `#`, `$`)
* `internal/validation/OptionsValidator.kt` — Validates `SafetyLimits` bounds and template length constraints

## 5. Package `internal/ast` (Syntax Tree & Tokens)
* `internal/ast/Token.kt` — `TokenType` and `Token` (text, choice delimiters, pipes, weights, multi-select `$$`, `~`/`@` modifiers, `^`/`^^` case prefixes, `#` local seed suffixes, `--neg` directives, wildcard delimiters, variable tokens, escapes)
* `internal/ast/TemplateNode.kt` — Sealed hierarchy: `TextNode`, `ChoiceNode` (`ChoiceOption`, `MultiSelectSpec`, `SamplerMode`, `LocalSeedSpec`), `WildcardNode` (`nameSegments: List<TemplateNode>`, `samplerMode: SamplerMode`, `caseTransform: CaseTransform`, `localSeed: LocalSeedSpec?`), `ArticleMacroNode`, `VariableAssignNode`, `VariableReadNode`, `NegativeDirectiveNode`, `SequenceNode`

## 6. Package `internal/parser` (Lexing & Recursive Descent Parsing)
* `internal/parser/EscapeHandler.kt` — Dynamic backslash unescaping for configured delimiters, `\|`, `\::`, `\$$`, `\$`, `\#`, and `\\`
* `internal/parser/Lexer.kt` — Single-pass scanner emitting `Token` streams with `SourceRange` offsets
* `internal/parser/WeightedEntryParser.kt` — Shared `weight::value` parser validating positive finite weights (used by both inline choice options and wildcard file entries)
* `internal/parser/ChoiceHeaderParser.kt` — Parses `{2$$sep$$...}`, `{1-3$$...}`, `~`, `@`, and trailing `#seed` / `#+offset` specs
* `internal/parser/VariableParser.kt` — Parses `${var=expr}`, `${!var=expr}`, `${var}`, `${var:default}`, and explicit negative tags `${neg:...}` (emitting `NegativeDirectiveNode`)
* `internal/parser/TemplateParser.kt` — Recursive descent parser building `TemplateNode` trees (including nested expressions inside `WildcardNode.nameSegments`, branch/entry-scoped `--neg` `NegativeDirectiveNode`s, `{a/an}` article macros, `__^__`/`__^^__` prefixes, and `#` local seed suffixes) and collecting `Diagnostic`s

## 7. Package `internal/data` (Wildcard Parsing, Flattening & Caching)
* `internal/data/FormatDetector.kt` — `WildcardFormat.AUTO` extension/MIME lookup and `{` / `[` JSON sniffing
* `internal/data/TxtWildcardParser.kt` — Line-by-line `.txt` parser (delimiter-aware `#` comment stripping protecting inline `#seed` tokens, blank lines, entry trimming, `WeightedEntryParser`)
* `internal/data/JsonWildcardParser.kt` — Parses flat JSON arrays and nested JSON objects into flattened paths + string coercion + `WeightedEntryParser`
* `internal/data/YamlWildcardParser.kt` — Parses flat YAML sequences and nested YAML mappings into flattened paths + string coercion + `WeightedEntryParser`
* `internal/data/GlobMatcher.kt` — Pure-Kotlin `*`, `**`, `?`, and `[a-z]` matcher over normalized virtual paths
* `internal/data/WildcardRepository.kt` — Suspendable lazy per-resource loader, virtual path indexer, on-demand `TemplateNode` AST entry compilation, reachable-graph validation helper for `parse()`, key-level `CompositeWildcardSource` merging (`FIRST_MATCH_WINS` vs. `MERGE_ALL` retaining source-qualified `(sourceCacheKey, WildcardResource)` provenance), `listWildcards(options)` discovery, `Mutex`-synchronized per-resource cache of raw un-ordered entries keyed by `(source.cacheKey, resource.id, profile, choiceOpen, choiceClose, wildcardDelimiter)` (re-validating `rawByteSize`/`rawEntryCount` against `SafetyLimits` on every cache hit and applying `wildcardEntryOrder`/`deduplicateWildcardEntries` on lookup), and `invalidateCache()`

## 11. Platform Adapters & CLI (`androidMain`, `jvmMain`, & `wildcard-cli`)

### `wildcard-core/src/androidMain/kotlin/com/hordeslop/wildcards/android/`
* `AppDirectoryWildcardSource.kt` — Fast `java.io.File` adapter for `context.filesDir` / cache dirs
* `DocumentTreeWildcardSource.kt` — Storage Access Framework (`DocumentFile` / `ContentResolver`) adapter
* `AssetWildcardSource.kt` — `AssetManager` adapter for APK-bundled wildcard packs

### `wildcard-core/src/jvmMain/kotlin/com/hordeslop/wildcards/jvm/`
* `DirectoryWildcardSource.kt` — `java.nio.file.Path` directory tree adapter
* `FileTextInput.kt` — `TextInput` and `TextInputCollection` implementations for `single`, `lines`, and `manifest` modes

### `wildcard-cli/src/main/kotlin/com/hordeslop/wildcards/cli/`
* `CliArgs.kt` — Command-line flags (`--dir`, `--mode`, `--input-mode`, `--seed`, `--format`, `--strict`)
* `ManifestReader.kt` — Parses manifest files (comments, blank lines, quoted paths with spaces, relative path resolution)
* `JsonlDto.kt` — `@Serializable` DTOs mapping `ExpansionResult`, `WildcardResource`, `ChoiceRecord`, and `Diagnostic` for clean JSONL serialization
* `OutputFormatter.kt` — Formats `ExpansionResult` and `Diagnostic`s into `plain` or `jsonl` streams
* `ReplRunner.kt` — Interactive REPL command loop (using `PromptEngine.listWildcards` for root listing) with literal escape handling
* `Main.kt` — Entry point wiring `PromptEngine` to stdin, files, or REPL

## 12. Stub Generation Order
1. **Batch 1 (Root Public Contracts, Rules, Validation & AST):** Root public files + `ProfileRules.kt`, `DelimiterValidator.kt`, `OptionsValidator.kt`, `Token.kt`, `TemplateNode.kt`
2. **Batch 2 (Lexer & Parsers):** `EscapeHandler.kt`, `Lexer.kt`, `WeightedEntryParser.kt`, `ChoiceHeaderParser.kt`, `VariableParser.kt`, `TemplateParser.kt`
3. **Batch 3 (Wildcard Data & Globs):** `FormatDetector.kt`, `TxtWildcardParser.kt`, `JsonWildcardParser.kt`, `YamlWildcardParser.kt`, `GlobMatcher.kt`, `WildcardRepository.kt`
4. **Batch 4 (Evaluators & Engine):** `EvaluationContext.kt`, `BatchSamplerState.kt`, `MultiSelectSampler.kt`, `CombinatorialCalculator.kt`, `RandomEvaluator.kt`, `CombinatorialEvaluator.kt`, `ArticleResolver.kt`, `ExtensionPipeline.kt`, `DefaultPromptEngineImpl.kt`
5. **Batch 5 (Platform Adapters & CLI):** `ZipWildcardSource.kt`, Android adapters, JVM adapters, and CLI files

