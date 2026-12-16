# Queue with Two Stacks

A source version of the Java solution in Data Structures assignment 2, question 1. Enqueue pushes to the main stack. Dequeue transfers values to a helper stack, pops the oldest value, and returns the remaining values to the main stack. The example retains the assignment's O(1) enqueue and O(n) dequeue behavior.

```powershell
javac -d build/queue two-stack-queue/QueueWithTwoStacks.java
java -cp build/queue QueueWithTwoStacks
```

![The sample program dequeues 10, 20, and 30 in order](sample.png)

## Example trace

The built-in run first enqueues 10 and 20. The first removal transfers both values to the helper, pops 10 and restores 20 to the main stack. The run then enqueues 30 and removes the remaining values in FIFO order, returning 20 and 30. [The implementation](QueueWithTwoStacks.java) transfers the remaining queue on every removal and throws `NoSuchElementException` if the queue is already empty.

![The first removal reverses the main stack into the helper so that 10 can be popped before 20](transfer-trace.png)
