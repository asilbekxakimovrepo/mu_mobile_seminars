# Seminar 12 — Coroutines, Part A (10 theory answers)

**Q1. newSingleThreadContext vs Dispatchers.Unconfined.**
`newSingleThreadContext("X")` creates one dedicated thread; every coroutine on it runs on that same thread before and after `delay()`. `Dispatchers.Unconfined` is not bound to any thread: a coroutine starts on the caller's thread, and after the first suspension (e.g. `delay()`) it resumes on whatever thread the suspending function used.
```kotlin
val ctx = newSingleThreadContext("X")
launch(ctx) { println(Thread.currentThread().name); delay(10); println(Thread.currentThread().name) } // X, X
launch(Dispatchers.Unconfined) { println(Thread.currentThread().name); delay(10); println(Thread.currentThread().name) } // main, kotlinx.coroutines thread
ctx.close()
```
A single-thread context holds a real thread, so you must call `close()` when finished or the thread leaks.

**Q2. async vs launch.**
`launch` returns a `Job` and is fire-and-forget (no result); you wait for it with `join()`. `async` returns a `Deferred<T>` and produces a value; you read it with `await()`. Use `launch` for work with side effects, `async` for work that returns something you need.

**Q3. What is a coroutine? suspend vs block.**
A coroutine is a light-weight unit of work that can suspend and resume without blocking a thread; thousands can run on a few threads. Suspending frees the thread to do other work; blocking holds the thread idle.
```kotlin
runBlocking {
    launch { delay(100); println("A") }   // suspends, thread is free
    launch { delay(100); println("B") }   // runs during A's delay -> both ~100ms
}
```
With `Thread.sleep(100)` instead of `delay`, the one thread is held, so the two run one after another (~200ms).

**Q4. What does suspend do?**
It marks a function that can pause and resume. It does **not** create a thread. A suspend function can only be called from another suspend function or from a coroutine builder. The compiler adds a hidden `Continuation` parameter that stores where to resume.

**Q5. Concurrency vs parallelism.**
Concurrency = many tasks make progress by interleaving (can be on one thread). Parallelism = tasks literally run at the same instant on several cores. Coroutines give concurrency on a single thread; true parallelism needs multiple cores (e.g. `Dispatchers.Default`).

**Q6. Structured concurrency.**
Coroutines form a parent–child tree inside a scope. A parent does not complete until all its children complete. If the parent is cancelled, all children are cancelled; if a child fails, it cancels its siblings and the parent (unless a SupervisorJob is used). This prevents leaked or orphaned coroutines.

**Q7. launch / async / runBlocking / withContext / coroutineScope.**
- `launch` → `Job`, does not block.
- `async` → `Deferred<T>`, does not block.
- `runBlocking` → blocks the current thread until done (bridge to non-coroutine code / `main`/tests).
- `withContext(ctx)` → suspends, switches context, returns a value.
- `coroutineScope` → suspends, groups children, returns a value.
Only `runBlocking` blocks a thread. Never use it on the Android UI thread — it freezes the UI and causes ANRs.

**Q8. CoroutineScope vs CoroutineContext.**
A `CoroutineScope` defines **when** coroutines live (their lifetime, e.g. `viewModelScope`). A `CoroutineContext` defines **where/how** they run (dispatcher, Job, name). If no dispatcher is specified, a coroutine inherits the dispatcher of its parent scope (for `runBlocking` that is its own event loop).

**Q9. Dispatchers.Default / IO / Main.**
- `Default`: CPU-bound work (sorting, parsing). Avoid blocking I/O on it.
- `IO`: blocking I/O (network, disk, database). Avoid heavy CPU math on it.
- `Main`: UI updates on Android. Avoid long/blocking work on it.

**Q10. viewModelScope.launch { withContext(Dispatchers.IO) { ... } }.**
`viewModelScope.launch` starts a coroutine on the Main dispatcher (tied to the ViewModel's life). `withContext(Dispatchers.IO)` switches the inside block to an IO thread for the blocking work, then returns to Main. When the ViewModel is cleared, `viewModelScope` is cancelled, so the coroutine (and the IO block) are cancelled automatically — no leak.
