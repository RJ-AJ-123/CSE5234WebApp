#!/usr/bin/env bash
# Tears down the AWS resources provisioned for the CSE 5234 store (Labs 7-10).
#
# Default is a dry run: it only reads AWS and prints what would be deleted.
# Nothing is deleted unless you pass --confirm AND type the confirmation phrase.
#
# Usage:
#   infra/teardown.sh                    # dry run (safe)
#   infra/teardown.sh --confirm          # really delete (asks for confirmation)
#   infra/teardown.sh --profile NAME     # AWS CLI profile (default: team)
#
# See infra/README.md for what is and is not deleted.

set -uo pipefail

# ---------------------------------------------------------------------------
# Configuration: the resources this script manages.
# ---------------------------------------------------------------------------
PROFILE="team"
REGION="us-east-2"
ACCOUNT_ID="${AWS_ACCOUNT_ID:?Set AWS_ACCOUNT_ID to the 12-digit team account ID}"
CONFIRM_PHRASE="delete cse5234"

VPC_ID="${VPC_ID:?Set VPC_ID to the ID of the VPC that holds database-1}"
# Amplify apps and REST APIs are addressed by ID, because their names are not
# unique in an account. Each entry is "id:expected-name"; the script stops before
# deleting anything if a live resource's name differs.
AMPLIFY_APPS=("${AMPLIFY_APP_ID:?Set AMPLIFY_APP_ID to the cse5234-store Amplify app ID}:cse5234-store")
REST_APIS=("${API_GATEWAY_ID:?Set API_GATEWAY_ID to the cse5234-api REST API ID}:cse5234-api")
EVENT_RULES=("order_processing_trigger_shipping")
SCHEDULES=("batch-processor-every-15-min")   # EventBridge Scheduler schedules (default group)
SNS_TOPICS=("shipping")
LAMBDA_FUNCTIONS=("inventory-management" "order-processing" "payment" "shipping" "batch-processor")
EXTRA_IAM_ROLES=("Amazon_EventBridge_Invoke_Sns_1219913457" "batch-processor-scheduler-role")   # Lambda roles are found from the functions
DB_INSTANCES=("database-1")
DB_SNAPSHOTS=("database-1-snapshot")
DB_SUBNET_GROUPS=("rds-ec2-db-subnet-group-1")
# Security groups used only between the Lambdas and RDS. They are looked up by
# name inside VPC_ID (names are unique per VPC). They reference each other, so
# their rules are revoked before they are deleted.
SECURITY_GROUP_NAMES=("lambda-rds-1" "lambda-rds-2" "lambda-rds-3" "rds-lambda-1")

# ---------------------------------------------------------------------------
# Arguments
# ---------------------------------------------------------------------------
DRY_RUN=1
while [[ $# -gt 0 ]]; do
  case "$1" in
    --confirm) DRY_RUN=0 ;;
    --profile) PROFILE="${2:?--profile needs a value}"; shift ;;
    -h|--help) sed -n '2,12p' "$0"; exit 0 ;;
    *) echo "Unknown argument: $1" >&2; exit 2 ;;
  esac
  shift
done

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------
# Read-only AWS call. Refuses anything that is not describe/list/get, so a
# dry run can never change AWS even if this script has a bug.
aws_read() {
  case "$2" in
    describe-*|list-*|get-*|wait) ;;
    *) echo "BUG: aws_read refused a non-read call: $*" >&2; exit 3 ;;
  esac
  aws --profile "$PROFILE" --region "$REGION" "$@"
}

# Changing AWS call. In a dry run it only prints the command. For real, any
# failure stops the script, so later steps never delete what a failed step
# depends on (e.g. a Lambda's role after the Lambda itself failed to delete).
aws_change() {
  if (( DRY_RUN )); then
    echo "      would run: aws $*"
    return 0
  fi
  echo "      running: aws $*"
  if ! aws --profile "$PROFILE" --region "$REGION" "$@"; then
    echo "STOP: the command above failed. Later steps were not run. Fix the cause and rerun the script." >&2
    exit 1
  fi
}

section() { echo; echo "== $1"; }
found()   { echo "  [found]   $1"; }
missing() { echo "  [skip]    $1 (not found)"; }

# ---------------------------------------------------------------------------
# Safety checks
# ---------------------------------------------------------------------------
actual_account="$(aws_read sts get-caller-identity --query Account --output text 2>/dev/null)" || {
  echo "Cannot call AWS with profile '$PROFILE'. Run: aws configure --profile $PROFILE" >&2; exit 1; }
