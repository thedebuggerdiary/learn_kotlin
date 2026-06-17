# Episode 5 — Collections & Functional Operations

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 4 (Classes, Data Classes & Sealed Classes)

---

## Episode Overview

Kotlin's collection API is one of the most expressive in any language. This episode covers how to create and work with lists, maps, and sets, then digs into the functional operations — `filter`, `map`, `flatMap`, `reduce`, `fold`, `groupBy`, and more — that let you query and transform data without writing imperative loops. We finish with Sequences, which provide lazy evaluation for large or infinite collections.

---

## Section 1: Immutable vs Mutable Collections

Kotlin distinguishes between read-only and mutable collection types:

| Read-only | Mutable |
|---|---|
| `List<T>` | `MutableList<T>` |
| `Set<T>` | `MutableSet<T>` |
| `Map<K, V>` | `MutableMap<K, V>` |

"Read-only" does not mean the underlying data cannot change — it means the interface you have does not expose mutation methods. This is important when sharing data across code: you can expose a `List` to callers while holding a `MutableList` internally.

---

## Section 2: Creating Collections

```kotlin
// Lists
val names  = listOf("Alice", "Bob", "Carol")       // read-only
val scores = mutableListOf(95, 87, 72, 91)         // mutable
scores.add(88)
scores[0] = 96
println(scores)  // [96, 87, 72, 91, 88]

// Sets — no duplicates, unordered
val unique = setOf(1, 2, 3, 2, 1)
println(unique)  // [1, 2, 3]

val mutableSet = mutableSetOf<String>()
mutableSet.add("kotlin")
mutableSet.add("kotlin")  // duplicate — ignored
println(mutableSet.size)  // 1

// Maps — key/value pairs
val capitals = mapOf(
    "France" to "Paris",
    "Japan"  to "Tokyo",
    "Brazil" to "Brasília"
)
println(capitals["Japan"])  // Tokyo
println(capitals["Spain"])  // null — not in map

val mutableMap = mutableMapOf<String, Int>()
mutableMap["score"] = 100
mutableMap["score"] = 200  // overwrites
println(mutableMap)  // {score=200}
```

### Useful constructors

```kotlin
// Repeat a value
val zeros = List(5) { 0 }               // [0, 0, 0, 0, 0]

// Generate from index
val squares = List(6) { index -> index * index }  // [0, 1, 4, 9, 16, 25]

// Range to list
val oneToTen = (1..10).toList()

// Array to list
val fromArray = arrayOf("a", "b", "c").toList()
```

---

## Section 3: Accessing Elements

```kotlin
val names = listOf("Alice", "Bob", "Carol", "Dave")

println(names[0])          // Alice
println(names.first())     // Alice
println(names.last())      // Dave
println(names.getOrNull(10))  // null — safe, no IndexOutOfBoundsException
println(names.getOrElse(10) { "Unknown" })  // Unknown

println(names.size)        // 4
println(names.isEmpty())   // false
println(names.isNotEmpty()) // true
println(names.contains("Bob"))  // true
println("Carol" in names)       // true — same as contains
```

---

## Section 4: `filter` — Keep What Matches

```kotlin
val numbers = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

val evens = numbers.filter { it % 2 == 0 }
println(evens)  // [2, 4, 6, 8, 10]

val big = numbers.filter { it > 5 }
println(big)    // [6, 7, 8, 9, 10]

// filterNot — keep what does NOT match
val odds = numbers.filterNot { it % 2 == 0 }
println(odds)   // [1, 3, 5, 7, 9]

// filterNotNull — removes null elements
val mixed: List<Int?> = listOf(1, null, 3, null, 5)
val nonNull: List<Int> = mixed.filterNotNull()
println(nonNull)  // [1, 3, 5]
```

---

## Section 5: `map` — Transform Every Element

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val doubled = numbers.map { it * 2 }
println(doubled)  // [2, 4, 6, 8, 10]

val words = listOf("hello", "world", "kotlin")
val upper = words.map { it.uppercase() }
println(upper)  // [HELLO, WORLD, KOTLIN]

