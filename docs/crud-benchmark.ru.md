# CRUD над версионированной сущностью: один сценарий, шесть хранилищ

*Сколько длится одно создание, чтение, обновление, поиск или удаление версионированной сущности в конкретном хранилище? Один тест прогоняет одинаковый сценарий на шести хранилищах и пишет отчёт, который сам себя объясняет. Числа живут в этом отчёте, на странице summary последнего прогона.*

**Коротко.** Откройте [прогоны workflow `manual-tests`](https://github.com/krm-demo/ai-plans-instr/actions/workflows/manual-tests.yml) в репозитории [ai-plans-instr](https://github.com/krm-demo/ai-plans-instr), выберите самый свежий успешный и прокрутите до его summary. Там таблица: медиана одной операции на каждом хранилище, что значит каждая строка, медленные перцентили и сколько прогон стоил в AWS. Workflow запускается вручную, поэтому отчёт свеж ровно настолько, насколько свеж последний прогон.

## 1. Что измеряется

Сущность — деловая запись с id, владельцем и **версией**: каждое обновление называет версию, которую прочитало, и хранилище его отклоняет, если запись тем временем изменилась (*оптимистичная блокировка*). Такие записи — планы cash sweep (`PlanInstructions`) и их выполнения; benchmark берёт планы, но важно здесь только хранилище, а не то, что внутри записи.

Сценарий одинаков на всех хранилищах, по одной операции за раз:

| Шаг | Что делает |
| --- | --- |
| ping | самый дешёвый запрос, без данных: только путь туда и обратно |
| create | N новых записей (по умолчанию 10 000), по десять на владельца |
| load by id | каждую из них |
| update | каждую из них, с проверкой версии |
| search | по владельцу: самая новая запись типа, все записи, активные, записи счёта |
| newest per owner | один запрос по всем владельцам (`DISTINCT ON` или оконная функция) |
| delete | каждую из них |

Так что отчёт даёт **задержки отдельных запросов**, а не пропускную способность: при многих параллельных клиентах каждое из этих хранилищ успевает в секунду гораздо больше. Облачная строка минус *ping* того же прогона — это само хранилище, без сети.

## 2. Хранилища

| Где | Хранилище | Зачем оно здесь |
| --- | --- | --- |
| локально, в JVM теста | [H2](https://h2database.com/){: .tech} | классическая база для тестов |
| локально | встроенный [PostgreSQL](https://www.postgresql.org/){: .tech} ([Zonky](https://github.com/zonkyio/embedded-postgres){: .tech}) | выполняет настоящий код: JSONB, миграции [Flyway](https://www.red-gate.com/products/flyway/){: .tech} |
| локально | [DynamoDB Local](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html){: .tech} | DynamoDB без AWS |
| облако | [Aurora Serverless v2](https://aws.amazon.com/rds/aurora/serverless/){: .tech} PostgreSQL | управляемый Postgres, который сам засыпает без работы |
| облако | [Amazon DynamoDB](https://aws.amazon.com/dynamodb/){: .tech} | хранилище ключ-значение, оплата за запрос |
| облако | [Amazon S3](https://aws.amazon.com/s3/){: .tech} | один JSON-объект на запись; проверка версии через `If-Match` по ETag; поиска нет совсем |

Если хранилище не умеет шаг честно (в DynamoDB нет `DISTINCT ON`, в S3 нет запросов), вместо числа, полученного полным перебором, стоит прочерк.

## 3. Как это запускается

- Тест — `CrudBenchmarkTest` в модуле [`plans-lambda`](https://github.com/krm-demo/ai-plans-instr/tree/main/plans-lambda) ([JUnit](https://junit.org/){: .tech}, тег `manual`): обычная сборка его не запускает.
- Workflow [`manual-tests`](https://github.com/krm-demo/ai-plans-instr/blob/main/.github/workflows/manual-tests.yml) ([GitHub Actions](https://github.com/features/actions){: .tech}) принимает число записей и выбор облачных хранилищ. Он создаёт ресурсы AWS, если их нет ([AWS CloudFormation](https://aws.amazon.com/cloudformation/){: .tech}, в первый раз около 10 минут), входит через OIDC GitHub без хранимых ключей, открывает Postgres только для IP своего runner'а и закрывает в конце.
- Облачные числа включают сеть от runner'а GitHub до AWS, а она меняется от прогона к прогону: сравнивайте облачные строки с *ping* того же прогона, а не с другим прогоном.
- Запускайте заново, когда что-то изменилось: код, регион, размеры, релиз AWS. Тот же код против тех же сервисов даёт примерно те же числа.

## 4. Что дальше

- `PlanExecution` как вторая сущность, со своими audit-событиями: больше записей на одну сущность.
- Тот же сценарий из [AWS Lambda](https://aws.amazon.com/lambda/){: .tech} в регионе баз, где сеть — уже не главная часть.
- Много параллельных клиентов — ради пропускной способности.

## Литература

1. [krm-demo/ai-plans-instr](https://github.com/krm-demo/ai-plans-instr): модуль `plans-lambda` и workflow `manual-tests`. GitHub.
2. [Прогоны workflow `manual-tests`](https://github.com/krm-demo/ai-plans-instr/actions/workflows/manual-tests.yml): отчёты. GitHub Actions.
3. [Optimistic locking with version number](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBMapper.OptimisticLocking.html). Amazon DynamoDB Developer Guide.
4. [Conditional requests](https://docs.aws.amazon.com/AmazonS3/latest/userguide/conditional-requests.html). Amazon S3 User Guide.
5. [Aurora Serverless v2: scaling to zero ACUs](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/aurora-serverless-v2-auto-pause.html). Amazon Aurora User Guide.