if [[ "$actual_account" != "$ACCOUNT_ID" ]]; then
  echo "Profile '$PROFILE' points to account $actual_account, expected $ACCOUNT_ID. Stopping." >&2
  exit 1
fi

# Resources addressed by ID must still be the ones we expect. A missing
# resource is fine (it is skipped later); a different name or VPC stops the run.
mismatch() { echo "STOP: $1. Fix the IDs at the top of the script. Nothing was deleted." >&2; exit 1; }
for entry in "${AMPLIFY_APPS[@]}"; do
  live="$(aws_read amplify get-app --app-id "${entry%%:*}" --query app.name --output text 2>/dev/null)"
  [[ -z "$live" || "$live" == "${entry#*:}" ]] || mismatch "Amplify app ${entry%%:*} is named '$live', expected '${entry#*:}'"
done
for entry in "${REST_APIS[@]}"; do
  live="$(aws_read apigateway get-rest-api --rest-api-id "${entry%%:*}" --query name --output text 2>/dev/null)"
  [[ -z "$live" || "$live" == "${entry#*:}" ]] || mismatch "REST API ${entry%%:*} is named '$live', expected '${entry#*:}'"
done
aws_read ec2 describe-vpcs --vpc-ids "$VPC_ID" >/dev/null 2>&1 \
  || echo "  note: VPC $VPC_ID not found; its security groups will show as [skip]"
