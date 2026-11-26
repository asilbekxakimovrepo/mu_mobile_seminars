package task01

enum class OrderStatus { NEW, PAID, SHIPPED, DELIVERED, CANCELLED }

fun main() {
    println("Statuses: ${OrderStatus.entries.joinToString()}")
    print("Current status of your order: ")
    val text = readln().trim().uppercase()   // uppercase() so "paid" matches PAID
    val status = try {
        OrderStatus.valueOf(text)
    } catch (e: IllegalArgumentException) {
        println("'$text' is not a status. Valid: ${OrderStatus.entries.map { it.name }}")
        return
    }
    println("You entered ${status.name}: step ${status.ordinal + 1} of ${OrderStatus.entries.size}")
    val next = OrderStatus.entries.getOrNull(status.ordinal + 1)
    println(if (next == null) "This is the last step." else "Next step: $next")
    // enum constants are singletons: the two references are the same object.
    println(OrderStatus.PAID === OrderStatus.valueOf("PAID"))
}
