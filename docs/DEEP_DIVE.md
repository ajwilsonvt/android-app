# How Pocket Math works

Pocket Math is a native Android app in Java with two screens: an exact integer calculator that explains its work, and a set of text tools. It runs on Android 6.0 and up, targets API 36 with Material 3, and needs no network access. This document covers the parts worth studying: a hand-written expression engine, overflow-proof arithmetic, keeping logic testable without a device, and the Android lifecycle details that keep work from vanishing on rotation.

## 1. An engine with no Android in it

Everything mathematical lives in `engine/` and imports nothing from `android.*`:

```
"(2 + 3) × -4"  →  Lexer  →  tokens  →  Parser  →  tree  →  Evaluator  →  value + steps
```

Because it is plain Java, the engine's tests run on the JVM in milliseconds, with no emulator. The activity is a thin shell: it hands the text to `Evaluator.evaluate`, and either shows the result and steps or maps the error to a localized string. The text tools (`text/`) follow the same rule.

## 2. Lexing and parsing

The **lexer** turns characters into tokens and records each token's position. It accepts the typographic symbols phone keyboards produce (`×`, `÷`, `−`) alongside `*`, `/` and `-`, and rejects anything else with the exact index of the bad character.

The **parser** is a recursive-descent parser. Each grammar rule is one method, and precedence comes from which method calls which:

```
expression := term (("+" | "-") term)*
term       := unary (("*" | "/" | "%") unary)*
unary      := "-" unary | "+" unary | power
power      := primary ("^" unary)?
primary    := NUMBER | "(" expression ")"
```

Two consequences match mathematical convention:

- **`-2^2 = -4`.** Exponentiation binds tighter than negation, so this means `-(2^2)`.
- **`2^3^2 = 512`.** Exponentiation is right-associative, `2^(3^2)`, because `power` recurses into `unary` instead of looping.

Recursive descent has one classic weakness: input like `((((((…` or `------1` recurses once per character and can overflow the thread's stack. The parser counts its nesting and stops at 64 levels with a `TOO_DEEP` error, and input longer than 200 characters is refused before parsing begins.

## 3. Arithmetic that never lies

Java's `long` arithmetic silently wraps: `Long.MAX_VALUE + 1` is a large negative number. `Math.addExact` and its relatives would catch that, but they only exist on Android API 24+, and this app runs on API 23. `CheckedMath` implements the checks directly:

- **Addition** overflows exactly when both operands have the same sign and the result's sign differs: `((a ^ r) & (b ^ r)) < 0`.
- **Subtraction** overflows when the operands differ in sign and the result's sign differs from the first operand: `((a ^ b) & (a ^ r)) < 0`.
- **Multiplication** is verified by dividing back, `r / b == a`, plus the one case division can't catch: `Long.MIN_VALUE × -1`.
- **Negation and division** each have a single overflow case: `-Long.MIN_VALUE` and `Long.MIN_VALUE / -1`.
- **Exponentiation** uses squaring, so `x^n` takes O(log n) multiplications, and every one of them is checked.

**No rounding, ever.** Division must be exact: `7 / 2` is an error that suggests `%`, instead of silently becoming 3 or 3.5. Negative exponents are refused for the same reason. Every error carries the **position of the responsible operator**. The UI selects that character in the input field and appends "(character N)" to the message, so the user sees exactly where the problem is.

The tests pin the edges of the 64-bit range: `9223372036854775806 + 1` succeeds, `9223372036854775807 + 1` fails at the `+`, `(-2)^63` reaches `Long.MIN_VALUE` exactly, and `-2^63` overflows.

## 4. Explaining each step

The evaluator walks the tree in post-order, evaluating children before their parent. Each operation it performs is recorded as a `Step`: operator, operands, and result. `(2 + 3) × -4` produces:

```
1. 2 + 3 = 5
2. −(4) = -4
3. 5 × -4 = -20
```

The steps are structured data, not strings, so the activity formats them from string resources with locale-aware digit grouping. The same model can drive a richer visualization later without touching the engine.

## 5. Text tools that count like a reader

- **Clean up** trims every line, collapses runs of spaces and tabs, and leaves at most one blank line between paragraphs.
- **Case changes** use the device locale. In Turkish, `i` uppercases to `İ`, which `toUpperCase()` with no locale argument would get wrong.
- **Remove duplicate lines** keeps the first occurrence of each line, in order.
- **Counts** treat characters as Unicode code points, so an emoji counts once and not as two UTF-16 units. Words are runs of letters, digits and apostrophes, so "Don't" is one word.

Each transformation offers a one-step **Undo**.

## 6. Surviving rotation and process death

A `ViewModel` outlives rotation, and its `SavedStateHandle` also survives the process being killed. The calculator saves only the shown expression and the search text, then recomputes: evaluation is deterministic and takes microseconds. Text fields keep their own contents, the text tools save the pending undo, and the tree screen saves the selected node.

## 7. History: versions, search and export

The schema is an ordered list of changes, one per version. A new database runs them all and an old one runs only what it lacks, so there is a single definition. Version 2 adds `search_text`: the expression and result with spacing and digit grouping removed and operator symbols unified, so `1000*3` finds `1,000 × 3`. The upgrade backfills existing rows inside the helper's transaction.

Disk work runs on one background thread, which keeps each read behind the write before it. **Share** sends plain text through the share sheet. **Save as CSV** uses the Storage Access Framework, which grants access to the single file the user picks, so the app requests no storage permission. Cells that begin like a spreadsheet formula are prefixed so they stay text. Export contains what the list shows, including any search filter.

## 8. The expression workbench

The parser records each node's character range, including its parentheses, and each step records the node it reduced. `TreeModel` is pure Java: leaves take successive columns, parents sit centered over their children, so subtrees cannot overlap. Selecting a node highlights its characters and its derivation step.

A custom `View` draws shapes that accessibility services cannot see. `ExploreByTouchHelper` exposes each node as a **virtual view** with a description, bounds and a click action, so TalkBack can explore the canvas. Left and right arrows move between nodes with a hardware keyboard, and a plain list underneath gives the same tree as indented text for switch access or anyone who prefers reading it.

## 9. Layouts, themes and insets

The app draws edge to edge and pads its root by the system bars, cutout and keyboard. Material 3 `DayNight` supplies light and dark colors. `values-land` and `values-sw600dp` point the main layout at a two-pane version, which reuses the same two panels. Buttons are at least 48 dp tall, and predictive back is enabled.

## 10. How it's tested

- **JVM unit tests** cover the parser and evaluator, `CheckedMath`, text tools, tree layout, search normalization, schema steps and CSV output.
- **Instrumented tests** cover evaluate → recreate → open the tree, and upgrading a version 1 database. They need a device.
- TalkBack, keyboard and large-screen behavior have no automated check.
