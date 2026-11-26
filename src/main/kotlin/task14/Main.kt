package task14

// Task 14 — a generic sealed result. `out` + Nothing lets one Fail fit every Outcome<T>.
sealed interface Outcome<out T> {
    data class Ok<T>(val value: T) : Outcome<T>
    data class Fail(val reason: String) : Outcome<Nothing>
}

fun parseQuantity(text: String): Outcome<Int> {
    val number = text.trim().toIntOrNull() ?: return Outcome.Fail("'$text' is not a whole number")
    if (number <= 0) return Outcome.Fail("The quantity must be positive")
    if (number > 100) return Outcome.Fail("We cannot sell more than 100 at once")
    return Outcome.Ok(number)
}

fun parsePrice(text: String): Outcome<Double> {
    val price = text.trim().toDoubleOrNull() ?: return Outcome.Fail("'$text' is not a price")
    if (price <= 0.0) return Outcome.Fail("The price must be positive")
    return Outcome.Ok(price)
}

fun parseEmail(text: String): Outcome<String> {
    val t = text.trim()
    return if ('@' in t) Outcome.Ok(t) else Outcome.Fail("'$text' is not an e-mail")
}

fun main() {
    // Cleaner than nested when: handle the first failure and return straight away.
    print("Quantity: ")
    val quantity = when (val r = parseQuantity(readln())) {
        is Outcome.Fail -> { println("Quantity error: ${r.reason}"); return }
        is Outcome.Ok -> r.value
    }
    print("Unit price: ")
    val price = when (val r = parsePrice(readln())) {
        is Outcome.Fail -> { println("Price error: ${r.reason}"); return }
        is Outcome.Ok -> r.value
    }
    print("E-mail: ")
    val email = when (val r = parseEmail(readln())) {
        is Outcome.Fail -> { println("E-mail error: ${r.reason}"); return }
        is Outcome.Ok -> r.value
    }
    println("Order: $quantity x $price = ${quantity * price}, confirmation sent to $email")
}
