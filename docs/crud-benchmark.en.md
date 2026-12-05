# CRUD on a versioned entity: one scenario, six storages

*How long does one create, load, update, search or delete of a versioned entity take in a concrete storage? One test runs the same scenario on six of them and writes a report that explains itself. The numbers live in that report, on the summary page of the latest run.*

**The short version.** Open the [runs of the workflow `manual-tests`](https://github.com/krm-demo/ai-plans-instr/actions/workflows/manual-tests.yml) in the repository [ai-plans-instr](https://github.com/krm-demo/ai-plans-instr), click the newest successful run and scroll to its summary. The table there is the median time of one operation on every storage, with what each line means, the slower percentiles and what the run cost in AWS. The workflow is started by hand, so the report is as fresh as the last run.

## 1. What is measured

The entity is a business record with an id, an owner and a **version**: every update must name the version it read, and the storage refuses it when the record changed in between (*optimistic locking*). The plans of a cash sweep (`PlanInstructions`) are such records, and so are their executions; the benchmark uses the plans, but only the storage matters here, not what is inside the record.

The scenario is the same on every storage, one operation at a time:

| Step | What it does |
| --- | --- |
| ping | the cheapest request, with no data: the round trip alone |
| create | N new records (10,000 by default), ten per owner |
| load by id | each of them |
| update | each of them, with the version check |
| search | per owner: the newest record of a type, all records, the active ones, the records of an account |
| newest per owner | one query over all owners (`DISTINCT ON`, or a window function) |
| delete | each of them |

So the report gives **latencies of single requests**, not throughput: with many clients in parallel every one of these storages does much more per second. A cloud line minus the *ping* of the same run is the storage itself, without the network.

## 2. The storages

| Where | Storage | Why it is there |
| --- | --- | --- |
| local, in the JVM of the test | [H2](https://h2database.com/){: .tech} | the classic database for tests |
| local | embedded [PostgreSQL](https://www.postgresql.org/){: .tech} ([Zonky](https://github.com/zonkyio/embedded-postgres){: .tech}) | runs the real code: JSONB, the [Flyway](https://www.red-gate.com/products/flyway/){: .tech} migrations |
| local | [DynamoDB Local](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html){: .tech} | DynamoDB without AWS |
| cloud | [Aurora Serverless v2](https://aws.amazon.com/rds/aurora/serverless/){: .tech} PostgreSQL | a managed Postgres that pauses itself when idle |
| cloud | [Amazon DynamoDB](https://aws.amazon.com/dynamodb/){: .tech} | a key-value store, paid per request |
| cloud | [Amazon S3](https://aws.amazon.com/s3/){: .tech} | one JSON object per record; the version check by `If-Match` on the ETag; no search at all |

A storage that cannot do a step honestly (DynamoDB has no `DISTINCT ON`, S3 has no queries) shows a dash instead of a number that would come from a full scan.

## 3. How it runs

- The test is `CrudBenchmarkTest` in the module [`plans-lambda`](https://github.com/krm-demo/ai-plans-instr/tree/main/plans-lambda) ([JUnit](https://junit.org/){: .tech}, tag `manual`): the usual build never runs it.
- The workflow [`manual-tests`](https://github.com/krm-demo/ai-plans-instr/blob/main/.github/workflows/manual-tests.yml) ([GitHub Actions](https://github.com/features/actions){: .tech}) takes the number of records and which cloud storages to include. It creates the AWS resources when they are missing ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, about 10 minutes the first time), signs in through GitHub's OIDC with no stored keys, opens Postgres only for the IP of its runner and closes it at the end.
- The cloud numbers include the network from the GitHub runner to AWS, which changes from run to run: compare the cloud lines with the *ping* of the same run, not with another run.
- Run it again when something changes: the code, the region, the sizes, an AWS release. The same code against the same services gives about the same numbers.

## 4. What's next

- `PlanExecution` as a second entity, with its audit events: more writes per record.
- The same scenario from an [AWS Lambda](https://aws.amazon.com/lambda/){: .tech} in the region of the databases, where the network is not the biggest part.
- Many clients in parallel, for throughput.

## References

1. [krm-demo/ai-plans-instr](https://github.com/krm-demo/ai-plans-instr): the module `plans-lambda` and the workflow `manual-tests`. GitHub.
2. [Runs of the workflow `manual-tests`](https://github.com/krm-demo/ai-plans-instr/actions/workflows/manual-tests.yml): the reports. GitHub Actions.
3. [Optimistic locking with version number](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBMapper.OptimisticLocking.html). Amazon DynamoDB Developer Guide.
4. [Conditional requests](https://docs.aws.amazon.com/AmazonS3/latest/userguide/conditional-requests.html). Amazon S3 User Guide.
5. [Aurora Serverless v2: scaling to zero ACUs](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/aurora-serverless-v2-auto-pause.html). Amazon Aurora User Guide.
