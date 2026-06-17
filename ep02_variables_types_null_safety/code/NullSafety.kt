data class Address(val street: String, val city: String?)
data class User(val name: String, val email: String?, val address: Address?)

fun describeUser(user: User?) {
    if (user == null) {
        println("No user provided.")
        return
    }

    println("Name: ${user.name}")

    val email = user.email ?: "no email on file"
    println("Email: $email")

    user.address?.city?.let { city ->
        println("City: $city")
    } ?: println("City: unknown")
}

fun demonstrateNullSafety() {
    var name: String? = "Alice"
    println(name?.length)   // 5

    name = null
    println(name?.length)   // null

    val display = name ?: "Anonymous"
    println(display)        // Anonymous

    val length = name?.length ?: 0
    println(length)         // 0
}

fun main() {
    demonstrateNullSafety()
    println("---")

    val alice = User(
        name = "Alice",
        email = "alice@example.com",
        address = Address("123 Main St", "Springfield")
    )
    val bob = User(
        name = "Bob",
        email = null,
        address = Address("456 Oak Ave", null)
    )

    describeUser(alice)
    println("---")
    describeUser(bob)
    println("---")
    describeUser(null)
}
