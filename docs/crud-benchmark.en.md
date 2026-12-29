# What does the cruiser Aurora dream of?

*Aurora Serverless v2 falls asleep when nobody works with it and wakes up at the first connection. While it is awake, we give it and twelve other storages the same work: create, load, update with a version check, search and delete an order, and take the next ones out of a queue, first on one thread, then on 4, 16, 64 and more. At the end a crowd of pollers empties the full table at once. And we look at what one operation costs and how many of them fit into a second.*

**The short version.** In the run of December 28, 2026, the network to the cloud cost 62–77 ms a request, and most storages hardly showed next to it:

- **Aurora PostgreSQL, DynamoDB and MongoDB Atlas** add 1–4 ms to a write and almost nothing to a read.
- **Aurora MySQL** adds about 7 ms to a write.
- **Spanner and Firestore** add 5–9 ms to a new order, but their update with a version check is two requests, and that adds 73–85 ms.
- **S3 Express and S3 Standard** add 72–100 ms to a write, and most of it is a second trip over the network too.

So from afar the winner is not the faster disk or the bigger cloud, but the storage that does the job in one trip. Section 8 looks at Google against Amazon from there.

**Many threads.** Reads by key scale almost linearly on all eight cloud storages: as many times more threads, as many times more operations a second. The limits showed elsewhere:

- **Spanner** at its smallest size takes no more than about 300 writes a second.
- **Aurora PostgreSQL** on 128 threads gives half of the ideal growth in updates, and one update in a hundred waits almost four times as long as the median.
- **One heavy query over the whole table** hardly gains from threads anywhere but in Firestore.

**A table as a queue.** When all pollers take 10 000 orders at once, DynamoDB is done in 3.5 seconds, Aurora in 4–6, and Firestore is not done in two minutes.

**The price.** The whole run cost about \$0.78, and section 11 counts it storage by storage.

