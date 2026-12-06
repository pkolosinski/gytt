package dev.pkolosinski.gyst.core.task

import arrow.core.Some
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.time.Instant
import java.time.LocalDate

class TasksSpec : ShouldSpec({
    val now = Instant.parse("2024-01-01T00:00:00Z")
    var nextId = 0
    val store = TestTaskWriteStore(InMemoryTaskWriteStore())
    val facade = taskFacade(
        store,
        idGenerator = { TaskId("task-${++nextId}") },
    )

    suspend fun create(details: TaskDetails = aTaskDetails()): TaskCommandResult =
        facade.create(details, now).shouldBeRight()

    beforeEach {
        store.cleanUp()
        nextId = 0
    }

    context("create") {
        should("store a new task at version 1 and report its identity") {
            val input = aTaskDetails()

            val written = facade.create(input, now).shouldBeRight()

            written shouldBe TaskCommandResult(TaskId("task-1"), 1L)
            store.stored(written.id) shouldBe Task(written.id, input, now, 1L)
        }

        should("report Unexpected when the generated ID is already used") {
            val first = create(aTaskDetails(title = "first"))
            nextId = 0

            facade.create(aTaskDetails(title = "second"), now).shouldBeLeft()
                .shouldBeInstanceOf<TaskDomainError.Unexpected>()

            store.stored(first.id)?.details?.title shouldBe "first"
        }
    }

    context("update") {
        should("replace task details and increment the version") {
            val created = create(aTaskDetails(title = "original"))
            val updatedDetails = aTaskDetails(
                title = "updated",
                status = TaskStatus.COMPLETED,
                startedOn = LocalDate.of(2024, 1, 2),
                completedOn = LocalDate.of(2024, 1, 3),
            )

            val written = facade.update(created.id, created.version, updatedDetails).shouldBeRight()

            written shouldBe TaskCommandResult(created.id, created.version + 1)
            store.stored(created.id) shouldBe Task(created.id, updatedDetails, now, 2L)
        }

        should("return NotFound for a missing task") {
            val missingId = TaskId("missing")

            facade.update(missingId, 1L, aTaskDetails())
                .shouldBeLeft(TaskDomainError.NotFound(missingId))
        }

        should("reject a stale version without changing the task") {
            val created = create()
            facade.update(created.id, created.version, aTaskDetails(title = "current"))
                .shouldBeRight()

            facade.update(created.id, created.version, aTaskDetails(title = "stale"))
                .shouldBeLeft(TaskDomainError.VersionMismatch(created.id))

            store.stored(created.id)?.details?.title shouldBe "current"
        }

        should("reject a concurrent write even when it did not increment the task version") {
            // given a task
            val created = create()

            // and a concurrent write that keeps the version but changes the stored task
            val concurrentTask = store.stored(created.id)!!.let {
                it.copy(details = it.details.copy(title = "concurrent"))
            }
            store.beforeWrite = {
                store.beforeWrite = {}
                val snapshot = store.findForUpdate(created.id).shouldBeRight()
                store.replace(snapshot, concurrentTask).shouldBeRight()
            }

            // when
            val result = facade.update(created.id, created.version, aTaskDetails(title = "lost"))

            // then
            result.shouldBeLeft(TaskDomainError.VersionMismatch(created.id))
            store.stored(created.id) shouldBe concurrentTask
        }

        should("return NotFound for an archived task") {
            val created = create()
            val archived = facade.archive(created.id, created.version).shouldBeRight()

            facade.update(created.id, archived.version, aTaskDetails())
                .shouldBeLeft(TaskDomainError.NotFound(created.id))
        }

        should("prefer NotFound over VersionMismatch for an archived task") {
            val created = create()
            facade.archive(created.id, created.version).shouldBeRight()

            facade.update(created.id, created.version, aTaskDetails())
                .shouldBeLeft(TaskDomainError.NotFound(created.id))
        }

        should("return NotFound when the task disappears before the write") {
            val created = create()
            store.beforeWrite = { store.cleanUp() }

            facade.update(created.id, created.version, aTaskDetails(title = "unsaved"))
                .shouldBeLeft(TaskDomainError.NotFound(created.id))

            store.storedCount() shouldBe 0
        }
    }

    context("patch") {
        should("change supplied fields and preserve omitted fields") {
            val originalDetails = aTaskDetails(
                title = "original",
                description = "keep this",
                status = TaskStatus.TODO,
                steps = listOf(TaskStep("existing", completed = false)),
                startedOn = LocalDate.of(2024, 1, 1),
            )
            val created = create(originalDetails)
            val updatedSteps = listOf(TaskStep("updated", completed = true))

            val written = facade.patch(
                created.id,
                created.version,
                TaskPatch(
                    title = Some("patched"),
                    status = Some(TaskStatus.IN_PROGRESS),
                    steps = Some(updatedSteps),
                ),
            ).shouldBeRight()

            written shouldBe TaskCommandResult(created.id, created.version + 1)
            store.stored(created.id) shouldBe Task(
                created.id,
                originalDetails.copy(
                    title = "patched",
                    status = TaskStatus.IN_PROGRESS,
                    steps = updatedSteps,
                ),
                now,
                2L,
            )
        }

        should("change the start and completion days") {
            val created = create(aTaskDetails(startedOn = LocalDate.of(2024, 1, 1)))

            facade.patch(
                created.id,
                created.version,
                TaskPatch(
                    status = Some(TaskStatus.COMPLETED),
                    startedOn = Some(LocalDate.of(2024, 1, 2)),
                    completedOn = Some(LocalDate.of(2024, 1, 5)),
                ),
            ).shouldBeRight()

            store.stored(created.id)?.details?.let {
                it.startedOn shouldBe LocalDate.of(2024, 1, 2)
                it.completedOn shouldBe LocalDate.of(2024, 1, 5)
            }
        }

        should("clear description when the patch explicitly supplies null") {
            val originalDetails = aTaskDetails(description = "to be cleared")
            val created = create(originalDetails)

            facade.patch(created.id, created.version, TaskPatch(description = Some(null)))
                .shouldBeRight()

            store.stored(created.id)?.details shouldBe originalDetails.copy(description = null)
        }

        should("return NotFound for an archived task") {
            val created = create()
            val archived = facade.archive(created.id, created.version).shouldBeRight()

            facade.patch(created.id, archived.version, TaskPatch(title = Some("patched")))
                .shouldBeLeft(TaskDomainError.NotFound(created.id))
        }

        should("reject a stale version without changing the task") {
            val created = create()
            facade.patch(created.id, created.version, TaskPatch(title = Some("current")))
                .shouldBeRight()

            facade.patch(created.id, created.version, TaskPatch(title = Some("stale")))
                .shouldBeLeft(TaskDomainError.VersionMismatch(created.id))

            store.stored(created.id)?.details?.title shouldBe "current"
        }

        should("ignore an empty patch, keep the version, and write nothing") {
            val created = create()
            store.beforeWrite = { error("must not write") }

            facade.patch(created.id, created.version, TaskPatch()).shouldBeRight(created)

            store.stored(created.id)?.version shouldBe created.version
        }

        should("reject an empty patch with a stale version") {
            val created = create()
            facade.patch(created.id, created.version, TaskPatch(title = Some("current")))
                .shouldBeRight()

            facade.patch(created.id, created.version, TaskPatch())
                .shouldBeLeft(TaskDomainError.VersionMismatch(created.id))
        }
    }

    context("archive") {
        should("archive the task and increment the version") {
            val created = create()

            val written = facade.archive(created.id, created.version).shouldBeRight()

            written shouldBe TaskCommandResult(created.id, created.version + 1)
            store.stored(created.id)?.details shouldBe
                aTaskDetails().copy(status = TaskStatus.ARCHIVED)
        }

        should("return NotFound for a missing task") {
            val missingId = TaskId("missing")

            facade.archive(missingId, 1L).shouldBeLeft(TaskDomainError.NotFound(missingId))
        }

        should("return NotFound for an already archived task") {
            val created = create()
            val archived = facade.archive(created.id, created.version).shouldBeRight()

            facade.archive(created.id, archived.version)
                .shouldBeLeft(TaskDomainError.NotFound(created.id))
        }

        should("reject a stale version without archiving the task") {
            val created = create()
            facade.update(created.id, created.version, aTaskDetails(title = "current"))
                .shouldBeRight()

            facade.archive(created.id, created.version)
                .shouldBeLeft(TaskDomainError.VersionMismatch(created.id))

            store.stored(created.id)?.details?.status shouldBe TaskStatus.TODO
        }
    }

    context("storage failures") {
        should("report StorageUnavailable when creating fails") {
            store.ioFail = true

            facade.create(aTaskDetails(), now).shouldBeLeft()
                .shouldBeInstanceOf<TaskDomainError.StorageUnavailable>()
        }

        should("report StorageUnavailable when reading a task for update fails") {
            val created = create()
            store.ioFail = true

            facade.update(created.id, created.version, aTaskDetails()).shouldBeLeft()
                .shouldBeInstanceOf<TaskDomainError.StorageUnavailable>()
        }

        should("report StorageUnavailable when writing an update fails and keep the task") {
            // given a task
            val created = create()

            // and a store that fails on write
            store.beforeWrite = { store.ioFail = true }

            // when
            val result = facade.update(created.id, created.version, aTaskDetails(title = "unsaved"))

            // then
            result.shouldBeLeft().shouldBeInstanceOf<TaskDomainError.StorageUnavailable>()
            store.ioFail = false
            store.stored(created.id)?.details?.title shouldBe "title"
        }
    }
})
