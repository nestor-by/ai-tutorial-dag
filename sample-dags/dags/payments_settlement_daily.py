from airflow import DAG
from airflow.operators.python import PythonOperator
from airflow.providers.postgres.operators.postgres import PostgresOperator
from airflow.providers.slack.operators.slack_webhook import SlackWebhookOperator
from datetime import datetime


def validate_expected_volume():
    print("Validate settlement volume before publishing")


with DAG(
    dag_id="payments_settlement_daily",
    start_date=datetime(2024, 1, 1),
    schedule="30 3 * * *",
    catchup=False,
    default_args={"owner": "payments-data"},
    tags=["payments", "settlement", "finance", "daily"],
) as dag:
    build_settlement_snapshot = PostgresOperator(
        task_id="build_settlement_snapshot",
        postgres_conn_id="warehouse",
        sql="sql/payments_settlement_snapshot.sql",
    )

    validate_settlement_volume = PythonOperator(
        task_id="validate_settlement_volume",
        python_callable=validate_expected_volume,
    )

    notify_finance = SlackWebhookOperator(
        task_id="notify_finance",
        slack_webhook_conn_id="slack_finance_alerts",
        message="Daily payment settlement snapshot is ready",
    )

    build_settlement_snapshot >> validate_settlement_volume >> notify_finance
