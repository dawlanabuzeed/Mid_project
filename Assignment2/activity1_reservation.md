Lanes: Dispatcher | Field Commander | ReservationController | TaskController

● Start
--- UC-18: Reserve Resource Package ---
1. [Dispatcher] Select Ready task, choose "Reserve Resources"
2. [TaskController] Verify task is still Ready
   ◇ [task not Ready] → [TaskController] Show "no longer Ready" → ◉
   ◇ [task Ready] → continue
3. [ReservationController] Find available resources for the package
   ◇ [an item has no available resource] → Show missing item → ◉
   ◇ [all items available] → continue
4. [Dispatcher] Select resource for each item + one Field Commander
5. [Dispatcher] Confirm reservation
6. [ReservationController] Lock selected resources and re-check availability
   ◇ [a resource was taken meanwhile] → Roll back, show conflict → ◉   ← RACE CONDITION
   ◇ [all still available] → continue
7. [ReservationController] Reserve resources and commit
8. [TaskController] Set task Active
   ▬ FORK
   9a. [ReservationController] Write audit log
   9b. [ReservationController] Push update to all workstations
   ▬ JOIN
   9½. [Field Commander] Carry out the task in the field

--- UC-30: Report Task Completion ---
10. [Field Commander] Select Active task and click "Report Completion"
11. [TaskController] Verify task is Active and user is its commander
    ◇ [task not Active or user not its commander] → Show rejection message → ◉
    ◇ [task Active and user is commander] → continue
12. [Field Commander] Confirm completion
    ◇ [task already cancelled] → [TaskController] Show "Task was already cancelled" and refresh screen → ◉
    ◇ [task not cancelled] → continue
13. [TaskController] Set task Completed and record time
14. [ReservationController] Release all task resources and commit
15. [TaskController] Promote dependent tasks with all prerequisites Completed to Ready
    ▬ FORK
    16a. [TaskController] Write audit log
    16b. [TaskController] Push update to all workstations
    ▬ JOIN
    ◉ End