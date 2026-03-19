from airflow import DAG
from airflow.operators.python import PythonOperator
from airflow.providers.postgres.operators.postgres import PostgresOperator
from datetime import datetime


def export_report():
    print("Export weekly revenue report to S3")


with DAG(
    dag_id="revenue_weekly_report",
    start_date=datetime(2024, 1, 1),
    schedule="@weekly",
    catchup=False,
    default_args={"owner": "finance-platform"},
    tags=["finance", "revenue", "reporting"],
) as dag:
    build_revenue_mart = PostgresOperator(
        task_id="build_revenue_mart",
        postgres_conn_id="warehouse",
        sql="sql/revenue_mart.sql",
    )

    export_weekly_report = PythonOperator(
        task_id="export_weekly_report",
        python_callable=export_report,
    )

    build_revenue_mart >> export_weekly_report