# Resolve each security group name to its ID inside VPC_ID. A missing group is
# skipped later; a name matching more than one group stops the run.
SECURITY_GROUPS=()   # "id:name"
for name in "${SECURITY_GROUP_NAMES[@]}"; do
  ids="$(aws_read ec2 describe-security-groups \
    --filters "Name=vpc-id,Values=$VPC_ID" "Name=group-name,Values=$name" \
    --query 'SecurityGroups[].GroupId' --output text 2>/dev/null)"
  read -r -a id_list <<< "$ids"
  (( ${#id_list[@]} <= 1 )) || mismatch "security group name '$name' matches ${#id_list[@]} groups in $VPC_ID: $ids"
  (( ${#id_list[@]} == 1 )) && SECURITY_GROUPS+=("${id_list[0]}:$name")
done

if (( DRY_RUN )); then
  echo "DRY RUN (account $ACCOUNT_ID, region $REGION). Nothing will be deleted."
else
  echo "This PERMANENTLY deletes the CSE 5234 store in account $ACCOUNT_ID ($REGION),"
  echo "including the RDS database and all its data. It cannot be undone."
  read -r -p "Type '$CONFIRM_PHRASE' to continue: " answer
  [[ "$answer" == "$CONFIRM_PHRASE" ]] || { echo "Cancelled. Nothing was deleted."; exit 1; }
fi

# ---------------------------------------------------------------------------
# 1. Amplify (presentation tier)
# ---------------------------------------------------------------------------
section "Amplify apps"
for entry in "${AMPLIFY_APPS[@]}"; do
  app_id="${entry%%:*}" name="${entry#*:}"
  if ! aws_read amplify get-app --app-id "$app_id" >/dev/null 2>&1; then missing "$name ($app_id)"; continue; fi
  found "$name ($app_id)"
  aws_change amplify delete-app --app-id "$app_id"
done

# ---------------------------------------------------------------------------
# 2. API Gateway
# ---------------------------------------------------------------------------
section "API Gateway REST APIs"
for entry in "${REST_APIS[@]}"; do
  api_id="${entry%%:*}" name="${entry#*:}"
  if ! aws_read apigateway get-rest-api --rest-api-id "$api_id" >/dev/null 2>&1; then missing "$name ($api_id)"; continue; fi
  found "$name ($api_id)"
  aws_change apigateway delete-rest-api --rest-api-id "$api_id"
done

# ---------------------------------------------------------------------------
# 3. EventBridge rules and Scheduler schedules
# ---------------------------------------------------------------------------
section "EventBridge rules"
for rule in "${EVENT_RULES[@]}"; do
  if ! aws_read events describe-rule --name "$rule" >/dev/null 2>&1; then missing "$rule"; continue; fi
  found "$rule"
  target_ids="$(aws_read events list-targets-by-rule --rule "$rule" --query 'Targets[].Id' --output text)"
  if [[ -n "$target_ids" ]]; then
    # shellcheck disable=SC2086
    aws_change events remove-targets --rule "$rule" --ids $target_ids
  fi
  aws_change events delete-rule --name "$rule"
done

section "EventBridge Scheduler schedules"
if (( ${#SCHEDULES[@]} == 0 )); then echo "  (none configured)"; fi
for schedule in "${SCHEDULES[@]}"; do
  if ! aws_read scheduler get-schedule --name "$schedule" >/dev/null 2>&1; then missing "$schedule"; continue; fi
  found "$schedule"
  aws_change scheduler delete-schedule --name "$schedule"
done

# ---------------------------------------------------------------------------
# 4. SNS topics (deleting a topic also deletes its subscriptions)
# ---------------------------------------------------------------------------
section "SNS topics"
for topic in "${SNS_TOPICS[@]}"; do
  arn="arn:aws:sns:$REGION:$ACCOUNT_ID:$topic"
  if ! aws_read sns get-topic-attributes --topic-arn "$arn" >/dev/null 2>&1; then missing "$topic"; continue; fi
  subs="$(aws_read sns list-subscriptions-by-topic --topic-arn "$arn" --query 'length(Subscriptions)' --output text)"
  found "$topic ($subs subscription(s))"
  aws_change sns delete-topic --topic-arn "$arn"
done

# ---------------------------------------------------------------------------
# 5. Lambda functions and their log groups (business tier)
# ---------------------------------------------------------------------------
section "Lambda functions"
LAMBDA_ROLES=()
for fn in "${LAMBDA_FUNCTIONS[@]}"; do
  role_arn="$(aws_read lambda get-function-configuration --function-name "$fn" --query Role --output text 2>/dev/null)"
  if [[ -z "$role_arn" ]]; then missing "$fn"; continue; fi
  found "$fn (role ${role_arn##*/})"
  LAMBDA_ROLES+=("${role_arn##*/}")
  aws_change lambda delete-function --function-name "$fn"
done

section "CloudWatch log groups"
for fn in "${LAMBDA_FUNCTIONS[@]}"; do
  group="/aws/lambda/$fn"
  exists="$(aws_read logs describe-log-groups --log-group-name-prefix "$group" \
    --query "logGroups[?logGroupName=='$group'] | length(@)" --output text)"
  if [[ "$exists" != "1" ]]; then missing "$group"; continue; fi
  found "$group"
  aws_change logs delete-log-group --log-group-name "$group"
done

# ---------------------------------------------------------------------------
# 6. IAM roles (Lambda execution roles + EventBridge role) and their
#    customer-managed policies
# ---------------------------------------------------------------------------
section "IAM roles"
for role in "${LAMBDA_ROLES[@]}" "${EXTRA_IAM_ROLES[@]}"; do
  if ! aws_read iam get-role --role-name "$role" >/dev/null 2>&1; then missing "$role"; continue; fi
  found "$role"
  for policy_arn in $(aws_read iam list-attached-role-policies --role-name "$role" --query 'AttachedPolicies[].PolicyArn' --output text); do
    aws_change iam detach-role-policy --role-name "$role" --policy-arn "$policy_arn"
    # Customer-managed policies created for this role by the console are deleted too
    # (AWS-managed policies, arn:aws:iam::aws:..., are never touched).
    if [[ "$policy_arn" == "arn:aws:iam::$ACCOUNT_ID:policy/service-role/"* ]]; then
      attached="$(aws_read iam get-policy --policy-arn "$policy_arn" --query Policy.AttachmentCount --output text)"
      if (( DRY_RUN )) || [[ "$attached" == "0" ]]; then
        for version in $(aws_read iam list-policy-versions --policy-arn "$policy_arn" --query 'Versions[?!IsDefaultVersion].VersionId' --output text); do
          aws_change iam delete-policy-version --policy-arn "$policy_arn" --version-id "$version"
        done
        aws_change iam delete-policy --policy-arn "$policy_arn"
      else
        echo "      keeping $policy_arn (still attached elsewhere)"
      fi
    fi
  done
  for inline in $(aws_read iam list-role-policies --role-name "$role" --query 'PolicyNames' --output text); do
    aws_change iam delete-role-policy --role-name "$role" --policy-name "$inline"
  done
  aws_change iam delete-role --role-name "$role"
done

# ---------------------------------------------------------------------------
# 7. RDS (storage tier)
# ---------------------------------------------------------------------------
section "RDS instances"
for db in "${DB_INSTANCES[@]}"; do
  status="$(aws_read rds describe-db-instances --db-instance-identifier "$db" --query 'DBInstances[0].DBInstanceStatus' --output text 2>/dev/null)"
  if [[ -z "$status" ]]; then missing "$db"; continue; fi
  found "$db (status $status; no final snapshot, automated backups deleted)"
  aws_change rds delete-db-instance --db-instance-identifier "$db" \
    --skip-final-snapshot --delete-automated-backups --query DBInstance.DBInstanceStatus --output text
  if (( ! DRY_RUN )); then
    echo "      waiting for $db to be deleted (can take 5-15 minutes)..."
    aws_read rds wait db-instance-deleted --db-instance-identifier "$db" \
      || { echo "STOP: $db was not deleted in time. Later steps were not run. Rerun the script later." >&2; exit 1; }
  fi
done

section "RDS manual snapshots"
for snap in "${DB_SNAPSHOTS[@]}"; do
  if ! aws_read rds describe-db-snapshots --db-snapshot-identifier "$snap" >/dev/null 2>&1; then missing "$snap"; continue; fi
  found "$snap"
  aws_change rds delete-db-snapshot --db-snapshot-identifier "$snap" --query DBSnapshot.Status --output text
done

section "RDS subnet groups"
for group in "${DB_SUBNET_GROUPS[@]}"; do
  if ! aws_read rds describe-db-subnet-groups --db-subnet-group-name "$group" >/dev/null 2>&1; then missing "$group"; continue; fi
  found "$group"
  aws_change rds delete-db-subnet-group --db-subnet-group-name "$group"
done

# ---------------------------------------------------------------------------
# 8. Security groups. Lambda network interfaces are released some minutes
#    after the functions are deleted, so deletion is retried.
# ---------------------------------------------------------------------------
section "Security groups (in $VPC_ID)"
SG_IDS=()
for name in "${SECURITY_GROUP_NAMES[@]}"; do
  sg_id=""
  for entry in "${SECURITY_GROUPS[@]}"; do [[ "${entry#*:}" == "$name" ]] && sg_id="${entry%%:*}"; done
  if [[ -z "$sg_id" ]] || ! aws_read ec2 describe-security-groups --group-ids "$sg_id" >/dev/null 2>&1; then missing "$name"; continue; fi
  found "$name ($sg_id)"
  SG_IDS+=("$sg_id")
done
# Revoke every rule first: these groups reference each other.
for sg_id in "${SG_IDS[@]}"; do
  ingress="$(aws_read ec2 describe-security-groups --group-ids "$sg_id" --query 'SecurityGroups[0].IpPermissions' --output json | tr '\n' ' ' | tr -s ' ')"
  egress="$(aws_read ec2 describe-security-groups --group-ids "$sg_id" --query 'SecurityGroups[0].IpPermissionsEgress' --output json | tr '\n' ' ' | tr -s ' ')"
  [[ "$ingress" != "[]" && "$ingress" != "[] " ]] && aws_change ec2 revoke-security-group-ingress --group-id "$sg_id" --ip-permissions "$ingress"
  [[ "$egress" != "[]" && "$egress" != "[] " ]] && aws_change ec2 revoke-security-group-egress --group-id "$sg_id" --ip-permissions "$egress"
done
for sg_id in "${SG_IDS[@]}"; do
  if (( DRY_RUN )); then aws_change ec2 delete-security-group --group-id "$sg_id"; continue; fi
  # The only expected failure is DependencyViolation (still in use); it is
  # retried. Any other error stops the script.
  echo "      running: aws ec2 delete-security-group --group-id $sg_id"
  for attempt in $(seq 1 40); do
    if error="$(aws --profile "$PROFILE" --region "$REGION" ec2 delete-security-group --group-id "$sg_id" 2>&1)"; then break; fi
    if [[ "$error" != *DependencyViolation* ]]; then
      echo "$error" >&2
      echo "STOP: could not delete $sg_id. Fix the cause and rerun the script." >&2
      exit 1
    fi
    if (( attempt == 40 )); then
      echo "STOP: $sg_id is still in use after 20 minutes. Rerun the script later." >&2
      exit 1
    fi
    echo "      $sg_id still in use (Lambda network interfaces); retrying in 30 s ($attempt/40)"
    sleep 30
  done
done

echo
if (( DRY_RUN )); then
  echo "Dry run finished. Nothing was deleted. Run with --confirm to delete the [found] resources."
else
  echo "Teardown finished. Rerun without --confirm to check that everything shows [skip]."
fi
