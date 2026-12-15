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
