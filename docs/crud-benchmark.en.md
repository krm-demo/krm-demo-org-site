# What does the cruiser Aurora dream of?

*Aurora Serverless v2 falls asleep when nobody works with it and wakes up at the first connection. While it is awake, we give it and nine other storages the same work: create, load, update with a version check, search and delete an order, first on one thread, then on 4, 16, 64 and 256. And we look at what one operation costs and how many of them fit into a second.*

**The short version.** The network to the cloud costs 24–42 ms a request, and the storages themselves hardly show next to it:
- **Aurora PostgreSQL and DynamoDB** add about 2 ms to a write and almost nothing to a read.
- **Aurora MySQL** adds 11 ms to a write.
- **S3 Express** adds 27 ms to a write.
- **S3 Standard** adds 63–75 ms to a write.

Under load all five cloud storages scale almost linearly up to 128–256 threads: as many times more operations a second as there are more threads. We found no storage at its limit anywhere, except for one heavy query over the whole table: there parallelism does not help at all. The full report of the run: [summary.md](projects/crud-benchmark/summary.md) and [results.json](projects/crud-benchmark/results.json). The archive of all runs: [krm-demo.github.io/ai-benchmarks](https://krm-demo.github.io/ai-benchmarks/). The code: [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks/tree/main/aurora-dynamodb-s3).

## 1. What is measured

The entity is an order (`Order`): an id, an owner, a type, a status, accounts and a **version**. Every update names the version it read, and the storage refuses it when the order changed in between. This is *optimistic locking*. The order itself is stored as JSON; what is inside does not matter here, the storage does.

The operations are the same on every storage:

| Operation | What it does |
| --- | --- |
| ping | the cheapest request, no data (`SELECT 1`, a read of a key that does not exist): the round trip alone |
| create | a new order, ten per owner |
| load by id | an order by its key |
| update | a new version of the order, only if the stored version is the one that was read |
| searches | by owner: the newest order of a type, all orders, the active ones; all orders of an account |
| newest per user | one query over the whole table: the newest order of every owner |
| delete | delete by key |

How each storage checks the version:

| storage | how a stale update is refused |
| --- | --- |
| SQL | `UPDATE … WHERE id = ? AND version = ?`: no row changed means somebody was first |
| DynamoDB | `PutItem` with the condition `version = :expected` |
| S3 | `PUT` with the header `If-Match: <ETag>` |
| MongoDB | `updateOne` filtered by the id and the version |

A separate check is **the race**: 16 threads update the same order from the same version at the same moment, 20 rounds. Exactly one may win. All ten storages passed it, one of them not at the first attempt (section 7).

## 2. Ten storages

| Where | Storage | Why it is here |
| --- | --- | --- |
| locally, in the JVM of the test | [H2](https://h2database.com/){: .tech} | the classic database for tests |
| locally | embedded [PostgreSQL](https://www.postgresql.org/){: .tech} ([Zonky](https://github.com/zonkyio/embedded-postgres){: .tech}) | the same code as on Aurora: JSONB, [Flyway](https://www.red-gate.com/products/flyway/){: .tech} migrations |
| locally | [DynamoDB Local](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html){: .tech} | DynamoDB without AWS |
| locally | embedded [MongoDB](https://www.mongodb.com/){: .tech} ([Flapdoodle](https://github.com/flapdoodle-oss/de.flapdoodle.embed.mongo){: .tech}) | a document database |
| locally, in [Docker](https://www.docker.com/){: .tech} | MySQL 8.0 ([Testcontainers](https://testcontainers.com/){: .tech}) | the twin of Aurora MySQL; there is no embedded MySQL like Zonky for Postgres |
| cloud | [Aurora Serverless v2](https://aws.amazon.com/rds/aurora/serverless/){: .tech} PostgreSQL | managed Postgres, 0–2 ACU, asleep after 15 idle minutes |
| cloud | Aurora Serverless v2 MySQL | the same on MySQL |
| cloud | [Amazon DynamoDB](https://aws.amazon.com/dynamodb/){: .tech} | key–value, paid per request |
| cloud | [Amazon S3](https://aws.amazon.com/s3/){: .tech} | one JSON object per order; no search at all |
| cloud | [S3 Express One Zone](https://aws.amazon.com/s3/storage-classes/express-one-zone/){: .tech} | the same S3 API, in one availability zone and faster |

Where a storage cannot do an operation honestly — DynamoDB has no `DISTINCT ON`, S3 has no queries at all — the tables show a dash, not a number obtained by scanning everything.

## 3. Latency and throughput

These are two different things:
- **Latency** is how long one operation waits: the way to the storage and back plus its work, together $T$.
- **Throughput** $X$ is how many operations finish in a second.

Parallelism does not make $T$ shorter: each of $K$ threads still waits for its own answer. But they wait at the same time, and while the storage keeps up, Little's law holds:

$$X(K) = \frac{K}{T}.$$

Hence the **speedup** and the **parallel efficiency**:

$$S(K) = \frac{X(K)}{X(1)}, \qquad E(K) = \frac{S(K)}{K}.$$

While $E \approx 1$, the storage serves $K$ threads as if each were alone. When $S$ stops growing and the latency under load goes up, a limit is found: of the storage, of the connections, or of whoever makes the load.

That is why the benchmark builds a matrix. On a table of 10 000 orders every operation runs on $K$ = 1, 2, 4 … 256 threads, $\max(100, 20K)$ times in each cell. The column $K = 1$ is the latency, the others the throughput.

## 4. One operation: what the storage itself adds

The median (p50) of one operation on one thread minus the median of *ping* of the same run, in milliseconds. This is the time of the storage itself, without the network:

| | ping | create | load | update | search by owner | delete |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 24.0 | +1.9 | +0.1 | +1.9 | +0.2 | +3.3 |
| Aurora MySQL | 24.8 | **+10.6** | +0.3 | **+10.7** | +0.5 | +10.6 |
| DynamoDB | 41.3 | +2.0 | 0 | +2.0 | +0.9 | +1.8 |
| S3 Express | 25.4 | +27.4 | +2.6 | +27.3 | — | +1.8 |
| S3 Standard | 42.6 | **+62.8** | +18.2 | **+75.0** | — | +15.1 |

- **A read by key** is almost free everywhere except S3 Standard: +18 ms there.
- **A write** is where they differ. PostgreSQL and DynamoDB stay within 2 ms, MySQL takes 11. Writes are expensive on both S3: Express is more than twice as fast as Standard, but still tens of milliseconds.
- The ping differs because the GitHub runner is not in AWS, and the way to each service is its own. So compare the row minus the ping, not the raw milliseconds.

The local storages answer in tens to hundreds of microseconds. Their numbers are for tests, not for a choice.

## 5. Many threads: throughput

Operations a second on 1, 16 and the most threads for the target; the speedup $S$ in brackets:

| | load, 1 | load, 16 | load, most | update, 1 | update, 16 | update, most |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL (up to 128) | 41 | 447 | 2 859 (70×) | 38 | 394 | 1 776 (47×) |
| Aurora MySQL (up to 64) | 39 | 416 | 1 738 (44×) | 27 | 429 | 1 475 (54×) |
| DynamoDB (up to 256) | 24 | 409 | 5 932 (247×) | 23 | 370 | **6 337 (275×)** |
| S3 Standard (up to 256) | 16 | 268 | 4 145 (257×) | 8 | 132 | 1 982 (240×) |
| S3 Express (up to 256) | 36 | 366 | **6 114 (172×)** | 19 | 192 | 3 182 (168×) |

![Operations a second against the number of threads, both axes logarithmic: two lines follow the dotted line of ideal growth, one leaves it at the end, one more lies almost flat](figures/crud-benchmark-threads.svg)

*Fig. 1.* Operations a second against the number of threads $K$; both axes logarithmic:
- the dotted line is the ideal growth $X(1) \cdot K$;
- the orange line is update in DynamoDB: it follows the dotted line up to 256 threads;
- the solid blue line is update in Aurora PostgreSQL: by 128 threads it is well behind;
- the dashed blue line with hollow dots is the query "the newest order of every owner" in the same Aurora: it does not grow at all.

What matters in this table is what it lacks: no cloud storage met its limit. The speedup is almost the number of threads. For DynamoDB and S3 it is even a little above $K$: under load the latency came out a little lower than on one thread. The ceiling here is ours: one runner, 256 threads, 128 connections to PostgreSQL and 64 to MySQL at 2 ACU. The first sign of a real limit is update in Aurora PostgreSQL on 128 threads, $E = 0.37$. These are writes on a machine of 2 ACU.

For choosing a storage this gives a simple rule. If the client can keep many requests in flight, the network latency almost stops being a problem. How many operations a second you get is decided by the number of requests in flight and by the price of one write from section 4.

## 6. Where parallelism does not help

"The newest order of every owner" is one query over the whole table: `DISTINCT ON` in PostgreSQL, `ROW_NUMBER() OVER (PARTITION BY …)` in MySQL. It is not a lookup by key but work for the database's processor:

| | 1 thread | 16 threads | 128 / 64 threads | p50 at the most K |
| --- | --: | --: | --: | --: |
| Aurora PostgreSQL | 17 a second | 25 | 32 | 3.7 s |
| Aurora MySQL | 19 a second | 44 | 28 | 1.4 s |

The throughput stands still, and the wait grows to seconds: the queries just queue up for 2 ACU. This is what a real limit looks like. To move it you need capacity (ACU), an index or an answer computed in advance, not threads.

## 7. Two findings on the way

**S3 Standard let two winners through.** An update in S3 is a `PUT` with `If-Match: <ETag>`, and S3 itself refuses it when the object has changed. But the ETag of S3 Standard is the MD5 of the content. At first the version was only in the object's metadata, and metadata is not part of the ETag. When the winner of a race wrote the same order once more (ACTIVE → ACTIVE), the bytes did not change, the ETag stayed the same — and the next thread with the old ETag won too. This is the classic ABA problem: 5 rounds of 20 had two winners each. Now the version is inside the body of the object, and every write changes the bytes. S3 Express was not affected: its ETag is not an MD5. The lesson: `If-Match` is an optimistic lock only when every write changes the content.

**PostgreSQL did not know that the table had grown.** On 10 000 orders the searches in the embedded PostgreSQL fell under load to ~350 operations a second, where 1 000 orders had given ~5 000. Right after a bulk insert the planner has no statistics yet and picks the plan for an almost empty table. `ANALYZE` after the load brought back ~16–20 thousand. In real life autovacuum would do it, a little later. If a test or a migration loads data and reads it right away, call `ANALYZE` yourself.

## 8. How it runs

- **Locally, without AWS.** `mvn -B verify -Dbench.orders=1000` in the module `aurora-dynamodb-s3` ([Maven](https://maven.apache.org/){: .tech}, Java 21, [JUnit](https://junit.org/){: .tech}). All local storages run, MySQL when Docker is there. The report appears in `target/benchmark/summary.md`.
- **Everything, the cloud included,** is the workflow `aurora-benchmark` ([GitHub Actions](https://github.com/features/actions){: .tech}), started by hand. When the AWS resources are missing, it creates them ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, about 10 minutes). It signs in through GitHub's OIDC with no stored keys and opens the database ports only for the IP of its runner. After the run it puts `summary.md` and `results.json` into the [archive on GitHub Pages](https://krm-demo.github.io/ai-benchmarks/).
- **From a laptop against the same AWS** — the script `scripts/bench-aws.sh`: it opens the ports for its own IP and closes them at the end. Your home internet then goes into the numbers, and writes under load hit your upload bandwidth.
- **Cost.** The full matrix on this page cost $0.64. The shorter one (threads 1, 4, 16, 64, 256) is about $0.40. While the resources exist they cost ~$8 a month: the public addresses and the passwords of the two Aurora clusters. A run is worth repeating when something has changed: the code, the region, the capacity, an AWS release.

## 9. What follows

- **Store and fetch by key, a lot and in parallel** — DynamoDB: fast writes, linear growth, costs nothing idle. S3 Express is next to it when writes are rare and reads frequent.
- **Queries, transactions and SQL** — Aurora PostgreSQL: writes as cheap as in DynamoDB, plus searches. Keep the connection limit and `ANALYZE` after a load in mind.
- **S3 Standard** is for large objects that change rarely, not for records updated every second: a write costs 60–75 ms above the network.
- **A heavy query over the whole table** cannot be sped up with threads. Capacity, an index or an answer computed in advance can.

## References

1. [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks/tree/main/aurora-dynamodb-s3): the module `aurora-dynamodb-s3`, the workflows `aurora-benchmark` and `build`. GitHub.
2. [The archive of runs](https://krm-demo.github.io/ai-benchmarks/) and [run 47731741070](https://github.com/krm-demo/ai-benchmarks/actions/runs/47731741070) of December 7, 2026, the source of the numbers in this article. GitHub Pages, GitHub Actions.
3. J. D. C. Little. [A Proof for the Queuing Formula: L = λW](https://doi.org/10.1287/opre.9.3.383). Operations Research, 1961.
4. [Optimistic locking with version number](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBMapper.OptimisticLocking.html). Amazon DynamoDB Developer Guide.
5. [Conditional requests](https://docs.aws.amazon.com/AmazonS3/latest/userguide/conditional-requests.html). Amazon S3 User Guide.
6. [Aurora Serverless v2: scaling to zero ACUs](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/aurora-serverless-v2-auto-pause.html). Amazon Aurora User Guide.
7. [ANALYZE](https://www.postgresql.org/docs/current/sql-analyze.html). PostgreSQL Documentation.
