data class Employee(
    val name: String,
    val department: String,
    val salary: Int,
    val yearsExperience: Int
)

fun analyzeTeam(employees: List<Employee>) {
    println("=== Team Analysis ===")
    println("Headcount: ${employees.size}")
    println("Avg salary: ${"%.0f".format(employees.map { it.salary }.average())}")

    println("\nBy department:")
    employees.groupBy { it.department }.forEach { (dept, members) ->
        val avg = members.map { it.salary }.average()
        println("  $dept: ${members.size} people, avg ${"%.0f".format(avg)}")
    }

    println("\nTop 3 earners:")
    employees
        .sortedByDescending { it.salary }
        .take(3)
        .forEach { println("  ${it.name} — ${it.department} — \$${it.salary}") }

    println("\nSenior engineers (5+ yrs):")
    employees
        .filter { it.department == "Engineering" && it.yearsExperience >= 5 }
        .sortedBy { it.name }
        .forEach { println("  ${it.name} (${it.yearsExperience} yrs)") }

    val (high, low) = employees.partition { it.salary >= 90_000 }
    println("\nHigh earners (>=90k): ${high.map { it.name }}")
    println("Others: ${low.map { it.name }}")
}

fun sequenceDemo() {
    println("\n=== Sequence vs Collection ===")

    // Eager — creates intermediate lists
    val eagerResult = (1..1_000_000)
        .filter { it % 2 == 0 }
        .map { it * it }
        .take(5)
    println("Eager: $eagerResult")

    // Lazy — stops after finding 5
    val lazyResult = (1..1_000_000).asSequence()
        .filter { it % 2 == 0 }
        .map { it * it }
        .take(5)
        .toList()
    println("Lazy:  $lazyResult")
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
    sequenceDemo()

    // fold demo
    println("\n=== fold ===")
    val salaryTotal = team.fold(0) { acc, e -> acc + e.salary }
    println("Total salaries: $salaryTotal")

    val csv = team.map { it.name }.fold("") { acc, name ->
        if (acc.isEmpty()) name else "$acc, $name"
    }
    println("Names CSV: $csv")
}
