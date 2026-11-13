# Pub/Sub consumer sample with Workload Identity Federation

This Spring Boot application demonstrates how a Java service can authenticate to
Google Cloud Pub/Sub with Workload Identity Federation (WIF) and pull messages
from configured Pub/Sub **subscriptions**. It is intended as a starting point
for consumers integrating with the subscriptions shared with them.

Consumers read from a subscription attached to a topic; they do not pull
messages directly from a topic. Ask the topic owner for the project ID and the
subscription name provisioned for your integration.

## How the sample works

1. On startup, the application creates a Pub/Sub subscriber for each configured
   subscription.
2. The WIF credential configuration loads a subject token from its configured
   `credential_source`. In this sample, that source is the application's
   `GET /token/fusionauth` endpoint, which requests a FusionAuth
   client-credentials token.
3. The Google authentication library exchanges that subject token with Google's
   Security Token Service (STS) and uses the resulting federated credentials
   to access Pub/Sub.
4. For each message, the application logs the message payload and saves message
   metadata (message ID, publish time, subscription, and attributes) to
   PostgreSQL. It acknowledges the message after metadata is saved; processing
   errors cause a negative acknowledgement so Pub/Sub can redeliver it.

The WIF token source is called by the application, not by Pub/Sub. If you use a
different identity provider or token endpoint, configure the WIF credential
file and token-source implementation to match it.

## Before you start

You will need:

- Java 21 and the Maven wrapper included in this repository.
- A Google Cloud project ID and a Pub/Sub subscription name.
- A WIF pool and provider configured by your Google Cloud/identity
  administrator to trust the subject tokens from your identity provider. The
  provider audience, issuer, and attribute mapping must match the token and
  WIF credential configuration.
- Permission for the federated identity to consume the specific subscription.
  Ask the subscription owner to grant the least-privilege
  `roles/pubsub.subscriber` role on that subscription. If your organization's
  setup uses service-account impersonation, it must also be configured in the
  WIF credential file and authorized by your administrator.
- A reachable token source that returns the subject token in the format
  expected by the WIF credential file. For this sample's FusionAuth flow, that
  means a FusionAuth client, secret, token URL, and WIF entity ID.
- A PostgreSQL database for the sample's metadata repository. The application
  does not automatically create the schema because
  `spring.jpa.hibernate.ddl-auto` is disabled; provision the `message_metadata`
  table before running.

WIF does not require downloading or distributing a service-account key.
Obtain the provider-specific WIF configuration and principal details from your
administrator; do not reuse another consumer's identity configuration or
credentials.

## Configure the application

The checked-in `src/main/resources/workload-identity-config.json` is a sample
configuration, not a credential to share as-is. Use a WIF configuration
appropriate to your environment. Its `credential_source` must be reachable from
the application and return a subject token in the configured format. The
sample's `gcp.workload-identity-config-file` property defaults to
`classpath:workload-identity-config.json`; override it to use a separately
mounted file, for example with `GCP_WORKLOAD_IDENTITY_CONFIG_FILE`.

Set the following Spring configuration values for your environment. Spring
Boot maps the environment variable names shown here to the corresponding
properties:

| Environment variable | Purpose |
| --- | --- |
| `GOOGLE_CLOUD_PROJECT` | Google Cloud project containing the subscriptions |
| `PUBSUB_ADT_SUBSCRIPTION_NAME` | Subscription for the sample's `adt` stream |
| `PUBSUB_ORM_SUBSCRIPTION_NAME` | Subscription for the sample's `orm` stream |
| `PUBSUB_ORU_SUBSCRIPTION_NAME` | Subscription for the sample's `oru` stream |
| `GCP_WORKLOAD_IDENTITY_CONFIG_FILE` | WIF external-account configuration location |
| `FUSIONAUTH_CLIENT_ID` | FusionAuth client ID used by this sample's token endpoint |
| `FUSIONAUTH_CLIENT_SECRET` | Secret for that FusionAuth client |
| `FUSIONAUTH_TOKEN_URL` | FusionAuth OAuth token endpoint |
| `FUSIONAUTH_WIF_ENTITY_ID` | WIF entity ID used in the token request scope |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL password |

The subscription settings accept subscription **names**, not topic names or
fully-qualified `projects/.../subscriptions/...` paths. The project ID is
configured separately. The `adt`, `orm`, and `oru` entries are sample streams;
replace them with the subscriptions relevant to your integration. Do not put
real client secrets in source control or in a shared README.

For example, set the values in your deployment environment or secret manager.
For local development, export the variables in your shell before starting the
application; do not paste real secrets into shared terminal logs or commit
them.

## Build and run

From the repository root:

```bash
./mvnw test
./mvnw spring-boot:run
```

The application starts a pull subscriber for each configured subscription.
Check the application logs for subscriber startup, authentication, and message
processing results. If you run locally, ensure the configured token source is
reachable from your machine and PostgreSQL is running with the configured
database and schema.

## Security and production notes

- Protect the FusionAuth client secret and all token-source credentials with
  your organization's secret-management system.
- The sample's `/token/fusionauth` endpoint returns a token response. Do not
  expose it publicly; restrict its network access and apply the authentication
  controls appropriate to your deployment.
- The sample logs complete message payloads. Treat logs as sensitive data, and
  change or remove payload logging before handling production or regulated
  messages.
- Grant subscriber access only to the required subscription. Do not grant
  broad project permissions or distribute service-account private keys.
- This is an integration example, not a hardened production service. Review
  retry/dead-letter behavior, message handling, database schema management,
  monitoring, and operational security for your environment.
