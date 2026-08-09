import mlflow

# Create experiment if it doesn't exist
experiment_name = "Cat_Dog_Classifier"

mlflow.set_experiment(experiment_name)

with mlflow.start_run():
    mlflow.log_param("model_name", "cat_dog_v2")
    mlflow.log_param("input_shape", "(128,128,3)")

    # -------------------------
    # Parameters
    # -------------------------
    mlflow.log_param("image_width", 128)
    mlflow.log_param("image_height", 128)
    mlflow.log_param("channels", 3)

    mlflow.log_param("epochs", 40)
    mlflow.log_param("batch_size", 32)

    mlflow.log_param("optimizer", "Adam")
    mlflow.log_param("loss_function", "binary_crossentropy")

    # -------------------------
    # Metrics
    # -------------------------
    mlflow.log_metric("test_loss", 0.5271610617637634)
    mlflow.log_metric("test_accuracy", 0.7833333611488342)

    mlflow.log_metric("precision", 0.79)
    mlflow.log_metric("recall", 0.78)
    mlflow.log_metric("f1_score", 0.78)

    # -------------------------
    # Artifacts
    # -------------------------
    mlflow.log_artifact("./model_v2/classification_report.txt")
    mlflow.log_artifact("./model_v2/confusion_matrix.png")
    mlflow.log_artifact("./model_v2/cat_dog_v1.keras")

print("Experiment logged successfully.")