// mapNotNull — transform and drop nulls
val strings = listOf("1", "abc", "3", "xyz", "5")
val parsed = strings.mapNotNull { it.toIntOrNull() }
println(parsed)  // [1, 3, 5]

// mapIndexed — get the index too
val indexed = words.mapIndexed { index, word -> "$index: $word" }
println(indexed)  // [0: hello, 1: world, 2: kotlin]
```

---

## Section 6: `flatMap` — Transform and Flatten

`flatMap` applies a transformation that returns a collection for each element, then flattens all results into a single list:

```kotlin
val sentences = listOf("Hello World", "Kotlin is fun", "Learn it today")

val words = sentences.flatMap { it.split(" ") }
println(words)  // [Hello, World, Kotlin, is, fun, Learn, it, today]
```

Compare with `map`:

```kotlin
val nested = sentences.map { it.split(" ") }
println(nested)
// [[Hello, World], [Kotlin, is, fun], [Learn, it, today]]

val flat = sentences.flatMap { it.split(" ") }
println(flat)
// [Hello, World, Kotlin, is, fun, Learn, it, today]
```

`flatMap` is equivalent to `map` followed by `flatten()`.

---

## Section 7: `reduce` and `fold`

### `reduce` — combine all elements into one

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val sum = numbers.reduce { acc, element -> acc + element }
println(sum)  // 15

val product = numbers.reduce { acc, element -> acc * element }
println(product)  // 120
```

`reduce` uses the first element as the initial accumulator. It throws if the list is empty.

### `fold` — like `reduce` but with an explicit initial value

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

val sum = numbers.fold(0) { acc, element -> acc + element }
println(sum)   // 15

// fold with a different type than the list elements:
val csv = numbers.fold("") { acc, element ->
    if (acc.isEmpty()) "$element" else "$acc, $element"
}
println(csv)   // 1, 2, 3, 4, 5
```

`fold` is safer than `reduce` on empty collections and more flexible because the accumulator can be a different type than the list elements.

---

## Section 8: Sorting and Grouping

```kotlin
data class Employee(val name: String, val department: String, val salary: Int)

val employees = listOf(
    Employee("Alice", "Engineering", 95000),
    Employee("Bob",   "Marketing",   72000),
    Employee("Carol", "Engineering", 105000),
    Employee("Dave",  "Marketing",   68000),
    Employee("Eve",   "Engineering", 88000)
)

// Sort by salary (ascending)
val bySalary = employees.sortedBy { it.salary }
println(bySalary.map { it.name })  // [Dave, Bob, Eve, Alice, Carol]

// Sort descending
val richFirst = employees.sortedByDescending { it.salary }
println(richFirst.map { it.name })  // [Carol, Alice, Eve, Bob, Dave]

// Group by department
val byDept = employees.groupBy { it.department }
println(byDept.keys)  // [Engineering, Marketing]
println(byDept["Engineering"]?.map { it.name })  // [Alice, Carol, Eve]

// Partition — split into two lists based on predicate
val (highEarners, lowEarners) = employees.partition { it.salary >= 90000 }
println("High: ${highEarners.map { it.name }}")  // [Alice, Carol]
println("Low: ${lowEarners.map { it.name }}")    // [Bob, Dave, Eve]

// associateBy — turn a list into a map keyed by a field
val byName = employees.associateBy { it.name }
println(byName["Alice"]?.salary)  // 95000
```

---

## Section 9: Aggregation

```kotlin
val salaries = employees.map { it.salary }

println(salaries.sum())             // 428000
println(salaries.average())         // 85600.0
println(salaries.min())             // 68000
println(salaries.max())             // 105000
println(employees.minByOrNull { it.salary }?.name)  // Dave
println(employees.maxByOrNull { it.salary }?.name)  // Carol
println(employees.sumOf { it.salary })               // 428000
println(employees.count { it.department == "Engineering" })  // 3
```

---

## Section 10: Sequences — Lazy Collections

Collections are **eager** — every operation creates a new list immediately.

```kotlin
val result = (1..1_000_000)
    .filter { it % 2 == 0 }   // creates a list of 500,000 elements
    .map    { it * it }        // creates another list of 500,000 elements
    .take(5)                   // now we only needed 5!
