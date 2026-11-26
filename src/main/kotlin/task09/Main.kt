package task09

enum class Severity { MINOR, MAJOR, CRITICAL, BLOCKER }

sealed class Incident(val severity: Severity) {
    class FileProblem(val fileName: String) : Incident(Severity.MAJOR)
    class DatabaseDown(val database: String) : Incident(Severity.CRITICAL)
    class SlowPage(val url: String) : Incident(Severity.MINOR)
    object Crash : Incident(Severity.CRITICAL)
    class OutOfMemory : Incident(Severity.BLOCKER)
}

fun describe(incident: Incident): String = when (incident) {
    is Incident.FileProblem -> "File ${incident.fileName} cannot be read"
    is Incident.DatabaseDown -> "Database ${incident.database} is down"
    is Incident.SlowPage -> "Page ${incident.url} is slow"
    Incident.Crash -> "The application crashed"
    is Incident.OutOfMemory -> "The app ran out of memory"
}

fun main() {
    val log = mutableListOf<Incident>()
    println("Report: file NAME, db NAME, slow URL, crash, oom, or end")
    while (true) {
        print("> ")
        val parts = readln().trim().split(" ", limit = 2)
        val argument = parts.getOrElse(1) { "" }
        when (parts[0]) {
            "file" -> log.add(Incident.FileProblem(argument))
            "db" -> log.add(Incident.DatabaseDown(argument))
            "slow" -> log.add(Incident.SlowPage(argument))
            "crash" -> log.add(Incident.Crash)
            "oom" -> log.add(Incident.OutOfMemory())
            "end" -> break
            else -> println("Unknown report")
        }
    }
    // Sorted by severity (enums are Comparable by ordinal), most severe first.
    for (incident in log.sortedByDescending { it.severity }) {
        println("[${incident.severity}] ${describe(incident)}")
        if (incident.severity >= Severity.CRITICAL) println("  ALERT")
    }
    val critical = log.count { it.severity == Severity.CRITICAL }
    println("Critical incidents: $critical of ${log.size}")

    val dbs = log.filterIsInstance<Incident.DatabaseDown>()
    if (dbs.size >= 2) {
        println("same incident object?  ${dbs[0] === dbs[1]}")          // false: two instances
        println("same severity object?  ${dbs[0].severity === dbs[1].severity}") // true: one enum constant
    }
}
