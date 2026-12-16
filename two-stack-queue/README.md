# Queue with Two Stacks

A source version of the Java solution in Data Structures assignment 2, question 1. Enqueue pushes to the main stack. Dequeue transfers values to a helper stack, pops the oldest value, and returns the remaining values to the main stack. The example retains the assignment's O(1) enqueue and O(n) dequeue behavior.

```powershell
javac -d build/queue two-stack-queue/QueueWithTwoStacks.java
java -cp build/queue QueueWithTwoStacks
```

![The sample program dequeues 10, 20, and 30 in order](sample.png)

## Example trace

After pushing 10, 20 and 30, the main stack's top is 30. Moving those values to the helper stack puts 10 on top, so it is the first item removed. Moving the other values back restores the original representation, allowing the next operation to return 20. The same transfer also explains why one removal is linear in the current queue size.
