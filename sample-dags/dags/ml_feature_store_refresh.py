from airflow import DAG
from airflow.operators.python import PythonOperator
from airflow.providers.amazon.aws.operators.glue import GlueJobOperator
from datetime import datetime


def publish_feature_manifest():
    print("Publish feature store manifest for downstream models")


with DAG(
    dag_id="ml_feature_store_refresh",
    start_date=datetime(2024, 1, 1),
    schedule="0 */6 * * *",
    catchup=False,
    default_args={"owner": "ml-platform"},
    tags=["ml", "feature-store", "embeddings", "hourly"],
) as dag:
    compute_feature_snapshot = GlueJobOperator(
        task_id="compute_feature_snapshot",
        job_name="feature-store-refresh",
        script_args={"--config": "config/ml_feature_store.yaml"},
    )

    publish_manifest = PythonOperator(
        task_id="publish_manifest",
        python_callable=publish_feature_manifest,
    )

    compute_feature_snapshot >> publish_manifest
