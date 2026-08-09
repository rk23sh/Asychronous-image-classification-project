from infrastructure.minio.client import minio_client, BUCKET_NAME

import cv2
import numpy as np

from keras.models import load_model

class ModelInference:
    def __init__(self, model_path: str):
        self.model = load_model(model_path)
        print("model successfully loaded")

    def __preprocess_image(self, image: bytes) -> np.ndarray:
        image = np.frombuffer(image, dtype=np.uint8)
        image = cv2.imdecode(image, cv2.IMREAD_COLOR)
        image = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)
        image = cv2.resize(image, (128, 128))
        image = image.astype(np.float32) / 255.0
        return image

    def infer(self, image_path: str):
        image_bytes = minio_client.get_image(BUCKET_NAME, image_path)
        image = self.__preprocess_image(image_bytes)
        input_batch = np.expand_dims(image, axis=0)
        prediction = self.model.predict(input_batch, verbose=0)
        prediction = float(prediction[0][0])
        prediction_result = None
        if prediction >= 0.5: 
            prediction_result = ("dog", prediction)
        else:
            prediction_result = ("cat", 1 - prediction)

        print("model inference successful")
        print(prediction_result)
        return prediction_result


MODEL_PATH = "model_v2/cat_dog_v2.keras"
model_inference = ModelInference(MODEL_PATH)