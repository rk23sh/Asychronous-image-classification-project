from minio import Minio

class MinIOClient:
    def __init__(self):
        self.client = Minio(
            "127.0.0.1:9000",
            access_key="minioadmin",
            secret_key="minioadmin",
            secure=False
        )
    
    def initialize(self, bucket_name):
        self.create_bucket(bucket_name)
        print("minio setup successful")

    def create_bucket(self, bucket_name):
        if not self.client.bucket_exists(bucket_name):
            self.client.make_bucket(bucket_name)
        else:
            print("bucket already exists")

    def add_to_bucket(self, bucket_name, image, image_name) -> str:
        object_name = f"{image_name}.png"
        image.file.seek(0)
        self.client.put_object(
            bucket_name=bucket_name,
            object_name=object_name,
            data=image.file,
            length=image.size,
            content_type="image/png"
        )
        return f"{bucket_name}/{object_name}"

    def get_image(self, bucket_name, path) -> bytes:
        object_name = path.split("/")[-1]
        response = self.client.get_object(
            bucket_name=bucket_name,
            object_name=object_name
        )
        image = response.read()
        response.close()
        response.release_conn()
        return image

    def delete_from_bucket(self, bucket_name, path) -> None:  
        object_name = path.split("/")[-1]  
        self.client.remove_object(
            bucket_name=bucket_name,
            object_name=object_name
        )

# setup
minio_client = MinIOClient()
BUCKET_NAME = "images"