println(result)  // [4, 16, 36, 64, 100]
```

**Sequences** are **lazy** — operations are only executed as values are consumed:

```kotlin
val result = (1..1_000_000).asSequence()
    .filter { it % 2 == 0 }   // no list created yet
    .map    { it * it }        // no list created yet
    .take(5)                   // terminal operation: processes only until 5 found
    .toList()
println(result)  // [4, 16, 36, 64, 100]
```

The sequence version is dramatically faster here — it stops processing after finding the first 5 matching elements instead of processing all 1,000,000.

**When to use sequences:**
- Long chains of operations on large collections
- When you use `take`, `find`, or other operations that don't need the full result
- When creating the intermediate collections would be expensive

**When to use collections:**
- Short operation chains
- Small collections
- When you need to access elements multiple times

---

## Section 11: Putting It Together — Employee Query Pipeline

```kotlin
data class Employee(
    val name: String,
    val department: String,
    val salary: Int,
    val yearsExperience: Int
)

fun analyzeTeam(employees: List<Employee>) {
    println("=== Team Analysis ===")
    println("Total headcount: ${employees.size}")

    val avgSalary = employees.map { it.salary }.average()
    println("Average salary: ${"%.0f".format(avgSalary)}")

    val byDept = employees.groupBy { it.department }
    println("\nBy department:")
    byDept.forEach { (dept, members) ->
        val deptAvg = members.map { it.salary }.average()
        println("  $dept: ${members.size} people, avg salary ${"%.0f".format(deptAvg)}")
    }

    println("\nTop 3 earners:")
    employees
        .sortedByDescending { it.salary }
        .take(3)
        .forEach { println("  ${it.name} — ${it.department} — ${it.salary}") }

    println("\nSenior engineers (Eng + 5+ years):")
    employees
        .filter { it.department == "Engineering" && it.yearsExperience >= 5 }
        .sortedBy { it.name }
        .forEach { println("  ${it.name} (${it.yearsExperience} yrs)") }
}

fun main() {
    val team = listOf(
        Employee("Alice", "Engineering", 95000, 7),
        Employee("Bob",   "Marketing",   72000, 3),
        Employee("Carol", "Engineering", 105000, 10),
        Employee("Dave",  "Marketing",   68000, 2),
        Employee("Eve",   "Engineering", 88000, 4),
        Employee("Frank", "Engineering", 112000, 12),
        Employee("Grace", "Marketing",   79000, 6)
    )
    analyzeTeam(team)
}
```

---

## Key Takeaways

- `listOf` / `mutableListOf`, `setOf`, `mapOf` — read-only vs mutable, separate types
- `filter { predicate }` — keep matching elements
- `map { transform }` — transform every element
- `flatMap { transform }` — transform then flatten
- `reduce` — combine with no initial value; `fold` — combine with initial value
- `groupBy { key }` — returns `Map<K, List<V>>`
- `sortedBy { field }` / `sortedByDescending { field }` — non-mutating sort
- `partition { predicate }` — splits into `(List<T>, List<T>)`
- `asSequence()` — lazy evaluation; use for large collections with chained ops

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `Unresolved reference: add` | Calling `add` on a read-only `List` | Change to `mutableListOf(...)` |
| `java.lang.UnsupportedOperationException` | Mutating a read-only collection at runtime | Use a `mutableListOf` or convert with `toMutableList()` |
| `NoSuchElementException` on `reduce` | Calling `reduce` on an empty list | Use `fold` with an initial value, or check `isNotEmpty()` first |
| `IndexOutOfBoundsException` | Accessing index beyond list size | Use `getOrNull(index)` or `getOrElse(index) { default }` |

---

## Further Reading

- kotlinlang.org/docs/collections-overview — collection types overview
- kotlinlang.org/docs/sequences — sequences guide
- kotlinlang.org/api/latest/jvm/stdlib/kotlin.collections — full stdlib collection API
- Episode 6: Coroutines — Async Made Easy
