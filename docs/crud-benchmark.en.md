# What does the cruiser Aurora dream of?

*Aurora Serverless v2 falls asleep when nobody works with it and wakes up at the first connection. While it is awake, we give it and twelve other storages the same work: create, load, update with a version check, search and delete an order, first on one thread, then on 4, 16, 64 and more. At the end everyone empties the full table at once. And we look at what one operation costs and how many of them fit into a second.*

**The short version.** The network to the cloud costs 62–77 ms a request, and most storages hardly show next to it:

- **Aurora PostgreSQL, DynamoDB and MongoDB Atlas** add 1–4 ms to a write and almost nothing to a read.
- **Aurora MySQL** adds about 7 ms to a write.
- **Spanner and Firestore** add 5–9 ms to a new order, but their update with a version check is two requests, and that adds 73–85 ms.
- **S3 Express and S3 Standard** add 72–100 ms to a write.

Reads by key scale almost linearly on all eight cloud storages: as many times more threads, as many times more operations a second. Two limits did show. Spanner at its smallest size takes no more than about 300 writes a second, and one heavy query over the whole table hardly gains from threads anywhere but in Firestore. When all pollers empty a table of 10 000 orders at once, DynamoDB is done in 3.5 seconds, Aurora in 4–6. The whole run cost about \$0.78, and section 10 counts it storage by storage. The full report of the run: [summary.md](projects/crud-benchmark/summary.md) and [results.json](projects/crud-benchmark/results.json). Charts, tables and every run: [krm-demo.github.io/ai-benchmarks](https://krm-demo.github.io/ai-benchmarks/#crud). The code and how to run it: [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks#readme).

## 1. What is measured

The entity is an order (`Order`): an id, an owner, a type, a status, accounts and a **version**. Every update names the version it read, and the storage refuses it when the order changed in between. This is *optimistic locking*. The order itself is stored as JSON; what is inside does not matter here, the storage does.

The operations are the same on every storage:

- **ping** — the cheapest request, no data (`SELECT 1`, a read of a key that does not exist): the round trip alone;
- **create** — a new order, ten per owner;
- **load** — an order by its key;
- **update** — a new version of the order, only if the stored version is the one that was read;
- **searches** — by owner (the newest order of a type, all orders, the active ones) and by account;
- **newest per user** — one query over the whole table: the newest order of every owner;
- **delete** — delete by key.

How each storage refuses a stale update:

| storage | the condition of the write |
| --- | --- |
| SQL | `UPDATE … WHERE id = ? AND version = ?` |
| DynamoDB | `PutItem` with the condition `version = :expected` |
| MongoDB | `updateOne` filtered by `{_id, version}` |
| S3 | `PUT` with the header `If-Match: <ETag>` |

Firestore speaks the protocol of MongoDB and takes the same `updateOne`, but in a transaction (section 8). Spanner is SQL.

A separate check is **the race**: 16 threads update the same order from the same version at the same moment, 20 rounds. Exactly one may win. All thirteen storages passed it, two of them not at the first attempt (section 8).

And the last one is **the pollers**: the table is full, and all threads take orders out of it at once until it is empty. Each order must go to exactly one of them (section 7).

## 2. Thirteen storages

**How the cloud ones are chosen.** There are eight. Six stand in AWS, us-east-1 (the Atlas cluster runs there too), and two in Google Cloud, us-east4. Both regions are in Northern Virginia, so the way to them is about the same. A cloud storage may take part when it meets all six conditions:

1. **Managed.** It is a service: there is no server of ours to install and look after.
2. **Reachable.** A GitHub runner gets to it over the internet.
3. **Cheap.** A run costs cents, and between runs the storage costs little or can be deleted.
4. **Refuses a stale update itself.** The condition on the version travels with the write, as in section 1. [Firestore](https://cloud.google.com/firestore){: .tech} passes only with its update in a transaction (section 8).
5. **Open to publishing.** Its terms of use let us show the numbers.
6. **Adds a comparison.** It is a new kind of storage, another engine or storage class of a kind that is already here, or a direct rival from another cloud.

The rule says who may take part, not who already does. Section 11 goes through those who are not here: some do not pass, others pass and have not been measured yet.

**In the cloud:**

- [Aurora Serverless v2](https://aws.amazon.com/rds/aurora/serverless/){: .tech} **PostgreSQL** — managed Postgres, 0–2 ACU, asleep after 15 idle minutes;
- **Aurora Serverless v2 MySQL** — the same on MySQL;
- [Amazon DynamoDB](https://aws.amazon.com/dynamodb/){: .tech} — key–value, paid per request;
- [MongoDB Atlas](https://www.mongodb.com/atlas){: .tech} — an M10 cluster (three nodes of 2 vCPU and 2 GB) in the same AWS region. It is created for the run and deleted after it;
- [Amazon S3](https://aws.amazon.com/s3/){: .tech} — one JSON object per order, no search at all;
- [S3 Express One Zone](https://aws.amazon.com/s3/storage-classes/express-one-zone/){: .tech} — the same S3 API, in one availability zone;
- **Firestore** from Google, Enterprise edition — documents, paid per request, no cluster. It speaks the protocol of MongoDB, so the code is the same as for Atlas;
- [Spanner](https://cloud.google.com/spanner){: .tech} from Google — SQL over data that is spread over many machines. We take the smallest size, 100 processing units, a tenth of a node. It is created for the run and deleted after it.

**Locally**, on the same runner, for tests. The rule is not about them: each is a twin of a cloud storage, so that the same code runs without the cloud. Only H2 is nobody's twin: it is the simplest SQL database inside the JVM.

- [H2](https://h2database.com/){: .tech} in the JVM of the test;
- embedded [PostgreSQL](https://www.postgresql.org/){: .tech} ([Zonky](https://github.com/zonkyio/embedded-postgres){: .tech}) with the same code and the same schema as on Aurora: JSONB, one `schema.sql`;
- [DynamoDB Local](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html){: .tech};
- embedded [MongoDB](https://www.mongodb.com/){: .tech} ([Flapdoodle](https://github.com/flapdoodle-oss/de.flapdoodle.embed.mongo){: .tech}) — the same code as for Atlas;
- MySQL 8.0 in [Docker](https://www.docker.com/){: .tech} ([Testcontainers](https://testcontainers.com/){: .tech}): there is no embedded MySQL like Zonky for Postgres.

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

That is why the benchmark builds a matrix. On a table of 10 000 orders every operation runs on $K$ = 1, 4, 16, 64 threads and on the most the target takes, $\max(100, 20K)$ times in each cell. The most is 128 threads for Aurora PostgreSQL, 64 for MySQL, 100 for Atlas, Firestore and Spanner, 256 for DynamoDB and both S3. The column $K = 1$ is the latency, the others the throughput.

## 4. One operation: what the storage itself adds

The median (p50) of one operation on one thread minus the median of *ping* of the same storage, in milliseconds. This is the time of the storage itself, without the network:

| | ping | create | load | update | search | delete |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 64.8 | +3.6 | −1.3 | +1.1 | +1.6 | +3.9 |
| DynamoDB | 69.3 | +1.8 | +0.7 | +1.8 | +1.6 | +1.5 |
| MongoDB Atlas | 68.9 | +2.8 | +0.3 | +2.9 | +0.7 | +2.7 |
| Aurora MySQL | 68.1 | +6.6 | −1.4 | +6.7 | +0.7 | +6.7 |
| Spanner | 66.7 | +4.6 | +0.3 | **+73.2** | +2.8 | +74.4 |
| Firestore | 62.5 | +8.8 | +5.6 | **+85.1** | +13.1 | +12.0 |
| S3 Express | 70.4 | +72.5 | +2.8 | +72.5 | — | +1.8 |
| S3 Standard | 77.3 | **+82.3** | +13.8 | **+100.2** | — | +7.9 |

- **A read by key** is almost free: the differences up to 1–2 ms, the negative ones included, are noise. Only Firestore (+6 ms) and S3 Standard (+14 ms) stand out.
- **A write** is where they differ. PostgreSQL, DynamoDB and Atlas stay within 1–4 ms, MySQL takes about 7. Writes cost both S3 72–100 ms.
- **An update in Firestore and Spanner** is two requests, the statement and the commit, so a second trip over the network is in the number: 62 of the 85 ms in Firestore, 67 of the 73 in Spanner. The same goes for delete in Spanner.
- **A search by index** costs up to 4 ms, in Firestore 10–13.
- The ping is about the same for all, because the GitHub runner stood far from Virginia. So compare the row minus the ping. In the run of December 7 the ping was 56–66 ms, and the differences between the storages were nearly the same. Only an update in Aurora MySQL cost 13.5 ms then and 6.7 now.

The local storages answer in tens to hundreds of microseconds. Their numbers are for tests, not for a choice.

## 5. Many threads: throughput

Operations a second on $K$ threads. The column 64 is the same for all: there the storages compare on equal terms. The last two columns are the most $K$ of the target and the speedup $S$ there.

**load**, a read by key:

| | 1 | 16 | 64 | most | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 16 | 239 | **939** | 1 847 | 128 | 119× |
| DynamoDB | 14 | 227 | 904 | **3 561** | 256 | 250× |
| MongoDB Atlas | 14 | 221 | 899 | 1 402 | 100 | 97× |
| Aurora MySQL | 15 | 220 | 889 | 889 | 64 | 60× |
| Spanner | 15 | 233 | 934 | 1 462 | 100 | 99× |
| Firestore | 15 | 224 | 866 | 1 416 | 100 | 97× |
| S3 Express | 14 | 218 | 862 | 2 589 | 256 | 190× |
| S3 Standard | 11 | 171 | 672 | 2 226 | 256 | 209× |

**update** with the version check:

| | 1 | 16 | 64 | most | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 15 | 227 | 782 | 941 | 128 | 63× |
| DynamoDB | 14 | 221 | **870** | **3 306** | 256 | 236× |
| MongoDB Atlas | 14 | 213 | 812 | 1 159 | 100 | 83× |
| Aurora MySQL | 13 | 202 | 783 | 783 | 64 | 60× |
| Spanner | 7 | 108 | 260 | 278 | 100 | 39× |
| Firestore | 7 | 105 | 386 | 648 | 100 | 96× |
| S3 Express | 7 | 111 | 443 | 1 734 | 256 | 248× |
| S3 Standard | 6 | 84 | 344 | 1 293 | 256 | 234× |

![Operations a second against the number of threads, both axes logarithmic: three solid lines follow the dotted line of ideal growth, two of them fall behind at the end; a line with hollow dots runs lower and bends in the middle; two dashed lines lie almost flat](figures/crud-benchmark-threads.svg)

*Fig. 1.* Operations a second against the number of threads $K$, both axes logarithmic:

- the dotted line is the ideal growth $X(1) \cdot K$;
- the orange line is update in DynamoDB: it follows the dotted line up to 256 threads;
- the blue line is update in Aurora PostgreSQL, the black one in MongoDB Atlas: after 64 threads they fall behind;
- the orange line with hollow dots is update in Spanner: it starts lower, because an update is two requests there, and bends after 16 threads;
- the dashed lines with hollow dots are the query "the newest order of every owner" in Aurora PostgreSQL (blue) and in Atlas (black): they hardly grow.

**Reads met no limit.** The speedup is almost the number of threads, and on 64 threads all but S3 Standard give about 900 reads a second. DynamoDB "wins" the last column because it was given 256 threads, not because it is faster. The ceiling here is ours: one runner, 256 threads, 128 connections to PostgreSQL, 100 to Atlas, Firestore and Spanner, 64 to MySQL.

**Writes did, in two places:**

- **Spanner** grows up to 16 threads and then stops: 278 updates a second on 100 threads, and one update takes 359 ms instead of 140. New orders stop at 334 a second, deletes at 179. This is the limit of its smallest size.
- **Aurora PostgreSQL** gives 941 updates a second on 128 threads, half of the ideal growth: $E \approx 0.5$. This is a machine of 2 ACU. Atlas with its 2 vCPU still holds $E \approx 0.8$ on 100 threads.

For choosing a storage this gives a simple rule. If the client can keep many requests in flight, the network latency almost stops being a problem. How many operations a second you get is decided by the number of requests in flight and by the price of one write from section 4.

## 6. Where parallelism does not help

"The newest order of every owner" is one query over the whole table: `DISTINCT ON` in PostgreSQL, `ROW_NUMBER() OVER (PARTITION BY …)` in MySQL, `$sort` and `$group` in MongoDB and Firestore, `ANY_VALUE(… HAVING MAX …)` in Spanner. It is not a lookup by key but work for the database's processor:

| | 1 thread | 16 | most | K | p50 at most |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 8.1 | 16 | 17 | 128 | 6.9 s |
| Aurora MySQL | 9.7 | 26 | 23 | 64 | 1.6 s |
| MongoDB Atlas | 5.7 | 26 | 35 | 100 | 2.6 s |
| Firestore | 2.6 | 29 | 87 | 100 | 0.8 s |
| Spanner | 6.4 | 38 | 22 | 100 | 1.3 s |

In the first three and in Spanner the throughput stands still or even falls, and the wait grows to seconds: the queries just queue up for the processor. This is what a real limit looks like. To move it you need capacity, an index or an answer computed in advance, not threads.

Firestore is the exception. Alone it is the slowest, 0.4 s a query, but on 100 threads it gives the most, 87 a second: there is no machine of a fixed size behind it. The price is elsewhere: every query reads all 10 000 orders, and every read is billed (section 10).

## 7. The pollers: a full table, everyone at once

This is the greatest demand there can be on a queue of orders. The table is full, all 10 000 orders are ready, and all pollers start at the same moment, each with its own connection. To *take* an order is to delete it and get it back in one atomic step:

- **Aurora** — `SELECT … FOR UPDATE SKIP LOCKED` and `DELETE`, up to ten orders at a time. PostgreSQL does it in one statement, MySQL in three requests with the commit;
- **Spanner** — a read of ids, `DELETE … THEN RETURN` and the commit, also up to ten at a time;
- **MongoDB and Firestore** — `findOneAndDelete`, one order at a time;
- **DynamoDB** — a `Scan` for the keys, then `DeleteItem` with a condition, one at a time;
- **S3** — `LIST`, `GET` and `DELETE` with `If-Match`, one at a time.

Orders a second, taken by one poller alone and by all of them together, and the time in which the table was empty:

| | pollers | one | all | S | empty in |
| --- | --: | --: | --: | --: | --: |
| DynamoDB | 256 | 14 | **2 862** | 206× | **3.5 s** |
| Aurora MySQL | 64 | 47 | 2 361 | 50× | 4.2 s |
| Aurora PostgreSQL | 128 | 147 | 1 607 | 11× | 5.9 s |
| Aurora PostgreSQL, waiting | 128 | 147 | 789 | 5× | 12 s |
| MongoDB Atlas | 100 | 14 | 788 | 58× | 13 s |
| Spanner | 100 | 72 | 509 | 7× | 19 s |
| S3 Standard | 256 | 5 | 406 | 77× | 25 s |
| S3 Express | 256 | 7 | 371 | 52× | 27 s |
| Aurora MySQL, waiting | 64 | 48 | 71 | 1.5× | &gt; 129 s |
| Firestore | 100 | 13 | 65 | 5× | &gt; 120 s |

No order was taken twice, and none was lost. A race that is not over in two minutes is stopped, so the last two rows are unfinished races: Aurora MySQL had handed out 9 210 orders by then, Firestore 7 775. Their speed is that of the part that was done.

- **`SKIP LOCKED`** lets a poller pass the rows that another one holds. Without it everyone waits for the first: these are the two rows "waiting". In Aurora MySQL the lock is held for two trips over the network, the `DELETE` and the commit, about 140 ms for ten orders. Hence about 70 orders a second, however many pollers there are. PostgreSQL does everything in one statement, and there waiting costs only half of the speed.
- **DynamoDB, S3 and Spanner** can only refuse the one who came too late. So each poller starts with its own part of the table and then helps the others. In DynamoDB 1 136 attempts were in vain, in Spanner 5 131.
- **Firestore** hands out one order at a time, and it seems that everyone reaches for the same first ones. By the time of its answers only about five of the hundred pollers were at work at any moment, the others were waiting.

## 8. Three findings on the way

**S3 Standard let two winners through.** An update in S3 is a `PUT` with `If-Match: <ETag>`, and S3 itself refuses it when the object has changed. But the ETag of S3 Standard is the MD5 of the content. At first the version was only in the object's metadata, and metadata is not part of the ETag. When the winner of a race wrote the same order once more (ACTIVE → ACTIVE), the bytes did not change, the ETag stayed the same — and the next thread with the old ETag won too. This is the classic ABA problem: 5 rounds of 20 had two winners each. Now the version is inside the body of the object, and every write changes the bytes. S3 Express was not affected: its ETag is not an MD5. The lesson: `If-Match` is an optimistic lock only when every write changes the content.

**Firestore told several threads that they had won.** The same `updateOne` with the version in its filter that works in MongoDB let up to 16 threads of 16 win a round in Firestore: all were told that their update was done, though only one change was stored. In a transaction exactly one wins, in all 20 rounds. The price is a second request, the commit. The lesson: the same protocol does not mean the same guarantees, so race a compatible storage too.

**PostgreSQL did not know that the table had grown.** On 10 000 orders the searches in the embedded PostgreSQL fell under load to ~350 operations a second, where 1 000 orders had given ~5 000. Right after a bulk insert the planner has no statistics yet and picks the plan for an almost empty table. `ANALYZE` after the load brought back ~16–20 thousand. In real life autovacuum would do it, a little later. If a test or a migration loads data and reads it right away, call `ANALYZE` yourself.

## 9. How it runs

- **Locally, without the cloud.** `mvn -B verify -Dbench.orders=1000` in the module `aurora-dynamodb-s3` ([Maven](https://maven.apache.org/){: .tech}, Java 21, [JUnit](https://junit.org/){: .tech}). All local storages run, MySQL when Docker is there. The report appears in `target/benchmark/summary.md`.
- **Everything, the cloud included,** is the workflow `aurora-benchmark` ([GitHub Actions](https://github.com/features/actions){: .tech}), started by hand:
    - when the AWS resources are missing, it creates them ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, about 10 minutes);
    - it signs in to AWS through GitHub's OIDC with no stored keys and opens the database ports only for the IP of its runner;
    - it signs in to Google Cloud the same way. An empty Firestore database stands there all the time, and Spanner is created right before the measurement;
    - its very first step asks for an Atlas cluster through the [Atlas Administration API](https://www.mongodb.com/docs/api/doc/atlas-admin-api-v2){: .tech}, while the rest gets ready. The database user and the IP access are made for the run and expire by themselves. The cluster and Spanner are always deleted at the end, even when the run fails;
    - after the run it puts `summary.md` and `results.json` into the [archive on GitHub Pages](https://krm-demo.github.io/ai-benchmarks/).
- **From a laptop against the same AWS** — the script `scripts/bench-aws.sh`: it opens the ports for its own IP and closes them at the end. Your home internet then goes into the numbers, and writes under load hit your upload bandwidth.
- **Cost.** Section 10 counts it. A run is worth repeating when something has changed: the code, the region, the capacity, a cloud release.

## 10. What the run cost

All numbers here come from one run of 49 minutes, and it cost about **\$0.78**. This is an estimate and not a bill, at the list prices of December 2026. Aurora's share comes from its measured capacity, DynamoDB's from its measured units: [Amazon CloudWatch](https://aws.amazon.com/cloudwatch/){: .tech} recorded both. The rest is counted from the operations of the run and the time that a storage existed. Free tiers are not subtracted.

| storage | what is paid | \$ |
| --- | --- | --: |
| Aurora PostgreSQL | 0.71 ACU-hours in 32 minutes awake, \$0.12 per ACU-hour | 0.085 |
| Aurora MySQL | 0.86 ACU-hours in 38 minutes awake, the same price | 0.103 |
| DynamoDB | 125 340 write units at \$0.625 per million, 64 570 read units at \$0.125 per million | 0.086 |
| S3 Standard | 24 500 `PUT` and 3 040 `LIST` at \$5 per million, 25 970 `GET` and `HEAD` at \$0.40 per million | 0.148 |
| S3 Express | 24 500 `PUT` and 2 950 `LIST` at \$1.13 per million, 25 720 `GET` and `HEAD` at \$0.03 per million | 0.032 |
| MongoDB Atlas | an M10 for an hour | 0.080 |
| Firestore | 151 740 write units at \$0.26 per million, 0.63 to 2.38 million read units at \$0.05 per million | 0.071–0.158 |
| Spanner | 100 processing units for an hour | 0.090 |
| **together**, with Firestore at its most | | **0.78** |

The [report of the run](projects/crud-benchmark/summary.md) itself says \$0.75. It is written right after the tests and leaves out two things: the minutes of Aurora between its creation and its first use, and in DynamoDB the orders that a poller reads while it helps the others and that someone else takes.

- **Aurora** changes its capacity by itself: up to 2 ACU under load, 0.5–1 at the end. The last 15 of its minutes are idle: that is how long it waits before it falls asleep. Its disk operations, \$0.20 a million, would add a few cents at most.
- **DynamoDB** writes every order three times, into the table and into two indexes, so a write costs three units while the order is under 1 KB.
- **Firestore** is a range, because we don't see how it counts the reads of a query over the whole table: by the document or by 4 KB. That one query may have taken up to \$0.11 of the \$0.16.
- **Deleting** in S3 is free, but a `LIST` costs as much as a `PUT`. The network out of AWS, some tens of megabytes, fits into its free 100 GB a month.

Where the money went, in dollars: filling the table, all operations on 1–256 threads, the race of updates, the pollers and cleaning up:

| | filling | operations | race | pollers | cleaning |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 0.002 | 0.010 | &lt; 0.001 | 0.002 | 0 |
| Aurora MySQL | 0.002 | 0.009 | &lt; 0.001 | 0.010 | &lt; 0.001 |
| DynamoDB | 0.019 | 0.045 | &lt; 0.001 | 0.023 | 0 |
| S3 Standard | 0.050 | 0.077 | 0.002 | 0.020 | 0 |
| S3 Express | 0.011 | 0.016 | &lt; 0.001 | 0.004 | 0 |
| Firestore | 0.013 | 0.045–0.132 | &lt; 0.001 | 0.011 | 0.003 |

For Aurora this is the time of the stage at the full 2 ACU, with both ways of polling together. The rest of its sum, \$0.07–0.08 for each of the two, is the time before the tests and the wait for sleep. Atlas and Spanner are not here: they are paid for as long as they exist, whatever they do.

- **Both races are cheap**: 20 rounds of 16 updates cost at most a fifth of a cent, and emptying a table of 10 000 orders at most 2.3 cents.
- **Time is almost half of the sum**: Aurora, Atlas and Spanner are paid by how long they are up, not by what they do.
- **Between runs** the AWS resources cost ~\$8 a month while they exist: the public addresses and the passwords of the two Aurora clusters. So we deleted them after the run. The deletion woke both clusters for about ten minutes more, another \$0.06 on top of the sum above. Atlas, Firestore and Spanner cost nothing between runs.
- **Earlier runs**: the one of December 7, with six cloud storages and no pollers, cost about \$0.55. The first try of Firestore and Spanner, on 1 000 orders, cost about \$0.12.

## 11. What follows

- **A relational database (Aurora PostgreSQL)** — when you need queries, transactions and SQL. Writes as cheap as in DynamoDB, plus searches on any index. Keep the connection limit and `ANALYZE` after a load in mind. Aurora MySQL adds a few milliseconds more to a write.
- **DynamoDB** — to store and fetch by key, a lot and in parallel. Fast writes, linear growth to hundreds of threads, costs nothing idle. The limits: queries only on keys planned in advance, and an item of at most 400 KB.
- **MongoDB Atlas** — the document model: nested documents, indexes on any field, aggregations, a document of up to 16 MB. On a par with Aurora PostgreSQL in speed: the same 1–4 ms a write, the same 800–900 operations a second on 64 threads. You pay for the hours of the cluster, not per request.
- **Firestore** — the same document model without a cluster: paid per request, costs nothing idle. Reads grow linearly to 100 threads. An update with a version check has to go in a transaction, that is, two requests, and a query over the whole table is paid by everything it reads. It is no queue for a crowd of pollers.
- **Spanner** — SQL that grows by adding machines. At the smallest size it reads on a par with Aurora, but stops at about 300 writes a second: more writes need more processing units. It never sleeps and is paid for as long as it exists.
- **S3** is for large objects that change rarely, not for records updated every second: a write costs 72–100 ms above the network. Express is much faster on reads, but not much on writes.
- **A queue of orders** — DynamoDB or a relational database with `SKIP LOCKED`: 10 000 orders in 3.5–6 seconds. Without `SKIP LOCKED` extra pollers mostly wait.
- **A heavy query over the whole table** gains little from threads in a database of a fixed size. Capacity, an index or an answer computed in advance can.
- **What is not here.** The six conditions are in section 2.

    **Do not pass:**

    - **[Amazon DocumentDB](https://aws.amazon.com/documentdb/){: .tech}** is reachable only from inside a VPC, and a GitHub runner cannot get to it (condition 2).
    - **[Oracle Database](https://www.oracle.com/database/){: .tech}** can be rented by the hour, licence included, but the terms do not let us publish benchmark results: neither Oracle's own nor those for Oracle in Amazon RDS (condition 5).
    - **[Apache Cassandra](https://cassandra.apache.org/){: .tech}** and **[Apache Ignite](https://ignite.apache.org/){: .tech}** on their own are programs for your own servers (condition 1). Ignite as a service, [GridGain Nebula](https://www.gridgain.com/docs/nebula/about/overview){: .tech}, starts at about \$2 an hour, more than twice the price of our whole run (condition 3).

    **Pass, but are not measured yet,** so there are no numbers for them here:

    - **[Azure Cosmos DB](https://azure.microsoft.com/products/cosmos-db){: .tech}** is a rival of DynamoDB and Firestore from Microsoft.
    - **[Azure SQL Database](https://azure.microsoft.com/products/azure-sql/database){: .tech}** is Microsoft SQL Server as a service, and it can fall asleep after 15 idle minutes, like Aurora. SQL Server on a server of your own does not pass: its licence asks for Microsoft's approval before benchmark results are published.
    - **[Amazon Keyspaces](https://aws.amazon.com/keyspaces/){: .tech}** is Cassandra as a service in AWS, paid per request.
    - **[AlloyDB Express](https://docs.cloud.google.com/alloydb/docs/express-overview){: .tech}** from Google is the closest rival of Aurora PostgreSQL, but it is still a preview.
    - **[Google Cloud Storage](https://cloud.google.com/storage){: .tech}** is a rival of S3, but it takes about one write a second to the same object: our race would measure that limit.

    **[SQLite](https://sqlite.org/){: .tech}** would be a local storage, not a cloud one. That place is taken: from Java the embedded database here is [H2](https://h2database.com/){: .tech}, written in Java itself, while SQLite goes to its native library through a JDBC driver.

    The measurement is easy to repeat and to extend: a new storage is one more class next to the others, and the workflow runs on any GitHub account with its own AWS account; Atlas and Google Cloud can be left out. Every cloud storage costs money on every run. If you want to see one of those that pass, measure it yourself or ask us: we will gladly add it, with the cloud bill of those runs paid by whoever asks. This is not an advertisement, only a door left open.

## References

1. [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks/tree/main/aurora-dynamodb-s3): the module `aurora-dynamodb-s3`, the workflows `aurora-benchmark`, `atlas`, `google-cloud` and `build`. GitHub.
2. [The results of every run, with charts](https://krm-demo.github.io/ai-benchmarks/#crud) and [run 52305879391](https://github.com/krm-demo/ai-benchmarks/actions/runs/52305879391) of December 28, 2026, the source of the numbers in this article. GitHub Pages, GitHub Actions.
3. J. D. C. Little. [A Proof for the Queuing Formula: L = λW](https://doi.org/10.1287/opre.9.3.383). Operations Research, 1961.
4. [Optimistic locking with version number](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBMapper.OptimisticLocking.html). Amazon DynamoDB Developer Guide.
5. [Conditional requests](https://docs.aws.amazon.com/AmazonS3/latest/userguide/conditional-requests.html). Amazon S3 User Guide.
6. [Aurora Serverless v2: scaling to zero ACUs](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/aurora-serverless-v2-auto-pause.html). Amazon Aurora User Guide.
7. [ANALYZE](https://www.postgresql.org/docs/current/sql-analyze.html) and [SELECT … FOR UPDATE SKIP LOCKED](https://www.postgresql.org/docs/current/sql-select.html). PostgreSQL Documentation.
8. [Atlas Administration API](https://www.mongodb.com/docs/api/doc/atlas-admin-api-v2) and [Service Accounts](https://www.mongodb.com/docs/atlas/api/service-accounts/generate-oauth2-token/). MongoDB Atlas Documentation.
9. Terms on publishing benchmarks: [AWS Service Terms](https://aws.amazon.com/service-terms/) (1.8 on AWS itself, 10.3.1 on Oracle in RDS), [Oracle Cloud Services Agreement](https://www.oracle.com/contracts/docs/cloud_csa_online_v062223_us_eng.pdf) (1.3), [Google Cloud Service Specific Terms](https://cloud.google.com/terms/service-terms) (7), [SQL Server 2022 License Terms](https://microsoft.com/en-us/Useterms/Retail/SQLServer2022/SQLServer2022DeveloperExpressEvaluation/Useterms_Retail_SQLServer2022_SQLServer2022DeveloperExpressEvaluation_English.htm), [Microsoft Product Terms for Online Services](https://www.microsoft.com/licensing/terms/product/ForOnlineServices/all).
10. Prices, December 2026: [Aurora](https://aws.amazon.com/rds/aurora/pricing/), [DynamoDB](https://aws.amazon.com/dynamodb/pricing/on-demand/), [S3](https://aws.amazon.com/s3/pricing/), [MongoDB](https://www.mongodb.com/pricing), [Firestore](https://cloud.google.com/firestore/enterprise/pricing), [Spanner](https://cloud.google.com/spanner/pricing).
