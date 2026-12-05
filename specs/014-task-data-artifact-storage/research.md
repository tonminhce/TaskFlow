# Research — Task Data Passing and Artifact Storage

**Feature** `SPEC-014` · **Prepared** 2026-12-03

Airflow XCom is intended for small cross-task values and documents an object-storage option. Claim Check suggests storing larger data separately. FlowEngine proposes a file-backed baseline with explicit authority and consistency evidence.

## Small reference contract

**Decision** Use opaque bounded Artifact References in the control plane and store large bytes through a separate storage adapter.

**Rationale** Large bytes inflate transaction footprint and heap requirements and couple scheduling to the payload transfer.

**Alternatives and trade-offs** Inline small structured values simplify callers. Separate artifacts introduce a resolver, access policy and retention obligation. An object store later changes consistency and access assumptions.

**Decision retained by maintainer** Choose the metadata boundary and what format and identity attributes a consumer needs before reading. [Airflow XCom](https://airflow.apache.org/docs/apache-airflow/stable/core-concepts/xcoms.html) · [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html).

## Integrity and streaming

**Decision** Verify immutable stored representation and measure the independent memory, file and decompression budgets.

**Rationale** A producer may fail midway and return a syntactically valid path. Checksum and byte-count observations help detect corruption while bounded streaming avoids whole-file allocations.

**Alternatives and trade-offs** Compare stream, channel and transfer APIs, including provider support for atomic move or force semantics. Atomic visibility within a volume does not itself prove cross-system or power-loss durability.

**Decision retained by maintainer** Choose transfer ownership, integrity check timing, and finalization behavior for the configured provider. [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [Java 25 MessageDigest](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/MessageDigest.html).

## Separate physical and logical publication

**Decision** Consider staging and publication separately and bind only under current execution ownership.

**Rationale** The filesystem and metadata source can observe different outcomes across a process crash. An old worker might finish a file while lacking permission to make it authoritative.

**Alternatives and trade-offs** Compare stable names versus attempt-scoped byte identifiers and reconcile orphan bytes against logical state. Direct physical overwrites can erase immutable history.

**Decision retained by maintainer** Choose the reconciliation and cleanup authority, retention policy, and read protection strategy approved for the predecessor lifecycle. [Enterprise Integration Patterns Claim Check](https://www.enterpriseintegrationpatterns.com/patterns/messaging/StoreInLibrary.html) · [Java 25 Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html) · [Java 25 FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) · [PostgreSQL transaction isolation](https://www.postgresql.org/docs/18/transaction-iso.html).

## Reading exercise

For the cases physical close succeeded, logical commit succeeded, or acknowledgement alone was lost, list the observations available to each worker and identify the safe answer to an authorized read. The [project bibliography](../../docs/learning/README.md) provides further reading. Publisher-verified topics are sufficient when edition-specific numbering would add ambiguity.
