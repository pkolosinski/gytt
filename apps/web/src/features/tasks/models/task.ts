import type { LocalDate } from '@/shared/lib/local-date.ts';

export const TASK_STATUSES = ['todo', 'inProgress', 'completed'] as const;

export type TaskStatus = (typeof TASK_STATUSES)[number];

export type TasksFromDate = { date: LocalDate } & Record<TaskStatus, TaskListItem[]>;

export type TaskListItem = {
  id: string;
  title: string;
  description?: string;
  /** The first day the Task is shown. */
  startedOn: LocalDate;
  /** The day the Task was completed; absent unless its status is `completed`. */
  completedOn?: LocalDate;
  /** The last version seen from the server; sent as the precondition for changes. */
  version: number;
  status: TaskStatus;
  steps?: TaskListStep[];
};

export type TaskListStep = {
  name: string;
  completed: boolean;
};

export type NewTask = {
  title: string;
  description?: string;
  status: TaskStatus;
  startedOn: LocalDate;
  steps?: TaskListStep[];
};

export type TaskPatch = Partial<Pick<TaskListItem, 'title' | 'description' | 'status' | 'steps'>>;
