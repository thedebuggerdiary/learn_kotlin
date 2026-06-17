fun main(args: Array<String>) {
    // Basic hello world
    println("Hello, World!")

    // String templates: $variable and ${expression}
    val name = if (args.isNotEmpty()) args[0] else "World"
    println("Hello, $name!")
    println("Name has ${name.length} characters")
    println("Uppercase: ${name.uppercase()}")

    // Range and collection — sneak peek at Episode 5
    val squares = (1..5).map { it * it }
    println("Squares 1–5: $squares")
}
