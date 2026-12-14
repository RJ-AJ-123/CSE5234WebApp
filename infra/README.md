# infra

## teardown.sh

Deletes the AWS resources provisioned for the CSE 5234 store (Labs 7-10) in account `<aws-account-id>`, region `us-east-2`.

**By default it is a dry run.** It only reads AWS and prints what it would delete. It changes nothing unless you pass `--confirm` and then type `delete cse5234`.

```bash
export AWS_ACCOUNT_ID=<aws-account-id> API_GATEWAY_ID=<api-id>
infra/teardown.sh                  # dry run: list what would be deleted
infra/teardown.sh --confirm        # really delete (asks you to type the phrase)
infra/teardown.sh --profile NAME   # use another AWS CLI profile (default: team)
```

Requirements: AWS CLI v2 and a profile for the team account (`aws configure --profile team`). The script stops if the profile points to a different account.

### What it deletes, in order

| # | Resource | Names |
|---|---|---|
| 1 | Amplify app (React frontend) | `cse5234-store` (`de0zay2sb7mre`) |
| 2 | API Gateway REST API | `cse5234-api` (`<api-id>`) |
| 3 | EventBridge rule (targets removed first) and Scheduler schedule | `order_processing_trigger_shipping`, `batch-processor-every-15-min` |
| 4 | SNS topic and its subscriptions | `shipping` |
| 5 | Lambda functions | `inventory-management`, `order-processing`, `payment`, `shipping`, `batch-processor` |
| 6 | CloudWatch log groups | `/aws/lambda/<function>` for each function |
| 7 | IAM roles: each function's execution role, the EventBridge-to-SNS role and the scheduler role, with their inline and customer-managed policies (AWS-managed policies are only detached) | |
| 8 | RDS instance, **with all data, no final snapshot**, and its automated backups | `database-1` |
| 9 | RDS manual snapshot and DB subnet group | `database-1-snapshot`, `rds-ec2-db-subnet-group-1` |
| 10 | Security groups between the Lambdas and RDS (rules revoked first, deletion retried while Lambda network interfaces are released) | `lambda-rds-1`, `lambda-rds-2`, `lambda-rds-3`, `rds-lambda-1` |

Resources that no longer exist are reported as `[skip]`, so the script can be rerun safely. The resources are listed at the top of the script.

Amplify apps, REST APIs and security groups are listed by ID with their expected name, because names are not unique in an account. Before anything is deleted, the script checks that each of these IDs still has the expected name (and, for security groups, VPC `vpc-0036402f8c71a7ba6`); if not, it stops without deleting anything. The other resources are looked up by names that AWS keeps unique per account and region.

### What it does not delete

- The default VPC, its subnets, route tables and the `default` security group.
- IAM users and access keys, and the GitHub Actions secrets.
- Resources in the account that are not part of this project (for example the Lab 4 EC2 instance and its security groups, other Amplify apps, S3 buckets, `myFunctions`).

The RDS-managed secret for `database-1` is removed by RDS when the instance is deleted.

### Warning

`--confirm` cannot be undone. The database and every order in it are gone for good. To keep the data, take an RDS snapshot first and remove it from `DB_SNAPSHOTS` in the script.

The 4 backend deploy workflows and `deploy-frontend` will fail after a teardown, because their targets no longer exist.
