from airflow import DAG
from airflow.operators.bash import BashOperator
from airflow.operators.python import PythonOperator
from datetime import datetime


def enrich_with_severity_labels():
    print("Attach severity labels and summarize top incidents")


with DAG(
    dag_id="ops_incident_digest_hourly",
    start_date=datetime(2024, 1, 1),
    schedule="@hourly",
    catchup=False,
    default_args={"owner": "platform-observability"},
    tags=["ops", "incidents", "observability", "hourly"],
) as dag:
    collect_recent_incidents = BashOperator(
        task_id="collect_recent_incidents",
        bash_command="python scripts/fetch_incidents.py --window 60",
    )

    enrich_incident_digest = PythonOperator(
        task_id="enrich_incident_digest",
        python_callable=enrich_with_severity_labels,
    )

    publish_incident_digest = BashOperator(
        task_id="publish_incident_digest",
        bash_command="python scripts/publish_incident_digest.py",
    )

    collect_recent_incidents >> enrich_incident_digest >> publish_incident_digest
