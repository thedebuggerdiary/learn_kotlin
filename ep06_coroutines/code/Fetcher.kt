import kotlinx.coroutines.*

data class UserProfile(val id: Int, val name: String)
data class UserPosts(val userId: Int, val count: Int)
data class Dashboard(val profile: UserProfile, val posts: UserPosts)

suspend fun fetchProfile(id: Int): UserProfile {
    delay(300)
    return UserProfile(id, "User$id")
}

suspend fun fetchPosts(userId: Int): UserPosts {
    delay(200)
    return UserPosts(userId, (userId * 7) % 50)
}

suspend fun buildDashboard(userId: Int): Dashboard = coroutineScope {
    val profile = async { fetchProfile(userId) }
    val posts   = async { fetchPosts(userId) }
    Dashboard(profile.await(), posts.await())
}

fun main() = runBlocking {
    // 1. Basic launch demo
    println("=== launch demo ===")
    val job1 = launch { delay(500); println("Job 1 done") }
    val job2 = launch { delay(200); println("Job 2 done") }
    joinAll(job1, job2)

    // 2. async/await — sequential vs concurrent
    println("\n=== sequential vs concurrent ===")
    val startSeq = System.currentTimeMillis()
    val u1 = fetchProfile(1)
    val p1 = fetchPosts(1)
    println("Sequential: ${System.currentTimeMillis() - startSeq}ms — ${u1.name}, ${p1.count} posts")

    val startCon = System.currentTimeMillis()
    val dashboard = buildDashboard(2)
    println("Concurrent: ${System.currentTimeMillis() - startCon}ms — ${dashboard.profile.name}, ${dashboard.posts.count} posts")

    // 3. Fan-out: 5 users fetched concurrently
    println("\n=== fan-out: 5 users ===")
    val start = System.currentTimeMillis()
    val dashboards = (1..5).map { async { buildDashboard(it) } }.awaitAll()
    println("All 5 loaded in ${System.currentTimeMillis() - start}ms")
    dashboards.forEach { d ->
        println("  ${d.profile.name} — ${d.posts.count} posts")
    }

    // 4. Cancellation
    println("\n=== cancellation ===")
    val cancelJob = launch {
        repeat(20) { i ->
            println("  Processing $i")
            delay(100)
        }
    }
    delay(350)
    cancelJob.cancel()
    cancelJob.join()
    println("  Cancelled after ~3 iterations")

    // 5. Error handling
    println("\n=== error handling ===")
    val failing = async {
        delay(100)
        throw RuntimeException("Simulated failure")
    }
    try {
        failing.await()
    } catch (e: RuntimeException) {
        println("  Caught: ${e.message}")
    }
}
