# Direct dependency and branch contract — SPEC-004

A rule reads only the final dispositions of direct upstream Task Instances of the same run. A retrying task is unsettled even if one of its Execution Attempts has already failed or timed out. A trigger outcome proves logical readiness; resource admission and run life still control body start.

| Rule | Ready | Waiting | Impossible |
| --- | --- | --- | --- |
| All-success (default) | Every direct parent is successful. | At least one unsettled parent and all settled parents successful. | Any direct parent is terminal with a non-success disposition. |
| All-done | All direct parents are terminal with any disposition. | Any direct parent unsettled. | No impossible direct-parent combination within an open run. |
| One-success | A direct parent succeeds. | No success yet and an unsettled parent remains. | All parents terminal with zero successes. |
| One-failed | A direct parent has final failure after retry policy, including exhausted timeout. | No final failure yet and an unsettled parent remains. | All parents terminal with no final failure. An upstream-blocked or cancelled parent alone supplies no witness. |
| No-failure and at-least-one-success | All direct parents terminal, each successful or intentionally skipped, and at least one successful. | A parent remains unsettled and all known parent dispositions are successful or intentionally skipped. | Any final failure, upstream-blocked or cancelled parent, or all parents settle skipped. |

Roots are logically ready for an open run without consuming parent evidence. A task whose policy has become impossible settles as upstream-blocked (with evidence). This remains distinct from explicit branch skip. Unselected declared branch entries settle skipped after the owning branch's successful decision. Initial branch entries are exclusive to that decision for activation. Shared downstream work is governed by its own trigger policy. Failed branch evaluation follows failure rules, and a duplicate branch result cannot reconsider which entries were selected.

The maintainer chooses how to express declared branch options and trigger metadata compatibly with the earlier definition format. These are FlowEngine choices. For comparison, Airflow documents related trigger terminology and cautions about run aggregation at leaves. [Airflow trigger rules](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dags.html#trigger-rules) · [Airflow Dag Runs](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/dag-run.html).
