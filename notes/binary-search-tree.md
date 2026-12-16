# Validating a binary search tree

Based on the bound-checking pseudocode in assignment 3, question 2. Each recursive call carries the allowable interval inherited from every ancestor.

```text
isBst(node, lower, upper):
    if node is empty: return true
    if node.key <= lower or node.key >= upper: return false
    return isBst(node.left, lower, node.key)
       and isBst(node.right, node.key, upper)
```

Start with unbounded limits. The open interval rejects duplicate keys and avoids adding or subtracting one at the ends of an integer type. Visiting each node takes O(n) time and the recursive call stack takes O(h) space for tree height h.

## Why inherited bounds matter

Suppose 10 has a left child 5 and that 5 has a right child 12. The edge from 5 to 12 is locally in the right direction. The check still rejects 12 because it appears in the subtree of 10 that must have keys strictly below 10.
