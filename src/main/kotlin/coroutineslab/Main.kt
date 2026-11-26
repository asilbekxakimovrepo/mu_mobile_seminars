@file:OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)

package coroutineslab

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

fun task1() = runBlocking {
    launch {
        delay(200)
        println("A done")
    }
    launch {
        delay(100)
        println("B done")
    }
    println("Start")
}

private var fetchAttempts = 0

suspend fun fetchName(): String? {
    delay(100)
    fetchAttempts++
    return if (fetchAttempts > 2) "Ada" else null
}

fun showUser(n: Int) = runBlocking {
    fetchAttempts = 0
    var name: String? = null
    for (k in 1..n) {
        name = fetchName()
        if (name != null) {
            println("User: $name")
            break
        }
        println("try $k failed")
    }
    if (name == null) println("Server is down, show cached user")
}

fun task3() = runBlocking {
    val job = launch {
        try {
            for (i in 0..4) {
                println("tick $i")
                delay(100)
            }
        } finally {
            println("cleanup")
        }
    }
    delay(250)
    job.cancelAndJoin()
    println("isCancelled=${job.isCancelled}")
}

suspend fun loadName(): String {
    delay(100)
    return "Ada"
}

suspend fun loadAge(): Int {
    delay(100)
    return 30
}

fun task4() = runBlocking {
    val concurrent = measureTimeMillis {
        val name = async { loadName() }
        val age = async { loadAge() }
        println("${name.await()} is ${age.await()}")
    }
    println("concurrent: $concurrent ms")

    val sequential = measureTimeMillis {
        val name = loadName()
        val age = loadAge()
        println("$name is $age")
    }
    println("sequential: $sequential ms")
}

fun task5() = runBlocking {
    launch(Dispatchers.Default) { println("Default: ${Thread.currentThread().name}") }.join()
    launch(Dispatchers.IO) { println("IO: ${Thread.currentThread().name}") }.join()
    launch(Dispatchers.Unconfined) { println("Unconfined: ${Thread.currentThread().name}") }.join()

    val myThread = newSingleThreadContext("MyThread")
    launch(myThread) {
        println("single before delay: ${Thread.currentThread().name}")
        delay(50)
        println("single after delay: ${Thread.currentThread().name}")
    }.join()
    myThread.close()

    launch { println("inherited: ${Thread.currentThread().name}") }.join()
}

fun main() {
    println("== Task 1 ==")
    task1()
    println("== Task 2 (n=3) ==")
    showUser(3)
    println("== Task 2 (n=2) ==")
    showUser(2)
    println("== Task 3 ==")
    task3()
    println("== Task 4 ==")
    task4()
    println("== Task 5 ==")
    task5()
}
