import type { TaskPatch as ApiTaskPatch, Problem } from '@/shared/generated/api/gystApi.schemas.ts';
import { createTask, deleteTask, listTasks, updateTask } from '@/shared/generated/api/tasks.ts';
import { todayLocalDate, type LocalDate } from '@/shared/lib/local-date.ts';
import type { NewTask, TaskListItem, TaskPatch, TaskStatus } from '../models/task.ts';

/** The Tasks operations used by the UI. */
export type TasksApi = {
  listTasks(from: LocalDate, to: LocalDate): Promise<TaskListItem[]>;
  createTask(task: NewTask): Promise<void>;
  /** Resolves with the Task's new version, which the next change to it must send. */
  updateTask(id: string, version: number, patch: TaskPatch): Promise<number>;
  deleteTask(id: string, version: number): Promise<void>;
};

/** A Task request the server did not accept. A `412` means the Task changed since it was loaded. */
export class TasksApiError extends Error {
  readonly status: number;

  constructor(status: number, problem?: Problem) {
    super(problem?.title ?? `Tasks request failed with status ${status}`);
    this.name = 'TasksApiError';
    this.status = status;
  }
}

const ifMatch = (version: number): RequestInit => ({ headers: { 'If-Match': `"${version}"` } });

const versionOf = (headers: Headers): number => {
  const version = Number(headers.get('ETag')?.match(/^"(\d+)"$/)?.[1]);
  if (!Number.isSafeInteger(version)) {
    throw new TasksApiError(204);
  }
  return version;
};

/** A Task is completed today; leaving `completed` clears the day. */
const completedOn = (status: TaskStatus) => (status === 'completed' ? todayLocalDate() : undefined);

/**
 * An explicitly cleared description is sent as `null`; an omitted one stays unchanged. Changing
 * the status also sets or clears the completion day.
 */
const toApiPatch = (patch: TaskPatch): ApiTaskPatch => ({
  ...patch,
  ...('description' in patch && { description: patch.description ?? null }),
  ...(patch.status !== undefined && { completedOn: completedOn(patch.status) ?? null }),
});

/** The Tasks API backed by the GYST server. */
export const tasksApi: TasksApi = {
  async listTasks(from, to) {
    const res = await listTasks({ from, to });
    if (res.status !== 200) {
      throw new TasksApiError(res.status, res.data);
    }
    return res.data;
  },
  async createTask(task) {
    const res = await createTask({ ...task, completedOn: completedOn(task.status) });
    if (res.status !== 201) {
      throw new TasksApiError(res.status, res.data);
    }
  },
  async updateTask(id, version, patch) {
    const res = await updateTask(id, toApiPatch(patch), ifMatch(version));
    if (res.status !== 204) {
      throw new TasksApiError(res.status, res.data);
    }
    return versionOf(res.headers);
  },
  async deleteTask(id, version) {
    const res = await deleteTask(id, ifMatch(version));
    if (res.status !== 204) {
      throw new TasksApiError(res.status, res.data);
    }
  },
};
