from infrastructure.minio.client import minio_client, BUCKET_NAME
from services.queue import consume

# setup infrastructure
def infra_setup():
    minio_client.initialize(BUCKET_NAME)
    print("infra setup successful")

infra_setup()

consume()