# Linked Deque

A C99 job queue with insertion and removal at both ends. The deque uses a doubly linked list. Keeping both ends and a direction flag makes insertion, removal, and reversal constant-time.

## Problem and solution

Support insertion and removal at either end and reverse the logical queue without visiting every node. Store links in both directions, maintain head and tail references, and use one direction flag to map logical front and back to physical endpoints. For example, reversing the order `10, 20, 30` lets the next front removal return `30` while all internal node links retain their physical order.

## Build and run

From the repository root on Windows with a C compiler and CMake 3.16 or later:

```powershell
cmake -S linked-deque -B build/deque
cmake --build build/deque
```

Pipe [example.txt](example.txt) into the executable. For a direct GCC build from the repository root:

```powershell
gcc -std=c99 linked-deque/main.c -o linked-deque.exe
Get-Content linked-deque/example.txt | .\linked-deque.exe
```

The first line gives the number of commands. Use `t <value>` to push at the front, `p <value>` to push at the back, `f` and `b` to remove from the respective ends, and `r` to reverse their ordering.

![Verified output after reversing and emptying the deque](sample.png)
