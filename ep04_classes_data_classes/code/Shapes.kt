sealed class Shape {
    data class Circle(val radius: Double) : Shape()
    data class Rectangle(val width: Double, val height: Double) : Shape()
    data class Triangle(val base: Double, val height: Double) : Shape()

    companion object {
        fun circle(radius: Double) = Circle(radius)
        fun rectangle(width: Double, height: Double) = Rectangle(width, height)
    }
}

fun Shape.area(): Double = when (this) {
    is Shape.Circle    -> Math.PI * radius * radius
    is Shape.Rectangle -> width * height
    is Shape.Triangle  -> 0.5 * base * height
}

fun Shape.describe(): String = when (this) {
    is Shape.Circle    -> "Circle(r=$radius)"
    is Shape.Rectangle -> "Rectangle(${width}x${height})"
    is Shape.Triangle  -> "Triangle(b=$base, h=$height)"
}

data class Point(val x: Int, val y: Int)

object AppConfig {
    val version = "1.0.0"
    val debug = false
}

fun main() {
    // Sealed class + exhaustive when
    val shapes = listOf(
        Shape.Circle(5.0),
        Shape.Rectangle(3.0, 4.0),
        Shape.Triangle(6.0, 8.0)
    )
    shapes.forEach { println("${it.describe()} → area = ${"%.2f".format(it.area())}") }

    println("---")

    // data class: copy and destructuring
    val p = Point(3, 4)
    println(p)                      // Point(x=3, y=4)
    println(p.copy(x = 10))        // Point(x=10, y=4)
    val (x, y) = p
    println("x=$x, y=$y")

    println("---")

    // companion object as factory
    val rect = Shape.rectangle(6.0, 8.0)
    println("${rect.describe()} area=${"%.2f".format(rect.area())}")

    println("---")

    // singleton
    println("App version: ${AppConfig.version}")
}
