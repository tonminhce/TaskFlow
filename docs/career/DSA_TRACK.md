# Data structures and algorithms track

Coding interviews test whether you can recognize a problem's pattern, choose a
data structure, write correct code under time pressure, and explain it. FlowEngine
already uses several of these structures for real. This track adds deliberate,
timed practice. Do it in your own practice repository or on a practice site, not
in FlowEngine's modules.

## How to practise

1. **Pattern first.** Work through the patterns below in order. Do 4–6 problems per pattern before moving on.
2. **Timebox.** 25 minutes for easy, 40 for medium. If stuck at the limit, read *one* hint, then finish.
3. **Talk aloud.** State the brute force, its complexity, then the improvement, as in an interview.
4. **Test by hand.** Trace a small example and an edge case before running anything.
5. **Spaced review.** Re-solve every problem you failed after 1, 7 and 30 days, from a blank file.
6. **Write in Java 25.** Know the standard library: `ArrayDeque`, `PriorityQueue`, `TreeMap`, `HashMap` iteration costs, `Collections`, `Arrays.sort` for primitives versus objects, records for small value types.

A widely used curated list such as the [NeetCode 150](https://neetcode.io/practice)
gives problems grouped by these patterns. Practise on [LeetCode](https://leetcode.com/) or a similar site.

## Patterns, and where FlowEngine uses them

| # | Pattern | Core ideas | Where it appears in FlowEngine |
| --- | --- | --- | --- |
| 1 | Arrays and hashing | Frequency maps, prefix sums, set membership | SPEC-002 T002 duplicate detection |
| 2 | Two pointers and sliding window | Shrinking windows, fixed windows | SPEC-012 T005 retry budgets and rate windows |
| 3 | Stack and monotonic stack | Matching, next-greater element | SPEC-002 T003 iterative DFS replaces recursion |
| 4 | Binary search | On sorted data and "on the answer" | SPEC-017 T004 finding the saturation knee |
| 5 | Linked lists | Pointer manipulation, cycle detection | SPEC-001 T015 Treiber stack nodes |
| 6 | Trees and BFS/DFS | Traversals, recursion versus iteration | SPEC-002 T004 descendants of a failed task |
| 7 | Heaps and priority queues | Top-k, merge k sorted, scheduling | SPEC-004 T006 priority admission; SPEC-016 T005 timers |
| 8 | Graphs | BFS, DFS, topological sort, cycle detection, union-find | SPEC-002 T003 Kahn's algorithm |
| 9 | Intervals | Merge, insert, overlap, sweep line | SPEC-013 data intervals and backfill gaps |
| 10 | Backtracking | Subsets, permutations, pruning | (interview-only) |
| 11 | Dynamic programming | 1-D, 2-D, knapsack, LIS, edit distance | (interview-only) |
| 12 | Greedy | Interval scheduling, jump game | SPEC-009 T004 candidate selection under pool limits |
| 13 | Tries and string algorithms | Prefix trees | SPEC-013 T006 restricted cron parsing |
| 14 | Design problems | LRU and LFU cache, rate limiter, hit counter | SPEC-018 T003 caching; SPEC-012 T005 limiter |
| 15 | Concurrency problems | Bounded blocking queue, print in order, dining philosophers | SPEC-001 throughout |

The FlowEngine column is your advantage: when an interviewer asks for a
topological sort or a bounded blocking queue, you can explain one you built,
tested and measured.

## Complexity you must state without thinking

- Big-O of every operation on `ArrayList`, `ArrayDeque`, `LinkedList`, `HashMap`, `TreeMap`, `PriorityQueue`.
- Sorting O(n log n), heap construction O(n), BFS and DFS O(V + E), union-find nearly O(1) amortized.
- Space cost of recursion depth (SPEC-002 T003 showed you the stack limit).

## Milestones

| Milestone | Target |
| --- | --- |
| After FlowEngine Part I | Patterns 1–8, about 50 problems, easy problems in under 20 minutes |
| After Part III | All patterns, about 120 problems, mediums in under 40 minutes with clean code |
| Before applying | Two timed mock sessions per week, with a mentor or a peer |

## Reading

*Algorithms* (Sedgewick and Wayne) for structures; *Cracking the Coding Interview*
(McDowell) for the interview format; Steven Skiena, *The Algorithm Design Manual*,
for recognizing problem types.
