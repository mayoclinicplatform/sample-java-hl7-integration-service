# Google Cloud Pub/Sub with Workload Identity Setup

This guide explains how to configure and use the MessageProcessor service with Google Cloud Pub/Sub using Workload Identity federation.

## Configuration

### Environment Variables

Set the following environment variables in your Kubernetes deployment:

```bash
# Required: Your Google Cloud Project ID
GOOGLE_CLOUD_PROJECT=your-gcp-project-id

# Required: The Pub/Sub subscription name to listen to
PUBSUB_SUBSCRIPTION_NAME=your-subscription-name
```

### Application Properties

The application.properties file is already configured with appropriate defaults:

```properties
# Google Cloud Pub/Sub Configuration
spring.cloud.gcp.project-id=${GOOGLE_CLOUD_PROJECT:your-project-id}
pubsub.subscription.name=${PUBSUB_SUBSCRIPTION_NAME:your-subscription-name}
```

## Workload Identity Setup

### 1. Create a Google Service Account

```bash
gcloud iam service-accounts create pubsub-processor \
    --display-name="Pub/Sub Message Processor"
```

### 2. Grant Pub/Sub Permissions

```bash
# Grant Pub/Sub Subscriber role
gcloud projects add-iam-policy-binding YOUR_PROJECT_ID \
    --member="serviceAccount:pubsub-processor@YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/pubsub.subscriber"

# Grant Pub/Sub Viewer role (optional, for monitoring)
gcloud projects add-iam-policy-binding YOUR_PROJECT_ID \
    --member="serviceAccount:pubsub-processor@YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/pubsub.viewer"
```

### 3. Configure Workload Identity

```bash
# Enable Workload Identity on your GKE cluster (if not already enabled)
gcloud container clusters update CLUSTER_NAME \
    --workload-pool=YOUR_PROJECT_ID.svc.id.goog

# Create Kubernetes Service Account
kubectl create serviceaccount pubsub-processor-ksa

# Bind the Kubernetes Service Account to Google Service Account
gcloud iam service-accounts add-iam-policy-binding \
    --role roles/iam.workloadIdentityUser \
    --member "serviceAccount:YOUR_PROJECT_ID.svc.id.goog[NAMESPACE/pubsub-processor-ksa]" \
    pubsub-processor@YOUR_PROJECT_ID.iam.gserviceaccount.com

# Annotate the Kubernetes Service Account
kubectl annotate serviceaccount pubsub-processor-ksa \
    iam.gke.io/gcp-service-account=pubsub-processor@YOUR_PROJECT_ID.iam.gserviceaccount.com
```

## Kubernetes Deployment Example

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: message-processor
spec:
  replicas: 1
  selector:
    matchLabels:
      app: message-processor
  template:
    metadata:
      labels:
        app: message-processor
    spec:
      serviceAccountName: pubsub-processor-ksa  # Important: Use the created service account
      containers:
      - name: message-processor
        image: your-registry/message-processor:latest
        env:
        - name: GOOGLE_CLOUD_PROJECT
          value: "your-gcp-project-id"
        - name: PUBSUB_SUBSCRIPTION_NAME
          value: "your-subscription-name"
        ports:
        - containerPort: 8080
```

## Message Processing

The MessageProcessor service automatically:

1. **Starts listening** when the application is ready
2. **Processes messages** from the configured subscription
3. **Saves metadata** to PostgreSQL database
4. **Routes messages** based on content type (HL7, JSON, XML, Generic)
5. **Acknowledges/Nacks** messages based on processing success

### Message Types Supported

- **HL7 Messages**: Detected by `MSH|` prefix
- **JSON Messages**: Detected by `{` or `[` prefix  
- **XML Messages**: Detected by `<` prefix
- **Generic Messages**: All other content

### Database Storage

Each processed message creates a `MessageMetadata` record with:
- UUID (time-based)
- Publish timestamp
- Acknowledgment timestamp  
- Topic name
- Message attributes

## Local Development

For local development without Workload Identity:

1. Install Google Cloud SDK
2. Authenticate: `gcloud auth application-default login`
3. Set environment variables in your IDE or terminal
4. Run the application

## Monitoring

The service provides extensive logging:
- Message reception and processing
- Error handling and retries
- Database operations
- Performance metrics

Check logs with:
```bash
kubectl logs -f deployment/message-processor
```

## Error Handling

- **Processing failures**: Messages are NACKed and redelivered
- **Database errors**: Logged and message is NACKed
- **Parsing errors**: Logged but message is still ACKed to prevent infinite retries

## Graceful Shutdown

The service properly shuts down the Pub/Sub subscriber when the application stops.