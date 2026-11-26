package task12

// Task 12 — a sealed hierarchy spread over several files in ONE package/module.
sealed interface AppError {
    val text: String
}

sealed class IoError(override val text: String) : AppError {
    class FileMissing(val path: String) : IoError("File not found: $path")
    class NoPermission(val path: String) : IoError("No permission for $path")
}

object Timeout : AppError {
    override val text = "The operation timed out"
}

// open (not sealed): anyone who can see it may extend it, even in another package.
open class CustomError(override val text: String) : AppError
