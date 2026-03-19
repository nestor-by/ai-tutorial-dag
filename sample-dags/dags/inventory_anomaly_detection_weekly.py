from airflow import DAG
from airflow.operators.python import PythonOperator
from airflow.providers.postgres.operators.postgres import PostgresOperator
from airflow.providers.slack.operators.slack_webhook import SlackWebhookOperator
from datetime import datetime


def score_anomalies():
    print("Run anomaly scoring for low-stock and overstock patterns")


with DAG(
    dag_id="inventory_anomaly_detection_weekly",
    start_date=datetime(2024, 1, 1),
    schedule="0 8 * * 1",
    catchup=False,
    default_args={"owner": "supply-analytics"},
    tags=["inventory", "anomaly-detection", "weekly", "supply"],
) as dag:
    prepare_inventory_features = PostgresOperator(
        task_id="prepare_inventory_features",
        postgres_conn_id="warehouse",
        sql="sql/inventory_anomaly_features.sql",
    )

    run_anomaly_scoring = PythonOperator(
        task_id="run_anomaly_scoring",
        python_callable=score_anomalies,
    )

    notify_supply_team = SlackWebhookOperator(
        task_id="notify_supply_team",
        slack_webhook_conn_id="slack_supply_alerts",
        message="Weekly inventory anomaly report is ready",
    )

    prepare_inventory_features >> run_anomaly_scoring >> notify_supply_team
