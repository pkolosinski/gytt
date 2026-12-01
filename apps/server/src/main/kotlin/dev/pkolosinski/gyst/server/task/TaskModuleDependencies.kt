package dev.pkolosinski.gyst.server.task

import com.couchbase.client.kotlin.Bucket
import com.github.f4b6a3.ulid.UlidCreator
import dev.pkolosinski.gyst.core.task.TaskFacade
import dev.pkolosinski.gyst.core.task.TaskId
import dev.pkolosinski.gyst.core.task.TaskWriteStore
import dev.pkolosinski.gyst.core.task.taskFacade
import dev.pkolosinski.gyst.server.shared.CouchbaseClient
import dev.pkolosinski.gyst.server.task.command.CouchbaseTaskWriteStore
import dev.pkolosinski.gyst.server.task.command.TASKS_COLLECTION
import dev.pkolosinski.gyst.server.task.query.CouchbaseTaskReadStore
import dev.pkolosinski.gyst.server.task.query.TaskReadStore

class TaskModuleDependencies(couchbase: Bucket) {
    val taskWriteStore: TaskWriteStore
    val taskReadStore: TaskReadStore
    val taskFacade: TaskFacade

    init {
        val idGenerator = {
            val ulid = UlidCreator.getUlid()
            TaskId(ulid.toString())
        }
        val couchbaseClient = CouchbaseClient(couchbase.collection(TASKS_COLLECTION))
        taskWriteStore = CouchbaseTaskWriteStore(couchbaseClient)
        taskReadStore = CouchbaseTaskReadStore(couchbase.defaultScope())
        taskFacade = taskFacade(taskWriteStore, idGenerator)
    }
}
