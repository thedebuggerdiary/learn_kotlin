// Extension functions
fun String.isPalindrome(): Boolean = this == this.reversed()

fun String.titleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }

fun Int.factorial(): Long {
    var result = 1L
    for (i in 2..this) result *= i
    return result
}

// Higher-order function
fun applyTwice(value: Int, operation: (Int) -> Int): Int =
    operation(operation(value))

fun processNames(names: List<String>, transform: (String) -> String): List<String> =
    names.map(transform)

fun main() {
    // Default parameters and named arguments
    fun greet(name: String, greeting: String = "Hello", suffix: String = "!") =
        println("$greeting, $name$suffix")

    greet("Alice")
    greet("Bob", greeting = "Hi")
    greet(name = "Carol", greeting = "Bonjour", suffix = ".")

    println("---")

    // Lambdas on collections
    val numbers = listOf(1, 2, 3, 4, 5, 6)
    println("Evens: ${numbers.filter { it % 2 == 0 }}")
    println("Doubled: ${numbers.map { it * 2 }}")
    println("First > 3: ${numbers.find { it > 3 }}")
    println("Count even: ${numbers.count { it % 2 == 0 }}")

    println("---")

    // Higher-order function
    println("applyTwice(3) { it * 2 } = ${applyTwice(3) { it * 2 }}")

    println("---")

    // Extension functions
    println("racecar isPalindrome: ${"racecar".isPalindrome()}")
    println("5! = ${5.factorial()}")

    println("---")

    // processNames with trailing lambda
    val names = listOf("ALICE SMITH", "bob jones", "CAROL BAKER")
    println(processNames(names) { it.titleCase() })
}
