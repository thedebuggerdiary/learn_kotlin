---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Collections & Functional Operations
### Episode 5 — Kotlin from Scratch
**The Debugger Diary**

---

# Immutable vs Mutable

| Read-only | Mutable |
|---|---|
| `List<T>` | `MutableList<T>` |
| `Set<T>` | `MutableSet<T>` |
| `Map<K, V>` | `MutableMap<K, V>` |

```kotlin
val names  = listOf("Alice", "Bob", "Carol")  // read-only
val scores = mutableListOf(95, 87, 72)        // mutable
scores.add(88)
scores[0] = 96
```

Default to read-only. Expose `List`, hold `MutableList` internally.

---

# Creating Collections

```kotlin
// List
val names = listOf("Alice", "Bob", "Carol")

// Set — no duplicates
val unique = setOf(1, 2, 3, 2, 1)   // {1, 2, 3}

// Map
val capitals = mapOf(
    "France" to "Paris",
    "Japan"  to "Tokyo"
)
println(capitals["Japan"])  // Tokyo

// Generate from index
val squares = List(6) { it * it }  // [0, 1, 4, 9, 16, 25]
```

---

# `filter` — Keep What Matches

```kotlin
val numbers = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

numbers.filter    { it % 2 == 0 }  // [2, 4, 6, 8, 10]
numbers.filterNot { it % 2 == 0 }  // [1, 3, 5, 7, 9]

// Remove nulls from a nullable list:
val mixed: List<Int?> = listOf(1, null, 3, null, 5)
val clean: List<Int>  = mixed.filterNotNull()  // [1, 3, 5]
```

---

# `map` — Transform Every Element

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

numbers.map { it * 2 }           // [2, 4, 6, 8, 10]

// mapNotNull — transform and drop nulls:
listOf("1", "abc", "3").mapNotNull { it.toIntOrNull() }
// [1, 3]

// mapIndexed — get the index too:
listOf("a", "b", "c").mapIndexed { i, s -> "$i: $s" }
// [0: a, 1: b, 2: c]
```

---

# `flatMap` — Transform and Flatten

```kotlin
val sentences = listOf("Hello World", "Kotlin is fun")

// map → nested list:
sentences.map { it.split(" ") }
// [[Hello, World], [Kotlin, is, fun]]

// flatMap → flat list:
sentences.flatMap { it.split(" ") }
// [Hello, World, Kotlin, is, fun]
```

`flatMap(f)` = `map(f).flatten()`

---

# `reduce` and `fold`

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)

// reduce — first element is the initial acc
numbers.reduce { acc, n -> acc + n }   // 15
numbers.reduce { acc, n -> acc * n }   // 120

// fold — explicit initial value, can change type
numbers.fold(0)  { acc, n -> acc + n }    // 15
numbers.fold("") { acc, n ->
    if (acc.isEmpty()) "$n" else "$acc, $n"
}  // "1, 2, 3, 4, 5"
```

Prefer `fold` — works on empty lists, more flexible.

---

# Sorting & Grouping

```kotlin
data class Employee(val name: String, val dept: String, val salary: Int)

employees.sortedBy           { it.salary }  // ascending
employees.sortedByDescending { it.salary }  // descending

// groupBy → Map<K, List<V>>
val byDept = employees.groupBy { it.dept }
byDept["Engineering"]?.map { it.name }

// partition → (List<T>, List<T>)
val (high, low) = employees.partition { it.salary >= 90_000 }

// associateBy → Map<K, V>
val byName = employees.associateBy { it.name }
byName["Alice"]?.salary
```

---

# Aggregation

```kotlin
val salaries = employees.map { it.salary }

salaries.sum()       // total
salaries.average()   // mean
salaries.min()       // lowest
salaries.max()       // highest

employees.minByOrNull { it.salary }?.name
employees.maxByOrNull { it.salary }?.name
employees.sumOf      { it.salary }
employees.count      { it.dept == "Engineering" }
```

---

# Sequences — Lazy Collections

**Eager (collections):** every op creates a new list.

```kotlin
(1..1_000_000)
    .filter { it % 2 == 0 }  // list of 500k
    .map    { it * it }       // list of 500k
    .take(5)                  // we only needed 5!
```

**Lazy (sequences):** only compute as needed.

```kotlin
(1..1_000_000).asSequence()
    .filter { it % 2 == 0 }  // no list yet
    .map    { it * it }       // no list yet
    .take(5)                  // stop after 5
    .toList()                 // [4, 16, 36, 64, 100]
```

Use `asSequence()` when chaining many ops on large collections.

---

# Putting It Together

```kotlin
fun topEarnersByDept(employees: List<Employee>): Map<String, String?> =
    employees
        .groupBy { it.dept }
        .mapValues { (_, members) ->
            members.maxByOrNull { it.salary }?.name
        }

// Result:
// {Engineering=Carol, Marketing=Grace}
```

One expression. No loops. Reads like English.

---

# Key Takeaways

- `listOf` = read-only; `mutableListOf` = mutable — separate types
- `filter { }` keeps matching elements
- `map { }` transforms every element
- `flatMap { }` transforms + flattens
- `fold(init) { acc, el -> }` — safe reduce with initial value
- `groupBy { }` → `Map<K, List<V>>`
- `sortedBy { }` / `partition { }` — non-mutating
- `asSequence()` → lazy; use for large chained pipelines

---

# What's Next — Episode 6

**Coroutines — Async Made Easy**

- Why coroutines? (vs threads)
- `suspend` functions
- `launch` and `async`/`await`
- `CoroutineScope` and `Dispatchers`
- Structured concurrency
- Error handling

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
