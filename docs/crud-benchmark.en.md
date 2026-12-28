# What does the cruiser Aurora dream of?

*Aurora Serverless v2 falls asleep when nobody works with it and wakes up at the first connection. While it is awake, we give it and ten other storages the same work: create, load, update with a version check, search and delete an order, first on one thread, then on 4, 16, 64 and more. And we look at what one operation costs and how many of them fit into a second.*

**The short version.** The network to the cloud costs 56–66 ms a request, and the storages themselves hardly show next to it:

- **Aurora PostgreSQL, DynamoDB and MongoDB Atlas** add 1–3 ms to a write and almost nothing to a read.
- **Aurora MySQL** adds 4–14 ms to a write.
- **S3 Express and S3 Standard** add 60–90 ms to a write.

Under load all six cloud storages scale almost linearly: as many times more threads, as many times more operations a second. We found no storage at its limit anywhere, except for one heavy query over the whole table: there parallelism does not help at all. The whole run cost about \$0.55, and section 9 counts it storage by storage. The full report of the run: [summary.md](projects/crud-benchmark/summary.md) and [results.json](projects/crud-benchmark/results.json). Charts, tables and every run: [krm-demo.github.io/ai-benchmarks](https://krm-demo.github.io/ai-benchmarks/#crud). The code and how to run it: [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks#readme).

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

A separate check is **the race**: 16 threads update the same order from the same version at the same moment, 20 rounds. Exactly one may win. All eleven storages passed it, one of them not at the first attempt (section 7).

## 2. Eleven storages

**How the cloud ones are chosen.** All six stand in one cloud, AWS: the Atlas cluster runs there too. A cloud storage may take part when it meets all six conditions:

1. **Managed.** It is a service: there is no server of ours to install and look after.
2. **Reachable.** A GitHub runner gets to it over the internet.
3. **Cheap.** A run costs cents, and between runs the storage costs little or can be deleted.
4. **Refuses a stale update itself.** The condition on the version travels with the write, as in section 1. [Firestore](https://cloud.google.com/firestore){: .tech} passes only with its update in a transaction (section 10).
5. **Open to publishing.** Its terms of use let us show the numbers.
6. **Adds a comparison.** It is a new kind of storage, another engine or storage class of a kind that is already here, or a direct rival from another cloud.

The rule says who may take part, not who already does. Section 10 goes through those who are not here: some do not pass, others pass and have not been measured yet.

**In the cloud**, us-east-1:

- [Aurora Serverless v2](https://aws.amazon.com/rds/aurora/serverless/){: .tech} **PostgreSQL** — managed Postgres, 0–2 ACU, asleep after 15 idle minutes;
- **Aurora Serverless v2 MySQL** — the same on MySQL;
- [Amazon DynamoDB](https://aws.amazon.com/dynamodb/){: .tech} — key–value, paid per request;
- [MongoDB Atlas](https://www.mongodb.com/atlas){: .tech} — an M10 cluster (three nodes of 2 vCPU and 2 GB) in the same AWS region. It is created for the run and deleted after it;
- [Amazon S3](https://aws.amazon.com/s3/){: .tech} — one JSON object per order, no search at all;
- [S3 Express One Zone](https://aws.amazon.com/s3/storage-classes/express-one-zone/){: .tech} — the same S3 API, in one availability zone.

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

That is why the benchmark builds a matrix. On a table of 10 000 orders every operation runs on $K$ = 1, 4, 16, 64 threads and on the most the target takes, $\max(100, 20K)$ times in each cell. The most is 128 threads for Aurora PostgreSQL, 64 for MySQL, 100 for Atlas, 256 for DynamoDB and both S3. The column $K = 1$ is the latency, the others the throughput.

## 4. One operation: what the storage itself adds

The median (p50) of one operation on one thread minus the median of *ping* of the same storage, in milliseconds. This is the time of the storage itself, without the network:

| | ping | create | load | update | search | delete |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 56.1 | +1.8 | +0.2 | +1.9 | +0.4 | +1.3 |
| DynamoDB | 59.0 | +1.2 | −0.5 | +1.4 | +0.7 | +0.9 |
| MongoDB Atlas | 56.8 | +2.6 | +0.2 | +2.8 | +0.6 | +2.7 |
| Aurora MySQL | 60.6 | +4.2 | −0.2 | **+13.5** | +2.4 | +4.3 |
| S3 Express | 58.8 | +59.5 | +2.2 | +59.5 | — | +1.3 |
| S3 Standard | 66.1 | **+76.3** | +14.9 | **+89.4** | — | +10.5 |

- **A read by key** is almost free everywhere except S3 Standard: +15 ms there.
- **A write** is where they differ. PostgreSQL, DynamoDB and Atlas stay within 1–3 ms, MySQL takes up to 14. Writes cost both S3 tens of milliseconds.
- **A search by index** in PostgreSQL, DynamoDB and Atlas costs less than a millisecond.
- The ping is about the same for all: in this run the GitHub runner stood far from us-east-1. So compare the row minus the ping. In the previous run, with a nearer runner, the ping was 24–42 ms, and the differences between the storages were the same.

The local storages answer in tens to hundreds of microseconds. Their numbers are for tests, not for a choice.

## 5. Many threads: throughput

Operations a second on $K$ threads. The column 64 is the same for all: there the storages compare on equal terms. The last two columns are the most $K$ of the target and the speedup $S$ there.

**load**, a read by key:

| | 1 | 16 | 64 | most | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 18 | 285 | 1 121 | 2 197 | 128 | 125× |
| DynamoDB | 17 | 272 | 1 074 | **4 189** | 256 | 246× |
| MongoDB Atlas | 18 | 283 | **1 131** | 1 762 | 100 | 101× |
| Aurora MySQL | 16 | 233 | 969 | 969 | 64 | 59× |
| S3 Express | 16 | 262 | 1 042 | 3 619 | 256 | 221× |
| S3 Standard | 12 | 192 | 761 | 2 994 | 256 | 246× |

**update** with the version check:

| | 1 | 16 | 64 | most | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 17 | 266 | 846 | 1 425 | 128 | 84× |
| DynamoDB | 16 | 262 | **1 023** | **3 882** | 256 | 236× |
| MongoDB Atlas | 17 | 258 | 898 | 1 281 | 100 | 76× |
| Aurora MySQL | 14 | 214 | 842 | 842 | 64 | 60× |
| S3 Express | 8 | 135 | 539 | 2 015 | 256 | 239× |
| S3 Standard | 6 | 95 | 383 | 1 574 | 256 | 248× |

![Operations a second against the number of threads, both axes logarithmic: three solid lines follow the dotted line of ideal growth, two of them fall a little behind at the end; two dashed lines lie almost flat](figures/crud-benchmark-threads.svg)

*Fig. 1.* Operations a second against the number of threads $K$, both axes logarithmic:

- the dotted line is the ideal growth $X(1) \cdot K$;
- the orange line is update in DynamoDB: it follows the dotted line up to 256 threads;
- the blue line is update in Aurora PostgreSQL, the black one in MongoDB Atlas: after 64 threads they fall a little behind;
- the dashed lines with hollow dots are the query "the newest order of every owner" in Aurora PostgreSQL (blue) and in Atlas (black): they hardly grow.

What matters in these tables is what they lack: no cloud storage met its limit. The speedup is almost the number of threads, and on 64 threads all but S3 give about a thousand operations a second. DynamoDB "wins" the last column because it was given 256 threads, not because it is faster. The ceiling here is ours: one runner, 256 threads, 128 connections to PostgreSQL, 100 to Atlas and 64 to MySQL. The first sign of a real limit is the writes in Aurora PostgreSQL and Atlas on 100–128 threads, $E \approx 0.7$–$0.8$: these are machines of 2 ACU and 2 vCPU.

For choosing a storage this gives a simple rule. If the client can keep many requests in flight, the network latency almost stops being a problem. How many operations a second you get is decided by the number of requests in flight and by the price of one write from section 4.

## 6. Where parallelism does not help

"The newest order of every owner" is one query over the whole table: `DISTINCT ON` in PostgreSQL, `ROW_NUMBER() OVER (PARTITION BY …)` in MySQL, `$sort` and `$group` in MongoDB. It is not a lookup by key but work for the database's processor:

| | 1 thread | 16 | most | K | p50 at most |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 8.5 | 25 | 27 | 128 | 4.5 s |
| Aurora MySQL | 10 | 33 | 38 | 64 | 0.9 s |
| MongoDB Atlas | 6.6 | 27 | 38 | 100 | 2.4 s |

The throughput stands still, and the wait grows to seconds: the queries just queue up for the processor. This is what a real limit looks like. To move it you need capacity, an index or an answer computed in advance, not threads.

## 7. Two findings on the way

**S3 Standard let two winners through.** An update in S3 is a `PUT` with `If-Match: <ETag>`, and S3 itself refuses it when the object has changed. But the ETag of S3 Standard is the MD5 of the content. At first the version was only in the object's metadata, and metadata is not part of the ETag. When the winner of a race wrote the same order once more (ACTIVE → ACTIVE), the bytes did not change, the ETag stayed the same — and the next thread with the old ETag won too. This is the classic ABA problem: 5 rounds of 20 had two winners each. Now the version is inside the body of the object, and every write changes the bytes. S3 Express was not affected: its ETag is not an MD5. The lesson: `If-Match` is an optimistic lock only when every write changes the content.

**PostgreSQL did not know that the table had grown.** On 10 000 orders the searches in the embedded PostgreSQL fell under load to ~350 operations a second, where 1 000 orders had given ~5 000. Right after a bulk insert the planner has no statistics yet and picks the plan for an almost empty table. `ANALYZE` after the load brought back ~16–20 thousand. In real life autovacuum would do it, a little later. If a test or a migration loads data and reads it right away, call `ANALYZE` yourself.

## 8. How it runs

- **Locally, without the cloud.** `mvn -B verify -Dbench.orders=1000` in the module `aurora-dynamodb-s3` ([Maven](https://maven.apache.org/){: .tech}, Java 21, [JUnit](https://junit.org/){: .tech}). All local storages run, MySQL when Docker is there. The report appears in `target/benchmark/summary.md`.
- **Everything, the cloud included,** is the workflow `aurora-benchmark` ([GitHub Actions](https://github.com/features/actions){: .tech}), started by hand:
    - when the AWS resources are missing, it creates them ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, about 10 minutes);
    - it signs in to AWS through GitHub's OIDC with no stored keys and opens the database ports only for the IP of its runner;
    - its very first step asks for an Atlas cluster through the [Atlas Administration API](https://www.mongodb.com/docs/api/doc/atlas-admin-api-v2){: .tech}, while the rest gets ready. The database user and the IP access are made for the run and expire by themselves. The cluster is always deleted at the end, even when the run fails;
    - after the run it puts `summary.md` and `results.json` into the [archive on GitHub Pages](https://krm-demo.github.io/ai-benchmarks/).
- **From a laptop against the same AWS** — the script `scripts/bench-aws.sh`: it opens the ports for its own IP and closes them at the end. Your home internet then goes into the numbers, and writes under load hit your upload bandwidth.
- **Cost.** Section 9 counts it. A run is worth repeating when something has changed: the code, the region, the capacity, a cloud release.

## 9. What the run cost

The numbers of sections 4–6 come from one run of 94 minutes, and it cost about **\$0.55**. This is an estimate and not a bill, at the list prices of December 2026. Aurora's share comes from its measured capacity, the rest from the units that each cloud charges for, counted from the operations of the run. Free tiers are not subtracted. The [report of the run](projects/crud-benchmark/summary.md) itself says \$0.44, because it left out the cleaning up, the warm-up and the second hour of Atlas.

| storage | what is paid | \$ |
| --- | --- | --: |
| Aurora PostgreSQL | 0.62 ACU-hours in 27 minutes awake, \$0.12 per ACU-hour | 0.074 |
| Aurora MySQL | 0.64 ACU-hours in 28 minutes awake, the same price | 0.076 |
| DynamoDB | 124 200 write units at \$0.625 per million, 53 110 read units at \$0.125 per million | 0.084 |
| S3 Standard | 24 500 `PUT` at \$5 per million, 14 180 `GET` and `HEAD` at \$0.40 per million | 0.128 |
| S3 Express | 24 500 `PUT` at \$1.13 per million, 14 180 `GET` and `HEAD` at \$0.03 per million | 0.028 |
| MongoDB Atlas | an M10 for two hours, \$0.08 an hour | 0.16 |
| **together** | | **0.55** |

- **Aurora** changes its capacity by itself, and [Amazon CloudWatch](https://aws.amazon.com/cloudwatch/){: .tech} recorded it: up to 2 ACU under load, about 0.5 at the end. The last 15 of its minutes are idle: that is how long it waits before it falls asleep. Its disk operations, \$0.20 a million, would add a few cents at most.
- **DynamoDB** writes every order three times, into the table and into two indexes, so a write costs three units while the order is under 1 KB.
- **Deleting** in S3 is free. The network out of AWS, some tens of megabytes, fits into its free 100 GB a month.

Where the money for requests went, stage by stage, in dollars:

| | filling the table | all operations, 1–256 threads | the race | cleaning up |
| --- | --: | --: | --: | --: |
| DynamoDB | 0.019 | 0.047 | under 0.001 | 0.019 |
| S3 Standard | 0.050 | 0.077 | 0.002 | 0 |
| S3 Express | 0.011 | 0.016 | under 0.001 | 0 |

- **The race is almost free**: 20 rounds of 16 updates cost at most a fifth of a cent.
- **Time is more than half of the sum**: Aurora and Atlas are paid by how long they are up. About an hour of the 94 minutes went to cleaning up: 10 000 orders on each of the six storages, deleted one after another over the network. That kept each Aurora awake about ten minutes longer and brought Atlas to its second hour. Now 16 threads clean up at once.
- **Between runs** the AWS resources cost ~\$8 a month while they exist: the public addresses and the passwords of the two Aurora clusters. Atlas costs nothing.

Firestore and Spanner were tried once, on 1 000 orders, and that is not to be compared with the table above. The try cost about \$0.12: \$0.09 for Spanner, which bills its first hour in full, and about \$0.03 for Firestore, paid per request.

## 10. What follows

- **A relational database (Aurora PostgreSQL)** — when you need queries, transactions and SQL. Writes as cheap as in DynamoDB, plus searches on any index. Keep the connection limit and `ANALYZE` after a load in mind. Aurora MySQL is noticeably more expensive on writes here.
- **DynamoDB** — to store and fetch by key, a lot and in parallel. Fast writes, linear growth to hundreds of threads, costs nothing idle. The limits: queries only on keys planned in advance, and an item of at most 400 KB.
- **MongoDB Atlas** — the document model: nested documents, indexes on any field, aggregations, a document of up to 16 MB. On a par with Aurora PostgreSQL in speed: the same 1–3 ms a write, the same thousand operations a second on 64 threads. You pay for the hours of the cluster, not per request.
- **S3** is for large objects that change rarely, not for records updated every second: a write costs 60–90 ms above the network. Express is much faster on reads, but not on writes.
- **A heavy query over the whole table** cannot be sped up with threads in any database. Capacity, an index or an answer computed in advance can.
- **What is not here.** The six conditions are in section 2.

    **Do not pass:**

    - **[Amazon DocumentDB](https://aws.amazon.com/documentdb/){: .tech}** is reachable only from inside a VPC, and a GitHub runner cannot get to it (condition 2).
    - **[Oracle Database](https://www.oracle.com/database/){: .tech}** can be rented by the hour, licence included, but the terms do not let us publish benchmark results: neither Oracle's own nor those for Oracle in Amazon RDS (condition 5).
    - **[Apache Cassandra](https://cassandra.apache.org/){: .tech}** and **[Apache Ignite](https://ignite.apache.org/){: .tech}** on their own are programs for your own servers (condition 1). Ignite as a service, [GridGain Nebula](https://www.gridgain.com/docs/nebula/about/overview){: .tech}, starts at about \$2 an hour, several times the price of our whole run (condition 3).

    **Pass, but are not measured yet,** so there are no numbers for them here:

    - **Firestore** and **[Spanner](https://cloud.google.com/spanner){: .tech}** from Google are the next candidates. Firestore is a direct rival of DynamoDB. It refuses a stale update only when the update goes in a transaction: without one, several threads of our race were told at once that they had won, though only one change was stored. Spanner is a kind that is missing here: an SQL database spread over many machines.
    - **[Azure Cosmos DB](https://azure.microsoft.com/products/cosmos-db){: .tech}** is a rival of DynamoDB from Microsoft.
    - **[Azure SQL Database](https://azure.microsoft.com/products/azure-sql/database){: .tech}** is Microsoft SQL Server as a service, and it can fall asleep after 15 idle minutes, like Aurora. SQL Server on a server of your own does not pass: its licence asks for Microsoft's approval before benchmark results are published.
    - **[Amazon Keyspaces](https://aws.amazon.com/keyspaces/){: .tech}** is Cassandra as a service in AWS, paid per request.
    - **[AlloyDB Express](https://docs.cloud.google.com/alloydb/docs/express-overview){: .tech}** from Google is the closest rival of Aurora PostgreSQL, but it is still a preview.
    - **[Google Cloud Storage](https://cloud.google.com/storage){: .tech}** is a rival of S3, but it takes about one write a second to the same object: our race would measure that limit.

    **[SQLite](https://sqlite.org/){: .tech}** would be a local storage, not a cloud one. That place is taken: from Java the embedded database here is [H2](https://h2database.com/){: .tech}, written in Java itself, while SQLite goes to its native library through a JDBC driver.

    The measurement is easy to repeat and to extend: a new storage is one more class next to the others, and the workflow runs on any GitHub account with its own AWS account. Every cloud storage costs money on every run. If you want to see one of those that pass, measure it yourself or ask us: we will gladly add it, with the cloud bill of those runs paid by whoever asks. This is not an advertisement, only a door left open.

## References

1. [krm-demo/ai-benchmarks](https://github.com/krm-demo/ai-benchmarks/tree/main/aurora-dynamodb-s3): the module `aurora-dynamodb-s3`, the workflows `aurora-benchmark`, `atlas` and `build`. GitHub.
2. [The results of every run, with charts](https://krm-demo.github.io/ai-benchmarks/#crud) and [run 47753846452](https://github.com/krm-demo/ai-benchmarks/actions/runs/47753846452) of December 7, 2026, the source of the numbers in this article. GitHub Pages, GitHub Actions.
3. J. D. C. Little. [A Proof for the Queuing Formula: L = λW](https://doi.org/10.1287/opre.9.3.383). Operations Research, 1961.
4. [Optimistic locking with version number](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBMapper.OptimisticLocking.html). Amazon DynamoDB Developer Guide.
5. [Conditional requests](https://docs.aws.amazon.com/AmazonS3/latest/userguide/conditional-requests.html). Amazon S3 User Guide.
6. [Aurora Serverless v2: scaling to zero ACUs](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/aurora-serverless-v2-auto-pause.html). Amazon Aurora User Guide.
7. [ANALYZE](https://www.postgresql.org/docs/current/sql-analyze.html). PostgreSQL Documentation.
8. [Atlas Administration API](https://www.mongodb.com/docs/api/doc/atlas-admin-api-v2) and [Service Accounts](https://www.mongodb.com/docs/atlas/api/service-accounts/generate-oauth2-token/). MongoDB Atlas Documentation.
9. Terms on publishing benchmarks: [AWS Service Terms](https://aws.amazon.com/service-terms/) (1.8 on AWS itself, 10.3.1 on Oracle in RDS), [Oracle Cloud Services Agreement](https://www.oracle.com/contracts/docs/cloud_csa_online_v062223_us_eng.pdf) (1.3), [Google Cloud Service Specific Terms](https://cloud.google.com/terms/service-terms) (7), [SQL Server 2022 License Terms](https://microsoft.com/en-us/Useterms/Retail/SQLServer2022/SQLServer2022DeveloperExpressEvaluation/Useterms_Retail_SQLServer2022_SQLServer2022DeveloperExpressEvaluation_English.htm), [Microsoft Product Terms for Online Services](https://www.microsoft.com/licensing/terms/product/ForOnlineServices/all).
10. Prices, December 2026: [Aurora](https://aws.amazon.com/rds/aurora/pricing/), [DynamoDB](https://aws.amazon.com/dynamodb/pricing/on-demand/), [S3](https://aws.amazon.com/s3/pricing/), [MongoDB](https://www.mongodb.com/pricing), [Firestore](https://cloud.google.com/firestore/enterprise/pricing), [Spanner](https://cloud.google.com/spanner/pricing).