> **How to read the numbers**
>
> - **One run.** Unless the text says otherwise, every number is from [the run of December 28, 2026](https://github.com/krm-demo/ai-benchmarks/actions/runs/52305879391).
> - **Compare on 64 threads.** Every cloud storage has a thread limit, and we set it: 64 for Aurora MySQL, 100 for Atlas, Firestore and Spanner, 128 for Aurora PostgreSQL, 256 for DynamoDB and both S3. So the column "at the thread limit" shows what a storage gives at its own limit, not which one is faster.
> - **A small table.** 10 000 orders test many requests at once, not a lot of data.
> - **The warm-up is not counted.** Before the first measurement every storage goes through all operations on 8 threads, and those numbers are left out of the tables.

Everything else is open: the full report of the run ([summary.md](projects/crud-benchmark/summary.md) and [results.json](projects/crud-benchmark/results.json)), [charts and tables of every run](https://krm-demo.github.io/ai-benchmarks/#crud), and [the code and how to run it](https://github.com/krm-demo/ai-benchmarks#readme).

## 1. What is measured

The entity is an order (`Order`): an id, an owner, a type, a status, accounts and a **version**. Every update names the version it read, and the storage refuses it when the order changed in between. This is *optimistic locking*. The order itself is stored as JSON; what is inside does not matter here, the storage does.

The operations are the same on every storage:

- **ping** — the cheapest request, no data (`SELECT 1`, a read of a key that does not exist): the round trip alone;
- **create** — a new order, ten per owner;
- **load** — an order by its key;
- **update** — a new version of the order, only if the stored version is the one that was read;
- **searches** — by owner (the newest order of a type, all orders, the active ones) and by account;
- **newest per user** — one query over the whole table: the newest order of every owner;
- **delete** — delete by key;
- **take** — the next orders of the queue, up to ten at a time, so that nobody else gets them. This is what a *poller* does, a worker that comes to the table again and again and asks: is there anything for me?

The last one is missing from the letters of CRUD, but sooner or later almost every table of orders gets it: somebody has to carry the orders out. It is a read and a delete in one atomic step, and not every storage has such a step. SQL has `SELECT … FOR UPDATE SKIP LOCKED`, MongoDB and Firestore can take one order at a time, and in DynamoDB, Spanner and S3 it has to be put together from other operations. Section 7 is about how that works.

How each storage refuses a stale update:

| storage | the condition of the write |
| --- | --- |
| SQL | `UPDATE … WHERE id = ? AND version = ?` |
| DynamoDB | `PutItem` with the condition `version = :expected` |
| MongoDB | `updateOne` filtered by `{_id, version}` |
| S3 | `PUT` with the header `If-Match: <ETag>` |

Firestore speaks the protocol of MongoDB and takes the same `updateOne`, but in a transaction (section 9). Spanner is SQL.

A separate check is **the race**: 16 threads update the same order from the same version at the same moment, 20 rounds. Exactly one may win. All thirteen storages passed it, two of them not at the first attempt (section 9).

And *take* has a race of its own: the table is full, and all pollers take orders out of it at once until it is empty. Each order must go to exactly one of them (sections 5 and 7).

## 2. Thirteen storages

**How the cloud ones are chosen.** There are eight. Six stand in AWS, us-east-1 (the Atlas cluster runs there too), and two in Google Cloud, us-east4. Both regions are in Northern Virginia, so the way to them is about the same. A cloud storage may take part when it meets all six conditions:

1. **Managed.** It is a service: there is no server of ours to install and look after.
2. **Reachable.** A GitHub runner gets to it over the internet.
3. **Cheap.** A run costs cents, and between runs the storage costs little or can be deleted.
4. **Refuses a stale update itself.** The condition on the version travels with the write, as in section 1. [Firestore](https://cloud.google.com/firestore){: .tech} passes only with its update in a transaction (section 9).
5. **Open to publishing.** Its terms of use let us show the numbers.
6. **Adds a comparison.** It is a new kind of storage, another engine or storage class of a kind that is already here, or a direct rival from another cloud.

The rule says who may take part, not who already does. Section 12 goes through those who are not here: some do not pass, others pass and have not been measured yet.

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

**Queues are not here.** Kafka, Amazon SQS and their kind know how to *take* better than anyone, but they do not do the rest of the list. Section 7 says more about them.

## 3. Latency and throughput

These are two different things:

- **Latency** is how long one operation waits: the way to the storage and back plus its work, together $T$.
- **Throughput** $X$ is how many operations finish in a second.

Parallelism does not make $T$ shorter: each of $K$ threads still waits for its own answer. But they wait at the same time, and while the storage keeps up, Little's law holds:

$$X(K) = \frac{K}{T}.$$

Hence the **speedup** and the **parallel efficiency**:

$$S(K) = \frac{X(K)}{X(1)}, \qquad E(K) = \frac{S(K)}{K}.$$

While $E \approx 1$, the storage serves $K$ threads as if each were alone. When $S$ stops growing and the latency under load goes up, a limit is found: of the storage, of the connections, or of whoever makes the load.

That is why the benchmark builds a matrix. On a table of 10 000 orders every operation runs on $K$ = 1, 4, 16, 64 threads and at the thread limit of the storage, $\max(100, 20K)$ times in each cell. The limit is 128 threads for Aurora PostgreSQL, 64 for MySQL, 100 for Atlas, Firestore and Spanner, 256 for DynamoDB and both S3. The column $K = 1$ is the latency, the others the throughput.

## 4. One operation: count the trips

The median (p50) of one operation on one thread minus the median of *ping* of the same storage, in milliseconds. This is what the storage adds to one trip over the network:

| | ping | create | load | update | delete | search | take |
| --- | --: | --: | --: | --: | --: | --: | --: |
| 1 Aurora PostgreSQL | 64.8 | +3.6 | −1.3 | +1.1 | +3.9 | +1.6 | +3 |
| 2 DynamoDB | 69.3 | +1.8 | +0.7 | +1.8 | +1.5 | +1.6 | +3 |
| 3 MongoDB Atlas | 68.9 | +2.8 | +0.3 | +2.9 | +2.7 | +0.7 | +5 |
| 4 Aurora MySQL | 68.1 | +6.6 | −1.4 | +6.7 | +6.7 | +0.7 | **+144** |
| 5 Spanner | 66.7 | +4.6 | +0.3 | **+73.2** | **+74.4** | +2.8 | **+72** |
| 6 Firestore | 62.5 | +8.8 | +5.6 | **+85.1** | +12.0 | +13.1 | +16 |
| 7 S3 Express | 70.4 | **+72.5** | +2.8 | **+72.5** | +1.8 | — | **+69** |
| 8 S3 Standard | 77.3 | **+82.3** | +13.8 | **+100.2** | +7.9 | — | **+111** |

*Take* is one poller alone, on average: up to ten orders in one go in both Aurora and in Spanner, one order in the others.

![A town of columns seen from the side: most are flat as tiles, and a few stand as towers, all of them about as high as one more ping or two](figures/crud-benchmark-city-3d.svg)

*Fig. 1.* The same table as a town. Along the front the operations: C create, R load, U update, D delete, Q search, T take. Going back the storages by their numbers from the table, the height is milliseconds above the ping. Blue is AWS, orange Google, black Atlas, which stands in AWS but is not Amazon's.

There are hardly any houses of middle height. Either an operation is a tile, or it is a tower about as high as one more ping, and take in MySQL as two more. The towers are not slow disks. They are **trips over the network**. Here is how many trips one operation takes, without those that only look for candidates:

| | C | R | U | D | Q | T | orders per take |
| --- | --: | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 1 | 1 | 1 | 1 | 1 | 1 | 10 |
| DynamoDB | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| MongoDB Atlas | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| Aurora MySQL | 1 | 1 | 1 | 1 | 1 | **3** | 10 |
| Spanner | 1 | 1 | **2** | **2** | 1 | **2** | 10 |
| Firestore | 1 | 1 | **2** | 1 | 1 | 1 | 1 |
| both S3 | **2** | 1 | **2** | 1 | — | **2** | 1 |

- **An update in Firestore and Spanner** is the statement and the commit. Take a second ping away, and Spanner itself needs 6.5 ms and Firestore 23. In a small trial Firestore updated without a transaction, in one trip: only 15 ms above the ping, but wrong (section 9).
- **A write to S3** is one request, but it travels twice. The AWS client for Java sends the headers first with `Expect: 100-continue` and waits for a "go on" before it sends the body. That saves traffic when S3 refuses a large file. For an order of half a kilobyte it is a trip for nothing (section 9).
- **MySQL takes ten orders in three requests**: `SELECT … FOR UPDATE`, `DELETE`, commit. PostgreSQL packs the same into one statement.
- **What is left is the work of the storage.** One write costs 1–4 ms in PostgreSQL, DynamoDB and Atlas and about 7 in MySQL. A read by key is almost free: differences of 1–2 ms, the negative ones included, are noise.

**How do we know that these are trips?** The runner moves. GitHub places every run anew, and we cannot choose where. In our four complete runs it stood in four different regions of [Microsoft Azure](https://azure.microsoft.com/){: .tech}, while the databases stayed in Virginia:

| the run | where the runner stood | ping to AWS, ms |
| --- | --- | --: |
| December 6 | East US 2, Virginia | 5–16 |
| December 7, the first | Central US, Iowa | 24–43 |
| December 7, the second | West US 3, Arizona | 56–66 |
| December 28, this article | West US, California | 65–77 |

If a write were slow by itself, it would add the same milliseconds in Virginia and in California. If it is a second trip, it grows with the distance:

![An update in milliseconds against the ping in milliseconds: some storages lie along the dotted ray of one ping, the others along or above the ray of two pings](figures/crud-benchmark-trips.svg)

*Fig. 2.* One update (up) against the ping (to the right), both in milliseconds, in the four runs. The dotted rays are one ping and two. PostgreSQL (1), DynamoDB (2) and Atlas (3) lie on the first ray, MySQL (4) a little above it. S3 Express (7) lies almost exactly on the second ray: 17 ms next door, 143 across the country. S3 Standard (8) runs above it by its own work. Spanner (5), which was in this run and in a small trial from Oregon, and Firestore (6) with its only run stand at the second ray too.

Next door to the database, a trip costs 5 ms and nobody counts them. Across a continent, the number of trips is the main thing to know about a storage.

The local storages answer in tens to hundreds of microseconds. Their numbers are for tests, not for a choice.

## 5. Many threads: throughput

Operations a second on $K$ threads. Compare the storages by the column 64: it is the same for all. In the column "at the thread limit" each one runs on its own largest $K$. That $K$ and the speedup $S$ on it stand next to it.

**load**, a read by key:

| | 1 | 16 | 64 | at the thread limit | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 16 | 239 | **939** | 1 847 | 128 | 119× |
| DynamoDB | 14 | 227 | 904 | 3 561 | 256 | 250× |
| MongoDB Atlas | 14 | 221 | 899 | 1 402 | 100 | 97× |
| Aurora MySQL | 15 | 220 | 889 | 889 | 64 | 60× |
| Spanner | 15 | 233 | 934 | 1 462 | 100 | 99× |
| Firestore | 15 | 224 | 866 | 1 416 | 100 | 97× |
| S3 Express | 14 | 218 | 862 | 2 589 | 256 | 190× |
| S3 Standard | 11 | 171 | 672 | 2 226 | 256 | 209× |

**update** with the version check:

| | 1 | 16 | 64 | at the thread limit | K | S |
| --- | --: | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 15 | 227 | 782 | 941 | 128 | 63× |
| DynamoDB | 14 | 221 | **870** | 3 306 | 256 | 236× |
| MongoDB Atlas | 14 | 213 | 812 | 1 159 | 100 | 83× |
| Aurora MySQL | 13 | 202 | 783 | 783 | 64 | 60× |
| Spanner | 7 | 108 | 260 | 278 | 100 | 39× |
| Firestore | 7 | 105 | 386 | 648 | 100 | 96× |
| S3 Express | 7 | 111 | 443 | 1 734 | 256 | 248× |
| S3 Standard | 6 | 84 | 344 | 1 293 | 256 | 234× |

![Operations a second against the number of threads, both axes logarithmic: three solid lines follow the dotted line of ideal growth, two of them fall behind at the end; a line with hollow dots runs lower and bends in the middle; two dashed lines lie almost flat](figures/crud-benchmark-threads.svg)

*Fig. 3.* Operations a second against the number of threads $K$, both axes logarithmic:

- the dotted line is the ideal growth $X(1) \cdot K$;
- the orange line is update in DynamoDB: it follows the dotted line up to 256 threads;
- the blue line is update in Aurora PostgreSQL, the black one in MongoDB Atlas: after 64 threads they fall behind;
- the orange line with hollow dots is update in Spanner: it starts lower, because an update is two requests there, and bends after 16 threads;
- the dashed lines with hollow dots are the query "the newest order of every owner" in Aurora PostgreSQL (blue) and in Atlas (black): they hardly grow.

**take**, all pollers at a full table until it is empty, in orders a second:

| | 1 | at the thread limit | K | S | empty in |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | **147** | 1 607 | 128 | 11× | 5.9 s |
| DynamoDB | 14 | **2 862** | 256 | 206× | **3.5 s** |
| MongoDB Atlas | 14 | 788 | 100 | 58× | 13 s |
| Aurora MySQL | 47 | 2 361 | 64 | 50× | 4.2 s |
| Spanner | 72 | 509 | 100 | 7× | 19 s |
| Firestore | 13 | 65 | 100 | 5× | &gt; 120 s |
| S3 Express | 7 | 371 | 256 | 52× | 27 s |
| S3 Standard | 5 | 406 | 256 | 77× | 25 s |

No order was taken twice, and none was lost. A race that is not over in two minutes is stopped: Firestore had handed out 7 775 orders by then, and its speed is that of the part that was done.

The same updates once more, now one graph behind another and with an ordinary scale upwards. Here a straight line up means nothing special, but it shows who gives how much:

![Eight upright graphs one behind another, like curtains on a stage: the two orange ones in front stay low, the last blue one at the back rises far above all](figures/crud-benchmark-update-3d.svg)

*Fig. 4.* Updates a second (up) against the number of threads (to the right), the lowest storage in front. The numbers and colours are those of Fig. 1, the last point of each graph carries its value.

**Reads met no limit.** The speedup is almost the number of threads, and on 64 threads all but S3 Standard give about 900 reads a second. At the thread limit DynamoDB gives the most because its limit is 256, not because it is faster. The ceiling here is ours: one runner, 256 threads, 128 connections to PostgreSQL, 100 to Atlas, Firestore and Spanner, 64 to MySQL.

**Writes did, in two places:**

- **Spanner** grows up to 16 threads and then stops: 278 updates a second on 100 threads, and one update takes 359 ms instead of 140. New orders stop at 334 a second, deletes at 179. This is the limit of its smallest size.
- **Aurora PostgreSQL** gives 941 updates a second on 128 threads, half of the ideal growth: $E \approx 0.5$. This is a machine of 2 ACU. Atlas with its 2 vCPU still holds $E \approx 0.8$ on 100 threads.

**How long do the slowest wait?** The median does not show them. Half of the requests are faster than p50, and one in a hundred is slower than p99. One update, in milliseconds, on 64 threads and at the thread limit:

| | 64: p50 | 64: p99 | limit: p50 | limit: p99 | K |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 76 | 102 | 101 | 388 | 128 |
| DynamoDB | 71 | 76 | 70 | 81 | 256 |
| MongoDB Atlas | 77 | 85 | 83 | 105 | 100 |
| Aurora MySQL | 80 | 93 | 80 | 93 | 64 |
| Spanner | 229 | 337 | 359 | 411 | 100 |
| Firestore | 148 | 175 | 146 | 163 | 100 |
| S3 Express | 140 | 146 | 141 | 160 | 256 |
| S3 Standard | 176 | 228 | 176 | 238 | 256 |

The two limits look different from the inside. In Aurora PostgreSQL the median grows from 76 ms on 64 threads to 101 on 128, but one update in a hundred waits 388 ms or longer: a few pay for all. In Spanner everybody waits: the median itself has grown from 140 ms on one thread to 359, and p99 is not far above it, 411. DynamoDB shows nothing of the kind even on 256 threads: 70 and 81.

Reads by key stay even at the thread limit too, with one clear exception: in S3 Express on 256 threads the median is 74 ms and p99 is 299.

The longest wait among the four operations is a delete in Spanner: p99 is 1 696 ms on 64 threads and 1 825 on 100, with medians of 293 and 506.

<details markdown="1"><summary>Create, load, update and delete: p50, p95 and p99</summary>

Each cell is p50 / p95 / p99 in milliseconds. On one thread there are only 100 operations behind a cell, so a single one of them decides its p99. On 64 threads there are 1 280, and at the thread limit up to 5 120. The other thread counts and the searches are in [results.json](projects/crud-benchmark/results.json).

| | K | create | load | update | delete |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 1 | 68 / 70 / 75 | 64 / 64 / 96 | 66 / 67 / 72 | 69 / 71 / 92 |
| Aurora PostgreSQL | 64 | 102 / 202 / 228 | 64 / 67 / 75 | 76 / 97 / 102 | 70 / 191 / 302 |
| Aurora PostgreSQL | 128 | 90 / 113 / 121 | 65 / 69 / 83 | 101 / 293 / 388 | 77 / 102 / 147 |
| DynamoDB | 1 | 71 / 73 / 74 | 70 / 71 / 75 | 71 / 73 / 74 | 71 / 73 / 76 |
| DynamoDB | 64 | 71 / 73 / 77 | 69 / 71 / 74 | 71 / 73 / 76 | 71 / 72 / 74 |
| DynamoDB | 256 | 70 / 75 / 80 | 69 / 74 / 80 | 70 / 73 / 81 | 70 / 73 / 76 |
| MongoDB Atlas | 1 | 72 / 72 / 73 | 69 / 69 / 69 | 72 / 72 / 73 | 72 / 72 / 73 |
| MongoDB Atlas | 64 | 75 / 78 / 80 | 68 / 70 / 72 | 77 / 83 / 85 | 72 / 79 / 83 |
| MongoDB Atlas | 100 | 80 / 84 / 86 | 68 / 71 / 72 | 83 / 93 / 105 | 79 / 87 / 92 |
| Aurora MySQL | 1 | 75 / 93 / 117 | 67 / 67 / 67 | 75 / 100 / 118 | 75 / 82 / 89 |
| Aurora MySQL | 64 | 86 / 111 / 112 | 68 / 82 / 100 | 80 / 93 / 93 | 88 / 151 / 198 |
| Spanner | 1 | 71 / 78 / 84 | 67 / 71 / 93 | 140 / 148 / 149 | 141 / 151 / 167 |
| Spanner | 64 | 201 / 325 / 502 | 66 / 71 / 76 | 229 / 316 / 337 | 293 / 962 / 1 696 |
| Spanner | 100 | 262 / 488 / 507 | 66 / 75 / 81 | 359 / 397 / 411 | 506 / 889 / 1 825 |
| Firestore | 1 | 71 / 74 / 75 | 68 / 70 / 72 | 148 / 152 / 155 | 74 / 78 / 90 |
| Firestore | 64 | 71 / 78 / 86 | 68 / 73 / 84 | 148 / 156 / 175 | 73 / 79 / 96 |
| Firestore | 100 | 74 / 81 / 117 | 67 / 72 / 77 | 146 / 155 / 163 | 74 / 81 / 100 |
| S3 Express | 1 | 143 / 144 / 144 | 73 / 74 / 75 | 143 / 144 / 144 | 72 / 73 / 73 |
| S3 Express | 64 | 140 / 144 / 147 | 72 / 76 / 81 | 140 / 144 / 146 | 71 / 73 / 74 |
| S3 Express | 256 | 141 / 147 / 153 | 74 / 140 / 299 | 141 / 150 / 160 | 71 / 73 / 79 |
| S3 Standard | 1 | 160 / 166 / 190 | 91 / 102 / 135 | 178 / 191 / 210 | 85 / 89 / 97 |
| S3 Standard | 64 | 163 / 180 / 204 | 90 / 100 / 114 | 176 / 196 / 228 | 86 / 96 / 223 |
| S3 Standard | 256 | 163 / 180 / 199 | 90 / 101 / 116 | 176 / 206 / 238 | 87 / 98 / 227 |

</details>

**Take is the hardest test of the three.** Updates went to different orders, while pollers all want the same ones, the next in the queue. Alone, PostgreSQL is ten times faster than DynamoDB, because it takes ten orders in one trip. In a crowd DynamoDB overtakes it, because its pollers do not meet. Firestore, which grew 96 times on updates, grows only 5 times here. Section 7 explains why.

For choosing a storage this gives a simple rule. If the client can keep many requests in flight, the network latency almost stops being a problem. How many operations a second you get is decided by the number of requests in flight and by the price of one write from section 4.

## 6. Where parallelism does not help

"The newest order of every owner" is one query over the whole table: `DISTINCT ON` in PostgreSQL, `ROW_NUMBER() OVER (PARTITION BY …)` in MySQL, `$sort` and `$group` in MongoDB and Firestore, `ANY_VALUE(… HAVING MAX …)` in Spanner. It is not a lookup by key but work for the database's processor:

| | 1 thread | 16 | at the thread limit | K | p50 at the limit |
| --- | --: | --: | --: | --: | --: |
| Aurora PostgreSQL | 8.1 | 16 | 17 | 128 | 6.9 s |
| Aurora MySQL | 9.7 | 26 | 23 | 64 | 1.6 s |
| MongoDB Atlas | 5.7 | 26 | 35 | 100 | 2.6 s |
| Firestore | 2.6 | 29 | 87 | 100 | 0.8 s |
| Spanner | 6.4 | 38 | 22 | 100 | 1.3 s |

![Five upright graphs one behind another: four stay low, and the orange one at the back climbs to the top](figures/crud-benchmark-newest-3d.svg)

*Fig. 5.* The same query, times a second (up) against the number of threads. From the front: Aurora PostgreSQL (1), Spanner (5), Aurora MySQL (4), Atlas (3) and Firestore (6).

In the first three and in Spanner the throughput stands still or even falls, and the wait grows to seconds: the queries just queue up for the processor. This is what a real limit looks like. To move it you need capacity, an index or an answer computed in advance, not threads.

Firestore is the exception. Alone it is the slowest, 0.4 s a query, but on 100 threads it gives the most, 87 a second: there is no machine of a fixed size behind it. The price is elsewhere: every query reads all 10 000 orders, and every read is billed (section 11).

## 7. Taking orders: a table as a queue

An order is written down by one program and carried out by another. The second one runs in many copies, so that one slow order does not hold up the rest and one dead copy does not stop the work. Each copy is a **poller**. It asks the storage for the next orders, does them and comes back. Nobody pushes work at it, so it never gets more than it can carry.

The whole difficulty is in one phrase: *the next orders*. Everybody wants the same ones.

**Attempt one: read, then mark.** `SELECT` ten orders, then `UPDATE` them as taken. Two pollers read the same ten before either has marked them, and one order is carried out twice.

**Attempt two: lock.** `SELECT … FOR UPDATE` locks the rows it reads. Now nobody gets an order twice, but the second poller stops at the first locked row and waits. Then the third one waits for the second. A hundred pollers work like one.

**Attempt three: step over.** `SKIP LOCKED` tells the database not to wait for a locked row but to look at the next one. Every poller gets ten orders of its own at once. In PostgreSQL the whole *take* is one statement and one trip:

```sql
WITH next AS (
    SELECT id AS next_id FROM orders
    ORDER BY id LIMIT 10
    FOR UPDATE SKIP LOCKED
)
DELETE FROM orders USING next
WHERE id = next_id
RETURNING *;
```

![On the left six rows with one block each, going down like stairs, and dashed lines in front of the blocks; on the right six rows, each full of blocks from the start](figures/crud-benchmark-skip-locked.svg)

*Fig. 6.* A sketch, not a measurement: six pollers, time to the right. On the left `FOR UPDATE`: one works, the others wait (dashed). On the right `FOR UPDATE SKIP LOCKED`: everybody works.

The PostgreSQL manual warns that skipping gives an inconsistent view of the data and names the one place where that is fine: a table that serves as a queue. How much it is worth, we measured by running both ways, in orders a second:

| | pollers | skipping | waiting |
| --- | --: | --: | --: |
| Aurora PostgreSQL | 128 | **1 607** | 789 |
| Aurora MySQL | 64 | **2 361** | 71 |

MySQL needs three trips, and the rows stay locked for two of them, about 140 ms for ten orders. Hence about 70 orders a second for those who wait, however many pollers there are: 9 210 orders in the two minutes that we allowed. PostgreSQL locks for the time of one short statement, and there waiting costs only half of the speed.

**Those who have no such step** get by in different ways:

- **MongoDB and Firestore** have `findOneAndDelete`: take one order and get it back. In Atlas the pollers part ways inside the server. In Firestore it seems that everyone reaches for the same first orders: by the time of its answers only about five of the hundred were at work at any moment. What held the others back, we did not find out.
- **DynamoDB, S3 and Spanner** can only refuse the one who came too late. A poller looks for candidates without a lock (`Scan`, `LIST`, `SELECT`) and then deletes on the condition that the order is still there. So that they do not all crowd at the same end, each begins with its own part of the table and then helps the others. In DynamoDB 1 136 attempts were in vain, in Spanner 5 131.

**To take is to delete.** That is how we did it here: it needs no extra column, and even S3 can take part. But if a poller dies with ten orders in its hands, they are gone. A real queue gives an order out *on lease*: it is hidden for half a minute, say, and comes back by itself unless the poller reports that it is done. In SQL this is one more column, `visible_at`, and an `UPDATE` in place of the `DELETE`, with the same `SKIP LOCKED`.

### An emptied table is not an empty one

A queue has a trap that a test on a fresh table does not show. Fill a table with a million orders, delete them all, and it can be slower than on the day it was created, though there is nothing in it. We have not measured this.

<details markdown="1"><summary>Why this happens and what helps</summary>

In Oracle this is known as the **high-water mark**: the mark on the wall after a flood. A full scan reads all blocks up to the highest one that has ever been in use, the empty ones included, and `DELETE` does not lower the mark. PostgreSQL has no such mark, but it has the same illness, *bloat*. `DELETE` does not remove a row, it only marks it as dead, because an older transaction may still need it. Until `VACUUM` comes by, the dead rows stay in the table and in the index. And a poller that asks for the oldest orders starts at exactly the end where all the dead ones lie. MySQL also marks first and cleans up later, and its manual warns of the same.

What helps:

- let the cleaning keep up: set `autovacuum` for a queue table to come much earlier than the default, and keep no transaction open for long, since it holds back the cleaning for everyone;
- when the queue is really empty, `TRUNCATE` puts it back to its first day, while a mass `DELETE` does not;
- when it has already happened, rebuild: `VACUUM FULL` or `REINDEX` in PostgreSQL, `OPTIMIZE TABLE` in MySQL, `SHRINK SPACE` in Oracle;
- or cut the table into partitions by day and drop yesterday's whole.

Our table goes from full to empty once, in seconds. An honest test would fill it and empty it many times and compare the last round with the first.

</details>

### Better no crowd at all

Ten thousand orders ready at the same instant is the worst that can happen to a queue. We made it on purpose. In life orders often have a *time slot*: carry them out between two and four at night. Then we may choose when each one is due, and the crowd need not form.

Ten thousand orders spread over two hours are 1.4 orders a second. A single poller would do on any of the eight storages, even on S3 Standard with its 5 a second. The question is only how to spread them. There are three ways, and [an article about frogs](golden-frogs.en.md#s4) goes through them:

- **at random** — simple, but random points clump;
- **by halving** — $0, \frac12, \frac14, \frac34, \frac18, \dots$, every new one into the middle of a gap;
- **by the golden ratio** — every next one a step of $0.618\ldots$ of the slot further, around and around.

Let the pollers have 5% of strength to spare, and count how many orders are waiting at each moment:

![Three upright graphs one behind another: two narrow ribbons in front and a jagged mountain range behind them](figures/crud-benchmark-slot-3d.svg)

*Fig. 7.* Orders waiting (up) through a slot of two hours, calculated for 10 000 orders. In front the golden points (1), then halving (2), then random ones (3): one draw, with a peak that is typical of 500 draws.

With golden points and with halving there are always fewer than two. With random ones the queue reaches about 44, and the last in it waits half a minute. All three have the same average load. So before you buy a faster storage for a queue, look at who made the crowd. Why halving pulses while the golden step does not, is in [the sequel](golden-fields.en.md#s1).

### Where are the real queues?

There are systems built for nothing but this, and to compare *take* honestly one would have to measure them:

- [Apache Kafka](https://kafka.apache.org/){: .tech} is a log that is only appended to. A topic is cut into partitions, and in a *consumer group* each partition is read by one consumer, which remembers how far it got. Taking an order deletes nothing, so ten groups can read the same log. Since version 4.2 *share groups* are ready for production too: there several consumers work on one partition and confirm every record by itself, like in a queue.
- [Amazon SQS](https://aws.amazon.com/sqs/){: .tech} is the queue of AWS as a service. One request takes up to ten messages and hides them from the others, for 30 seconds unless told otherwise. Whoever is done deletes the message.
- [Google Cloud Pub/Sub](https://cloud.google.com/pubsub){: .tech} does the same in Google Cloud: a message that is not confirmed in time is delivered again.
- [PGMQ](https://github.com/pgmq/pgmq){: .tech} is a queue inside PostgreSQL. It is not a separate storage but ordinary tables and a set of functions, and its `read` is built on the same `FOR UPDATE SKIP LOCKED` as ours, plus the lease. It would run on the engine that we have measured already.

They are not in our table for one reason: they do one operation of our list brilliantly and most of the others not at all.

| | create | load by id | update | delete | search | take |
| --- | --- | --- | --- | --- | --- | --- |
| Kafka | append | — | — | by age | — | **yes** |
| Amazon SQS | send | — | — | what you took | — | **yes** |
| Pub/Sub | publish | — | — | confirm | — | **yes** |
| PGMQ | send | — | — | by id | — | **yes** |

A message is written once and never changed. "What is the status of order 42?" and "cancel it, unless it has changed" are not questions to a queue. That is why the two live side by side: the order in a database, and in the queue only its id. PGMQ is the border case, since its tables lie in PostgreSQL and plain SQL can do anything with them, only past its own functions.

So queues deserve a race of their own, where the rules are theirs: how many messages a second, how long from sending to taking, how many come twice. Perhaps that will be the next benchmark.

## 8. Google against Amazon, and where is Microsoft?

At first sight Amazon wins. In Fig. 4 both of Google's graphs lie in front, at the very bottom, and in the race of pollers Firestore comes last of all. The reason is not the one that comes to mind first.

- **It is not the distance.** Firestore has the shortest ping of all eight, 62.5 ms.
- **It is not the reading.** On 64 threads Spanner gives 934 reads a second and Firestore 866, Aurora and DynamoDB 889–939.
- **It is the trips.** Both change an order in a transaction, a statement and a commit. DynamoDB and Aurora PostgreSQL put the condition into the request itself. Take the second trip away, and Spanner is as quick as MySQL. An application that lives in the same region as its database would see 5 ms of difference, not 70.
- **It is the size we bought.** Spanner stops at 278 updates a second on a tenth of a node. Google itself says that an instance below a whole node is for light work. This is the limit of our wallet and not of Spanner.
- **It is the queue.** Spanner has no `SKIP LOCKED`, and in Firestore most of the pollers waited, we don't know for what. This one is real: neither is a good queue.

And in one test Google wins by far: the heavy query of section 6 gives 87 answers a second in Firestore, more than twice the second best.

**Besides, we did not compare like with like.** The nearest relative of Spanner at Amazon is Aurora DSQL, not Aurora PostgreSQL. The pairs would be these:

| kind | Amazon | Google | Microsoft |
| --- | --- | --- | --- |
| PostgreSQL | **Aurora PostgreSQL** | Cloud SQL, AlloyDB | Azure Database for PostgreSQL |
| keys and documents | **DynamoDB** | **Firestore** | Cosmos DB |
| objects | **S3** | Cloud Storage | Blob Storage |
| queue | SQS | Pub/Sub | Service Bus |

In bold those who are in this article.

**What would [Cloud SQL for PostgreSQL](https://cloud.google.com/sql){: .tech} show?** Very likely almost the same as Aurora PostgreSQL. Our code would not change by a letter: the same SQL, the same planner, the same `SKIP LOCKED`, the same number of trips, and from California the trips are nearly everything. But not *literally* the same, and the difference is more than processor, memory and disk. Aurora took the upper half of PostgreSQL and replaced the lower one. Instead of writing pages to a disk it sends only the log of changes to a storage of its own, six copies in three availability zones. Cloud SQL is an ordinary PostgreSQL on a network disk, with a second copy in another zone if you ask for it. So reads and searches should match, and we would look for a difference where the storage works: in the milliseconds of a commit, in the number of writes a second, and in what happens when a zone fails. This is a forecast, not a measurement.

**And Microsoft?** Our load comes from GitHub, GitHub belongs to Microsoft, and all four runs of section 4 started in Azure. So a database in Azure would play at home? Only by luck. It would have to stand in the same region as the runner, and the runner is in Virginia one day and in California the next. Nor is it always Azure any more: GitHub now runs Linux jobs in Amazon's cloud too, and our small trial of Google's two storages, that same morning, did start there, in Oregon: Amazon measured Google. That is why every table here begins with the ping and goes on without it.

[Azure SQL Database](https://azure.microsoft.com/products/azure-sql/database){: .tech}, which is Microsoft SQL Server as a service, [Azure Cosmos DB](https://azure.microsoft.com/products/cosmos-db){: .tech}, [Azure Database for PostgreSQL](https://azure.microsoft.com/products/postgresql){: .tech} and [Azure Blob Storage](https://azure.microsoft.com/products/storage/blobs){: .tech} make a full set for a third cloud in this table. Its queues, [Service Bus](https://azure.microsoft.com/products/service-bus){: .tech} and [Event Hubs](https://azure.microsoft.com/products/event-hubs){: .tech}, which speaks the protocol of Kafka, would go to the race of the queues. Perhaps another benchmark will measure them.

## 9. Four findings on the way

**S3 Standard let two winners through.** An update in S3 is a `PUT` with `If-Match: <ETag>`, and S3 itself refuses it when the object has changed. But the ETag of S3 Standard is the MD5 of the content. At first the version was only in the object's metadata, and metadata is not part of the ETag. When the winner of a race wrote the same order once more (ACTIVE → ACTIVE), the bytes did not change, the ETag stayed the same — and the next thread with the old ETag won too. This is the classic ABA problem: 5 rounds of 20 had two winners each. Now the version is inside the body of the object, and every write changes the bytes. S3 Express was not affected: its ETag is not an MD5. The lesson: `If-Match` is an optimistic lock only when every write changes the content.

**Firestore told several threads that they had won.** The same `updateOne` with the version in its filter that works in MongoDB let up to 16 threads of 16 win a round in Firestore: all were told that their update was done, though only one change was stored. In a transaction exactly one wins, in all 20 rounds. The price is a second request, the commit. The lesson: the same protocol does not mean the same guarantees, so race a compatible storage too.

**S3 asks for permission before every order.** A write to S3 Express cost 72.5 ms above the ping, and the storage that promises single-digit milliseconds looked slow. The run from Virginia gave it away: there the same write cost 10 ms above the ping. A cost that changes with the distance is not the storage but the road. The client we use, the AWS SDK for Java with its Apache HTTP client, sends `Expect: 100-continue` with every `PUT` and waits for the answer. The setting `expectContinueEnabled(false)` should save that trip. We have not run it that way yet, so the tables show what the client does out of the box. The lesson: before you call a storage slow, count the trips.

**PostgreSQL did not know that the table had grown.** On 10 000 orders the searches in the embedded PostgreSQL fell under load to ~350 operations a second, where 1 000 orders had given ~5 000. Right after a bulk insert the planner has no statistics yet and picks the plan for an almost empty table. `ANALYZE` after the load brought back ~16–20 thousand. In real life autovacuum would do it, a little later. If a test or a migration loads data and reads it right away, call `ANALYZE` yourself.

## 10. How it runs

![A sequence diagram: seven participants across, ten numbered steps down; most arrows start at the second one, and a frame in the middle holds the exchange with three clouds](figures/crud-benchmark-sequence.svg)

*Fig. 8.* One run, time goes down. Across: A whoever starts it, B the runner of GitHub, C AWS, D MongoDB Atlas, E Google Cloud, F the archive on GitHub Pages, G the AI that reads the report. The steps:

1. A press of a button starts the workflow on a fresh runner.
2. The runner asks for an Atlas cluster first, because it takes the longest.
3. In AWS it creates what is missing and opens the ports to itself alone.
4. In Google Cloud it creates Spanner. The empty Firestore database is there already.
5. The benchmark (the frame): every storage in turn, about 290 000 measured operations in the clouds.
6. Spanner is deleted.
7. The ports are closed.
8. The Atlas cluster is deleted. Steps 6–8 happen even when the run fails.
9. The report goes to the archive.
10. Only now the AI comes in: it reads the report.

- **Locally, without the cloud.** `mvn -B verify -Dbench.orders=1000` in the module `aurora-dynamodb-s3` ([Maven](https://maven.apache.org/){: .tech}, Java 21, [JUnit](https://junit.org/){: .tech}). All local storages run, MySQL when Docker is there. The report appears in `target/benchmark/summary.md`.
- **Everything, the cloud included,** is the workflow `aurora-benchmark` ([GitHub Actions](https://github.com/features/actions){: .tech}), started by hand:
    - when the AWS resources are missing, it creates them ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, about 10 minutes);
    - it signs in to AWS through GitHub's OIDC with no stored keys and opens the database ports only for the IP of its runner;
    - it signs in to Google Cloud the same way. An empty Firestore database stands there all the time, and Spanner is created right before the measurement;
    - its very first step asks for an Atlas cluster through the [Atlas Administration API](https://www.mongodb.com/docs/api/doc/atlas-admin-api-v2){: .tech}, while the rest gets ready. The database user and the IP access are made for the run and expire by themselves. The cluster and Spanner are always deleted at the end, even when the run fails;
    - after the run it puts `summary.md` and `results.json` into the [archive on GitHub Pages](https://krm-demo.github.io/ai-benchmarks/).
- **From a laptop against the same AWS** — the script `scripts/bench-aws.sh`: it opens the ports for its own IP and closes them at the end. Your home internet then goes into the numbers, and writes under load hit your upload bandwidth.
- **Cost.** Section 11 counts it. A run is worth repeating when something has changed: the code, the region, the capacity, a cloud release.

## 11. What the run cost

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
| **together** | with Firestore at its most | **0.78** |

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

<details markdown="1"><summary>And what did the AI cost?</summary>

The benchmark and this article were written with [Claude Code](https://claude.com/product/claude-code){: .tech}, so here is that bill as well. *Tokens* are the pieces of text that a language model reads and writes. Two sessions of December 28 added Firestore, Spanner and the race of the pollers, started the full run and went through its results:

| session | written | read anew | read again | \$ |
| --- | --: | --: | --: | --: |
| Firestore and Spanner | 151 000 | 1.3 million | 42 million | 22.5 |
| the pollers, the full run, its results | 160 000 | 1.3 million | 42 million | 22.7 |
| **together** | **310 000** | **2.6 million** | **84 million** | **45.2** |

The dollars are the sessions' own estimate at the price list for programs. With a subscription nobody sends such a bill. Not counted: the first version of the benchmark from the beginning of December, the conversations around it, and this article. Its text and graphs had cost about \$30 more before their last rework.

- **Almost everything is reading again.** At every step the model goes through the whole conversation so far. That is cheap by the piece and adds up.
- **The run itself took no tokens.** For 49 minutes a script worked, not a model: 290 000 operations, and nobody thinks about any of them. The model gets the finished report, 65 KB. The full log of the run is 557 KB.
- **It is the script that saves, not GitHub.** The same script on a laptop would save as much. GitHub adds a clean machine every time, a log that anyone can check, and [free minutes](https://docs.github.com/en/billing/concepts/product-billing/github-actions) for a public repository. And the model need not wait: it can be woken when the run is over.

So a run costs \$0.78 and writing it cost some sixty times more. That is why it pays to have the AI write a program that measures, and not to have it measure by hand: the program can be started again tomorrow for the same 78 cents.

</details>

## 12. What follows

**What these numbers can tell you, and what they cannot.** They help to narrow the choice: which storage does your job in one trip, what a version check costs, and where threads stop helping. Three things they do not tell:

- **How a large table behaves** under a long mixed load. Ours has 10 000 orders, and the operations run one kind after another, not all at once.
- **What you will pay a month.** \$0.78 is the price of the run. An application also pays for stored data, for hours and for its own mix of requests.
- **Which of the last two to take.** When two are left, run the same test in your own region, with your own data and table size (section 10).

What the run does show:

- **A relational database (Aurora PostgreSQL)** — when you need queries, transactions and SQL. Writes as cheap as in DynamoDB, plus searches on any index. Keep the connection limit and `ANALYZE` after a load in mind. Aurora MySQL adds a few milliseconds more to a write.
- **DynamoDB** — to store and fetch by key, a lot and in parallel. Fast writes, linear growth to hundreds of threads, costs nothing idle. The limits: queries only on keys planned in advance, and an item of at most 400 KB.
- **MongoDB Atlas** — the document model: nested documents, indexes on any field, aggregations, a document of up to 16 MB. On a par with Aurora PostgreSQL in speed: the same 1–4 ms a write, the same 800–900 operations a second on 64 threads. You pay for the hours of the cluster, not per request.
- **Firestore** — the same document model without a cluster: paid per request, costs nothing idle. Reads grow linearly to 100 threads. An update with a version check has to go in a transaction, that is, two requests, and a query over the whole table is paid by everything it reads. It is no queue for a crowd of pollers.
- **Spanner** — SQL that grows by adding machines. At the smallest size it reads on a par with Aurora, but stops at about 300 writes a second: more writes need more processing units. It never sleeps and is paid for as long as it exists.
- **S3** is for large objects that change rarely, not for records updated every second. From afar a write is two trips with the client as it comes; next door S3 Express wrote an order in 17 ms and S3 Standard in 42, against 7 in Aurora PostgreSQL.
- **A queue of orders** — DynamoDB or a relational database with `SKIP LOCKED`: 10 000 orders in 3.5–6 seconds. Without `SKIP LOCKED` extra pollers mostly wait. Keep the table clean, and spread the orders over the time slot when you may.
- **Far from the database, count the trips.** One statement that does the whole job beats a faster disk. Better still, put the program next to the database.
- **A heavy query over the whole table** gains little from threads in a database of a fixed size. Capacity, an index or an answer computed in advance can.

**What is not here.** Thirteen storages are far from all. Some of the others do not pass the six conditions of section 2, and some pass but have not been measured yet.

<details markdown="1"><summary>Who is missing, and why</summary>

**Do not pass:**

- **[Amazon DocumentDB](https://aws.amazon.com/documentdb/){: .tech}** is reachable only from inside a VPC, and a GitHub runner cannot get to it (condition 2).
- **[Oracle Database](https://www.oracle.com/database/){: .tech}** can be rented by the hour, licence included, but the terms do not let us publish benchmark results: neither Oracle's own nor those for Oracle in Amazon RDS (condition 5).
- **[Apache Cassandra](https://cassandra.apache.org/){: .tech}** and **[Apache Ignite](https://ignite.apache.org/){: .tech}** on their own are programs for your own servers (condition 1). Ignite as a service, [GridGain Nebula](https://www.gridgain.com/docs/nebula/about/overview){: .tech}, starts at about \$2 an hour, more than twice the price of our whole run (condition 3).

**Pass, but are not measured yet,** so there are no numbers for them here:

- **Cloud SQL for PostgreSQL** from Google is the plain counterpart of Aurora PostgreSQL (section 8).
- **Azure Cosmos DB** is a rival of DynamoDB and Firestore from Microsoft.
- **Azure SQL Database** is Microsoft SQL Server as a service, and it can fall asleep after 15 idle minutes, like Aurora. SQL Server on a server of your own does not pass: its licence asks for Microsoft's approval before benchmark results are published.
- **[Amazon Keyspaces](https://aws.amazon.com/keyspaces/){: .tech}** is Cassandra as a service in AWS, paid per request.
- **[AlloyDB Express](https://docs.cloud.google.com/alloydb/docs/express-overview){: .tech}** from Google is the closest rival of Aurora PostgreSQL, but it is still a preview.
- **[Google Cloud Storage](https://cloud.google.com/storage){: .tech}** is a rival of S3, but it takes about one write a second to the same object: our race would measure that limit.

**Another race:** Kafka, Amazon SQS, Google Cloud Pub/Sub and PGMQ are queues. They meet conditions of their own, but not our list of operations (section 7).

**[SQLite](https://sqlite.org/){: .tech}** would be a local storage, not a cloud one. That place is taken: from Java the embedded database here is [H2](https://h2database.com/){: .tech}, written in Java itself, while SQLite goes to its native library through a JDBC driver.

</details>

The measurement is easy to repeat and to extend: a new storage is one more class next to the others, and the workflow runs on any GitHub account with its own AWS account; Atlas and Google Cloud can be left out. Every cloud storage costs money on every run. If you want to see one of the storages that pass but are not here, measure it yourself or ask us: we will gladly add it, with the cloud bill of those runs paid by whoever asks. This is not an advertisement, only a door left open.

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
11. Queues: [Apache Kafka: Design](https://kafka.apache.org/43/design/design/), [Kafka 4.2.0 Release Announcement](https://kafka.apache.org/blog/2026/02/17/apache-kafka-4.2.0-release-announcement/), [ReceiveMessage](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/APIReference/API_ReceiveMessage.html) of Amazon SQS, [Subscription overview](https://docs.cloud.google.com/pubsub/docs/subscription-overview) of Pub/Sub, [the functions of PGMQ](https://pgmq.github.io/pgmq/api/sql/functions).
12. After the deletes: [Routine Vacuuming](https://www.postgresql.org/docs/current/routine-vacuuming.html), PostgreSQL Documentation; [InnoDB Multi-Versioning](https://dev.mysql.com/doc/refman/8.0/en/innodb-multi-versioning.html), MySQL Reference Manual; [Table High-Water Marks](https://relationaldbdesign.com/advanced-oracle-tuning/module2/table-high-water-marks.php) in Oracle.
13. Under the storages: [Introducing the Aurora Storage Engine](https://aws.amazon.com/blogs/database/introducing-the-aurora-storage-engine), [Cloud SQL: About high availability](https://docs.cloud.google.com/sql/docs/postgres/high-availability), [Spanner: Compute capacity](https://docs.cloud.google.com/spanner/docs/compute-capacity), [S3Configuration](https://docs.aws.amazon.com/java/api/latest/software/amazon/awssdk/services/s3/S3Configuration.html) of the AWS SDK for Java.
14. [GitHub-hosted runners](https://docs.github.com/en/actions/concepts/runners/github-hosted-runners): the clouds they run in. GitHub Docs.
15. [Claude Code](https://claude.com/product/claude-code) by Anthropic, the AI that helped to write the benchmark and to analyze its results. Which model it was, the co-author line of [each commit](https://github.com/krm-demo/krm-demo-org-site/commits/main/docs/crud-benchmark.en.md) says.
16. [Gemini Helium](https://blog.google/innovation-and-ai/models-and-research/gemini-models/introducing-gemini-helium/) by Google read the version with the numbers of December 7 and then a draft of this one, and commented on both in December 2026. Its remarks led to the box "How to read the numbers", to the table of the slowest requests in section 5 and to the opening of section 12.
