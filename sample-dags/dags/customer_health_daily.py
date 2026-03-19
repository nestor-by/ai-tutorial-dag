from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.providers.postgres.operators.postgres import PostgresOperator
from datetime import datetime


with DAG(
    dag_id="customer_health_daily",
    start_date=datetime(2024, 1, 1),
    schedule="0 6 * * *",
    catchup=False,
    default_args={"owner": "growth-analytics"},
    tags=["health", "crm", "daily"],
) as dag:
    prepare_customer_snapshot = PostgresOperator(
        task_id="prepare_customer_snapshot",
        postgres_conn_id="warehouse",
        sql="sql/customer_health_snapshot.sql",
    )

    publish_customer_health = BashOperator(
        task_id="publish_customer_health",
        bash_command="python scripts/publish_customer_health.py",
    )

    prepare_customer_snapshot >> publish_customer_health
