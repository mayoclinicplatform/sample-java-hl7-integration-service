package com.samplesolutiondev.sample_solution_dev.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.core.InstantiatingExecutorProvider;
import com.google.auth.Credentials;
import com.google.cloud.pubsub.v1.AckReplyConsumer;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.google.pubsub.v1.PubsubMessage;
import com.samplesolutiondev.sample_solution_dev.model.MessageMetadata;
import com.samplesolutiondev.sample_solution_dev.repository.MessageMetadataRepository;

@Service
public class MessageProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageProcessor.class);
    
    @Autowired
    private MessageMetadataRepository messageMetadataRepository;

    @Autowired
    private WifGoogleCredentialService wifGoogleCredentialService;
    
    @Value("${spring.cloud.gcp.project-id:your-project-id}")
    private String projectId;
    
    @Value("${pubsub.subscription.name:your-subscription-name}")
    private String subscriptionName;
    
    private Subscriber subscriber;
    
    /**
     * Start listening to Pub/Sub messages when the application is ready
     * This uses Workload Identity federation - no explicit credentials needed
     * The Google Cloud client libraries will automatically use the service account
     * token provided by the Kubernetes service account
     */
    @EventListener(ApplicationReadyEvent.class)
    public void startMessageProcessing() {
        try {
            logger.info("Starting Pub/Sub message processing for subscription: {}", subscriptionName);
            
            ProjectSubscriptionName subscription = 
                ProjectSubscriptionName.of(projectId, subscriptionName);
            
            // Create a message receiver
            MessageReceiver receiver = new MessageReceiver() {
                @Override
                public void receiveMessage(PubsubMessage message, AckReplyConsumer consumer) {
                    processMessage(message, consumer, subscription.toString());
                }
            };
            
            // Configure executor for parallel processing
            ExecutorProvider executorProvider = InstantiatingExecutorProvider.newBuilder()
                .setExecutorThreadCount(4)
                .build();
            
            // Create subscriber
            subscriber = Subscriber.newBuilder(subscription, receiver)
                .setCredentialsProvider(() -> {
                    try {
                        Credentials credentials = wifGoogleCredentialService.getCredentials();
                        logger.debug("Retrieved WIF credentials for Pub/Sub subscriber");
                        return credentials;
                    } catch (Exception e) {
                        logger.error("Failed to get WIF credentials: {}", e.getMessage(), e);
                        throw new RuntimeException("Failed to get WIF credentials", e);
                    }
                })
                .setExecutorProvider(executorProvider)
                .setMaxAckExtensionPeriod(org.threeten.bp.Duration.ofSeconds(600))
                .setParallelPullCount(1)
                .build();
            
            // Start the subscriber
            subscriber.startAsync().awaitRunning();
            logger.info("Pub/Sub subscriber started successfully for subscription: {}", subscriptionName);
            
        } catch (Exception e) {
            logger.error("Failed to start Pub/Sub subscriber: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Process incoming Pub/Sub messages
     */
    private void processMessage(PubsubMessage message, AckReplyConsumer consumer, String subscriptionName) {
        logger.info("Processing message from subscription: {}", subscriptionName);
        try {
            String payload = message.getData().toStringUtf8();
            logger.info("Received message: {}", payload);
            // Extract message metadata
            Instant publishTime = Instant.ofEpochSecond(
                message.getPublishTime().getSeconds(),
                message.getPublishTime().getNanos());

            String messageId = message.getMessageId();
            
            Map<String, String> attributes = new HashMap<>(message.getAttributesMap());
            
            // Create and save message metadata
            MessageMetadata metadata = new MessageMetadata(
                null, // UUID will be generated by @TimeBasedUuid
                messageId,
                publishTime,
                Instant.now(), // ackTime - when we process it
                subscriptionName,
                attributes
            );
            
            messageMetadataRepository.save(metadata);
            logger.info("Saved message metadata with ID: {}", metadata.getId());
            
            // Acknowledge the message after successful processing
            consumer.ack();
            logger.debug("Message acknowledged successfully");
            
        } catch (Exception e) {
            logger.error("Error processing message: {}", e.getMessage(), e);
            if (isAuthenticationError(e)) {
                logger.warn("Authentication error detected - WIF credentials will refresh automatically on next call");
            }
            // In case of error, nack the message to have it redelivered
            // (depending on your retry policy and dead letter queue configuration)
            consumer.nack();
        }
    }

    private boolean isAuthenticationError(Exception e) {
        String message = e.getMessage().toLowerCase();
        return message.contains("unauthorized") || 
               message.contains("authentication") || 
               message.contains("access token") ||
               message.contains("credentials") ||
               message.contains("401") ||
               message.contains("403");
    }
    
    /**
     * Shutdown the subscriber gracefully
     */
    public void shutdown() {
        if (subscriber != null) {
            try {
                subscriber.stopAsync().awaitTerminated(30, TimeUnit.SECONDS);
                logger.info("Pub/Sub subscriber shut down successfully");
            } catch (Exception e) {
                logger.error("Error shutting down Pub/Sub subscriber: {}", e.getMessage(), e);
            }
        }
    }
}
