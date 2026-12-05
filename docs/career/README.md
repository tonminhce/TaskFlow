# Career track — turning FlowEngine into software engineer skills

FlowEngine builds deep engineering skill. Hiring processes also test skills a
project does not exercise on its own. This track covers four of them, added on
2026-12-05 at the maintainer's request.

| Skill | Where it lives | Why there |
| --- | --- | --- |
| Data structures and algorithms (coding interviews) | [DSA track](DSA_TRACK.md) | Interview practice, not a product feature. Linked to FlowEngine wherever the same structure appears for real. |
| System design interviews | [System design track](SYSTEM_DESIGN_TRACK.md) | Interview practice. Each prompt unlocks after the FlowEngine feature that taught its core. |
| Shipping: CI/CD, containers, deployment, code review | [SPEC-019 Delivery Engineering](../../specs/019-delivery-engineering/spec.md) | Real project work, activated with anchor features ([ADR 0010](../adr/0010-cross-cutting-tracks.md)). |
| Security basics: authentication, secrets, OWASP | [SPEC-020 Security Fundamentals](../../specs/020-security-fundamentals/spec.md) | Real project work, activated with anchor features. |

## Weekly rhythm (suggested)

| Activity | Time | Notes |
| --- | --- | --- |
| FlowEngine tasks | Most of your time | The core. Follow the [engineering loop](../learning/ENGINEERING_LOOP.md). |
| Algorithm practice | 3–4 problems, about 3 hours | Timed, explained aloud. See the DSA track. |
| System design | One 45-minute mock every two weeks, from the Part III milestone onward | Use the FlowEngine feature you just finished as material. |
| Story bank | 15 minutes after each task | One entry per reproduction you fixed. See below. |

Adjust the ratio to your target: product companies weight algorithms and
system design rounds heavily, while infrastructure teams weight depth like FlowEngine's.

## Story bank: your behavioral interview material

After every task, add one entry to a private notes file:

- **Situation** What were you building? (for example the SPEC-011 worker protocol)
- **Problem** What did you reproduce? (a paused worker overwrote a newer result)
- **Action** What did you investigate and decide, and which alternatives did you reject?
- **Result** What evidence showed it worked? What would you do differently?

After the first three Parts, you will have dozens of specific, true stories,
which is what behavioral rounds reward.

## Portfolio

- Keep `README.md` describing what FlowEngine does and what you learned, with links to your best design notes and ADRs.
- One short design note or blog post per Part, explaining a failure you reproduced and how you fixed it.
- The CI badge from SPEC-019 T001 and the threat model from SPEC-020 T007 are visible evidence of professional practice.

## Mentor rules still apply

The mentor gives hints, reviews solutions and runs mock interviews. It does not
write your solutions ([AGENTS.md](../../AGENTS.md)).
