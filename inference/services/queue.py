from infrastructure.rabbitmq.client import (
    rabbitmq_client,
    PUBLISH_CHANNEL, CONSUME_CHANNEL, CNN_QUEUE, API_QUEUE, DEFAULT_EXCHANGE
)
from .model import model_inference
import json
    
def on_data_consumption(ch, method, properties, body):
    message_data = json.loads(body.decode('utf-8'))
    job_id = message_data['jobId']
    image_path = message_data['imagePath']

    result, confidence = model_inference.infer(image_path)
    data = {
        "jobId" : job_id,
        "prediction" : result,
        "confidence" : float(confidence)
    }
    print(data)
    data = json.dumps(data)
    rabbitmq_client.publish(DEFAULT_EXCHANGE, PUBLISH_CHANNEL, API_QUEUE, data)
     
    # send acknowledgement
    ch.basic_ack(delivery_tag=method.delivery_tag)

def consume():
    rabbitmq_client.consume(CONSUME_CHANNEL, CNN_QUEUE, on_data_consumption)

