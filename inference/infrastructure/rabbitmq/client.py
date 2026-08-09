import pika
from pika.adapters.blocking_connection import BlockingChannel
from pika.spec import Basic, BasicProperties

class Queue:
    def __init__(self, name, routing_key):
        self.name = name
        self.routing_key = routing_key

class Exchange:
    def __init__(self, name):
        self.name = name

class RabbitMQClient:
    def __init__(self):
        self.connection = pika.BlockingConnection(
            pika.ConnectionParameters(host="localhost")
        )

    def create_channel(self, exchange: Exchange, queue: Queue):
        channel = self.connection.channel()
        channel.exchange_declare(
            exchange=exchange.name,
            exchange_type="direct",
            durable=True
        )
        channel.queue_declare(
            queue=queue.name,
            durable=True
        )
        channel.queue_bind(
            queue=queue.name,
            exchange=exchange.name,
            routing_key=queue.routing_key
        )
        return channel

    def publish(self, exchange: Exchange, 
                channel: BlockingChannel, 
                queue: Queue, data):
        channel.basic_publish(
            exchange=exchange.name,
            routing_key=queue.routing_key,
            body=data,
            properties=pika.BasicProperties(
                delivery_mode=2
            )
        )

    def consume(self, channel: BlockingChannel, queue: Queue, callback):
        channel.basic_consume(
            queue=queue.name,
            on_message_callback=callback
        )
        channel.start_consuming()



# config
rabbitmq_client = RabbitMQClient()
CNN_QUEUE = Queue("cnn_queue", "queue.cnn")
API_QUEUE = Queue("api_queue", "queue.api")
DEFAULT_EXCHANGE = Exchange("app_exchange")
PUBLISH_CHANNEL = rabbitmq_client.create_channel(DEFAULT_EXCHANGE, API_QUEUE)
CONSUME_CHANNEL = rabbitmq_client.create_channel(DEFAULT_EXCHANGE, CNN_QUEUE)




